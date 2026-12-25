package com.skyblockutils.features;

import com.skyblockutils.config.ModConfig;
import com.skyblockutils.hypixel.HypixelLocation;
import com.skyblockutils.utils.OnScreenNotification;
import com.skyblockutils.utils.SideBarUtils;
import com.skyblockutils.utils.TextUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.GameType;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DailyReminders {
    public enum ReminderType {
        ISLE, COMMISSIONS, MATRIARCH, EXPERIMENTS
    }

    private static final ZoneId EST_ZONE = ZoneId.of("America/New_York");

    private static final Comparator<PlayerInfo> TAB_ORDER = Comparator.<PlayerInfo>comparingInt(p -> -p.getTabListOrder())
            .thenComparingInt(p -> p.getGameMode() == GameType.SPECTATOR ? 1 : 0)
            .thenComparing(p -> p.getTeam() != null ? p.getTeam().getName() : "", String::compareToIgnoreCase)
            .thenComparing(p -> p.getProfile().name(), String::compareToIgnoreCase);

    private static final Map<ReminderType, List<String>> dailyLocationMap = new HashMap<>();
    private static final Set<ReminderType> alreadyReminded = new HashSet<>();

    private static final String TABLE_READY = "Click to open!";
    private static final String TABLE_COOLDOWN = "On cooldown for ";
    private static final Pattern DURATION_PART = Pattern.compile("(\\d+)\\s*([dhms])[a-z]*", Pattern.CASE_INSENSITIVE);
    private static final long DISPLAY_DELAY_MS = 60_000;
    private static final double TABLE_RANGE = 32;

    private static boolean matriarchSeenAvailable = false;

    public static void init() {
        dailyLocationMap.put(ReminderType.ISLE, List.of("Crimson Isle"));
        dailyLocationMap.put(ReminderType.COMMISSIONS, List.of("Dwarven Mines", "Crystal Hollows", "Glacite Mineshafts"));
    }

    public static void tick(Minecraft client) {
        String location = HypixelLocation.isInMineshaft() ? "Glacite Mineshafts" : HypixelLocation.map();

        if (client.level == null) return;

        for (Map.Entry<ReminderType, List<String>> entry : dailyLocationMap.entrySet()) {
            ReminderType type = entry.getKey();
            List<String> locations = entry.getValue();

            if (locations.contains(location) && !ModConfig.INSTANCE.completedTypes.contains(type)) {
                if (!alreadyReminded.contains(type) && !ModConfig.INSTANCE.disabledTypes.contains(type)) {
                    alreadyReminded.add(type);

                    if (ModConfig.INSTANCE.dailyReminders) sendReminder(client, type);
                }

                if (type == ReminderType.ISLE && client.level.getGameTime() % 100 == 0) {
                    List<String> factionQuestLines = getFactionQuestLines(client);
                    int completedQuests = factionQuestLines.stream().filter(q -> q.contains("✔")).toList().size();
                    if (completedQuests == 5) {
                        ModConfig.INSTANCE.completedTypes.add(type);
                        ModConfig.save();

                        if (ModConfig.INSTANCE.dailyReminders) OnScreenNotification.builder()
                                .title("Isle Quests Completed!")
                                .subtitle("You've completed your daily isle quests. Don't forget to claim your rewards at the town board!")
                                .withSound(true)
                                .tickTime(60)
                                .send();
                    }
                    continue;
                }

                if (type == ReminderType.COMMISSIONS) {
                    if (!(client.gui.screen() instanceof AbstractContainerScreen<?> containerScreen)) continue;
                    if (!containerScreen.getTitle().getString().contains("Commissions")) continue;

                    for (Slot slot : containerScreen.getMenu().slots) {
                        ItemStack stack = slot.getItem();
                        if (stack.isEmpty() || stack.getItem() != Items.WRITABLE_BOOK) continue;

                        String name = stack.getHoverName().getString();
                        if (!name.matches("Commission #\\d+")) continue;

                        ItemLore lore = stack.get(DataComponents.LORE);
                        boolean hasDailyBonus = lore != null && lore.lines().stream()
                                .anyMatch(line -> line.getString().contains("(Daily Bonus)"));

                        if (!hasDailyBonus) {
                            ModConfig.INSTANCE.completedTypes.add(type);
                            ModConfig.save();

                            if (ModConfig.INSTANCE.dailyReminders) OnScreenNotification.builder()
                                    .title("Commissions Completed!")
                                    .subtitle("You've completed your daily commissions.")
                                    .withSound(true)
                                    .tickTime(60)
                                    .send();
                        }
                        break;
                    }
                }
            }
        }

        if (client.level.getGameTime() % 20 != 0) return;
        resetAfterMidnight();
        if ("Crimson Isle".equals(location)) tickMatriarch(client);
        if (HypixelLocation.isOnPrivateIsland() && SideBarUtils.location.equals("Your Island")) tickExperiments(client);
    }

    private static void tickMatriarch(Minecraft client) {
        String status = getMatriarchStatus(client);
        if (status.contains("Available")) {
            matriarchSeenAvailable = true;
            markReady(ReminderType.MATRIARCH);
            if (alreadyReminded.add(ReminderType.MATRIARCH) && ModConfig.INSTANCE.dailyReminders) {
                sendReminder(client, ReminderType.MATRIARCH);
            }
            return;
        }

        if (!markCooldown(ReminderType.MATRIARCH, status.substring(status.indexOf(':') + 1))) return;
        if (matriarchSeenAvailable && ModConfig.INSTANCE.dailyReminders) OnScreenNotification.builder()
                .title("Matriarch Completed!")
                .subtitle("You've completed your daily Matriarch!")
                .withSound(true)
                .tickTime(60)
                .send();
        matriarchSeenAvailable = false;
    }

    private static void tickExperiments(Minecraft client) {
        if (alreadyReminded.add(ReminderType.EXPERIMENTS) && isReady(ReminderType.EXPERIMENTS) && ModConfig.INSTANCE.dailyReminders) {
            sendReminder(client, ReminderType.EXPERIMENTS);
        }

        String status = getExperimentsStatus(client);
        if (status.equals(TABLE_READY)) markReady(ReminderType.EXPERIMENTS);
        else if (status.startsWith(TABLE_COOLDOWN)) markCooldown(ReminderType.EXPERIMENTS, status.substring(TABLE_COOLDOWN.length()));
    }

    private static void markReady(ReminderType type) {
        long now = System.currentTimeMillis();
        long readyAt = readyAt(type);
        if (readyAt == 0 || readyAt > now) saveReadyAt(type, now);
    }

    private static boolean markCooldown(ReminderType type, String remaining) {
        long shown = 0;
        long unit = 0;
        Matcher matcher = DURATION_PART.matcher(remaining);
        while (matcher.find()) {
            unit = switch (matcher.group(2).toLowerCase(Locale.ROOT)) {
                case "d" -> TimeUnit.DAYS.toMillis(1);
                case "h" -> TimeUnit.HOURS.toMillis(1);
                case "m" -> TimeUnit.MINUTES.toMillis(1);
                default -> TimeUnit.SECONDS.toMillis(1);
            };
            shown += Long.parseLong(matcher.group(1)) * unit;
        }
        if (unit == 0) return false;

        long now = System.currentTimeMillis();
        long latest = now + shown + unit;
        long earliest = now + shown - Math.min(unit, DISPLAY_DELAY_MS);
        long readyAt = readyAt(type);
        if (readyAt < earliest || readyAt > latest) saveReadyAt(type, latest);
        return true;
    }

    private static boolean resetsAtMidnight(ReminderType type) {
        return type == ReminderType.ISLE || type == ReminderType.COMMISSIONS;
    }

    private static long readyAt(ReminderType type) {
        return ModConfig.INSTANCE.dailyReadyAt.getOrDefault(type, 0L);
    }

    private static void saveReadyAt(ReminderType type, long readyAt) {
        ModConfig.INSTANCE.dailyReadyAt.put(type, readyAt);
        ModConfig.save();
    }

    private static boolean isReady(ReminderType type) {
        long readyAt = readyAt(type);
        return readyAt != 0 && readyAt <= System.currentTimeMillis();
    }

    private static String getExperimentsStatus(Minecraft client) {
        if (client.level == null || client.player == null) return "";

        List<Entity> labels = client.level.getEntitiesOfClass(Entity.class, client.player.getBoundingBox().inflate(TABLE_RANGE),
                entity -> entity instanceof ArmorStand || entity instanceof Display.TextDisplay);
        for (Entity title : labels) {
            if (!labelText(title).toUpperCase(Locale.ROOT).contains("EXPERIMENTATION TABLE")) continue;
            for (Entity label : labels) {
                if (label.distanceToSqr(title) > 1) continue;
                for (String line : labelText(label).split("\n")) {
                    String text = line.trim();
                    if (text.equals(TABLE_READY) || text.startsWith(TABLE_COOLDOWN)) return text;
                }
            }
        }
        return "";
    }

    private static String labelText(Entity entity) {
        return TextUtils.clean(entity instanceof Display.TextDisplay display ? display.getText() : entity.getName());
    }

    public static String status(ReminderType type) {
        if (resetsAtMidnight(type)) {
            return ModConfig.INSTANCE.completedTypes.contains(type) ? "§aCompleted" : "§cIncomplete";
        }
        long readyAt = readyAt(type);
        if (readyAt == 0) return "§7Unknown";
        if (isReady(type)) return "§cIncomplete";
        long minutes = TimeUnit.MILLISECONDS.toMinutes(readyAt - System.currentTimeMillis()) + 1;
        return "§aCompleted §7(" + (minutes >= 60 ? minutes / 60 + "h " : "") + minutes % 60 + "m)";
    }

    private static List<String> getFactionQuestLines(Minecraft client) {
        if (client.player == null) return List.of();

        List<PlayerInfo> entries = client.player.connection.getListedOnlinePlayers().stream()
                .sorted(TAB_ORDER)
                .toList();

        List<String> lines = entries.stream()
                .map(info -> {
                    Component display = info.getTabListDisplayName() != null
                            ? info.getTabListDisplayName()
                            : Component.literal(info.getProfile().name());
                    return display.getString();
                })
                .toList();

        int headerIndex = -1;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).contains("Faction Quests:")) {
                headerIndex = i;
                break;
            }
        }

        if (headerIndex == -1) return List.of();

        int from = headerIndex + 1;
        int to = Math.min(from + 5, lines.size());
        return lines.subList(from, to);
    }

    private static String getMatriarchStatus(Minecraft client) {
        if (client.player == null) return "";

        List<PlayerInfo> entries = client.player.connection.getListedOnlinePlayers().stream()
                .sorted(TAB_ORDER)
                .toList();

        return entries.stream()
                .map(info -> {
                    Component display = info.getTabListDisplayName() != null
                            ? info.getTabListDisplayName()
                            : Component.literal(info.getProfile().name());
                    return display.getString();
                })
                .filter(l -> l.contains("Matriarch:"))
                .findFirst()
                .orElse("");
    }

    public static void disable(ReminderType type) {
        if (!ModConfig.INSTANCE.disabledTypes.contains(type)) ModConfig.INSTANCE.disabledTypes.add(type);
        ModConfig.save();
    }

    private static void sendReminder(Minecraft client, ReminderType type) {
        if (client.player == null) return;

        if (ModConfig.INSTANCE.disabledTypes.contains(type) || ModConfig.INSTANCE.completedTypes.contains(type) && resetsAtMidnight(type)) return;

        String messageToSend = switch (type) {
            case ISLE -> "You haven't completed your isle dailies! ";
            case COMMISSIONS -> "You haven't completed your daily commissions! ";
            case MATRIARCH -> "Don't forget to grab your heavy pearls from the Matriarch! ";
            case EXPERIMENTS -> "Your experiments are ready! ";
        };

        OnScreenNotification.builder()
                .title("Daily Reminder")
                .subtitle(messageToSend)
                .tickTime(200)
                .withSound(true)
                .metadata(type)
                .send();
    }

    public static void reset() {
        alreadyReminded.clear();
        matriarchSeenAvailable = false;

        resetAfterMidnight();
    }

    private static void resetAfterMidnight() {
        ZonedDateTime nowEst = ZonedDateTime.now(EST_ZONE).minusMinutes(1);
        ZonedDateTime lastResetEst = ModConfig.INSTANCE.lastReset.toInstant().atZone(EST_ZONE);
        if (nowEst.toLocalDate().isAfter(lastResetEst.toLocalDate())) dailyReset();
    }

    public static void dailyReset() {
        ModConfig.INSTANCE.lastReset = new Date(System.currentTimeMillis());
        ModConfig.INSTANCE.disabledTypes.clear();
        ModConfig.INSTANCE.completedTypes.clear();
        ModConfig.save();
    }
}