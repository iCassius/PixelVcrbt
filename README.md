# PixelVcrbt

为 Google 电话补齐语音起呼时的运营商视频彩铃显示。

- 包名：`io.github.icassius.pixelvcrbt`
- 实测设备：Pixel 10 Pro XL（其他机型/版本未单独验证）

## 环境要求

- 支持 Modern API 101+ 的 LSPosed（目标 API 102）
- 作用域仅勾选 **Google 电话（`com.google.android.dialer`）**

## 作用原理

- **早期媒体视图接管**：通过 LSPosed 注入 Google 电话进程，按结构化特征匹配 `InCallService` 入口与视频通话回调；在语音起呼（early media）阶段定位并接管远端视频渲染视图（`RemoteViewFinder`），避免黑屏或误选预览画面。
- **音频路由保持**：保留用户设定的听筒、蓝牙或扬声器路由，避免彩铃早期媒体触发异常自动免提。
- **前置参数有界兜底**：检查以下 4 项视频/IMS 依赖参数，缺失时在有限次数内尝试补写，若被系统或运营商配置覆盖则停止重试；状态页通过实时探针与普通电话状态权限检查运行状态，无需 Root。
  - `carrier_vt_available_bool`
  - `imsvt.video_on_default_bearer_supported_bool`
  - `vendor.ims.carrier_video_over_lte_bool`
  - `vendor.ims.carrier_video_over_wifi_bool`

## 安装与使用

1. 安装 APK，在 LSPosed 中启用模块并仅勾选 Google 电话。
2. 授予模块普通“电话状态”权限。
3. 重启 Google 电话并打开一次，前往模块状态页确认运行状态。
4. 拨打已开通视频彩铃的号码进行测试。

## 已知问题

系统通话记录会将视频彩铃记为视频通话。

## 下载与更新

通过 [GitHub Releases](https://github.com/iCassius/PixelVcrbt/releases) 或 Xposed 官方仓库下载更新。
