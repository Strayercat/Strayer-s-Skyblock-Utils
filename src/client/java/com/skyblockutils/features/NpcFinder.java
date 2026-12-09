package com.skyblockutils.features;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.skyblockutils.ModFunctions;
import com.skyblockutils.StrayersSkyblockUtilsClient;
import com.skyblockutils.config.ModConfig;
import com.skyblockutils.utils.ModStyle;
import com.skyblockutils.utils.Resources;
import com.skyblockutils.utils.SSU;
import com.skyblockutils.utils.SkyblockAreas;
import com.skyblockutils.utils.WaypointRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NpcFinder {
    public record Npc(String name, String location, String subLocation, BlockPos coordinates) {
    }

    public static final List<Npc> NPCS = new ArrayList<>();
    private static final Map<String, String> WARPS = new HashMap<>();

    static {
        Resources.json("data/npcs.json").entrySet().forEach(area -> area.getValue().getAsJsonObject().entrySet().forEach(npc -> {
            JsonArray value = npc.getValue().getAsJsonArray();
            if (!value.isEmpty() && value.get(0).isJsonArray()) {
                for (JsonElement element : value) {
                    JsonArray entry = element.getAsJsonArray();
                    NPCS.add(new Npc(npc.getKey(), area.getKey(), entry.get(0).getAsString(),
                            new BlockPos(entry.get(1).getAsInt(), entry.get(2).getAsInt(), entry.get(3).getAsInt())));
                }
            } else {
                NPCS.add(new Npc(npc.getKey(), area.getKey(), null,
                        new BlockPos(value.get(0).getAsInt(), value.get(1).getAsInt(), value.get(2).getAsInt())));
            }
        }));

        Resources.json("data/warps.json").entrySet().forEach(e -> {
            String warp = e.getValue().getAsString();
            if (!warp.isBlank()) WARPS.put(e.getKey(), warp);
        });
    }

    private static final int MAX_CALLBACKS = 200;
    private static final Map<String, Npc> pendingCallbacks = new LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Npc> eldest) {
            return size() > MAX_CALLBACKS;
        }
    };

    private static Npc pendingWarp;
    private static ClientLevel warpLevel;
    private static long warpTime;
    private static final long WARP_TIMEOUT_MS = 30_000;

    private static String getWarp(Npc npc) {
        if (npc.subLocation() != null && WARPS.containsKey(npc.subLocation())) return WARPS.get(npc.subLocation());
        return WARPS.get(npc.location());
    }

    public static void handleCallback(String id) {
        Npc npc = pendingCallbacks.get(id);
        if (npc == null) return;

        String currentLocation = SkyblockAreas.current();
        if (!npc.location().equals(currentLocation)) {
            ModFunctions.sendSystemMessage("§cYou need to be in §eThe " + npc.location() + " §cto display this waypoint.", false);
            return;
        }

        addToBeMarked(npc);
        ModFunctions.sendSystemMessage("§aWaypoint displayed.", false);
    }

    public static void handleWarpCallback(String id) {
        Npc npc = pendingCallbacks.get(id);
        if (npc == null) return;

        if (npc.location().equals(SkyblockAreas.current())) {
            addToBeMarked(npc);
            ModFunctions.sendSystemMessage("§aWaypoint displayed.", false);
            return;
        }

        String warp = getWarp(npc);
        if (warp == null) {
            ModFunctions.sendSystemMessage("§cNo warp recorded for §e" + (npc.subLocation() != null ? npc.subLocation() : npc.location()) + "§c.", false);
            return;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        client.player.connection.sendCommand("warp " + warp);
        pendingWarp = npc;
        warpLevel = client.level;
        warpTime = System.currentTimeMillis();
    }

    private static final List<Npc> toBeMarked = new ArrayList<>();

    public static void addToBeMarked(Npc npc) {
        if (!toBeMarked.contains(npc)) toBeMarked.add(npc);
    }

    public static void clear() {
        toBeMarked.clear();
        pendingCallbacks.clear();
    }

    public static void onWorldRender(LevelRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        String currentLocation = SkyblockAreas.current();

        if (pendingWarp != null) {
            if (System.currentTimeMillis() - warpTime > WARP_TIMEOUT_MS) {
                pendingWarp = null;
            } else if (client.level != warpLevel && pendingWarp.location().equals(currentLocation)) {
                addToBeMarked(pendingWarp);
                ModFunctions.sendSystemMessage("§aWaypoint displayed.", false);
                pendingWarp = null;
            }
        }

        toBeMarked.removeIf(npc ->
                client.player.blockPosition().closerThan(npc.coordinates(), 5.0)
        );

        for (Npc npc : toBeMarked) {
            if (npc.location().equals(currentLocation)) {
                String label = npc.subLocation() != null ? npc.name() + " (" + npc.subLocation() + ")" : npc.name();
                WaypointRenderer.render(context, new WaypointRenderer.Waypoint(npc.coordinates(), label, ModStyle.getColor(ModConfig.INSTANCE.colorStyle, ModStyle.ColorType.WAYPOINT), WaypointRenderer.WaypointStyle.BADGE), -1);
            }
        }
    }

    private static Component buildTooltip(Npc npc) {
        String warp = getWarp(npc);
        MutableComponent tooltip = Component.empty()
                .append(Component.literal("Left-click: ").withStyle(ChatFormatting.YELLOW))
                .append(Component.literal("Display waypoint\n").withStyle(ChatFormatting.GRAY))
                .append(Component.literal("Right-click: ").withStyle(ChatFormatting.YELLOW))
                .append(Component.literal("Warp there and display waypoint\n").withStyle(ChatFormatting.GRAY));

        if (warp == null) {
            tooltip.append(Component.literal("No warp recorded for this location").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        } else {
            tooltip.append(Component.literal("Uses /warp " + warp + "\n").withStyle(ChatFormatting.DARK_GRAY))
                    .append(Component.literal("The warp must be unlocked, otherwise it won't work").withStyle(ChatFormatting.RED));
        }
        return tooltip;
    }

    public static void handleCommand(String npcName) {
        if (!StrayersSkyblockUtilsClient.isInSkyblock) {
            ModFunctions.sendSystemMessage("§cYou must be in skyblock to use this feature.", false);
            return;
        }

        List<Npc> matches = NPCS.stream()
                .filter(npc -> npc.name().equalsIgnoreCase(npcName))
                .toList();

        if (matches.isEmpty()) {
            ModFunctions.sendSystemMessage("§cNo NPC found with name: " + npcName, false);
            return;
        }

        String currentLocation = SkyblockAreas.current();

        MutableComponent message = Component.empty()
                .append(SSU.getFullName())
                .append(Component.literal(matches.getFirst().name() + " can be found in these locations:\n"));

        for (int i = 0; i < matches.size(); i++) {
            Npc match = matches.get(i);
            String id = java.util.UUID.randomUUID().toString().replace("-", "");
            pendingCallbacks.put(id, match);

            Component waypointButton = Component.literal("[Display Waypoint]")
                    .setStyle(Style.EMPTY
                            .withColor(ChatFormatting.GREEN)
                            .withClickEvent(new ClickEvent.RunCommand("/snpc " + id))
                            .withHoverEvent(new HoverEvent.ShowText(buildTooltip(match))));

            String label;
            if (match.subLocation() == null) label = match.location();
            else if (match.location().equals(currentLocation)) label = match.subLocation();
            else label = match.location() + " (" + match.subLocation() + ")";

            boolean varies = match.coordinates().getX() == 20000;

            if (i > 0) message.append(Component.literal("\n"));

            message.append(Component.literal("    - ").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(label).setStyle(Style.EMPTY.withColor(ModStyle.main())))
                    .append(varies
                            ? Component.literal(": Location varies").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC)
                            : Component.literal(": " + match.coordinates().getX() + " " +
                            match.coordinates().getY() + " " +
                            match.coordinates().getZ() + " ").withStyle(ChatFormatting.GRAY))
                    .append(varies ? Component.empty() : waypointButton);
        }

        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        client.player.sendSystemMessage(message);
    }
}