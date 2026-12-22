package com.skyblockutils.utils;

import com.skyblockutils.compat.controller.ControllerText;
import com.skyblockutils.compat.controller.ControllerScreen;
import com.skyblockutils.compat.controller.ControllerSupport;
import com.skyblockutils.compat.controller.ControllerSupport.Glyph;
import com.skyblockutils.config.ModConfig;
import com.skyblockutils.features.DailyReminders;
import com.skyblockutils.features.browser.InGameBrowser;
import com.skyblockutils.features.party.PartyInfo;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class OnScreenNotification {
    private static final int WIDTH = 120;
    private static final int MARGIN = 2;
    private static final int PADDING = 5;
    private static final int CORNER_RADIUS = 4;
    private static final int DIVIDER_HEIGHT = 1;
    private static final int DIVIDER_MARGIN = 2;
    private static final int DIVIDER_SPACE = DIVIDER_HEIGHT + DIVIDER_MARGIN * 2;

    private static final int SCREEN_MARGIN_X = 3;
    private static final int SCREEN_MARGIN_Y = 3;

    private static final float TEXT_SCALE = 0.8f;

    private static final int INVITE_EXPIRE_TICKS = 100;
    private static final String EXPIRED_TITLE = "Invite Expired";
    private static final int ERROR_ACCENT_COLOR = 0xFF5555;
    private static final int ERROR_BACKGROUND_COLOR = 0x3a1414;
    private static final int BACKGROUND_COLOR = 0x1a1a1a;

    private static final List<String> HOVER_TEXT = List.of("Right click to dismiss", "Middle click to copy");
    private static final List<Component> ALREADY_IN_PARTY_TEXT = List.of(Component.literal("Already in a party"));
    private static final List<Component> COPIED_TEXT = List.of(Component.literal("Copied ✓"));

    private static final int MENU_ROW = 13;
    private static final int MENU_PAD = 3;
    private static final int MENU_GAP = 3;
    private static final int MENU_HOVER = 0x40FFFFFF;
    private static final int MENU_SELECTED = 0x60FFFFFF;
    private static final int MENU_HINT_COLOR = 0xFF999999;

    private record MenuEntry(String label, Consumer<Notification> action) {
    }

    private static Notification menuFor;
    private static List<MenuEntry> menuEntries = List.of();
    private static boolean menuFocused;
    private static int menuSelected;
    private static int menuX;
    private static int menuY;
    private static int menuW;

    private static class Notification {
        String title;
        String subtitle;
        int ticks;
        int maxTicks;
        int height;
        int x, y;
        int titleColor;
        boolean copied = false;
        long copiedTimestamp = 0;
        boolean error = false;
        long errorTimestamp = 0;
        Object metadata = null;

        Notification(String title, String subtitle, int tickTime, int titleColor, Object metadata) {
            this.title = title;
            this.subtitle = subtitle;
            this.ticks = tickTime;
            this.maxTicks = tickTime;
            this.height = calculateHeight(title, subtitle);
            this.titleColor = titleColor;
            this.metadata = metadata;
        }

        private int calculateHeight(String title, String subtitle) {
            int lineStep = scaledLineStep();
            int titleLines = wrapText(title).size();
            int subtitleLines = wrapText(subtitle).size();
            return titleLines * lineStep + DIVIDER_SPACE + subtitleLines * lineStep + PADDING * 2;
        }

        boolean isClicked(int mouseX, int mouseY) {
            return mouseX >= x && mouseX <= x + WIDTH && mouseY >= y && mouseY <= y + height;
        }

        boolean isPartyInvite() {
            return title.contains("PARTY INVITE");
        }

        boolean isExpiredInvite() {
            return isPartyInvite() && ticks <= INVITE_EXPIRE_TICKS;
        }

        String inviter() {
            return subtitle.split(" ")[0];
        }

        String displayTitle() {
            return isExpiredInvite() ? EXPIRED_TITLE : title;
        }

        int displayTitleColor() {
            return isExpiredInvite() ? ERROR_ACCENT_COLOR : titleColor;
        }

        int backgroundColor() {
            return isExpiredInvite() ? ERROR_BACKGROUND_COLOR : BACKGROUND_COLOR;
        }
    }

    private static final Queue<Notification> notifications = new LinkedList<>();
    private static final List<Notification> previewSamples = new ArrayList<>();
    private static boolean previewing;

    public static final float MIN_SCALE = 0.5f;
    public static final float MAX_SCALE = 2f;

    public static float scale() {
        return Math.clamp(ModConfig.INSTANCE.notificationScale, MIN_SCALE, MAX_SCALE);
    }

    public static void setPreview(boolean preview) {
        if (preview && previewSamples.isEmpty()) {
            int color = ModStyle.getColor(ModConfig.INSTANCE.colorStyle, ModStyle.ColorType.TITLE_END) & 0xFFFFFF;
            previewSamples.add(new Notification("Notification Preview", "This is how big SSU notifications will be", Integer.MAX_VALUE, color, null));
            previewSamples.add(new Notification("Another One", "They stack upwards from the bottom right corner", Integer.MAX_VALUE, color, null));
        }
        previewing = preview;
    }

    private static List<Notification> shown() {
        if (!previewing) return new ArrayList<>(notifications);
        List<Notification> list = new ArrayList<>(notifications);
        list.addAll(previewSamples);
        return list;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String title = "";
        private String subtitle = "";
        private int tickTime = 60;
        private boolean withSound = false;
        private int titleColor = 0xFFFFFF;
        private Object metadata = null;

        public Builder title(String title) {
            this.title = title;
            this.titleColor = ModStyle.getColor(ModConfig.INSTANCE.colorStyle, ModStyle.ColorType.TITLE_END) & 0xFFFFFF;
            return this;
        }

        public Builder title(Component title) {
            this.title = toLegacyString(title);
            this.titleColor = 0xFFFFFF;
            return this;
        }

        public Builder subtitle(String subtitle) {
            this.subtitle = subtitle;
            return this;
        }

        public Builder subtitle(Component subtitle) {
            this.subtitle = toLegacyString(subtitle);
            return this;
        }

        public Builder subtitle(List<?> lines) {
            StringBuilder sb = new StringBuilder();
            boolean first = true;

            for (Object line : lines) {
                String text = line instanceof Component c ? toLegacyString(c) : line.toString();
                if (text.isBlank()) continue;

                if (!first) sb.append("\n");
                sb.append(text);
                first = false;
            }

            this.subtitle = sb.toString();
            return this;
        }

        public Builder tickTime(int tickTime) {
            this.tickTime = tickTime;
            return this;
        }

        public Builder withSound(boolean withSound) {
            this.withSound = withSound;
            return this;
        }

        public Builder metadata(Object metadata) {
            this.metadata = metadata;
            return this;
        }

        public void send() {
            Minecraft mc = Minecraft.getInstance();
            mc.execute(() -> {
                notifications.add(new Notification(title, subtitle, tickTime, titleColor, metadata));
                ControllerSupport.rumble(title.contains("PARTY INVITE") ? ControllerSupport.Rumble.PARTY_INVITE
                        : title.contains("Carries Completed") ? ControllerSupport.Rumble.CARRY_DONE
                        : ControllerSupport.Rumble.NOTIFICATION);

                if (withSound && mc.player != null) {
                    mc.player.playSound(SoundEvents.NOTE_BLOCK_IRON_XYLOPHONE.value());
                }
            });
        }
    }

    public static void tick() {
        boolean frozen = Minecraft.getInstance().gui.screen() instanceof NotificationScreen;
        notifications.removeIf(n -> n.ticks <= 0);
        for (Notification n : notifications) {
            if (frozen || n == menuFor) n.ticks = Math.max(n.ticks, 20);
            else n.ticks--;
        }
        if (menuFor != null && !notifications.contains(menuFor)) closeMenu();
    }

    public static boolean doesNotHaveNotifications() {
        return notifications.isEmpty();
    }

    public static final Object CONTROLLER_NOTICE = new Object();

    public record Link(String site, String url) {
    }

    private static boolean hasAction(Notification notif) {
        return notif.isPartyInvite() || notif.title.contains("Daily Reminder") || notif.title.contains("Boop") || notif.metadata == CONTROLLER_NOTICE || notif.metadata instanceof Link;
    }

    private static String actionLabel(Notification notif) {
        if (notif.isExpiredInvite()) return "Invite " + ChatFormatting.stripFormatting(notif.inviter());
        if (notif.isPartyInvite()) return "Join party";
        if (notif.title.contains("Daily Reminder")) return "Ignore for the day";
        if (notif.title.contains("Boop")) return "Party them";
        if (notif.metadata == CONTROLLER_NOTICE) return "Don't show again";
        if (notif.metadata instanceof Link link) return "Open " + link.site();
        return null;
    }

    private static void openMenu(Notification notif, boolean focused) {
        List<MenuEntry> entries = new ArrayList<>();
        if (hasAction(notif)) entries.add(new MenuEntry(actionLabel(notif), OnScreenNotification::proceed));
        entries.add(new MenuEntry("Dismiss", notifications::remove));
        entries.add(new MenuEntry("Copy text", OnScreenNotification::copy));
        menuFor = notif;
        menuEntries = entries;
        menuFocused = focused;
        menuSelected = 0;
    }

    public static void closeMenu() {
        menuFor = null;
        menuEntries = List.of();
        menuFocused = false;
    }

    public static boolean menuOpen() {
        return menuFor != null;
    }

    public static boolean focusedMenuOpen() {
        return menuFor != null && menuFocused;
    }

    public static void toggleFocusedMenu() {
        if (focusedMenuOpen()) {
            closeMenu();
            return;
        }
        Notification first = notifications.peek();
        if (first != null) openMenu(first, true);
    }

    public static void moveSelection(int direction) {
        if (menuFor == null || menuEntries.isEmpty()) return;
        menuSelected = Math.floorMod(menuSelected + direction, menuEntries.size());
    }

    public static void switchNotification(int direction) {
        if (menuFor == null) return;
        List<Notification> list = new ArrayList<>(notifications);
        int index = list.indexOf(menuFor);
        if (index < 0 || list.size() < 2) return;
        openMenu(list.get(Math.floorMod(index + direction, list.size())), menuFocused);
    }

    public static void confirmSelection() {
        if (menuFor == null || menuEntries.isEmpty()) return;
        run(menuEntries.get(Math.clamp(menuSelected, 0, menuEntries.size() - 1)));
    }

    private static void run(MenuEntry entry) {
        Notification notif = menuFor;
        closeMenu();
        entry.action().accept(notif);
    }

    private static void copy(Notification notif) {
        ClipboardUtils.copyTextToClipboard(notif.subtitle.replaceAll("\n", " "));
        notif.copied = true;
        notif.copiedTimestamp = System.currentTimeMillis();
    }

    private static void proceed(Notification notif) {
        Minecraft client = Minecraft.getInstance();
        if (notif.isExpiredInvite()) {
            if (client.getConnection() == null) return;
            client.getConnection().sendCommand("party invite " + ChatFormatting.stripFormatting(notif.inviter()));
            notifications.remove(notif);
        } else if (notif.isPartyInvite()) {
            if (PartyInfo.hasParty()) {
                notif.error = true;
                notif.errorTimestamp = System.currentTimeMillis();
            } else {
                if (client.player != null) client.player.connection.sendChat("/p accept " + notif.inviter());
                notifications.remove(notif);
            }
        } else if (notif.title.contains("Daily Reminder")) {
            DailyReminders.disable((DailyReminders.ReminderType) notif.metadata);
            notifications.remove(notif);
        } else if (notif.title.contains("Boop")) {
            if (client.getConnection() == null) return;
            client.getConnection().sendCommand("party invite " + notif.inviter());
            notifications.remove(notif);
        } else if (notif.metadata == CONTROLLER_NOTICE) {
            ModConfig.INSTANCE.controllerDetectNotice = false;
            ModConfig.save();
            notifications.remove(notif);
        } else if (notif.metadata instanceof Link link) {
            InGameBrowser.openExternal(link.url());
            notifications.remove(notif);
        } else {
            notifications.remove(notif);
        }
    }

    public static void snapPoints(ControllerScreen.SnapSink sink) {
        float scale = scale();
        if (menuFor != null) {
            for (int i = 0; i < menuEntries.size(); i++) {
                sink.accept(Math.round((menuX + menuW / 2f) * scale), Math.round((menuY + MENU_PAD + i * MENU_ROW + MENU_ROW / 2f) * scale), Math.round(MENU_ROW / 2f * scale));
            }
            return;
        }
        for (Notification notif : notifications) {
            sink.accept(Math.round((notif.x + WIDTH / 2f) * scale), Math.round((notif.y + notif.height / 2f) * scale), Math.round(notif.height / 2f * scale));
        }
    }

    public static void render(GuiGraphicsExtractor context, int screenWidth, int screenHeight) {
        if (Minecraft.getInstance().level == null) return;
        float scale = scale();
        context.pose().pushMatrix();
        context.pose().scale(scale, scale);
        renderScaled(context, (int) Math.floor(screenWidth / scale), (int) Math.floor(screenHeight / scale));
        context.pose().popMatrix();
    }

    private static void renderScaled(GuiGraphicsExtractor context, int screenWidth, int screenHeight) {
        boolean legacy = ModConfig.INSTANCE.notificationStyle == ModStyle.NotificationStyle.LEGACY;
        if (legacy) {
            renderLegacy(context, screenWidth, screenHeight);
        } else {
            renderRounded(context, screenWidth, screenHeight);
        }
        if (shown().isEmpty()) return;
        if (menuFor != null && notifications.contains(menuFor)) renderMenu(context, screenHeight, legacy);
        else if (ControllerSupport.active()) renderControllerHint(context, screenWidth);
    }

    private static double mouseX(Minecraft mc) {
        return mc.mouseHandler.xpos() * mc.getWindow().getGuiScaledWidth() / mc.getWindow().getWidth() / scale();
    }

    private static double mouseY(Minecraft mc) {
        return mc.mouseHandler.ypos() * mc.getWindow().getGuiScaledHeight() / mc.getWindow().getHeight() / scale();
    }

    private static List<Component> menuHints() {
        List<Component> hints = new ArrayList<>();
        if (!menuFocused) return hints;
        hints.add(ControllerSupport.line(Glyph.MENU_CONFIRM, " Select  ", Glyph.MENU_BACK, " Close"));
        if (notifications.size() > 1) hints.add(ControllerSupport.line(Glyph.MENU_PREVIOUS, Glyph.MENU_NEXT, " Other notification"));
        return hints;
    }

    private static void renderMenu(GuiGraphicsExtractor context, int screenHeight, boolean legacy) {
        Minecraft mc = Minecraft.getInstance();
        List<Component> hints = menuHints();
        int width = 0;
        for (MenuEntry entry : menuEntries) width = Math.max(width, mc.font.width(entry.label()));
        for (Component hint : hints) width = Math.max(width, Math.round(ControllerText.width(mc.font, hint) * TEXT_SCALE));
        menuW = width + MENU_PAD * 2 + 6;
        int height = menuEntries.size() * MENU_ROW + MENU_PAD * 2 + hints.size() * scaledLineStep() + (hints.isEmpty() ? 0 : 2);
        menuX = Math.max(2, menuFor.x - menuW - MENU_GAP);
        menuY = Math.clamp(menuFor.y, 2, Math.max(2, screenHeight - height - SCREEN_MARGIN_Y));

        int accent = 0xFF000000 | (menuFor.isExpiredInvite() ? ERROR_ACCENT_COLOR : ModStyle.getColor(ModConfig.INSTANCE.colorStyle, ModStyle.ColorType.MAIN));
        context.nextStratum();
        if (legacy) {
            context.fill(menuX, menuY, menuX + menuW, menuY + height, 0xF0000000 | BACKGROUND_COLOR);
            context.fill(menuX, menuY, menuX + menuW, menuY + 2, accent);
        } else {
            fillRounded(context, menuX, menuY, menuX + menuW, menuY + height, accent, CORNER_RADIUS);
            fillRounded(context, menuX + 1, menuY + 1, menuX + menuW - 1, menuY + height - 1, 0xF0000000 | BACKGROUND_COLOR, Math.max(0, CORNER_RADIUS - 1));
        }

        int hovered = mc.gui.screen() != null && !menuFocused ? menuIndexAt(mouseX(mc), mouseY(mc)) : -1;
        int y = menuY + MENU_PAD;
        for (int i = 0; i < menuEntries.size(); i++) {
            boolean selected = menuFocused && i == menuSelected;
            if (selected || i == hovered) context.fill(menuX + 1, y, menuX + menuW - 1, y + MENU_ROW, selected ? MENU_SELECTED : MENU_HOVER);
            int color = i == 0 && hasAction(menuFor) ? accent : 0xFFFFFFFF;
            context.text(mc.font, menuEntries.get(i).label(), menuX + MENU_PAD + 3, y + (MENU_ROW - 8) / 2, color, true);
            y += MENU_ROW;
        }
        y += 2;
        for (Component hint : hints) {
            drawScaledText(context, mc, hint, menuX + MENU_PAD + 3, y, MENU_HINT_COLOR);
            y += scaledLineStep();
        }
    }

    private static void renderControllerHint(GuiGraphicsExtractor context, int screenWidth) {
        Minecraft mc = Minecraft.getInstance();
        int top = Integer.MAX_VALUE;
        for (Notification notif : shown()) top = Math.min(top, notif.y);
        Component hint = ControllerSupport.line(Glyph.NOTIFICATIONS, " Options");
        int width = Math.round(ControllerText.width(mc.font, hint) * TEXT_SCALE);
        drawScaledText(context, mc, hint, screenWidth - SCREEN_MARGIN_X - width, top - scaledLineStep() - 1, 0xFFFFFFFF);
    }

    private static int menuIndexAt(double mouseX, double mouseY) {
        if (menuFor == null || mouseX < menuX || mouseX >= menuX + menuW) return -1;
        int index = (int) Math.floor((mouseY - menuY - MENU_PAD) / MENU_ROW);
        return mouseY >= menuY + MENU_PAD && index < menuEntries.size() ? index : -1;
    }

    private static List<Component> hoverTextFor(Notification notif) {
        if (ControllerSupport.active()) return List.of(ControllerSupport.line(Glyph.NOTIFICATIONS, " for options"));
        Stream<String> lines;
        if (notif.isExpiredInvite()) {
            lines = Stream.concat(Stream.of("Click to invite " + ChatFormatting.stripFormatting(notif.inviter())), HOVER_TEXT.stream());
        } else if (notif.isPartyInvite()) {
            lines = Stream.concat(Stream.of("Click to join"), HOVER_TEXT.stream());
        } else if (notif.title.contains("Daily Reminder")) {
            lines = Stream.concat(Stream.of("Click to ignore for the day"), HOVER_TEXT.stream());
        } else if (notif.title.contains("Boop")) {
            lines = Stream.concat(Stream.of("Click to party them"), HOVER_TEXT.stream());
        } else {
            lines = notif.metadata instanceof Link link
                    ? Stream.concat(Stream.of("Click to open " + link.site()), HOVER_TEXT.stream())
                    : HOVER_TEXT.stream();
        }
        return lines.<Component>map(Component::literal).toList();
    }

    private static void renderLegacy(GuiGraphicsExtractor context, int screenWidth, int screenHeight) {
        List<Notification> list = shown();
        if (list.isEmpty()) return;

        int yOffset = 0;
        Minecraft mc = Minecraft.getInstance();

        boolean guiOpen = mc.gui.screen() != null;

        double mouseX = mouseX(mc);
        double mouseY = mouseY(mc);

        int accentColor = ModStyle.getColor(ModConfig.INSTANCE.colorStyle, ModStyle.ColorType.MAIN);

        for (Notification notif : list) {
            notif.x = screenWidth - WIDTH;
            notif.y = screenHeight - notif.height - yOffset;

            float alpha = Math.min(1.0f, notif.ticks / 20.0f);
            int alphaInt = (int) (alpha * 255) << 24;

            boolean isHovered = guiOpen && notif != menuFor && !previewSamples.contains(notif) && notif.isClicked((int) mouseX, (int) mouseY);
            boolean expired = notif.isExpiredInvite();

            context.fill(notif.x, notif.y, notif.x + WIDTH, notif.y + notif.height, notif.backgroundColor() | alphaInt);

            int borderColor = expired ? ERROR_ACCENT_COLOR : accentColor;
            context.fill(notif.x, notif.y, notif.x + WIDTH, notif.y + 2, borderColor | alphaInt);

            var titleLines = wrapText(notif.displayTitle());
            var subtitleLines = wrapText(notif.subtitle);

            int lineY = notif.y + PADDING;
            int lineStep = mc.font.lineHeight + 2;

            for (String line : titleLines) {
                context.text(mc.font, line, notif.x + PADDING, lineY, notif.displayTitleColor() | alphaInt, false);
                lineY += lineStep;
            }

            for (String line : subtitleLines) {
                context.text(mc.font, line, notif.x + PADDING, lineY, 0xAAAAAA | alphaInt, false);
                lineY += lineStep;
            }

            int overlayTop = notif.y + 2;
            int overlayBottom = notif.y + notif.height;
            int overlayAlphaInt = (int) (alpha * 0.85f * 255) << 24;

            if (isHovered && !notif.copied) {
                context.fill(notif.x, overlayTop, notif.x + WIDTH, overlayBottom, 0x2a2a2a | overlayAlphaInt);
                drawCenteredOverlayText(context, mc, hoverTextFor(notif), notif.x, overlayTop, overlayBottom, alphaInt);
            }

            if (notif.error && notif.errorTimestamp + 2000 > System.currentTimeMillis()) {
                context.fill(notif.x, overlayTop, notif.x + WIDTH, overlayBottom, 0x5a1a1a | overlayAlphaInt);
                drawCenteredOverlayText(context, mc, ALREADY_IN_PARTY_TEXT, notif.x, overlayTop, overlayBottom, alphaInt);
            } else if (notif.copied && notif.copiedTimestamp + 2000 > System.currentTimeMillis()) {
                context.fill(notif.x, overlayTop, notif.x + WIDTH, overlayBottom, 0x2a2a2a | overlayAlphaInt);
                drawCenteredOverlayText(context, mc, COPIED_TEXT, notif.x, overlayTop, overlayBottom, alphaInt);
            }

            yOffset += notif.height + MARGIN;
        }
    }

    private static void renderRounded(GuiGraphicsExtractor context, int screenWidth, int screenHeight) {
        List<Notification> list = shown();
        if (list.isEmpty()) return;

        int yOffset = 0;
        Minecraft mc = Minecraft.getInstance();

        boolean guiOpen = mc.gui.screen() != null;

        double mouseX = mouseX(mc);
        double mouseY = mouseY(mc);

        int accentColor = ModStyle.getColor(ModConfig.INSTANCE.colorStyle, ModStyle.ColorType.MAIN);

        for (Notification notif : list) {
            notif.x = screenWidth - WIDTH - SCREEN_MARGIN_X;
            notif.y = screenHeight - notif.height - yOffset - SCREEN_MARGIN_Y;

            float alpha = Math.min(1.0f, notif.ticks / 20.0f);
            int alphaInt = (int) (alpha * 255) << 24;

            boolean isHovered = guiOpen && notif != menuFor && !previewSamples.contains(notif) && notif.isClicked((int) mouseX, (int) mouseY);
            boolean expired = notif.isExpiredInvite();
            int accent = expired ? ERROR_ACCENT_COLOR : accentColor;

            fillRounded(context, notif.x, notif.y, notif.x + WIDTH, notif.y + notif.height,
                    accent | alphaInt, CORNER_RADIUS);
            fillRounded(context, notif.x + 1, notif.y + 1, notif.x + WIDTH - 1, notif.y + notif.height - 1,
                    notif.backgroundColor() | alphaInt, Math.max(0, CORNER_RADIUS - 1));

            var titleLines = wrapText(notif.displayTitle());
            var subtitleLines = wrapText(notif.subtitle);

            int lineY = notif.y + PADDING;
            int lineStep = scaledLineStep();

            for (String line : titleLines) {
                int scaledWidth = Math.round(mc.font.width(line) * TEXT_SCALE);
                int lineX = notif.x + (WIDTH - scaledWidth) / 2;
                drawScaledText(context, mc, line, lineX, lineY, notif.displayTitleColor() | alphaInt);
                lineY += lineStep;
            }

            lineY += DIVIDER_MARGIN;
            context.fill(notif.x + 1, lineY, notif.x + WIDTH - 1, lineY + DIVIDER_HEIGHT, accent | alphaInt);
            lineY += DIVIDER_HEIGHT + DIVIDER_MARGIN;

            for (String line : subtitleLines) {
                drawScaledText(context, mc, line, notif.x + PADDING, lineY, 0xAAAAAA | alphaInt);
                lineY += lineStep;
            }

            int overlayTop = notif.y + 1;
            int overlayBottom = notif.y + notif.height - 1;
            int overlayAlphaInt = (int) (alpha * 0.85f * 255) << 24;

            if (isHovered && !notif.copied) {
                context.fill(notif.x + 1, overlayTop, notif.x + WIDTH - 1, overlayBottom, 0x2a2a2a | overlayAlphaInt);
                drawCenteredOverlayText(context, mc, hoverTextFor(notif), notif.x, overlayTop, overlayBottom, alphaInt);
            }

            if (notif.error && notif.errorTimestamp + 2000 > System.currentTimeMillis()) {
                context.fill(notif.x + 1, overlayTop, notif.x + WIDTH - 1, overlayBottom, 0x5a1a1a | overlayAlphaInt);
                drawCenteredOverlayText(context, mc, ALREADY_IN_PARTY_TEXT, notif.x, overlayTop, overlayBottom, alphaInt);
            } else if (notif.copied && notif.copiedTimestamp + 2000 > System.currentTimeMillis()) {
                context.fill(notif.x + 1, overlayTop, notif.x + WIDTH - 1, overlayBottom, 0x2a2a2a | overlayAlphaInt);
                drawCenteredOverlayText(context, mc, COPIED_TEXT, notif.x, overlayTop, overlayBottom, alphaInt);
            }

            yOffset += notif.height + MARGIN;
        }
    }

    private static void drawScaledText(GuiGraphicsExtractor context, Minecraft mc, String line, int x, int y, int color) {
        drawScaledText(context, mc, Component.literal(line), x, y, color);
    }

    private static void drawScaledText(GuiGraphicsExtractor context, Minecraft mc, Component line, int x, int y, int color) {
        context.pose().pushMatrix();
        context.pose().translate(x, y);
        context.pose().scale(TEXT_SCALE, TEXT_SCALE);
        ControllerText.draw(context, mc.font, line, 0, 0, color, false);
        context.pose().popMatrix();
    }

    private static int scaledLineStep() {
        Minecraft mc = Minecraft.getInstance();
        return Math.round(mc.font.lineHeight * TEXT_SCALE) + 2;
    }

    private static void fillRounded(GuiGraphicsExtractor context, int x1, int y1, int x2, int y2, int color, int radius) {
        int width = x2 - x1;
        int height = y2 - y1;
        radius = Math.min(radius, Math.min(width, height) / 2);

        if (radius <= 0) {
            context.fill(x1, y1, x2, y2, color);
            return;
        }

        context.fill(x1, y1 + radius, x2, y2 - radius, color);

        for (int i = 0; i < radius; i++) {
            double dy = radius - i - 0.5;
            int inset = (int) Math.round(radius - Math.sqrt(Math.max(0, radius * radius - dy * dy)));

            context.fill(x1 + inset, y1 + i, x2 - inset, y1 + i + 1, color);
            context.fill(x1 + inset, y2 - i - 1, x2 - inset, y2 - i, color);
        }
    }

    private static void drawCenteredOverlayText(GuiGraphicsExtractor context, Minecraft mc, List<Component> lines,
                                                int x, int top, int bottom, int alphaInt) {
        int lineStep = scaledLineStep();
        int blockHeight = lines.size() * lineStep - 2;

        int lineY = top + (bottom - top - blockHeight) / 2;
        for (Component line : lines) {
            int scaledWidth = Math.round(ControllerText.width(mc.font, line) * TEXT_SCALE);
            int lineX = x + (OnScreenNotification.WIDTH - scaledWidth) / 2;
            drawScaledText(context, mc, line, lineX, lineY, 16777215 | alphaInt);
            lineY += lineStep;
        }
    }

    private static List<String> wrapText(String text) {
        List<String> lines = new ArrayList<>();
        Minecraft mc = Minecraft.getInstance();

        int contentWidth = WIDTH - PADDING * 2;
        double wrapWidth = contentWidth / TEXT_SCALE;

        String[] paragraphs = text.split("\n", -1);

        for (String paragraph : paragraphs) {
            String[] words = paragraph.split(" ");
            StringBuilder currentLine = new StringBuilder();

            for (String word : words) {
                String testLine = currentLine.isEmpty() ? word : currentLine + " " + word;
                if (mc.font.width(testLine) <= wrapWidth) {
                    currentLine = new StringBuilder(testLine);
                } else {
                    if (!currentLine.isEmpty()) {
                        lines.add(currentLine.toString());
                    }
                    currentLine = new StringBuilder(word);
                }
            }

            if (!currentLine.isEmpty()) {
                lines.add(currentLine.toString());
            }
        }

        return lines;
    }

    public static String toLegacyString(Component component) {
        StringBuilder sb = new StringBuilder();
        component.visit((style, text) -> {
            if (!text.isEmpty()) {
                sb.append(styleToLegacyCodes(style)).append(text);
            }
            return Optional.empty();
        }, Style.EMPTY);
        return sb.toString();
    }

    private static String styleToLegacyCodes(Style style) {
        StringBuilder sb = new StringBuilder();

        TextColor color = style.getColor();
        if (color != null) {
            try {
                sb.append(ChatFormatting.valueOf(color.serialize().toUpperCase()));
            } catch (IllegalArgumentException ignored) {
            }
        }

        if (style.isBold()) sb.append(ChatFormatting.BOLD);
        if (style.isItalic()) sb.append(ChatFormatting.ITALIC);
        if (style.isUnderlined()) sb.append(ChatFormatting.UNDERLINE);
        if (style.isStrikethrough()) sb.append(ChatFormatting.STRIKETHROUGH);
        if (style.isObfuscated()) sb.append(ChatFormatting.OBFUSCATED);

        return sb.toString();
    }

    public static Component removeText(Component component, String target) {
        MutableComponent result = Component.empty();
        component.visit((style, text) -> {
            String replaced = text.replace(target, "");
            if (!replaced.isEmpty()) {
                result.append(Component.literal(replaced).setStyle(style));
            }
            return Optional.empty();
        }, Style.EMPTY);
        return result;
    }

    public static boolean handleNotificationClicks(int rawX, int rawY, int button) {
        Minecraft client = Minecraft.getInstance();
        if (client.gui.screen() == null) return false;
        int mouseX = (int) Math.floor(rawX / scale());
        int mouseY = (int) Math.floor(rawY / scale());

        if (menuFor != null) {
            int index = button == 0 ? menuIndexAt(mouseX, mouseY) : -1;
            if (index >= 0) run(menuEntries.get(index));
            else closeMenu();
            return true;
        }

        for (Notification notif : notifications) {
            if (!notif.isClicked(mouseX, mouseY)) continue;
            boolean controller = ControllerSupport.active();
            if (button == 0 && controller) {
                openMenu(notif, true);
                return true;
            }
            if (button == 2) {
                copy(notif);
                return true;
            }
            if (button == 1) {
                notifications.remove(notif);
                return true;
            }
            if (button == 0) {
                proceed(notif);
                return true;
            }
            return false;
        }
        return false;
    }
}
