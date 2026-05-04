# Jumpscares - Minecraft 恐怖惊吓插件

一款支持 **41 种不同惊吓效果** 的 Minecraft Spigot 插件，支持 1.13+ 全版本兼容。

## 功能特性

- **41 种惊吓效果**：涵盖实体类、音效类、环境类、玩家效果类
- **自动惊吓系统**：可配置在夜间/黑暗环境自动随机触发
- **ScarePoint 系统**：在地图指定位置设置触发点，玩家经过时自动触发
- **自定义资源包**：内含真实恐怖音效（OGG 格式），支持自动分发
- **多版本兼容**：1.13 ~ 1.21+ 全面支持，自动处理 API 差异
- **权限系统**：细粒度权限控制，支持按惊吓类型分配权限
- **无资源包降级**：即使玩家未安装资源包，也会播放原版声音作为备用

## 惊吓效果列表

| 编号 | 名称 | 类型 | 描述 |
|------|------|------|------|
| 1 | AngryChest | 环境 | 箱子突然弹出怪物 |
| 2 | AngryWolves | 实体 | 愤怒的狼群突然出现 |
| 3 | BatOnHead | 实体 | 蝙蝠骑在头上 |
| 4 | BurningSkull | 实体 | 燃烧的骷髅头追踪玩家 |
| 5 | CrazyGuy | 实体 | 疯狂的NPC追逐玩家 |
| 6 | CreepyLaugh | 音效 | 恐怖的笑声 |
| 7 | CreepyStatue | 实体 | 会移动的雕像 |
| 8 | Darkness | 环境 | 突然陷入黑暗 |
| 9 | DontTurnAround | 实体 | 背后有东西盯着你 |
| 10 | ElderCurse | 音效 | 远古守卫者诅咒效果 |
| 11 | FakeCreeper | 实体 | 假苦力怕嘶嘶声 |
| 12 | FakeDamage | 玩家效果 | 虚假伤害效果 |
| 13 | FakeLava | 环境 | 脚下突然出现岩浆 |
| 14 | FakeTNT | 环境 | TNT 点燃音效 |
| 15 | FallingSpiders | 实体 | 蜘蛛从上方掉落 |
| 16 | ScaryFireworks | 环境 | 恐怖烟花 |
| 17 | FuneralMarch | 音效 | 葬礼进行曲 |
| 18 | LightningScare | 环境 | 突然闪电 |
| 19 | LookAtEnder | 实体 | 末影人突然对视 |
| 20 | LookDown | 玩家效果 | 强制低头 |
| 21 | PumpkinHelmet | 玩家效果 | 南瓜套头 |
| 22 | PushingMob | 玩家效果 | 被怪物推动 |
| 23 | SomethingInside | 环境 | 箱子里有东西在动 |
| 24 | SoundColossus | 音效 | 巨人脚步声 |
| 25 | SoundScream | 音效 | 恐怖尖叫 |
| 26 | SoundSteps | 音效 | 身后脚步声 |
| 27 | SpinningMobs | 实体 | 旋转的怪物 |
| 28 | SpinningPlayer | 玩家效果 | 玩家视角旋转 |
| 29 | TheyAreWatching | 实体 | 四周有东西在看 |
| 30 | ToTheHeaven | 玩家效果 | 强制仰头 |
| 31 | TrapMob | 实体 | 陷阱怪物 |
| 32 | WatchingMobs | 实体 | 远处有怪物盯着 |
| 33 | WeepingAngel | 实体 | 哭泣天使（背对时移动）|
| 34 | WelcomeHome | 环境 | 回家时的恐怖欢迎 |
| 35 | WindowsCrasher | 环境 | 窗户破碎效果 |
| 36 | PoltergeistDoors | 环境 | 门自动开关 |
| 37 | PoltergeistLight | 环境 | 灯光闪烁 |
| 38 | FakeSkeleton | 实体 | 假骷髅射手 |
| 39 | FakeWarden | 玩家效果 | 监守者出现效果 |
| 40 | ScaryPlayer | 实体 | 恐怖玩家皮肤 |
| 41 | ImageScreamer | 玩家效果 | 地图画惊吓 |

## 命令

| 命令 | 权限 | 描述 |
|------|------|------|
| `/js reload` | `JumpScares.manage` | 重载配置 |
| `/js toggle <玩家>` | `JumpScares.manage` | 开关玩家的惊吓 |
| `/scare <玩家\|*> <编号>` | `JumpScares.scare` | 对玩家触发指定惊吓 |
| `/scarepoint create <名称> <编号> <半径> [ENTER\|STAY]` | `JumpScares.scarepoints` | 创建惊吓触发点 |
| `/scarepoint list` | `JumpScares.scarepoints` | 列出所有触发点 |
| `/scarepoint remove <名称>` | `JumpScares.scarepoints` | 删除触发点 |

## 安装

1. 将 `Jumpscares-1.0.0.jar` 放入服务器 `plugins/` 目录
2. （可选）将 `Jumpscares-ResourcePack.zip` 托管至 Web 服务器
3. 在 `server.properties` 中配置：
   ```properties
   resource-pack=https://你的域名/Jumpscares-ResourcePack.zip
   ```
4. 重启服务器

## 配置文件

```yaml
# config.yml
auto-scare:
  enabled: true
  interval: 300       # 检查间隔(tick)
  chance: 0.3         # 触发概率
  night-only: false   # 是否仅夜晚触发
  dark-only: true     # 是否仅黑暗环境触发

messages:
  prefix: "&8[&cJumpScares&8] "
  reload: "&a配置已重载"
  no-permission: "&c你没有权限执行此操作"
  toggle-on: "&a已为 %player% 开启惊吓"
  toggle-off: "&c已为 %player% 关闭惊吓"
```

## 资源包结构

```
Jumpscares-ResourcePack.zip
├── pack.mcmeta
└── assets/
    └── jumpscares/
        ├── sounds.json
        └── sounds/
            ├── scare1.ogg        (突然惊吓)
            ├── scare2.ogg        (突然惊吓#2)
            ├── scare3.ogg        (长尖叫)
            ├── screamer1.ogg     (恐怖尖叫)
            ├── deep_rumble.ogg   (低频轰鸣)
            ├── heartbeat.ogg     (心跳加速)
            ├── dark_ambient.ogg  (黑暗氛围)
            ├── footstep.ogg      (脚步声)
            ├── high_scream.ogg   (高频尖叫)
            ├── warden_roar.ogg   (守望者低吼)
            ├── creeper_hiss.ogg  (嘶嘶声)
            └── wind_howl.ogg     (风声)
```

## 技术细节

- **编译环境**：Java 17, Maven
- **API 版本**：Spigot API 1.21.4-R0.1-SNAPSHOT (兼容 1.13+)
- **兼容方案**：
  - `CompatUtil` 处理 PotionEffectType / Particle 枚举差异
  - `SoundUtil` 处理 Sound 枚举版本差异
  - Material 使用 try-catch 降级处理

## 构建

```bash
mvn clean package
```

输出：`target/Jumpscares-1.0.0.jar`

## 许可证

本项目音效素材来源于 [Pixabay](https://pixabay.com/)（免版税）和 ffmpeg 合成，可自由使用。
