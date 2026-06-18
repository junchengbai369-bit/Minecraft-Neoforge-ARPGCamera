# ARPG Camera API 调用文档

本文档说明其他客户端模组如何调用 ARPG Camera 暴露的 API。

## 基本信息

- API 包名：`com.arpgcamera.api`
- 入口类：`ArpgCameraApi`
- 运行环境：仅客户端
- Minecraft 版本：1.21.1
- Loader：NeoForge 21.1.x

`ArpgCameraApi` 标记为 `@OnlyIn(Dist.CLIENT)`。请只在客户端初始化、客户端事件、客户端渲染逻辑或客户端输入逻辑中调用，不要从服务端代码、通用网络包处理逻辑或数据生成流程中直接调用。

## 快速示例

```java
import com.arpgcamera.api.ArpgCameraApi;
import com.arpgcamera.api.CameraSnapshot;
import com.arpgcamera.api.MouseWorldHit;

import java.util.Optional;

public final class ExampleClientUse {
    public static void tick() {
        if (!ArpgCameraApi.isEnabled()) {
            return;
        }

        Optional<CameraSnapshot> snapshot = ArpgCameraApi.getCameraSnapshot();
        snapshot.ifPresent(camera -> {
            double distance = camera.distance();
            var target = camera.target();
            // 在这里使用镜头距离和目标点。
        });

        Optional<MouseWorldHit> groundHit = ArpgCameraApi.getMouseGroundHit();
        groundHit.ifPresent(hit -> {
            var worldPosition = hit.position();
            // 在这里使用鼠标指向的地面坐标。
        });
    }
}
```

所有依赖世界、玩家、当前镜头状态或鼠标命中结果的方法都会返回 `Optional`。当客户端没有世界、没有玩家、ARPG 镜头未激活、射线无效或没有命中目标时，会返回 `Optional.empty()`。

## ArpgCameraApi

### `isEnabled()`

```java
public static boolean isEnabled()
```

返回 ARPG Camera 当前是否启用。

适合在调用其他 API 前作为快速判断。

### `getCameraSnapshot()`

```java
public static Optional<CameraSnapshot> getCameraSnapshot()
```

返回当前 ARPG 镜头快照。

当客户端没有可用镜头状态时返回 `Optional.empty()`。

### `getMouseRay()`

```java
public static Optional<MouseWorldRay> getMouseRay()
```

返回从当前鼠标位置投射到世界中的射线。

适合用于自定义选择、技能预览、目标检测或调试渲染。

### `getMouseGroundHit()`

```java
public static Optional<MouseWorldHit> getMouseGroundHit()
```

返回鼠标射线与地面平面的交点。

当前地面平面使用本地玩家的 Y 坐标。这个结果适合用于点击移动、地面技能指示器、范围预览等逻辑。

### `getMouseBlockHit()`

```java
public static Optional<MouseWorldHit> getMouseBlockHit()
```

返回鼠标射线命中的方块位置。

如果没有命中方块，会返回 `Optional.empty()`。

### `isMouseModeEnabled()`

```java
public static boolean isMouseModeEnabled()
```

返回 ARPG 模式下是否释放鼠标。

### `setMouseModeEnabled(boolean enabled)`

```java
public static void setMouseModeEnabled(boolean enabled)
```

设置 ARPG 模式下是否释放鼠标。

### `toggleMouseMode()`

```java
public static boolean toggleMouseMode()
```

切换鼠标释放模式，并返回切换后的状态。

## 数据类型

### `CameraSnapshot`

```java
public record CameraSnapshot(
        Vec3 position,
        Vec3 target,
        float yaw,
        float pitch,
        double distance,
        ProjectionModeView projectionMode,
        double perspectiveFov,
        double orthoHeight,
        ControlModeView controlMode
)
```

字段说明：

- `position`：镜头世界坐标。
- `target`：镜头当前观察目标点。
- `yaw`：镜头水平旋转角。
- `pitch`：镜头俯仰角。
- `distance`：镜头到目标点的距离。
- `projectionMode`：当前投影模式。
- `perspectiveFov`：透视投影视野角。
- `orthoHeight`：正交投影高度。
- `controlMode`：当前操作模式。

### `MouseWorldRay`

```java
public record MouseWorldRay(
        Vec3 origin,
        Vec3 direction,
        double maxDistance
)
```

字段说明：

- `origin`：射线起点。
- `direction`：射线方向。
- `maxDistance`：射线最大检测距离。

### `MouseWorldHit`

```java
public record MouseWorldHit(
        Vec3 position,
        MouseHitType type,
        Optional<BlockPos> blockPos,
        double distance
)
```

字段说明：

- `position`：命中的世界坐标。
- `type`：命中类型。
- `blockPos`：命中方块坐标。只有方块命中时通常存在。
- `distance`：从射线起点到命中点的距离。

## 枚举类型

### `ProjectionModeView`

```java
public enum ProjectionModeView {
    PERSPECTIVE,
    ORTHOGRAPHIC
}
```

- `PERSPECTIVE`：透视投影。
- `ORTHOGRAPHIC`：正交投影。

### `ControlModeView`

```java
public enum ControlModeView {
    VANILLA,
    DECOUPLED,
    FULL_ARPG
}
```

- `VANILLA`：原版操作。
- `DECOUPLED`：镜头和鼠标解耦。
- `FULL_ARPG`：完整 ARPG 操作模式。

### `MouseHitType`

```java
public enum MouseHitType {
    GROUND_PLANE,
    BLOCK,
    MISS
}
```

- `GROUND_PLANE`：命中玩家所在高度的地面平面。
- `BLOCK`：命中方块。
- `MISS`：未命中。当前公开 API 多数情况下会用 `Optional.empty()` 表示无有效命中。

## 调用建议

- 在客户端 tick、渲染事件或输入事件中调用 API。
- 调用返回 `Optional` 的方法时，始终处理空值情况。
- 不要缓存 `CameraSnapshot` 或鼠标命中结果太久，它们表示某一帧或某一次更新时的状态。
- 服务端同步、技能结算、伤害计算等权威逻辑不应直接依赖客户端 API 结果。
- 如果需要把客户端选择结果发给服务端，请额外做服务端校验。
