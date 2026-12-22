package com.skyblockutils.features.inventory;

import com.skyblockutils.ModCommands;
import com.skyblockutils.ModFunctions;
import com.skyblockutils.config.ConfigScreen;
import com.skyblockutils.features.NpcFinder;
import com.skyblockutils.features.browser.InGameBrowser;
import com.skyblockutils.features.glowingPlayers.GlowingPlayers;
import com.skyblockutils.features.glowingPlayers.GlowingPlayersScreen;
import com.skyblockutils.features.hud.layout.HudEditScreen;
import com.skyblockutils.features.cofl.CoflLookup;
import com.skyblockutils.features.dungeons.AutoRejoin;
import com.skyblockutils.features.dungeons.DowntimeTracker;
import com.skyblockutils.features.slayer.CarryTracker;
import com.skyblockutils.features.wiki.WikiLookup;
import com.skyblockutils.utils.ScreenOpener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public record ButtonAction(Type type, String value) {
    public static final ButtonAction NONE = new ButtonAction(Type.COMMAND, "");

    public enum Type {
        COMMAND("Command", ""),
        CHAT("Chat", "chat:"),
        URL("URL", "url:"),
        SSU("SSU", "ssu:");

        public final String label;
        public final String prefix;

        Type(String label, String prefix) {
            this.label = label;
            this.prefix = prefix;
        }
    }

    public record Param(String key, String label, String hint, boolean number, Supplier<List<String>> choices, String fallback) {
        static Param text(String key, String label, String hint) {
            return new Param(key, label, hint, false, null, "");
        }

        static Param number(String hint) {
            return new Param("amount", "Amount", hint, true, null, "");
        }

        static Param choice(String key, String label, Supplier<List<String>> choices, String fallback) {
            return new Param(key, label, "", false, choices, fallback);
        }

        public boolean isChoice() {
            return choices != null;
        }
    }

    public enum Ssu {
        WIKI("wiki", "Wiki", "Lookup", Param.text("item", "Item", "blank = default")),
        COFL("cofl", "SkyCofl", "Lookup", Param.text("item", "Item", "blank = default")),
        SKYCRYPT("skycrypt", "SkyCrypt", "Lookup", Param.text("username", "User", "blank = you")),
        SKYCRYPT_HOME("skycrypthome", "SkyCrypt Home", "Lookup"),
        NPC_FINDER("npcfinder", "NPC Finder", "Lookup", Param.text("npc", "NPC", "npc name")),
        HUD("hud", "HUD Editor", "Screens"),
        CONFIG("config", "SSU Config", "Screens"),
        CHAT_FILTERS("chatfilters", "Chat Filters", "Screens"),
        BUTTONS("buttons", "Button Editor", "Screens"),
        GLOWING_PLAYERS("glowingplayers", "Glowing Players", "Screens"),
        WAYPOINT_ADD("waypointadd", "Waypoint Here", "Waypoints",
                Param.text("name", "Name", "blank = Waypoint"),
                Param.choice("type", "Type", () -> ModCommands.WAYPOINT_TYPES, "banner")),
        WAYPOINT_REMOVE("waypointremove", "Remove Nearest Waypoint", "Waypoints"),
        WAYPOINT_CLEAR("waypointclear", "Clear Waypoints", "Waypoints"),
        GLOWING_ADD("glowingadd", "Add Glowing Player", "Glowing",
                Param.text("username", "User", "username"),
                Param.choice("color", "Color", () -> GlowingPlayers.MINECRAFT_COLORS.keySet().stream().sorted().toList(), "GOLD")),
        GLOWING_REMOVE("glowingremove", "Remove Glowing Player", "Glowing", Param.text("username", "User", "username")),
        GLOWING_CLEAR("glowingclear", "Clear Glowing Players", "Glowing"),
        GLOWING_LIST("glowinglist", "List Glowing Players", "Glowing"),
        CARRY_START("carry", "Start Carry", "Slayer",
                Param.text("username", "User", "username"),
                Param.number("carries"),
                Param.text("price", "Price", "price per carry")),
        CARRY_ADJUST("carryadjust", "Adjust Carry", "Slayer",
                Param.text("username", "User", "username"),
                Param.number("+/- count, blank = 1")),
        CARRY_STOP("carrystop", "Stop Carry", "Slayer", Param.text("username", "User", "blank = all")),
        SLAYER_RESET("slayerreset", "Reset Slayer Session", "Slayer"),
        AUTO_REJOIN("autorejoin", "Auto Rejoin", "Other", Param.choice("floor", "Floor", () -> ModCommands.FLOORS, "")),
        AUTO_REJOIN_CURRENT("autorejoincurrent", "Auto Rejoin Current Floor", "Other", "dungeon"),
        DOWNTIME("downtime", "Manual Downtime", "Other", "dungeon"),
        RECIPES_CLEAR("recipesclear", "Unpin All Recipes", "Other"),
        RECIPES_REMOVE("recipesremove", "Unpin Recipe", "Other", Param.text("item", "Item", "blank = current")),
        PARTY_INVITES("partyinvites", "Party Invites", "Other");

        public final String id;
        public final String label;
        public final String group;
        public final String location;
        public final List<Param> params;

        Ssu(String id, String label, String group, Param... params) {
            this(id, label, group, "", params);
        }

        Ssu(String id, String label, String group, String location) {
            this(id, label, group, location, new Param[0]);
        }

        Ssu(String id, String label, String group, String location, Param[] params) {
            this.id = id;
            this.label = label;
            this.group = group;
            this.location = location;
            this.params = List.of(params);
        }

        public boolean availableIn(String currentLocation) {
            return location.isEmpty() || location.equals(currentLocation);
        }

        public static Ssu byId(String value) {
            String id = ssuId(value);
            for (Ssu action : values()) if (action.id.equalsIgnoreCase(id)) return action;
            return null;
        }

        void run(Map<String, String> args) {
            Consumer<Component> feedback = ModCommands::feedback;
            switch (this) {
                case WIKI -> WikiLookup.openFromCommand(blankToNull(args.get("item")));
                case COFL -> CoflLookup.openFromCommand(blankToNull(args.get("item")));
                case SKYCRYPT -> ModCommands.openSkyCryptChecked(args.get("username"));
                case SKYCRYPT_HOME -> ModCommands.openSkyCryptHome();
                case NPC_FINDER -> {
                    String npc = args.getOrDefault("npc", "").trim();
                    if (npc.isEmpty()) missing("NPC");
                    else NpcFinder.handleCommand(npc);
                }
                case HUD -> ScreenOpener.openNextTick(HudEditScreen::new);
                case CONFIG -> ScreenOpener.openNextTick(ConfigScreen::create);
                case CHAT_FILTERS -> ScreenOpener.openNextTick(ConfigScreen::createChatFilters);
                case BUTTONS -> ScreenOpener.openNextTick(ButtonEditScreen::new);
                case GLOWING_PLAYERS -> ScreenOpener.openNextTick(GlowingPlayersScreen::open);
                case WAYPOINT_ADD -> ModCommands.addWaypointHere(args.get("name"), args.get("type"));
                case WAYPOINT_REMOVE -> ModCommands.removeNearestWaypoint(feedback);
                case WAYPOINT_CLEAR -> ModCommands.clearWaypoints(feedback);
                case GLOWING_ADD -> {
                    String user = args.getOrDefault("username", "").trim();
                    if (user.isEmpty()) missing("username");
                    else ModCommands.addGlowingPlayer(user, args.get("color"));
                }
                case GLOWING_REMOVE -> {
                    String user = args.getOrDefault("username", "").trim();
                    if (user.isEmpty()) missing("username");
                    else GlowingPlayers.remove(user, false);
                }
                case GLOWING_CLEAR -> ModCommands.clearGlowingPlayers();
                case GLOWING_LIST -> ModCommands.listGlowingPlayers();
                case CARRY_START -> {
                    String user = args.getOrDefault("username", "").trim();
                    String price = args.getOrDefault("price", "").trim();
                    Integer amount = parseInt(args.get("amount"));
                    if (!ModCommands.validUsername(user)) missing("valid username");
                    else if (amount == null || amount < 1) missing("amount of at least 1");
                    else if (price.isEmpty()) missing("price");
                    else CarryTracker.start(user, amount, price);
                }
                case CARRY_ADJUST -> {
                    String user = args.getOrDefault("username", "").trim();
                    String raw = args.getOrDefault("amount", "").trim();
                    Integer amount = raw.isEmpty() ? Integer.valueOf(1) : parseInt(raw);
                    if (user.isEmpty()) missing("username");
                    else if (amount == null || amount == 0) missing("non-zero amount");
                    else CarryTracker.adjust(user, amount);
                }
                case CARRY_STOP -> CarryTracker.stop(blankToNull(args.get("username")));
                case SLAYER_RESET -> ModCommands.resetSlayer();
                case DOWNTIME -> DowntimeTracker.toggleManualDowntime();
                case AUTO_REJOIN_CURRENT -> {
                    String floor = AutoRejoin.detectCurrentFloor();
                    if (floor.isEmpty()) ModFunctions.sendSystemMessage("§cCouldn't detect your current dungeon floor.", false);
                    else ModCommands.autoRejoin(floor);
                }
                case AUTO_REJOIN -> {
                    String floor = args.getOrDefault("floor", "").trim();
                    if (floor.isEmpty()) missing("floor");
                    else ModCommands.autoRejoin(floor);
                }
                case RECIPES_CLEAR -> ModCommands.clearRecipes(feedback);
                case RECIPES_REMOVE -> ModCommands.removeRecipe(args.get("item"), feedback);
                case PARTY_INVITES -> ModCommands.showPartyInvites();
            }
        }

        private void missing(String what) {
            ModFunctions.sendSystemMessage("§cButton action \"" + label + "\" needs a " + what + ".", false);
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static Integer parseInt(String value) {
        if (value == null) return null;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String ssuId(String value) {
        if (value == null) return "";
        int query = value.indexOf('?');
        return (query < 0 ? value : value.substring(0, query)).trim();
    }

    public static Map<String, String> ssuArgs(String value) {
        Map<String, String> args = new LinkedHashMap<>();
        if (value == null) return args;
        int query = value.indexOf('?');
        if (query < 0) return args;
        for (String part : value.substring(query + 1).split("&")) {
            if (part.isEmpty()) continue;
            int eq = part.indexOf('=');
            String key = decode(eq < 0 ? part : part.substring(0, eq));
            String val = eq < 0 ? "" : decode(part.substring(eq + 1));
            args.put(key.toLowerCase(Locale.ROOT), val);
        }
        return args;
    }

    public static String ssuValue(String id, Map<String, String> args) {
        StringBuilder builder = new StringBuilder(id);
        boolean first = true;
        for (Map.Entry<String, String> entry : args.entrySet()) {
            if (entry.getValue() == null || entry.getValue().isEmpty()) continue;
            builder.append(first ? '?' : '&').append(encode(entry.getKey())).append('=').append(encode(entry.getValue()));
            first = false;
        }
        return builder.toString();
    }

    public static String withArg(String value, String key, String arg) {
        Map<String, String> args = ssuArgs(value);
        args.put(key, arg);
        return ssuValue(ssuId(value), args);
    }

    private static String encode(String text) {
        return URLEncoder.encode(text, StandardCharsets.UTF_8);
    }

    private static String decode(String text) {
        try {
            return URLDecoder.decode(text, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return text;
        }
    }

    public static ButtonAction parse(String raw) {
        if (raw == null || raw.isBlank()) return NONE;
        String trimmed = raw.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        for (Type type : Type.values()) {
            if (!type.prefix.isEmpty() && lower.startsWith(type.prefix)) {
                return new ButtonAction(type, trimmed.substring(type.prefix.length()).trim());
            }
        }
        return new ButtonAction(Type.COMMAND, trimmed.startsWith("/") ? trimmed.substring(1) : trimmed);
    }

    public static String serialize(Type type, String value) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) return type.prefix;
        if (type == Type.COMMAND && trimmed.startsWith("/")) trimmed = trimmed.substring(1);
        return type.prefix + trimmed;
    }

    public boolean isEmpty() {
        return value.isBlank();
    }

    public static boolean isEmpty(String raw) {
        return parse(raw).isEmpty();
    }

    public String describe() {
        return switch (type) {
            case COMMAND -> "/" + value;
            case CHAT -> "Say \"" + value + "\"";
            case URL -> value;
            case SSU -> {
                Ssu action = Ssu.byId(value);
                if (action == null) yield "SSU: " + value;
                Map<String, String> args = ssuArgs(value);
                List<String> shown = new ArrayList<>();
                for (Param param : action.params) {
                    String arg = args.getOrDefault(param.key(), "");
                    if (!arg.isBlank()) shown.add(arg);
                }
                yield shown.isEmpty() ? action.label : action.label + " (" + String.join(", ", shown) + ")";
            }
        };
    }

    public void run(Screen screen) {
        if (isEmpty()) return;
        Minecraft client = Minecraft.getInstance();
        switch (type) {
            case COMMAND -> {
                if (client.getConnection() == null) return;
                if (screen != null) screen.clearFocus();
                client.getConnection().sendCommand(value);
            }
            case CHAT -> {
                if (client.getConnection() == null) return;
                if (screen != null) screen.clearFocus();
                client.getConnection().sendChat(value);
            }
            case URL -> InGameBrowser.openFromCommand(value.contains("://") ? value : "https://" + value);
            case SSU -> {
                Ssu action = Ssu.byId(value);
                if (action != null) action.run(ssuArgs(value));
            }
        }
    }
}
