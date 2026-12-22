package com.skyblockutils.dev;

import com.skyblockutils.utils.GemColor;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.client.Minecraft;

import java.util.Locale;

public final class DevMode {
    private static boolean unlocked = false;

    private DevMode() {
    }

    // Stays as last reported by the SSU server, so losing the connection doesn't lock it again
    public static boolean isUnlocked() {
        return unlocked;
    }

    public static String ownKey() {
        return Minecraft.getInstance().getUser().getName().toLowerCase(Locale.ROOT);
    }

    public static void onGemReceived(String key, GemColor color) {
        if (!key.equals(ownKey())) return;
        boolean special = color == GemColor.SPECIAL;
        if (special == unlocked) return;
        unlocked = special;
        refreshCommands();
    }

    private static void refreshCommands() {
        try {
            ClientCommands.refreshCommandCompletions();
        } catch (IllegalStateException ignored) {
            // Not in a world yet, the commands get checked again when joining one
        }
    }
}
