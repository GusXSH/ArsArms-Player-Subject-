# ArsArms_Player_Subject

这是一个适用于 Forge 1.20.1 的补丁模组，用于修复 ArsArms 的 Reactive
附魔在枪械命中后施放 Ars Nouveau 法术时，真实玩家身份丢失的问题。

## 功能

枪械命中实体或方块时，ArsArms 可能会让 Reactive 法术使用命中目标、
Marker 或其他临时实体作为施法者，导致玩家身份、装备修正和法术伤害属性
无法正确继承。

本模组会：

- 记录枪械命中时的真实开枪玩家；
- 将玩家身份传递给 Reactive 法术；
- 修复法术的 caster、DamageSource、causing entity 和 player 归属；
- 使用真实玩家的装备和 Curios 法术修正；
- 让玩家的 Ars Nouveau 法术伤害属性能够增强枪械触发的法术；
- 覆盖普通直接伤害、闪电、尖牙和寒流冰刺。

普通直接伤害会保留 Ars Nouveau 原本的伤害类型。闪电、尖牙和寒流冰刺
会在延迟生成后继续使用真实玩家作为归属来源。

本模组只负责施法者和伤害来源修复，不包含：

- KubeJS 脚本；
- 任何服务器专用伤害标签；
- 全局 `Entity` Mixin；
- 其他服务器专属的伤害、属性或平衡逻辑。

## 支持版本

### 已验证的 1.0.1 组合

补丁 `1.0.1` 已完成构建、正式客户端与专用服务端联机验证，组合为：

- Minecraft `1.20.1`
- Forge `47.4.20`
- Ars Nouveau `4.12.7`
- ArsArms `3.0.4`
- TACZ `1.2.0-hotfix`
- Curios `5.14.1`

本次使用正式发布 JAR 和默认枪包，在本机单玩家测试环境验证：

- 补丁的 9 个 Mixin 加载成功，客户端与专用服务端启动、重启和重登通过。
- 枪械触发的普通伤害、闪电、尖牙和寒流能够使用真实射手归属。
- 命中实体和方块的触发路径通过检查；寒流冰片使用 `ars_nouveau:frost`。
- 法伤加成从 0 增至 7 时，普通伤害和闪电从 5 增至 12，尖牙和寒流爆发从 6 增至 13。
- 塑形核心位于射手副手或 Curios 栏时，普通伤害从 5 增至 6；位于目标副手时仍为 5。
- 普通法术书施法不带 Reactive 标记，普通寒流冰片保持原有未标记状态。

测试结合 TaCZ 射击 API、事件入口、冰片碰撞入口和客户端实射，
并非所有组合都通过手动开枪完成。其他依赖版本和额外模组组合仍需单独验证。

### 可能可以适用

以下范围可以作为后续测试目标，但目前没有经过完整验证，不能视为已经
获得兼容保证：

- Minecraft `1.20.1`
- Forge `47.x`
- Ars Nouveau `4.12.x`
- ArsArms `3.0.x`
- TACZ `1.2.x`
- Curios 暂按 `5.14.1` 测试

这些版本可能可以适用，是因为它们属于当前依赖的同一小版本系列。不过，
模组使用了针对具体方法和字段的 Mixin；如果某个小版本修改了 ArsArms
命中事件、ReactiveCaster、SpellStats.Builder，或闪电、尖牙、冰刺实体的
内部实现，就可能出现 Mixin 注入失败或功能异常。

### 版本声明

补丁 `1.0.1` 的 TaCZ 依赖范围为 `[1.2,1.3)`，不再允许 TaCZ `1.1.x` 加载。
范围内其他小版本仅允许尝试加载，已验证组合以上方列出的版本为准。
补丁 `1.0.0` 保留原有 TaCZ `1.1.x` 依赖声明。

## 安装

将构建得到的 JAR 放入 Minecraft 实例的 `mods` 文件夹，并确保已安装
上方列出的依赖模组。

安装完成后不需要额外配置。枪械 Reactive 附魔的触发概率、魔源消耗和
法术内容仍由 ArsArms 与 Ars Nouveau 自身逻辑决定。

## 与 KubeJS 的兼容方式

KubeJS 不是本模组的依赖，也不是本模组的组成部分。两者可以同时使用，
但建议保持以下职责划分：

### 本模组负责的内容

- 记录真实开枪玩家；
- 将玩家 UUID 传递给 Reactive 法术上下文；
- 修复 Reactive 法术的 caster；
- 修复 `DamageSource.player`、causing entity 和 direct entity；
- 使用玩家的装备、Curios 和 `SPELL_DAMAGE_BONUS`；
- 修复延迟法术实体的玩家归属。

### KubeJS 负责的内容

- 服务器自定义倍率；
- 根据玩家标签、权限、职业或状态修改伤害；
- 根据目标类型、维度或难度进行伤害平衡；
- 为 Ars Nouveau 伤害增加自定义标签；
- 记录伤害日志或触发其他脚本事件。

本模组修复完成后，KubeJS 可以从伤害源中直接取得真实玩家：

```javascript
const player = event.source.player
```

对于普通直接伤害、闪电和尖牙，通常会得到：

```text
ars_nouveau:spell
```

对于寒流冰刺，通常会得到：

```text
ars_nouveau:frost
```

因此，KubeJS 不需要读取本模组内部的 UUID 标签，也不需要重新寻找枪械
实体的 owner。

## KubeJS 示例：magic_damage

下面的示例只负责读取玩家的 `persistentData.all_effect`，并应用
`magic_damage` 倍率。本模组不会自动提供这个数据，也不会规定倍率公式。

