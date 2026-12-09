package com.skyblockutils.features.hud;

import com.skyblockutils.ModKeyBindings;
import com.skyblockutils.config.ModConfig;
import com.skyblockutils.features.NpcFinder;
import com.skyblockutils.utils.ClipboardUtils;
import com.skyblockutils.utils.ModStyle;
import com.skyblockutils.utils.RoundedRect;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class MessageHistoryScreen extends Screen {
    private static final SystemToast.SystemToastId COPY_TOAST = new SystemToast.SystemToastId(2000L);

    final MessageHud hud;
    private EditBox searchBox;

    public MessageHistoryScreen(MessageHud hud) {
        super(Component.literal(hud.title));
        this.hud = hud;
    }

    @Override
    protected void init() {
        int[] bounds = hud.searchBarBounds();
        this.searchBox = new EditBox(this.font, bounds[0] + 4, bounds[1] + 2, bounds[2] - 8, bounds[3], Component.literal("Search"));
        this.searchBox.setMaxLength(100);
        this.searchBox.setBordered(false);
        this.searchBox.setCanLoseFocus(false);
        this.searchBox.setHint(Component.literal("Search..."));
        this.searchBox.setValue(hud.searchQuery());
        this.searchBox.setResponder(value -> {
            hud.setSearch(value);
            this.updateSearchColor();
        });
        this.updateSearchColor();
        this.addRenderableWidget(this.searchBox);
    }

    @Override
    protected void setInitialFocus() {
        this.setInitialFocus(this.searchBox);
    }

    private void updateSearchColor() {
        this.searchBox.setTextColor(hud.hasNoMatch() ? 0xFFFF5555 : 0xFFE0E0E0);
    }

    @Override
    public void extractBackground(final @NotNull GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
    }

    @Override
    public void extractRenderState(final @NotNull GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
        hud.renderPinned(graphics);
        int[] bounds = hud.searchBarBounds();
        int accent = 0xFF000000 | ModStyle.getColor(ModConfig.INSTANCE.colorStyle, ModStyle.ColorType.MAIN);
        RoundedRect.panel(graphics, bounds[0], bounds[1], bounds[0] + bounds[2], bounds[1] + bounds[3], 3, ModStyle.COLOR_BACKGROUND, accent);
        super.extractRenderState(graphics, mouseX, mouseY, a);
    }

    @Override
    public boolean keyPressed(final KeyEvent event) {
        if (event.isConfirmation()) {
            this.onClose();
            return true;
        }
        if (ModKeyBindings.COPY_SYSTEM_MESSAGE_KEY.matches(event) && this.copyHovered()) return true;
        return super.keyPressed(event);
    }

    private boolean copyHovered() {
        double mouseX = this.minecraft.mouseHandler.xpos() * this.width / this.minecraft.getWindow().getWidth();
        double mouseY = this.minecraft.mouseHandler.ypos() * this.height / this.minecraft.getWindow().getHeight();
        return this.copyAt(mouseX, mouseY);
    }

    private boolean copyAt(final double mouseX, final double mouseY) {
        String text = hud.messageTextAt(mouseX, mouseY);
        if (text == null) return false;
        ClipboardUtils.copyTextToClipboard(text);
        SystemToast.addOrUpdate(this.minecraft.gui.toastManager(), COPY_TOAST,
                Component.literal("Copied"), Component.literal(hud.copiedText));
        return true;
    }

    @Override
    public boolean mouseClicked(final @NotNull MouseButtonEvent event, final boolean doubleClick) {
        if (ModKeyBindings.COPY_SYSTEM_MESSAGE_KEY.matchesMouse(event) && this.copyAt(event.x(), event.y())) return true;
        if (event.button() == 0 && !this.searchBox.isMouseOver(event.x(), event.y())) {
            boolean insert = this.minecraft.hasShiftDown();
            Style clicked = hud.findStyleAt(event.x(), event.y(), insert);
            if (clicked != null && this.handleComponentClicked(clicked, insert)) return true;
        }
        if (event.button() == 1 && !this.searchBox.isMouseOver(event.x(), event.y())) {
            Style clicked = hud.findStyleAt(event.x(), event.y(), false);
            if (clicked != null && clicked.getClickEvent() instanceof ClickEvent.RunCommand(String command) && command.startsWith("/snpc ")) {
                NpcFinder.handleWarpCallback(command.substring(6));
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
        hud.scrollHistory(Mth.clamp(scrollY, -1.0, 1.0));
        return true;
    }

    @Override
    public void removed() {
        hud.resetPinnedState();
    }

    private boolean handleComponentClicked(final Style clicked, final boolean insert) {
        if (insert) {
            if (clicked.getInsertion() == null) return false;
            this.openChat(clicked.getInsertion());
            return true;
        }

        ClickEvent event = clicked.getClickEvent();
        if (event == null) return false;

        if (event instanceof ClickEvent.SuggestCommand(String command)) {
            this.openChat(command);
            return true;
        }

        defaultHandleGameClickEvent(event, this.minecraft, this);
        return true;
    }

    private void openChat(final String text) {
        this.minecraft.gui.setScreen(new ChatScreen(text, false));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean isAllowedInPortal() {
        return true;
    }
}