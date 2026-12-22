package com.skyblockutils.mixin.client;

import com.skyblockutils.features.glowingPlayers.PlayerGlow;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityGlowMixin {
    @Inject(at = @At("HEAD"), method = "isCurrentlyGlowing", cancellable = true)
    private void ssu$glow(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof Player player && PlayerGlow.color(player) != null) cir.setReturnValue(true);
    }

    @Inject(at = @At("HEAD"), method = "getTeamColor", cancellable = true)
    private void ssu$glowColor(CallbackInfoReturnable<Integer> cir) {
        if (!((Object) this instanceof Player player)) return;
        Integer color = PlayerGlow.color(player);
        if (color != null) cir.setReturnValue(color);
    }
}
