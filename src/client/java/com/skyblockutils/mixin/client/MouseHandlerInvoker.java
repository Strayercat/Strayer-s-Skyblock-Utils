package com.skyblockutils.mixin.client;

import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MouseHandler.class)
public interface MouseHandlerInvoker {
    @Invoker("onButton")
    void ssu$onButton(long handle, MouseButtonInfo info, int action);

    @Invoker("onScroll")
    void ssu$onScroll(long handle, double xOffset, double yOffset);
}
