package com.skyblockutils;

import com.skyblockutils.compat.controller.ControllerDetector;
import com.skyblockutils.config.ConfigScreen;
import com.skyblockutils.features.inventory.ButtonLayout;
import com.skyblockutils.config.ModConfig;
import com.skyblockutils.dev.LogCapture;
import com.skyblockutils.dev.LogHud;
import com.skyblockutils.dev.MessageLogger;
import com.skyblockutils.dev.PerfHud;
import com.skyblockutils.dev.PerfMeter;
import com.skyblockutils.features.*;
import com.skyblockutils.features.chat.ChatCommands;
import com.skyblockutils.features.chat.ChatFilter;
import com.skyblockutils.features.chat.ChatModifications;
import com.skyblockutils.features.chat.SeparatedChat;
import com.skyblockutils.features.chat.emoji.EmojiRegistry;
import com.skyblockutils.features.coop.CoopListParser;
import com.skyblockutils.features.dungeons.AutoRejoin;
import com.skyblockutils.features.dungeons.DowntimeTracker;
import com.skyblockutils.features.dungeons.DungeonPartyCommands;
import com.skyblockutils.features.events.spookyfest.SpookyMessageHandler;
import com.skyblockutils.features.foraging.TreeGiftNotifications;
import com.skyblockutils.features.guild.GuildListParser;
import com.skyblockutils.features.hud.*;
import com.skyblockutils.features.hud.layout.HudElement;
import com.skyblockutils.features.hud.layout.HudManager;
import com.skyblockutils.features.mining.CorlTimer;
import com.skyblockutils.features.mining.GlaciteTunnelsWaypoints;
import com.skyblockutils.features.mining.PowderChestNotifications;
import com.skyblockutils.features.party.PartyCommands;
import com.skyblockutils.features.party.PartyInfo;
import com.skyblockutils.features.party.PartyInviteNotifications;
import com.skyblockutils.features.party.PartyListParser;
import com.skyblockutils.features.slayer.CarryTracker;
import com.skyblockutils.features.slayer.SlayerTracker;
import com.skyblockutils.features.textures.CustomBreakingAnimation;
import com.skyblockutils.features.textures.F7VoidLava;
import com.skyblockutils.features.textures.ObviousGemstones;
import com.skyblockutils.features.voice.VoiceChat;
import com.skyblockutils.features.voice.VoiceHud;
import com.skyblockutils.features.cofl.CoflLookup;
import com.skyblockutils.features.hud.RecipeHud;
import com.skyblockutils.features.wiki.WikiLookup;
import com.skyblockutils.hypixel.HypixelApi;
import com.skyblockutils.hypixel.HypixelLocation;
import com.skyblockutils.render.EggClickFilter;
import com.skyblockutils.render.HeadRestorer;
import com.skyblockutils.render.PawPrints;
import com.skyblockutils.utils.*;
import com.skyblockutils.utils.ChatBlockRouter;
import com.skyblockutils.utils.SSU;
import com.skyblockutils.utils.TextUtils;
import com.skyblockutils.utils.TickCache;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;

import java.util.function.Supplier;

public class StrayersSkyblockUtilsClient implements ClientModInitializer {
    public static boolean isInSkyblock = false;
    public static boolean isOnHypixel = false;

