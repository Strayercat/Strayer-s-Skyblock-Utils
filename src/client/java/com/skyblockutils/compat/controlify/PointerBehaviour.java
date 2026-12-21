package com.skyblockutils.compat.controlify;

import com.skyblockutils.compat.controller.ControllerScreen;
import com.skyblockutils.compat.controller.ControllerSupport;
import com.skyblockutils.features.inventory.InventoryButtons;
import com.skyblockutils.features.warp.WarpBar;
import com.skyblockutils.mixin.client.MouseHandlerInvoker;
import com.skyblockutils.utils.OnScreenNotification;
import dev.isxander.controlify.api.action.Action;
import dev.isxander.controlify.api.action.ActionAccessor;
import dev.isxander.controlify.api.controller.Controller;
import dev.isxander.controlify.api.screenop.ScreenBehaviour;
import dev.isxander.controlify.api.screenop.ScreenContext;
import dev.isxander.controlify.api.screenop.SnapPoint;
import dev.isxander.controlify.api.screenop.VirtualMouseMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonInfo;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;

final class PointerBehaviour implements ScreenBehaviour {
    private static final double SCROLL_SPEED = 0.45;
    private static Screen enabledScreen;

    private final ScreenContext<? extends @NotNull Screen> context;
    private final Minecraft minecraft = Minecraft.getInstance();
    private boolean leftDown;
    private boolean rightDown;
    private double scrollCarry;
    private boolean pendingSnap;

    PointerBehaviour(ScreenContext<? extends @NotNull Screen> context) {
        this.context = context;
        if (context.screen() instanceof ControllerScreen) context.virtualMouse().setMode(VirtualMouseMode.CURSOR_ONLY);
    }

    private Screen screen() {
        return context.screen();
    }

    private boolean current() {
        return minecraft.gui.screen() == screen();
    }

    static boolean enabledOn(Screen screen) {
        return screen != null && screen == enabledScreen;
    }

    private void syncEnabled() {
        if (!current()) return;
        enabledScreen = context.isVirtualMouseEnabled() ? screen() : null;
    }

    private boolean pointing() {
        return current() && context.isVirtualMouseEnabled() && SsuControlify.pointerActive(screen());
    }

    @Override
    public void handleInteraction(@NotNull Controller controller, @NotNull Runnable next) {
        syncEnabled();
        if (!pointing()) {
            release();
            next.run();
            return;
        }

        Action click = action(SsuControlify.CLICK, controller);
        if (click != null) {
            if (click.pulse().consumeAllPulses()) {
                if (leftDown) button(GLFW.GLFW_MOUSE_BUTTON_LEFT, GLFW.GLFW_RELEASE);
                leftDown = true;
                button(GLFW.GLFW_MOUSE_BUTTON_LEFT, GLFW.GLFW_PRESS);
                openKeyboard(controller);
            } else if (leftDown && !click.latch().isLatchActive()) {
                leftDown = false;
                button(GLFW.GLFW_MOUSE_BUTTON_LEFT, GLFW.GLFW_RELEASE);
            }
        }

        if (!current()) {
            next.run();
            return;
        }

        if (SsuControlify.pulsed(SsuControlify.KEYBOARD, controller) && screen() instanceof ControllerScreen target) {
            ControllerScreen.TextInput input = target.controllerTextInput();
            if (input != null) {
                input.keyboardOpening(true);
                context.tryOpenKeyboard(controller, screen());
                if (current()) input.keyboardOpening(false);
                next.run();
                return;
            }
        }

        Action right = action(SsuControlify.RIGHT_CLICK, controller);
        if (right != null) {
            if (right.pulse().consumeAllPulses()) {
                if (screen() instanceof ControllerScreen target && target.controllerBack(SsuControlify.guiX(minecraft), SsuControlify.guiY(minecraft))) {
                    context.playClickSound();
                } else {
                    if (rightDown) button(GLFW.GLFW_MOUSE_BUTTON_RIGHT, GLFW.GLFW_RELEASE);
                    rightDown = true;
                    button(GLFW.GLFW_MOUSE_BUTTON_RIGHT, GLFW.GLFW_PRESS);
                }
            } else if (rightDown && !right.latch().isLatchActive()) {
                rightDown = false;
                button(GLFW.GLFW_MOUSE_BUTTON_RIGHT, GLFW.GLFW_RELEASE);
            }
        }
        next.run();
    }

