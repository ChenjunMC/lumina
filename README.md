# Lumina

轻量的 Minecraft **客户端辅助模组**：信息面板、全亮、平滑缩放、自动疾跑、坐标复制。
不添加任何方块、物品或生物，纯客户端运行。

> Fabric 版（Minecraft 1.21.11）：[ChenjunMC/lumina-fabric](https://github.com/ChenjunMC/lumina-fabric)

<p align="center">
  <img src="src/main/resources/icon.png" width="96" alt="Lumina">
</p>

| 项目 | 值 |
| --- | --- |
| Minecraft | 1.21.11 |
| NeoForge | 21.11.48+ |
| Java | 21 |
| 环境 | 仅客户端（Client-side） |
| 许可 | MIT |

---

## 功能

### 信息面板（HUD）
左上角（可换四角）的紧凑信息面板，逐项可开关：

- 坐标 `XYZ`、朝向（八方向 + 偏航角）
- 生物群系、维度
- 帧率、延迟
- 天数与世界时间（`D12 06:30`）
- 脚下方块光照等级
- 移动速度（格/秒）

面板带半透明底与左侧强调条，按 `F1` 隐藏 HUD 时一同隐藏。

### 全亮模式（Fullbright）
不修改你的亮度设置，而是向光照贴图注入一个"最大亮度"的伪选项。
关掉后立刻恢复原样，不会污染 `options.txt`。

> 1.21.11 的亮度选项被硬性限制在 0–1，直接写 `options.gamma` 无效，所以用 Mixin 处理。

### 平滑缩放（Zoom）
按住按键平滑推近视野，松开平滑恢复，不会瞬移跳变。
倍率 2x–10x 可调，可在设置里关闭平滑过渡变成"硬变焦"。

### 自动疾跑（Auto Sprint）
按住前进时自动进入疾跑，松开即停，不影响潜行与饥饿判定。

### 坐标复制
一键把当前坐标写进剪贴板，支持三种格式：

- `123.45 64.00 -678.90`
- `/tp @s 123.45 64.00 -678.90`（可直接粘贴执行）
- `minecraft:overworld 123.45 64.00 -678.90`（带维度）

---

## 按键

| 功能 | 默认按键 |
| --- | --- |
| 开关信息面板 | `H` |
| 开关全亮 | `G` |
| 缩放（按住） | `C` |
| 复制坐标 | `J` |
| 打开设置 | `K` |

全部可在「选项 → 控制 → 按键绑定 → 微光辅助」中修改。

---

## 安装

1. 安装 Java 21 与 [NeoForge 21.11.48](https://neoforged.net/)（Minecraft 1.21.11）。
2. 把 `lumina-1.0.0.jar` 放进 `.minecraft/mods/`。
3. 启动游戏。

模组是纯客户端的，服务器端不需要安装；装在服务器上也不会加载。

---

## 设置

设置保存在 `.minecraft/config/lumina.json`，游戏内按 `K` 打开图形设置界面：

- 面板开关、背景、位置（四角）
- 每一项信息来源单独开关
- 全亮、平滑缩放、自动疾跑
- 缩放倍率

---

## 从源码构建

```bash
# 需要 JDK 21
./gradlew build
# 产物：build/libs/lumina-1.0.0.jar
```

开发环境：

```bash
./gradlew runClient
```

> 仓库里的 `ci/build.yml` 是 GitHub Actions 工作流，移动到
> `.github/workflows/build.yml` 即可启用自动构建（推送 tag 时自动产出 jar）。

---

## 说明

- 全亮、缩放属于客户端视觉效果，多数服务器允许；但请遵守你所玩服务器的规则。
- 本模组不含飞行、穿墙、自动瞄准等作弊功能。

## 许可

MIT，见 [LICENSE](LICENSE)。
