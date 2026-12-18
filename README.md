# 迁徙 V33 · PICO OS 6 应用内 WebXR 技术验证

独立开发包 `com.gecunning.migration.spatial`。保留原版 V33 游戏资源和已批准的星球图标；不使用系统浏览器启动意图、内置 HTTP 服务或外部游戏 URL。PICO OS 6 的应用内 WebView 接管 WebXR 会话，Spatial SDK 管理启动活动及平面窗口。开发包不覆盖旧版 `com.gecunning.migration`。首个渲染器仍是 V33 的 Three.js/WebXR，不等于已把游戏重写成原生空间场景。

## 本地验证
- JDK 17 或 21、Android SDK 35、官方模板声明的 Spatial SDK 6.3.4。
- 构建：`./gradlew --no-daemon :app:assembleDebug`
- 资产核验：`python3 tools/verify-offline-assets.py app/build/outputs/apk/debug/app-debug.apk`
- APK 使用应用内本地 HTTPS 源 `https://appassets.androidplatform.net/game/index.html`。非该源的请求不允许访问。发布构建不配置发行私钥。

参考文档：[PICO WebXR](https://developer.picoxr.com/document/web/webxr/) · [Android 加载应用内内容](https://developer.android.com/develop/ui/views/layout/webapps/load-local-content) · [PICO Vibe Lab 打包要求](https://developer.picoxr.com/document/distribute/pico-vibelab-requirements/)。

素材归属与许可见 [第三方素材说明](THIRD_PARTY_NOTICES.md)，本仓库不另行授权原有第三方素材。
