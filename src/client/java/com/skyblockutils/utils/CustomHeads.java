package com.skyblockutils.utils;

import com.google.common.collect.ImmutableMultimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

public final class CustomHeads {
    private CustomHeads() {
    }

    public static ResolvableProfile profileFromUrl(String url, String name) {
        String json = "{\"textures\":{\"SKIN\":{\"url\":\"" + url + "\"}}}";
        return profile(url, Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8)), name);
    }

    public static ResolvableProfile profileFromTexture(String value, String name) {
        return profile(value, value, name);
    }

    private static ResolvableProfile profile(String idSource, String value, String name) {
        PropertyMap properties = new PropertyMap(ImmutableMultimap.of("textures", new Property("textures", value)));
        UUID id = UUID.nameUUIDFromBytes(idSource.getBytes(StandardCharsets.UTF_8));
        return ResolvableProfile.createResolved(new GameProfile(id, name, properties));
    }

    public static ItemStack item(ResolvableProfile profile) {
        ItemStack stack = new ItemStack(Items.PLAYER_HEAD);
        stack.set(DataComponents.PROFILE, profile);
        return stack;
    }
}
