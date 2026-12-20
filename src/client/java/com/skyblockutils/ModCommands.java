package com.skyblockutils;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.skyblockutils.config.ClothConfigHandler;
import com.skyblockutils.config.ModConfig;
import com.skyblockutils.features.CustomWaypoints;
import com.skyblockutils.features.DailyReminders;
import com.skyblockutils.features.NpcFinder;
import com.skyblockutils.features.dungeons.AutoRejoin;
import com.skyblockutils.features.glowingPlayers.GlowingPlayers;
import com.skyblockutils.features.glowingPlayers.GlowingPlayersGui;
import com.skyblockutils.features.guild.GuildListParser;
import com.skyblockutils.features.hud.BestiaryHud;
import com.skyblockutils.features.hud.RecipeHud;
import com.skyblockutils.features.hud.layout.HudEditScreen;
import com.skyblockutils.features.inventory.ButtonEditScreen;
import com.skyblockutils.features.inventory.ButtonLayout;
import com.skyblockutils.features.party.PartyInviteNotifications;
import com.skyblockutils.features.party.PartyListParser;
import com.skyblockutils.features.slayer.CarryTracker;
import com.skyblockutils.features.slayer.SlayerTracker;
import com.skyblockutils.features.browser.InGameBrowser;
import com.skyblockutils.features.cofl.CoflLookup;
import com.skyblockutils.features.wiki.WikiLookup;
import com.skyblockutils.hypixel.HypixelLocation;
import com.skyblockutils.utils.*;
import com.skyblockutils.utils.dev.NpcHelper;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ModCommands {
    public static final List<String> FLOORS = List.of("off", "m1", "m2", "m3", "m4", "m5", "m6", "m7", "f1", "f2", "f3", "f4", "f5", "f6", "f7");
    private static final String USERNAME = "^[A-Za-z0-9_]{1,16}$";
    private static final String SKYCRYPT_HOME = "https://sky.shiiyu.moe/";
    private static final String SKYCRYPT_URL = SKYCRYPT_HOME + "stats/";
    public static final List<String> WAYPOINT_TYPES = List.of("banner", "text");
    private static final String NEAREST = "nearest";

    private ModCommands() {
    }

    @SuppressWarnings("unused")
    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext registryAccess) {
        LiteralCommandNode<FabricClientCommandSource> ssu = dispatcher.register(ClientCommands.literal("ssu")
                .then(autoRejoin())
                .then(carry())
                .then(slayer())
                .then(ClientCommands.literal("hud").executes(run(() -> ScreenOpener.openNextTick(HudEditScreen::new))))
                .then(ClientCommands.literal("config").executes(run(() -> ScreenOpener.openNextTick(ClothConfigHandler::createConfigScreen))))
                .then(ClientCommands.literal("buttons").executes(run(() -> ScreenOpener.openNextTick(ButtonEditScreen::new)))
                        .then(ClientCommands.literal("reset")
                                .executes(run(context -> context.getSource().sendFeedback(Component.literal(
                                        "§cThis replaces every location and page with the default buttons. Run §e/ssu buttons reset confirm §cto do it."))))
                                .then(ClientCommands.literal("confirm").executes(run(context -> {
                                    ButtonLayout.INSTANCE = ButtonLayout.defaults();
                                    ButtonLayout.save();
                                    context.getSource().sendFeedback(Component.literal("§aInventory buttons reset to the default layout."));
                                })))))
                .then(glowingPlayers())
                .then(dev())
                .then(npcFinder())
                .then(wiki())
                .then(cofl())
                .then(recipes())
                .then(skycrypt())
                .then(waypoint())
                .then(ClientCommands.literal("partyinvites").executes(run(ModCommands::showPartyInvites)))
                .then(disableReminder()));

        dispatcher.register(ClientCommands.literal("strayerskyblockutils").redirect(ssu));
        dispatcher.register(ClientCommands.literal("snpc")
                .then(ClientCommands.argument("id", StringArgumentType.string())
                        .executes(run(context -> NpcFinder.handleCallback(StringArgumentType.getString(context, "id"))))));
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> waypoint() {
        return ClientCommands.literal("waypoint")
                .then(ClientCommands.literal("clear").executes(run(context -> clearWaypoints(context.getSource()::sendFeedback))))
                .then(ClientCommands.literal("remove")
                        .then(ClientCommands.argument("id", StringArgumentType.greedyString())
                                .suggests(ModCommands::waypointRemoveSuggestions)
                                .executes(run(ModCommands::removeWaypoint))))
                .then(ClientCommands.literal("add")
                        .then(ClientCommands.argument("pos", RelativeBlockPosArgument.blockPos())
                                .then(ClientCommands.argument("name", StringArgumentType.string())
                                        .executes(run(context -> addWaypoint(context, "banner")))
                                        .then(ClientCommands.argument("type", StringArgumentType.word())
                                                .suggests(suggest(() -> WAYPOINT_TYPES))
                                                .executes(run(context -> addWaypoint(context, StringArgumentType.getString(context, "type"))))))));
    }

    private static void addWaypoint(CommandContext<FabricClientCommandSource> context, String type) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        BlockPos pos = RelativeBlockPosArgument.get(context, "pos").resolve(player.blockPosition());
        addWaypoint(pos, StringArgumentType.getString(context, "name"), type, context.getSource()::sendFeedback);
    }

    public static void addWaypointHere(String name, String type) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        addWaypoint(player.blockPosition(), name == null || name.isBlank() ? "Waypoint" : name, type == null || type.isBlank() ? "banner" : type, ModCommands::feedback);
    }

    public static void addWaypoint(BlockPos pos, String rawName, String type, Consumer<Component> feedback) {
        WaypointRenderer.WaypointStyle style = switch (type.toLowerCase(Locale.ROOT)) {
            case "banner" -> WaypointRenderer.WaypointStyle.BADGE;
            case "text" -> WaypointRenderer.WaypointStyle.TEXT;
            default -> null;
        };
        if (style == null) {
            feedback.accept(Component.literal("§cType must be §ebanner §cor §etext§c."));
            return;
        }

        String name = rawName == null ? "" : rawName.trim();
        if (name.isEmpty()) {
            feedback.accept(Component.literal("§cWaypoint name can't be empty."));
            return;
        }
        if (name.equalsIgnoreCase(NEAREST)) {
            feedback.accept(Component.literal("§c\"" + NEAREST + "\" is reserved, pick another name."));
            return;
        }

        int color = ModStyle.getColor(ModConfig.INSTANCE.colorStyle, ModStyle.ColorType.WAYPOINT);
        String id = CustomWaypoints.add(new WaypointRenderer.Waypoint(pos, name, color, style, name.charAt(0)));
        feedback.accept(Component.literal("§aAdded waypoint §e" + name + " §7(" + id + ") §aat "
                + pos.getX() + " " + pos.getY() + " " + pos.getZ()));
    }

    private static void removeWaypoint(CommandContext<FabricClientCommandSource> context) {
        String id = StringArgumentType.getString(context, "id").trim();
        if (id.equalsIgnoreCase(NEAREST)) {
            removeNearestWaypoint(context.getSource()::sendFeedback);
            return;
        }
        CustomWaypoints.Entry removed = CustomWaypoints.remove(id);
        if (removed == null) {
            context.getSource().sendFeedback(Component.literal("§cNo waypoint with id §e" + id + "§c."));
            return;
        }
        context.getSource().sendFeedback(Component.literal("§aRemoved waypoint §e" + removed.id()));
    }

    public static void removeNearestWaypoint(Consumer<Component> feedback) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        CustomWaypoints.Entry removed = CustomWaypoints.removeNearest(player.position());
        if (removed == null) {
            feedback.accept(Component.literal("§cNo waypoints here to remove."));
            return;
        }
        feedback.accept(Component.literal("§aRemoved waypoint §e" + removed.id()));
    }

    public static void clearWaypoints(Consumer<Component> feedback) {
        int count = CustomWaypoints.clear();
        feedback.accept(Component.literal("§aCleared " + count + " waypoint" + (count == 1 ? "" : "s")));
    }

    public static void feedback(Component message) {
        Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(message);
    }

    private static CompletableFuture<Suggestions> waypointRemoveSuggestions(CommandContext<FabricClientCommandSource> context, SuggestionsBuilder builder) {
        Set<String> texts = new LinkedHashSet<>();
        if (NEAREST.startsWith(builder.getRemaining().toLowerCase(Locale.ROOT))) texts.add(NEAREST);
        texts.addAll(FuzzySearch.search(builder.getRemaining(), CustomWaypoints.ids()));
        return orderedSuggestions(builder, texts);
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> autoRejoin() {
        return ClientCommands.literal("autorejoin")
                .executes(run(() -> {
                    if (!AutoRejoin.isEnabled()) {
                        ModFunctions.sendSystemMessage("§cPlease specify a floor", false);
                        return;
                    }
                    disableAutoRejoin();
                }))
                .then(ClientCommands.argument("floor", StringArgumentType.string())
                        .suggests(suggest(() -> FLOORS))
                        .executes(context -> autoRejoin(StringArgumentType.getString(context, "floor")) ? 1 : 0));
    }

    public static boolean autoRejoin(String rawFloor) {
        String floor = rawFloor == null ? "" : rawFloor.trim().toLowerCase(Locale.ROOT);
        if (floor.equals("off")) {
            disableAutoRejoin();
            return true;
        }
        if (!floor.matches("^[mf][1-7]$")) {
            ModFunctions.sendSystemMessage("§cInvalid floor! Use m1-m7 or f1-f7, or off to disable", false);
            return false;
        }
        AutoRejoin.enable(floor.toUpperCase(Locale.ROOT));
        ModFunctions.sendSystemMessage("§aAuto-rejoin enabled for " + AutoRejoin.floor(), false);
        ModConfig.save();
        return true;
    }

    private static void disableAutoRejoin() {
        AutoRejoin.disable();
        ModFunctions.sendSystemMessage("§cAuto-rejoin disabled", false);
        ModConfig.save();
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> carry() {
        return ClientCommands.literal("carry")
                .then(ClientCommands.literal("start")
                        .then(ClientCommands.argument("username", StringArgumentType.word())
                                .suggests(ModCommands::carryPlayerSuggestions)
                                .then(ClientCommands.argument("amount", IntegerArgumentType.integer(1))
                                        .then(ClientCommands.argument("price", StringArgumentType.greedyString())
                                                .executes(run(context -> CarryTracker.start(
                                                        StringArgumentType.getString(context, "username"),
                                                        IntegerArgumentType.getInteger(context, "amount"),
                                                        StringArgumentType.getString(context, "price"))))))))
                .then(ClientCommands.literal("stop")
                        .executes(run(() -> CarryTracker.stop(null)))
                        .then(ClientCommands.argument("username", StringArgumentType.word())
                                .suggests(suggest(CarryTracker::activeTargets))
                                .executes(run(context -> CarryTracker.stop(StringArgumentType.getString(context, "username"))))))
                .then(ClientCommands.literal("adjust")
                        .then(ClientCommands.argument("username", StringArgumentType.word())
                                .suggests(suggest(CarryTracker::activeTargets))
                                .then(carryAdjust("add", 1))
                                .then(carryAdjust("remove", -1))
                                .then(ClientCommands.literal("amount")
                                        .then(ClientCommands.argument("amount", IntegerArgumentType.integer(1))
                                                .executes(run(context -> CarryTracker.setAmount(
                                                        StringArgumentType.getString(context, "username"),
                                                        IntegerArgumentType.getInteger(context, "amount"))))))
                                .then(ClientCommands.literal("price")
                                        .then(ClientCommands.argument("price", StringArgumentType.greedyString())
                                                .executes(run(context -> CarryTracker.setPrice(
                                                        StringArgumentType.getString(context, "username"),
                                                        StringArgumentType.getString(context, "price"))))))));
    }

    private static CompletableFuture<Suggestions> carryPlayerSuggestions(CommandContext<FabricClientCommandSource> context, SuggestionsBuilder builder) {
        List<String> players = onlinePlayers().stream().filter(name -> name.matches(USERNAME)).toList();
        return orderedSuggestions(builder, new LinkedHashSet<>(FuzzySearch.search(builder.getRemaining(), players)));
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> carryAdjust(String name, int sign) {
        return ClientCommands.literal(name)
                .executes(run(context -> CarryTracker.adjust(StringArgumentType.getString(context, "username"), sign)))
                .then(ClientCommands.argument("count", IntegerArgumentType.integer(1))
                        .executes(run(context -> CarryTracker.adjust(
                                StringArgumentType.getString(context, "username"),
                                sign * IntegerArgumentType.getInteger(context, "count")))));
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> slayer() {
        return ClientCommands.literal("slayer")
                .then(ClientCommands.literal("reset").executes(run(ModCommands::resetSlayer)));
    }

    public static void resetSlayer() {
        SlayerTracker.reset();
        ModFunctions.sendSystemMessage("§aSlayer tracker session reset", false);
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> glowingPlayers() {
        RequiredArgumentBuilder<FabricClientCommandSource, String> addUsername = ClientCommands.argument("username", StringArgumentType.string())
                .suggests(suggest(ModCommands::onlinePlayers))
                .executes(run(context -> GlowingPlayers.add(StringArgumentType.getString(context, "username"), 0xFFAA00, false, null)))
                .then(ClientCommands.argument("color", StringArgumentType.string())
                        .suggests(suggest(() -> GlowingPlayers.MINECRAFT_COLORS.keySet()))
                        .executes(run(context -> addGlowingPlayer(StringArgumentType.getString(context, "username"), StringArgumentType.getString(context, "color")))));

        return ClientCommands.literal("glowingplayers")
                .then(ClientCommands.literal("add").then(addUsername))
                .then(ClientCommands.literal("remove")
                        .then(ClientCommands.argument("username", StringArgumentType.string())
                                .suggests(suggest(() -> ModConfig.INSTANCE.getGlowingPlayers().stream().map(player -> player.username).toList()))
                                .executes(run(context -> GlowingPlayers.remove(StringArgumentType.getString(context, "username"), false)))))
                .then(ClientCommands.literal("clear").executes(run(ModCommands::clearGlowingPlayers)))
                .then(ClientCommands.literal("list").executes(run(ModCommands::listGlowingPlayers)))
                .then(ClientCommands.literal("gui").executes(run(() -> ScreenOpener.openNextTick(GlowingPlayersGui::createConfigScreen))));
    }

    public static void addGlowingPlayer(String username, String colorName) {
        String color = colorName == null ? "" : colorName.trim().toUpperCase(Locale.ROOT);
        GlowingPlayers.add(username.trim(), GlowingPlayers.MINECRAFT_COLORS.getOrDefault(color, 0xFFAA00), false, null);
    }

    public static void clearGlowingPlayers() {
        GlowingPlayers.clearAll();
        ModFunctions.sendSystemMessage("§aCleared all glowing players.", false);
    }

    public static void listGlowingPlayers() {
        List<GlowingPlayers.GlowingPlayer> players = ModConfig.INSTANCE.getGlowingPlayers();
        if (players.isEmpty()) {
            ModFunctions.sendSystemMessage("§cYou didn't add any glowing players!", false);
            return;
        }
        String names = String.join(", ", players.stream().map(player -> player.username).toList());
        ModFunctions.sendSystemMessage("§rThese players are glowing: \n" + names, false);
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> dev() {
        Minecraft client = Minecraft.getInstance();
        return ClientCommands.literal("dev")
                .then(ClientCommands.literal("partyscan").executes(run(PartyListParser.INSTANCE::devScan)))
                .then(ClientCommands.literal("guildscan").executes(run(GuildListParser.INSTANCE::devScan)))
                .then(ClientCommands.literal("bestiary").executes(run(BestiaryHud::devCopy)))
                .then(ClientCommands.literal("testnotification").executes(run(() -> OnScreenNotification.builder()
                        .title("Test")
                        .subtitle("THIS NOTIFICATION IS A TEST\nYou ran /ssu dev testNotification")
                        .tickTime(100)
                        .withSound(true)
                        .send())))
                .then(ClientCommands.literal("teehee").executes(run(() -> ModFunctions.sendSystemMessage("§rNya! Mreow Mrpp Meow!", false))))
                .then(ClientCommands.literal("location").executes(feedback(() -> SideBarUtils.location)))
                .then(ClientCommands.literal("hypixellocation").executes(feedback(HypixelLocation::describe)))
                .then(ClientCommands.literal("generallocation").executes(feedback(SkyblockAreas::current)))
                .then(ClientCommands.literal("npchelper")
                        .then(ClientCommands.literal("add")
                                .then(ClientCommands.argument("npcname", StringArgumentType.greedyString())
                                        .executes(context -> {
                                            String npcName = StringArgumentType.getString(context, "npcname");
                                            LocalPlayer player = client.player;
                                            if (player == null) return 0;
                                            BlockPos pos = player.blockPosition().above();
                                            NpcHelper.addNpc(npcName, SideBarUtils.location, pos);
                                            context.getSource().sendFeedback(Component.literal("§aAdded NPC " + npcName));
                                            return 1;
                                        })))
                        .then(ClientCommands.literal("copy").executes(run(context -> {
                            if (NpcHelper.copyArrayToClipboard()) {
                                context.getSource().sendFeedback(Component.literal("§aCopied NPC entries to clipboard"));
                            } else {
                                context.getSource().sendFeedback(Component.literal("§cNo NPC entries to copy"));
                            }
                        }))))
                .then(ClientCommands.literal("coordinates")
                        .then(ClientCommands.literal("add").executes(run(() -> {
                            MarkCoordinates.addCoordinates();
                            client.gui.hud.getChat().addClientSystemMessage(Component.literal("Coordinates added"));
                        })))
                        .then(ClientCommands.literal("log").executes(run(MarkCoordinates::logCoordinatesList)))
                        .then(ClientCommands.literal("clear").executes(run(() -> {
                            MarkCoordinates.clearCoordinates();
                            client.gui.hud.getChat().addClientSystemMessage(Component.literal("Coordinates cleared"));
                        }))))
                .then(ClientCommands.literal("title").executes(run(() ->
                        ModFunctions.showTitle(client, Component.literal("TEST TITLE").withColor(ModStyle.main()), 20, true))));
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> wiki() {
        return ClientCommands.literal("wiki")
                .executes(run(() -> WikiLookup.openFromCommand(null)))
                .then(ClientCommands.argument("item", StringArgumentType.greedyString())
                        .suggests((_, builder) -> {
                            WikiLookup.suggestItems(builder.getRemaining()).forEach(builder::suggest);
                            return builder.buildFuture();
                        })
                        .executes(run(context -> WikiLookup.openFromCommand(StringArgumentType.getString(context, "item")))));
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> cofl() {
        return ClientCommands.literal("cofl")
                .executes(run(() -> CoflLookup.openFromCommand(null)))
                .then(ClientCommands.argument("item", StringArgumentType.greedyString())
                        .suggests((_, builder) -> {
                            CoflLookup.suggestItems(builder.getRemaining()).forEach(builder::suggest);
                            return builder.buildFuture();
                        })
                        .executes(run(context -> CoflLookup.openFromCommand(StringArgumentType.getString(context, "item")))));
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> recipes() {
        return ClientCommands.literal("recipes")
                .then(ClientCommands.literal("clear").executes(run(context -> clearRecipes(context.getSource()::sendFeedback))))
                .then(ClientCommands.literal("remove")
                        .executes(run(context -> removeRecipe(null, context.getSource()::sendFeedback)))
                        .then(ClientCommands.argument("item", StringArgumentType.greedyString())
                                .suggests((_, builder) -> {
                                    String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);
                                    for (String name : RecipeHud.pinnedNames()) {
                                        if (name.toLowerCase(Locale.ROOT).startsWith(remaining)) builder.suggest(name);
                                    }
                                    return builder.buildFuture();
                                })
                                .executes(run(context -> removeRecipe(StringArgumentType.getString(context, "item"), context.getSource()::sendFeedback)))));
    }

    public static void clearRecipes(Consumer<Component> feedback) {
        int count = RecipeHud.clear();
        feedback.accept(Component.literal("§aUnpinned " + count + " recipe" + (count == 1 ? "" : "s")));
    }

    public static void removeRecipe(String item, Consumer<Component> feedback) {
        if (item == null || item.isBlank()) {
            if (!RecipeHud.removeCurrent()) feedback.accept(Component.literal("§cNo pinned recipes"));
            return;
        }
        if (!RecipeHud.remove(item.trim())) feedback.accept(Component.literal("§cNo pinned recipe named §e" + item.trim()));
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> skycrypt() {
        return ClientCommands.literal("skycrypt")
                .executes(run(() -> openSkyCrypt(Minecraft.getInstance().getUser().getName())))
                .then(ClientCommands.argument("username", StringArgumentType.word())
                        .suggests(suggest(ModCommands::onlinePlayers))
                        .executes(context -> openSkyCryptChecked(StringArgumentType.getString(context, "username")) ? 1 : 0));
    }

    public static boolean openSkyCryptChecked(String username) {
        String name = username == null || username.isBlank() ? Minecraft.getInstance().getUser().getName() : username.trim();
        if (!name.matches(USERNAME)) {
            ModFunctions.sendSystemMessage("§cInvalid username: " + name, false);
            return false;
        }
        openSkyCrypt(name);
        return true;
    }

    public static boolean validUsername(String username) {
        return username != null && username.trim().matches(USERNAME);
    }

    public static void openSkyCrypt(String username) {
        InGameBrowser.openFromCommand(SKYCRYPT_URL + username);
    }

    public static void openSkyCryptHome() {
        InGameBrowser.openFromCommand(SKYCRYPT_HOME);
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> npcFinder() {
        return ClientCommands.literal("npcfinder")
                .then(ClientCommands.argument("npc", StringArgumentType.greedyString())
                        .suggests(suggest(() -> NpcFinder.NPCS.stream().map(NpcFinder.Npc::name).distinct().toList()))
                        .executes(run(context -> NpcFinder.handleCommand(StringArgumentType.getString(context, "npc")))));
    }

    public static void showPartyInvites() {
        List<String> invites = PartyInviteNotifications.previousInvites;
        if (invites.isEmpty()) {
            ModFunctions.sendSystemMessage("§cNobody has invited you to their party this session.", false);
            return;
        }
        ModFunctions.sendSystemMessage("Here are the last 10 received party invites (newest to oldest):", false);
        List<String> lastTen = new ArrayList<>(invites.subList(Math.max(0, invites.size() - 10), invites.size()).stream().map(String::trim).toList());
        Collections.reverse(lastTen);
        Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(Component.literal(String.join(", ", lastTen).trim()));
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> disableReminder() {
        return ClientCommands.literal("disableReminder")
                .then(ClientCommands.argument("type", StringArgumentType.string())
                        .suggests(suggest(() -> Arrays.stream(DailyReminders.ReminderType.values()).map(Enum::name).toList()))
                        .executes(context -> {
                            String typeArg = StringArgumentType.getString(context, "type").toUpperCase(Locale.ROOT);
                            try {
                                DailyReminders.disable(DailyReminders.ReminderType.valueOf(typeArg));
                                ModFunctions.sendSystemMessage("§cDisabled reminder: " + typeArg, false);
                                return 1;
                            } catch (IllegalArgumentException e) {
                                ModFunctions.sendSystemMessage("§cUnknown reminder type: " + typeArg, false);
                                return 0;
                            }
                        }));
    }

    private static Command<FabricClientCommandSource> run(Runnable action) {
        return _ -> {
            action.run();
            return 1;
        };
    }

    private static Command<FabricClientCommandSource> run(Consumer<CommandContext<FabricClientCommandSource>> action) {
        return context -> {
            action.accept(context);
            return 1;
        };
    }

    private static Command<FabricClientCommandSource> feedback(Supplier<String> text) {
        return context -> {
            context.getSource().sendFeedback(Component.literal("§6" + text.get()));
            return 1;
        };
    }

    private static SuggestionProvider<FabricClientCommandSource> suggest(Supplier<? extends Collection<String>> candidates) {
        return (_, builder) -> {
            FuzzySearch.search(builder.getRemaining(), candidates.get()).forEach(builder::suggest);
            return builder.buildFuture();
        };
    }

    private static List<String> onlinePlayers() {
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null) return List.of();
        return connection.getOnlinePlayers().stream().map(entry -> entry.getProfile().name()).toList();
    }

    private static CompletableFuture<Suggestions> orderedSuggestions(SuggestionsBuilder builder, Set<String> texts) {
        if (texts.isEmpty()) return Suggestions.empty();
        StringRange range = StringRange.between(builder.getStart(), builder.getInput().length());
        List<Suggestion> list = new ArrayList<>();
        int i = 0;
        for (String text : texts) list.add(new OrderedSuggestion(range, text, i++));
        return CompletableFuture.completedFuture(new Suggestions(range, list));
    }

    private static final class OrderedSuggestion extends Suggestion {
        private final int order;

        OrderedSuggestion(StringRange range, String text, int order) {
            super(range, text);
            this.order = order;
        }

        @Override
        public int compareTo(Suggestion other) {
            return other instanceof OrderedSuggestion o ? Integer.compare(order, o.order) : super.compareTo(other);
        }

        @Override
        public int compareToIgnoreCase(Suggestion other) {
            return other instanceof OrderedSuggestion o ? Integer.compare(order, o.order) : super.compareToIgnoreCase(other);
        }

        @Override
        public Suggestion expand(String command, StringRange range) {
            if (range.equals(getRange())) return this;
            return new OrderedSuggestion(range, super.expand(command, range).getText(), order);
        }
    }
}