    @Override
    public void onInitializeClient() {
        ModKeyBindings.init();
        ChatBlockRouter.setReleaseSink(message -> {
            if (passesChatFilters(new Incoming(message), false)) Minecraft.getInstance().gui.hud.getChat().addServerSystemMessage(EmojiRegistry.withEmojis(message));
        });
        ChatBlockRouter.setHoldAll(() -> isInSkyblock);
        ChatBlockRouter.register(
                GuildListParser.INSTANCE.blockHandler,
                PartyListParser.INSTANCE.blockHandler,
                PartyInviteNotifications.BLOCK_HANDLER,
                PowderChestNotifications.BLOCK_HANDLER,
                TreeGiftNotifications.BLOCK_HANDLER
        );
        ModConfig.load();
        LogCapture.install();
        ButtonLayout.load();
        HypixelApi.init();
        GuiBlocker.init();
        BestiaryHud.register();
        ConfigScreen.registerMicTestReset();
        WikiLookup.register();
        CoflLookup.register();
        RecipeHud.register();
        DailyReminders.init();
        F7VoidLava.register();
        ObviousGemstones.register();

        ClientCommandRegistrationCallback.EVENT.register(ModCommands::register);

        ClientPlayConnectionEvents.JOIN.register((_, _, _) -> isOnHypixel = false);

        ClientPlayConnectionEvents.DISCONNECT.register((_, _) -> {
            isOnHypixel = false;
            ModFunctions.onLeave();
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(_ -> VoiceChat.onDisconnect());

        registerHud("ssu_hud", () -> SsuHud.ELEMENT);
        registerHud("ssu_carry_hud", () -> CarryTracker.ELEMENT);
        registerHud("ssu_slayer_tracker", () -> SlayerTracker.ELEMENT);
        HudElementRegistry.attachElementAfter(VanillaHudElements.SUBTITLES, SSU.id("ssu_system_messages"), (context, _) -> PerfMeter.frame("System Messages", () -> SeparatedChatHud.render(context)));
        HudElementRegistry.attachElementAfter(VanillaHudElements.SUBTITLES, SSU.id("ssu_log_hud"), (context, _) -> PerfMeter.frame("Log HUD", () -> LogHud.render(context)));
        registerHud("ssu_voice_chat", () -> VoiceHud.ELEMENT);
        registerHud("ssu_stash_hud", () -> StashHud.ELEMENT);
        registerHud("ssu_bestiary_hud", () -> BestiaryHud.ELEMENT);
        registerHud("ssu_recipe_hud", () -> RecipeHud.ELEMENT);
        HudElementRegistry.attachElementAfter(VanillaHudElements.SUBTITLES, SSU.id("ssu_perf_hud"), (context, _) -> HudManager.render(PerfHud.ELEMENT, context));
        HudElementRegistry.attachElementBefore(VanillaHudElements.TITLE_AND_SUBTITLE, SSU.id("ssu_custom_scoreboard"), (context, _) -> renderHud(CustomSidebar.ELEMENT, context));

        LevelRenderEvents.END_MAIN.register(context -> {
            PerfMeter.frame("Glacite waypoints", () -> GlaciteTunnelsWaypoints.onWorldRender(context));
            PerfMeter.frame("NPC finder", () -> NpcFinder.onWorldRender(context));
            PerfMeter.frame("Paw prints", () -> PawPrints.onWorldRender(context));
            PerfMeter.frame("Custom waypoints", () -> CustomWaypoints.onWorldRender(context));
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            TickCache.nextTick();
            PerfMeter.onTick();
            PerfMeter.tick("Notifications", OnScreenNotification::tick);
            PerfMeter.tick("Controller", ControllerDetector::tick);
            PerfMeter.tick("Obvious Gemstones", () -> ObviousGemstones.tick(client));
            PerfMeter.tick("F7 Void Lava", () -> F7VoidLava.tick(client));
            PerfMeter.tick("Breaking animation", CustomBreakingAnimation::tick);
            ScreenOpener.tick();
            PerfMeter.tick("Keybinds", () -> ModFunctions.handleNonSkyblockExclusiveKeybinds(client));
            PerfMeter.tick("Screenshot HUD", ScreenshotManager::tick);
            ChatBlockRouter.tick();
            GuildListParser.INSTANCE.tickCapture();
            PartyListParser.INSTANCE.tickCapture();
            PerfMeter.tick("Voice chat", () -> VoiceChat.tick(client));
            PerfMeter.tick("Log HUD", LogHud::tick);

            PerfMeter.tick("Paw prints", () -> PawPrints.tick(client));
            PerfMeter.tick("Sidebar", SideBarUtils::tick);
            if (client.level == null) return;

            if (client.getConnection() instanceof ClientPacketListener listener) {
                PerfMeter.tick("Ping", () -> ModFunctions.calculatePing(client, listener));
            }

            boolean locationKnown = HypixelLocation.isKnown();
            if (locationKnown) isInSkyblock = HypixelLocation.isSkyBlock();
            if (isOnHypixel || isInSkyblock) PerfMeter.tick("SSU users", () -> SSUIndicator.tick(client));
            if (!locationKnown) return;
            if (!isInSkyblock) return;
            PerfMeter.tick("Bestiary HUD", () -> BestiaryHud.tick(client));
            PerfMeter.tick("Corleone Timer", () -> CorlTimer.corlTimerTick(client));
            PerfMeter.tick("Puff Timer", () -> PuffTracker.tick(client));
            PerfMeter.tick("Slayer Carry Tracker", () -> CarryTracker.tick(client));
            PerfMeter.tick("Slayer Tracker", SlayerTracker::tick);
            PerfMeter.tick("Egg heads", () -> HeadRestorer.tick(client));
            PerfMeter.tick("Keybinds", ModFunctions::handleSkyblockExclusiveKeybinds);
            PerfMeter.tick("Party list", () -> PartyListParser.INSTANCE.tick());
            PerfMeter.tick("Guild list", () -> GuildListParser.INSTANCE.tick());
            PerfMeter.tick("Co-op list", () -> CoopListParser.tick(client));
            PerfMeter.tick("System Messages", SeparatedChat::tickAllMessages);
            PerfMeter.tick("System Messages", SeparatedChatHud::tick);
            PerfMeter.tick("Daily reminders", () -> DailyReminders.tick(client));
        });

        Identifier incomingPhase = SSU.id("incoming");
        ClientReceiveMessageEvents.ALLOW_GAME.addPhaseOrdering(incomingPhase, Event.DEFAULT_PHASE);
        ClientReceiveMessageEvents.ALLOW_GAME.register(incomingPhase, (message, overlay) -> {
            String clean = overlay ? "" : TextUtils.clean(message);
            SeparatedChat.beginIncoming(clean, overlay);
            MessageLogger.handleMessage(clean, overlay);
            return true;
        });

        ClientReceiveMessageEvents.GAME.register((message, _) -> {
            SeparatedChat.endIncoming();
            handleGameMessage(message);
        });
        ClientReceiveMessageEvents.GAME_CANCELED.register((message, _) -> {
            SeparatedChat.endIncoming();
            handleGameMessage(message);
        });

        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            Incoming incoming = new Incoming(message);
            if (!overlay) {
                GuildListParser.INSTANCE.observeMessage(incoming.clean);
                if (!ChatBlockRouter.handle(message, incoming.clean, incoming::isFilteredOut)) return false;
            }
            return passesChatFilters(incoming, overlay);
        });

        ClientSendMessageEvents.MODIFY_CHAT.register(ChatModifications::prepareOutgoingChat);
        ClientSendMessageEvents.MODIFY_COMMAND.register(ChatModifications::prepareOutgoingCommand);
        ClientSendMessageEvents.COMMAND.register(command -> {
            PartyListParser.INSTANCE.onCommandSent(command);
            GuildListParser.INSTANCE.onCommandSent(command);
        });
        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> overlay ? message : EmojiRegistry.withEmojis(message));

