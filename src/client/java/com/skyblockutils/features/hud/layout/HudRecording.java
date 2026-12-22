package com.skyblockutils.features.hud.layout;

import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.jspecify.annotations.NullMarked;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@NullMarked
final class HudRecording extends GuiRenderState {
    private final List<Consumer<GuiRenderState>> steps = new ArrayList<>();

    void replay(GuiRenderState target) {
        for (Consumer<GuiRenderState> step : steps) step.accept(target);
    }

    @Override
    public void addItem(GuiItemRenderState state) {
        steps.add(target -> target.addItem(state));
    }

    @Override
    public void addText(GuiTextRenderState state) {
        steps.add(target -> target.addText(state));
    }

    @Override
    public void addPicturesInPictureState(PictureInPictureRenderState state) {
        steps.add(target -> target.addPicturesInPictureState(state));
    }

    @Override
    public void addGuiElement(GuiElementRenderState state) {
        steps.add(target -> target.addGuiElement(state));
    }

    @Override
    public void addBlitToCurrentLayer(BlitRenderState state) {
        steps.add(target -> target.addBlitToCurrentLayer(state));
    }
}
