package com.dloi.bulkterminal.storage;

import java.util.LinkedHashSet;
import java.util.WeakHashMap;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.network.handling.IPayloadContext;

import appeng.api.stacks.AEItemKey;

import com.dloi.bulkterminal.BulkTerminal;
import com.dloi.bulkterminal.menu.BulkTerminalMenu;
import com.dloi.bulkterminal.net.MarkBookmarksPayload;
import com.dloi.bulkterminal.part.BulkTerminalPart;

/** Marks JEI bookmarks onto free bulk cells from the bulk storage terminal, without moving items. */
public final class BookmarkMarking {
    // Payload handlers use NeoForge's default MAIN thread; no synchronization is needed.
    private static final WeakHashMap<ServerPlayer, Long> LAST_REQUEST = new WeakHashMap<>();
    private static final int COOLDOWN_TICKS = 20;

    private BookmarkMarking() {
    }

    public static void handle(MarkBookmarksPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }
        BulkTerminal.LOGGER.info("收藏标记: 收到请求 containerId={} count={}",
                payload.containerId(), payload.items().size());

        try {
            if (!(player.containerMenu instanceof BulkTerminalMenu menu)) {
                BulkTerminal.LOGGER.warn("收藏标记拒绝: 当前菜单不是大宗终端菜单");
                return;
            }
            if (payload.containerId() != menu.containerId) {
                BulkTerminal.LOGGER.warn("收藏标记拒绝: containerId 不匹配");
                return;
            }
            if (!menu.stillValid(player)) {
                BulkTerminal.LOGGER.warn("收藏标记拒绝: 菜单已失效");
                return;
            }
            if (!(menu.getHost() instanceof BulkTerminalPart part)) {
                BulkTerminal.LOGGER.warn("收藏标记拒绝: 菜单宿主不是大宗终端部件");
                return;
            }
            if (!menu.getLinkStatus().connected()) {
                BulkTerminal.LOGGER.warn("收藏标记拒绝: 终端未连接网络");
                return;
            }

            var node = part.getGridNode();
            if (node == null || !node.isActive()) {
                BulkTerminal.LOGGER.warn("收藏标记拒绝: 网格节点不存在或未激活");
                return;
            }

            var host = part.getHost();
            if (host == null) {
                BulkTerminal.LOGGER.warn("收藏标记拒绝: 部件宿主为空");
                return;
            }
            var location = host.getLocation();
            var level = player.serverLevel();
            var pos = location.getPos();
            // AE's native menu validity does not enforce this physical terminal range.
            if (!location.isInWorld(level)
                    || !level.hasChunkAt(pos)
                    || level.getBlockEntity(pos) != host.getBlockEntity()
                    || host.getPart(part.getSide()) != part
                    || player.distanceToSqr(Vec3.atCenterOf(pos)) > 64
                    || payload.items().size() > MarkBookmarksPayload.MAX_ITEMS) {
                BulkTerminal.LOGGER.warn("收藏标记拒绝: 位置/范围/条目数校验未通过");
                return;
            }

            long now = level.getGameTime();
            var previous = LAST_REQUEST.get(player);
            if (previous != null && now - previous < COOLDOWN_TICKS) {
                BulkTerminal.LOGGER.warn("收藏标记拒绝: 请求过于频繁(冷却期内)");
                return;
            }
            // Consume the cooldown before scanning, including when no cell can be marked.
            LAST_REQUEST.put(player, now);

            var keys = new LinkedHashSet<AEItemKey>();
            for (var stack : payload.items()) {
                if (!stack.isEmpty()) {
                    var key = AEItemKey.of(stack);
                    if (key != null) {
                        keys.add(key);
                    }
                }
            }
            if (keys.isEmpty()) {
                BulkTerminal.LOGGER.warn("收藏标记拒绝: 去重后无有效物品键");
                return;
            }

            var storage = part.getBulkInventory();
            if (storage == null) {
                player.displayClientMessage(Component.literal("终端存储视图尚未初始化"), false);
                BulkTerminal.LOGGER.warn("收藏标记拒绝: 存储视图尚未初始化");
                return;
            }
            storage.invalidate();
            var entries = storage.entries();
            var marker = storage.marker();

            int marked = 0;
            int skipped = 0;
            int notMarked = 0;
            for (var key : keys) {
                if (marker.isAlreadyMarkedOrStoring(entries, key)) {
                    skipped++;
                    continue;
                }

                // Entries are priority-sorted; marker reads live host components after each mark.
                var target = entries.stream().filter(marker::canMark).findFirst();
                if (target.isPresent() && marker.mark(target.get(), key)) {
                    marked++;
                } else {
                    notMarked++;
                }
            }

            player.displayClientMessage(Component.translatable(
                    "gui.bulkterminal.mark_bookmarks_result", marked, skipped, notMarked), false);
            BulkTerminal.LOGGER.info("收藏标记: 完成 marked={} skipped={} notMarked={} entries={}",
                    marked, skipped, notMarked, entries.size());

            if (marked > 0) {
                // Refresh zero-inventory marks through one snapshot for the whole batch.
                storage.invalidate();
                PanelOps.sendSnapshot(part, player);
            }
        } catch (Exception e) {
            BulkTerminal.LOGGER.warn("忽略无效的收藏批量标记请求", e);
        }
    }
}
