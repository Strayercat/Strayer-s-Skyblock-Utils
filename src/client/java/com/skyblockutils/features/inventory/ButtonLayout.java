package com.skyblockutils.features.inventory;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.skyblockutils.config.ConfigPaths;
import com.skyblockutils.features.hud.layout.HudLocations;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public final class ButtonLayout {
    public static final int ROWS = 3;
    public static final int COLUMNS = 4;
    public static final String EXPORT_PREFIX = "SSU-BUTTONS:";
    private static final int MAX_RECENT = 18;
    private static final String WIKI_ICON = "texture:ewogICJ0aW1lc3RhbXAiIDogMTY1NzE0NDA2NTAzNywKICAicHJvZmlsZUlkIiA6ICJkZjY2OWIyOGFmNWE0MTNjODFhNjcwOGQ0ZDIyM2FlNSIsCiAgInByb2ZpbGVOYW1lIiA6ICJsYW5nX3FpbmciLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzVmNGI0MGNlZjllMDE3Y2Q0MTEyZDI2YjYyNTU3ZjhjMWQ1YjE4OWRhMmU5OTUzNDIyMmJjOGNlYzdkOTE5NiIKICAgIH0KICB9Cn0=";
    private static final String BESTIARY_ICON = "texture:ewogICJ0aW1lc3RhbXAiIDogMTYxMzQ4Nzk3NTIzMywKICAicHJvZmlsZUlkIiA6ICJhMjk1ODZmYmU1ZDk0Nzk2OWZjOGQ4ZGE0NzlhNDNlZSIsCiAgInByb2ZpbGVOYW1lIiA6ICJWaWVydGVsdG9hc3RpaWUiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYWFlZjUxNzk5OGI5ZDkzZjYyZDAwNTY3Y2Y2YmM2ODg1MWEzNGJkOTlmMzcwNjk4ZjhiNmQ2MmQ5ZGU0YzNlNCIKICAgIH0KICB9Cn0=";

    private static final String BAGS_ICON = "stack:eyJpZCI6Im1pbmVjcmFmdDpwbGF5ZXJfaGVhZCIsImNvdW50IjoxLCJjb21wb25lbnRzIjp7Im1pbmVjcmFmdDpjdXN0b21fbmFtZSI6eyJ0ZXh0IjoiQWNjZXNzb3J5IEJhZyIsImNvbG9yIjoiZ3JlZW4iLCJpdGFsaWMiOmZhbHNlfSwiIW1pbmVjcmFmdDpsb3JlIjp7fSwibWluZWNyYWZ0OnByb2ZpbGUiOnsiaWQiOlstODAxMDU5OTE4LC0xNTQyNTA4MDc4LC0xOTQ3OTc0MTgxLDExMTYyMjQ5OTRdLCJwcm9wZXJ0aWVzIjpbeyJuYW1lIjoidGV4dHVyZXMiLCJ2YWx1ZSI6ImV3b2dJQ0owYVcxbGMzUmhiWEFpSURvZ01UWXdNRFl4TlRnNU9EYzFNQ3dLSUNBaWNISnZabWxzWlVsa0lpQTZJQ0poTnpka05tUTJZbUZqT1dFME56WTNZVEZoTnpVMU5qWXhPVGxsWW1ZNU1pSXNDaUFnSW5CeWIyWnBiR1ZPWVcxbElpQTZJQ0l3T0VKRlJEVWlMQW9nSUNKemFXZHVZWFIxY21WU1pYRjFhWEpsWkNJZ09pQjBjblZsTEFvZ0lDSjBaWGgwZFhKbGN5SWdPaUI3Q2lBZ0lDQWlVMHRKVGlJZ09pQjdDaUFnSUNBZ0lDSjFjbXdpSURvZ0ltaDBkSEE2THk5MFpYaDBkWEpsY3k1dGFXNWxZM0poWm5RdWJtVjBMM1JsZUhSMWNtVXZNV0V4TVdFM1pqRXhZbU5rTlRjNE5Ea3dNMk0xTWpBeFpEQTRNall4WXpSa1pqZ3pOemt4TURsa05tVTJNVEZqTVdOa00yVmtaV1JtTURNeFlXWmxaQ0lLSUNBZ0lIMEtJQ0I5Q24wPSIsInNpZ25hdHVyZSI6IkNXOTd2UjVaTkUvNGlJdWg4VFNoZzAxYTBoOWdxTjBPczRMRlZXK3RFd00xUnR0cGhVOW1VdGp5dVVxdVpMV1E5cnFaOFExREk3dVJiWm9LRFNnUTVhZ3l1YUZWNHdFRlNZQXl6WVdVbVZoR2FnUUYxOFBkbXV6Qk5hQXJISFE1TFh1eFBCZm9DSCtWS2plS3ZjUGZ0eWZpdXJxcE5ROXlkRnVUR1Z4K1E3ZEdwekVVdjF4VktOZGl3MUhFQURVU0I3cmtaWWt4MzF6OWh3SFpLNFE4WDNMUFpEQVZCS0ZKZXhodlpPMmZ1OERvNjBJTjkvK1VnMDRpYnFJKy9PWDE4dGlta1NHOHBiMTg2RjdWalFoN24vM2c5WXYxWFBoVCtGWjVQN1o3eW1JUWVPaGtKSkU1UnBIZHppZGJ2aVo5ajl1MWJPczhiM2piejFDdUZoYnNPZTVETy8wVU9RYUdwcURXNi9vU2ZIQzdpRGtUK1VFNzdZUk96dGUrMkhjREpudkE2OG54S28zWHl6aGY0dmR2Q0ZHWklkNU03VkZUYjJFLzBtaVM0NTZRaGlxYnBuKzhGM2lTTm1ab1hRRTg4SU1DOFBmZEhuTUk2elo4bDA3Z3l0UlJWVnVXZkNmdHNRdnpZUFFlTlllcWltYmdWdVFkSnhSbDJvaDJZRTdkRmkvd2lmblloWFRrZVh5QXYrQTZxZjBkN1lwNWtRaG14b0txc0tXKzlXRldGVVl4dEdCdGlwdFU2Y1VIYU5XcmVaaUZqR3RPREl0cjNJS2lhNTRYYUV0cndKTk0rS2xMOHp1Mk04cEZFWVlMZ1dFM01vaFdOakVpaUk3OE9kb3pjUWRUNlk4YzlhdG8xZ3BEbU4zUlgrakRSQ2FBa2NweDIxWnJSalhtSTB3PSJ9XX19fQ==";
    private static final String TOOLS_ICON = "stack:eyJpZCI6Im1pbmVjcmFmdDpwbGF5ZXJfaGVhZCIsImNvdW50IjoxLCJjb21wb25lbnRzIjp7Im1pbmVjcmFmdDpjdXN0b21fbmFtZSI6eyJ0ZXh0IjoiUHJpdmF0ZSBJc2xhbmQiLCJjb2xvciI6ImFxdWEiLCJpdGFsaWMiOmZhbHNlfSwiIW1pbmVjcmFmdDpsb3JlIjp7fSwibWluZWNyYWZ0OnByb2ZpbGUiOnsiaWQiOlstMTE1NzgzODQ1NCwtMTgyNzc4NDQxNSwtMTI0ODU5ODA3MSwtMTI3NDYyODM5XSwicHJvcGVydGllcyI6W3sibmFtZSI6InRleHR1cmVzIiwidmFsdWUiOiJld29nSUNKMGFXMWxjM1JoYlhBaUlEb2dNVFkxTnpFME5EQTJOVEF6Tnl3S0lDQWljSEp2Wm1sc1pVbGtJaUE2SUNKa1pqWTJPV0l5T0dGbU5XRTBNVE5qT0RGaE5qY3dPR1EwWkRJeU0yRmxOU0lzQ2lBZ0luQnliMlpwYkdWT1lXMWxJaUE2SUNKc1lXNW5YM0ZwYm1jaUxBb2dJQ0p6YVdkdVlYUjFjbVZTWlhGMWFYSmxaQ0lnT2lCMGNuVmxMQW9nSUNKMFpYaDBkWEpsY3lJZ09pQjdDaUFnSUNBaVUwdEpUaUlnT2lCN0NpQWdJQ0FnSUNKMWNtd2lJRG9nSW1oMGRIQTZMeTkwWlhoMGRYSmxjeTV0YVc1bFkzSmhablF1Ym1WMEwzUmxlSFIxY21Vdk16Vm1OR0kwTUdObFpqbGxNREUzWTJRME1URXlaREkyWWpZeU5UVTNaamhqTVdRMVlqRTRPV1JoTW1VNU9UVXpOREl5TW1Kak9HTmxZemRrT1RFNU5pSUtJQ0FnSUgwS0lDQjlDbjA9Iiwic2lnbmF0dXJlIjoiUVBCMDV6aFg3WTNVamNycWtrUFNwcUp2akl2MjJLLzR6Y0hqTmZvRnJqaGJwWnZyMzF2RUR5K201UEpWSGhueHp1QnZZcTQzeFhnemhkc3JBR3Y0UWpTUE9xZ3d5SEtMcGNUdllJMUoybGVQTUJ1WTFUTCs1Y2ExZXFyRS95QUMrblgxNGFWS2p0VWZWZDg4bzlWQ3NRVGpGNXJlKy9wZUw5UHZTTWdKTjFVSjk1NjlZa0NwVzIvN25JOXRXTVhCaHhnYUlRUEVIelpsOVc2RDRuQTlZV0hzLzRSZGdMZzJkNzZkb0JybFJsK1IyY2pDZEh5UG9TeTl5UmZqcmhCRlh3Q0J4UXpjajNqQ0lpSUxIbFF6U2pFakg1enVMMy9QWmRJb0lRSzMvY2dURmhlUXRWWi9oMzNUTjdCYVpGRXhiRmhMeDVKaUo5VDh0dGNjZm1uZDQxN1gzT1dCSDZxK0gxcFhydDhjOGRqcWlPYUdkSWZFd2dFY3U4ZDB6SGZCSHBLZ0E1blFZa003MGFYaTl5RmxGb1VkSVNPRDdqZnpQY0dwMGhYU3dUS0tNclJiR3QvNG5ZeVhHSGVYZHFTbmVraXRlQVdocmFCcTRZcklNUXhoT29IT2NrTjErU25TSWliZHFMekhpZnhoUWRVQnp0TXNrcDI2ZndoYncwaHJBRFpsQjVidEI0TjVpbFpPZlVENmZDWXVNV3IvSVRZV2tUQUZtOEMxdVE5MUJ4ZTEvMXl5aUs2YmdMM2Q2ZCtxWWo4bThIaXhSUEZLcjNuYjlkbmUxL0RTVHZYbVpCVFNRM1NlcVFBekVPUStGVkRHOXZuS3JOYnBLWElpY1FtbEI3S2h0UlhZd2g5TUhyd0lVVU1tb3d3bWhza1R2TEkrZndrbFNFaEQvQUU9In1dfX19";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Gson COMPACT = new GsonBuilder().create();
    private static final Path RECENT_PATH = ConfigPaths.BUTTONS_DIR.resolve("recent.json");

    public static ButtonLayout INSTANCE = defaults();
    private static List<String> recent = new ArrayList<>();

    public ButtonSet defaults = new ButtonSet();
    public Map<String, ButtonSet> locations = new LinkedHashMap<>();
    public Set<String> disabled = new LinkedHashSet<>();

    public static class Page {
        public List<Row> rows = new ArrayList<>();

        public Row row(int index) {
            while (rows.size() <= index) rows.add(new Row());
            return rows.get(index);
        }

        public Button button(int row, int column) {
            List<Button> buttons = row(row).buttons;
            while (buttons.size() <= column) buttons.add(new Button());
            return buttons.get(column);
        }

        public void set(int row, int column, Button button) {
            button(row, column);
            row(row).buttons.set(column, button);
        }

        public boolean isEmpty() {
            for (int r = 0; r < ROWS; r++) {
                if (!row(r).label.isBlank()) return false;
                for (int c = 0; c < COLUMNS; c++) if (!button(r, c).isEmpty()) return false;
            }
            return true;
        }

        void normalizeRows() {
            if (rows == null) rows = new ArrayList<>();
            rows.removeIf(Objects::isNull);
            while (rows.size() > ROWS) rows.removeLast();
            for (int r = 0; r < ROWS; r++) {
                Row row = row(r);
                if (row.label == null) row.label = "";
                if (row.buttons == null) row.buttons = new ArrayList<>();
                row.buttons.replaceAll(b -> b == null ? new Button() : b);
                while (row.buttons.size() > COLUMNS) row.buttons.removeLast();
                for (int c = 0; c < COLUMNS; c++) button(r, c).normalize();
            }
        }
    }

    public static final class ButtonSet extends Page {
        public List<Page> pages = new ArrayList<>();

        public int pageCount() {
            return 1 + pages.size();
        }

        public Page page(int index) {
            if (index <= 0 || pages.isEmpty()) return this;
            return pages.get(Math.min(index, pages.size()) - 1);
        }

        public int addPage() {
            Page page = new Page();
            page.normalizeRows();
            pages.add(page);
            return pages.size();
        }

        public void removePage(int index) {
            if (pages.isEmpty() || index < 0 || index >= pageCount()) return;
            if (index == 0) rows = pages.removeFirst().rows;
            else pages.remove(index - 1);
        }

        public ButtonSet copy() {
            return GSON.fromJson(GSON.toJson(this), ButtonSet.class).normalize();
        }

        ButtonSet normalize() {
            normalizeRows();
            if (pages == null) pages = new ArrayList<>();
            pages.removeIf(Objects::isNull);
            pages.forEach(Page::normalizeRows);
            return this;
        }
    }

    public static final class Row {
        public String label = "";
        public List<Button> buttons = new ArrayList<>();

        Row() {
        }

        Row(String label, Button... buttons) {
            this.label = label;
            this.buttons.addAll(List.of(buttons));
        }
    }

    public static final class Button {
        public String name = "";
        public String icon = "";
        public String clickName = "";
        public String click = "";
        public String shiftName = "";
        public String shift = "";
        public String ctrlName = "";
        public String ctrl = "";
        public String rightName = "";
        public String right = "";
        public String shiftRightName = "";
        public String shiftRight = "";
        public String ctrlRightName = "";
        public String ctrlRight = "";

        public Button() {
        }

        Button(String name, String icon, String click) {
            this.name = name;
            this.icon = icon;
            this.click = click;
        }

        Button named(String clickName) {
            this.clickName = clickName;
            return this;
        }

        Button right(String name, String action) {
            rightName = name;
            right = action;
            return this;
        }

        Button shiftRight(String name, String action) {
            shiftRightName = name;
            shiftRight = action;
            return this;
        }

        Button ctrlRight(String name, String action) {
            ctrlRightName = name;
            ctrlRight = action;
            return this;
        }

        Button shift(String name, String action) {
            shiftName = name;
            shift = action;
            return this;
        }

        Button ctrl(String name, String action) {
            ctrlName = name;
            ctrl = action;
            return this;
        }

        void normalize() {
            if (name == null) name = "";
            if (icon == null) icon = "";
            if (clickName == null) clickName = "";
            if (click == null) click = "";
            if (shiftName == null) shiftName = "";
            if (shift == null) shift = "";
            if (ctrlName == null) ctrlName = "";
            if (ctrl == null) ctrl = "";
            if (rightName == null) rightName = "";
            if (right == null) right = "";
            if (shiftRightName == null) shiftRightName = "";
            if (shiftRight == null) shiftRight = "";
            if (ctrlRightName == null) ctrlRightName = "";
            if (ctrlRight == null) ctrlRight = "";
        }

        public boolean isEmpty() {
            return name.isBlank() && icon.isBlank() && ButtonAction.isEmpty(click) && ButtonAction.isEmpty(shift) && ButtonAction.isEmpty(ctrl) && !hasRight();
        }

        public boolean hasRight() {
            return !ButtonAction.isEmpty(right) || !ButtonAction.isEmpty(shiftRight) || !ButtonAction.isEmpty(ctrlRight);
        }

        public boolean hasLeft() {
            return !ButtonAction.isEmpty(click) || !ButtonAction.isEmpty(shift) || !ButtonAction.isEmpty(ctrl);
        }

        public Button copy() {
            return GSON.fromJson(GSON.toJson(this), Button.class);
        }

        public ButtonAction actionFor(boolean rightClick, boolean shiftDown, boolean ctrlDown) {
            if (rightClick) {
                if (ctrlDown && !ButtonAction.isEmpty(ctrlRight)) return ButtonAction.parse(ctrlRight);
                if (shiftDown && !ButtonAction.isEmpty(shiftRight)) return ButtonAction.parse(shiftRight);
                return ButtonAction.parse(right);
            }
            if (ctrlDown && !ButtonAction.isEmpty(ctrl)) return ButtonAction.parse(ctrl);
            if (shiftDown && !ButtonAction.isEmpty(shift)) return ButtonAction.parse(shift);
            return ButtonAction.parse(click);
        }
    }

    public record Saved(String name, Path path, FileTime modified) {
    }

    private ButtonLayout() {
    }

    public boolean isDisabled(String location) {
        return disabled != null && location != null && disabled.contains(location);
    }

    public void setDisabled(String location, boolean value) {
        if (location == null) return;
        if (value) disabled.add(location);
        else disabled.remove(location);
    }

    public ButtonSet set(String location) {
        if (location == null || location.isEmpty()) return defaults;
        ButtonSet set = locations.get(location);
        return set == null ? defaults : set;
    }

    public boolean hasOwnSet(String location) {
        return location != null && !location.isEmpty() && locations.containsKey(location);
    }

    public void createOwnSet(String location) {
        locations.computeIfAbsent(location, _ -> defaults.copy());
    }

    public void removeOwnSet(String location) {
        locations.remove(location);
    }

    public static ButtonSet defaultSet() {
        ButtonSet set = new ButtonSet();
        set.rows.add(new Row("Storage",
                new Button("&aStashes", "item:bundle", "viewstash material").named("Open Material Stash")
                        .shift("Open Item Stash", "viewstash item")
                        .right("Pickup Stash", "pickupstash")
                        .shiftRight("Clear Stashes", "clearstash"),
                new Button("&9Backpacks", "skyblock:GREATER_BACKPACK", "bp 1").named("BP 1")
                        .shift("BP 2", "bp 2")
                        .ctrl("BP 3", "bp 3")
                        .right("BP 4", "bp 4")
                        .shiftRight("BP 5", "bp 5")
                        .ctrlRight("BP 6", "bp 6"),
                new Button("&5Ender Chest", "item:ender_chest", "ec 1").named("EC 1")
                        .shift("EC 2", "ec 2")
                        .ctrl("EC 3", "ec 3")
                        .right("EC 4", "ec 4")
                        .shiftRight("EC 5", "ec 5")
                        .ctrlRight("EC 6", "ec 6"),
                new Button("&cBags", BAGS_ICON, "accessorybag").named("Accessory Bag")
                        .shift("Sacks", "sacks")
                        .ctrl("Quiver", "Quiver")
                        .right("Time Pocket", "timepocket")
                        .shiftRight("Potion Bag", "potionbag")));
        set.rows.add(new Row("Utility",
                new Button("&aRecipes", "item:knowledge_book", "recipebook").named("Recipe Book"),
                new Button("&3Bestiary", BESTIARY_ICON, "be").named("Bestiary")
                        .shift("Milestones", "bestiarymilestones"),
                new Button("&eCalendar", "item:clock", "calendar").named("Calendar"),
                new Button("&2Statistics", "self", "ssu:skycrypt").named("My SkyCrypt")
                        .shift("Stats Menu", "stats")));
        set.rows.add(new Row("SSU",
                new Button("&{end}External Tools", TOOLS_ICON, "ssu:wiki").named("Wiki")
                        .shift("SkyCofl", "ssu:cofl")
                        .ctrl("SkyCrypt", "ssu:skycrypthome"),
                new Button("&{end}Glowing Players", "sprite:buttons/glowing_player", "ssu:glowingplayers").named("Glowing Players"),
                new Button("&{end}Waypoints", "sprite:buttons/waypoint", "ssu:waypointadd?name=S").named("Add Waypoint Here")
                        .shift("Remove Nearest Waypoint", "ssu:waypointremove")
                        .ctrl("Clear All Waypoints", "ssu:waypointclear"),
                new Button("&{end}SSU Config", "sprite:buttons/config", "ssu:config").named("SSU Config")
                        .shift("Button Editor", "ssu:buttons")
                        .ctrl("Hud Editor", "ssu:hud")
                        .right("Chat Filters", "ssu:chatfilters")));
        return set.normalize();
    }

    private static ButtonSet legacyDefaultSet(boolean swappedIcons) {
        ButtonSet set = new ButtonSet();
        set.rows.add(new Row("Stashes",
                new Button("&6Open Material Stash", "item:bundle", "viewstash material"),
                new Button("&6Open Item Stash", "item:item_frame", "viewstash item"),
                new Button("&aPickup All Stashes", "item:hopper", "pickupstash"),
                new Button("&cClear All Stashes", "item:lava_bucket", "clearstash")));
        set.rows.add(new Row("Utility",
                new Button("&aRecipe Book", "item:knowledge_book", "recipebook"),
                new Button("&aBestiary", swappedIcons ? WIKI_ICON : BESTIARY_ICON, "be").shift("Milestones", "bestiarymilestones"),
                new Button("&eCalendar", "item:clock", "calendar"),
                new Button("&bSkyCrypt", "self", "ssu:skycrypt").shift("Stats", "stats")));
        set.rows.add(new Row("SSU",
                new Button("&{end}Wiki", swappedIcons ? BESTIARY_ICON : WIKI_ICON, "ssu:wiki"),
                new Button("&{end}Glowing Players", "sprite:buttons/glowing_player", "ssu:glowingplayers"),
                new Button("&{end}SSU HUD", "sprite:buttons/hud", "ssu:hud"),
                new Button("&{end}SSU Config", "sprite:buttons/config", "ssu:config").shift("Edit Buttons", "ssu:buttons")));
        return set.normalize();
    }

    public static ButtonLayout defaults() {
        ButtonLayout layout = new ButtonLayout();
        layout.defaults = defaultSet();
        return layout;
    }

    public ButtonLayout copy() {
        return fromJson(GSON.toJson(this));
    }

    private void upgradeDefaults() {
        List<String> legacy = List.of(COMPACT.toJson(legacyDefaultSet(false)), COMPACT.toJson(legacyDefaultSet(true)));
        if (legacy.contains(COMPACT.toJson(defaults))) defaults = defaultSet();
        locations.replaceAll((_, set) -> legacy.contains(COMPACT.toJson(set)) ? defaultSet() : set);
    }

    private ButtonLayout normalize() {
        if (defaults == null) defaults = defaultSet();
        defaults.normalize();
        if (locations == null) locations = new LinkedHashMap<>();
        if (disabled == null) disabled = new LinkedHashSet<>();
        locations.entrySet().removeIf(entry -> entry.getKey() == null || entry.getKey().isEmpty() || entry.getValue() == null);
        locations.values().forEach(ButtonSet::normalize);
        return this;
    }

    private static ButtonLayout fromJson(String json) {
        ButtonLayout layout = GSON.fromJson(json, ButtonLayout.class);
        if (layout == null) throw new IllegalArgumentException("Empty layout");
        return layout.normalize();
    }

    public static void load() {
        ConfigPaths.ensureDirectories();
        INSTANCE = read(ConfigPaths.BUTTONS);
        if (INSTANCE == null) INSTANCE = defaults();
        else INSTANCE.upgradeDefaults();
        loadRecent();
        save();
    }

    public static void save() {
        write(ConfigPaths.BUTTONS, INSTANCE);
        ButtonIcons.clearCache();
    }

    private static ButtonLayout read(Path path) {
        if (!Files.exists(path)) return null;
        try {
            return fromJson(Files.readString(path));
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static boolean write(Path path, Object value) {
        ConfigPaths.ensureDirectories();
        try (Writer writer = Files.newBufferedWriter(path)) {
            GSON.toJson(value, writer);
            return true;
        } catch (IOException | RuntimeException e) {
            return false;
        }
    }

    public String export() {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (GZIPOutputStream gzip = new GZIPOutputStream(bytes)) {
                gzip.write(COMPACT.toJson(this).getBytes(StandardCharsets.UTF_8));
            }
            return EXPORT_PREFIX + Base64.getEncoder().encodeToString(bytes.toByteArray());
        } catch (IOException e) {
            return COMPACT.toJson(this);
        }
    }

    public static ButtonLayout importText(String text) {
        if (text == null) throw new IllegalArgumentException("Clipboard is empty");
        String trimmed = text.trim();
        if (trimmed.startsWith(EXPORT_PREFIX)) {
            byte[] data = Base64.getDecoder().decode(trimmed.substring(EXPORT_PREFIX.length()).trim());
            try (GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(data))) {
                return fromJson(new String(gzip.readAllBytes(), StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new IllegalArgumentException("Corrupted layout string");
            }
        }
        if (trimmed.startsWith("{")) return fromJson(trimmed);
        throw new IllegalArgumentException("Not an SSU button layout");
    }

    public static String fileName(String name) {
        String cleaned = name.trim().replaceAll("[^A-Za-z0-9 _.-]", "_");
        return cleaned.isEmpty() ? "layout" : cleaned;
    }

    public static Path savedPath(String name) {
        return ConfigPaths.SAVED_BUTTONS.resolve(fileName(name) + ".json");
    }

    public boolean saveAs(String name) {
        return write(savedPath(name), this);
    }

    public static List<Saved> listSaved() {
        ConfigPaths.ensureDirectories();
        List<Saved> list = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(ConfigPaths.SAVED_BUTTONS, "*.json")) {
            for (Path path : stream) {
                String file = path.getFileName().toString();
                list.add(new Saved(file.substring(0, file.length() - 5), path, Files.getLastModifiedTime(path)));
            }
        } catch (IOException ignored) {
        }
        list.sort(Comparator.comparing(Saved::modified).reversed());
        return list;
    }

    public static ButtonLayout readSaved(Saved saved) {
        return read(saved.path());
    }

    public static void deleteSaved(Saved saved) {
        try {
            Files.deleteIfExists(saved.path());
        } catch (IOException _) {
        }
    }

    public static boolean renameSaved(Saved saved, String name) {
        Path target = savedPath(name);
        if (Files.exists(target)) return false;
        try {
            Files.move(saved.path(), target);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public String describeLocations() {
        if (locations.isEmpty()) return "Default only";
        List<String> names = new ArrayList<>();
        for (String key : locations.keySet()) names.add(HudLocations.name(key));
        return "Default + " + String.join(", ", names);
    }

    public static List<String> recent() {
        return recent;
    }

    public static void addRecent(String spec) {
        if (spec == null || spec.isBlank()) return;
        recent.remove(spec);
        recent.addFirst(spec);
        while (recent.size() > MAX_RECENT) recent.removeLast();
        write(RECENT_PATH, recent);
    }

    private static void loadRecent() {
        if (!Files.exists(RECENT_PATH)) return;
        try (Reader reader = Files.newBufferedReader(RECENT_PATH)) {
            List<String> list = GSON.fromJson(reader, new TypeToken<List<String>>() {}.getType());
            if (list != null) recent = new ArrayList<>(list.stream().filter(s -> s != null && !s.isBlank()).limit(MAX_RECENT).toList());
        } catch (IOException | RuntimeException ignored) {
        }
    }
}
