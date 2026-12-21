package com.skyblockutils.compat.controlify;

import com.skyblockutils.ModKeyBindings;
import com.skyblockutils.StrayersSkyblockUtilsClient;
import com.skyblockutils.compat.controller.ControllerScreen;
import com.skyblockutils.compat.controller.ControllerSupport;
import com.skyblockutils.config.ConfigScreen;
import com.skyblockutils.features.browser.BrowserScreen;
import com.skyblockutils.features.cofl.CoflLookup;
import com.skyblockutils.features.hud.RecipeHud;
import com.skyblockutils.features.hud.layout.HudEditScreen;
import com.skyblockutils.features.inventory.ButtonEditScreen;
import com.skyblockutils.features.inventory.HoveredSlot;
import com.skyblockutils.features.inventory.InventoryButtons;
import com.skyblockutils.features.warp.WarpBar;
import com.skyblockutils.features.inventory.SlotActions;
import com.skyblockutils.features.wiki.WikiLookup;
import com.skyblockutils.utils.OnScreenNotification;
import com.skyblockutils.utils.SSU;
import com.skyblockutils.utils.ScreenOpener;
import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.api.ControlifyEntrypoint;
import dev.isxander.controlify.api.action.Action;
import dev.isxander.controlify.api.action.ActionAccessor;
import dev.isxander.controlify.api.action.ActionEvents;
import dev.isxander.controlify.api.action.ActionLayerMode;
import dev.isxander.controlify.api.action.ActionSpec;
import dev.isxander.controlify.api.action.ActionSpecRegistry;
import dev.isxander.controlify.api.action.BuiltinActionLayers;
import dev.isxander.controlify.api.contextual.BuiltinContextualDomains;
import dev.isxander.controlify.api.contextual.ContextualEvents;
import dev.isxander.controlify.api.controller.Controller;
import dev.isxander.controlify.api.feedback.FeedbackEvent;
import dev.isxander.controlify.api.feedback.FeedbackEvents;
import dev.isxander.controlify.api.gui.font.ActionGlyphs;
import dev.isxander.controlify.api.screenop.ScreenopEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import com.skyblockutils.features.tooltip.TooltipScroll;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class SsuControlify implements ControlifyEntrypoint {
    static final Identifier POINTER_LAYER = SSU.id("pointer");
    static final Identifier NOTIFICATION_LAYER = SSU.id("notification_menu");
    static final Identifier SLOT_LAYER = SSU.id("hovered_item");
    static final Identifier TOOLTIP_LAYER = SSU.id("tooltip");
    private static final Component CATEGORY = Component.translatable("skyblockutils.controlify.category");
    private static final Identifier VMOUSE_MOVE = Identifier.fromNamespaceAndPath("controlify", "vmouse_move_up");
    private static final Identifier VMOUSE_SNAP = Identifier.fromNamespaceAndPath("controlify", "vmouse_snap_up");

    private static final FeedbackEvent<?> NOTIFICATION_RUMBLE = FeedbackEvent.builder(SSU.id("notification")).build();
    private static final FeedbackEvent<?> PARTY_INVITE_RUMBLE = FeedbackEvent.builder(SSU.id("party_invite")).build();
    private static final FeedbackEvent<?> CARRY_DONE_RUMBLE = FeedbackEvent.builder(SSU.id("carry_done")).build();
    private static final FeedbackEvent<?> PUSH_TO_TALK_RUMBLE = FeedbackEvent.builder(SSU.id("push_to_talk")).build();

    static ActionAccessor CLICK;
    static ActionAccessor RIGHT_CLICK;
    static ActionAccessor SHIFT;
    static ActionAccessor CTRL;
    static ActionAccessor SCROLL_UP;
    static ActionAccessor SCROLL_DOWN;
    static ActionAccessor KEYBOARD;
    static ActionAccessor NOTIFICATIONS;
    static ActionAccessor MENU_UP;
    static ActionAccessor MENU_DOWN;
    static ActionAccessor MENU_PREVIOUS;
    static ActionAccessor MENU_NEXT;
    static ActionAccessor MENU_CONFIRM;
    static ActionAccessor MENU_BACK;
    static ActionAccessor SLOT_WIKI;
    static ActionAccessor SLOT_COFL;
    static ActionAccessor SLOT_PIN_RECIPE;
    static ActionAccessor SLOT_COPY_ICON;
    static ActionAccessor TOOLTIP_LEFT;
    static ActionAccessor TOOLTIP_RIGHT;
    static ActionAccessor OPEN_HUD_EDITOR;
    static ActionAccessor OPEN_BUTTON_EDITOR;
    static ActionAccessor OPEN_SETTINGS;

    @Override
    public void onControlifyInitialize() {
        ActionEvents.REGISTER_LAYERS.subscribeForever(layers -> {
            layers.layer(POINTER_LAYER)
                    .mode(ActionLayerMode.OVERLAY)
                    .activeWhen(minecraft -> PointerBehaviour.enabledOn(minecraft.gui.screen()) && pointerActive(minecraft.gui.screen()))
                    .requires(BuiltinActionLayers.ANY_SCREEN)
                    .top()
                    .register();
            layers.layer(SLOT_LAYER)
                    .mode(ActionLayerMode.OVERLAY)
                    .activeWhen(minecraft -> hoveredItemSlot(minecraft.gui.screen()) != null)
                    .requires(BuiltinActionLayers.CONTAINER)
                    .above(BuiltinActionLayers.V_MOUSE_CURSOR)
                    .register();
            layers.layer(TOOLTIP_LAYER)
                    .mode(ActionLayerMode.OVERLAY)
                    .activeWhen(minecraft -> TooltipScroll.enabled() && hoveredItemSlot(minecraft.gui.screen()) != null)
                    .requires(BuiltinActionLayers.CONTAINER)
                    .above(BuiltinActionLayers.V_MOUSE_CURSOR)
                    .register();
            layers.layer(NOTIFICATION_LAYER)
                    .mode(ActionLayerMode.BLOCKING)
                    .activeWhen(_ -> OnScreenNotification.focusedMenuOpen())
                    .top()
                    .above(POINTER_LAYER)
                    .register();
        });

        ActionEvents.REGISTER_ACTIONS.subscribeForever(registry -> {
            CLICK = register(registry, "click", POINTER_LAYER);
            RIGHT_CLICK = register(registry, "right_click", POINTER_LAYER);
            SHIFT = register(registry, "shift", POINTER_LAYER);
            CTRL = register(registry, "ctrl", POINTER_LAYER);
            SCROLL_UP = register(registry, "scroll_up", POINTER_LAYER);
            SCROLL_DOWN = register(registry, "scroll_down", POINTER_LAYER);
            KEYBOARD = register(registry, "keyboard", POINTER_LAYER);
            NOTIFICATIONS = register(registry, "notifications", BuiltinActionLayers.IN_GAME, BuiltinActionLayers.ANY_SCREEN);
            MENU_UP = register(registry, "notification_up", NOTIFICATION_LAYER);
            MENU_DOWN = register(registry, "notification_down", NOTIFICATION_LAYER);
            MENU_PREVIOUS = register(registry, "notification_previous", NOTIFICATION_LAYER);
            MENU_NEXT = register(registry, "notification_next", NOTIFICATION_LAYER);
            MENU_CONFIRM = register(registry, "notification_confirm", NOTIFICATION_LAYER);
            MENU_BACK = register(registry, "notification_back", NOTIFICATION_LAYER);
            SLOT_WIKI = register(registry, "item_wiki", SLOT_LAYER);
            SLOT_COFL = register(registry, "item_cofl", SLOT_LAYER);
            SLOT_PIN_RECIPE = register(registry, "item_pin_recipe", SLOT_LAYER);
            SLOT_COPY_ICON = register(registry, "item_copy_icon", SLOT_LAYER);
            TOOLTIP_LEFT = register(registry, "tooltip_left", TOOLTIP_LAYER);
            TOOLTIP_RIGHT = register(registry, "tooltip_right", TOOLTIP_LAYER);
            OPEN_HUD_EDITOR = register(registry, "open_hud_editor", BuiltinActionLayers.IN_GAME);
            OPEN_BUTTON_EDITOR = register(registry, "open_button_editor", BuiltinActionLayers.IN_GAME);
            OPEN_SETTINGS = register(registry, "open_settings", BuiltinActionLayers.IN_GAME);
        });

        ActionEvents.REGISTER_PROXIES.subscribeForever(proxies -> proxies.dontAutoProxyKeyMapping(ModKeyBindings.NOTIFICATIONS_KEY));

        ScreenopEvents.REGISTER_SCREEN_BEHAVIOURS.subscribeForever(registry ->
                registry.register(Screen.class, PointerBehaviour::new));

        ScreenopEvents.REGISTER_ELEMENT_BEHAVIOURS.subscribeForever(event ->
                event.registry().register(BrowserScreen.class, TextInputBehaviour::new));

        FeedbackEvents.REGISTER.subscribeForever(registry -> {
            registry.registerEvent(NOTIFICATION_RUMBLE);
            registry.registerEvent(PARTY_INVITE_RUMBLE);
            registry.registerEvent(CARRY_DONE_RUMBLE);
            registry.registerEvent(PUSH_TO_TALK_RUMBLE);
        });

        ContextualEvents.REGISTER_DOMAINS.subscribeForever(_ ->
                BuiltinContextualDomains.CONTAINER.registerContributor((container, sink) -> {
                    Slot slot = container.hoveredSlot();
                    ItemStack stack = slot == null ? ItemStack.EMPTY : slot.getItem();
                    boolean skyblock = StrayersSkyblockUtilsClient.isInSkyblock && !stack.isEmpty();
                    sink.contributeFact(SSU.id("in_skyblock"), StrayersSkyblockUtilsClient.isInSkyblock);
                    sink.contributeFact(SSU.id("wiki_target"), skyblock && WikiLookup.lookable(stack));
                    sink.contributeFact(SSU.id("cofl_target"), skyblock && !CoflLookup.tag(stack).isEmpty());
                    sink.contributeFact(SSU.id("recipe_target"), skyblock && RecipeHud.isPinTarget(stack));
                }));

        ClientTickEvents.END_CLIENT_TICK.register(SsuControlify::tick);
        ControllerSupport.install(new Bridge());
    }

    private static ActionAccessor register(ActionSpecRegistry registry, String name, Identifier... layers) {
        return registry.register(ActionSpec.builder()
                .id(SSU.id(name))
                .category(CATEGORY)
                .layer(layers)
                .build());
    }

    static boolean pointerActive(Screen screen) {
        if (screen instanceof ControllerScreen) return true;
        Minecraft minecraft = Minecraft.getInstance();
        if (WarpBar.hovered(guiX(minecraft), guiY(minecraft))) return true;
        if (!(screen instanceof InventoryScreen) || !InventoryButtons.active()) return false;
        return InventoryButtons.panelHovered(guiX(minecraft), guiY(minecraft));
    }

    static Slot hoveredItemSlot(Screen screen) {
        if (!StrayersSkyblockUtilsClient.isInSkyblock || !(screen instanceof AbstractContainerScreen<?>) || !(screen instanceof HoveredSlot hovered)) return null;
        Slot slot = hovered.ssu$hoveredSlot();
        return slot != null && slot.hasItem() ? slot : null;
    }

    static double guiX(Minecraft minecraft) {
        var window = minecraft.getWindow();
        return minecraft.mouseHandler.xpos() * window.getGuiScaledWidth() / Math.max(1, window.getScreenWidth());
    }

    static double guiY(Minecraft minecraft) {
        var window = minecraft.getWindow();
        return minecraft.mouseHandler.ypos() * window.getGuiScaledHeight() / Math.max(1, window.getScreenHeight());
    }

    static Controller controller() {
        return ControlifyApi.get().getCurrentController().orElse(null);
    }

    static boolean latched(ActionAccessor accessor) {
        Controller controller = controller();
        if (controller == null || accessor == null) return false;
        Action action = accessor.onOrNull(controller);
        return action != null && action.latch().isLatchActive();
    }

    static float continuous(Controller controller, ActionAccessor accessor) {
        if (accessor == null) return 0f;
        Action action = accessor.onOrNull(controller);
        return action == null ? 0f : action.continuous().getContinuous();
    }

    static boolean pulsed(ActionAccessor accessor, Controller controller) {
        if (accessor == null) return false;
        Action action = accessor.onOrNull(controller);
        return action != null && action.pulse().consumeAllPulses();
    }

    private static void tick(Minecraft minecraft) {
        Controller controller = controller();
        if (controller == null || !ControlifyApi.get().currentInputMode().isController()) return;

        if (pulsed(OPEN_HUD_EDITOR, controller)) ScreenOpener.openNextTick(HudEditScreen::new);
        if (pulsed(OPEN_BUTTON_EDITOR, controller)) ScreenOpener.openNextTick(ButtonEditScreen::new);
        if (pulsed(OPEN_SETTINGS, controller)) ScreenOpener.openNextTick(ConfigScreen::create);

        Screen screen = minecraft.gui.screen();
        Slot slot = hoveredItemSlot(screen);
        if (slot != null) {
            AbstractContainerScreen<?> container = (AbstractContainerScreen<?>) screen;
            if (pulsed(SLOT_COPY_ICON, controller)) SlotActions.copyIcon(slot);
            if (pulsed(SLOT_PIN_RECIPE, controller)) SlotActions.pinRecipe(container, slot);
            if (pulsed(SLOT_WIKI, controller)) SlotActions.wiki(container, slot);
            else if (pulsed(SLOT_COFL, controller)) SlotActions.cofl(container, slot);
        }

        if (pulsed(NOTIFICATIONS, controller)) OnScreenNotification.toggleFocusedMenu();
        if (!OnScreenNotification.focusedMenuOpen()) return;
        if (pulsed(MENU_UP, controller)) OnScreenNotification.moveSelection(-1);
        if (pulsed(MENU_DOWN, controller)) OnScreenNotification.moveSelection(1);
        if (pulsed(MENU_PREVIOUS, controller)) OnScreenNotification.switchNotification(-1);
        if (pulsed(MENU_NEXT, controller)) OnScreenNotification.switchNotification(1);
        if (pulsed(MENU_BACK, controller)) OnScreenNotification.closeMenu();
        else if (pulsed(MENU_CONFIRM, controller)) OnScreenNotification.confirmSelection();
    }

    private static final class Bridge implements ControllerSupport.Bridge {
        @Override
        public boolean active() {
            ControlifyApi api = ControlifyApi.get();
            return api.currentInputMode().isController() && api.getCurrentController().isPresent();
        }

        @Override
        public boolean shiftHeld() {
            return active() && latched(SHIFT);
        }

        @Override
        public boolean ctrlHeld() {
            return active() && latched(CTRL);
        }

        @Override
        public Component glyph(ControllerSupport.Glyph glyph) {
            return switch (glyph) {
                case CLICK -> ActionGlyphs.action(CLICK);
                case RIGHT_CLICK -> ActionGlyphs.action(RIGHT_CLICK);
                case SHIFT -> ActionGlyphs.action(SHIFT);
                case CTRL -> ActionGlyphs.action(CTRL);
                case SCROLL -> ActionGlyphs.action(SCROLL_UP);
                case MOVE -> ActionGlyphs.action(VMOUSE_MOVE);
                case SNAP -> ActionGlyphs.action(VMOUSE_SNAP);
                case NOTIFICATIONS -> ActionGlyphs.action(NOTIFICATIONS);
                case MENU_CONFIRM -> ActionGlyphs.action(MENU_CONFIRM);
                case MENU_BACK -> ActionGlyphs.action(MENU_BACK);
                case MENU_PREVIOUS -> ActionGlyphs.action(MENU_PREVIOUS);
                case MENU_NEXT -> ActionGlyphs.action(MENU_NEXT);
                case WIKI -> ActionGlyphs.action(SLOT_WIKI);
                case COFL -> ActionGlyphs.action(SLOT_COFL);
                case PIN_RECIPE -> ActionGlyphs.action(SLOT_PIN_RECIPE);
                case COPY_ICON -> ActionGlyphs.action(SLOT_COPY_ICON);
                case KEYBOARD -> ActionGlyphs.action(KEYBOARD);
            };
        }

        @Override
        public void rumble(ControllerSupport.Rumble rumble) {
            switch (rumble) {
                case NOTIFICATION -> NOTIFICATION_RUMBLE.fire();
                case PARTY_INVITE -> PARTY_INVITE_RUMBLE.fire();
                case CARRY_DONE -> CARRY_DONE_RUMBLE.fire();
                case PUSH_TO_TALK -> PUSH_TO_TALK_RUMBLE.fire();
            }
        }

        @Override
        public float tooltipStick() {
            Controller controller = controller();
            return controller == null ? 0f : continuous(controller, TOOLTIP_RIGHT) - continuous(controller, TOOLTIP_LEFT);
        }
    }
}
