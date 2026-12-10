package com.dloi.bulkterminal.net;

import net.minecraft.server.level.ServerPlayer;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import appeng.api.stacks.AEItemKey;

import com.dloi.bulkterminal.BulkTerminal;
import com.dloi.bulkterminal.menu.BulkTerminalMenu;
import com.dloi.bulkterminal.part.BulkTerminalPart;
import com.dloi.bulkterminal.storage.BookmarkMarking;

/**
 * 网络包注册。S2C 快照的处理器只在客户端执行，引用的 {@link PanelClientState}
 * 是纯数据类，无客户端专属依赖。
 */
@SuppressWarnings("removal")
@EventBusSubscriber(modid = BulkTerminal.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class BTNetwork {
    private BTNetwork() {
    }

    @SubscribeEvent
    public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");

        registrar.playToClient(
                PanelSnapshotPayload.TYPE,
                PanelSnapshotPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> PanelClientState.accept(payload)));

        registrar.playToServer(
                MarkItemPayload.TYPE,
                MarkItemPayload.STREAM_CODEC,
                BTNetwork::handleMarkItem);

        registrar.optional().playToServer(
                MarkBookmarksPayload.TYPE,
                MarkBookmarksPayload.STREAM_CODEC,
                BookmarkMarking::handle);
    }

    /** 服务端只接受当前确实打开大宗终端的玩家请求；其余伪造或失效请求一律忽略。 */
    private static void handleMarkItem(MarkItemPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }

        context.enqueueWork(() -> handleMarkItemOnServer(payload, player));
    }

    private static void handleMarkItemOnServer(MarkItemPayload payload, ServerPlayer player) {
        try {
            if (!(player.containerMenu instanceof BulkTerminalMenu menu)
                    || payload.containerId() != menu.containerId
                    || !menu.stillValid(player)
                    || !(menu.getHost() instanceof BulkTerminalPart)) {
                return;
            }

            var stack = payload.stack();
            if (stack == null || stack.isEmpty()) {
                return;
            }

            var key = AEItemKey.of(stack);
            if (key != null) {
                menu.markDraggedItem(key);
            }
        } catch (Exception e) {
            // 网络输入不可信：无效组件或失效菜单安全忽略，不让处理链断开。
            BulkTerminal.LOGGER.warn("忽略无效的大宗终端拖拽标记请求", e);
        }
    }
}
