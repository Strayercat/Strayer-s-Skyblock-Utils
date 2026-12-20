package com.skyblockutils;

import com.mojang.blaze3d.platform.InputConstants;
import com.skyblockutils.utils.SSU;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class ModKeyBindings {
    public static final KeyMapping.Category SSU_CATEGORY = KeyMapping.Category.register(SSU.id("keybinds"));

    public static final KeyMapping CORLEONE_TIMER_KEY = new KeyMapping(
            "key.ssu.corlTimer",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_T,
            SSU_CATEGORY);

    public static final KeyMapping HUD_KEY = new KeyMapping(
            "key.ssu.hud",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Z,
            SSU_CATEGORY);

    public static final KeyMapping PRINT_COORDINATES_KEY = new KeyMapping(
            "key.ssu.sendCoordinates",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_HOME,
            SSU_CATEGORY);

    public static final KeyMapping CHAT_PEEK_KEY = new KeyMapping(
            "key.ssu.chatPeek",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_ALT,
            SSU_CATEGORY);

    public static final KeyMapping ZOOM_KEY = new KeyMapping(
            "key.ssu.zoom",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            SSU_CATEGORY);

    public static final KeyMapping PUFF_TIMER_KEY = new KeyMapping("key.ssu.puffTimer",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Y,
            SSU_CATEGORY);

    public static final KeyMapping SYSTEM_CHAT_HISTORY_KEY = new KeyMapping(
            "key.ssu.systemChatHistory",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            SSU_CATEGORY);

    public static final KeyMapping VOICE_PTT_KEY = new KeyMapping(
            "key.ssu.voicePushToTalk",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            SSU_CATEGORY);

    public static final KeyMapping VOICE_MUTE_KEY = new KeyMapping(
            "key.ssu.voiceMute",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_M,
            SSU_CATEGORY);

    public static final KeyMapping VOICE_DEAFEN_KEY = new KeyMapping(
            "key.ssu.voiceDeafen",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN,
            SSU_CATEGORY);

    public static final KeyMapping COPY_SYSTEM_MESSAGE_KEY = new KeyMapping(
            "key.ssu.copySystemMessage",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_MOUSE_BUTTON_MIDDLE,
            SSU_CATEGORY);

    public static final KeyMapping WIKI_KEY = new KeyMapping(
            "key.ssu.openWiki",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_U,
            SSU_CATEGORY);

    public static final KeyMapping COFL_KEY = new KeyMapping(
            "key.ssu.openCofl",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_I,
            SSU_CATEGORY);

    public static final KeyMapping RECIPE_KEY = new KeyMapping(
            "key.ssu.pinRecipe",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            SSU_CATEGORY);

    public static final KeyMapping COPY_ICON_KEY = new KeyMapping(
            "key.ssu.copyIcon",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN,
            SSU_CATEGORY);

    public static final KeyMapping NOTIFICATIONS_KEY = new KeyMapping(
            "key.ssu.notifications",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN,
            SSU_CATEGORY);

    public static void init() {
        KeyMappingHelper.registerKeyMapping(CORLEONE_TIMER_KEY);
        KeyMappingHelper.registerKeyMapping(HUD_KEY);
        KeyMappingHelper.registerKeyMapping(PRINT_COORDINATES_KEY);
        KeyMappingHelper.registerKeyMapping(CHAT_PEEK_KEY);
        KeyMappingHelper.registerKeyMapping(ZOOM_KEY);
        KeyMappingHelper.registerKeyMapping(PUFF_TIMER_KEY);
        KeyMappingHelper.registerKeyMapping(SYSTEM_CHAT_HISTORY_KEY);
        KeyMappingHelper.registerKeyMapping(VOICE_PTT_KEY);
        KeyMappingHelper.registerKeyMapping(VOICE_MUTE_KEY);
        KeyMappingHelper.registerKeyMapping(VOICE_DEAFEN_KEY);
        KeyMappingHelper.registerKeyMapping(COPY_SYSTEM_MESSAGE_KEY);
        KeyMappingHelper.registerKeyMapping(WIKI_KEY);
        KeyMappingHelper.registerKeyMapping(COFL_KEY);
        KeyMappingHelper.registerKeyMapping(RECIPE_KEY);
        KeyMappingHelper.registerKeyMapping(COPY_ICON_KEY);
        KeyMappingHelper.registerKeyMapping(NOTIFICATIONS_KEY);
    }
}