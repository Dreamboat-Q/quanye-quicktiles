# 进度 · QuickTiles

> 2026-12-27 起：GitHub 为唯一维护入口，本地源码/APK/构建目录已清理；以后从这里读进度。

## 当前状态（2026-12-27）

- 最新版本：1.1.0（versionCode 2），包名 `com.quanye.quicktiles`，minSdk 29
- 源码：`main` 分支，提交 `047032cff72d7035de18e5a158235d70de2e9471`
- Tag：`v1.1.0`
- Release：https://github.com/Dreamboat-Q/quanye-quicktiles/releases/tag/v1.1.0
- 发布 APK：`quicktiles-1.1.0.apk`，25,111 字节，SHA-256 `95E595A62899EC0B09717CCA84DE4092D2325B92144DC6F14EFF810F5CBED046`
- 签名证书 SHA-256：`7FF21DC361A528E8B991EF85DBF688084B693046B1ABAAA3D2052243EF7D8018`（原始签名密钥未包含在公开仓库；后续重打包需注意签名一致）
- 当前功能：适配 HyperOS / Android 13+ 的控制中心快捷磁贴；7 个独立磁贴，默认 Google Play、云宠智能、DREAME、Zepp Life、美的美居、录音机、快捷磁贴；可从已安装应用选择或手填包名，可自定义名称；无后台、无通知、无网络权限。
- 已核对：APK 包名、版本、签名与 SHA-256；发布资产已上传 GitHub Release。

## 关键决策 / 已知边界

- 用户明确否决常驻通知，因此使用 `TileService` 磁贴。
- HyperOS 4 限制 `GET_INSTALLED_APPS`，应用用 `<queries>` 声明 `MAIN/LAUNCHER` 查询来列出可启动应用。
- 新增磁贴按用户习惯放控制中心最后面（编辑页之前），修改前先核对 `sysui_qs_tiles` 顺序。
- 未来覆盖升级需沿用原签名（证书 SHA-256 见上）。

## 历史节点

- 2026-12-23：1.0.0/1.1.0 源码提交并发布 v1.1.0 Release（7 个磁贴、默认配置补齐、应用选择器可选自身）。
- 2026-12-25：补发/核对 GitHub Release 与 APK SHA-256。
- 2026-12-27：补 `PROGRESS.md`；本地工作副本清理，后续只从 GitHub 读取/维护。
