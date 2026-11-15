package com.dloi.bulkterminal.client;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.gui.components.Button;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import appeng.api.config.ActionItems;
import appeng.api.config.Settings;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.me.common.MEStorageScreen;
import appeng.client.gui.me.common.Repo;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ActionButton;
import appeng.client.gui.widgets.SettingToggleButton;
import appeng.client.gui.widgets.VerticalButtonBar;
import appeng.menu.me.common.GridInventoryEntry;

import com.dloi.bulkterminal.menu.BulkTerminalMenu;
import com.dloi.bulkterminal.net.PanelClientState;

/**
 * 大宗终端的客户端界面。
 *
 * <p>在 AE2 {@link MEStorageScreen} 之上做以下定制：
 * <ol>
 *   <li>保留「终端风格」（TERMINAL_STYLE）切换按钮（可修改终端高度）；</li>
 *   <li>移除「视图模式」（VIEW_MODE）切换按钮——本终端只显示已标记物品、没有合成体系；
 *       「排序按」（SORT_BY）与「排序顺序」（SORT_DIRECTION）保留；</li>
 *   <li>移除 AE2 原设置齿轮，换成打开本模组设置子界面的齿轮（不含三项合成相关设置）；
 *       「配置可见类型」（KeyTypeSelectionButton，能量/物品/流体筛选）由
 *       {@link BulkTerminalMenu#canConfigureTypeFilter()} 返回 false 从源头移除；</li>
 *   <li>在垂直按钮栏最底部（最下面按钮的下方）加入「大宗盘管理」入口
 *       （{@link BulkManageButton}，压缩卡物品图标），直接打开管理子界面，不经过设置界面；
 *       「打开指南」按钮因此保持在按钮栏首位。</li>
 * </ol>
 *
 * <p><b>按钮栏生命周期（已核实 19.2.18 字节码）：</b>垂直按钮栏在 AEBaseScreen 构造器中创建，
 * 工具栏按钮在 {@code MEStorageScreen} 构造器中一次性加入——每个屏幕实例的按钮列表天然稳定，
 * 不会累积重复。这里在 init 时做一次<b>幂等清理</b>（剔除不需要的按钮 + 注册我们的齿轮），
 * 反射失败时保留 AE2 原状。
 */
public class BulkTerminalScreen extends MEStorageScreen<BulkTerminalMenu> {
    private static final Logger LOGGER = LoggerFactory.getLogger(BulkTerminalScreen.class);

    private ActionButton settingsButton;
    private BulkManageButton manageButton;

    /** 服务端同步的「被标记物品」集合（数量 0 也显示）。 */
    private final Set<AEKey> markedItems = new HashSet<>();
    /** 上次每个物品数量是否为 0（抖动检测）。 */
    private final Map<AEKey, Boolean> lastZero = new HashMap<>();
    /** 每个物品的 0↔非0 翻转次数。 */
    private final Map<AEKey, Integer> flipCounts = new HashMap<>();
    /** 已判定为抖动的物品（固定沉底）。 */
    private final Set<AEKey> pinnedBottom = new HashSet<>();
    /** Repo 原本的 view 更新监听器（链式保留）。 */
    private Runnable originalViewListener;
    /** 是否已链式接管 Repo 的 view 更新监听器（防 init 重入重复链接导致递归）。 */
    private boolean viewListenerChained;

    public BulkTerminalScreen(BulkTerminalMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
    }

