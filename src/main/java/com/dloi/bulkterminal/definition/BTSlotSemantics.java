package com.dloi.bulkterminal.definition;

import appeng.menu.SlotSemantic;
import appeng.menu.SlotSemantics;

/**
 * 本模组自定义的槽位语义。
 *
 * <p>{@link #MARK_SLOT} 是大宗终端界面上的「标记槽」：玩家从 JEI 拖拽物品到该槽，
 * 服务端拦截 SET_FILTER 后给优先级最高的空闲大宗盘打标记（见
 * {@code BulkTerminalMenu#setFilter} 与 {@code PanelOps#markToFreeCell}）。
 */
public final class BTSlotSemantics {
    public static final SlotSemantic MARK_SLOT = SlotSemantics.register("bulkterminal:mark_slot", false);

    private BTSlotSemantics() {
    }
}
