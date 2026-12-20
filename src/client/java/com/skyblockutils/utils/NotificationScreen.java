package com.skyblockutils.utils;

import com.skyblockutils.compat.controller.ControllerScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

public class NotificationScreen extends net.minecraft.client.gui.screens.Screen implements ControllerScreen {
    private static final int HINT_COLOR = 0xB0FFFFFF;

    public NotificationScreen() {
        super(Component.literal("Notifications"));
    }

    public static void open() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui.screen() != null || OnScreenNotification.doesNotHaveNotifications()) return;
        minecraft.setScreenAndShow(new NotificationScreen());
    }

    @Override
    public void tick() {
        super.tick();
        if (OnScreenNotification.doesNotHaveNotifications()) onClose();
    }

    @Override
    public void extractBackground(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.fill(0, 0, this.width, this.height, 0x30000000);
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractRenderState(graphics, mouseX, mouseY, a);
        graphics.centeredText(this.font, "Click a notification, click anywhere else to go back", this.width / 2, 8, HINT_COLOR);
    }

    @Override
    public boolean mouseClicked(@NotNull MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        onClose();
        return true;
    }

    @Override
    public boolean controllerBack(double x, double y) {
        if (OnScreenNotification.menuOpen()) OnScreenNotification.closeMenu();
        else onClose();
        return true;
    }

    @Override
    public void controllerSnapPoints(SnapSink sink) {
        OnScreenNotification.snapPoints(sink);
    }

    @Override
    public boolean controllerSnapOnOpen() {
        return true;
    }

    @Override
    public void removed() {
        OnScreenNotification.closeMenu();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
