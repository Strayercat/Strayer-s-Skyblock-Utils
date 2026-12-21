package com.skyblockutils.compat.controller;

import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class ControllerSupport {
    public enum Glyph {
        CLICK, RIGHT_CLICK, SHIFT, CTRL, SCROLL, MOVE, SNAP,
        NOTIFICATIONS, MENU_CONFIRM, MENU_BACK, MENU_PREVIOUS, MENU_NEXT,
        WIKI, COFL, PIN_RECIPE, COPY_ICON, KEYBOARD
    }

    public enum Rumble {NOTIFICATION, PARTY_INVITE, CARRY_DONE, PUSH_TO_TALK}

    public interface Bridge {
        boolean active();

        boolean shiftHeld();

        boolean ctrlHeld();

        Component glyph(Glyph glyph);

        void rumble(Rumble rumble);

        float tooltipStick();
    }

    private static Bridge bridge;

    private ControllerSupport() {
    }

    public static void install(Bridge value) {
        bridge = value;
    }

    public static boolean active() {
        return bridge != null && bridge.active();
    }


    public static float tooltipStick() {
        return active() ? bridge.tooltipStick() : 0f;
    }

    public static boolean shiftDown() {
        return Minecraft.getInstance().hasShiftDown() || bridge != null && bridge.shiftHeld();
    }

    public static boolean ctrlDown() {
        return Minecraft.getInstance().hasControlDown() || bridge != null && bridge.ctrlHeld();
    }

    public static Component glyph(Glyph glyph) {
        return bridge == null ? Component.literal("[" + glyph.name() + "]") : bridge.glyph(glyph);
    }

    public static void rumble(Rumble rumble) {
        if (bridge != null) bridge.rumble(rumble);
    }

    public static boolean hintUnavailable(KeyMapping key) {
        return !active() && key.isUnbound();
    }

    public static Component keyHint(KeyMapping key, Glyph glyph) {
        if (active()) return glyph(glyph);
        return key.getTranslatedKeyMessage().copy().withStyle(ChatFormatting.YELLOW);
    }

    public static MutableComponent line(Object... parts) {
        MutableComponent line = Component.empty();
        for (Object part : parts) {
            if (part instanceof Glyph glyph) line.append(glyph(glyph));
            else if (part instanceof Component component) line.append(component);
            else line.append(String.valueOf(part));
        }
        return line;
    }
}
