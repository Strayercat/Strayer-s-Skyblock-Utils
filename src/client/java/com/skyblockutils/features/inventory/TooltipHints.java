package com.skyblockutils.features.inventory;

import com.skyblockutils.compat.controller.ControllerSupport;
import com.skyblockutils.config.ModConfig;
import com.skyblockutils.utils.ModStyle;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class TooltipHints {
    private TooltipHints() {
    }

    // "[SSU] Press <key> to <action>"
    public static Component press(KeyMapping key, ControllerSupport.Glyph glyph, String action) {
        return line().append(gray("Press ")).append(ControllerSupport.keyHint(key, glyph)).append(gray(" to " + action));
    }

    public static MutableComponent line() {
        return Component.literal("[SSU] ").withColor(ModStyle.getColor(ModConfig.INSTANCE.colorStyle, ModStyle.ColorType.MAIN));
    }

    public static Component gray(String text) {
        return Component.literal(text).withStyle(ChatFormatting.GRAY);
    }
}
