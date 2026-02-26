# AI-Fire-Controller-in-MC

一个用于 Minecraft 客户端火控的算法骨架（Java），目标覆盖：

- AI 自学习弹道模型
- 多炮同步齐射
- 移动目标提前量计算
- 舰炮 CIWS 自动追踪
- 预留 CBC 雷达锁定联动接口

> 说明：当前环境无法直接访问你提供的网页数据源（mcmod 站点返回 403），所以本实现先按通用弹道/拦截/PID 控制理论搭建可运行框架。后续你把该文中的具体参数（阻力模型、炮口初速表、空气修正、CBC 数据结构）贴出来后，可精确替换。

## 结构

- `AIFireControlClient`：总控入口（每 tick 调用）
- `BallisticModel`：弹道求解 + 在线学习
- `LeadCalculator`：移动目标提前量迭代求解
- `MultiBatterySynchronizer`：多炮同一落点时间同步射击
- `CIWSTracker`：双轴 PID 自动追踪
- `CBCRadarClient`：CBC 雷达锁定接口（可接真实客户端数据）

## 快速验证

```bash
javac -d out $(find src/main/java src/test/java -name '*.java')
java -ea -cp out com.aifc.client.FireControlAlgorithmsTest
```

## 与 CBC 联动建议

实现 `CBCRadarClient` 并在 `requestLock(targetId)` 中读取 CBC 的客户端目标状态，返回：

- `locked`: 是否锁定
- `position`: 目标位置
- `velocity`: 目标速度
- `timestampMillis`: 时间戳

将此对象注入 `AIFireControlClient` 即可形成“雷达锁定→提前量→弹道→齐射/CIWS”完整链路。