    @Override
    public void init() {
        super.init();

        // 标记槽始终为空，悬停提示说明用途（走 AppEngSlot 的 empty tooltip）
        menu.getMarkSlot().setEmptyTooltip(
                () -> List.of(Component.literal("拖拽物品到此处打标记")));

        if (settingsButton == null) {
            settingsButton = new ActionButton(ActionItems.TERMINAL_SETTINGS, this::openSettings);
        }

        if (manageButton == null) {
            manageButton = new BulkManageButton(this::openManage);
        }

        var toolbar = getToolbarButtons();

        if (toolbar == null) {
            // 无法访问按钮栏（理论上不会发生）：保留 AE2 原状，仅补注册我们的齿轮与管理入口
            if (!children().contains(settingsButton)) {
                addRenderableWidget(settingsButton);
            }
            if (!children().contains(manageButton)) {
                addRenderableWidget(manageButton);
            }
            raiseHelpButton();
            LOGGER.warn("无法访问 AE2 垂直按钮栏，保留原按钮布局");
            return;
        }

        // 1. 幂等剔除不需要的按钮（含上次 init 遗留的我们自己的两个按钮）
        var it = toolbar.iterator();

        while (it.hasNext()) {
            var b = it.next();

            if (b == settingsButton || b == manageButton || shouldRemove(b)) {
                it.remove();
                removeWidget(b);
            }
        }

        // 2. 管理入口放到按钮栏最底部（最下面按钮的下方），「打开指南」保持按钮栏首位
        toolbar.add(settingsButton);
        toolbar.add(manageButton);

        if (!children().contains(manageButton)) {
            addRenderableWidget(manageButton);
        }

        if (!children().contains(settingsButton)) {
            addRenderableWidget(settingsButton);
        }

        // 「打开指南」按钮渲染置顶 + 点击最先命中（见 BTScreens）
        raiseHelpButton();

        menu.panelRefresh();   // 请求一次快照，拿到被标记物品集合
        chainViewListener();   // 链式接管 Repo 的 view 更新监听器
    }

    @Override
    public void containerTick() {
        super.containerTick();
        enforceToolbarLayout();
    }

    /**
     * 每 tick 兜底：把我们的两个按钮强制回按钮栏列表末尾（视觉 = 工具栏最底部）并保持可见。
     * 真机上曾出现按钮被其它流程挤到列表中间的情况，这里不依赖 init 时机。
     */
    private void enforceToolbarLayout() {
        var list = getToolbarButtons();

        if (list == null) {
            return;
        }

        int n = list.size();

        if (n >= 2 && list.get(n - 2) == settingsButton && list.get(n - 1) == manageButton
                && settingsButton.visible && manageButton.visible) {
            return;
        }

        list.remove(settingsButton);
        list.remove(manageButton);
        list.add(settingsButton);
        list.add(manageButton);
        settingsButton.visible = true;
        manageButton.visible = true;
    }

    /**
     * 「打开指南」按钮渲染置顶 + 点击最先命中（见 {@link BTScreens}）。
     */
    private void raiseHelpButton() {
        var help = BTScreens.findHelpButton(this);

        if (help != null && children().contains(help)) {
            removeWidget(help);
            addRenderableWidget(help);
        }
    }

    /**
     * 是否剔除该按钮。
     *
     * <p>剔除：AE2 原设置齿轮（本界面上唯一的 ActionButton，替换为本模组裁剪版）、
     * 「视图模式」（VIEW_MODE）切换按钮。
     * 保留：搜索模式、「终端风格」（TERMINAL_STYLE）、排序按（SORT_BY）、
     * 排序方向（SORT_DIRECTION）、指南等。
     */
    private static boolean shouldRemove(Button b) {
        if (b instanceof ActionButton) {
            return true; // 原版设置齿轮
        }

        if (b instanceof SettingToggleButton<?> toggle) {
            return toggle.getSetting() == Settings.VIEW_MODE;
        }

        return false;
    }

    /**
     * 读取 AEBaseScreen.verticalToolbar 内部的按钮列表（可变引用）。
     *
     * @return 按钮列表；反射失败时返回 null
     */
    @SuppressWarnings("unchecked")
    @org.jetbrains.annotations.Nullable
    private List<Button> getToolbarButtons() {
        try {
            var field = AEBaseScreen.class.getDeclaredField("verticalToolbar");
            field.setAccessible(true);
            var bar = (VerticalButtonBar) field.get(this);

            var listField = VerticalButtonBar.class.getDeclaredField("buttons");
            listField.setAccessible(true);
            return (List<Button>) listField.get(bar);
        } catch (Throwable t) {
            LOGGER.warn("访问 AE2 垂直按钮栏失败", t);
            return null;
        }
    }

