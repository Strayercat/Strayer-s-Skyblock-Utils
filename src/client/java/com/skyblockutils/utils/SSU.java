package com.skyblockutils.utils;

import com.skyblockutils.config.ModConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

public class SSU {
    public static final String NAMESPACE = "skyblockutils";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(NAMESPACE, path);
    }

    public static Component getName() {
        return buildPrefix(false, false);
    }

    public static Component getFullName() {
        return buildPrefix(true, false);
    }

    public static Component getHudTitle() {
        return buildPrefix(true, true);
    }

    private static Component buildPrefix(boolean fullName, boolean forHud) {
        int colorStart = ModStyle.getColor(ModConfig.INSTANCE.colorStyle, ModStyle.ColorType.TITLE_START);
        int colorEnd = ModStyle.getColor(ModConfig.INSTANCE.colorStyle, ModStyle.ColorType.TITLE_END);
        MutableComponent result = Component.empty();
        if (!forHud) result.append(Component.literal("§7["));
        result.append(gradientText(fullName ? "Strayer's Skyblock Utils" : "SSU", colorStart, colorEnd));
        if (!forHud) result.append(Component.literal("§7] "));
        return result;
    }

    public static MutableComponent gradientText(String message, int colorFrom, int colorTo) {
        MutableComponent result = Component.empty();
        int len = message.length();

        for (int i = 0; i < len; i++) {
            float t = (len == 1) ? 0f : (float) i / (len - 1);
            result.append(Component.literal(String.valueOf(message.charAt(i)))
                    .setStyle(net.minecraft.network.chat.Style.EMPTY.withColor(GradientColor.at(colorFrom, colorTo, t))));
        }

        return result;
    }
}