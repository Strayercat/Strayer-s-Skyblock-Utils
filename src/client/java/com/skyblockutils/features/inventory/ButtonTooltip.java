package com.skyblockutils.features.inventory;

import com.skyblockutils.compat.controller.ControllerSupport;
import com.skyblockutils.compat.controller.ControllerText;
import com.skyblockutils.compat.controller.ControllerSupport.Glyph;
import com.skyblockutils.config.ModConfig;
import com.skyblockutils.utils.ModStyle;
import com.skyblockutils.utils.SSU;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public final class ButtonTooltip {
    private static final Identifier MOUSE_LEFT = SSU.id("tooltip/mouse_left");
    private static final Identifier MOUSE_RIGHT = SSU.id("tooltip/mouse_right");
    private static final Identifier KEY_SHIFT = SSU.id("tooltip/key_shift");
    private static final Identifier KEY_CTRL = SSU.id("tooltip/key_ctrl");
    private static final int MOUSE_W = 9;
    private static final int MOUSE_H = 12;
    private static final int SHIFT_W = 25;
    private static final int CTRL_W = 21;
    private static final int KEY_H = 10;
    private static final int ROW_H = 14;
    private static final int TITLE_H = 11;
    private static final int SECTION_GAP = 7;
    private static final int PAD = 5;
    private static final int TEXT_GAP = 5;
    private static final int MAX_NAME_W = 180;
    private static final int BACKGROUND = 0xF0151515;
    private static final int DIVIDER = 0xFF3C3C3C;

    public enum Modifier {NONE, SHIFT, CTRL}

    private record Row(boolean right, Modifier modifier, Component name) {
    }

    private ButtonTooltip() {
    }

    private static List<Row> rows(ButtonLayout.Button button, boolean right, Font font) {
        List<Row> rows = new ArrayList<>();
        if (right) {
            add(rows, true, Modifier.NONE, button.rightName, button.right, font);
            add(rows, true, Modifier.SHIFT, button.shiftRightName, button.shiftRight, font);
            add(rows, true, Modifier.CTRL, button.ctrlRightName, button.ctrlRight, font);
        } else {
            add(rows, false, Modifier.NONE, button.clickName, button.click, font);
            add(rows, false, Modifier.SHIFT, button.shiftName, button.shift, font);
            add(rows, false, Modifier.CTRL, button.ctrlName, button.ctrl, font);
        }
        return rows;
    }

    private static void add(List<Row> rows, boolean right, Modifier modifier, String name, String raw, Font font) {
        if (ButtonAction.isEmpty(raw)) return;
        Component label = name.isBlank()
                ? Component.literal(fit(font, ButtonAction.parse(raw).describe())).withStyle(ChatFormatting.GRAY)
                : ButtonText.parse(name);
        rows.add(new Row(right, modifier, label));
    }

    private static String fit(Font font, String text) {
        if (font.width(text) <= ButtonTooltip.MAX_NAME_W) return text;
        String ellipsis = "…";
        int end = text.length();
        while (end > 0 && font.width(text.substring(0, end) + ellipsis) > ButtonTooltip.MAX_NAME_W) end--;
        return text.substring(0, end) + ellipsis;
    }

    public static void draw(GuiGraphicsExtractor graphics, Font font, ButtonLayout.Button button, int mouseX, int mouseY) {
        Component title = button.name.isBlank() ? null : ButtonText.parse(button.name);
        List<Row> left = rows(button, false, font);
        List<Row> right = rows(button, true, font);
        if (title == null && left.isEmpty() && right.isEmpty()) return;

        int nameW = 0;
        int keyW = 0;
        for (List<Row> section : List.of(left, right)) {
            for (Row row : section) {
                keyW = Math.max(keyW, keyWidth(row.modifier()));
                nameW = Math.max(nameW, font.width(row.name()));
            }
        }
        boolean hasRows = !left.isEmpty() || !right.isEmpty();
        int iconColumn = keyW + mouseWidth(font);
        int rowsW = hasRows ? iconColumn + TEXT_GAP + nameW : 0;
        int width = Math.max(title == null ? 0 : font.width(title), rowsW) + PAD * 2;

        int height = PAD * 2;
        if (title != null) height += TITLE_H;
        if (title != null && hasRows) height += SECTION_GAP;
        height += (left.size() + right.size()) * ROW_H;
        if (!left.isEmpty() && !right.isEmpty()) height += SECTION_GAP;
        if (hasRows) height -= ROW_H - MOUSE_H;

        var window = Minecraft.getInstance().getWindow();
        int screenW = window.getGuiScaledWidth();
        int screenH = window.getGuiScaledHeight();
        int x = mouseX + 12;
        int y = mouseY - 12;
        if (x + width > screenW - 2) x = Math.max(2, mouseX - 12 - width);
        y = Math.clamp(y, 2, Math.max(2, screenH - height - 2));

        int accent = 0xFF000000 | ModStyle.getColor(ModConfig.INSTANCE.colorStyle, ModStyle.ColorType.MAIN);
        graphics.nextStratum();
        graphics.fill(x, y, x + width, y + height, BACKGROUND);
        Draw.border(graphics, x, y, width, height, accent);

        int cy = y + PAD;
        if (title != null) {
            graphics.text(font, title, x + PAD, cy + 1, 0xFFFFFFFF, true);
            cy += TITLE_H;
            if (hasRows) {
                graphics.fill(x + PAD, cy + SECTION_GAP / 2 - 1, x + width - PAD, cy + SECTION_GAP / 2, accent);
                cy += SECTION_GAP;
            }
        }

        int nameX = x + PAD + iconColumn + TEXT_GAP;
        int iconX = x + PAD + keyW;
        cy = drawSection(graphics, font, left, iconX, nameX, cy);
        if (!left.isEmpty() && !right.isEmpty()) {
            graphics.fill(x + PAD, cy + SECTION_GAP / 2 - 1, x + width - PAD, cy + SECTION_GAP / 2, DIVIDER);
            cy += SECTION_GAP;
        }
        drawSection(graphics, font, right, iconX, nameX, cy);
    }

    private static boolean glyphs() {
        return ControllerSupport.active();
    }

    private static Component mouseGlyph(boolean right) {
        return ControllerSupport.glyph(right ? Glyph.RIGHT_CLICK : Glyph.CLICK);
    }

    private static Component keyGlyph(Modifier modifier) {
        return ControllerSupport.glyph(modifier == Modifier.SHIFT ? Glyph.SHIFT : Glyph.CTRL);
    }

    private static int mouseWidth(Font font) {
        if (!glyphs()) return MOUSE_W;
        return Math.max(ControllerText.glyphWidth(font, mouseGlyph(false)), ControllerText.glyphWidth(font, mouseGlyph(true)));
    }

    public static int keyWidth(Modifier modifier) {
        if (modifier == Modifier.NONE) return 0;
        if (glyphs()) return ControllerText.glyphWidth(Minecraft.getInstance().font, keyGlyph(modifier)) + 2;
        return modifier == Modifier.SHIFT ? SHIFT_W + 2 : CTRL_W + 2;
    }

    public static void drawIcons(GuiGraphicsExtractor graphics, int x, int y, boolean right, Modifier modifier) {
        int mouseX = x + keyWidth(modifier);
        if (glyphs()) {
            Font font = Minecraft.getInstance().font;
            int textY = y + (MOUSE_H - 8) / 2;
            ControllerText.drawGlyph(graphics, font, mouseGlyph(right), mouseX, textY, 0xFFFFFFFF, false);
            if (modifier != Modifier.NONE) ControllerText.drawGlyph(graphics, font, keyGlyph(modifier), x, textY, 0xFFFFFFFF, false);
            return;
        }
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, right ? MOUSE_RIGHT : MOUSE_LEFT, mouseX, y, MOUSE_W, MOUSE_H);
        int keyY = y + (MOUSE_H - KEY_H) / 2;
        switch (modifier) {
            case SHIFT -> graphics.blitSprite(RenderPipelines.GUI_TEXTURED, KEY_SHIFT, mouseX - 2 - SHIFT_W, keyY, SHIFT_W, KEY_H);
            case CTRL -> graphics.blitSprite(RenderPipelines.GUI_TEXTURED, KEY_CTRL, mouseX - 2 - CTRL_W, keyY, CTRL_W, KEY_H);
            case NONE -> {
            }
        }
    }

    private static int drawSection(GuiGraphicsExtractor graphics, Font font, List<Row> rows, int iconX, int nameX, int y) {
        for (Row row : rows) {
            drawIcons(graphics, iconX - keyWidth(row.modifier()), y, row.right(), row.modifier());
            graphics.text(font, row.name(), nameX, y + (MOUSE_H - 8) / 2, 0xFFFFFFFF, true);
            y += ROW_H;
        }
        return y;
    }
}
