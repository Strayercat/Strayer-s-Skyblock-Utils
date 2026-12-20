package com.skyblockutils.compat.controlify;

import com.skyblockutils.compat.controller.ControllerScreen;
import dev.isxander.controlify.api.gui.keyboard.InputTarget;
import dev.isxander.controlify.api.gui.keyboard.KeyboardLayouts;
import dev.isxander.controlify.api.screenop.ElementBehaviour;
import dev.isxander.controlify.api.screenop.ElementKeyboardBehaviour;
import dev.isxander.controlify.api.screenop.ScreenContext;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

record TextInputBehaviour(ControllerScreen screen) implements ElementBehaviour {

    @Override
    public @NotNull Optional<ElementKeyboardBehaviour> keyboardBehaviour(@NotNull ScreenContext<?> context) {
        ControllerScreen.TextInput input = screen.controllerTextInput();
        if (input == null) return Optional.empty();
        return Optional.of(new ElementKeyboardBehaviour.Handled(KeyboardLayouts.FULL, new InputTarget() {
            @Override
            public boolean supportsCharInput() {
                return true;
            }

            @Override
            public boolean acceptChar(char ch, int modifiers) {
                input.typeChar(ch, modifiers);
                return true;
            }

            @Override
            public boolean supportsKeyCodeInput() {
                return true;
            }

            @Override
            public boolean acceptKeyCode(int keycode, int scancode, int modifiers) {
                input.pressKey(keycode, scancode, modifiers);
                return true;
            }
        }, (width, height) -> {
            int keyboardWidth = (int) (width * 0.8f);
            int keyboardHeight = (int) (height * 0.4f);
            return new ScreenRectangle((width - keyboardWidth) / 2, height - keyboardHeight - 4, keyboardWidth, keyboardHeight);
        }));
    }
}
