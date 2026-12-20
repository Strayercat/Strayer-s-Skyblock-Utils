package com.skyblockutils.mixin.client;

import com.skyblockutils.ModKeyBindings;
import com.skyblockutils.features.inventory.HoveredSlot;
import com.skyblockutils.features.inventory.SlotActions;
import com.skyblockutils.features.inventory.InventoryButtons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SuppressWarnings({"ConstantValue", "ConstantConditions"})
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin implements HoveredSlot {
    @Shadow
    @Nullable
    protected Slot hoveredSlot;

    @Shadow
    protected int leftPos;

    @Shadow
    protected int topPos;

    @Inject(method = "extractContents", at = @At("TAIL"))
    private void ssu$inventoryButtons(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
        if (!InventoryButtons.active() || !((Object) this instanceof InventoryScreen)) return;
        InventoryButtons.extractPanel(graphics, Minecraft.getInstance().font, leftPos, topPos, mouseX, mouseY);
    }

    @Override
    public Slot ssu$hoveredSlot() {
        return hoveredSlot;
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void ssu$copyIcon(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (ModKeyBindings.COPY_ICON_KEY.matches(event) && SlotActions.copyIcon(hoveredSlot)) cir.setReturnValue(true);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void ssu$openWiki(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (ModKeyBindings.WIKI_KEY.matches(event) && SlotActions.wiki((AbstractContainerScreen<?>) (Object) this, hoveredSlot)) cir.setReturnValue(true);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void ssu$openCofl(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (ModKeyBindings.COFL_KEY.matches(event) && SlotActions.cofl((AbstractContainerScreen<?>) (Object) this, hoveredSlot)) cir.setReturnValue(true);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void ssu$pinRecipe(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (ModKeyBindings.RECIPE_KEY.matches(event) && SlotActions.pinRecipe((AbstractContainerScreen<?>) (Object) this, hoveredSlot)) cir.setReturnValue(true);
    }
}