```javascript
const LivingHurtEvent =
    Java.loadClass('net.minecraftforge.event.entity.living.LivingHurtEvent')

NativeEvents.onEvent(LivingHurtEvent, event => {
    const source = event.source
    const player = source.player

    // 没有真实玩家归属的伤害不处理。
    if (player == null) return

    // 通常不希望玩家自己的法术倍率影响玩家。
    if (event.entity.isPlayer()) return

    // 读取 DamageSource 的注册 ID。
    const key = source.typeHolder().unwrapKey()
    if (!key.isPresent()) return

    const damageType = key.get().location().toString()
    const supportedTypes = [
        'ars_nouveau:spell',
        'ars_nouveau:frost'
    ]

    if (!supportedTypes.includes(damageType)) return

    const effects = player.persistentData.get('all_effect') ?? []

    for (const effect of effects) {
        if (effect.name !== 'magic_damage') continue

        const level = Number(effect.level ?? 0)
        if (level <= 0) continue

        event.amount = event.amount * (1 + level * 0.15)
    }
})
```

这个脚本的执行顺序是：

```text
ArsArms Reactive 命中
    ↓
本模组恢复真实玩家身份
    ↓
Ars Nouveau 计算法术伤害和玩家属性
    ↓
Forge LivingHurtEvent
    ↓
KubeJS 应用 magic_damage 等额外倍率
```

这样可以避免 KubeJS 在玩家身份尚未恢复时读取到 Marker、ArmorStand
或命中目标作为伤害来源。

## KubeJS 示例：按伤害类型和玩家条件修改

本模组内部会将玩家 UUID 写入 Reactive 法术的 SpellContext。这个标记用于
Java 端在法术计算和延迟实体生成期间恢复施法者，不是 KubeJS 公开 API，
因此 KubeJS 的 `LivingHurtEvent` 不能直接读取它。

该内部标记的完整名称为：

```text
arsarms_player_subject.shooter_uuid
```

在 KubeJS 中，推荐直接结合以下条件：

- `source.player` 不为空；
- 伤害类型是 `ars_nouveau:spell` 或 `ars_nouveau:frost`；
- 目标不是玩家；
- 根据服务器规则检查玩家是否持有枪械、标签或其他条件。

例如，下面的脚本只对拥有自定义标签的玩家应用倍率：

```javascript
const LivingHurtEvent =
    Java.loadClass('net.minecraftforge.event.entity.living.LivingHurtEvent')

NativeEvents.onEvent(LivingHurtEvent, event => {
    const source = event.source
    const player = source.player

    if (player == null || event.entity.isPlayer()) return

    const key = source.typeHolder().unwrapKey()
    if (!key.isPresent()) return

    const damageType = key.get().location().toString()
    if (damageType !== 'ars_nouveau:spell'
        && damageType !== 'ars_nouveau:frost') {
        return
    }

    if (!player.tags.contains('my_pack:spell_gunner')) return

    const effects = player.persistentData.get('all_effect') ?? []
    const magicDamage = effects.find(effect => effect.name === 'magic_damage')
    if (magicDamage == null) return

    const level = Math.max(0, Number(magicDamage.level ?? 0))
    event.amount *= 1 + level * 0.15
})
```

当前模组只保证恢复真实玩家归属，并没有把“是否由枪械 Reactive 触发”作为
新的 DamageSource 标签或 KubeJS 事件字段暴露出来。因此，仅凭
`ars_nouveau:spell` 或 `ars_nouveau:frost` 不能百分之百区分：

- 原版 Ars Nouveau 法术；
- ArsArms 枪械触发的 Reactive 法术。

如果接受“所有 Ars Nouveau 法术都使用同一倍率”，可以直接使用前面的示例。
如果需要近似区分，可以结合玩家标签、枪械状态、职业、权限或其他服务器
自定义数据进行筛选。

如果需要严格区分两种施法来源，则需要额外编写 Java/KubeJS 桥接逻辑，在
Reactive 法术创建伤害来源时写入可供 KubeJS 读取的标记；当前版本没有提供
这个额外接口。建议不要通过重新替换 DamageSource 的方式实现，因为本模组
已经完成了归属修复。

## KubeJS 修改时的注意事项

不要在 KubeJS 中重复执行以下操作：

- 手动替换 Reactive 的 caster；
- 手动设置 `DamageSource.player`；
- 手动设置闪电、尖牙或冰刺的 owner；
- 再次增加玩家的 `SPELL_DAMAGE_BONUS`；
- 依赖本模组未提供的自定义伤害标签；
- 用 Marker、ArmorStand 或命中目标代替真实玩家。

如果服务器脚本需要修改伤害，推荐只修改 `event.amount`，并使用
`event.source.player` 作为玩家来源。这样不会破坏 Ars Nouveau 原有的
伤害类型和 Forge 的伤害归属判断。

## 从源码构建

构建需要 Java 17。依赖模组 JAR 不包含在本仓库中。

将以下文件放入项目的 `libs` 目录：

- `ArsArms-1.20.1-3.0.4.jar`
- `ars_nouveau-1.20.1-4.12.7-all.jar`
- `tacz-forge-1.20.1-1.2.0-hotfix.jar`
- `curios-forge-5.14.1+1.20.1.jar`

然后执行：

```powershell
.\gradlew.bat build
```

依赖文件名或目录不同，可以通过 Gradle 属性覆盖：

```powershell
.\gradlew.bat build `
  -Pdependency_dir="D:/Minecraft/mods" `
  -Parsarms_jar="ArsArms-1.20.1-3.0.4.jar"
```

构建产物位于：

```text
build/libs/arsarms_player_subject-1.0.1.jar
```

## 许可证

本项目使用 MIT License。作者：Gus_XSH。
