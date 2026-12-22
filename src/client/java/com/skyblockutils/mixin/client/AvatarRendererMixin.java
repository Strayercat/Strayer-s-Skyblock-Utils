package com.skyblockutils.mixin.client;

import com.skyblockutils.render.CustomCapes;
import com.skyblockutils.utils.PlayerMarks;
import com.skyblockutils.utils.SSUIndicator;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL")
    )
    private void ssu$applyCustomCape(Avatar entity, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        boolean special = entity instanceof Player player ? PlayerMarks.of(player).special() : SSUIndicator.isSpecialUser(entity.getName().getString());
        state.skin = CustomCapes.apply(entity.getUUID(), special, state.skin);
    }
}
