package com.skyblockutils.dev;

import com.skyblockutils.StrayersSkyblockUtilsClient;
import com.skyblockutils.config.ConfigPaths;
import com.skyblockutils.features.chat.ChatFilter;
import com.skyblockutils.features.chat.SeparatedChat;
import com.skyblockutils.utils.SideBarUtils;
import com.skyblockutils.utils.TextUtils;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

public final class MessageLogger {
    private static final Logger LOGGER = LoggerFactory.getLogger("SSU Messages");
    private static final String NOTE_SEPARATOR = " // ";
    private static final Pattern NUMBER = Pattern.compile("\\d[\\d,.]*");

    private static Set<String> saved = null;

    private MessageLogger() {
    }

    public static void toggle() {
        saved = null;
        DevFeature.LOG_MESSAGES.toggle();
    }

    public static void handleMessage(Component message, boolean overlay) {
        if (overlay || !StrayersSkyblockUtilsClient.isInSkyblock || !DevFeature.LOG_MESSAGES.isEnabled()) return;
        String clean = TextUtils.clean(message);
        if (clean.isEmpty() || SeparatedChat.isUserMessage(clean) || ChatFilter.matchesAnyFilter(clean)) return;
        save(clean.replace("\n", "\\n"));
    }

    private static void save(String line) {
        try {
            if (saved == null) saved = readSaved();
            if (!saved.add(key(line))) return;
            String location = SideBarUtils.location;
            String note = location == null || location.isBlank() ? "" : NOTE_SEPARATOR + location;
            Files.writeString(ConfigPaths.UNMATCHED_MESSAGES, line + note + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            LOGGER.info("New message: {}", line);
        } catch (IOException e) {
            LOGGER.warn("Couldn't save a message", e);
        }
    }

    private static Set<String> readSaved() throws IOException {
        Set<String> keys = new HashSet<>();
        if (!Files.exists(ConfigPaths.UNMATCHED_MESSAGES)) return keys;
        for (String line : Files.readAllLines(ConfigPaths.UNMATCHED_MESSAGES)) {
            int note = line.lastIndexOf(NOTE_SEPARATOR);
            keys.add(key(note == -1 ? line : line.substring(0, note)));
        }
        return keys;
    }

    // Messages that only differ by their numbers count as the same message
    private static String key(String line) {
        return NUMBER.matcher(line).replaceAll("#");
    }
}
