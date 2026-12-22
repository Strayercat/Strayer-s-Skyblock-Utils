package com.skyblockutils.features.glowingPlayers;

import com.skyblockutils.config.ModConfig;
import com.skyblockutils.features.party.PartyInfo;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

public final class PlayerGlow {
    private static final int PARTY_COLOR = 0x313E9E;

    private PlayerGlow() {
    }

    // From the glowing players list or the party glow, null when neither applies. Use PlayerMarks to read it
    public static @Nullable Integer chosenColor(Player player) {
        if (ModConfig.INSTANCE.partyGlow && PartyInfo.isMember(player.getGameProfile().name())) return PARTY_COLOR;
        for (GlowingPlayers.GlowingPlayer glowing : ModConfig.INSTANCE.getGlowingPlayers()) {
            if (player.getUUID().equals(glowing.getUuid())) return glowing.getColor();
        }
        return null;
    }
}