    @Override
    public void update(float delta, @NotNull Runnable next) {
        syncEnabled();
        if (pendingSnap && current() && context.isVirtualMouseEnabled()) {
            pendingSnap = false;
            context.virtualMouse().snapInDirection(ScreenDirection.RIGHT);
        }
        if (pointing()) {
            Controller controller = SsuControlify.controller();
            if (controller != null) {
                double value = SsuControlify.continuous(controller, SsuControlify.SCROLL_UP) - SsuControlify.continuous(controller, SsuControlify.SCROLL_DOWN);
                double amount = Math.signum(value) * value * value * delta * SCROLL_SPEED;
                if (amount != 0) scroll(amount);
            }
        } else {
            scrollCarry = 0;
        }
        next.run();
    }

    @Override
    public void collectSnapPoints(@NotNull Consumer<SnapPoint> output, @NotNull Runnable next) {
        ControllerScreen.SnapSink sink = (x, y, range) -> output.accept(new SnapPoint(x, y, range));
        if (screen() instanceof ControllerScreen target) target.controllerSnapPoints(sink);
        else {
            if (screen() instanceof InventoryScreen && InventoryButtons.active()) InventoryButtons.snapPoints(sink);
            if (screen() instanceof AbstractContainerScreen<?> && WarpBar.active()) WarpBar.snapPoints(sink);
            OnScreenNotification.snapPoints(sink);
        }
        next.run();
    }

    @Override
    public void onScreenActiveChanged(boolean active) {
        if (active) pendingSnap = screen() instanceof ControllerScreen target && target.controllerSnapOnOpen();
        else release();
    }

    private void scroll(double amount) {
        double x = SsuControlify.guiX(minecraft);
        double y = SsuControlify.guiY(minecraft);
        if (screen() instanceof ControllerScreen target && target.controllerScroll(x, y, amount)) {
            scrollCarry = 0;
            return;
        }
        scrollCarry += amount;
        int steps = (int) scrollCarry;
        if (steps == 0) return;
        scrollCarry -= steps;
        ((MouseHandlerInvoker) minecraft.mouseHandler).ssu$onScroll(minecraft.getWindow().handle(), 0, steps);
    }

    private void openKeyboard(Controller controller) {
        if (!current()) return;
        GuiEventListener focused = screen().getFocused();
        if (focused instanceof EditBox) context.tryOpenKeyboard(controller, focused);
    }

    private void release() {
        boolean left = leftDown;
        boolean right = rightDown;
        leftDown = false;
        rightDown = false;
        if (left) button(GLFW.GLFW_MOUSE_BUTTON_LEFT, GLFW.GLFW_RELEASE);
        if (right) button(GLFW.GLFW_MOUSE_BUTTON_RIGHT, GLFW.GLFW_RELEASE);
    }

    private void button(int button, int action) {
        int modifiers = (ControllerSupport.shiftDown() ? GLFW.GLFW_MOD_SHIFT : 0) | (ControllerSupport.ctrlDown() ? GLFW.GLFW_MOD_CONTROL : 0);
        ((MouseHandlerInvoker) minecraft.mouseHandler).ssu$onButton(minecraft.getWindow().handle(), new MouseButtonInfo(button, modifiers), action);
    }

    private static Action action(ActionAccessor accessor, Controller controller) {
        return accessor == null ? null : accessor.onOrNull(controller);
    }
}
