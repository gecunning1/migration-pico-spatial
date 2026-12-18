# 迁徙 V33 · PICO OS 6 应用内 WebXR 技术验证

独立开发包 `com.gecunning.migration.spatial`。保留原版 V33 游戏资源和已批准的星球图标；不使用系统浏览器启动意图、内置 HTTP 服务或外部游戏 URL。PICO OS 6 的应用内 WebView 接管 WebXR 会话，Spatial SDK 管理启动活动及平面窗口。开发包不覆盖旧版 `com.gecunning.migration`。首个渲染器仍是 V33 的 Three.js/WebXR，不等于已把游戏重写成原生空间场景。

## 本地验证
- JDK 17 或 21、Android SDK 35、官方模板声明的 Spatial SDK 6.3.4。
- 构建：`./gradlew --no-daemon :app:assembleDebug`
- 资产核验：`python3 tools/verify-offline-assets.py app/build/outputs/apk/debug/app-debug.apk`
- APK 使用应用内本地 HTTPS 源 `https://appassets.androidplatform.net/game/index.html`。非该源的请求不允许访问。发布构建不配置发行私钥。

## 真机 / 官方模拟器验收（仍待执行）
1. 在有官方 PICO OS 6 WebView 的设备上启动独立测试 APK；确认没有跳转至 PICO 浏览器。
2. 断开网络后冷启动，等待应用内首页；日志 `adb logcat -s MigrationSpatialXR` 应显示 `secure`、`hasXR`、`immersive` 均为 true。
3. 从首页用手柄通过用户交互进入沉浸 VR，确认显示头部姿态与手柄定位。
4. 按实际首场景引导进行两次可辨识触发（场景与状态变化应真实发生），检查音效、图像与模型没有丢失。
5. 从原版 VR 菜单退出至应用内首页后再次进入，并复测至少一次。
6. 单独确认 Vibe Lab 的云端构建/识别；设备能运行不代表站内分发资格或云端打包通过。

参考文档：[PICO WebXR](https://developer.picoxr.com/document/web/webxr/) · [Android 加载应用内内容](https://developer.android.com/develop/ui/views/layout/webapps/load-local-content) · [PICO Vibe Lab 打包要求](https://developer.picoxr.com/document/distribute/pico-vibelab-requirements/)。

素材归属与许可见 [第三方素材说明](THIRD_PARTY_NOTICES.md)，本仓库不另行授权原有第三方素材。
