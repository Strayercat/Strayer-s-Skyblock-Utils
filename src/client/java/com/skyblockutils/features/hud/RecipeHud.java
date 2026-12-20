package com.skyblockutils.features.hud;

import com.skyblockutils.compat.controller.ControllerSupport;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.skyblockutils.ModKeyBindings;
import com.skyblockutils.StrayersSkyblockUtilsClient;
import com.skyblockutils.config.ConfigPaths;
import com.skyblockutils.config.ModConfig;
import com.skyblockutils.features.hud.layout.HudContext;
import com.skyblockutils.features.hud.layout.HudElement;
import com.skyblockutils.features.hud.layout.HudLayoutEntry;
import com.skyblockutils.features.inventory.ButtonIcons;
import com.skyblockutils.utils.ModStyle;
import com.skyblockutils.utils.OnScreenNotification;
import com.skyblockutils.utils.TextUtils;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import org.lwjgl.glfw.GLFW;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RecipeHud {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Pattern INGREDIENT = Pattern.compile("^(?:[^\\d\\s]+\\s*)?([\\d,]+)/([\\d,]+)\\s+(.+)$");
    private static final String SUPERCRAFT = "Supercraft";
    private static final int RESULT_SLOT = 25;
    private static final int[] GRID = {10, 11, 12, 19, 20, 21, 28, 29, 30};

    private static final int PADDING = 6;
    private static final int CORNER_RADIUS = 5;
    private static final int MIN_WIDTH = 100;
    private static final int TITLE_ICON = 16;
    private static final int ROW_ICON = 12;
    private static final int ROW_HEIGHT = 14;
    private static final int ICON_GAP = 4;
    private static final int TITLE_GAP = 4;
    private static final int COLOR_DONE = 0xFF55FF55;

    private static final List<Recipe> SAMPLE = List.of(new Recipe("Enchanted Gold Block", "ENCHANTED_GOLD_BLOCK", "skyblock:ENCHANTED_GOLD_BLOCK", 1,
            List.of(new Ingredient("Enchanted Gold", "ENCHANTED_GOLD", "skyblock:ENCHANTED_GOLD", 160))));

    private static List<Recipe> recipes;
    private static int index;
    private static boolean leftDown;
    private static boolean rightDown;
    private static boolean deleteDown;

    private RecipeHud() {
    }

    public static final class Recipe {
        public String name;
        public String id;
        public String icon;
        public int count;
        public List<Ingredient> ingredients;

        public Recipe(String name, String id, String icon, int count, List<Ingredient> ingredients) {
            this.name = name;
            this.id = id;
            this.icon = icon;
            this.count = count;
            this.ingredients = ingredients;
        }

        String key() {
            return id == null || id.isEmpty() ? name : id;
        }
    }

    public static final class Ingredient {
        public String name;
        public String id;
        public String icon;
        public int amount;

        public Ingredient(String name, String id, String icon, int amount) {
            this.name = name;
            this.id = id;
            this.icon = icon;
            this.amount = amount;
        }
    }

    public static final HudElement ELEMENT = new HudElement("recipe_hud", "Recipe HUD") {
        @Override
        public HudLayoutEntry defaultLayout() {
            return new HudLayoutEntry(HudLayoutEntry.Anchor.START, HudLayoutEntry.Anchor.CENTER, 4, 0, 1f);
        }

        @Override
        public int maxWidth() {
            return 300;
        }

        @Override
        public int autoWidth(boolean preview) {
            Recipe recipe = shown(preview);
            if (recipe == null) return MIN_WIDTH;
            Font font = Minecraft.getInstance().font;
            int width = font.width(title(recipe, preview)) + TITLE_ICON + ICON_GAP + PADDING * 2;
            for (Ingredient ingredient : recipe.ingredients) {
                width = Math.max(width, font.width(amount(ingredient)) + font.width(ingredient.name) + ROW_ICON + ICON_GAP + PADDING * 2);
            }
            return Math.max(MIN_WIDTH, width);
        }

        @Override
        public int height(int width, boolean preview) {
            Recipe recipe = shown(preview);
            int rows = recipe == null ? 0 : recipe.ingredients.size();
            return PADDING * 2 + TITLE_ICON + (rows > 0 ? TITLE_GAP + rows * ROW_HEIGHT - (ROW_HEIGHT - ROW_ICON) : 0);
        }

        @Override
        public boolean isEnabled() {
            return ModConfig.INSTANCE.recipeHud;
        }

        @Override
        public boolean isActive() {
            return !StrayersSkyblockUtilsClient.isInSkyblock || recipes().isEmpty();
        }

        @Override
        public void render(HudContext ctx) {
            Recipe recipe = shown(ctx.preview);
            if (recipe == null) return;
            int accent = ModStyle.getColor(ModConfig.INSTANCE.colorStyle, ModStyle.ColorType.MAIN);
            int text = ModStyle.getColor(ModConfig.INSTANCE.colorStyle, ModStyle.ColorType.TEXT);
            ctx.panel(0, 0, ctx.width, ctx.height, CORNER_RADIUS, ModStyle.COLOR_BACKGROUND, accent);

            ButtonIcons.draw(ctx.graphics, ctx.font, ButtonIcons.icon(recipe.icon), PADDING, PADDING, TITLE_ICON);
            int titleX = PADDING + TITLE_ICON + ICON_GAP;
            String title = ctx.font.plainSubstrByWidth(title(recipe, ctx.preview), ctx.width - titleX - PADDING);
            ctx.text(title, titleX, PADDING + (TITLE_ICON - ctx.font.lineHeight) / 2 + 1, accent, true);

            Map<String, Integer> owned = ctx.preview ? Map.of() : inventoryCounts();
            int y = PADDING + TITLE_ICON + TITLE_GAP;
            for (Ingredient ingredient : recipe.ingredients) {
                ButtonIcons.draw(ctx.graphics, ctx.font, ButtonIcons.icon(ingredient.icon), PADDING, y, ROW_ICON);
                int x = PADDING + ROW_ICON + ICON_GAP;
                int textY = y + (ROW_ICON - ctx.font.lineHeight) / 2 + 1;
                String amount = amount(ingredient);
                ctx.text(amount, x, textY, text, true);
                x += ctx.font.width(amount);
                boolean done = ingredient.id != null && !ingredient.id.isEmpty() && owned.getOrDefault(ingredient.id, 0) >= ingredient.amount;
                String name = ctx.font.plainSubstrByWidth(ingredient.name, ctx.width - x - PADDING);
                ctx.text(name, x, textY, done ? COLOR_DONE : ModStyle.COLOR_TITLE, true);
                y += ROW_HEIGHT;
            }
        }
    };

    private static Recipe shown(boolean preview) {
        List<Recipe> list = recipes();
        if (list.isEmpty()) return preview ? SAMPLE.getFirst() : null;
        index = Math.floorMod(index, list.size());
        return list.get(index);
    }

    private static String title(Recipe recipe, boolean preview) {
        List<Recipe> list = recipes();
        String title = recipe.name + (recipe.count > 1 ? " x" + recipe.count : "");
        if (list.size() > 1) title += " (" + (index + 1) + "/" + list.size() + ")";
        else if (preview && list.isEmpty()) title += " (1/2)";
        return title;
    }

    private static String amount(Ingredient ingredient) {
        return String.format("%,dx ", ingredient.amount);
    }

    private static Map<String, Integer> inventoryCounts() {
        Map<String, Integer> counts = new HashMap<>();
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return counts;
        Inventory inventory = client.player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            String id = skyblockId(stack);
            if (!id.isEmpty()) counts.merge(id, stack.getCount(), Integer::sum);
        }
        return counts;
    }

    public static void register() {
        ItemTooltipCallback.EVENT.register((stack, _, _, lines) -> {
            if (!ModConfig.INSTANCE.recipeHud || !StrayersSkyblockUtilsClient.isInSkyblock) return;
            if (ControllerSupport.hintUnavailable(ModKeyBindings.RECIPE_KEY) || !isPinTarget(stack)) return;
            int main = ModStyle.getColor(ModConfig.INSTANCE.colorStyle, ModStyle.ColorType.MAIN);
            Component key = ControllerSupport.keyHint(ModKeyBindings.RECIPE_KEY, ControllerSupport.Glyph.PIN_RECIPE);
            boolean pinned = isPinned(TextUtils.clean(resultOf(stack).getHoverName()));
            lines.add(Component.literal("[SSU] ").withColor(main)
                    .append(Component.literal("Press ").withStyle(ChatFormatting.GRAY))
                    .append(key)
                    .append(Component.literal(pinned ? " to unpin this recipe" : " to pin this recipe").withStyle(ChatFormatting.GRAY)));
            if (ControllerSupport.active()) return;
            lines.add(Component.literal("[SSU] ").withColor(main)
                    .append(Component.literal("Hold ").withStyle(ChatFormatting.GRAY))
                    .append(key.copy())
                    .append(Component.literal(" + ").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal("← →").withStyle(ChatFormatting.YELLOW))
                    .append(Component.literal(" to switch, ").withStyle(ChatFormatting.GRAY))
                    .append(key.copy())
                    .append(Component.literal(" + ").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal("Delete").withStyle(ChatFormatting.YELLOW))
                    .append(Component.literal(" to unpin").withStyle(ChatFormatting.GRAY)));
        });
    }

    public static boolean isPinTarget(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (!(Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen<?> screen)) return false;
        Map<Integer, ItemStack> top = topSlots(screen);
        ItemStack result = top.getOrDefault(RESULT_SLOT, ItemStack.EMPTY);
        if (result.isEmpty()) return false;
        boolean supercraft = top.values().stream().anyMatch(s -> SUPERCRAFT.equals(TextUtils.clean(s.getHoverName())));
        boolean recipeMenu = supercraft || TextUtils.clean(screen.getTitle()).equalsIgnoreCase(TextUtils.clean(result.getHoverName()));
        if (!recipeMenu) return false;
        return stack == result || SUPERCRAFT.equals(TextUtils.clean(stack.getHoverName()));
    }

    private static ItemStack resultOf(ItemStack fallback) {
        if (Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen<?> screen) {
            ItemStack result = topSlots(screen).getOrDefault(RESULT_SLOT, ItemStack.EMPTY);
            if (!result.isEmpty()) return result;
        }
        return fallback;
    }

    private static boolean isPinned(String name) {
        for (Recipe recipe : recipes()) if (recipe.name.equalsIgnoreCase(name)) return true;
        return false;
    }

    public static List<String> pinnedNames() {
        List<String> names = new ArrayList<>();
        for (Recipe recipe : recipes()) names.add(recipe.name);
        return names;
    }

    public static boolean remove(String name) {
        List<Recipe> list = recipes();
        String target = name.trim();
        for (int i = 0; i < list.size(); i++) {
            Recipe recipe = list.get(i);
            if (!recipe.name.equalsIgnoreCase(target) && !recipe.key().equalsIgnoreCase(target)) continue;
            list.remove(i);
            if (i < index) index--;
            if (!list.isEmpty()) index = Math.floorMod(index, list.size());
            save();
            notify("Recipe Unpinned", recipe.name);
            return true;
        }
        return false;
    }

    public static void tick(Minecraft client) {
        boolean held = client.gui.screen() == null && ModKeyBindings.RECIPE_KEY.isDown();
        long window = client.getWindow().handle();
        boolean left = held && GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT) == GLFW.GLFW_PRESS;
        boolean right = held && GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT) == GLFW.GLFW_PRESS;
        boolean delete = held && (GLFW.glfwGetKey(window, GLFW.GLFW_KEY_DELETE) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_BACKSPACE) == GLFW.GLFW_PRESS);
        if (left && !leftDown) cycle(-1);
        if (right && !rightDown) cycle(1);
        if (delete && !deleteDown) removeCurrent();
        leftDown = left;
        rightDown = right;
        deleteDown = delete;
    }

    private static void cycle(int direction) {
        List<Recipe> list = recipes();
        if (list.size() < 2) return;
        index = Math.floorMod(index + direction, list.size());
    }

    public static boolean removeCurrent() {
        List<Recipe> list = recipes();
        if (list.isEmpty()) return false;
        index = Math.floorMod(index, list.size());
        Recipe removed = list.remove(index);
        if (!list.isEmpty()) index = Math.floorMod(index, list.size());
        save();
        notify("Recipe Unpinned", removed.name);
        return true;
    }

    public static int clear() {
        List<Recipe> list = recipes();
        int count = list.size();
        list.clear();
        index = 0;
        save();
        return count;
    }

    public static boolean handleKey(AbstractContainerScreen<?> screen, Slot hovered) {
        if (hovered == null || !hovered.hasItem() || isPlayerSlot(hovered)) return false;
        Map<Integer, ItemStack> top = topSlots(screen);
        ItemStack result = top.getOrDefault(RESULT_SLOT, ItemStack.EMPTY);
        if (result.isEmpty()) return false;

        ItemStack supercraft = ItemStack.EMPTY;
        for (ItemStack stack : top.values()) {
            if (SUPERCRAFT.equals(TextUtils.clean(stack.getHoverName()))) {
                supercraft = stack;
                break;
            }
        }

        boolean onSupercraft = SUPERCRAFT.equals(TextUtils.clean(hovered.getItem().getHoverName()));
        boolean onResult = hovered.getContainerSlot() == RESULT_SLOT;
        if (!onSupercraft && !onResult) return false;
        String resultName = TextUtils.clean(result.getHoverName());
        boolean recipeMenu = !supercraft.isEmpty() || TextUtils.clean(screen.getTitle()).equalsIgnoreCase(resultName);
        if (!recipeMenu) return false;

        Recipe recipe = build(result, supercraft, top);
        if (recipe.ingredients.isEmpty()) return false;
        toggle(recipe);
        return true;
    }

    private static void toggle(Recipe recipe) {
        List<Recipe> list = recipes();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).key().equals(recipe.key())) {
                list.remove(i);
                if (!list.isEmpty()) index = Math.floorMod(index, list.size());
                save();
                notify("Recipe Unpinned", recipe.name);
                return;
            }
        }
        list.add(recipe);
        index = list.size() - 1;
        save();
        notify("Recipe Pinned", recipe.name + (list.size() > 1 ? " (" + list.size() + " pinned)" : ""));
    }

    private static void notify(String title, String subtitle) {
        OnScreenNotification.builder().title(title).subtitle(subtitle).tickTime(60).send();
    }

    private static Recipe build(ItemStack result, ItemStack supercraft, Map<Integer, ItemStack> top) {
        Map<String, ItemStack> gridByName = new LinkedHashMap<>();
        Map<String, Integer> gridCounts = new LinkedHashMap<>();
        for (int slot : GRID) {
            ItemStack stack = top.getOrDefault(slot, ItemStack.EMPTY);
            if (stack.isEmpty()) continue;
            String name = TextUtils.clean(stack.getHoverName());
            gridByName.putIfAbsent(name, stack);
            gridCounts.merge(name, stack.getCount(), Integer::sum);
        }

        List<Ingredient> ingredients = new ArrayList<>();
        ItemLore lore = supercraft.isEmpty() ? null : supercraft.get(DataComponents.LORE);
        if (lore != null) {
            for (Component line : lore.lines()) {
                Matcher matcher = INGREDIENT.matcher(TextUtils.clean(line));
                if (!matcher.matches()) continue;
                String name = matcher.group(3).trim();
                ItemStack stack = gridByName.getOrDefault(name, ItemStack.EMPTY);
                ingredients.add(ingredient(name, stack, parse(matcher.group(2))));
            }
        }
        if (ingredients.isEmpty()) {
            gridCounts.forEach((name, amount) -> ingredients.add(ingredient(name, gridByName.get(name), amount)));
        }

        return new Recipe(TextUtils.clean(result.getHoverName()), skyblockId(result), ButtonIcons.specOf(result),
                result.getCount(), ingredients);
    }

    private static Ingredient ingredient(String name, ItemStack stack, int amount) {
        String id = skyblockId(stack);
        String icon = stack.isEmpty() ? (id.isEmpty() ? "item:barrier" : "skyblock:" + id) : ButtonIcons.specOf(stack);
        return new Ingredient(name, id, icon, amount);
    }

    private static Map<Integer, ItemStack> topSlots(AbstractContainerScreen<?> screen) {
        Map<Integer, ItemStack> slots = new HashMap<>();
        for (Slot slot : screen.getMenu().slots) {
            if (isPlayerSlot(slot)) continue;
            slots.put(slot.getContainerSlot(), slot.getItem());
        }
        return slots;
    }

    private static boolean isPlayerSlot(Slot slot) {
        return slot.container instanceof Inventory;
    }

    private static String skyblockId(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return "";
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? "" : data.copyTag().getStringOr("id", "");
    }

    private static int parse(String number) {
        try {
            return Integer.parseInt(number.replace(",", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static List<Recipe> recipes() {
        if (recipes == null) load();
        return recipes;
    }

    private static void load() {
        recipes = new ArrayList<>();
        if (!Files.exists(ConfigPaths.RECIPES)) return;
        try (Reader reader = Files.newBufferedReader(ConfigPaths.RECIPES)) {
            List<Recipe> loaded = GSON.fromJson(reader, new TypeToken<List<Recipe>>() {}.getType());
            if (loaded == null) return;
            for (Recipe recipe : loaded) {
                if (recipe == null || recipe.name == null) continue;
                if (recipe.ingredients == null) recipe.ingredients = new ArrayList<>();
                recipe.ingredients.removeIf(i -> i == null || i.name == null);
                recipes.add(recipe);
            }
        } catch (Exception ignored) {
        }
    }

    private static void save() {
        ConfigPaths.ensureDirectories();
        try (Writer writer = Files.newBufferedWriter(ConfigPaths.RECIPES)) {
            GSON.toJson(recipes(), writer);
        } catch (Exception ignored) {
        }
    }
}
