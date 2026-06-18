# ARPG Camera

ARPG Camera 是一个面向 Minecraft 1.21.1 NeoForge 的客户端镜头核心模组。

当前版本主要提供 ARPG 风格镜头、透视/正交投影切换、输入模式基础、鼠标到世界坐标查询、客户端配置和调试信息显示。它暂时不包含技能系统、战斗系统、动画系统、YACL、Cloth Config 或 Player Animator 集成。

## 功能概览

- 客户端 ARPG 镜头控制
- 透视投影与正交投影切换
- 原版、解耦、完整 ARPG 三种操作模式
- 鼠标射线、地面命中点、方块命中点查询
- 点击移动原型
- 游戏内设置界面
- 调试覆盖层与目标点渲染

## API 调用

API 位于 `com.arpgcamera.api` 包，且仅能在客户端环境调用。

常用入口：

```java
ArpgCameraApi.isEnabled();
ArpgCameraApi.getCameraSnapshot();
ArpgCameraApi.getMouseRay();
ArpgCameraApi.getMouseGroundHit();
ArpgCameraApi.getMouseBlockHit();
```

详细说明、返回值含义和调用示例见 [API 调用文档](docs/API.md)。

## 已知限制

- 正交投影会替换 `GameRenderer` 的核心投影矩阵，可能与光影或其他渲染类模组冲突。
- `FULL_ARPG` 移动目前是客户端侧原型，不是服务端权威移动系统。
- 鼠标地面命中使用本地玩家当前 Y 坐标作为地面平面。
- 当前 API 是客户端 API，服务端代码不应直接调用。

## 构建说明

- Minecraft: 1.21.1
- Loader: NeoForge 21.1.x
- Java: 21
- 项目已包含 Windows 和 POSIX shell 可用的 Gradle Wrapper。

Windows:

```powershell
.\gradlew.bat build
```

Linux/macOS:

```sh
./gradlew build
```

构建产物会生成在 `build/libs/` 目录中。
