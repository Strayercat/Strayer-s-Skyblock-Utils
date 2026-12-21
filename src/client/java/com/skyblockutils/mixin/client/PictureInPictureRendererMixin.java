package com.skyblockutils.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.skyblockutils.features.glowingPlayers.PlayerPreview;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PictureInPictureRenderer.class)
public abstract class PictureInPictureRendererMixin {
    @Shadow
    private @Nullable GpuTextureView textureView;

    @Inject(method = "blitTexture", at = @At("HEAD"))
    private void ssu$glowOutline(PictureInPictureRenderState renderState, GuiRenderState guiRenderState, CallbackInfo ci) {
        if (textureView == null || !(renderState instanceof GuiEntityRenderState entity)) return;
        Integer color = PlayerPreview.glow(entity.renderState());
        if (color == null) return;
        TextureSetup setup = TextureSetup.singleTexture(textureView, RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST));
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                guiRenderState.addBlitToCurrentLayer(new BlitRenderState(RenderPipelines.OUTLINE_NO_CULL, setup, renderState.pose(),
                        renderState.x0() + dx, renderState.y0() + dy, renderState.x1() + dx, renderState.y1() + dy,
                        0f, 1f, 1f, 0f, 0xFF000000 | color, renderState.scissorArea(), null));
            }
        }
        guiRenderState.up();
    }
}
