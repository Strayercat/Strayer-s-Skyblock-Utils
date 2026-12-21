package com.skyblockutils.features.glowingPlayers;

import com.skyblockutils.compat.controller.ControllerScreen;
import com.skyblockutils.config.ModConfig;
import com.skyblockutils.features.glowingPlayers.GlowingPlayers.GlowingPlayer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public class GlowingPlayersScreen extends Screen implements ControllerScreen {
    private static final int LIST_TOP = 50;
    private static final int CARD_HEIGHT = 28;
    private static final int CARD_GAP = 4;
    private static final int ICON = 16;
    private static final int SWATCH = 14;
    private static final int SWATCH_GAP = 2;
    private static final int SWATCH_COLUMNS = 8;
    private static final int MODEL_W = 90;
    private static final int MODEL_GAP = 12;
    private static final float HOVER_SCALE = 0.03f;
    private static final float HOVER_SPEED = 12f;

    private final Screen parent;
    private final List<GlowingPlayer> players = new ArrayList<>();
    private double scroll;
    private final Map<GlowingPlayer, Float> hoverProgress = new IdentityHashMap<>();
    private long lastFrame;
    private GlowingPlayer picking;
    private GlowingPlayer lastHovered;
    private int pickerX;
    private int pickerY;

    public GlowingPlayersScreen(Screen parent) {
        super(Component.literal("Glowing Players"));
        this.parent = parent;
        for (GlowingPlayer player : ModConfig.INSTANCE.getGlowingPlayers()) players.add(copy(player));
    }

    public static Screen open(Screen parent) {
        return new GlowingPlayersScreen(parent);
    }

    static GlowingPlayer copy(GlowingPlayer player) {
        return new GlowingPlayer(player.username, player.uuid, player.color);
    }

    boolean contains(String username) {
        return players.stream().anyMatch(p -> p.username.equalsIgnoreCase(username));
    }

    void add(GlowingPlayer player) {
        players.add(player);
        scroll = maxScroll();
    }

    @Override
    protected void init() {
        this.addRenderableWidget(Button.builder(Component.literal("+ Add Player"), _ -> {
                    picking = null;
                    this.minecraft.setScreenAndShow(new GlowingPlayerCreationScreen(this));
                })
                .bounds(centerX() - 60, 24, 120, 20).build());
        int y = this.height - 28;
        this.addRenderableWidget(Button.builder(Component.literal("Done"), _ -> save()).bounds(centerX() - 104, y, 100, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Cancel"), _ -> onClose()).bounds(centerX() + 4, y, 100, 20).build());
        scroll = Math.clamp(scroll, 0, maxScroll());
    }

    private int listW() {
        return Math.min(280, this.width - 40);
    }

    private boolean showModel() {
        return this.width >= listW() + MODEL_W + MODEL_GAP + 20;
    }

    private int contentX() {
        int width = listW() + (showModel() ? MODEL_W + MODEL_GAP : 0);
        return this.width / 2 - width / 2;
    }

    private int listX() {
        return contentX() + (showModel() ? MODEL_W + MODEL_GAP : 0);
    }

    private int centerX() {
        return listX() + listW() / 2;
    }

    private int listBottom() {
        return this.height - 36;
    }

    private int contentHeight() {
        return players.isEmpty() ? 0 : players.size() * (CARD_HEIGHT + CARD_GAP) - CARD_GAP;
    }

    private double maxScroll() {
        return Math.max(0, contentHeight() - (listBottom() - LIST_TOP));
    }

    private int cardY(int index) {
        return LIST_TOP + index * (CARD_HEIGHT + CARD_GAP) - (int) Math.round(scroll);
    }

    private int removeX() {
        return listX() + listW() - ICON - 6;
    }

    private int editX() {
        return removeX() - ICON - 4;
    }

    private int iconY(int index) {
        return cardY(index) + (CARD_HEIGHT - ICON) / 2;
    }

    private int indexAt(double mouseX, double mouseY) {
        if (mouseX < listX() || mouseX >= listX() + listW() || mouseY < LIST_TOP || mouseY >= listBottom()) return -1;
        for (int i = 0; i < players.size(); i++) {
            int y = cardY(i);
            if (mouseY >= y && mouseY < y + CARD_HEIGHT) return i;
        }
        return -1;
    }

    private static boolean inside(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.centeredText(this.font, this.title, centerX(), 10, 0xFFFFFFFF);
        int x = listX();
        int w = listW();
        boolean pickerHovered = picking != null && overPicker(mouseX, mouseY);

        if (players.isEmpty()) {
            graphics.centeredText(this.font, Component.literal("No glowing players yet"), centerX(), LIST_TOP + 10, 0xFF888888);
        }

        if (showModel()) {
            int hovered = pickerHovered ? -1 : indexAt(mouseX, mouseY);
            if (hovered >= 0) lastHovered = players.get(hovered);
            if (lastHovered != null && !players.contains(lastHovered)) lastHovered = null;
            GlowingPlayer shown = picking != null ? picking : lastHovered != null ? lastHovered : players.isEmpty() ? null : players.getFirst();
            int mx = contentX();
            graphics.fill(mx, LIST_TOP, mx + MODEL_W, listBottom(), 0x60000000);
            if (shown != null) {
                PlayerPreview.model(graphics, this.font, PlayerPreview.skin(shown), shown.username, shown.color,
                        mx, LIST_TOP, mx + MODEL_W, listBottom());
            }
        }

        long now = System.nanoTime();
        float frame = lastFrame == 0 ? 0f : Math.min(0.1f, (now - lastFrame) / 1_000_000_000f);
        lastFrame = now;
        int hoveredCard = pickerHovered ? -1 : indexAt(mouseX, mouseY);

        graphics.enableScissor(x - 8, LIST_TOP, x + w + 8, listBottom());
        Component tooltip = null;
        for (int i = 0; i < players.size(); i++) {
            int y = cardY(i);
            GlowingPlayer player = players.get(i);
            float target = i == hoveredCard || picking == player ? 1f : 0f;
            float progress = hoverProgress.getOrDefault(player, 0f);
            progress += (target - progress) * Math.min(1f, frame * HOVER_SPEED);
            if (Math.abs(target - progress) < 0.01f) progress = target;
            hoverProgress.put(player, progress);
            if (y + CARD_HEIGHT < LIST_TOP || y > listBottom()) continue;
            int color = 0xFF000000 | player.color;
            float scale = 1f + HOVER_SCALE * progress;
            graphics.pose().pushMatrix();
            graphics.pose().translate(x + w / 2f, y + CARD_HEIGHT / 2f);
            graphics.pose().scale(scale, scale);
            graphics.pose().translate(-(x + w / 2f), -(y + CARD_HEIGHT / 2f));
            graphics.fill(x, y, x + w, y + CARD_HEIGHT, 0xC0101010);
            graphics.outline(x, y, w, CARD_HEIGHT, color);
            PlayerPreview.face(graphics, PlayerPreview.skin(player), x + 6, y + (CARD_HEIGHT - 16) / 2, 16);
            graphics.text(this.font, Component.literal(player.username), x + 28, y + (CARD_HEIGHT - 8) / 2, color, true);

            int iy = iconY(i);
            boolean rowHovered = !pickerHovered && mouseY >= LIST_TOP && mouseY < listBottom();
            boolean editHover = rowHovered && inside(mouseX, mouseY, editX(), iy, ICON, ICON);
            boolean removeHover = rowHovered && inside(mouseX, mouseY, removeX(), iy, ICON, ICON);
            drawIcon(graphics, "✎", editX(), iy, editHover || picking == player, 0xFFFFFFFF);
            drawIcon(graphics, "✕", removeX(), iy, removeHover, 0xFFFF5555);
            graphics.pose().popMatrix();
            if (editHover) tooltip = Component.literal("Change Color");
            if (removeHover) tooltip = Component.literal("Remove");
        }
        graphics.disableScissor();

        if (maxScroll() > 0) {
            int track = listBottom() - LIST_TOP;
            int thumb = Math.max(10, (int) ((long) track * track / contentHeight()));
            int thumbY = LIST_TOP + (int) ((track - thumb) * scroll / maxScroll());
            graphics.fill(x + w + 3, thumbY, x + w + 6, thumbY + thumb, 0xFFAAAAAA);
        }

        super.extractRenderState(graphics, mouseX, mouseY, delta);

        if (picking != null) {
            graphics.nextStratum();
            tooltip = drawPicker(graphics, mouseX, mouseY);
        }
        if (tooltip != null) graphics.setTooltipForNextFrame(tooltip, mouseX, mouseY);
    }

    private void drawIcon(GuiGraphicsExtractor graphics, String glyph, int x, int y, boolean hovered, int color) {
        if (hovered) graphics.fill(x, y, x + ICON, y + ICON, 0x40FFFFFF);
        graphics.centeredText(this.font, Component.literal(glyph), x + ICON / 2 + 1, y + (ICON - 8) / 2, color);
    }

    private int pickerW() {
        return SWATCH_COLUMNS * (SWATCH + SWATCH_GAP) - SWATCH_GAP + 8;
    }

    private int pickerH() {
        int rows = (GlowColors.ALL.size() + SWATCH_COLUMNS - 1) / SWATCH_COLUMNS;
        return rows * (SWATCH + SWATCH_GAP) - SWATCH_GAP + 8;
    }

    private boolean overPicker(double mouseX, double mouseY) {
        return inside(mouseX, mouseY, pickerX, pickerY, pickerW(), pickerH());
    }

    private int swatchAt(double mouseX, double mouseY) {
        for (int i = 0; i < GlowColors.ALL.size(); i++) {
            int sx = pickerX + 4 + (i % SWATCH_COLUMNS) * (SWATCH + SWATCH_GAP);
            int sy = pickerY + 4 + (i / SWATCH_COLUMNS) * (SWATCH + SWATCH_GAP);
            if (inside(mouseX, mouseY, sx, sy, SWATCH, SWATCH)) return i;
        }
        return -1;
    }

    private Component drawPicker(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.fill(pickerX, pickerY, pickerX + pickerW(), pickerY + pickerH(), 0xF0101010);
        graphics.outline(pickerX, pickerY, pickerW(), pickerH(), 0xFF555555);
        int hovered = swatchAt(mouseX, mouseY);
        for (int i = 0; i < GlowColors.ALL.size(); i++) {
            GlowColors.Entry entry = GlowColors.ALL.get(i);
            int sx = pickerX + 4 + (i % SWATCH_COLUMNS) * (SWATCH + SWATCH_GAP);
            int sy = pickerY + 4 + (i / SWATCH_COLUMNS) * (SWATCH + SWATCH_GAP);
            graphics.fill(sx, sy, sx + SWATCH, sy + SWATCH, 0xFF000000 | entry.color());
            if (entry.color() == picking.color) graphics.outline(sx - 1, sy - 1, SWATCH + 2, SWATCH + 2, 0xFFFFFFFF);
            else if (i == hovered) graphics.outline(sx - 1, sy - 1, SWATCH + 2, SWATCH + 2, 0xFFAAAAAA);
        }
        return hovered < 0 ? null : Component.literal(GlowColors.ALL.get(hovered).name()).withColor(GlowColors.ALL.get(hovered).textColor());
    }

    private void openPicker(GlowingPlayer player, int index) {
        picking = player;
        pickerX = Math.min(editX() + ICON - pickerW(), this.width - pickerW() - 2);
        pickerX = Math.max(2, pickerX);
        int below = iconY(index) + ICON + 2;
        pickerY = below + pickerH() > this.height - 2 ? iconY(index) - pickerH() - 2 : below;
    }

    @Override
    public boolean mouseClicked(@NotNull MouseButtonEvent event, boolean doubleClick) {
        if (picking != null) {
            if (overPicker(event.x(), event.y())) {
                int swatch = swatchAt(event.x(), event.y());
                if (swatch >= 0 && event.button() == 0) {
                    picking.color = GlowColors.ALL.get(swatch).color();
                    picking = null;
                }
                return true;
            }
            picking = null;
        }

        int index = indexAt(event.x(), event.y());
        if (index >= 0 && event.button() == 0) {
            int iy = iconY(index);
            if (inside(event.x(), event.y(), removeX(), iy, ICON, ICON)) {
                hoverProgress.remove(players.remove(index));
                scroll = Math.clamp(scroll, 0, maxScroll());
                return true;
            }
            if (inside(event.x(), event.y(), editX(), iy, ICON, ICON)) {
                openPicker(players.get(index), index);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (scrollY == 0) return false;
        picking = null;
        scroll = Math.clamp(scroll - scrollY * (CARD_HEIGHT + CARD_GAP) / 2.0, 0, maxScroll());
        return true;
    }

    @Override
    public boolean keyPressed(@NotNull KeyEvent event) {
        if (picking != null && event.key() == GLFW.GLFW_KEY_ESCAPE) {
            picking = null;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean controllerScroll(double x, double y, double amount) {
        picking = null;
        scroll = Math.clamp(scroll - amount * (CARD_HEIGHT + CARD_GAP) / 2.0, 0, maxScroll());
        return true;
    }

    @Override
    public boolean controllerBack(double x, double y) {
        if (picking != null) {
            picking = null;
            return true;
        }
        onClose();
        return true;
    }

    @Override
    public void controllerSnapPoints(SnapSink sink) {
        if (picking != null) {
            for (int i = 0; i < GlowColors.ALL.size(); i++) {
                int sx = pickerX + 4 + (i % SWATCH_COLUMNS) * (SWATCH + SWATCH_GAP);
                int sy = pickerY + 4 + (i / SWATCH_COLUMNS) * (SWATCH + SWATCH_GAP);
                sink.accept(sx + SWATCH / 2, sy + SWATCH / 2, SWATCH);
            }
            return;
        }
        for (int i = 0; i < players.size(); i++) {
            int iy = iconY(i);
            if (iy < LIST_TOP || iy + ICON > listBottom()) continue;
            sink.accept(listX() + 40, cardY(i) + CARD_HEIGHT / 2, CARD_HEIGHT / 2);
            sink.accept(editX() + ICON / 2, iy + ICON / 2, ICON);
            sink.accept(removeX() + ICON / 2, iy + ICON / 2, ICON);
        }
    }

    private void save() {
        List<GlowingPlayer> current = ModConfig.INSTANCE.getGlowingPlayers();
        current.clear();
        for (GlowingPlayer player : players) current.add(copy(player));
        ModConfig.save();
        this.minecraft.setScreenAndShow(parent);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreenAndShow(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
