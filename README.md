# AssistKey

**一点唤起 Android 默认数字助理。** 将 ChatGPT 设为默认助理，就能从桌面、自定义按键或控制中心发起语音对话。

Android 8.0+ · 无需 Root、无障碍或 Shizuku · 无网络权限 · [MIT](LICENSE) · [English](README.en.md)

## 快速开始

1. 在手机上安装并登录想用的助理，例如 ChatGPT。先在该应用里试一次语音，确认麦克风可用。
2. 安装 AssistKey，长按桌面图标，打开 **使用指南 → 选择默认数字助理**。在系统的默认应用中选中 ChatGPT。如果系统未列出目标应用，AssistKey 无法替它注册为助理。
3. 点击 **试一试**。以后可以直接点桌面图标，也可以使用下面任一入口。

| 入口 | 设置方法 |
| --- | --- |
| 自定义侧键 | 打开一次 AssistKey，在按键设置的应用服务中选 **语音直达**。如果只支持打开应用，选 AssistKey。 |
| 桌面 | 长按图标选择 **语音直达**，或在使用指南中将它固定到桌面。快捷方式会请求关闭转场动画，系统可能忽略此请求。 |
| 控制中心 | 下拉编辑磁贴，添加 **语音直达**。英文系统的磁贴名为 **AssistKey**。Android 13 起也可在指南中请求添加。锁屏时先解锁。 |
| 长按电源键 | 如果系统提供“数字助理”选项，直接选择即可，无需 AssistKey 常驻。如果允许绑定应用或快捷方式，按侧键方法设置。 |

**按键限制**　如果长按电源键只能选择原厂助手或关机菜单，本应用不能抢占该按键。设置默认数字助理和修改电源键行为是两个独立操作。可参考 [Pixel 手势设置](https://support.google.com/pixelphone/answer/7443425?hl=zh-Hans)。

## 兼容性与测试

本项目使用 Android 的标准入口。最低安装版本为 Android 8.0，实际可用性取决于系统桌面、快捷设置和所选助理。助理是否显示语音球、是否支持屏幕上下文、是否可在锁屏上运行均由系统和助理决定。

- vivo X300 Pro / OriginOS 7 的旧版 Lite 1.3 已验证“应用服务 → 语音直达”能唤起 ChatGPT，且在该设备上解决了桌面模糊。公开版使用独立包名，可以并存，需重新绑定按键。
- 公开版 1.0.0-beta.1 已完成构建、签名与包结构检查，尚待真机验证。欢迎按 [测试清单](tests/DEVICES.md) 反馈结果。
- 若看不到快捷方式，打开一次应用并重新进入按键设置。若看到“未能唤起助理”，先解锁并检查默认助理。若系统仍只唤起原厂助手，尝试控制中心磁贴。

## 实现与隐私

透明前台窗口获得焦点后调用 [Activity.showAssist](https://developer.android.com/reference/android/app/Activity#showAssist(android.os.Bundle))。系统接受后立即关闭窗口。首次返回 false 时，若仍有焦点，将在约 100 毫秒后重试一次。系统通过 [TileService](https://developer.android.com/develop/ui/views/quicksettings-tiles) 按需绑定磁贴。应用不监听按键，不启动常驻服务。

清单不请求任何权限。应用不读取屏幕、不录音、不联网、不收集日志。调用系统助理时，Android 可能根据你的设置向所选助理提供屏幕上下文。助理本身的麦克风使用、数据处理和账户要求适用其自身规则。

## 从源码构建

在 Linux 或 WSL 上准备 JDK 17 或 21、Python 3、zip、Android SDK Platform 35 和 Build Tools 35.0.0。设置 ANDROID_HOME 后运行以下命令。

```bash
bash build.sh
```

输出文件为 `build/AssistKey.apk`。脚本自动检查签名、对齐、权限、入口与中英文资源。默认使用用户目录下的本地调试密钥。正式发布前请使用自己的签名库，运行 `KEYSTORE=/path/to/release.p12 bash build.sh`，妥善保管密钥和密码。不同签名不能直接覆盖安装。

独立开源项目，与 OpenAI、Google 及手机厂商无隶属关系。
