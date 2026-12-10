package com.dloi.bulkterminal.client;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import appeng.client.gui.widgets.AE2Button;

import com.dloi.bulkterminal.BulkTerminal;

/**
 * 纯展示的数值牌：外观同 {@link BTButton}（{@code bulkterminal:manage_button}），
 * 但不响应点击、悬停与聚焦，不会高亮；文字复用 AE2Button 的静态渲染。
 */
class BTStatBadge extends Button {
    /** sprite id 对应 {@code textures/gui/sprites/manage_button.png} */
    private static final ResourceLocation SPRITE = ResourceLocation.fromNamespaceAndPath(
            BulkTerminal.MOD_ID, "manage_button");

    BTStatBadge(Component message, int x, int y, int width) {
        super(x, y, width, 16, message, b -> {
        }, DEFAULT_NARRATION);
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        RenderSystem.enableBlend();
        guiGraphics.blitSprite(SPRITE, getX(), getY(), width, height);

        // 正常态 = 0xF2F2F2 白字、无阴影，参数 (内边距 2, 正常态 yOffset=1)
        AE2Button.renderButtonText(guiGraphics, Minecraft.getInstance().font, getMessage(),
                getX() + 2, getY(), getX() + getWidth() - 2, getY() + getHeight(), 1, 0xFFF2F2F2);
    }
}
