package com.skyblockutils.features.chat;

import com.skyblockutils.ModFunctions;
import com.skyblockutils.StrayersSkyblockUtilsClient;
import com.skyblockutils.config.ModConfig;
import com.skyblockutils.utils.SideBarUtils;
import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.regex.Pattern;

public class ChatFilter {
    private static final List<ChatFilterDefinitions.FilterEntry> ALL_FILTERS = ChatFilterDefinitions.getAllEntries();

    private static final Pattern USER_SENT_MESSAGE_PATTERN = Pattern.compile("^\\[\\d{1,4}] (?:[^\\w\\s\\[]+ )?(?:\\[[^]]+] )*\\w{3,16}(?: \\[[^]]+])?: .+$");

    // Ignores which filters are enabled and where they apply
    public static boolean matchesAnyFilter(String message) {
        for (ChatFilterDefinitions.FilterEntry filter : ALL_FILTERS) {
            if (filter.pattern.matcher(message).matches()) return true;
        }
        return false;
    }

    public static boolean filterMessages(String message) {

        if (!ModConfig.INSTANCE.chatFiltersEnabled) {
            return false;
        }

        if (!StrayersSkyblockUtilsClient.isInSkyblock) {
            return false;
        }

        if (USER_SENT_MESSAGE_PATTERN.matcher(message).find() || message.startsWith("Officer >") || message.startsWith("Guild >") || message.startsWith("Party >") || message.startsWith("Co-op >")) {
            return false;
        }

        for (ChatFilterDefinitions.FilterEntry filter : ALL_FILTERS) {
            if (ModConfig.INSTANCE.getChatFilter(filter.configKey)) {
                if (filter.requiredLocation != null) {
                    if (filter.requiredLocation.equals("The Catacombs")) {
                        Minecraft client = Minecraft.getInstance();
                        if (!ModFunctions.isInDungeons(client)) {
                            continue;
                        }
                    } else {
                        String location = SideBarUtils.location;
                        if (location == null || !location.contains(filter.requiredLocation)) {
                            continue;
                        }
                    }
                }

                if (filter.pattern.matcher(message).matches()) {
                    return true;
                }
            }
        }

        return false;
    }
}