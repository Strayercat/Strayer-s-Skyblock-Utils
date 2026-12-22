package com.skyblockutils.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.skyblockutils.features.tooltip.TooltipScroll;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2ic;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsTooltipMixin {
    @Shadow
    @Final
    private Matrix3x2fStack pose;

    @Shadow
    private @Nullable Style hoveredTextStyle;

    @Unique
    private int ssu$tooltipX;

    @Unique
    private int ssu$tooltipY;

    @WrapOperation(method = "tooltip", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;positionTooltip(IIIIII)Lorg/joml/Vector2ic;"))
    private Vector2ic ssu$positionTooltip(ClientTooltipPositioner positioner, int screenWidth, int screenHeight, int x, int y,
                                          int width, int height, Operation<Vector2ic> original) {
        TooltipScroll.setSuppressed(hoveredTextStyle != null && !(hoveredTextStyle.getHoverEvent() instanceof HoverEvent.ShowItem));
        float scale = TooltipScroll.scale();
        Vector2ic position = TooltipScroll.apply(original.call(positioner, screenWidth, screenHeight, x, y,
                Math.round(width * scale), Math.round(height * scale)), width, height);
        ssu$tooltipX = position.x();
        ssu$tooltipY = position.y();
        return position;
    }

    @Inject(method = "tooltip", at = @At(value = "INVOKE", target = "Lorg/joml/Matrix3x2fStack;pushMatrix()Lorg/joml/Matrix3x2fStack;", shift = At.Shift.AFTER))
    private void ssu$scaleTooltip(Font font, List<ClientTooltipComponent> lines, int xo, int yo, ClientTooltipPositioner positioner,
                                  @Nullable Identifier style, CallbackInfo ci) {
        float scale = TooltipScroll.scale();
        if (scale == 1f) return;
        pose.translate(ssu$tooltipX, ssu$tooltipY);
        pose.scale(scale, scale);
        pose.translate(-ssu$tooltipX, -ssu$tooltipY);
    }
}
