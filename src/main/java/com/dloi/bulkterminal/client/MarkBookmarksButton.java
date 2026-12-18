package com.dloi.bulkterminal.client;

import java.util.List;
import java.util.function.IntConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

import appeng.client.gui.style.Blitter;
import appeng.client.gui.widgets.ITooltip;

import com.dloi.bulkterminal.BulkTerminal;

/** 本终端的收藏标记入口；通过回调隔离可选的 JEI 依赖。 */
public final class MarkBookmarksButton extends Button implements ITooltip {
    private static final ResourceLocation BACKGROUND = BulkTerminal.makeId("textures/gui/manage_back_bg.png");
    private static final ResourceLocation FOCUSED_BACKGROUND = BulkTerminal.makeId("textures/gui/manage_back_bg_focus.png");
    private static final ResourceLocation ICON = BulkTerminal.makeId("textures/gui/mark_bookmarks.png");
    private static IntConsumer bookmarkMarker;

    public MarkBookmarksButton(int containerId) {
        super(0, 0, 20, 20, Component.translatable("gui.bulkterminal.mark_bookmarks"), ignored -> {
            var marker = bookmarkMarker;
            if (marker != null) {
                marker.accept(containerId);
            } else {
                BulkTerminal.LOGGER.warn("JEI runtime callback is not bound; bookmark marker is unavailable");
                Minecraft.getInstance().gui.getChat().addMessage(
                        Component.translatable("gui.bulkterminal.mark_bookmarks_unavailable"));
            }
        }, DEFAULT_NARRATION);
        updateAvailability();
    }

    public static void setBookmarkMarker(IntConsumer marker) {
        bookmarkMarker = marker;
    }

    public void updateAvailability() {
        visible = ModList.get().isLoaded("jei");
        active = visible;
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean focused = isFocused() || isHovered();
        int size = focused ? 22 : 20;
        Blitter.texture(focused ? FOCUSED_BACKGROUND : BACKGROUND, size, size)
                .src(0, 0, size, size).dest(getX(), getY(), size, size).zOffset(2).blit(graphics);
        Blitter.texture(ICON, 16, 16).src(0, 0, 16, 16)
                .dest(getX() + 2, getY() + 2, 16, 16).zOffset(3).blit(graphics);
    }

    @Override
    public Rect2i getTooltipArea() {
        return new Rect2i(getX(), getY(), getWidth(), getHeight());
    }

    @Override
    public boolean isTooltipAreaVisible() {
        return visible;
    }

    @Override
    public List<Component> getTooltipMessage() {
        return List.of(getMessage());
    }
}
