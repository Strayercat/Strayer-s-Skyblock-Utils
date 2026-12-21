package com.skyblockutils.features.dungeons;

import com.skyblockutils.config.ModConfig;
import com.skyblockutils.utils.GuiBlocker;
import com.skyblockutils.utils.OnScreenNotification;
import com.skyblockutils.utils.SideBarUtils;
import net.minecraft.client.Minecraft;

import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.skyblockutils.utils.Scheduler.scheduler;

public class AutoRejoin {
    private static boolean autoRejoinEnabled = false;
    private static String currentFloor = "";
    private static boolean partialParty = false;
    private static final Pattern CATACOMBS = Pattern.compile("The Catacombs \\(([FM])([1-7])\\)");

    public static boolean isEnabled() {
        return autoRejoinEnabled;
    }

    public static String floor() {
        return currentFloor;
    }

    public static String detectCurrentFloor() {
        String floor = matchFloor(SideBarUtils.location);
        if (!floor.isEmpty()) return floor;
        for (String line : SideBarUtils.getSidebarLines()) {
            floor = matchFloor(line.replaceAll("(?i)§.", ""));
            if (!floor.isEmpty()) return floor;
        }
        return "";
    }

    private static String matchFloor(String text) {
        Matcher matcher = CATACOMBS.matcher(text);
        return matcher.find() ? matcher.group(1) + matcher.group(2) : "";
    }

    public static void enable(String floor) {
        autoRejoinEnabled = true;
        currentFloor = floor;
    }

    public static void disable() {
        autoRejoinEnabled = false;
        currentFloor = "";
    }

    public static void autoRejoin(String message) {
        if (!autoRejoinEnabled) return;
        if (Minecraft.getInstance().player == null) return;

        if (message.contains("left the party.") || message.contains("has disbanded the party!") || message.contains("has been removed from the party.")) {
            partialParty = true;
            return;
        }

        if (message.contains("Click HERE to re-queue")) {
            if (ModConfig.INSTANCE.autoRejoinReminders) {
                OnScreenNotification.builder()
                        .title("AUTO-REJOIN REMINDER")
                        .subtitle("Auto-rejoin is still enabled ;)\nSelected floor: " + currentFloor)
                        .tickTime(100)
                        .withSound(true)
                        .send();
            }

            if (DowntimeTracker.downtimeRequested) {
                OnScreenNotification.builder()
                        .title("AUTO-REJOIN PAUSED")
                        .subtitle("Someone requested downtime, auto-rejoin has paused. Run a '!m1' format command again to resume.")
                        .tickTime(100)
                        .withSound(true)
                        .send();
                return;
            }

            if (partialParty) {
                OnScreenNotification.builder()
                        .title("AUTO-REJOIN PAUSED")
                        .subtitle("Your party is not full. Get a full party and run a '!m1' format command again to resume.")
                        .tickTime(100)
                        .withSound(true)
                        .send();
                return;
            }

            scheduler.schedule(() -> Minecraft.getInstance().execute(() -> {
                if (Minecraft.getInstance().player == null || !autoRejoinEnabled || currentFloor.length() < 2) return;
                partialParty = false;
                GuiBlocker.shouldHideScreen = true;
                Minecraft.getInstance().player.connection.sendCommand("joindungeon " + ((currentFloor.startsWith("M") ? "MASTER_" : "") + "CATACOMBS_FLOOR_" + DungeonPartyCommands.translations.get(Character.getNumericValue(currentFloor.charAt(1)))));
            }), Math.round(ModConfig.INSTANCE.autoRejoinTimer * 1000), TimeUnit.MILLISECONDS);
        }
    }

    public static void resetAutoRejoin() {
        autoRejoinEnabled = false;
        currentFloor = "";
        partialParty = false;
    }
}