    /** 链式接管 Repo.view 更新监听器：保留原监听器（updateScrollbar），追加我们的沉底逻辑。 */
    private void chainViewListener() {
        if (viewListenerChained) {
            return;
        }
        viewListenerChained = true;

        try {
            var field = Repo.class.getDeclaredField("updateViewListener");
            field.setAccessible(true);
            originalViewListener = (Runnable) field.get(repo);
            // 只有成功捕获原监听器才接管；失败则保持 AE2 原监听器，本模组功能安全降级
            repo.setUpdateViewListener(this::onViewUpdated);
        } catch (Throwable t) {
            originalViewListener = null;
        }
    }

    private void onViewUpdated() {
        // 先补假条目，滚动条范围才能计入数量 0 的物品
        stabilizeView();
        if (originalViewListener != null) {
            originalViewListener.run();
        }
    }

    /** 反射读取 Repo 的 view 列表（字段名 "view"，AE2 两版一致）。失败返回 null（降级不做事）。 */
    @SuppressWarnings("unchecked")
    @org.jetbrains.annotations.Nullable
    private List<GridInventoryEntry> getView() {
        try {
            var field = Repo.class.getDeclaredField("view");
            field.setAccessible(true);
            return (List<GridInventoryEntry>) field.get(repo);
        } catch (Throwable t) {
            return null;
        }
    }

    /** 从管理界面快照刷新「被标记物品」集合（filterId 非空的行）。 */
    private void refreshMarkedItems() {
        markedItems.clear();
        var snapshot = PanelClientState.peek();
        for (var row : snapshot.rows()) {
            if (!row.filterId().isEmpty()) {
                var key = itemKeyById(row.filterId());
                if (key != null) {
                    markedItems.add(key);
                }
            }
        }
    }

    /** 字符串物品 ID → AEItemKey（解析失败返回 null）。 */
    private static AEItemKey itemKeyById(String id) {
        try {
            var item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).orElse(null);
            return item == null ? null : AEItemKey.of(item.getDefaultInstance());
        } catch (Throwable t) {
            return null;
        }
    }

    /** 需求 2 + 3：补充数量 0 的被标记物品、检测抖动、把抖动物品沉底。 */
    private void stabilizeView() {
        // 搜索时跳过：搜索会按关键词过滤 view，此时「不在 view 里」不等于「无库存」，
        // 补假条目会把仍有库存、只是被搜索过滤掉的物品误补成 0 数量。
        if (!repo.getSearchString().isEmpty()) {
            return;
        }

        var view = getView();
        if (view == null) {
            return;
        }

        refreshMarkedItems();

        // 需求 2：被标记但不在 view 里（数量 0）的物品，补一个 storedAmount=0 的占位条目
        for (var key : markedItems) {
            boolean present = false;
            for (var e : view) {
                if (key.equals(e.getWhat())) {
                    present = true;
                    break;
                }
            }
            if (!present) {
                view.add(new GridInventoryEntry(-1, key, 0, 0, false));
            }
        }

        // 需求 3：检测 0↔非0 翻转，累计 2 次即判定为抖动
        for (var entry : view) {
            var key = entry.getWhat();
            boolean isZero = entry.getStoredAmount() == 0;
            Boolean prev = lastZero.get(key);
            if (prev != null && prev != isZero) {
                int n = flipCounts.merge(key, 1, Integer::sum);
                if (n >= 2) {
                    pinnedBottom.add(key);
                }
            }
            lastZero.put(key, isZero);
        }

        // 需求 3 + 4：稳定排序，抖动物品沉底，其余保持 AE2 原序。
        // 但暂停（按住 Shift）时与 AE2 一致不重排，避免误点击。
        if (!repo.isPaused()) {
            view.sort(Comparator.comparing(e -> pinnedBottom.contains(e.getWhat())));
        }
    }

    private void openSettings() {
        this.switchToScreen(new BTTerminalSettingsScreen(this));
    }

    private void openManage() {
        this.switchToScreen(new BulkCellManageScreen(this));
    }
}
