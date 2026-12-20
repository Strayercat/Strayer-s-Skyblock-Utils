package com.skyblockutils.features.cofl;

import com.skyblockutils.compat.controller.ControllerSupport;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.skyblockutils.ModKeyBindings;
import com.skyblockutils.StrayersSkyblockUtilsClient;
import com.skyblockutils.config.ModConfig;
import com.skyblockutils.features.browser.InGameBrowser;
import com.skyblockutils.features.inventory.SkyblockItems;
import com.skyblockutils.features.wiki.WikiLookup;
import com.skyblockutils.utils.FuzzySearch;
import com.skyblockutils.utils.ModStyle;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class CoflLookup {
    private static final String HOME_URL = "https://sky.coflnet.com/";
    private static final String ITEM_URL = "https://sky.coflnet.com/item/";
    private static final Pattern TAG = Pattern.compile("^[A-Z0-9_:;\\-]+$");

    private CoflLookup() {
    }

    public static void register() {
        ItemTooltipCallback.EVENT.register((stack, _, _, lines) -> {
            if (!ModConfig.INSTANCE.coflTooltipHint || !StrayersSkyblockUtilsClient.isInSkyblock) return;
            if (ControllerSupport.hintUnavailable(ModKeyBindings.COFL_KEY) || tag(stack).isEmpty()) return;
            int main = ModStyle.getColor(ModConfig.INSTANCE.colorStyle, ModStyle.ColorType.MAIN);
            lines.add(Component.literal("[SSU] ").withColor(main)
                    .append(Component.literal("Press ").withStyle(ChatFormatting.GRAY))
                    .append(ControllerSupport.keyHint(ModKeyBindings.COFL_KEY, ControllerSupport.Glyph.COFL))
                    .append(Component.literal(" to open SkyCofl").withStyle(ChatFormatting.GRAY)));
        });
    }

    public static void tick(Minecraft client) {
        while (ModKeyBindings.COFL_KEY.consumeClick()) {
            if (client.player != null && client.gui.screen() == null) open(client.player.getMainHandItem(), null);
        }
    }

    public static void open(ItemStack stack, Screen parent) {
        String tag = tag(stack);
        InGameBrowser.open(tag.isEmpty() ? HOME_URL : itemUrl(tag), parent);
    }

    public static void openFromCommand(String item) {
        if (item == null || item.isBlank()) {
            InGameBrowser.openFromCommand(HOME_URL);
            return;
        }
        String tag = resolve(item.trim());
        InGameBrowser.openFromCommand(tag.isEmpty() ? HOME_URL : itemUrl(tag));
    }

    public static List<String> suggestItems(String query) {
        return WikiLookup.suggestItems(query);
    }

    public static String tag(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return "";

        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        String id = data == null ? "" : data.copyTag().getStringOr("id", "");
        if (id.isEmpty()) return byName(WikiLookup.query(stack));
        if (WikiLookup.isMenuButton(stack)) return "";

        CompoundTag tag = data.copyTag();
        return switch (id) {
            case "PET" -> petTag(tag);
            case "ENCHANTED_BOOK" -> bookTag(tag, id);
            case "RUNE", "UNIQUE_RUNE" -> runeTag(tag, id);
            default -> id;
        };
    }

    private static String itemUrl(String tag) {
        return ITEM_URL + URLEncoder.encode(tag, StandardCharsets.UTF_8);
    }

    private static String petTag(CompoundTag tag) {
        String raw = tag.getStringOr("petInfo", "");
        if (raw.isEmpty()) return "";
        try {
            JsonObject info = JsonParser.parseString(raw).getAsJsonObject();
            return info.has("type") ? "PET_" + info.get("type").getAsString().toUpperCase(Locale.ROOT) : "";
        } catch (Exception e) {
            return "";
        }
    }

    private static String bookTag(CompoundTag tag, String id) {
        CompoundTag enchants = tag.getCompound("enchantments").orElse(null);
        if (enchants == null || enchants.size() != 1) return id;
        String name = enchants.keySet().iterator().next();
        return "ENCHANTMENT_" + name.toUpperCase(Locale.ROOT) + "_" + enchants.getIntOr(name, 1);
    }

    private static String runeTag(CompoundTag tag, String id) {
        CompoundTag runes = tag.getCompound("runes").orElse(null);
        if (runes == null || runes.size() != 1) return id;
        return "RUNE_" + runes.keySet().iterator().next().toUpperCase(Locale.ROOT);
    }

    private static String resolve(String input) {
        String upper = input.toUpperCase(Locale.ROOT);
        if (TAG.matcher(upper).matches() && upper.contains("_")) return upper;
        String named = byName(input);
        if (!named.isEmpty()) return named;
        if (SkyblockItems.state() != SkyblockItems.State.READY) return upper.replace(' ', '_');
        List<SkyblockItems.SbItem> matches = FuzzySearch.searchAny(input, SkyblockItems.items(),
                i -> List.of(i.name(), i.id().toLowerCase(Locale.ROOT).replace('_', ' ')));
        return matches.isEmpty() ? upper.replace(' ', '_') : matches.getFirst().id();
    }

    private static String byName(String name) {
        if (name == null || name.isBlank()) return "";
        if (SkyblockItems.state() != SkyblockItems.State.READY) {
            SkyblockItems.ensureLoaded();
            return "";
        }
        for (SkyblockItems.SbItem item : SkyblockItems.items()) {
            if (item.name().equalsIgnoreCase(name)) return item.id();
        }
        return "";
    }
}
