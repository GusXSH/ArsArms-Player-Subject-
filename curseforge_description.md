# ArsArms_Player_Subject

这是一个 Forge 1.20.1 补丁模组，修复 ArsArms 的 Reactive 附魔在枪械命中后
施放 Ars Nouveau 法术时真实玩家身份丢失的问题。

本模组会将真实开枪玩家传递给 Reactive 法术，并修复法术的 caster、
DamageSource、causing entity 和 player 归属，使玩家的 Ars Nouveau 法术伤害
属性能够正常增强枪械触发的法术。

支持的法术类型包括普通直接伤害、闪电、尖牙和寒流冰刺。

本模组不包含 KubeJS、`magic_damage` 倍率、服务器专用伤害标签或全局
Entity Mixin。伤害倍率等自定义内容应由服务器自行配置。

## 支持版本

- Minecraft 1.20.1
- Forge 47.4.20
- Ars Nouveau 4.12.7
- ArsArms 3.0.4
- TACZ 1.1.8
- Curios 5.14.1

作者：Gus_XSH
