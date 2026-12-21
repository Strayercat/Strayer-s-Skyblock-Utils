package com.skyblockutils.features.warp;

import com.skyblockutils.StrayersSkyblockUtilsClient;
import com.skyblockutils.compat.controller.ControllerScreen;
import com.skyblockutils.config.ModConfig;
import com.skyblockutils.features.inventory.ButtonIcons;
import com.skyblockutils.utils.ModStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class WarpBar {
    public static final float MIN_SCALE = 0.5f;
    public static final float MAX_SCALE = 2f;

    private static final int BASE_BUTTON = 20;
    private static final int BASE_GAP = 4;
    private static final int BASE_MARGIN = 4;
    private static final int BASE_ICON = 16;
    private static final int BACKGROUND = 0xD0101010;
    private static final int HOVER = 0x40FFFFFF;
    private static final int GRAY_FILL = 0xD0303030;
    private static final int GRAY_BORDER = 0xFF888888;

    private static final int NO_PANEL = Integer.MIN_VALUE;
    private static int panelLeft = NO_PANEL;
    private static int panelTop;
    private static int panelHeight;

    private WarpBar() {
    }

    public static boolean active() {
        return StrayersSkyblockUtilsClient.isInSkyblock && ModConfig.INSTANCE.warpBar && !buttons().isEmpty();
    }

    public static float scale() {
        return Math.clamp(ModConfig.INSTANCE.warpBarScale, MIN_SCALE, MAX_SCALE);
    }

    private static List<String> buttons() {
        return ModConfig.INSTANCE.warpBarButtons;
    }

    private static int button() {
        return Math.round(BASE_BUTTON * scale());
    }

    private static int gap() {
        return Math.round(BASE_GAP * scale());
    }

    private static int icon() {
        return Math.round(BASE_ICON * scale());
    }

    private static int pencil() {
        return Math.max(13, Math.round(13 * scale()));
    }

    private static int columnX() {
        if (panelLeft == NO_PANEL) return Math.round(BASE_MARGIN * scale());
        return Math.max(2, panelLeft - Math.round(6 * scale()) - button());
    }

    private static int pencilX() {
        return columnX() + button() + Math.round(4 * scale());
    }

    private static int pencilY(int index) {
        return buttonY(index) + (button() - pencil()) / 2;
    }

    private static int screenHeight() {
        return Minecraft.getInstance().getWindow().getGuiScaledHeight();
    }

    private static int centerY() {
        return panelLeft == NO_PANEL ? screenHeight() / 2 : panelTop + panelHeight / 2;
    }

    private static int barHeight() {
        int n = buttons().size();
        return n == 0 ? 0 : n * button() + (n - 1) * gap();
    }

    private static int startY() {
        return centerY() - barHeight() / 2;
    }

    private static int buttonY(int index) {
        return startY() + index * (button() + gap());
    }

    private static int addY() {
        return startY() + buttons().size() * (button() + gap());
    }

    private static int indexAt(double mouseX, double mouseY) {
        int x = columnX();
        if (mouseX < x || mouseX >= x + button()) return -1;
        for (int i = 0; i < buttons().size(); i++) {
            int y = buttonY(i);
            if (mouseY >= y && mouseY < y + button()) return i;
        }
        return -1;
    }

    public static void render(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY, int leftPos, int topPos, int imageHeight) {
        panelLeft = leftPos;
        panelTop = topPos;
        panelHeight = imageHeight;
        if (active()) draw(graphics, font, mouseX, mouseY);
    }

    private static void draw(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
        int accent = accent();
        int hovered = indexAt(mouseX, mouseY);
        int size = button();
        int iconSize = icon();
        int x = columnX();
        List<String> ids = buttons();
        Component tooltip = null;
        for (int i = 0; i < ids.size(); i++) {
            Warps.Warp warp = Warps.byId(ids.get(i));
            int y = buttonY(i);
            drawButton(graphics, x, y, size, accent, i == hovered);
            if (warp == null) continue;
            ButtonIcons.draw(graphics, font, ButtonIcons.icon(warp.icon()), x + (size - iconSize) / 2, y + (size - iconSize) / 2, iconSize);
            if (i == hovered) tooltip = Component.literal(warp.name());
        }
        if (tooltip != null) graphics.setTooltipForNextFrame(tooltip, mouseX, mouseY);
    }

    public static void renderEdit(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
        panelLeft = NO_PANEL;
        int accent = accent();
        int size = button();
        int iconSize = icon();
        int pencilSize = pencil();
        int x = columnX();
        int pencilHover = pencilAt(mouseX, mouseY);
        List<String> ids = buttons();
        for (int i = 0; i < ids.size(); i++) {
            Warps.Warp warp = Warps.byId(ids.get(i));
            int y = buttonY(i);
            drawButton(graphics, x, y, size, accent, false);
            if (warp != null) {
                ButtonIcons.draw(graphics, font, ButtonIcons.icon(warp.icon()), x + (size - iconSize) / 2, y + (size - iconSize) / 2, iconSize);
            }
            int px = pencilX();
            int py = pencilY(i);
            graphics.fill(px, py, px + pencilSize, py + pencilSize, i == pencilHover ? 0xF0404040 : GRAY_FILL);
            outline(graphics, px, py, px + pencilSize, py + pencilSize);
            graphics.centeredText(font, Component.literal("✎"), px + pencilSize / 2 + 1, py + (pencilSize - 8) / 2, 0xFFDDDDDD);
        }
        int ay = addY();
        boolean addHover = plusAt(mouseX, mouseY);
        graphics.fill(x + 1, ay, x + size - 1, ay + size, addHover ? 0xF0404040 : GRAY_FILL);
        graphics.fill(x, ay + 1, x + 1, ay + size - 1, addHover ? 0xF0404040 : GRAY_FILL);
        graphics.fill(x + size - 1, ay + 1, x + size, ay + size - 1, addHover ? 0xF0404040 : GRAY_FILL);
        outline(graphics, x, ay, x + size, ay + size);
        graphics.centeredText(font, Component.literal("+"), x + size / 2 + 1, ay + (size - 8) / 2, 0xFFDDDDDD);
    }

    private static int accent() {
        return 0xFF000000 | (ModStyle.current(ModStyle.ColorType.MAIN) & 0xFFFFFF);
    }

    private static void drawButton(GuiGraphicsExtractor graphics, int x, int y, int h, int accent, boolean hovered) {
        graphics.fill(x + 1, y, x + h - 1, y + h, BACKGROUND);
        graphics.fill(x, y + 1, x + 1, y + h - 1, BACKGROUND);
        graphics.fill(x + h - 1, y + 1, x + h, y + h - 1, BACKGROUND);
        if (hovered) graphics.fill(x + 1, y + 1, x + h - 1, y + h - 1, HOVER);
        graphics.fill(x + 1, y, x + h - 1, y + 1, accent);
        graphics.fill(x + 1, y + h - 1, x + h - 1, y + h, accent);
        graphics.fill(x, y + 1, x + 1, y + h - 1, accent);
        graphics.fill(x + h - 1, y + 1, x + h, y + h - 1, accent);
    }

    private static void outline(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2) {
        graphics.fill(x1, y1, x2, y1 + 1, WarpBar.GRAY_BORDER);
        graphics.fill(x1, y2 - 1, x2, y2, WarpBar.GRAY_BORDER);
        graphics.fill(x1, y1, x1 + 1, y2, WarpBar.GRAY_BORDER);
        graphics.fill(x2 - 1, y1, x2, y2, WarpBar.GRAY_BORDER);
    }

    public static int pencilAt(double mouseX, double mouseY) {
        int px = pencilX();
        int ps = pencil();
        if (mouseX < px || mouseX >= px + ps) return -1;
        for (int i = 0; i < buttons().size(); i++) {
            int py = pencilY(i);
            if (mouseY >= py && mouseY < py + ps) return i;
        }
        return -1;
    }

    public static boolean plusAt(double mouseX, double mouseY) {
        int ay = addY();
        int x = columnX();
        int size = button();
        return mouseX >= x && mouseX < x + size && mouseY >= ay && mouseY < ay + size;
    }

    public static void editSnapPoints(ControllerScreen.SnapSink sink) {
        int half = button() / 2;
        int ps = pencil();
        for (int i = 0; i < buttons().size(); i++) {
            sink.accept(columnX() + half, buttonY(i) + half, half);
            sink.accept(pencilX() + ps / 2, pencilY(i) + ps / 2, ps);
        }
        sink.accept(columnX() + half, addY() + half, half);
    }

    public static boolean hovered(double mouseX, double mouseY) {
        return active() && indexAt(mouseX, mouseY) >= 0;
    }

    public static boolean click(Screen screen, double mouseX, double mouseY, int mouseButton) {
        if (!active() || mouseButton != 0) return false;
        int index = indexAt(mouseX, mouseY);
        if (index < 0) return false;
        Warps.Warp warp = Warps.byId(buttons().get(index));
        if (warp == null) return true;
        Minecraft client = Minecraft.getInstance();
        if (client.getConnection() == null) return true;
        if (screen != null) screen.clearFocus();
        client.getConnection().sendCommand("warp " + warp.id());
        return true;
    }

    public static void snapPoints(ControllerScreen.SnapSink sink) {
        if (!active()) return;
        int half = button() / 2;
        for (int i = 0; i < buttons().size(); i++) sink.accept(columnX() + half, buttonY(i) + half, half);
    }
}
