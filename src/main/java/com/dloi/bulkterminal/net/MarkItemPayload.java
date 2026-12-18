package com.dloi.bulkterminal.net;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

import com.dloi.bulkterminal.BulkTerminal;

/** 客户端从 JEI 拖入终端显示区域时发送的标记请求。 */
public record MarkItemPayload(int containerId, ItemStack stack) implements CustomPacketPayload {
    public static final Type<MarkItemPayload> TYPE =
            new Type<>(BulkTerminal.makeId("mark_item"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MarkItemPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    MarkItemPayload::containerId,
                    ItemStack.validatedStreamCodec(ItemStack.OPTIONAL_STREAM_CODEC),
                    MarkItemPayload::stack,
                    MarkItemPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
