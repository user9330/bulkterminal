package com.dloi.bulkterminal.client;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import appeng.client.gui.widgets.AE2Button;

import com.dloi.bulkterminal.BulkTerminal;

/**
 * 管理页按钮：皮肤换成 {@code bulkterminal:manage_button*} 三态 sprite，
 * 文字三色与滚动截断沿用 {@link AE2Button}。
 */
public class BTButton extends AE2Button {
    /** 与 AE2 的 {@code ae2:button*} 一一对应（含 nine_slice mcmeta） */
    private static final WidgetSprites SPRITES = new WidgetSprites(
            ResourceLocation.fromNamespaceAndPath(BulkTerminal.MOD_ID, "manage_button"),
            ResourceLocation.fromNamespaceAndPath(BulkTerminal.MOD_ID, "manage_button_disabled"),
            ResourceLocation.fromNamespaceAndPath(BulkTerminal.MOD_ID, "manage_button_highlighted"));

    public BTButton(int x, int y, int width, int height, Component label, OnPress onPress) {
        super(x, y, width, height, label, onPress);
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        var minecraft = Minecraft.getInstance();
        guiGraphics.setColor(1.0f, 1.0f, 1.0f, alpha);
        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        guiGraphics.blitSprite(SPRITES.get(active, isHovered()),
                getX(), getY(), getWidth(), getHeight());
        guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);

        // 与 AE2Button 一致：禁用 0x413F54 / 悬停 0x517497 / 正常 0xF2F2F2
        if (!active) {
            renderButtonText(guiGraphics, minecraft.font, 2,
                    0x413f54 | Mth.ceil(alpha * 255.0f) << 24, -1);
        } else if (isHovered()) {
            renderButtonText(guiGraphics, minecraft.font, 2,
                    0x517497 | Mth.ceil(alpha * 255.0f) << 24, 0);
        } else {
            renderButtonText(guiGraphics, minecraft.font, 2,
                    0xf2f2f2 | Mth.ceil(alpha * 255.0f) << 24, 1);
        }
    }
}
