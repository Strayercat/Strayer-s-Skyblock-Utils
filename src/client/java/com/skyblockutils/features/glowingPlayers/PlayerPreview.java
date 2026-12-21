package com.skyblockutils.features.glowingPlayers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.component.ResolvableProfile;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

public final class PlayerPreview {
    private static final float HEIGHT = 1.8f;
    private static final float OFFSET_Y = 0.0625f;
    private static final long SPIN_MS = 12_000;
    private static final Map<String, ResolvableProfile> PROFILES = new HashMap<>();
    private static final Map<EntityRenderState, Integer> GLOW = Collections.synchronizedMap(new WeakHashMap<>());

    private PlayerPreview() {
    }

    public static PlayerSkin skin(GlowingPlayers.GlowingPlayer player) {
        return player.uuid != null ? skin(PROFILES.computeIfAbsent(player.uuid.toString(), _ -> ResolvableProfile.createUnresolved(player.uuid)))
                : skin(player.username);
    }

    public static PlayerSkin skin(String username) {
        if (username == null || username.length() < 3) return DefaultPlayerSkin.getDefaultSkin();
        return skin(PROFILES.computeIfAbsent(username.toLowerCase(), _ -> ResolvableProfile.createUnresolved(username)));
    }

    private static PlayerSkin skin(ResolvableProfile profile) {
        return Minecraft.getInstance().playerSkinRenderCache().getOrDefault(profile).playerSkin();
    }

    public static Integer glow(EntityRenderState state) {
        return GLOW.get(state);
    }

    public static void face(GuiGraphicsExtractor graphics, PlayerSkin skin, int x, int y, int size) {
        PlayerFaceExtractor.extractRenderState(graphics, skin.body().texturePath(), x, y, size, true, false, -1);
    }

    public static void model(GuiGraphicsExtractor graphics, Font font, PlayerSkin skin, String name, int glow,
                             int x0, int y0, int x1, int y1) {
        int labelSpace = 14;
        int top = y0 + labelSpace;
        int size = Math.max(10, Math.min(60, (y1 - top) / 2));
        float spin = (System.currentTimeMillis() % SPIN_MS) / (float) SPIN_MS * 360f;

        AvatarRenderState state = new AvatarRenderState();
        state.entityType = EntityTypes.PLAYER;
        state.skin = skin;
        state.boundingBoxWidth = 0.6f;
        state.boundingBoxHeight = HEIGHT;
        state.eyeHeight = 1.62f;
        state.scale = 1f;
        state.bodyRot = 180f + spin;
        state.yRot = 0f;
        state.xRot = 0f;
        state.ageInTicks = (System.currentTimeMillis() % 1_000_000L) / 50f;
        GLOW.put(state, glow & 0xFFFFFF);

        graphics.entity(state, size, new Vector3f(0f, HEIGHT / 2f + OFFSET_Y, 0f), new Quaternionf().rotateZ((float) Math.PI),
                new Quaternionf(), x0, top, x1, y1);

        int centerX = (x0 + x1) / 2;
        int centerY = (top + y1) / 2;
        int headTop = Math.round(centerY - (HEIGHT - HEIGHT / 2f - OFFSET_Y) * size);
        int width = font.width(name);
        int labelY = Math.max(y0 + 2, headTop - 16);
        graphics.fill(centerX - width / 2 - 2, labelY - 1, centerX + (width + 1) / 2 + 1, labelY + 9, 0x40000000);
        graphics.text(font, Component.literal(name), centerX - width / 2, labelY, 0xFFFFFFFF, false);
    }
}
