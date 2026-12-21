package com.skyblockutils.features.glowingPlayers;

import java.util.List;

public final class GlowColors {
    public record Entry(String name, int color) {
        public int textColor() {
            return color == 0 ? 0xFF555555 : 0xFF000000 | color;
        }
    }

    public static final List<Entry> ALL = List.of(
            new Entry("Black", 0x000000),
            new Entry("Dark Blue", 0x0000AA),
            new Entry("Dark Green", 0x00AA00),
            new Entry("Dark Aqua", 0x00AAAA),
            new Entry("Dark Red", 0xAA0000),
            new Entry("Dark Purple", 0xAA00AA),
            new Entry("Gold", 0xFFAA00),
            new Entry("Gray", 0xAAAAAA),
            new Entry("Dark Gray", 0x555555),
            new Entry("Blue", 0x5555FF),
            new Entry("Green", 0x55FF55),
            new Entry("Aqua", 0x55FFFF),
            new Entry("Red", 0xFF5555),
            new Entry("Light Purple", 0xFF55FF),
            new Entry("Yellow", 0xFFFF55),
            new Entry("White", 0xFFFFFF)
    );

    private GlowColors() {
    }

    public static Entry of(int color) {
        for (Entry entry : ALL) if (entry.color() == color) return entry;
        return new Entry("Custom", color);
    }
}
