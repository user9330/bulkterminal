package com.dloi.bulkterminal.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import appeng.client.gui.style.Blitter;

/**
 * 终端工具栏上的「压缩管理」入口按钮：16×16 点击区，底图为 18×20 三态
 * {@code manage_entry_bg*.png}，图标为 16×16 {@code manage_icon.png}（源自用户提供的
 * {@code GUI/管理页面按钮.png}，原字节复制）。
 *
 * <p>绘制坐标照 AE2 {@code IconButton}：底图 {@code (x-1, y+hover)} 18×20、
 * 图标 {@code (x, y+1+hover)}，悬停整体下移 1px，才不会与相邻工具栏按钮错位。
 */
public class BulkManageButton extends BTPictureButton {
    private static final ResourceLocation BG = texture("manage_entry_bg.png");
    private static final ResourceLocation BG_FOCUS = texture("manage_entry_bg_focus.png");
    private static final ResourceLocation BG_HOVER = texture("manage_entry_bg_hover.png");
    private static final ResourceLocation ICON = texture("manage_icon.png");

    public BulkManageButton(Runnable onPress) {
        super(Component.translatable("gui.bulkterminal.manage_open"), b -> onPress.run());
        this.width = 16;
        this.height = 16;
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // 悬停优先，其余按聚焦/普通；与 AE2 工具栏按钮的三态选择顺序一致
        var background = isHovered() ? BG_HOVER : isFocused() ? BG_FOCUS : BG;
        int yOffset = isHovered() ? 1 : 0;

        var blitter = Blitter.texture(background, 18, 20)
                .src(0, 0, 18, 20)
                .dest(getX() - 1, getY() + yOffset, 18, 20)
                .zOffset(2);

        if (!active) {
            blitter.opacity(0.5f);
        }

        blitter.blit(guiGraphics);

        // 图标 16×16 居中于底图，悬停时与底图一起下移
        var icon = Blitter.texture(ICON, 16, 16)
                .src(0, 0, 16, 16)
                .dest(getX(), getY() + 1 + yOffset, 16, 16)
                .zOffset(3);

        if (!active) {
            icon.opacity(0.5f);
        }

        icon.blit(guiGraphics);
    }
}
