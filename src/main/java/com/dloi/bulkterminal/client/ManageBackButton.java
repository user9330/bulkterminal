package com.dloi.bulkterminal.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * 管理子界面的返回键：底图（20×20，聚焦/悬停 22×22）+ 返回箭头（16×16），
 * 贴图取自本模组；位置照 AE2 {@code TabButton}，底图与箭头都画在 {@code (x, y)} /
 * {@code (x+2, y+2)}，箭头经 z-offset 叠在底图之上。
 */
public class ManageBackButton extends BTPictureButton {
    private static final ResourceLocation BG = texture("manage_back_bg.png");
    private static final ResourceLocation BG_FOCUS = texture("manage_back_bg_focus.png");
    private static final ResourceLocation ARROW = texture("manage_back_arrow.png");

    public ManageBackButton(Component label, OnPress onPress) {
        super(label, onPress);
        this.width = 20;
        this.height = 20;
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (isFocused() || isHovered()) {
            blitTexture(guiGraphics, BG_FOCUS, 22, 22, getX(), getY(), 2);
        } else {
            blitTexture(guiGraphics, BG, 20, 20, getX(), getY(), 2);
        }

        blitTexture(guiGraphics, ARROW, 16, 16, getX() + 2, getY() + 2, 3);
    }
}
