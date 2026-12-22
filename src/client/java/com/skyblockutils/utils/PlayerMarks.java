package com.skyblockutils.utils;

import com.skyblockutils.dev.PerfMeter;
import com.skyblockutils.features.glowingPlayers.PlayerGlow;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

// What SSU shows on a player. Every part of the player's rendering asks for this, so it's only worked out once per second.
public record PlayerMarks(String name, boolean user, boolean special, boolean vip, @Nullable Integer glow) {
    private static final int REFRESH_TICKS = 20;
    private static final TickCache<Player, PlayerMarks> CACHE = new TickCache<>(REFRESH_TICKS, PlayerMarks::read);

    public static PlayerMarks of(Player player) {
        // The singleplayer server and mods like Entity Culling ask from other threads
        if (!Minecraft.getInstance().isSameThread()) return read(player);
        long start = PerfMeter.start();
        PlayerMarks marks = CACHE.get(player);
        PerfMeter.stopFrame("Player checks", start);
        return marks;
    }

    private static PlayerMarks read(Player player) {
        String name = player.getName().getString();
        return new PlayerMarks(name, SSUIndicator.isUser(name), SSUIndicator.isSpecialUser(name), SSUIndicator.isVipUser(name), PlayerGlow.chosenColor(player));
    }

    // null when SSU doesn't make this player glow
    public @Nullable Integer glowColor() {
        return special ? Integer.valueOf(SSUIndicator.prismaticColor()) : glow;
    }

    public boolean glows() {
        return special || glow != null;
    }
}
