package com.skyblockutils.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.skyblockutils.utils.GradientColor;
import net.minecraft.network.chat.TextColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.gui.Font$PreparedTextBuilder")
public abstract class FontTextBuilderMixin {
    @WrapOperation(method = "getTextColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/TextColor;getValue()I"))
    private int ssu$animateGradient(TextColor color, Operation<Integer> original) {
        GradientColor gradient = (GradientColor) (Object) color;
        if (gradient == null) return 0;
        return gradient.ssu$isGradient() ? gradient.ssu$currentColor() : original.call(color);
    }
}
