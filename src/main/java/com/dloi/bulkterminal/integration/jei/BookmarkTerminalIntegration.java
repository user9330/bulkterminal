package com.dloi.bulkterminal.integration.jei;

import mezz.jei.api.runtime.IJeiRuntime;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import com.dloi.bulkterminal.BulkTerminal;
import com.dloi.bulkterminal.client.BulkTerminalScreen;
import com.dloi.bulkterminal.client.MarkBookmarksButton;
import com.dloi.bulkterminal.net.MarkBookmarksPayload;

/** JEI-only bookmark reader and sender for the bulk storage terminal. */
final class BookmarkTerminalIntegration {
    private static IJeiRuntime runtime;

    static void setRuntime(IJeiRuntime value) {
        runtime = value;
        MarkBookmarksButton.setBookmarkMarker(BookmarkTerminalIntegration::mark);
        BulkTerminal.LOGGER.info("收藏标记: JEI runtime 已绑定回调");
    }

    static void clearRuntime() {
        runtime = null;
        MarkBookmarksButton.setBookmarkMarker(null);
        BulkTerminal.LOGGER.info("收藏标记: JEI runtime 已解绑回调");
    }

    private static void mark(int containerId) {
        var minecraft = Minecraft.getInstance();
        var connection = minecraft.getConnection();
        if (minecraft.player == null || connection == null) {
            BulkTerminal.LOGGER.warn("收藏标记拒绝: 未在游戏内会话");
            return;
        }
        if (!(minecraft.screen instanceof BulkTerminalScreen screen)) {
            BulkTerminal.LOGGER.warn("收藏标记拒绝: 当前界面不是大宗终端");
            return;
        }
        if (screen.getMenu().containerId != containerId) {
            BulkTerminal.LOGGER.warn("收藏标记拒绝: containerId 与当前菜单不匹配");
            return;
        }
        if (runtime == null) {
            BulkTerminal.LOGGER.warn("收藏标记拒绝: JEI runtime 为空");
            feedback("gui.bulkterminal.mark_bookmarks_unavailable");
            return;
        }
        if (!NetworkRegistry.hasChannel(connection, MarkBookmarksPayload.TYPE.id())) {
            BulkTerminal.LOGGER.warn("收藏标记拒绝: 服务端未注册收藏协议");
            feedback("gui.bulkterminal.mark_bookmarks_unsupported");
            return;
        }

        try {
            var items = JeiBookmarkReader.read(runtime);
            BulkTerminal.LOGGER.info("收藏标记: 已读取 containerId={} 去重物品数={}", containerId, items.size());
            if (items.isEmpty()) {
                feedback("gui.bulkterminal.mark_bookmarks_empty");
            } else if (items.size() > MarkBookmarksPayload.MAX_ITEMS) {
                feedback("gui.bulkterminal.mark_bookmarks_too_many", MarkBookmarksPayload.MAX_ITEMS);
            } else {
                PacketDistributor.sendToServer(new MarkBookmarksPayload(containerId, items));
                BulkTerminal.LOGGER.info("收藏标记: 已发送 containerId={} count={}", containerId, items.size());
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            BulkTerminal.LOGGER.warn("无法读取 JEI 收藏", e);
            feedback("gui.bulkterminal.mark_bookmarks_unavailable");
        }
    }

    private static void feedback(String key, Object... arguments) {
        Minecraft.getInstance().gui.getChat().addMessage(Component.translatable(key, arguments));
    }
}
