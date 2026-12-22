package com.skyblockutils.dev;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.skyblockutils.ModFunctions;
import com.skyblockutils.features.guild.GuildListParser;
import com.skyblockutils.features.hud.BestiaryHud;
import com.skyblockutils.features.party.PartyListParser;
import com.skyblockutils.hypixel.HypixelLocation;
import com.skyblockutils.utils.ModStyle;
import com.skyblockutils.utils.OnScreenNotification;
import com.skyblockutils.utils.SideBarUtils;
import com.skyblockutils.utils.SkyblockAreas;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import static com.skyblockutils.ModCommands.feedback;
import static com.skyblockutils.ModCommands.run;

public final class DevCommands {
    private DevCommands() {
    }

    public static LiteralArgumentBuilder<FabricClientCommandSource> build() {
        Minecraft client = Minecraft.getInstance();
        return ClientCommands.literal("dev")
                .requires(_ -> DevMode.isUnlocked())
                .then(ClientCommands.literal("loghud").executes(run(DevFeature.LOG_HUD::toggle))
                        .then(ClientCommands.literal("history").executes(run(LogHud::openHistory)))
                        .then(ClientCommands.literal("copy").executes(run(LogHud::copy))))
                .then(ClientCommands.literal("logmessages").executes(run(MessageLogger::toggle)))
                .then(ClientCommands.literal("perf").executes(run(DevFeature.PERF_METER::toggle))
                        .then(ClientCommands.literal("copy").executes(run(PerfMeter::copy))))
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
}
