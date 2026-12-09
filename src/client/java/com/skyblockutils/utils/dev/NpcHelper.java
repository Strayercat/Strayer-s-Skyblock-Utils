package com.skyblockutils.utils.dev;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class NpcHelper {
    private static final List<NpcEntry> npcs = new ArrayList<>();
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    private record NpcLocation(String area, BlockPos pos) {}

    private static class NpcEntry {
        String name;
        List<NpcLocation> locations = new ArrayList<>();

        public NpcEntry(String name, String area, BlockPos pos) {
            this.name = name;
            locations.add(new NpcLocation(area, pos));
        }

        public void addLocation(String area, BlockPos pos) {
            if (locations.stream().noneMatch(loc -> loc.pos().equals(pos))) {
                locations.add(new NpcLocation(area, pos));
            }
        }
    }

    public static void addNpc(String name, String area, BlockPos pos) {
        npcs.stream()
                .filter(npc -> npc.name.equals(name))
                .findFirst()
                .ifPresentOrElse(
                        npc -> npc.addLocation(area, pos),
                        () -> npcs.add(new NpcEntry(name, area, pos))
                );
    }

    private static JsonArray coords(BlockPos pos) {
        JsonArray array = new JsonArray();
        array.add(pos.getX());
        array.add(pos.getY());
        array.add(pos.getZ());
        return array;
    }

    public static JsonObject parseNpcList() {
        JsonObject root = new JsonObject();

        for (NpcEntry npc : npcs) {
            if (npc.locations.size() == 1) {
                root.add(npc.name, coords(npc.locations.getFirst().pos()));
                continue;
            }

            JsonArray locations = new JsonArray();
            for (NpcLocation loc : npc.locations) {
                JsonArray entry = new JsonArray();
                entry.add(loc.area());
                coords(loc.pos()).forEach(entry::add);
                locations.add(entry);
            }
            root.add(npc.name, locations);
        }

        return root;
    }

    public static boolean copyArrayToClipboard() {
        if (npcs.isEmpty()) return false;

        String text = parseNpcList().entrySet().stream()
                .map(e -> GSON.toJson(new JsonPrimitive(e.getKey())) + ": " + GSON.toJson(e.getValue()) + ",")
                .collect(Collectors.joining("\n"))
                .replace(",", ", ")
                .replace(",  ", ", ");

        Minecraft.getInstance().keyboardHandler.setClipboard(text);
        npcs.clear();
        return true;
    }
}