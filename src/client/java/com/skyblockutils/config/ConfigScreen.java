package com.skyblockutils.config;

import com.skyblockutils.dev.DevMode;
import com.skyblockutils.features.AboutScreen;
import com.skyblockutils.features.chat.ChatFilterDefinitions;
import com.skyblockutils.features.glowingPlayers.GlowingPlayersScreen;
import com.skyblockutils.features.hud.layout.HudEditScreen;
import com.skyblockutils.features.inventory.ButtonEditScreen;
import com.skyblockutils.features.voice.VoiceChat;
import com.skyblockutils.utils.ModStyle;
import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.StateManager;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import dev.isxander.yacl3.api.controller.CyclingListControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.FloatSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.isxander.yacl3.gui.YACLScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public final class ConfigScreen {
    public static final String CONFIG_TITLE = "Strayer's Skyblock Utils (SSU) Config";
    private static final String CHAT_FILTERS_TITLE = "SSU Chat Filters";

    private static ModConfig config() {
        return ModConfig.INSTANCE;
    }

    private ConfigScreen() {
    }

    public static void registerMicTestReset() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!config().voiceMicTest) return;
            Screen screen = client.gui.screen();
            boolean inConfig = screen instanceof YACLScreen || screen != null && screen.getClass().getName().startsWith("com.skyblockutils.");
            if (!inConfig) config().voiceMicTest = false;
        });
    }

    public static Screen create(Screen parent) {
        return YetAnotherConfigLib.createBuilder()
                .title(Component.literal(CONFIG_TITLE))
                .category(general())
                .category(interfaceCategory())
                .category(huds())
                .category(inventory())
                .category(chat())
                .category(skills())
                .category(events())
                .category(voice())
                .save(ModConfig::save)
                .build()
                .generateScreen(parent);
    }

    public static Screen createChatFilters(Screen parent) {
        Option<Boolean> master = toggle("Chat Filters", "Master toggle for every chat filter in all tabs", true,
                () -> config().chatFiltersEnabled, v -> config().chatFiltersEnabled = v);
        YetAnotherConfigLib.Builder builder = YetAnotherConfigLib.createBuilder()
                .title(Component.literal(CHAT_FILTERS_TITLE))
                .save(ModConfig::save);

        List<Option<Boolean>> filters = new ArrayList<>();
        boolean firstTab = true;
        for (ChatFilterDefinitions.FilterCategory root : ChatFilterDefinitions.getRootCategories()) {
            ConfigCategory.Builder tab = ConfigCategory.createBuilder()
                    .name(Component.literal(root.name))
                    .tooltip(Component.literal(root.tooltip));
            if (firstTab) {
                tab.option(master);
                tab.option(setAllFilters("Reset Chat Filters", "Turns every chat filter in all tabs off", "Reset", filters, false));
                if (DevMode.isUnlocked()) tab.option(setAllFilters("Enable All", "Turns every chat filter in all tabs on", "Enable", filters, true));
            }
            firstTab = false;
            for (ChatFilterDefinitions.FilterCategory category : root.subCategories) tab.group(filterGroup(category, master, filters));
            builder.category(tab.build());
        }
        return builder.build().generateScreen(parent);
    }

    private static OptionGroup filterGroup(ChatFilterDefinitions.FilterCategory category, Option<Boolean> master, List<Option<Boolean>> filters) {
        OptionGroup.Builder group = OptionGroup.createBuilder()
                .name(Component.literal(category.name))
                .description(OptionDescription.of(Component.literal(category.tooltip)))
                .collapsed(true);
        for (ChatFilterDefinitions.FilterEntry entry : category.entries) {
            Option<Boolean> filter = toggle(entry.displayName, entry.tooltip, entry.defaultValue,
                    () -> config().getChatFilter(entry.configKey), v -> config().setChatFilter(entry.configKey, v));
            dependsOn(master, filter);
            filters.add(filter);
            group.option(filter);
        }
        return group.build();
    }

    private static ButtonOption setAllFilters(String name, String description, String text, List<Option<Boolean>> filters, boolean value) {
        return ButtonOption.createBuilder()
                .name(Component.literal(name))
                .description(OptionDescription.of(Component.literal(description)))
                .text(Component.literal(text))
                .action((_, _) -> filters.forEach(filter -> filter.requestSet(value)))
                .build();
    }

    private static ConfigCategory general() {
        return ConfigCategory.createBuilder()
                .name(Component.literal("General"))
                .option(button("About SSU", "What SSU is, where to give feedback and what the obvious gemstones look like", AboutScreen::new))
                .option(toggle("Party Glow", "Party members automatically glow", true, () -> config().partyGlow, v -> config().partyGlow = v))
                .option(button("Glowing Players", "Pick players that always glow and their colors", GlowingPlayersScreen::open))
                .option(toggle("Party Invite Notifications", "Sends party invites as a notification instead of a chat message", true,
                        () -> config().partyInviteNotifications, v -> config().partyInviteNotifications = v))
                .option(toggle("Boop Party Invites", "Sends a clickable notification to invite whoever boops you", true,
                        () -> config().boopPartyInvites, v -> config().boopPartyInvites = v))
                .option(toggle("Daily Reminders", "Reminds you of an island's dailies when you enter it", false,
                        () -> config().dailyReminders, v -> config().dailyReminders = v))
                .option(toggle("Coordinates Send Location", "Printing your coordinates with the keybind also sends your SkyBlock location", true,
                        () -> config().coordinatesSendLocation, v -> config().coordinatesSendLocation = v))
                .option(toggle("Auto Hoppity Eggs", "Instantly collects Hoppity eggs", false,
                        () -> config().autoHoppityEggs, v -> config().autoHoppityEggs = v))
                .option(toggle("Cancel Arm Swing", "Removes the first person arm swing animation", false,
                        () -> config().cancelSwings, v -> config().cancelSwings = v))
                .option(toggle("Keep Screens Open", "Stops the server from closing your inventory, chat and SSU screens, for example when a loot chest opens", true,
                        () -> config().keepScreensOpen, v -> config().keepScreensOpen = v))
                .option(toggle("Controller Detection Notice", "Suggests installing Controlify with a notification the first time you use a controller without it", true,
                        () -> config().controllerDetectNotice, v -> config().controllerDetectNotice = v))
                .option(toggle("Ragebait Button", "No matter how much you toggle it, whenever you come back it'll always be true", true,
                        () -> true, _ -> {
                        }))
                .build();
    }

    private static ConfigCategory interfaceCategory() {
        Option<ModStyle.ColorStyle> colorStyle = Option.<ModStyle.ColorStyle>createBuilder()
                .name(Component.literal("Mod Color Style"))
                .description(OptionDescription.of(Component.literal("Main color of SSU's HUDs, notifications and menus")))
                .binding(ModStyle.ColorStyle.ORIGINAL, () -> config().colorStyle, v -> config().colorStyle = v)
                .controller(opt -> EnumControllerBuilder.create(opt).enumClass(ModStyle.ColorStyle.class)
                        .formatValue(style -> Component.literal(title(style.name())).withColor(style.getColor(ModStyle.ColorType.MAIN))))
                .build();

        Option<ModStyle.NotificationStyle> notificationStyle = Option.<ModStyle.NotificationStyle>createBuilder()
                .name(Component.literal("Notification Style"))
                .description(OptionDescription.of(Component.literal("Modern is rounded and animated, Legacy is the original square look")))
                .binding(ModStyle.NotificationStyle.ROUNDED, () -> config().notificationStyle, v -> config().notificationStyle = v)
                .controller(opt -> EnumControllerBuilder.create(opt).enumClass(ModStyle.NotificationStyle.class)
                        .formatValue(style -> Component.literal(style == ModStyle.NotificationStyle.ROUNDED ? "Modern" : "Legacy")
                                .withColor(config().colorStyle.getColor(ModStyle.ColorType.MAIN))))
                .build();

        Option<Float> notificationScale = Option.<Float>createBuilder()
                .name(Component.literal("Notification Scale"))
                .description(OptionDescription.of(Component.literal("Size of SSU notifications. You can also change it with a live preview in the HUD editor by right clicking empty space")))
                .binding(1f, () -> config().notificationScale, v -> config().notificationScale = v)
                .controller(opt -> FloatSliderControllerBuilder.create(opt).range(0.5f, 2f).step(0.05f)
                        .formatValue(v -> Component.literal(Math.round(v * 100) + "%")))
                .build();

        Option<Boolean> obviousGemstones = toggle("Obvious Gemstones",
                "Replaces gemstone glass and panes with clearer gem textures. Opal on Crimson Isle, Crystal Hollows gems in the Hollows, tunnel gems in the Glacite Tunnels and Great Glacite Lake and every gem in mineshafts",
                true, () -> config().obviousGemstones, v -> config().obviousGemstones = v);

        return ConfigCategory.createBuilder()
                .name(Component.literal("Interface"))
                .option(colorStyle)
                .option(toggle("Animated Gradient", "Makes SSU's gradient text flow from left to right", true,
                        () -> config().animatedGradient, v -> config().animatedGradient = v))
                .option(toggle("Cat", "Cat or no cat?", false, () -> config().cat, v -> config().cat = v))
                .group(OptionGroup.createBuilder()
                        .name(Component.literal("Notifications"))
                        .option(notificationStyle)
                        .option(notificationScale)
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(Component.literal("Tooltips"))
                        .option(toggle("Tooltip Scrolling", "Scroll while hovering an item to move its tooltip up or down, hold Shift to move it left or right",
                                true, () -> config().tooltipScrolling, v -> config().tooltipScrolling = v))
                        .option(intSlider("Tooltip Scale", "Size of every tooltip", 100, 25, 200, 5, "%",
                                () -> config().tooltipScale, v -> config().tooltipScale = v))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(Component.literal("Textures"))
                        .option(obviousGemstones)
                        .option(toggle("Custom Breaking Animation", "Replaces the block breaking crack textures", true,
                                () -> config().customBreakingAnimation, v -> config().customBreakingAnimation = v))
                        .build())
                .build();
    }

    private static ConfigCategory huds() {
        return ConfigCategory.createBuilder()
                .name(Component.literal("HUDs"))
                .option(button("Edit HUDs", "Move, scale, hide and configure every SSU HUD, per location. Right click a HUD in the editor for its options", HudEditScreen::new))
                .option(toggle("SSU HUD", "The main SSU HUD shown while holding the HUD key", true, () -> config().hudEnabled, v -> config().hudEnabled = v))
                .option(toggle("Custom Sidebar", "Replaces the vanilla scoreboard (sidebar) with SSU's", false, () -> config().customSidebar, v -> config().customSidebar = v))
                .option(toggle("Slayer Tracker HUD", "Your current slayer with session kills, kill times and XP", true, () -> config().slayerTrackerHud, v -> config().slayerTrackerHud = v))
                .option(toggle("Carry Tracker HUD", "Progress of the slayer carries started with /ssu carry start", true, () -> config().carryTrackerHud, v -> config().carryTrackerHud = v))
                .option(toggle("Bestiary HUD", "Tracks your bestiary kills and shows the last mobs you killed", true, () -> config().bestiaryHud, v -> config().bestiaryHud = v))
                .option(toggle("Recipe HUD", "Press the Pin Recipe key (default R) on a recipe's Supercraft button or result to pin or unpin it. Hold the key + Left/Right Arrow to switch recipes, the key + Delete to unpin the shown one, or use /ssu recipes remove [item]",
                        true, () -> config().recipeHud, v -> config().recipeHud = v))
                .option(toggle("Stash HUD", "How much is in your item and material stash, hides the stash reminders from chat", false, () -> config().stashHud, v -> config().stashHud = v))
                .option(toggle("Voice HUD", "Who is connected and talking in voice chat", true, () -> config().voiceHud, v -> config().voiceHud = v))
                .option(toggle("System Messages HUD", "Moves server sent messages out of chat into their own HUD", false, () -> config().separateMessage, v -> config().separateMessage = v))
                .option(toggle("Screenshot HUD", "Use SSU's screenshot preview", true, () -> config().screenshotHud, v -> config().screenshotHud = v))
                .build();
    }

    private static ConfigCategory inventory() {
        Option<Boolean> buttons = toggle("Inventory Buttons", "Replaces the crafting grid, offhand slot and recipe book with customizable command buttons", true,
                () -> config().inventoryButtons, v -> config().inventoryButtons = v);
        Option<Boolean> browser = toggle("Use In-Game Browser", "Opens the wiki, SkyCofl and SkyCrypt inside the game. Turn off to use your normal browser instead", true,
                () -> config().browserInGame, v -> config().browserInGame = v);

        return ConfigCategory.createBuilder()
                .name(Component.literal("Inventory"))
                .option(buttons)
                .option(button("Edit Buttons", "Change the inventory buttons' icons, names, actions and per-location sets", ButtonEditScreen::new))
                .option(toggle("Warp Bar", "A column of warp buttons stuck to the left edge of the screen, clickable whenever a menu is open", true,
                        () -> config().warpBar, v -> config().warpBar = v))
                .option(button("Edit Warp Bar", "Choose which warps the warp bar shows and their order, in the HUD editor", HudEditScreen::warpEditor))
                .group(OptionGroup.createBuilder()
                        .name(Component.literal("Item Lookups"))
                        .option(toggle("Wiki Tooltip Hint", "Adds a line to SkyBlock item tooltips showing the Open Wiki key", true,
                                () -> config().wikiTooltipHint, v -> config().wikiTooltipHint = v))
                        .option(toggle("SkyCofl Tooltip Hint", "Adds a line to SkyBlock item tooltips showing the Open SkyCofl key", true,
                                () -> config().coflTooltipHint, v -> config().coflTooltipHint = v))
                        .option(browser)
                        .build())
                .build();
    }

    private static ConfigCategory chat() {
        Option<Boolean> styleChat = toggle("SSU Style Chat", "Draws the chat window with SSU's rounded corners and outline, other mods' chat changes are kept", false,
                () -> config().ssuStyleChat, v -> config().ssuStyleChat = v);
        Option<Boolean> styleInput = toggle("SSU Style Chat Input", "Also styles the chat input box and other input boxes on the chat screen", true,
                () -> config().ssuStyleChatInput, v -> config().ssuStyleChatInput = v);
        dependsOn(styleChat, styleInput);

        Option<Boolean> counter = toggle("Duplicate Counter", "Merges identical system messages sent back to back and shows how many times it was sent", true,
                () -> config().systemDuplicateCounter, v -> config().systemDuplicateCounter = v);
        Option<String> counterText = Option.<String>createBuilder()
                .name(Component.literal("Duplicate Counter Text"))
                .description(OptionDescription.of(Component.literal("Text added after duplicated system messages. $ is the count, & codes are formatting, &r resets to the counter color")))
                .binding("&8(&7x&r$&8)", () -> config().systemDuplicateCounterText, v -> config().systemDuplicateCounterText = v)
                .controller(StringControllerBuilder::create)
                .build();
        Option<Color> counterColor = Option.<Color>createBuilder()
                .name(Component.literal("Duplicate Counter Color"))
                .description(OptionDescription.of(Component.literal("Base color of the duplicate counter")))
                .binding(new Color(0xFFFF55), () -> new Color(config().systemDuplicateCounterColor), v -> config().systemDuplicateCounterColor = v.getRGB() & 0xFFFFFF)
                .controller(opt -> ColorControllerBuilder.create(opt).allowAlpha(false))
                .build();
        dependsOn(counter, counterText, counterColor);

        return ConfigCategory.createBuilder()
                .name(Component.literal("Chat"))
                .option(button("Chat Filters", "Choose which chat messages to hide", ConfigScreen::createChatFilters))
                .option(styleChat)
                .option(styleInput)
                .option(toggle("Fancy Emotes", "Transforms <3 into ♥ and such", true, () -> config().fancyEmotes, v -> config().fancyEmotes = v))
                .group(OptionGroup.createBuilder()
                        .name(Component.literal("System Messages"))
                        .description(OptionDescription.of(Component.literal("The System Messages HUD itself is toggled in HUDs, its history length is in its HUD editor menu")))
                        .option(counter)
                        .option(counterText)
                        .option(counterColor)
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(Component.literal("Chat Commands"))
                        .description(OptionDescription.of(Component.literal("Commands other players can trigger by typing in chat")))
                        .option(toggle("Stat Commands", "Enables !tps, !fps and !ping", true, () -> config().statCommands, v -> config().statCommands = v))
                        .option(toggle("Fun Commands", "Enables !gay, !furry, !sus and such", true, () -> config().chatCommands, v -> config().chatCommands = v))
                        .build())
                .build();
    }

    private static ConfigCategory skills() {
        Option<Boolean> rejoin = toggle("Auto-Rejoin Reminders", "Reminds you that auto-rejoin is still enabled every time a run ends", false,
                () -> config().autoRejoinReminders, v -> config().autoRejoinReminders = v);
        Option<Float> rejoinTimer = Option.<Float>createBuilder()
                .name(Component.literal("Auto-Rejoin Timer"))
                .description(OptionDescription.of(Component.literal("How long to wait after a run ends before auto-rejoin queues the next one")))
                .binding(2f, () -> config().autoRejoinTimer, v -> config().autoRejoinTimer = v)
                .controller(opt -> FloatSliderControllerBuilder.create(opt).range(0.1f, 15f).step(0.1f)
                        .formatValue(v -> Component.literal(String.format("%.1fs", v))))
                .build();

        Option<Boolean> waypoints = toggle("Glacite Tunnels Waypoints", "Displays umber and tungsten vein waypoints while in the Glacite Tunnels and Great Glacite Lake", true,
                () -> config().displayGlaciteWaypoints, v -> config().displayGlaciteWaypoints = v);
        Option<ModConfig.GlaciteWaypoints> waypointType = Option.<ModConfig.GlaciteWaypoints>createBuilder()
                .name(Component.literal("Waypoint Type"))
                .description(OptionDescription.of(Component.literal("Which waypoints to display")))
                .binding(ModConfig.GlaciteWaypoints.BOTH, () -> config().glaciteWaypoints, v -> config().glaciteWaypoints = v)
                .controller(opt -> EnumControllerBuilder.create(opt).enumClass(ModConfig.GlaciteWaypoints.class)
                        .formatValue(v -> Component.literal(v.toString())))
                .build();
        Option<Boolean> commissionOnly = toggle("Only With Active Commission",
                "Only shows umber or tungsten waypoints while you have an unfinished umber or tungsten commission. Requires the Commissions widget to be enabled in /tablist", false,
                () -> config().glaciteWaypointsCommissionOnly, v -> config().glaciteWaypointsCommissionOnly = v);
        dependsOn(waypoints, waypointType, commissionOnly);

        Option<Boolean> powderChest = toggle("Powder Chest Notifications", "Replaces powder chest reward messages with a notification", true,
                () -> config().powderChestNotification, v -> config().powderChestNotification = v);
        Option<Integer> powderChestTime = ticks("Powder Chest Notification Time", "How long the powder chest notification stays",
                () -> config().powderChestNotificationTime, v -> config().powderChestNotificationTime = v);
        dependsOn(powderChest, powderChestTime);

        Option<Boolean> treeGift = toggle("Tree Gift Notifications", "Sends tree gifts as SSU notifications", true,
                () -> config().treeGiftNotification, v -> config().treeGiftNotification = v);
        Option<Integer> treeGiftTime = ticks("Tree Gift Notification Time", "How long the tree gift notification stays",
                () -> config().treeGiftNotificationTime, v -> config().treeGiftNotificationTime = v);
        dependsOn(treeGift, treeGiftTime);

        return ConfigCategory.createBuilder()
                .name(Component.literal("Skills"))
                .group(OptionGroup.createBuilder()
                        .name(Component.literal("Dungeons"))
                        .option(toggle("Floor Commands", "Lets party members type '!f2' style commands to start a dungeon run", true,
                                () -> config().dungeonPartyCommands, v -> config().dungeonPartyCommands = v))
                        .option(toggle("Downtime Tracker", "Detects '!dt' messages and reminds you when a dungeon run ends", true,
                                () -> config().downtimeTracker, v -> config().downtimeTracker = v))
                        .option(rejoinTimer)
                        .option(rejoin)
                        .option(toggle("F7/M7 Void Lava", "Custom void texture for the F7 and M7 boss lava", false,
                                () -> config().f7VoidLava, v -> config().f7VoidLava = v))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(Component.literal("Mining"))
                        .option(waypoints)
                        .option(waypointType)
                        .option(commissionOnly)
                        .option(powderChest)
                        .option(powderChestTime)
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(Component.literal("Foraging"))
                        .option(treeGift)
                        .option(treeGiftTime)
                        .option(toggle("Phantom Title", "Displays a title when spawning a phanflare, phanpyre or dreadwing", true,
                                () -> config().phantomTitle, v -> config().phantomTitle = v))
                        .build())
                .build();
    }

    private static ConfigCategory events() {
        return ConfigCategory.createBuilder()
                .name(Component.literal("Events"))
                .group(OptionGroup.createBuilder()
                        .name(Component.literal("Spooky Festival"))
                        .option(toggle("Spooky Chest Title", "Replaces the spooky chest appearing message with a title", true,
                                () -> config().spookyChestTitle, v -> config().spookyChestTitle = v))
                        .option(toggle("Spooky Rewards Notification", "Sends an SSU notification with the spooky chest rewards", true,
                                () -> config().spookyLootNotification, v -> config().spookyLootNotification = v))
                        .option(toggle("Trick Jumpscare", "Sends a 'BOO!' title when you get tricked", true,
                                () -> config().spookyTrickJumpscare, v -> config().spookyTrickJumpscare = v))
                        .build())
                .build();
    }

    private static ConfigCategory voice() {
        Option<Boolean> enabled = toggle("Voice Chat", "Talk directly with SSU users in your party or co-op", false,
                () -> config().voiceChatEnabled, v -> config().voiceChatEnabled = v);
        Option<Boolean> party = toggle("Party Voice", "Connects to SSU users in your party", true,
                () -> config().voiceInParty, v -> config().voiceInParty = v);
        Option<Boolean> coop = toggle("Co-op Voice", "Connects to SSU users in your co-op", true,
                () -> config().voiceInCoop, v -> config().voiceInCoop = v);
        Option<Boolean> noCoopInParty = toggle("Disable Co-op Voice In Party",
                "Only talk with your party while you're in a party or in dungeons, co-op members who aren't in it are disconnected", false,
                () -> config().voiceNoCoopInParty, v -> config().voiceNoCoopInParty = v);

        Option<String> input = device("Input Device", "Microphone used for voice chat", VoiceChat.inputDevices(),
                () -> config().voiceInputDevice, v -> config().voiceInputDevice = v);
        Option<String> output = device("Output Device", "Speakers or headphones used for voice chat", VoiceChat.outputDevices(),
                () -> config().voiceOutputDevice, v -> config().voiceOutputDevice = v);
        Option<Integer> inputVolume = intSlider("Input Volume", "Microphone amplification, raise it if others hear you too quietly", 250, 0, 500, 5, "%",
                () -> config().voiceInputVolume, v -> config().voiceInputVolume = v);
        Option<Integer> outputVolume = intSlider("Output Volume", "Volume of other players", 100, 0, 200, 5, "%",
                () -> config().voiceOutputVolume, v -> config().voiceOutputVolume = v);

        Option<ModConfig.VoiceActivation> mode = Option.<ModConfig.VoiceActivation>createBuilder()
                .name(Component.literal("Activation Mode"))
                .description(OptionDescription.of(Component.literal("Push To Talk uses the keybind in Controls, Voice Activation sends when you're louder than the activation level, Smart Voice Detection sends only when it hears a voice at any loudness, ignoring keyboards, mouse clicks and mouth noises")))
                .binding(ModConfig.VoiceActivation.VOICE_ACTIVATION, () -> config().voiceActivation, v -> config().voiceActivation = v)
                .controller(opt -> EnumControllerBuilder.create(opt).enumClass(ModConfig.VoiceActivation.class)
                        .formatValue(v -> Component.literal(v.toString())))
                .build();
        Option<Integer> level = intSlider("Activation Level", "How loud you need to be for voice activation to open your mic, lower picks up quieter speech", -30, -90, 0, 1, " dB",
                () -> config().voiceActivationLevel, v -> config().voiceActivationLevel = v);
        Option<Integer> sensitivity = intSlider("Smart Detection Sensitivity", "Higher catches quieter or breathier speech, lower it if keyboard or other sounds get through", 30, 10, 95, 1, "%",
                () -> config().voiceSmartSensitivity, v -> config().voiceSmartSensitivity = v);

        Option<Boolean> noise = toggle("Noise Suppression", "Removes background noise like fans, keyboards and hum using RNNoise", true,
                () -> config().voiceNoiseSuppression, v -> config().voiceNoiseSuppression = v);
        Option<Boolean> keyboard = toggle("Keyboard Suppression", "Turns down anything that isn't your voice while your mic is open, like keys, clicks and mouth noises between words", true,
                () -> config().voiceKeyboardSuppression, v -> config().voiceKeyboardSuppression = v);
        Option<Boolean> micTest = Option.<Boolean>createBuilder()
                .name(Component.literal("Mic Test"))
                .description(OptionDescription.of(Component.literal("Plays your own mic back to you so you hear what others hear. Starts and stops right away, and stops when you leave the config")))
                .stateManager(StateManager.createInstant(false, () -> config().voiceMicTest, v -> config().voiceMicTest = v))
                .controller(opt -> BooleanControllerBuilder.create(opt)
                        .formatValue(on -> on ? Component.literal("Stop Mic Test").withStyle(ChatFormatting.RED)
                                : Component.literal("Start Mic Test").withStyle(ChatFormatting.GREEN)))
                .build();

        dependsOn(enabled, party, coop);
        dependsOn(coop, noCoopInParty);
        Runnable activation = () -> {
            level.setAvailable(mode.pendingValue() == ModConfig.VoiceActivation.VOICE_ACTIVATION);
            sensitivity.setAvailable(mode.pendingValue() == ModConfig.VoiceActivation.SMART);
        };
        activation.run();
        mode.addEventListener((_, _) -> activation.run());

        return ConfigCategory.createBuilder()
                .name(Component.literal("Voice Chat"))
                .option(enabled)
                .option(party)
                .option(coop)
                .option(noCoopInParty)
                .group(OptionGroup.createBuilder()
                        .name(Component.literal("Devices"))
                        .option(input)
                        .option(output)
                        .option(inputVolume)
                        .option(outputVolume)
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(Component.literal("Activation"))
                        .option(mode)
                        .option(level)
                        .option(sensitivity)
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(Component.literal("Processing"))
                        .option(noise)
                        .option(keyboard)
                        .option(micTest)
                        .build())
                .build();
    }

    private static Option<Boolean> toggle(String name, String description, boolean def, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        return Option.<Boolean>createBuilder()
                .name(Component.literal(name))
                .description(OptionDescription.of(Component.literal(description)))
                .binding(def, getter, setter)
                .controller(TickBoxControllerBuilder::create)
                .build();
    }

    private static Option<Integer> intSlider(String name, String description, int def, int min, int max, int step, String suffix,
                                             Supplier<Integer> getter, Consumer<Integer> setter) {
        return Option.<Integer>createBuilder()
                .name(Component.literal(name))
                .description(OptionDescription.of(Component.literal(description)))
                .binding(def, getter, setter)
                .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(min, max).step(step)
                        .formatValue(v -> Component.literal(v + suffix)))
                .build();
    }

    private static Option<Integer> ticks(String name, String description, Supplier<Integer> getter, Consumer<Integer> setter) {
        return Option.<Integer>createBuilder()
                .name(Component.literal(name))
                .description(OptionDescription.of(Component.literal(description)))
                .binding(60, getter, setter)
                .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(20, 100).step(1)
                        .formatValue(v -> Component.literal(String.format("%.2fs", v / 20f))))
                .build();
    }

    private static Option<String> device(String name, String description, String[] devices, Supplier<String> getter, Consumer<String> setter) {
        return Option.<String>createBuilder()
                .name(Component.literal(name))
                .description(OptionDescription.of(Component.literal(description)))
                .binding(VoiceChat.DEFAULT_DEVICE, () -> VoiceChat.deviceDisplay(getter.get(), devices), v -> setter.accept(VoiceChat.deviceValue(v)))
                .controller(opt -> CyclingListControllerBuilder.create(opt).values(List.of(devices)).formatValue(Component::literal))
                .build();
    }

    private static ButtonOption button(String name, String description, UnaryOperator<Screen> screen) {
        return ButtonOption.createBuilder()
                .name(Component.literal(name))
                .description(OptionDescription.of(Component.literal(description)))
                .text(Component.literal("Open"))
                .action((parent, _) -> Minecraft.getInstance().setScreenAndShow(screen.apply(parent)))
                .build();
    }

    private static void dependsOn(Option<Boolean> parent, Option<?>... children) {
        dependsOn(parent, Option::pendingValue, children);
    }

    private static <T> void dependsOn(Option<T> parent, Predicate<Option<T>> condition, Option<?>... children) {
        Runnable update = () -> {
            boolean available = parent.available() && condition.test(parent);
            for (Option<?> child : children) child.setAvailable(available);
        };
        update.run();
        parent.addEventListener((_, _) -> update.run());
    }

    private static String title(String name) {
        return name.charAt(0) + name.substring(1).toLowerCase();
    }
}
