package com.dloi.bulkterminal.integration.jei;

import java.util.List;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.ingredients.ITypedIngredient;

import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.network.PacketDistributor;

import appeng.client.gui.me.common.RepoSlot;

import com.dloi.bulkterminal.client.BulkTerminalScreen;
import com.dloi.bulkterminal.net.MarkItemPayload;

/** 把终端当前所有 RepoSlot 的包围矩形作为一个 JEI 物品拖放目标。 */
public final class BulkTerminalGhostIngredientHandler
        implements IGhostIngredientHandler<BulkTerminalScreen> {

    @Override
    public <I> List<Target<I>> getTargetsTyped(
            BulkTerminalScreen screen,
            ITypedIngredient<I> ingredient,
            boolean doStart) {
        if (!VanillaTypes.ITEM_STACK.equals(ingredient.getType())) {
            return List.of();
        }

        var stack = ingredient.getItemStack().orElse(ItemStack.EMPTY);
        if (stack.isEmpty()) {
            return List.of();
        }

        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;

        for (var slot : screen.getMenu().slots) {
            if (slot instanceof RepoSlot && slot.isActive()) {
                minX = Math.min(minX, slot.x);
                minY = Math.min(minY, slot.y);
                maxX = Math.max(maxX, slot.x + 16);
                maxY = Math.max(maxY, slot.y + 16);
            }
        }

        if (minX == Integer.MAX_VALUE) {
            return List.of();
        }

        var area = new Rect2i(
                screen.getGuiLeft() + minX,
                screen.getGuiTop() + minY,
                maxX - minX,
                maxY - minY);
        return List.of(new MarkTarget<>(area, screen.getMenu().containerId));
    }

    @Override
    public void onComplete() {
    }

    private record MarkTarget<I>(Rect2i area, int containerId) implements Target<I> {
        @Override
        public Rect2i getArea() {
            return area;
        }

        @Override
        public void accept(I ingredient) {
            if (ingredient instanceof ItemStack stack && !stack.isEmpty()) {
                PacketDistributor.sendToServer(
                        new MarkItemPayload(containerId, stack.copyWithCount(1)));
            }
        }
    }
}
