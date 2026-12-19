package com.skyblockutils.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.level.GameType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class TabListUtils {
    private static final Comparator<PlayerInfo> TAB_ORDER = Comparator.<PlayerInfo>comparingInt(p -> -p.getTabListOrder())
            .thenComparingInt(p -> p.getGameMode() == GameType.SPECTATOR ? 1 : 0)
            .thenComparing(p -> p.getTeam() != null ? p.getTeam().getName() : "", String::compareToIgnoreCase)
            .thenComparing(p -> p.getProfile().name(), String::compareToIgnoreCase);

    private TabListUtils() {
    }

    public static List<String> lines() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return List.of();

        return client.player.connection.getListedOnlinePlayers().stream()
                .sorted(TAB_ORDER)
                .map(info -> info.getTabListDisplayName() != null ? info.getTabListDisplayName().getString() : "")
                .toList();
    }

    public static List<String> section(String header) {
        List<String> lines = lines();
        List<String> result = new ArrayList<>();

        int start = -1;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).trim().startsWith(header)) {
                start = i + 1;
                break;
            }
        }
        if (start == -1) return result;

        for (int i = start; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank() || !line.startsWith(" ")) break;
            result.add(line.trim());
        }
        return result;
    }
}
