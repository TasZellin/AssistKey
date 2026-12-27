# 真机测试 / Device checks

记录手机型号、Android 版本、系统版本、所选默认助理及其应用版本、AssistKey 版本。仅提交与问题有关的信息，请勿上传序列号、账号或私人聊天截图。

Include the model, OS and app versions, selected assistant and trigger. Omit device IDs and private screen content.

| 测试 / Test | 预期结果 / Expected |
| --- | --- |
| 点图标 / Tap icon | 助理只唤起一次。Assistant opens once. |
| 长按图标 / Hold icon | 使用指南可用。首次运行后有语音直达。Setup and Voice shortcut appear on supported launchers. |
| 固定快捷方式 / Pin | 同意后桌面出现图标。取消不影响主入口。Confirm or cancel without breaking the app. |
| 自定义键 / Mapped key | 桌面和其他应用中分别触发，记录是否模糊或黑屏。Try from home and another app. Record any transition. |
| 磁贴 / Tile | 解锁时点击可唤起。安全锁屏时需先通过解锁。Try from unlocked and locked states. |
| 无默认助理 / No assistant | 不循环请求，不留下遮罩。No loop or stuck overlay. |
| 关闭 / Dismiss | 返回之前的界面。Return to the previous screen. |

对不可配置的按键标记“不适用”。Mark unavailable hardware remapping as N/A.
