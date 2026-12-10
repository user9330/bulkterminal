package com.dloi.bulkterminal.client;

import java.util.Collections;
import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import appeng.client.gui.style.Blitter;
import appeng.client.gui.widgets.ITooltip;

import com.dloi.bulkterminal.BulkTerminal;

/**
 * 本模组自绘按钮的底座：贴图一律取自 {@code bulkterminal:textures/gui/}，
 * 不读 AE2 / MEGA 的图集；并补上 AE2 工具栏所需的 tooltip 协议。
 */
abstract class BTPictureButton extends Button implements ITooltip {
    protected BTPictureButton(Component message, OnPress onPress) {
        super(0, 0, 16, 16, message, onPress, Button.DEFAULT_NARRATION);
    }

    protected static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(BulkTerminal.MOD_ID, "textures/gui/" + name);
    }

    /** 画整张贴图（src 与 dest 同尺寸），不带 z 偏移 */
    protected static void blitTexture(GuiGraphics guiGraphics, ResourceLocation texture, int texWidth,
            int texHeight, int x, int y) {
        blitTexture(guiGraphics, texture, texWidth, texHeight, x, y, 0);
    }

    /** 同上，带 z 偏移（叠加层用，如箭头画在底图之上） */
    protected static void blitTexture(GuiGraphics guiGraphics, ResourceLocation texture, int texWidth,
            int texHeight, int x, int y, int zOffset) {
        Blitter.texture(texture, texWidth, texHeight)
                .src(0, 0, texWidth, texHeight)
                .dest(x, y, texWidth, texHeight)
                .zOffset(zOffset)
                .blit(guiGraphics);
    }

    @Override
    public Rect2i getTooltipArea() {
        return new Rect2i(getX(), getY(), width, height);
    }

    @Override
    public boolean isTooltipAreaVisible() {
        return visible;
    }

    @Override
    public List<Component> getTooltipMessage() {
        return Collections.singletonList(getMessage());
    }
}
