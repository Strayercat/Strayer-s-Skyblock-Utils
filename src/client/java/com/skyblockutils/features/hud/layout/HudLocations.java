package com.skyblockutils.features.hud.layout;

import com.skyblockutils.features.warp.Warps;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class HudLocations {
    public static final String DEFAULT = "";

    private static final Map<String, String> NAMES = new LinkedHashMap<>();

    static {
        NAMES.put("hub", "Hub");
        NAMES.put("dynamic", "Private Island");
        NAMES.put("garden", "Garden");
        NAMES.put("farming_1", "The Farming Islands");
        NAMES.put("foraging_1", "The Park");
        NAMES.put("foraging_2", "Galatea");
        NAMES.put("combat_1", "Spider's Den");
        NAMES.put("combat_3", "The End");
        NAMES.put("crimson_isle", "Crimson Isle");
        NAMES.put("kuudra", "Kuudra");
        NAMES.put("mining_1", "Gold Mine");
        NAMES.put("mining_2", "Deep Caverns");
        NAMES.put("mining_3", "Dwarven Mines");
        NAMES.put("crystal_hollows", "Crystal Hollows");
        NAMES.put("mineshaft", "Glacite Mineshafts");
        NAMES.put("fishing_1", "Backwater Bayou");
        NAMES.put("winter", "Jerry's Workshop");
        NAMES.put("dungeon_hub", "Dungeon Hub");
        NAMES.put("dungeon", "Catacombs");
        NAMES.put("rift", "The Rift");
        NAMES.put("dark_auction", "Dark Auction");
    }

    private static final String DEFAULT_ICON = "item:compass";
    private static final Map<String, String> WARPS = Map.ofEntries(
            Map.entry("hub", "hub"),
            Map.entry("dynamic", "is"),
            Map.entry("garden", "garden"),
            Map.entry("farming_1", "barn"),
            Map.entry("foraging_1", "park"),
            Map.entry("foraging_2", "moonglade"),
            Map.entry("combat_1", "spider"),
            Map.entry("combat_3", "end"),
            Map.entry("crimson_isle", "isle"),
            Map.entry("kuudra", "isle"),
            Map.entry("mining_1", "golem"),
            Map.entry("mining_2", "deep"),
            Map.entry("mining_3", "dwarves"),
            Map.entry("crystal_hollows", "ch"),
            Map.entry("mineshaft", "tunnel"),
            Map.entry("fishing_1", "bayou"),
            Map.entry("winter", "jerry"),
            Map.entry("dungeon_hub", "dhub"),
            Map.entry("dungeon", "dhub"),
            Map.entry("rift", "rift"),
            Map.entry("dark_auction", "da")
    );

    private HudLocations() {
    }

    public static String name(String key) {
        if (key == null || key.isEmpty()) return "All Locations";
        String name = NAMES.get(key);
        return name != null ? name : prettify(key);
    }

    public static String icon(String key) {
        if (key == null || key.isEmpty()) return DEFAULT_ICON;
        String warp = WARPS.get(key);
        return warp == null ? "" : Warps.byId(warp).icon();
    }

    public static List<String> options(String current) {
        List<String> options = new ArrayList<>();
        options.add(DEFAULT);
        if (current != null && !current.isEmpty() && !NAMES.containsKey(current)) options.add(current);
        options.addAll(NAMES.keySet());
        return options;
    }

    private static String prettify(String key) {
        StringBuilder out = new StringBuilder();
        for (String word : key.split("_")) {
            if (word.isEmpty()) continue;
            if (!out.isEmpty()) out.append(' ');
            out.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1));
        }
        return out.toString();
    }
}
