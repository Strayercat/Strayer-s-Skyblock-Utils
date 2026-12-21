package com.skyblockutils.compat.controller;

import com.skyblockutils.config.ModConfig;
import com.skyblockutils.utils.OnScreenNotification;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWGamepadState;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;

public final class ControllerDetector {
    private static final String CONTROLIFY = "controlify";
    private static final float STICK_DEADZONE = 0.5f;
    private static final float TRIGGER_THRESHOLD = -0.5f;
    private static final int POLL_INTERVAL = 5;

    private static boolean done = false;
    private static int ticks = 0;

    private ControllerDetector() {
    }

    public static void tick() {
        if (done || !ModConfig.INSTANCE.controllerDetectNotice) return;
        if (FabricLoader.getInstance().isModLoaded(CONTROLIFY)) {
            done = true;
            return;
        }
        if (++ticks % POLL_INTERVAL != 0 || !controllerUsed()) return;

        done = true;
        OnScreenNotification.builder()
                .title("Controller Detected")
                .subtitle("Use Controlify for full controller support")
                .tickTime(140)
                .withSound(true)
                .metadata(OnScreenNotification.CONTROLLER_NOTICE)
                .send();
    }

    private static boolean controllerUsed() {
        for (int jid = GLFW.GLFW_JOYSTICK_1; jid <= GLFW.GLFW_JOYSTICK_LAST; jid++) {
            if (!GLFW.glfwJoystickPresent(jid)) continue;
            if (GLFW.glfwJoystickIsGamepad(jid) ? gamepadUsed(jid) : joystickUsed(jid)) return true;
        }
        return false;
    }

    private static boolean gamepadUsed(int jid) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            GLFWGamepadState state = GLFWGamepadState.calloc(stack);
            if (!GLFW.glfwGetGamepadState(jid, state)) return false;

            ByteBuffer buttons = state.buttons();
            for (int i = 0; i < buttons.limit(); i++) if (buttons.get(i) == GLFW.GLFW_PRESS) return true;

            FloatBuffer axes = state.axes();
            for (int i = GLFW.GLFW_GAMEPAD_AXIS_LEFT_X; i <= GLFW.GLFW_GAMEPAD_AXIS_RIGHT_Y && i < axes.limit(); i++)
                if (Math.abs(axes.get(i)) > STICK_DEADZONE) return true;
            return triggerPressed(axes, GLFW.GLFW_GAMEPAD_AXIS_LEFT_TRIGGER) || triggerPressed(axes, GLFW.GLFW_GAMEPAD_AXIS_RIGHT_TRIGGER);
        }
    }

    private static boolean triggerPressed(FloatBuffer axes, int index) {
        return index < axes.limit() && axes.get(index) > TRIGGER_THRESHOLD;
    }

    private static boolean joystickUsed(int jid) {
        ByteBuffer buttons = GLFW.glfwGetJoystickButtons(jid);
        if (buttons != null) for (int i = 0; i < buttons.limit(); i++) if (buttons.get(i) == GLFW.GLFW_PRESS) return true;
        FloatBuffer axes = GLFW.glfwGetJoystickAxes(jid);
        if (axes != null) for (int i = 0; i < axes.limit(); i++) if (Math.abs(axes.get(i)) > STICK_DEADZONE) return true;
        return false;
    }
}
