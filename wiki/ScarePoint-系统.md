# ScarePoint 系统

ScarePoint（惊吓触发点）允许你在地图上设置固定的惊吓触发区域。

## 概念

- **ScarePoint**：一个带有坐标、半径和惊吓类型的触发点
- **触发模式**：
  - `ENTER`：玩家进入区域时触发一次
  - `STAY`：玩家停留在区域内时持续触发（有冷却时间）

## 创建触发点

```
/scarepoint create <名称> <惊吓编号> <半径> [ENTER|STAY]
```

- **名称**：唯一标识符（不可重复）
- **惊吓编号**：1-41 对应的惊吓效果
- **半径**：触发范围（方块数）
- **模式**：默认 ENTER

### 示例

```
/scarepoint create 矿洞入口 8 5 ENTER
```
在当前位置创建名为"矿洞入口"的触发点，玩家进入5格范围内时触发 #8（黑暗效果）。

```
/scarepoint create 恐怖走廊 26 3 STAY
```
在当前位置创建名为"恐怖走廊"的触发点，玩家在3格范围内持续听到脚步声。

## 管理触发点

### 列出所有触发点
```
/scarepoint list
```

### 删除触发点
```
/scarepoint remove <名称>
```

## 数据存储

触发点数据保存在 `plugins/Jumpscares/scarepoints.yml` 中，格式如下：

```yaml
scarepoints:
  矿洞入口:
    world: world
    x: 100.5
    y: 30.0
    z: -200.5
    radius: 5.0
    screamer: 8
    mode: ENTER
```

## 冷却机制

- `ENTER` 模式：同一玩家对同一触发点有 30 秒冷却
- `STAY` 模式：每 10 秒可重复触发一次
- 拥有 `JumpScares.immune` 权限的玩家不会被触发
