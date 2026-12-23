package com.skyblockutils.mixin.client;

import com.skyblockutils.utils.GradientColor;
import net.minecraft.network.chat.TextColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(TextColor.class)
public abstract class TextColorMixin implements GradientColor {
    @Unique
    private boolean ssu$gradient;
    @Unique
    private int ssu$from;
    @Unique
    private int ssu$to;
    @Unique
    private float ssu$position;

    @Override
    public void ssu$setGradient(int from, int to, float position) {
        ssu$gradient = true;
        ssu$from = from;
        ssu$to = to;
        ssu$position = position;
    }

    @Override
    public boolean ssu$isGradient() {
        return ssu$gradient;
    }

    @Override
    public int ssu$currentColor() {
        return GradientColor.current(ssu$from, ssu$to, ssu$position);
    }
}
