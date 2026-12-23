# 快捷磁贴 · Quanye QuickTiles

把不常用、但不想卸载的 App 放到 **控制中心（快捷设置面板）** 里，点一下直接启动。

为 **小米澎湃 OS / HyperOS** 做了适配，也适用于原生 Android 13+ 的快捷设置磁贴机制。

> 不驻留后台、没有常驻通知、没有网络权限；5 个独立磁贴只在被点击时启动对应 App。

## 功能

- **5 个独立磁贴**：默认槽 1 为 Google Play，槽 2 为云宠智能，槽 3～5 为自定义空位。
- **从已安装应用里选**：App 内点击“从已安装应用里选”即可列出手机里可启动的应用，不需要记包名；也支持手动填写包名。
- **自定义磁贴名称**：显示名称可以随便改，控制中心按该名称显示。
- **自绘白色字形图标**：澎湃 OS 控制中心会把磁贴图标按 alpha 通道染成白色；项目使用透明底白色图形，Google Play 用播放三角、云宠智能用爪印，自定义槽用名称首字，避免彩色 App 图标被渲染成一块白方块。
- **轻量**：Java 原生实现，无第三方依赖，APK 约 21 KB。

## 为什么做这个

原先测试过开源工具 QuickTiles 1.8：在澎湃 OS 4 上点击 “Custom App” 后列表里只有它自己，无法选择其他应用。原因是澎湃 OS 额外管控了 `com.android.permission.GET_INSTALLED_APPS`，普通授权方式绕不过去。

于是本项目用原生 `TileService` 重写，并通过 `<queries>` 声明 `MAIN/LAUNCHER` 查询，让“从已安装应用里选”在当前 HyperOS 4 上可以正常列出应用。

## 使用

1. 安装 APK：

   ```bash
   adb install -r quicktiles-1.0.0.apk
   ```

2. 打开「快捷磁贴」：
   - 槽 1、2 已预填 Google Play 与云宠智能；槽 3～5 点 **＋ 从已安装应用里选** 或手动填包名。
   - 点 **保存**，需要时点 **添加到控制中心**。

3. 在控制中心里使用：
   - 下拉控制中心 → 编辑 → 把对应磁贴拖到常用区。
   - 首次从磁贴启动第三方 App（例如云宠智能）时，小米会弹出“快捷磁贴想要打开 云宠智能，是否允许？”，选择 **始终允许** 即可。
   - 空槽的磁贴被点击时会打开「快捷磁贴」设置页。

也可以直接用 ADB 添加磁贴：

```bash
adb shell cmd statusbar add-tile com.quanye.quicktiles/.Tile1Service
adb shell cmd statusbar add-tile com.quanye.quicktiles/.Tile2Service
```

> `add-tile` 会把磁贴插到列表最前面；想放到最后面或调整顺序，请在控制中心编辑页拖动。

## 构建

环境要求：

- Windows + PowerShell 7
- Android SDK：任意已安装 `build-tools` 与 `platforms`（推荐 build-tools 36.0.0、platform 36）
- OpenJDK 17（`javac`、`keytool` 在 PATH 中）
- Python 3（用于把 `classes.dex` 打包进 APK）

```powershell
$env:ANDROID_HOME = 'C:\Android\sdk'
pwsh .\build.ps1
# 或
pwsh .\build.ps1 -SdkRoot 'C:\Android\sdk'
```

脚本会自动查找最新的 `build-tools` 与 `platforms`，生成：

- `build/`：中间产物（不提交，已加入 `.gitignore`）
- `quicktiles-<version>.apk`：签名后的 APK

首次构建会在 `build/qt.keystore` 生成一个开发测试用签名密钥（口令 `android`），**不会提交到仓库**；正式发布请使用你自己的 keystore 替换签名步骤。

## 权限与隐私

- 无 `INTERNET` 权限，不联网。
- 无后台服务、无定时任务、无常驻通知。
- 仅声明查询可启动应用所需的 `<queries>`，用于“从已安装应用里选”。
- 使用 `SharedPreferences` 保存每个磁贴的名称、包名和入口组件。

## 目录结构

```
.
├── AndroidManifest.xml
├── build.ps1
├── java/com/quanye/quicktiles/
│   ├── BaseTileService.java   # 公共 TileService：图标、标签、点击启动
│   ├── Prefs.java             # SharedPreferences 与默认槽配置
│   ├── MainActivity.java      # 设置界面 + 应用选择器
│   ├── Tile1Service.java ... Tile5Service.java
└── res/
    ├── drawable/
    └── values/
```

## License

MIT License. 见 [LICENSE](LICENSE)。
