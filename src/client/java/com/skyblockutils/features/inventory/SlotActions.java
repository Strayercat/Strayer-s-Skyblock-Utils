package com.skyblockutils.features.inventory;

import com.skyblockutils.StrayersSkyblockUtilsClient;
import com.skyblockutils.features.cofl.CoflLookup;
import com.skyblockutils.features.hud.RecipeHud;
import com.skyblockutils.features.wiki.WikiLookup;
import com.skyblockutils.utils.ClipboardUtils;
import com.skyblockutils.utils.OnScreenNotification;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

public final class SlotActions {
    private SlotActions() {
    }

    private static boolean doesNotHaveItem(Slot slot) {
        return slot == null || !slot.hasItem();
    }

    public static boolean copyIcon(Slot slot) {
        if (doesNotHaveItem(slot)) return false;
        ClipboardUtils.copyTextToClipboard(ButtonIcons.specOf(slot.getItem()));
        OnScreenNotification.builder()
                .title("Icon Copied")
                .subtitle("Paste it in the button editor's icon picker")
                .tickTime(60)
                .send();
        return true;
    }

    public static boolean wiki(AbstractContainerScreen<?> screen, Slot slot) {
        if (!StrayersSkyblockUtilsClient.isInSkyblock || doesNotHaveItem(slot)) return false;
        WikiLookup.open(slot.getItem(), screen);
        return true;
    }

    public static boolean cofl(AbstractContainerScreen<?> screen, Slot slot) {
        if (!StrayersSkyblockUtilsClient.isInSkyblock || doesNotHaveItem(slot)) return false;
        CoflLookup.open(slot.getItem(), screen);
        return true;
    }

    public static boolean pinRecipe(AbstractContainerScreen<?> screen, Slot slot) {
        if (!StrayersSkyblockUtilsClient.isInSkyblock) return false;
        return RecipeHud.handleKey(screen, slot);
    }
}
