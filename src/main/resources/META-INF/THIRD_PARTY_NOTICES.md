# Third-Party Notices

本模组（Bulk Terminal）的**代码**以 LGPLv3 授权（见项目根目录 `LICENSE`）。
以下第三方资源来自 **Applied Energistics 2 (AE2)**，其授权与代码不同，单独说明。

## Applied Energistics 2 — 界面美术资源（派生基线）

本模组「压缩管理」界面首版使用的部分 GUI 图片，是从 **AE2 19.2.18** 的发行 jar 中
**提取原始像素、重命名（必要时裁切）**得到的派生资源，仅作可替换的视觉基线，
后续可由本项目自行重绘。它们**不是** AE2 的代码，也不适用 LGPLv3。

| 本模组文件 | 来源（AE2 19.2.18） | 处理方式 |
| --- | --- | --- |
| `assets/bulkterminal/textures/gui/manage_text_field.png` (128×128) | `assets/ae2/textures/guis/text_field.png` | 原样复制 + 重命名（三行状态：0 正常 / 12 不可编辑 / 24 聚焦） |
| `assets/bulkterminal/textures/gui/sprites/manage_button.png` | `assets/ae2/textures/gui/sprites/button.png` | 复制 + 重命名 |
| `assets/bulkterminal/textures/gui/sprites/manage_button.png.mcmeta` | `button.png.mcmeta` | 复制 + 重命名（`nine_slice` 200×20、border 3） |
| `assets/bulkterminal/textures/gui/sprites/manage_button_disabled.png` | `button_disabled.png` | 复制 + 重命名 |
| `assets/bulkterminal/textures/gui/sprites/manage_button_disabled.png.mcmeta` | `button_disabled.png.mcmeta` | 复制 + 重命名 |
| `assets/bulkterminal/textures/gui/sprites/manage_button_highlighted.png` | `button_highlighted.png` | 复制 + 重命名 |
| `assets/bulkterminal/textures/gui/sprites/manage_button_highlighted.png.mcmeta` | `button_highlighted.png.mcmeta` | 复制 + 重命名 |
| `assets/bulkterminal/textures/gui/sprites/manage_scroller.png` (12×15) | `assets/ae2/textures/gui/sprites/big_scroller.png` | 复制 + 重命名 |
| `assets/bulkterminal/textures/gui/sprites/manage_scroller_disabled.png` (12×15) | `big_scroller_disabled.png` | 复制 + 重命名 |

压缩管理入口图标 `assets/bulkterminal/textures/gui/manage_icon.png` 由用户提供的
`GUI/管理页面按钮.png` 原字节复制（16×16）。本文件仅记录资源来源，不对该图像的授权作出判断。

本模组此前已存在的管理页视觉基线（同样来自 AE2 19.2.18 的 `states.png`，
逐像素核对一致，未作改绘）：

| 本模组文件 | 来源区域（`assets/ae2/textures/guis/states.png`） |
| --- | --- |
| `manage_entry_bg.png` (18×20) | `(176, 128, 18×20)`（工具栏按钮普通态及其右侧邻接像素） |
| `manage_entry_bg_focus.png` (18×20) | `(194, 128, 18×20)`（工具栏按钮聚焦态） |
| `manage_entry_bg_hover.png` (18×20) | `(212, 128, 18×20)`（工具栏按钮悬停态） |
| `manage_back_bg.png` (20×20) | `(160, 192, 20×20)`（`TabButton` 底图） |
| `manage_back_bg_focus.png` (22×22) | `(160, 224, 22×22)`（`TabButton` 聚焦/选中底图） |
| `manage_back_arrow.png` (16×16) | `(96, 16, 16×16)`，即 `Icon.BACK` |
| `manage_dialog_bg.png` (256×256) | `assets/ae2/textures/guis/background.png`（原样复制与重命名） |

### 授权

AE2 的**贴图与模型**采用 **Creative Commons Attribution-NonCommercial-ShareAlike 3.0
Unported (CC BY-NC-SA 3.0)**：

- 版权：© 2020 Ridanisaurus Rid；© 2013–2020 AlgorithmX2 et al
- 许可全文：<https://creativecommons.org/licenses/by-nc-sa/3.0/>
- 来源项目：<https://github.com/AppliedEnergistics/Applied-Energistics-2>
- 来源文件清单（AE2 19.2.18 发行版）：`assets/ae2/textures/guis/states.png`、
  `assets/ae2/textures/guis/text_field.png`、`assets/ae2/textures/gui/sprites/button*.png`、
  `assets/ae2/textures/gui/sprites/big_scroller*.png`

因此，**上述派生图片同样以 CC BY-NC-SA 3.0 提供**（署名同 AE2）。
它们不得用于商业用途，且再分发时须保留同样的许可与署名。
本项目的其余代码仍按 LGPLv3 授权；两者互不影响。

如果后续将这些图片替换为本项目原创的美术资源，可相应更新本文件并移除对应条目。