        UseBlockCallback.EVENT.register((_, level, _, hitResult) -> {
            EggClickFilter.handleClick(level, hitResult);
            return InteractionResult.PASS;
        });

        ClientChunkEvents.CHUNK_LOAD.register(HeadRestorer::onChunkLoad);
    }

    private static void registerHud(String id, Supplier<HudElement> element) {
        HudElementRegistry.attachElementAfter(VanillaHudElements.SUBTITLES, SSU.id(id), (context, _) -> renderHud(element.get(), context));
    }

    private static void renderHud(HudElement element, GuiGraphicsExtractor context) {
        PerfMeter.frame(element.name, () -> HudManager.render(element, context));
    }

    // A chat message with its color codes stripped once, and filters that run at most once
    private static final class Incoming {
        private final Component message;
        private final String clean;
        private Boolean filteredOut;

        private Incoming(Component message) {
            this.message = message;
            this.clean = TextUtils.clean(message);
        }

        private boolean isFilteredOut() {
            if (filteredOut == null) filteredOut = StrayersSkyblockUtilsClient.isFilteredOut(message, clean);
            return filteredOut;
        }
    }

    private static boolean isFilteredOut(Component message, String cleanMessage) {
        if (!isInSkyblock) return false;

        boolean spookyFestMessage = SpookyMessageHandler.handleMessage(message);
        boolean chatFilter = !ChatFilter.filterMessages(cleanMessage);
        boolean eggMessage = EggClickFilter.handleMessage(cleanMessage);
        boolean stashMessage = StashHud.handleMessage(cleanMessage);
        return !chatFilter || !eggMessage || !spookyFestMessage || !stashMessage;
    }

    private static boolean passesChatFilters(Incoming incoming, boolean overlay) {
        if (!isInSkyblock) return true;
        if (incoming.isFilteredOut()) return false;
        return SeparatedChat.handleMessage(incoming.message, incoming.clean, overlay);
    }

    private static void handleGameMessage(Component message) {
        String cleanMessage = TextUtils.clean(message);
        PartyCommands.handlePartyCommands(cleanMessage);
        PartyInfo.handlePartyMessages(cleanMessage);
        CoopListParser.handleMessage(cleanMessage);
        BestiaryHud.handleMessage(cleanMessage);
        if (!isInSkyblock) return;
        DowntimeTracker.trackDowntime(cleanMessage);
        CarryTracker.handleMessage(cleanMessage);
        SlayerTracker.handleMessage(cleanMessage);
        DungeonPartyCommands.handleDungeonPartyCommands(cleanMessage);
        AutoRejoin.autoRejoin(cleanMessage);
        ChatCommands.handleCommands(cleanMessage);
    }
}