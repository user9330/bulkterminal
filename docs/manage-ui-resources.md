# 压缩管理入口图标与管理页图片（重绘指南）

本文只说明**本模组自有的管理页静态图片**：入口图标、管理页背景、按钮、输入框、滚动条。
用途是让作者以后可以**只替换 PNG** 就完成一次重绘，不需要改动 Java 代码，也不需要替换 AE2 的全局资源。

## 1. 命名空间与来源

- 全部管理相关的静态图片都放在**本模组命名空间**下：
  `src/main/resources/assets/bulkterminal/textures/gui/`
- **首版是从 AE2 资源中提取的派生图**（裁切/复制/重命名），暂时保持 AE2 原外观，
  **并不是已完成的原创重绘**。若将来做原创重绘，直接替换同名 PNG 即可。
- 今后只改对应 PNG 即可生效，**不需要**再去替换 AE2 的 `states.png` 或其它全局 `ae2` 资源。
- 管理页里的**物品图标与文字**不在此列：它们**不应在这里静态化**，应继续由 Minecraft 渲染，
  以保留模型、组件、附魔效果和语言字体等行为（技术上可以截取成静态图，但那样会丢失上述效果）。

## 2. 资源清单与像素规格

尺寸/透明通道/像素锐度**不能随意改动**；改了就必须同步改对应代码常量或 `.png.mcmeta`。

| 文件（相对 `assets/bulkterminal/textures/gui/`） | 尺寸 | 用途 / 约束 |
| --- | --- | --- |
| `manage_icon.png` | 16×16 | 压缩管理入口图标 |
| `mark_bookmarks.png` | 16×16 | 大宗存储终端右上角「一键标记 JEI 收藏」按钮图标（对应 AE 原终端合成状态按钮的位置；用户提供，字节原样入 jar）。注意与 `manage_icon.png` 是**两个不同文件**：本文件是收藏标记按钮，`manage_icon.png` 是压缩管理入口图标，互不共用 |
| `manage_entry_bg.png` | 18×20 | 入口按钮普通态底图 |
| `manage_entry_bg_focus.png` | 18×20 | 入口按钮聚焦态底图 |
| `manage_entry_bg_hover.png` | 18×20 | 入口按钮悬停态底图 |
| `manage_back_bg.png` | 20×20 | 返回按钮底图 |
| `manage_back_bg_focus.png` | 22×22 | 返回按钮聚焦/选中底图（比普通态大 2×2） |
| `manage_back_arrow.png` | 16×16 | 返回箭头 |
| `manage_dialog_bg.png` | 256×256 | 管理页对话框背景，**九patch，边缘 4px**，内部平铺 |
| `manage_text_field.png` | 128×128 | 输入框，三行状态，每行高 12：y=0 正常、y=12 不可编辑、y=24 聚焦；每行左端 1px、中段 126px、右端 1px |
| `sprites/manage_button.png` | 200×20 | 按钮普通态，**九切片 border 3** |
| `sprites/manage_button_disabled.png` | 200×20 | 按钮禁用态，同尺寸同 border |
| `sprites/manage_button_highlighted.png` | 200×20 | 按钮高亮态，同尺寸同 border |
| `sprites/manage_scroller.png` | 12×15 | 滚动条滑块 |
| `sprites/manage_scroller_disabled.png` | 12×15 | 滚动条禁用态滑块 |

- 三个按钮 sprite 各带同名 `.png.mcmeta`，内容为 `nine_slice` 200×20、`border: 3`。
  **mcmeta 是 sprite 切分定义，必须随图一起保留**；改尺寸需同步改 mcmeta 的 width/height/border。
- GUI atlas 的 sprite id 形如 `bulkterminal:manage_button`、`bulkterminal:manage_scroller`，
  **不带 `textures/gui/...` 路径前缀**；普通贴图 id 才是 `bulkterminal:textures/gui/xxx.png`。
  重绘时不要把 sprite 挪出 `textures/gui/sprites/`，否则 sprite id 解析不到。
- 已废弃的 `manage_card_icon.png`（死资源，无任何引用）已删除，重绘时不要再新建同名文件。

## 3. AE2 样式 JSON 的边界

- AE2 StyleManager 要求样式文件仍放在
  `src/main/resources/assets/ae2/screens/terminals/bulkterminal_manage.json`，
  **该路径不要改**。
- 该 JSON 里只写布局与控件名；按当前实现，**所有管理页图片都来自 `bulkterminal` 命名空间**，不由 JSON 引用。
- `AESubScreen` 相关行为保持 AE2 原样，本模组只替换外观皮肤，不改行为语义。
- **不要**复制整张 AE2 `states.png`，也**不要**用本模组资源替换全局 `ae2` 资源
  （那会污染所有 AE2 界面），只保留上面列出的本模组自有图片。

## 4. 编辑工作流

1. 用图像编辑器打开目标 PNG，按第 2 节的**原始像素尺寸**新建画布，保留透明通道与像素锐度。
2. 只改像素，不改画布尺寸；如确需改尺寸，同步更新相关 Java 常量与 `.png.mcmeta`。
3. 放入 `src/main/resources/assets/bulkterminal/textures/gui/`（sprite 放 `sprites/` 子目录）。
4. 运行中可用资源包**覆盖同一命名空间的同名路径**热重载验证（`F3+T`），不必每次完整构建。
5. 完整构建需对应 JDK：`mc/1.21.1`（MC 1.21.1）用 **JDK 21**，`port/26.1.2`（MC 26.1.2）用 **JDK 25**；
   `test/` 目录下有对应版本的 jar 供联调，**两个版本目录下的同名 jar 内容不同，不要互换**。

## 5. 许可

- AE2 的美术资源采用 **CC BY-NC-SA 3.0**；本模组首版派生图同样是该许可的派生作品。
- **代码**部分为 LGPLv3，两者互不影响。
- 派生图必须保留 `src/main/resources/META-INF/THIRD_PARTY_NOTICES.md` 中的署名与说明。
- 只有在图片真正被替换为本项目**原创**美术后，才可相应更新该 notice；
  **不自动推定**原创替换后即可去掉许可声明——保留来源说明始终是安全做法。
