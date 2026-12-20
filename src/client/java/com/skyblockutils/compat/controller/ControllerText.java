package com.skyblockutils.compat.controller;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ControllerText {
    public static final float GLYPH_SCALE = 0.9f;

    private record Part(Component text, boolean glyph) {
    }

    private ControllerText() {
    }

    private static boolean isGlyph(Style style) {
        if (!(style.getFont() instanceof FontDescription.Resource(Identifier font))) return false;
        return font.getNamespace().equals("controlify") || font.getPath().startsWith("controller/");
    }

    private static List<Part> parts(Component line) {
        List<Part> parts = new ArrayList<>();
        line.visit((style, text) -> {
            if (!text.isEmpty()) parts.add(new Part(Component.literal(text).setStyle(style), isGlyph(style)));
            return Optional.empty();
        }, Style.EMPTY);
        return parts;
    }

    public static int width(Font font, Component line) {
        float width = 0;
        for (Part part : parts(line)) width += part.glyph() ? font.width(part.text()) * GLYPH_SCALE : font.width(part.text());
        return Math.round(width);
    }

    public static int glyphWidth(Font font, Component glyph) {
        return Math.round(font.width(glyph) * GLYPH_SCALE);
    }

    public static void drawGlyph(GuiGraphicsExtractor graphics, Font font, Component glyph, float x, float y, int color, boolean shadow) {
        float offset = font.lineHeight * (1 - GLYPH_SCALE) / 2f;
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y + offset);
        graphics.pose().scale(GLYPH_SCALE, GLYPH_SCALE);
        graphics.text(font, glyph, 0, 0, color, shadow);
        graphics.pose().popMatrix();
    }

    public static void draw(GuiGraphicsExtractor graphics, Font font, Component line, int x, int y, int color, boolean shadow) {
        float cursor = x;
        for (Part part : parts(line)) {
            if (part.glyph()) {
                drawGlyph(graphics, font, part.text(), cursor, y, color, shadow);
                cursor += font.width(part.text()) * GLYPH_SCALE;
            } else {
                graphics.pose().pushMatrix();
                graphics.pose().translate(cursor, y);
                graphics.text(font, part.text(), 0, 0, color, shadow);
                graphics.pose().popMatrix();
                cursor += font.width(part.text());
            }
        }
    }

    public static void drawCentered(GuiGraphicsExtractor graphics, Font font, Component line, int centerX, int y, int color) {
        draw(graphics, font, line, centerX - width(font, line) / 2, y, color, true);
    }
}
