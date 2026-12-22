package com.skyblockutils.features.tooltip;

import com.skyblockutils.compat.controller.ControllerSupport;
import com.skyblockutils.config.ModConfig;
import org.joml.Vector2i;
import org.joml.Vector2ic;

public final class TooltipScroll {
    private static final float WHEEL_STEP = 12f;
    private static final float STICK_SPEED = 300f;
    private static final long ACTIVE_WINDOW_NANOS = 150_000_000L;

    private static long targetSignature;
    private static float offsetX;
    private static float offsetY;
    private static long lastFrame;
    private static long lastTooltip;
    private static boolean suppressed;

    private TooltipScroll() {
    }

    public static void setSuppressed(boolean value) {
        suppressed = value;
    }

    public static boolean enabled() {
        return ModConfig.INSTANCE.tooltipScrolling;
    }

    public static float scale() {
        return Math.clamp(ModConfig.INSTANCE.tooltipScale, 25, 300) / 100f;
    }

    public static boolean scroll(double scrollX, double scrollY) {
        if (!enabled() || scrollX == 0 && scrollY == 0) return false;
        if (System.nanoTime() - lastTooltip > ACTIVE_WINDOW_NANOS) return false;
        if (suppressed) return false;
        double amount = scrollY != 0 ? scrollY : scrollX;
        if (ControllerSupport.shiftDown()) offsetX -= (float) amount * WHEEL_STEP;
        else offsetY -= (float) amount * WHEEL_STEP;
        return true;
    }

    public static Vector2ic apply(Vector2ic position, int width, int height) {
        long signature = ((long) width << 32) ^ (height & 0xFFFFFFFFL);
        if (signature != targetSignature) {
            targetSignature = signature;
            offsetX = 0;
            offsetY = 0;
        }
        long now = System.nanoTime();
        lastTooltip = now;
        float delta = lastFrame == 0 ? 0f : Math.min(0.05f, (now - lastFrame) / 1_000_000_000f);
        lastFrame = now;
        if (!enabled()) {
            offsetX = 0;
            offsetY = 0;
            return position;
        }
        float stick = ControllerSupport.tooltipStick();
        offsetX += Math.signum(stick) * stick * stick * STICK_SPEED * delta;
        if (offsetX == 0 && offsetY == 0) return position;
        return new Vector2i(position.x() + Math.round(offsetX), position.y() + Math.round(offsetY));
    }
}
