package com.skyblockutils.features.glowingPlayers;

import com.skyblockutils.compat.controller.ControllerScreen;
import com.skyblockutils.features.glowingPlayers.GlowingPlayers.GlowingPlayer;
import com.skyblockutils.utils.PlayerLookup;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

public class GlowingPlayerCreationScreen extends Screen implements ControllerScreen {
    private static final int PANEL_W = 240;
    private static final int PANEL_H = 176;
    private static final int CARD_H = 28;
    private static final int SWATCH = 18;
    private static final int SWATCH_GAP = 3;
    private static final int COLUMNS = 8;
    private static final long PREVIEW_DELAY_MS = 400;
    private static final int MODEL_W = 90;
    private static final int MODEL_GAP = 10;

    private final GlowingPlayersScreen parent;
    private EditBox nameField;
    private Button addButton;
    private int color = 0xFFFFFF;
    private String previewName = "";
    private long lastEdit;
    private boolean looking;
    private Component status = Component.empty();

    public GlowingPlayerCreationScreen(GlowingPlayersScreen parent) {
        super(Component.literal("Add Glowing Player"));
        this.parent = parent;
    }

    private boolean showModel() {
        return this.width >= PANEL_W + MODEL_W + MODEL_GAP + 20;
    }

    private int contentX() {
        int width = PANEL_W + (showModel() ? MODEL_W + MODEL_GAP : 0);
        return this.width / 2 - width / 2;
    }

    private int panelX() {
        return contentX() + (showModel() ? MODEL_W + MODEL_GAP : 0);
    }

    private int centerX() {
        return panelX() + PANEL_W / 2;
    }

    private int panelY() {
        return this.height / 2 - PANEL_H / 2;
    }

    private int cardY() {
        return panelY() + 22;
    }

    private int fieldY() {
        return cardY() + CARD_H + 18;
    }

    private int gridX() {
        return centerX() - (COLUMNS * (SWATCH + SWATCH_GAP) - SWATCH_GAP) / 2;
    }

    private int gridY() {
        return fieldY() + 34;
    }

