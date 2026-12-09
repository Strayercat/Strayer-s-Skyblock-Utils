package com.skyblockutils.features.coop;

import com.skyblockutils.ModFunctions;
import com.skyblockutils.hypixel.HypixelLocation;
import com.skyblockutils.utils.SSUIndicator;
import com.skyblockutils.utils.TextUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CoopListParser {
    private static final Logger LOGGER = LoggerFactory.getLogger("SSU Coop");
    private static final long CHANGE_DELAY_MS = 1_000;
    private static final long MIN_INTERVAL_MS = 5_000;
    private static final long OPEN_WINDOW_MS = 1_500;
    private static final long RETRY_DELAY_MS = 500;
    private static final int MAX_ATTEMPTS = 3;
    private static final long CONTENT_WINDOW_MS = 3_000;
    private static final long SOUND_GRACE_MS = 300;
    private static final Pattern MEMBER = Pattern.compile("^(?:\\[[^]]+] )*(\\w{3,16})$");

    public static final List<String> members = new ArrayList<>();

    private static ClientLevel lastLevel;
    private static long pendingAt = -1;
    private static boolean urgent = false;
    private static int attempts = 0;
    private static long lastRequest = 0;
    private static long expectOpenUntil = 0;
    private static long expectContentUntil = 0;
    private static int containerId = -1;
    private static long muteSoundsUntil = 0;
    private static int closedId = -1;
    private static long closedUntil = 0;
    private static final long CLOSE_ECHO_MS = 3_000;

    public static void tick(Minecraft client) {
        long now = System.currentTimeMillis();

        if (client.level != lastLevel) {
            lastLevel = client.level;
            if (client.level != null) {
                pendingAt = now;
                urgent = true;
                attempts = 0;
            }
        }

        if (containerId != -1 && now > expectContentUntil) {
            LOGGER.info("Coop menu {} opened but no contents arrived, closing", containerId);
            closeHidden(client);
        }
        if (containerId == -1 && expectOpenUntil != 0 && now > expectOpenUntil) {
            expectOpenUntil = 0;
            muteSoundsUntil = 0;
            LOGGER.info("No coop menu opened (attempt {}/{})", attempts, MAX_ATTEMPTS);
            if (attempts < MAX_ATTEMPTS) {
                pendingAt = now + RETRY_DELAY_MS;
                urgent = true;
            }
        }

        if (pendingAt < 0 || now < pendingAt) return;
        if (!urgent && now - lastRequest < MIN_INTERVAL_MS) return;
        if (expectOpenUntil != 0 || containerId != -1) return;
        if (client.player == null || client.player.containerMenu != client.player.inventoryMenu) return;
        if (client.getConnection() == null) return;
        if (ModFunctions.isWorldNotReady()) return;
        if (!HypixelLocation.isSkyBlock()) return;
        if (ModFunctions.isInDungeons(client)) return;

        request(client, now);
    }

    public static void handleMessage(String message) {
        if (message.contains(":")) return;
        String lower = message.toLowerCase(Locale.ROOT);
        if (!lower.contains("co-op") && !lower.contains("coop")) return;
        if (lower.contains("joined") || lower.contains("left") || lower.contains("kicked") || lower.contains("removed")) {
            attempts = 0;
            schedule(System.currentTimeMillis() + CHANGE_DELAY_MS);
        }
    }

    public static boolean onOpenScreen(int id, Component title) {
        if (containerId != -1 && id != containerId) {
            containerId = -1;
            muteSoundsUntil = 0;
            return false;
        }
        if (System.currentTimeMillis() > expectOpenUntil) return false;
        String cleanTitle = TextUtils.clean(title);
        if (!cleanTitle.startsWith("Profile:")) {
            LOGGER.info("Expected coop menu but got title '{}'", cleanTitle);
            expectOpenUntil = 0;
            muteSoundsUntil = 0;
            return false;
        }
        LOGGER.info("Coop menu opened: '{}'", cleanTitle);
        expectOpenUntil = 0;
        attempts = MAX_ATTEMPTS;
        containerId = id;
        expectContentUntil = System.currentTimeMillis() + CONTENT_WINDOW_MS;
        return true;
    }

    public static boolean onContainerContent(int id, List<ItemStack> items) {
        if (containerId == -1 || id != containerId) return false;
        parse(items);
        closeHidden(Minecraft.getInstance());
        return true;
    }

    public static boolean shouldMuteSounds() {
        return System.currentTimeMillis() < muteSoundsUntil;
    }

    public static boolean isHiddenContainer(int id) {
        if (containerId != -1 && id == containerId) return true;
        return closedId != -1 && id == closedId && System.currentTimeMillis() < closedUntil;
    }

    public static boolean isBusy() {
        return expectOpenUntil != 0 || containerId != -1;
    }

    public static void reset() {
        members.clear();
        lastLevel = null;
        pendingAt = -1;
        urgent = false;
        attempts = 0;
        expectOpenUntil = 0;
        containerId = -1;
        muteSoundsUntil = 0;
        closedId = -1;
        closedUntil = 0;
        SSUIndicator.setCoopMembers(List.of());
    }

    private static void schedule(long at) {
        if (pendingAt < 0 || at < pendingAt) pendingAt = at;
    }

    private static void request(Minecraft client, long now) {
        pendingAt = -1;
        urgent = false;
        attempts++;
        lastRequest = now;
        expectOpenUntil = now + OPEN_WINDOW_MS;
        muteSoundsUntil = now + OPEN_WINDOW_MS + CONTENT_WINDOW_MS;
        if (client.getConnection() == null) return;
        LOGGER.info("Requesting coop menu (attempt {}/{})", attempts, MAX_ATTEMPTS);
        client.getConnection().sendCommand("coopmanage");
    }

    private static void closeHidden(Minecraft client) {
        if (containerId == -1) return;
        if (client.getConnection() != null) client.getConnection().send(new ServerboundContainerClosePacket(containerId));
        closedId = containerId;
        closedUntil = System.currentTimeMillis() + CLOSE_ECHO_MS;
        containerId = -1;
        muteSoundsUntil = System.currentTimeMillis() + SOUND_GRACE_MS;
    }

    private static void parse(List<ItemStack> items) {
        String self = Minecraft.getInstance().getUser().getName();
        Set<String> found = new LinkedHashSet<>();

        for (ItemStack stack : items) {
            if (stack.isEmpty() || !stack.is(Items.PLAYER_HEAD)) continue;
            String name = TextUtils.clean(stack.getHoverName());
            boolean status = hasStatusLine(stack);
            Matcher m = MEMBER.matcher(name);
            boolean matched = m.matches();
            LOGGER.info("Coop head '{}' status={} nameMatch={}", name, status, matched);
            if (!status || !matched) continue;
            String member = m.group(1);
            if (!member.equalsIgnoreCase(self)) found.add(member);
        }

        members.clear();
        members.addAll(found);
        SSUIndicator.setCoopMembers(members);
        LOGGER.info("Coop members: {}", members);
    }

    private static boolean hasStatusLine(ItemStack stack) {
        ItemLore lore = stack.get(DataComponents.LORE);
        if (lore == null) return false;
        for (Component line : lore.lines()) {
            if (TextUtils.clean(line).startsWith("Status:")) return true;
        }
        return false;
    }
}