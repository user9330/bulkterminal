/*
 * Adapted from Applied Energistics 2's AETextField
 * (https://github.com/AppliedEnergistics/Applied-Energistics-2).
 * Copyright (c) 2013 - 2014, AlgorithmX2, All rights reserved.
 * Licensed under the GNU Lesser General Public License v3; see LICENSE.
 */
package com.dloi.bulkterminal.client;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;

import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import appeng.client.Point;
import appeng.client.gui.style.Blitter;
import appeng.client.gui.style.PaletteColor;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.IResizableWidget;
import appeng.client.gui.widgets.ITooltip;

import com.dloi.bulkterminal.BulkTerminal;

/**
 * 管理页文本框：基于 AE2 19.2.18 的 {@code AETextField} 适配（源码 LGPL，见
 * THIRD_PARTY_NOTICES）；背景贴图来自本模组，文本/光标/选区绘制沿用 Minecraft EditBox。
 */
public class BTTextField extends EditBox implements IResizableWidget, ITooltip {
    /** 与 AE2 同尺寸（128×128）；三行状态：0 正常 / 12 不可编辑 / 24 聚焦 */
    private static final Blitter BLITTER = Blitter.texture(
            ResourceLocation.fromNamespaceAndPath(BulkTerminal.MOD_ID, "textures/gui/manage_text_field.png"),
            128, 128);

    private static final int PADDING = 2;
    /** 中段最宽 126px（128 减去左右各 1px 端帽） */
    private static final int MAX_MIDDLE_WIDTH = 126;

    private final int fontPad;
    private final ScreenStyle style;
    private List<Component> tooltipMessage = Collections.emptyList();

    /** 与 AE2 WidgetContainer.addTextField 相同的选区色（ARGB） */
    private int selectionColor;

    /** 未聚焦且内容为空时显示的提示文本 */
    @Nullable
    private Component placeholder;

    public BTTextField(ScreenStyle style, Font font, int x, int y, int width, int height) {
        super(font, x + PADDING, y + PADDING,
                width - 2 * PADDING - font.width("_"), height - 2 * PADDING,
                Component.empty());

        this.style = style;
        this.fontPad = font.width("_");

        // 取值与 AE2 WidgetContainer.addTextField 完全一致（管理页此前走的就是该路径）：
        // 关闭原版边框、纯白字、默认最大长度 25（搜索框随后自行放宽）、选区色 0xFF000080
        setBordered(false);
        setMaxLength(25);
        setTextColor(0xFFFFFF);
        setSelectionColor(0xFF000080);
        setVisible(true);
    }

    /** 把点击区扩到整块可见底图（含 padding），避免边框区域点不中 */
    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        var bounds = getVisualBounds();
        return mouseX >= bounds.left && mouseX < bounds.right
                && mouseY >= bounds.top && mouseY < bounds.bottom;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // padding 上的点击先夹进 EditBox 自身范围，否则 EditBox 会当作界外点击
        if (isMouseOver(mouseX, mouseY)) {
            mouseX = Mth.clamp(mouseX, getX(), getX() + width - 1);
            mouseY = Mth.clamp(mouseY, getY(), getY() + height - 1);
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (super.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }

        // 聚焦时吞掉其余按键（Tab/Esc 除外），防止输入 e 直接把界面关掉
        return isFocused() && canConsumeInput()
                && keyCode != GLFW.GLFW_KEY_TAB
                && keyCode != GLFW.GLFW_KEY_ESCAPE;
    }

    @Override
    public void move(Point pos) {
        setX(pos.getX() + PADDING);
        setY(pos.getY() + PADDING);
    }

    @Override
    public void resize(int width, int height) {
        setWidth(width - 2 * PADDING - fontPad);
        this.height = height - 2 * PADDING;
    }

    public void selectAll() {
        // AE2 用 getMaxLength() 作选区终点；这里用内容长度，全选效果不变
        moveCursorTo(0, false);
        setHighlightPos(getValue().length());
    }

    public void setSelectionColor(int selectionColor) {
        this.selectionColor = selectionColor;
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!isVisible()) {
            return;
        }

        int yOffset = 0;

        if (!isEditable()) {
            yOffset = 12;
        } else if (isFocused()) {
            yOffset = 24;
        }

        var bounds = getVisualBounds();

        // 左端帽 + 可伸缩中段 + 右端帽，绘制语义与 AETextField 完全一致
        BLITTER.src(0, yOffset, 1, 12)
                .dest(bounds.left, bounds.top)
                .blit(guiGraphics);
        int middleWidth = Math.min(MAX_MIDDLE_WIDTH, bounds.right - bounds.left - 2);
        BLITTER.src(1, yOffset, middleWidth, 12)
                .dest(bounds.left + 1, bounds.top)
                .blit(guiGraphics);
        BLITTER.src(127, yOffset, 1, 12)
                .dest(bounds.right - 1, bounds.top)
                .blit(guiGraphics);

        // EditBox 只画文本/光标/选区（已 setBordered(false)，不会再叠原版底图）
        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);

        if (placeholder != null && !isFocused() && getValue().isEmpty()) {
            var font = Minecraft.getInstance().font;
            guiGraphics.drawString(font, placeholder, getX(), getY(),
                    style.getColor(PaletteColor.TEXTFIELD_PLACEHOLDER).toARGB(), false);
        }
    }

    @Override
    public void renderHighlight(GuiGraphics guiGraphics, int minX, int minY, int maxX, int maxY) {
        if (!isFocused()) {
            return;
        }

        // 与 AE2 AETextField.renderHighlight 一致：X 交换后向内收 1px，再 Y 交换、
        // 上边界上移 2px，最后夹进文本框范围
        if (minX < maxX) {
            int swap = minX;
            minX = maxX;
            maxX = swap;
        }

        minX += 1;
        maxX -= 1;

        if (minY < maxY) {
            int swap = minY;
            minY = maxY;
            maxY = swap;
        }

        minY -= 2;
        maxX = Mth.clamp(maxX, getX(), getX() + width);
        minX = Mth.clamp(minX, getX(), getX() + width);

        RenderSystem.enableColorLogicOp();
        RenderSystem.logicOp(GlStateManager.LogicOp.OR_REVERSE);
        guiGraphics.fill(minX, minY, maxX, maxY, selectionColor);
        RenderSystem.disableColorLogicOp();
    }

    @Override
    public Rect2i getTooltipArea() {
        return new Rect2i(getX() - PADDING, getY() - PADDING,
                width + 2 * PADDING + fontPad, height + 2 * PADDING);
    }

    @Override
    public boolean isTooltipAreaVisible() {
        return visible;
    }

    @Override
    public List<Component> getTooltipMessage() {
        return tooltipMessage;
    }

    public void setTooltipMessage(List<Component> tooltipMessage) {
        this.tooltipMessage = Objects.requireNonNull(tooltipMessage);
    }

    public void setPlaceholder(Component placeholder) {
        this.placeholder = placeholder;
    }

    public Component getPlaceholder() {
        return placeholder;
    }

    /** 可见底图范围（含 padding 与尾部 caret 宽度）：点击区、提示区、背景片都基于它 */
    private VisualBounds getVisualBounds() {
        int left = getX() - PADDING;
        int top = getY() - PADDING;
        int right = left + width + 2 * PADDING + fontPad;
        return new VisualBounds(left, top, right, top + height + 2 * PADDING);
    }

    private record VisualBounds(int left, int top, int right, int bottom) {
    }
}