    @Override
    protected void init() {
        String value = nameField == null ? "" : nameField.getValue();
        nameField = new EditBox(this.font, panelX() + 10, fieldY(), PANEL_W - 20, 18, Component.literal("Username"));
        nameField.setMaxLength(16);
        nameField.setHint(Component.literal("Username").withStyle(ChatFormatting.DARK_GRAY));
        nameField.setValue(value);
        nameField.setResponder(text -> {
            String cleaned = text.replaceAll("[^A-Za-z0-9_]", "");
            if (!cleaned.equals(text)) {
                nameField.setValue(cleaned);
                return;
            }
            lastEdit = System.currentTimeMillis();
            status = Component.empty();
            updateButtons();
        });
        this.addRenderableWidget(nameField);
        this.setInitialFocus(nameField);

        int y = panelY() + PANEL_H - 28;
        addButton = this.addRenderableWidget(Button.builder(Component.literal("Add"), _ -> confirm())
                .bounds(centerX() - 104, y, 100, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Back"), _ -> onClose())
                .bounds(centerX() + 4, y, 100, 20).build());
        updateButtons();
    }

    private String name() {
        return nameField.getValue().trim();
    }

    private void updateButtons() {
        if (addButton == null) return;
        addButton.active = !looking && name().length() >= 3;
        addButton.setMessage(Component.literal(looking ? "Looking up…" : "Add"));
    }

    @Override
    public void tick() {
        super.tick();
        String name = name();
        if (!name.equals(previewName) && System.currentTimeMillis() - lastEdit >= PREVIEW_DELAY_MS) previewName = name;
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int x = panelX();
        int y = panelY();
        graphics.fill(x, y, x + PANEL_W, y + PANEL_H, 0xE0101010);
        graphics.outline(x, y, PANEL_W, PANEL_H, 0xFF555555);
        graphics.centeredText(this.font, this.title, centerX(), y + 8, 0xFFFFFFFF);

        if (showModel()) {
            int mx = contentX();
            graphics.fill(mx, y, mx + MODEL_W, y + PANEL_H, 0xE0101010);
            graphics.outline(mx, y, MODEL_W, PANEL_H, 0xFF555555);
            String modelName = name().isEmpty() ? "Preview" : name();
            PlayerPreview.model(graphics, this.font, PlayerPreview.skin(previewName), modelName, color, mx, y + 4, mx + MODEL_W, y + PANEL_H - 4);
        }

        int cardX = x + 10;
        int cardW = PANEL_W - 20;
        int cy = cardY();
        int glow = GlowColors.of(color).textColor();
        graphics.fill(cardX, cy, cardX + cardW, cy + CARD_H, 0xC0000000);
        graphics.outline(cardX, cy, cardW, CARD_H, 0xFF000000 | color);
        PlayerPreview.face(graphics, PlayerPreview.skin(previewName), cardX + 6, cy + (CARD_H - 16) / 2, 16);
        String shown = name().isEmpty() ? "Preview" : name();
        graphics.text(this.font, Component.literal(shown), cardX + 28, cy + (CARD_H - 8) / 2, name().isEmpty() ? 0xFF555555 : glow, true);

        graphics.text(this.font, Component.literal("Username"), x + 10, fieldY() - 11, 0xFFAAAAAA, false);
        graphics.text(this.font, Component.literal("Glow Color · ").append(Component.literal(GlowColors.of(color).name()).withColor(glow)),
                x + 10, gridY() - 11, 0xFFAAAAAA, false);

        int hovered = swatchAt(mouseX, mouseY);
        for (int i = 0; i < GlowColors.ALL.size(); i++) {
            int sx = swatchX(i);
            int sy = swatchY(i);
            GlowColors.Entry entry = GlowColors.ALL.get(i);
            graphics.fill(sx, sy, sx + SWATCH, sy + SWATCH, 0xFF000000 | entry.color());
            if (entry.color() == color) graphics.outline(sx - 2, sy - 2, SWATCH + 4, SWATCH + 4, 0xFFFFFFFF);
            else if (i == hovered) graphics.outline(sx - 1, sy - 1, SWATCH + 2, SWATCH + 2, 0xFFAAAAAA);
        }

        if (!status.getString().isEmpty()) {
            graphics.centeredText(this.font, status, centerX(), panelY() + PANEL_H - 40, 0xFFFFFFFF);
        }

        super.extractRenderState(graphics, mouseX, mouseY, delta);

        if (hovered >= 0) {
            GlowColors.Entry entry = GlowColors.ALL.get(hovered);
            graphics.setTooltipForNextFrame(Component.literal(entry.name()).withColor(entry.textColor()), mouseX, mouseY);
        }
    }

    private int swatchX(int index) {
        return gridX() + (index % COLUMNS) * (SWATCH + SWATCH_GAP);
    }

    private int swatchY(int index) {
        return gridY() + (index / COLUMNS) * (SWATCH + SWATCH_GAP);
    }

    private int swatchAt(double mouseX, double mouseY) {
        for (int i = 0; i < GlowColors.ALL.size(); i++) {
            int sx = swatchX(i);
            int sy = swatchY(i);
            if (mouseX >= sx && mouseX < sx + SWATCH && mouseY >= sy && mouseY < sy + SWATCH) return i;
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(@NotNull MouseButtonEvent event, boolean doubleClick) {
        int swatch = swatchAt(event.x(), event.y());
        if (swatch >= 0 && event.button() == 0) {
            color = GlowColors.ALL.get(swatch).color();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(@NotNull KeyEvent event) {
        if (event.isConfirmation() && addButton.active) {
            confirm();
            return true;
        }
        return super.keyPressed(event);
    }

    private void confirm() {
        String name = name();
        if (name.length() < 3 || looking) return;
        if (parent.contains(name)) {
            status = Component.literal(name + " is already in the list").withStyle(ChatFormatting.RED);
            return;
        }
        looking = true;
        status = Component.empty();
        updateButtons();
        PlayerLookup.getProfile(name).thenAccept(profile -> this.minecraft.execute(() -> {
            looking = false;
            updateButtons();
            if (profile == null) {
                status = Component.literal("No player named " + name).withStyle(ChatFormatting.RED);
                return;
            }
            if (parent.contains(profile.name())) {
                status = Component.literal(profile.name() + " is already in the list").withStyle(ChatFormatting.RED);
                return;
            }
            parent.add(new GlowingPlayer(profile.name(), profile.uuid(), color));
            if (this.minecraft.gui.screen() == this) onClose();
        }));
    }

    @Override
    public boolean controllerBack(double x, double y) {
        onClose();
        return true;
    }

    @Override
    public void controllerSnapPoints(SnapSink sink) {
        for (int i = 0; i < GlowColors.ALL.size(); i++) sink.accept(swatchX(i) + SWATCH / 2, swatchY(i) + SWATCH / 2, SWATCH);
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
