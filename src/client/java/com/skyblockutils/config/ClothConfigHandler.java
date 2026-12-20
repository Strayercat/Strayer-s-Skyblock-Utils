package com.skyblockutils.config;

import com.skyblockutils.features.chat.ChatFilterDefinitions;
import com.skyblockutils.features.glowingPlayers.GlowingPlayersGui;
import com.skyblockutils.features.hud.layout.HudEditScreen;
import com.skyblockutils.features.inventory.ButtonEditScreen;
import com.skyblockutils.features.voice.VoiceChat;
import com.skyblockutils.utils.CustomEntry;
import com.skyblockutils.utils.ModStyle;
import com.skyblockutils.utils.SSU;
import com.skyblockutils.utils.ScreenOpener;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public class ClothConfigHandler {
    public static final String CONFIG_TITLE = "Strayer's Skyblock Utils (SSU) Config";

    public static Screen createConfigScreen(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTransparentBackground(false)
                .setDefaultBackgroundTexture(SSU.id("textures/gui/background.png"))
                .setTitle(Component.literal(CONFIG_TITLE))
                .setSavingRunnable(ModConfig::save);

        ConfigEntryBuilder eb = builder.entryBuilder();

        buildGeneralCategory(builder, eb);
        buildHudCategory(builder, eb);
        buildChatCategory(builder, eb);
        buildPerSkillCategory(builder, eb);
        buildEventsCategory(builder, eb);
        buildVoiceChatCategory(builder, eb);

        return builder.build();
    }

    // General Settings
    public static void buildGeneralCategory(ConfigBuilder builder, ConfigEntryBuilder eb) {
        ConfigCategory general = builder.getOrCreateCategory(Component.literal("General Settings"));

        general.addEntry(eb.startEnumSelector(Component.literal("Mod Color Style"), ModStyle.ColorStyle.class, ModConfig.INSTANCE.colorStyle)
                .setDefaultValue(ModStyle.ColorStyle.ORIGINAL)
                .setEnumNameProvider(value -> {
                    ModStyle.ColorStyle style = (ModStyle.ColorStyle) value;
                    int rgb = style.getColor(ModStyle.ColorType.MAIN);
                    String name = style.name().charAt(0) + style.name().substring(1).toLowerCase();
                    return Component.literal(name).withColor(rgb);
                })
                .setSaveConsumer(v -> ModConfig.INSTANCE.colorStyle = v).build());

        general.addEntry(eb.startEnumSelector(Component.literal("Notification Style"), ModStyle.NotificationStyle.class, ModConfig.INSTANCE.notificationStyle)
                .setDefaultValue(ModStyle.NotificationStyle.ROUNDED)
                .setEnumNameProvider(value -> {
                    ModStyle.NotificationStyle style = (ModStyle.NotificationStyle) value;
                    int rgb = ModConfig.INSTANCE.colorStyle.getColor(ModStyle.ColorType.MAIN);
                    String hudStyle = switch (style) {
                        case ModStyle.NotificationStyle.ROUNDED -> "Modern";
                        case ModStyle.NotificationStyle.LEGACY -> "Legacy";
                    };
                    return Component.literal(hudStyle).withColor(rgb);
                })
                .setSaveConsumer(v -> ModConfig.INSTANCE.notificationStyle = v).build());

        general.addEntry(eb.startBooleanToggle(Component.literal("Use In-Game Browser"), ModConfig.INSTANCE.browserInGame)
                .setDefaultValue(true)
                .setTooltip(Component.literal("Opens the wiki, SkyCofl and SkyCrypt inside the game. Turn off to use your normal browser instead"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.browserInGame = v).build());

        general.addEntry(eb.startBooleanToggle(Component.literal("Preload In-Game Browser"), ModConfig.INSTANCE.browserPreload)
                .setDefaultValue(true)
                .setTooltip(Component.literal("Starts the browser engine when you join SkyBlock so pages open instantly (~150 MB RAM). Pages are still closed when you leave them"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.browserPreload = v).build());

        general.addEntry(eb.startBooleanToggle(Component.literal("Wiki Tooltip Hint"), ModConfig.INSTANCE.wikiTooltipHint)
                .setDefaultValue(true)
                .setTooltip(Component.literal("Adds a line to SkyBlock item tooltips showing the Open Wiki key"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.wikiTooltipHint = v).build());

        general.addEntry(eb.startBooleanToggle(Component.literal("SkyCofl Tooltip Hint"), ModConfig.INSTANCE.coflTooltipHint)
                .setDefaultValue(true)
                .setTooltip(Component.literal("Adds a line to SkyBlock item tooltips showing the Open SkyCofl key"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.coflTooltipHint = v).build());

        general.addEntry(eb.startBooleanToggle(Component.literal("Party Glow"), ModConfig.INSTANCE.partyGlow)
                .setDefaultValue(true).setTooltip(Component.literal("Whether or not party members should automatically glow"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.partyGlow = v).build());

        general.addEntry(eb.startBooleanToggle(Component.literal("Daily Reminders"), ModConfig.INSTANCE.dailyReminders)
                .setDefaultValue(false).setTooltip(Component.literal("Whether or not to be reminded about an island's dailies upon entering"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.dailyReminders = v).build());

        general.addEntry(eb.startBooleanToggle(Component.literal("Party Invite Notifications"), ModConfig.INSTANCE.partyInviteNotifications)
                .setDefaultValue(true).setTooltip(Component.literal("Sends party invites as a notification instead of a chat message"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.partyInviteNotifications = v).build());

        general.addEntry(eb.startBooleanToggle(Component.literal("Boop Party Invites"), ModConfig.INSTANCE.boopPartyInvites)
                .setDefaultValue(true).setTooltip(Component.literal("Sends a clickable notification to invite whoever boops you"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.boopPartyInvites = v).build());

        general.addEntry(eb.startBooleanToggle(Component.literal("Cancel Arm Swing"), ModConfig.INSTANCE.cancelSwings)
                .setDefaultValue(false).setTooltip(Component.literal("Removes the first person arm swing animation"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.cancelSwings = v).build());

        general.addEntry(eb.startBooleanToggle(Component.literal("Auto Hoppity Eggs"), ModConfig.INSTANCE.autoHoppityEggs)
                .setDefaultValue(false).setTooltip(Component.literal("Whether to instantly collect hoppity eggs or not"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.autoHoppityEggs = v).build());

        general.addEntry(eb.startBooleanToggle(Component.literal("Coordinates Send Location"), ModConfig.INSTANCE.coordinatesSendLocation)
                .setDefaultValue(true).setTooltip(Component.literal("Whether printing your coordinates (via the keybind) should also send the Skyblock location"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.coordinatesSendLocation = v).build());

        SubCategoryBuilder textures = eb.startSubCategory(Component.literal("Textures"));
        textures.add(eb.startBooleanToggle(Component.literal("Obvious Gemstones"), ModConfig.INSTANCE.obviousGemstones)
                .setDefaultValue(true).setTooltip(Component.literal("Replaces gemstone glass and panes with clearer gem textures. Opal on Crimson Isle, Crystal Hollows gems in the Hollows, tunnel gems in the Glacite Tunnels and Great Glacite Lake and every gem in mineshafts"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.obviousGemstones = v).build());
        textures.add(eb.startBooleanToggle(Component.literal("Custom Breaking Animation"), ModConfig.INSTANCE.customBreakingAnimation)
                .setDefaultValue(true).setTooltip(Component.literal("Replaces the block breaking crack textures"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.customBreakingAnimation = v).build());
        general.addEntry(textures.build());

        general.addEntry(new CustomEntry()
                .addButton(Component.literal("Glowing Players GUI"), 120, CustomEntry.Alignment.LEFT, () ->
                                ScreenOpener.openNextTick(GlowingPlayersGui::createConfigScreen)
                        , Component.literal("Open the glowing players config GUI")));

        general.addEntry(eb.startBooleanToggle(Component.literal("Ragebait button"), true)
                .setDefaultValue(true).setTooltip(Component.literal("No matter how much you toggle it, whenever you come back it'll always be true"))
                .build());
    }

    // Per skill
    public static void buildPerSkillCategory(ConfigBuilder builder, ConfigEntryBuilder eb) {
        ConfigCategory perSkill = builder.getOrCreateCategory(Component.literal("Per Skill"));

        perSkill.addEntry(buildDungeonsSubcategory(eb).build());
        perSkill.addEntry(buildMiningSubcategory(eb).build());
        perSkill.addEntry(buildForagingSubcategory(eb).build());
    }

    private static SubCategoryBuilder buildDungeonsSubcategory(ConfigEntryBuilder eb) {
        SubCategoryBuilder dungeons = eb.startSubCategory(Component.literal("Dungeons"))
                .setTooltip(Component.literal("Dungeon-related features"));

        dungeons.add(eb.startBooleanToggle(Component.literal("Floor Commands"), ModConfig.INSTANCE.dungeonPartyCommands)
                .setDefaultValue(true).setTooltip(Component.literal("Allow party members to type '!f2' style commands to start a dungeon run"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.dungeonPartyCommands = v).build());

        dungeons.add(eb.startBooleanToggle(Component.literal("Downtime Tracker"), ModConfig.INSTANCE.downtimeTracker)
                .setDefaultValue(true).setTooltip(Component.literal("Detect '!dt' messages and remind you when a dungeon run ends"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.downtimeTracker = v).build());

        dungeons.add(eb.startBooleanToggle(Component.literal("Auto-Rejoin Reminders"), ModConfig.INSTANCE.autoRejoinReminders)
                .setDefaultValue(false).setTooltip(Component.literal("Reminds you that auto-rejoin is still enabled every time a run ends"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.autoRejoinReminders = v).build());

        dungeons.add(eb.startIntSlider(Component.literal("Auto-Rejoin Timer"), Math.round(ModConfig.INSTANCE.autoRejoinTimer * 10), 1, 150)
                .setDefaultValue(20)
                .setTextGetter(v -> Component.literal(v / 10f + "s"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.autoRejoinTimer = v / 10f)
                .build());

        dungeons.add(eb.startBooleanToggle(Component.literal("F7/M7 Void Lava"), ModConfig.INSTANCE.f7VoidLava)
                .setDefaultValue(false).setTooltip(Component.literal("Have a custom void texture for F7 or M7 boss lava"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.f7VoidLava = v).build());

        return dungeons;
    }

    private static SubCategoryBuilder buildMiningSubcategory(ConfigEntryBuilder eb) {
        SubCategoryBuilder mining = eb.startSubCategory(Component.literal("Mining"))
                .setTooltip(Component.literal("Mining-related features"));

        mining.add(eb.startBooleanToggle(Component.literal("Display Glacite Tunnels Waypoints"), ModConfig.INSTANCE.displayGlaciteWaypoints)
                .setDefaultValue(true).setTooltip(Component.literal("Display umber and tungsten vein waypoints while in the Glacite Tunnels and Great Glacite Lake"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.displayGlaciteWaypoints = v).build());

        mining.add(eb.startEnumSelector(Component.literal("Waypoint Type"), ModConfig.GlaciteWaypoints.class, ModConfig.INSTANCE.glaciteWaypoints)
                .setDefaultValue(ModConfig.GlaciteWaypoints.BOTH).setTooltip(Component.literal("Which waypoints to display: Umber, Tungsten, or Both"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.glaciteWaypoints = v).build());

        mining.add(eb.startBooleanToggle(Component.literal("Only With Active Commission"), ModConfig.INSTANCE.glaciteWaypointsCommissionOnly)
                .setDefaultValue(false).setTooltip(Component.literal("Only show umber or tungsten waypoints while you have an unfinished umber or tungsten commission.\nRequires the Commissions widget to be enabled in /tablist"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.glaciteWaypointsCommissionOnly = v).build());

        mining.add(eb.startBooleanToggle(Component.literal("Powder Chest Notifications"), ModConfig.INSTANCE.powderChestNotification)
                .setDefaultValue(true).setTooltip(Component.literal("Whether or not to replace powder chest reward messages with a notification"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.powderChestNotification = v).build());

        mining.add(eb.startIntSlider(Component.literal("Powder Chest Notification Time (tick)"), ModConfig.INSTANCE.powderChestNotificationTime, 20, 100)
                .setDefaultValue(60).setTooltip(Component.literal("Time in ticks of the powder chest notification"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.powderChestNotificationTime = v).build());

        return mining;
    }

    private static SubCategoryBuilder buildForagingSubcategory(ConfigEntryBuilder eb) {
        SubCategoryBuilder foraging = eb.startSubCategory(Component.literal("Foraging"));

        foraging.add(eb.startBooleanToggle(Component.literal("Tree Gift Notifications"), ModConfig.INSTANCE.treeGiftNotification)
                .setDefaultValue(true).setTooltip(Component.literal("Send tree gifts as SSU notifications"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.treeGiftNotification = v).build());

        foraging.add(eb.startIntSlider(Component.literal("Tree Gift Notification Time (tick)"), ModConfig.INSTANCE.treeGiftNotificationTime, 20, 100)
                .setDefaultValue(60).setTooltip(Component.literal("Time in ticks of the tree gift notification"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.treeGiftNotificationTime = v).build());

        foraging.add(eb.startBooleanToggle(Component.literal("Phantom Title"), ModConfig.INSTANCE.phantomTitle)
                .setDefaultValue(true).setTooltip(Component.literal("Display a title when spawning a phanflare/phanpyre/dreadwing"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.phantomTitle = v).build());

        return foraging;
    }

    // HUD Settings
    public static void buildHudCategory(ConfigBuilder builder, ConfigEntryBuilder eb) {
        ConfigCategory hud = builder.getOrCreateCategory(Component.literal("HUD Settings"));

        hud.addEntry(new CustomEntry()
                .addButton(Component.literal("Edit HUDs"), 120, CustomEntry.Alignment.LEFT, () ->
                                ScreenOpener.openNextTick(HudEditScreen::new)
                        , Component.literal("Move, scale, hide and configure every SSU HUD, per location. Right click a HUD in the editor for its options")));

        hud.addEntry(eb.startBooleanToggle(Component.literal("Cat"), ModConfig.INSTANCE.cat)
                .setDefaultValue(false).setTooltip(Component.literal("Cat or no cat?"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.cat = v).build());

        hud.addEntry(hudToggle(eb, "SSU HUD", ModConfig.INSTANCE.hudEnabled, true, "The main SSU HUD shown while holding the HUD key", v -> ModConfig.INSTANCE.hudEnabled = v));
        hud.addEntry(hudToggle(eb, "Custom Sidebar", ModConfig.INSTANCE.customSidebar, false, "Replace the vanilla scoreboard (sidebar) with SSU's", v -> ModConfig.INSTANCE.customSidebar = v));
        hud.addEntry(hudToggle(eb, "Slayer Tracker HUD", ModConfig.INSTANCE.slayerTrackerHud, true, "Your current slayer with session kills, kill times and XP", v -> ModConfig.INSTANCE.slayerTrackerHud = v));
        hud.addEntry(hudToggle(eb, "Carry Tracker HUD", ModConfig.INSTANCE.carryTrackerHud, true, "Progress of the slayer carries started with /ssu carry start", v -> ModConfig.INSTANCE.carryTrackerHud = v));
        hud.addEntry(hudToggle(eb, "Bestiary HUD", ModConfig.INSTANCE.bestiaryHud, true, "Tracks your bestiary kills and shows the last mobs you killed", v -> ModConfig.INSTANCE.bestiaryHud = v));
        hud.addEntry(hudToggle(eb, "Recipe HUD", ModConfig.INSTANCE.recipeHud, true, "Press the Pin Recipe key (default R) on a recipe's Supercraft button or result to pin or unpin it. Hold the key + Left/Right Arrow to switch recipes, the key + Delete to unpin the shown one, or use /ssu recipes remove [item]", v -> ModConfig.INSTANCE.recipeHud = v));
        hud.addEntry(hudToggle(eb, "Stash HUD", ModConfig.INSTANCE.stashHud, false, "How much is in your item and material stash, hides the stash reminders from chat", v -> ModConfig.INSTANCE.stashHud = v));
        hud.addEntry(hudToggle(eb, "Voice HUD", ModConfig.INSTANCE.voiceHud, true, "Who is connected and talking in voice chat", v -> ModConfig.INSTANCE.voiceHud = v));
        hud.addEntry(hudToggle(eb, "System Messages HUD", ModConfig.INSTANCE.separateMessage, false, "Moves server sent messages out of chat into their own HUD", v -> ModConfig.INSTANCE.separateMessage = v));
        hud.addEntry(hudToggle(eb, "Screenshot HUD", ModConfig.INSTANCE.screenshotHud, true, "Use SSU's screenshot preview", v -> ModConfig.INSTANCE.screenshotHud = v));

        hud.addEntry(hudToggle(eb, "Inventory Buttons", ModConfig.INSTANCE.inventoryButtons, true, "Replace the crafting grid, offhand slot and recipe book with customizable command buttons", v -> ModConfig.INSTANCE.inventoryButtons = v));
        hud.addEntry(new CustomEntry()
                .addButton(Component.literal("Edit Buttons"), 120, CustomEntry.Alignment.LEFT, () ->
                                ScreenOpener.openNextTick(ButtonEditScreen::new)
                        , Component.literal("Change the inventory buttons' icons, names, actions and per-location sets")));

    }

    private static AbstractConfigListEntry<Boolean> hudToggle(ConfigEntryBuilder eb, String name, boolean value, boolean defaultValue, String tooltip, Consumer<Boolean> save) {
        return eb.startBooleanToggle(Component.literal(name), value)
                .setDefaultValue(defaultValue).setTooltip(Component.literal(tooltip))
                .setSaveConsumer(save).build();
    }

    // Chat
    public static void buildChatCategory(ConfigBuilder builder, ConfigEntryBuilder eb) {
        ConfigCategory chat = builder.getOrCreateCategory(Component.literal("Chat"));

        chat.addEntry(eb.startBooleanToggle(Component.literal("SSU Style Chat"), ModConfig.INSTANCE.ssuStyleChat)
                .setDefaultValue(false).setTooltip(Component.literal("Draws the chat window with SSU's rounded corners and outline, other mods' chat changes are kept"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.ssuStyleChat = v).build());

        chat.addEntry(eb.startBooleanToggle(Component.literal("SSU Style Chat Input"), ModConfig.INSTANCE.ssuStyleChatInput)
                .setDefaultValue(true).setTooltip(Component.literal("Also styles the chat input box and other input boxes on the chat screen, needs SSU Style Chat on"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.ssuStyleChatInput = v).build());

        chat.addEntry(eb.startBooleanToggle(Component.literal("Fancy Emotes"), ModConfig.INSTANCE.fancyEmotes)
                .setDefaultValue(true).setTooltip(Component.literal("Transforms <3 into ♥ and such"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.fancyEmotes = v).build());

        SubCategoryBuilder systemMessages = eb.startSubCategory(Component.literal("System Messages"))
                .setTooltip(Component.literal("Separate HUD for server sent messages"));

        systemMessages.add(eb.startBooleanToggle(Component.literal("System Message Duplicate Counter"), ModConfig.INSTANCE.systemDuplicateCounter)
                .setDefaultValue(true).setTooltip(Component.literal("Merges identical system messages sent back to back and shows how many times it was sent"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.systemDuplicateCounter = v).build());

        systemMessages.add(eb.startStrField(Component.literal("Duplicate Counter Text"), ModConfig.INSTANCE.systemDuplicateCounterText)
                .setDefaultValue("&8(&7x&r$&8)").setTooltip(Component.literal("Text added after duplicated system messages. $ is the count, & codes are formatting, &r resets to the counter color"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.systemDuplicateCounterText = v).build());

        systemMessages.add(eb.startColorField(Component.literal("Duplicate Counter Color"), ModConfig.INSTANCE.systemDuplicateCounterColor)
                .setDefaultValue(0xFFFF55).setTooltip(Component.literal("Base color of the duplicate counter"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.systemDuplicateCounterColor = v).build());

        chat.addEntry(systemMessages.build());

        SubCategoryBuilder commands = eb.startSubCategory(Component.literal("Chat Commands"))
                .setTooltip(Component.literal("Commands other players can trigger by typing in chat"));

        commands.add(eb.startBooleanToggle(Component.literal("Stat Commands"), ModConfig.INSTANCE.statCommands)
                .setDefaultValue(true).setTooltip(Component.literal("Whether or not to enable !tps !fps and !ping"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.statCommands = v).build());

        commands.add(eb.startBooleanToggle(Component.literal("Chat Commands"), ModConfig.INSTANCE.chatCommands)
                .setDefaultValue(true).setTooltip(Component.literal("Whether or not to enable !gay !furry !sus and such commands"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.chatCommands = v).build());

        chat.addEntry(commands.build());

        SubCategoryBuilder filters = eb.startSubCategory(Component.literal("Chat Filters"))
                .setTooltip(Component.literal("Hide specific server messages"));

        filters.add(eb.startBooleanToggle(Component.literal("Chat Filters Enabled"), ModConfig.INSTANCE.chatFiltersEnabled)
                .setDefaultValue(true).setTooltip(Component.literal("Master toggle for all chat filters"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.chatFiltersEnabled = v).build());

        for (ChatFilterDefinitions.FilterCategory filterCategory : ChatFilterDefinitions.getRootCategories()) {
            filters.add(buildFilterCategory(filterCategory, eb).build());
        }

        chat.addEntry(filters.build());
    }

    private static SubCategoryBuilder buildFilterCategory(ChatFilterDefinitions.FilterCategory category, ConfigEntryBuilder eb) {
        SubCategoryBuilder sub = eb.startSubCategory(Component.literal(category.name))
                .setTooltip(Component.literal(category.tooltip));

        for (ChatFilterDefinitions.FilterEntry entry : category.entries) {
            sub.add(eb.startBooleanToggle(Component.literal(entry.displayName), ModConfig.INSTANCE.getChatFilter(entry.configKey))
                    .setDefaultValue(entry.defaultValue).setTooltip(Component.literal(entry.tooltip))
                    .setSaveConsumer(v -> ModConfig.INSTANCE.setChatFilter(entry.configKey, v)).build());
        }

        for (ChatFilterDefinitions.FilterCategory child : category.subCategories) {
            sub.add(buildFilterCategory(child, eb).build());
        }

        return sub;
    }

    private static void buildEventsCategory(ConfigBuilder builder, ConfigEntryBuilder eb) {
        ConfigCategory category = builder.getOrCreateCategory(Component.literal("Events"));

        category.addEntry(buildSpookyFestSubcategory(eb).build());
    }

    private static SubCategoryBuilder buildSpookyFestSubcategory(ConfigEntryBuilder eb) {
        SubCategoryBuilder spookyFest = eb.startSubCategory(Component.literal("Spooky Festival"))
                .setTooltip(Component.literal("Spooky Festival Related Features"));

        spookyFest.add(eb.startBooleanToggle(Component.literal("Spooky Chest Title"), ModConfig.INSTANCE.spookyChestTitle)
                .setDefaultValue(true).setTooltip(Component.literal("Replace the spooky chest appearing message for a title"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.spookyChestTitle = v).build());

        spookyFest.add(eb.startBooleanToggle(Component.literal("Spooky Rewards Notification"), ModConfig.INSTANCE.spookyLootNotification)
                .setDefaultValue(true).setTooltip(Component.literal("Send an SSU notification with the spooky chest rewards"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.spookyLootNotification = v).build());

        spookyFest.add(eb.startBooleanToggle(Component.literal("Trick Jumpscare"), ModConfig.INSTANCE.spookyTrickJumpscare)
                .setDefaultValue(true).setTooltip(Component.literal("Send a 'BOO!' title when you get tricked"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.spookyTrickJumpscare = v).build());

        return spookyFest;
    }

    private static void buildVoiceChatCategory(ConfigBuilder builder, ConfigEntryBuilder eb) {
        ConfigCategory voice = builder.getOrCreateCategory(Component.literal("Voice Chat"));

        voice.addEntry(eb.startBooleanToggle(Component.literal("Voice Chat Enabled"), ModConfig.INSTANCE.voiceChatEnabled)
                .setDefaultValue(false).setTooltip(Component.literal("Talk directly with SSU users in your party or co-op."))
                .setSaveConsumer(v -> ModConfig.INSTANCE.voiceChatEnabled = v).build());

        voice.addEntry(eb.startBooleanToggle(Component.literal("Party Voice"), ModConfig.INSTANCE.voiceInParty)
                .setDefaultValue(true).setTooltip(Component.literal("Connect to SSU users in your party"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.voiceInParty = v).build());

        voice.addEntry(eb.startBooleanToggle(Component.literal("Co-op Voice"), ModConfig.INSTANCE.voiceInCoop)
                .setDefaultValue(true).setTooltip(Component.literal("Connect to SSU users in your co-op"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.voiceInCoop = v).build());

        voice.addEntry(eb.startBooleanToggle(Component.literal("Disable Co-op Voice In Party"), ModConfig.INSTANCE.voiceNoCoopInParty)
                .setDefaultValue(false).setTooltip(Component.literal("Only talk with your party while you're in a party or in dungeons, co-op members who aren't in it are disconnected"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.voiceNoCoopInParty = v).build());

        SubCategoryBuilder devices = eb.startSubCategory(Component.literal("Devices"))
                .setTooltip(Component.literal("Microphone and speaker selection"));

        devices.add(eb.startSelector(Component.literal("Input Device"), VoiceChat.inputDevices(), VoiceChat.deviceDisplay(ModConfig.INSTANCE.voiceInputDevice, VoiceChat.inputDevices()))
                .setDefaultValue(VoiceChat.DEFAULT_DEVICE).setTooltip(Component.literal("Microphone used for voice chat"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.voiceInputDevice = VoiceChat.deviceValue(v)).build());

        devices.add(eb.startSelector(Component.literal("Output Device"), VoiceChat.outputDevices(), VoiceChat.deviceDisplay(ModConfig.INSTANCE.voiceOutputDevice, VoiceChat.outputDevices()))
                .setDefaultValue(VoiceChat.DEFAULT_DEVICE).setTooltip(Component.literal("Speakers or headphones used for voice chat"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.voiceOutputDevice = VoiceChat.deviceValue(v)).build());

        devices.add(eb.startIntSlider(Component.literal("Input Volume (%)"), ModConfig.INSTANCE.voiceInputVolume, 0, 500)
                .setDefaultValue(250).setTooltip(Component.literal("Microphone amplification, raise it if others hear you too quietly"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.voiceInputVolume = v).build());

        devices.add(eb.startIntSlider(Component.literal("Output Volume (%)"), ModConfig.INSTANCE.voiceOutputVolume, 0, 200)
                .setDefaultValue(100).setTooltip(Component.literal("Volume of other players"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.voiceOutputVolume = v).build());

        voice.addEntry(devices.build());

        SubCategoryBuilder activation = eb.startSubCategory(Component.literal("Activation"))
                .setTooltip(Component.literal("When your microphone transmits"));

        activation.add(eb.startEnumSelector(Component.literal("Activation Mode"), ModConfig.VoiceActivation.class, ModConfig.INSTANCE.voiceActivation)
                .setDefaultValue(ModConfig.VoiceActivation.VOICE_ACTIVATION).setTooltip(Component.literal("Push To Talk uses the keybind in Controls, Voice Activation sends when you're louder than the activation level, Smart Voice Detection sends only when it hears a voice at any loudness, ignoring keyboards, mouse clicks and mouth noises"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.voiceActivation = v).build());

        activation.add(eb.startIntSlider(Component.literal("Activation Level (dB)"), ModConfig.INSTANCE.voiceActivationLevel, -90, 0)
                .setDefaultValue(-30).setTooltip(Component.literal("How loud you need to be for voice activation to open your mic, lower picks up quieter speech"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.voiceActivationLevel = v).build());

        activation.add(eb.startIntSlider(Component.literal("Smart Detection Sensitivity (%)"), ModConfig.INSTANCE.voiceSmartSensitivity, 10, 95)
                .setDefaultValue(30).setTooltip(Component.literal("Higher catches quieter or breathier speech, lower if keyboard or other sounds get through"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.voiceSmartSensitivity = v).build());

        voice.addEntry(activation.build());

        SubCategoryBuilder processing = eb.startSubCategory(Component.literal("Processing"))
                .setTooltip(Component.literal("Microphone cleanup before it's sent"));

        processing.add(eb.startBooleanToggle(Component.literal("Noise Suppression"), ModConfig.INSTANCE.voiceNoiseSuppression)
                .setDefaultValue(true).setTooltip(Component.literal("Removes background noise like fans, keyboards and hum using RNNoise"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.voiceNoiseSuppression = v).build());

        processing.add(eb.startBooleanToggle(Component.literal("Keyboard Suppression"), ModConfig.INSTANCE.voiceKeyboardSuppression)
                .setDefaultValue(true).setTooltip(Component.literal("Turns down anything that isn't your voice while your mic is open, like keys, clicks and mouth noises between words"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.voiceKeyboardSuppression = v).build());

        processing.add(eb.startBooleanToggle(Component.literal("Mic Test"), ModConfig.INSTANCE.voiceMicTest)
                .setDefaultValue(false).setTooltip(Component.literal("Play your own mic back to you so you hear what others hear, turns off on restart"))
                .setSaveConsumer(v -> ModConfig.INSTANCE.voiceMicTest = v).build());

        voice.addEntry(processing.build());
    }
}