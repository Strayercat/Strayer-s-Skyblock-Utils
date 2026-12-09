package com.skyblockutils.features;

import com.skyblockutils.utils.WaypointRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class CustomWaypoints {
    public record Entry(String id, WaypointRenderer.Waypoint waypoint) {}

    private static final List<Entry> WAYPOINTS = new ArrayList<>();
    private static ClientLevel level;

    public static String add(WaypointRenderer.Waypoint waypoint) {
        checkLevel();
        WAYPOINTS.removeIf(e -> e.waypoint().pos().equals(waypoint.pos()));
        String id = uniqueId(waypoint.label());
        WAYPOINTS.add(new Entry(id, waypoint));
        return id;
    }

    public static Entry remove(String id) {
        checkLevel();
        for (int i = 0; i < WAYPOINTS.size(); i++) {
            if (WAYPOINTS.get(i).id().equalsIgnoreCase(id)) return WAYPOINTS.remove(i);
        }
        return null;
    }

    public static Entry removeNearest(Vec3 from) {
        checkLevel();
        Entry nearest = null;
        double best = Double.MAX_VALUE;
        for (Entry entry : WAYPOINTS) {
            double distance = Vec3.atCenterOf(entry.waypoint().pos()).distanceToSqr(from);
            if (distance < best) {
                best = distance;
                nearest = entry;
            }
        }
        if (nearest != null) WAYPOINTS.remove(nearest);
        return nearest;
    }

    public static List<String> ids() {
        checkLevel();
        return WAYPOINTS.stream().map(Entry::id).toList();
    }

    public static int clear() {
        int count = WAYPOINTS.size();
        WAYPOINTS.clear();
        return count;
    }

    public static void onWorldRender(LevelRenderContext context) {
        checkLevel();
        for (Entry entry : WAYPOINTS) WaypointRenderer.render(context, entry.waypoint(), -1);
    }

    private static void checkLevel() {
        ClientLevel current = Minecraft.getInstance().level;
        if (current == level) return;
        level = current;
        WAYPOINTS.clear();
    }

    private static String uniqueId(String name) {
        if (exists(name)) return name;
        for (int n = 2; ; n++) {
            String candidate = name + "[" + n + "]";
            if (exists(candidate)) return candidate;
        }
    }

    private static boolean exists(String id) {
        return WAYPOINTS.stream().noneMatch(e -> e.id().equalsIgnoreCase(id));
    }
}