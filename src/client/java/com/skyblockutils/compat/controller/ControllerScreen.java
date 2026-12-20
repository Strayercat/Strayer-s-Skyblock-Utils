package com.skyblockutils.compat.controller;

public interface ControllerScreen {
    @FunctionalInterface
    interface SnapSink {
        void accept(int x, int y, int range);
    }

    interface TextInput {
        void typeChar(char character, int modifiers);

        void pressKey(int key, int scancode, int modifiers);

        default void keyboardOpening(boolean opening) {
        }
    }

    default boolean controllerScroll(double x, double y, double amount) {
        return false;
    }

    default boolean controllerBack(double x, double y) {
        return false;
    }

    default void controllerSnapPoints(SnapSink sink) {
    }

    default boolean controllerSnapOnOpen() {
        return false;
    }

    default TextInput controllerTextInput() {
        return null;
    }
}
