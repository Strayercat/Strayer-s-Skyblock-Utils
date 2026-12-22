package com.skyblockutils.features.slayer;

import com.skyblockutils.ModFunctions;
import com.skyblockutils.StrayersSkyblockUtilsClient;
import com.skyblockutils.config.ModConfig;
import com.skyblockutils.features.hud.SsuHud;
import com.skyblockutils.features.hud.layout.HudContext;
import com.skyblockutils.features.hud.layout.HudElement;
import com.skyblockutils.features.hud.layout.HudLayoutEntry;
import com.skyblockutils.features.hud.layout.HudManager;
import com.skyblockutils.utils.ModStyle;
import com.skyblockutils.utils.OnScreenNotification;
import com.skyblockutils.utils.TextUtils;
import com.skyblockutils.utils.TickCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CarryTracker {
    private static final Pattern PRICE_PATTERN = Pattern.compile("^([0-9][0-9.,]*)([kmb]?)$");
    private static final Pattern THOUSANDS_PATTERN = Pattern.compile("^\\d{1,3}(,\\d{3})+(\\.\\d+)?$");
    private static final Pattern TIMER_PATTERN = Pattern.compile("(?:^|\\s)(\\d{1,2}):(\\d{2})(?:\\s|$)");

    private static final int SEARCH_INTERVAL_TICKS = 5;
    private static final int MISSING_TICKS_TO_COMPLETE = 20;
    private static final double MAX_TRACK_DISTANCE_SQ = 40 * 40;
    private static final double BOSS_SEARCH_RADIUS_SQ = 50 * 50;
    private static final long DEATH_WINDOW_MS = 3_000;
    private static final long TIMER_EXPIRY_GRACE_MS = 1_500;
    private static final double TIMER_SEARCH_HORIZONTAL = 1.5;
    private static final double TIMER_SEARCH_VERTICAL = 3.0;

    private static final int HUD_MIN_WIDTH = 160;
    private static final int HUD_PADDING = 6;
    private static final int HUD_CORNER_RADIUS = 5;
    private static final int BAR_HEIGHT = 5;
    private static final int BAR_GAP = 2;
    private static final int CARRY_GAP = 5;
    private static final int BAR_TRACK_COLOR = 0xFF1A1A1A;

    private static final class Carry {
        final String target;
        final Pattern bossPattern;
        final Pattern namePattern;
        int amount;
        BigDecimal price;
        int completed = 0;
        boolean bossSeen = false;
        Entity bossTag = null;
        int missingTicks = 0;
        Vec3 lastBossPos = null;
        long missingSince = 0;
        long lastDeathAt = 0;
        long goneSince = 0;
        int timerSeconds = -1;
        long timerSeenAt = 0;
        float displayedProgress = 0f;

        Carry(String target, int amount, BigDecimal price) {
            this.target = target;
            this.bossPattern = Pattern.compile("(?:^|[^A-Za-z0-9_])" + Pattern.quote(target) + "'s SLAYER BOSS", Pattern.CASE_INSENSITIVE);
            this.namePattern = Pattern.compile("(?:^|[^A-Za-z0-9_])" + Pattern.quote(target) + "(?![A-Za-z0-9_])", Pattern.CASE_INSENSITIVE);
            this.amount = amount;
            this.price = price;
        }

        Carry(String target, int amount, int completed, BigDecimal price) {
            this(target, amount, price);
            this.completed = completed;
            this.displayedProgress = completed / (float) amount;
        }

        void resetBossState() {
            bossSeen = false;
            bossTag = null;
            missingTicks = 0;
            lastBossPos = null;
            missingSince = 0;
            timerSeconds = -1;
            timerSeenAt = 0;
        }

        boolean timerExpired() {
            if (timerSeenAt == 0 || timerSeconds < 0) return false;
            long remaining = timerSeconds * 1000L - (missingSince - timerSeenAt);
            return remaining <= TIMER_EXPIRY_GRACE_MS;
        }

        BigDecimal total() {
            return price.multiply(BigDecimal.valueOf(amount));
        }

        BigDecimal owed() {
            return price.multiply(BigDecimal.valueOf(completed));
        }
    }

    private static final Map<String, Carry> carries = new LinkedHashMap<>();
    private static final List<Carry> SAMPLE = List.of(new Carry("Player", 5, 2, BigDecimal.valueOf(26_000)), new Carry("Teammate", 3, 1, BigDecimal.valueOf(1_200_000)));
    private static ClientLevel lastLevel = null;
    private static int ticks = 0;

    private static String key(String username) {
        return username.toLowerCase(Locale.ROOT);
    }

    public static boolean isHudShowing() {
        return !carries.isEmpty() && StrayersSkyblockUtilsClient.isInSkyblock;
    }

    public static List<String> activeTargets() {
        return carries.values().stream().map(c -> c.target).toList();
    }

    public static void start(String username, int carryAmount, String priceInput) {
        BigDecimal parsed = parsePrice(priceInput);
        if (parsed == null) {
            ModFunctions.sendSystemMessage("§cInvalid price: " + priceInput + " (examples: 26k, 1.2m, 1,2m, 1,200,000)", false);
            return;
        }

        Carry previous = carries.get(key(username));
        if (previous != null) {
            ModFunctions.sendSystemMessage("§eReplaced carry for " + previous.target + " (" + previous.completed + "/" + previous.amount + ")", false);
        }

        Carry carry = new Carry(username, carryAmount, parsed);
        carries.put(key(username), carry);
        if (carries.size() == 1) lastLevel = Minecraft.getInstance().level;

        ModFunctions.sendSystemMessage("§aStarted carrying " + username + ": " + carryAmount + "x at "
                + formatCoins(parsed) + " each (" + formatCoins(carry.total()) + " total)", false);
    }

    public static void stop(String username) {
        if (carries.isEmpty()) {
            ModFunctions.sendSystemMessage("§cYou aren't carrying anyone.", false);
            return;
        }

        Carry carry;
        if (username == null) {
            if (carries.size() > 1) {
                ModFunctions.sendSystemMessage("§cYou're carrying multiple players, use /ssu carry stop <username> ("
                        + String.join(", ", activeTargets()) + ")", false);
                return;
            }
            carry = carries.values().iterator().next();
        } else {
            carry = carries.get(key(username));
            if (carry == null) {
                ModFunctions.sendSystemMessage("§cYou aren't carrying " + username + ".", false);
                return;
            }
        }

        carries.remove(key(carry.target));
        ModFunctions.sendSystemMessage("§cStopped carrying " + carry.target + " (" + carry.completed + "/" + carry.amount + ", "
                + formatCoins(carry.owed()) + " owed)", false);
    }

    public static void reset() {
        carries.clear();
        lastLevel = null;
    }

    public static void handleMessage(String message) {
        if (carries.isEmpty() || !message.startsWith("☠")) return;
        long now = System.currentTimeMillis();
        for (Carry carry : carries.values()) {
            if (carry.namePattern.matcher(message).find()) carry.lastDeathAt = now;
        }
    }

    public static void tick(Minecraft client) {
        if (carries.isEmpty() || client.level == null || client.player == null) return;

        if (client.level != lastLevel) {
            lastLevel = client.level;
            carries.values().forEach(carry -> {
                carry.resetBossState();
                carry.goneSince = 0;
            });
            return;
        }

        long now = System.currentTimeMillis();
        boolean searchNow = ++ticks % SEARCH_INTERVAL_TICKS == 0;
        List<Carry> finished = new ArrayList<>();
        for (Carry carry : carries.values()) {
            if (searchNow) {
                if (isInTab(client, carry)) carry.goneSince = 0;
                else if (carry.goneSince == 0) carry.goneSince = now;
            }

            // Once found, the boss is followed directly. All entities are only searched while looking for it or right after losing it
            Entity boss = null;
            if (isBossTag(client.level, carry)) boss = carry.bossTag;
            else if (searchNow || carry.bossSeen) boss = findBossTag(client.level, carry.bossPattern, carry.bossSeen ? carry.lastBossPos : null);
            carry.bossTag = boss;
            if (boss != null) {
                carry.bossSeen = true;
                carry.missingTicks = 0;
                carry.missingSince = 0;
                carry.lastBossPos = boss.position();
                readTimer(client.level, boss, carry, now);
                continue;
            }

            if (!carry.bossSeen) continue;

            if (carry.lastBossPos != null && client.player.position().distanceToSqr(carry.lastBossPos) > MAX_TRACK_DISTANCE_SQ) {
                carry.resetBossState();
                continue;
            }

            if (carry.missingTicks++ == 0) carry.missingSince = now;
            if (carry.missingTicks < MISSING_TICKS_TO_COMPLETE) continue;

            boolean died = carry.lastDeathAt != 0 && carry.lastDeathAt >= carry.missingSince - DEATH_WINDOW_MS;
            boolean left = carry.goneSince != 0;
            boolean expired = carry.timerExpired();
            carry.resetBossState();
            if (died) {
                carry.lastDeathAt = 0;
                ModFunctions.sendSystemMessage("§c" + carry.target + " died, carry not counted (" + carry.completed + "/" + carry.amount + ")", false);
                continue;
            }
            if (left) {
                ModFunctions.sendSystemMessage("§c" + carry.target + " left the server, carry not counted (" + carry.completed + "/" + carry.amount + ")", false);
                continue;
            }
            if (expired) {
                ModFunctions.sendSystemMessage("§c" + carry.target + "'s boss timer ran out, carry not counted (" + carry.completed + "/" + carry.amount + ")", false);
                continue;
            }
            if (completeCarry(client, carry)) finished.add(carry);
        }

        for (Carry carry : finished) carries.remove(key(carry.target));
    }

    private static boolean isBossTag(ClientLevel level, Carry carry) {
        Entity tag = carry.bossTag;
        if (tag == null || level.getEntity(tag.getId()) != tag) return false;
        if (carry.lastBossPos != null && tag.position().distanceToSqr(carry.lastBossPos) > BOSS_SEARCH_RADIUS_SQ) return false;
        Component name = tag.getCustomName();
        return name != null && carry.bossPattern.matcher(TextUtils.strip(name)).find();
    }

    private static Entity findBossTag(ClientLevel level, Pattern bossPattern, Vec3 near) {
        for (Entity entity : level.entitiesForRendering()) {
            if (near != null && entity.position().distanceToSqr(near) > BOSS_SEARCH_RADIUS_SQ) continue;
            Component name = entity.getCustomName();
            if (name == null) continue;
            String clean = TextUtils.strip(name);
            if (bossPattern.matcher(clean).find()) return entity;
        }
        return null;
    }

    private static boolean isInTab(Minecraft client, Carry carry) {
        ClientPacketListener connection = client.getConnection();
        if (connection == null || connection.getOnlinePlayers().isEmpty()) return true;
        for (PlayerInfo info : connection.getOnlinePlayers()) {
            if (info.getProfile().name().equalsIgnoreCase(carry.target)) return true;
            Component display = info.getTabListDisplayName();
            if (display != null && carry.namePattern.matcher(TextUtils.strip(display)).find()) return true;
        }
        return false;
    }

    private static void readTimer(ClientLevel level, Entity boss, Carry carry, long now) {
        AABB area = boss.getBoundingBox().inflate(TIMER_SEARCH_HORIZONTAL, TIMER_SEARCH_VERTICAL, TIMER_SEARCH_HORIZONTAL);
        Integer best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Entity entity : level.getEntities(null, area)) {
            Component name = entity.getCustomName();
            if (name == null) continue;
            Matcher m = TIMER_PATTERN.matcher(TextUtils.clean(name));
            if (!m.find()) continue;
            double distance = entity.distanceToSqr(boss);
            if (distance >= bestDistance) continue;
            bestDistance = distance;
            best = Integer.parseInt(m.group(1)) * 60 + Integer.parseInt(m.group(2));
        }
        if (best == null) return;
        carry.timerSeconds = best;
        carry.timerSeenAt = now;
    }

    public static void adjust(String username, int delta) {
        Carry carry = carries.get(key(username));
        if (carry == null) {
            ModFunctions.sendSystemMessage("§cYou aren't carrying " + username + ".", false);
            return;
        }

        int updated = Math.clamp(carry.completed + (long) delta, 0, carry.amount);
        if (updated == carry.completed) {
            ModFunctions.sendSystemMessage("§e" + carry.target + " is already at " + carry.completed + "/" + carry.amount, false);
            return;
        }

        carry.completed = updated;
        if (carry.completed >= carry.amount) {
            finishCarry(Minecraft.getInstance(), carry);
            carries.remove(key(carry.target));
            return;
        }
        ModFunctions.sendSystemMessage("§aAdjusted carry for " + carry.target + " (" + carry.completed + "/" + carry.amount + ")", false);
    }

    public static void setAmount(String username, int amount) {
        Carry carry = carries.get(key(username));
        if (carry == null) {
            ModFunctions.sendSystemMessage("§cYou aren't carrying " + username + ".", false);
            return;
        }

        carry.amount = amount;
        if (carry.completed >= carry.amount) {
            carry.completed = carry.amount;
            finishCarry(Minecraft.getInstance(), carry);
            carries.remove(key(carry.target));
            return;
        }
        ModFunctions.sendSystemMessage("§aCarry for " + carry.target + " is now " + carry.completed + "/" + carry.amount
                + " (" + formatCoins(carry.total()) + " total)", false);
    }

    public static void setPrice(String username, String priceInput) {
        Carry carry = carries.get(key(username));
        if (carry == null) {
            ModFunctions.sendSystemMessage("§cYou aren't carrying " + username + ".", false);
            return;
        }

        BigDecimal parsed = parsePrice(priceInput);
        if (parsed == null) {
            ModFunctions.sendSystemMessage("§cInvalid price: " + priceInput + " (examples: 26k, 1.2m, 1,2m, 1,200,000)", false);
            return;
        }

        carry.price = parsed;
        ModFunctions.sendSystemMessage("§aCarry for " + carry.target + " is now " + formatCoins(parsed) + " each ("
                + formatCoins(carry.total()) + " total)", false);
    }

    private static boolean completeCarry(Minecraft client, Carry carry) {
        carry.completed++;

        if (carry.completed < carry.amount) {
            ModFunctions.sendSystemMessage("§aCarry completed for " + carry.target + " (" + carry.completed + "/" + carry.amount + ")", false);
            return false;
        }

        finishCarry(client, carry);
        return true;
    }

    private static void finishCarry(Minecraft client, Carry carry) {
        String owed = formatCoins(carry.total());
        ModFunctions.showTitle(client, Component.literal("COLLECT PAYMENT")
                .withColor(ModStyle.getColor(ModConfig.INSTANCE.colorStyle, ModStyle.ColorType.MAIN)), 60, true);
        OnScreenNotification.builder()
                .title("Carries Completed")
                .subtitle("Finished " + carry.amount + "/" + carry.amount + " carries for " + carry.target + "\nCollect " + owed + " coins")
                .tickTime(200)
                .withSound(false)
                .send();
        ModFunctions.sendSystemMessage("§aAll " + carry.amount + " carries done for " + carry.target + "! Collect §6" + owed + " coins", false);
    }

    public static BigDecimal parsePrice(String input) {
        if (input == null) return null;
        String s = input.trim().toLowerCase().replace(" ", "").replace("_", "");
        if (s.endsWith("coins")) s = s.substring(0, s.length() - 5);

        Matcher m = PRICE_PATTERN.matcher(s);
        if (!m.matches()) return null;

        String number = m.group(1);
        String suffix = m.group(2);

        if (THOUSANDS_PATTERN.matcher(number).matches()) {
            number = number.replace(",", "");
        } else {
            number = number.replace(",", ".");
        }

        if (number.indexOf('.') != number.lastIndexOf('.') || number.endsWith(".")) return null;

        BigDecimal value;
        try {
            value = new BigDecimal(number);
        } catch (NumberFormatException e) {
            return null;
        }

        BigDecimal multiplier = switch (suffix) {
            case "k" -> BigDecimal.valueOf(1_000L);
            case "m" -> BigDecimal.valueOf(1_000_000L);
            case "b" -> BigDecimal.valueOf(1_000_000_000L);
            default -> BigDecimal.ONE;
        };

        value = value.multiply(multiplier).setScale(0, RoundingMode.HALF_UP);
        return value.signum() > 0 ? value : null;
    }

    public static String formatCoins(BigDecimal coins) {
        String[] suffixes = {"", "k", "M", "B", "T"};
        BigDecimal value = coins;
        int index = 0;
        BigDecimal thousand = BigDecimal.valueOf(1000);
        while (value.compareTo(thousand) >= 0 && index < suffixes.length - 1) {
            value = value.divide(thousand, 10, RoundingMode.HALF_UP);
            index++;
        }
        BigDecimal rounded = value.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros();
        return rounded.toPlainString() + suffixes[index];
    }

    public static final HudElement ELEMENT = new HudElement("carry_tracker", "Slayer Carry Tracker") {
        private final List<Option> options = List.of(
                new Option("bars", "Progress bars", () -> true),
                new Option("coins", "Coins owed", () -> true),
                new Option("dodge", "Hide behind SSU HUD", () -> true)
        );

        @Override
        public List<Option> options() {
            return options;
        }

        @Override
        public boolean isEnabled() {
            return ModConfig.INSTANCE.carryTrackerHud;
        }

        @Override
        public HudLayoutEntry defaultLayout() {
            return new HudLayoutEntry(HudLayoutEntry.Anchor.CENTER, HudLayoutEntry.Anchor.START, 0, 0, 1f);
        }

        @Override
        public int minWidth() {
            return 80;
        }

        @Override
        public int maxWidth() {
            return 400;
        }

        @Override
        public int autoWidth(boolean preview) {
            Minecraft mc = Minecraft.getInstance();
            int width = HUD_MIN_WIDTH;
            for (Carry carry : shown(preview)) {
                CarryText text = TEXTS.get(carry);
                width = Math.max(width, mc.font.width(text.header()) + HUD_PADDING * 2);
                if (show("coins")) width = Math.max(width, mc.font.width(text.coins()) + HUD_PADDING * 2);
            }
            return width;
        }

        @Override
        public int height(int width, boolean preview) {
            Minecraft mc = Minecraft.getInstance();
            List<Carry> list = shown(preview);
            int height = HUD_PADDING * 2 + CARRY_GAP * Math.max(0, list.size() - 1);
            for (Carry carry : list) height += carryHeight(mc, carry, width);
            return height;
        }

        @Override
        public boolean isActive() {
            if (!isHudShowing()) return true;
            if (!show("dodge") || !HudManager.isShowing(SsuHud.ELEMENT)) return false;
            return HudManager.bounds(SsuHud.ELEMENT, false).intersects(HudManager.bounds(this, false));
        }

        @Override
        public void render(HudContext ctx) {
            renderHud(ctx);
        }
    };

    private static List<Carry> shown(boolean preview) {
        if (preview && carries.isEmpty()) return SAMPLE;
        return new ArrayList<>(carries.values());
    }

    private record CarryText(Component header, Component coins) {
    }

    private record HeaderKey(Carry carry, int width) {
    }

    private static final TickCache<Carry, CarryText> TEXTS = new TickCache<>(carry -> new CarryText(header(carry), coins(carry)));
    private static final TickCache<HeaderKey, List<FormattedCharSequence>> HEADER_LINES = new TickCache<>(key ->
            Minecraft.getInstance().font.split(TEXTS.get(key.carry()).header(), Math.max(1, key.width() - HUD_PADDING * 2)));

    private static int carryHeight(Minecraft mc, Carry carry, int width) {
        int lines = Math.max(1, HEADER_LINES.get(new HeaderKey(carry, width)).size());
        if (ELEMENT.show("coins")) lines++;
        return lines * (mc.font.lineHeight + 1) + (ELEMENT.show("bars") ? BAR_GAP + BAR_HEIGHT : 0);
    }

    private static Component header(Carry carry) {
        int text = ModStyle.getColor(ModConfig.INSTANCE.colorStyle, ModStyle.ColorType.TEXT);
        return Component.empty()
                .append(Component.literal("Carrying ").withColor(ModStyle.COLOR_TITLE))
                .append(Component.literal(carry.target).withColor(text))
                .append(Component.literal(" - ").withColor(ModStyle.COLOR_SUBTITLE))
                .append(Component.literal(carry.completed + "/" + carry.amount).withColor(ModStyle.COLOR_TITLE));
    }

    private static Component coins(Carry carry) {
        return Component.empty()
                .append(Component.literal("Owed ").withColor(ModStyle.COLOR_SUBTITLE))
                .append(Component.literal(formatCoins(carry.owed())).withColor(0xFFFFAA00))
                .append(Component.literal(" / " + formatCoins(carry.total())).withColor(ModStyle.COLOR_SUBTITLE));
    }

    private static void renderHud(HudContext ctx) {
        ModStyle.ColorStyle style = ModConfig.INSTANCE.colorStyle;
        int accent = ModStyle.getColor(style, ModStyle.ColorType.MAIN);
        int gradStart = 0xFF000000 | ModStyle.getColor(style, ModStyle.ColorType.TITLE_START);
        int gradEnd = 0xFF000000 | ModStyle.getColor(style, ModStyle.ColorType.TITLE_END);

        ctx.panel(0, 0, ctx.width, ctx.height, HUD_CORNER_RADIUS, ModStyle.COLOR_BACKGROUND, accent);

        int lineStep = ctx.font.lineHeight + 1;
        int barX1 = HUD_PADDING;
        int barX2 = ctx.width - HUD_PADDING;
        int barWidth = barX2 - barX1;
        int y = HUD_PADDING;
        boolean bars = ELEMENT.show("bars");
        boolean coins = ELEMENT.show("coins");

        for (Carry carry : shown(ctx.preview)) {
            for (FormattedCharSequence line : HEADER_LINES.get(new HeaderKey(carry, ctx.width))) {
                ctx.text(line, ctx.width / 2 - ctx.font.width(line) / 2, y, 0xFFFFFFFF, true);
                y += lineStep;
            }
            if (coins) {
                Component line = TEXTS.get(carry).coins();
                ctx.text(line, ctx.width / 2 - ctx.font.width(line) / 2, y, 0xFFFFFFFF, true);
                y += lineStep;
            }
            if (!bars) {
                y += CARRY_GAP;
                continue;
            }

            y += BAR_GAP;
            float target = carry.amount <= 0 ? 0f : Math.min(1f, carry.completed / (float) carry.amount);
            carry.displayedProgress += (target - carry.displayedProgress) * 0.15f;
            if (Math.abs(target - carry.displayedProgress) < 0.001f) carry.displayedProgress = target;

            ctx.fill(barX1, y, barX2, y + BAR_HEIGHT, BAR_TRACK_COLOR);
            int filled = Math.round(barWidth * carry.displayedProgress);
            for (int i = 0; i < filled; i++) {
                float t = barWidth <= 1 ? 0f : i / (float) (barWidth - 1);
                ctx.fill(barX1 + i, y, barX1 + i + 1, y + BAR_HEIGHT, lerpColor(gradStart, gradEnd, t));
            }
            y += BAR_HEIGHT + CARRY_GAP;
        }
    }

    private static int lerpColor(int a, int b, float t) {
        int aa = (a >>> 24) & 0xFF, ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF, br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        int ra = Math.round(aa + (ba - aa) * t);
        int rr = Math.round(ar + (br - ar) * t);
        int rg = Math.round(ag + (bg - ag) * t);
        int rb = Math.round(ab + (bb - ab) * t);
        return (ra << 24) | (rr << 16) | (rg << 8) | rb;
    }
}