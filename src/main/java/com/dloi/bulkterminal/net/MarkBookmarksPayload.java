package com.dloi.bulkterminal.net;

import java.util.List;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

import com.dloi.bulkterminal.BulkTerminal;

/**
 * 客户端在大宗存储终端点击「标记收藏」时发送的批量标记请求。
 *
 * <p>只传物品本身（完整组件、数量 1），服务端按 {@link appeng.api.stacks.AEItemKey}
 * 去重后逐个标记到空闲大宗盘。列表长度在解码阶段就限制为 {@link #MAX_ITEMS}，
 * 超过上限的包在 {@code ByteBufCodecs.list(int)} 里直接拒绝，不会进入业务逻辑。
 */
public record MarkBookmarksPayload(int containerId, List<ItemStack> items) implements CustomPacketPayload {
    /** 单次请求允许的最大物品数量（客户端收藏过多时应提示减少后重试）。 */
    public static final int MAX_ITEMS = 256;

    public static final Type<MarkBookmarksPayload> TYPE =
            new Type<>(BulkTerminal.makeId("mark_bookmarks"));

    private static final StreamCodec<RegistryFriendlyByteBuf, List<ItemStack>> ITEMS_CODEC =
            ItemStack.validatedStreamCodec(ItemStack.OPTIONAL_STREAM_CODEC)
                    .apply(ByteBufCodecs.list(MAX_ITEMS));

    public static final StreamCodec<RegistryFriendlyByteBuf, MarkBookmarksPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    MarkBookmarksPayload::containerId,
                    ITEMS_CODEC,
                    MarkBookmarksPayload::items,
                    MarkBookmarksPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}