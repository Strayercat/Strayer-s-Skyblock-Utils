package com.skyblockutils.features.glowingPlayers;

import com.skyblockutils.config.ModConfig;
import com.skyblockutils.features.party.PartyInfo;
import com.skyblockutils.utils.SSUIndicator;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

public final class PlayerGlow {
    private static final int PARTY_COLOR = 0x313E9E;

    private PlayerGlow() {
    }

    // null when SSU doesn't make this player glow
    public static @Nullable Integer color(Player player) {
        if (SSUIndicator.isSpecialUser(player.getName().getString())) return SSUIndicator.prismaticColor();
        if (ModConfig.INSTANCE.partyGlow && PartyInfo.isMember(player.getGameProfile().name())) return PARTY_COLOR;
        for (GlowingPlayers.GlowingPlayer glowing : ModConfig.INSTANCE.getGlowingPlayers()) {
            if (player.getUUID().equals(glowing.getUuid())) return glowing.getColor();
        }
        return null;
    }
}
