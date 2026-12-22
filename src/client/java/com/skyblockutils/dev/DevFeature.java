package com.skyblockutils.dev;

import com.skyblockutils.ModFunctions;
import com.skyblockutils.config.ModConfig;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public enum DevFeature {
    LOG_HUD("Log HUD", () -> ModConfig.INSTANCE.devLogHud, value -> ModConfig.INSTANCE.devLogHud = value),
    LOG_MESSAGES("Message logging", () -> ModConfig.INSTANCE.devLogMessages, value -> ModConfig.INSTANCE.devLogMessages = value),
    PERF_METER("Performance meter", () -> ModConfig.INSTANCE.devPerfMeter, value -> ModConfig.INSTANCE.devPerfMeter = value);

    public final String label;
    private final BooleanSupplier getter;
    private final Consumer<Boolean> setter;

    DevFeature(String label, BooleanSupplier getter, Consumer<Boolean> setter) {
        this.label = label;
        this.getter = getter;
        this.setter = setter;
    }

    public boolean isEnabled() {
        return DevMode.isUnlocked() && getter.getAsBoolean();
    }

    public void toggle() {
        boolean enabled = !getter.getAsBoolean();
        setter.accept(enabled);
        ModConfig.save();
        ModFunctions.sendSystemMessage(enabled ? "§a" + label + " enabled" : "§c" + label + " disabled", false);
    }
}
