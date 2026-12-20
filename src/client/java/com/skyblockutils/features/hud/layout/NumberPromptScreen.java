package com.skyblockutils.features.hud.layout;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class NumberPromptScreen extends Screen {
    private static final int FIELD_W = 200;
    private static final int WARNING_COLOR = 0xFFFFAA00;
    private static final int RANGE_COLOR = 0xFF999999;

    private final Screen parent;
    private final HudElement.NumberSetting setting;
    private EditBox box;
    private Button save;

    public NumberPromptScreen(Screen parent, HudElement.NumberSetting setting) {
        super(Component.literal(setting.label()));
        this.parent = parent;
        this.setting = setting;
    }

    @Override
    protected void init() {
        int x = this.width / 2 - FIELD_W / 2;
        int y = this.height / 2 - 10;
        box = new EditBox(this.font, x, y, FIELD_W, 20, Component.empty());
        box.setMaxLength(String.valueOf(setting.max()).length());
        box.setValue(String.valueOf(setting.getter().getAsInt()));
        box.setHint(Component.literal(setting.min() + " to " + setting.max() + " " + setting.unit()).withStyle(ChatFormatting.DARK_GRAY));
        box.setResponder(text -> {
            String digits = text.replaceAll("[^0-9]", "");
            if (!digits.equals(text)) box.setValue(digits);
            if (save != null) save.active = parsed() != null;
        });
        this.addRenderableWidget(box);
        this.setInitialFocus(box);
        save = this.addRenderableWidget(Button.builder(Component.literal("Save"), _ -> confirm()).bounds(x, y + 26, FIELD_W / 2 - 2, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Cancel"), _ -> onClose()).bounds(x + FIELD_W / 2 + 2, y + 26, FIELD_W / 2 - 2, 20).build());
        save.active = parsed() != null;
    }

    private Integer parsed() {
        try {
            int value = Integer.parseInt(box.getValue());
            return value >= setting.min() && value <= setting.max() ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void confirm() {
        Integer value = parsed();
        if (value == null) return;
        setting.setter().accept(value);
        onClose();
    }

    @Override
    public boolean keyPressed(@NotNull KeyEvent event) {
        if (event.isConfirmation()) {
            confirm();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int centerX = this.width / 2;
        int top = this.height / 2 - 10;
        graphics.centeredText(this.font, this.title, centerX, top - 52, 0xFFFFFFFF);
        List<FormattedCharSequence> warning = this.font.split(Component.literal("⚠ " + setting.warning()), 260);
        int y = top - 38;
        for (FormattedCharSequence line : warning) {
            graphics.centeredText(this.font, line, centerX, y, WARNING_COLOR);
            y += this.font.lineHeight + 1;
        }
        graphics.centeredText(this.font, setting.min() + " to " + setting.max() + " " + setting.unit(), centerX, top + 52, RANGE_COLOR);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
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
