package com.skyblockutils.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.regex.Pattern;

public class SideBarUtils {
    public static String location = "";
    public static Minecraft client = Minecraft.getInstance();

    private static final String LOCATION_INDICATOR = "\uE067";

    private static final String WIND_COMPASS_ICON_LEFT = "\uE060";
    private static final String WIND_COMPASS_ICON_RIGHT = "\uE061";
    private static final String WIND_COMPASS_SPINNER = "≈";

    private static final Pattern DATE_LINE = Pattern.compile("\\d{2}/\\d{2}/\\d{2} .*");
    private static final Pattern WEBSITE_LINE = Pattern.compile("www.hypixel.net");

    // text keeps its color codes, clean doesn't
    public record Line(String text, String clean) {
    }

    private static List<Line> lines = List.of();
    private static List<String> contentLines = List.of();
    private static @Nullable ClientLevel linesLevel;

    private static @Nullable ClientLevel trackedLevel;
    private static @Nullable Objective lastSeenSidebar;
    private static @Nullable Objective staleSidebar;
    private static boolean sidebarCleared = false;
    private static boolean ready = false;

    public static boolean isNotReady() {
        return !ready;
    }

    public static void tick() {
        ClientLevel level = client.level;
        if (level != trackedLevel) {
            trackedLevel = level;
            staleSidebar = lastSeenSidebar;
            sidebarCleared = false;
            ready = false;
            location = "";
        }
        linesLevel = level;
        if (level == null) {
            setLines(List.of());
            lastSeenSidebar = null;
            return;
        }

        Scoreboard scoreboard = level.getScoreboard();
        Objective sidebar = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
        setLines(sidebar == null ? List.of() : readLines(scoreboard, sidebar));
        lastSeenSidebar = sidebar;
        if (sidebar == null) {
            sidebarCleared = true;
            return;
        }
        if (!ready && !sidebarCleared && sidebar == staleSidebar) return;

        String found = readLocation();
        if (found == null) return;
        location = found;
        ready = true;
    }

    private static void setLines(List<Line> read) {
        lines = read;
        contentLines = read.stream().filter(SideBarUtils::isContent).map(Line::text).toList();
    }

    private static @Nullable String readLocation() {
        for (Line line : lines) {
            if (line.clean().contains(LOCATION_INDICATOR) || line.clean().contains("ф")) {
                return line.clean().replace(LOCATION_INDICATOR, "").trim();
            }
        }
        return null;
    }

    private static List<Line> readLines(Scoreboard scoreboard, Objective sidebar) {
        return scoreboard.listPlayerScores(sidebar).stream()
                .sorted((a, b) -> Integer.compare(b.value(), a.value()))
                .map(entry -> {
                    PlayerTeam team = scoreboard.getPlayersTeam(entry.owner());
                    return team != null
                            ? team.getPlayerPrefix().getString() + entry.owner() + team.getPlayerSuffix().getString()
                            : entry.owner();
                })
                .map(text -> new Line(isWindCompassLine(text) ? text : text.trim(), TextUtils.clean(text)))
                .toList();
    }

    // Read once per tick, everything that needs the sidebar shares this list
    public static List<Line> lines() {
        return client.level == null || client.level != linesLevel ? List.of() : lines;
    }

    // Without the empty lines, the date line and the website line
    public static List<String> contentLines() {
        return client.level == null || client.level != linesLevel ? List.of() : contentLines;
    }

    private static boolean isContent(Line line) {
        return !line.clean().isEmpty() && !DATE_LINE.matcher(line.clean()).matches() && !WEBSITE_LINE.matcher(line.clean()).matches();
    }

    private static boolean isWindCompassLine(String line) {
        return line.contains(WIND_COMPASS_ICON_LEFT)
                || line.contains(WIND_COMPASS_ICON_RIGHT)
                || line.contains(WIND_COMPASS_SPINNER);
    }

    public static void resetLocation() {
        location = "";
        ready = false;
        trackedLevel = null;
        lastSeenSidebar = null;
    }
}