package com.skyblockutils.utils;

import com.skyblockutils.config.ModConfig;
import net.minecraft.network.chat.TextColor;

public interface GradientColor {
    long CYCLE_MS = 3_000;

    void ssu$setGradient(int from, int to, float position);

    boolean ssu$isGradient();

    int ssu$currentColor();

    static TextColor at(int from, int to, float position) {
        TextColor color = TextColor.fromRgb(mix(from, to, position));
        ((GradientColor) (Object) color).ssu$setGradient(from, to, position);
        return color;
    }

    static int current(int from, int to, float position) {
        if (!ModConfig.INSTANCE.animatedGradient) return mix(from, to, position);
        float phase = position / 2f - (System.currentTimeMillis() % CYCLE_MS) / (float) CYCLE_MS;
        phase -= (float) Math.floor(phase);
        return mix(from, to, 1f - Math.abs(2f * phase - 1f));
    }

    private static int mix(int from, int to, float t) {
        int r = Math.round((from >> 16 & 0xFF) + ((to >> 16 & 0xFF) - (from >> 16 & 0xFF)) * t);
        int g = Math.round((from >> 8 & 0xFF) + ((to >> 8 & 0xFF) - (from >> 8 & 0xFF)) * t);
        int b = Math.round((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
        return r << 16 | g << 8 | b;
    }
}
