package com.lastone.arsarmsreactivefix.mixin;

import com.hollingsworth.arsnouveau.common.entity.EnchantedFallingBlock;
import com.hollingsworth.arsnouveau.common.entity.IceShardEntity;
import com.lastone.arsarmsreactivefix.ArsArmsSpellDamageEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = EnchantedFallingBlock.class, remap = false)
public abstract class EnchantedFallingBlockMixin {
    @Redirect(
        method = "m_5790_",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/damagesource/DamageSources;thrown(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/damagesource/DamageSource;",
            remap = true
        )
    )
    private DamageSource arsarmsFix$useFrostDamageSource(
        DamageSources damageSources,
        Entity directEntity,
        Entity causingEntity
    ) {
        DamageSource frostSource = arsarmsFix$getIceShardFrostSource();
        return frostSource == null
            ? damageSources.thrown(directEntity, causingEntity)
            : frostSource;
    }

    @Redirect(
        method = "m_142535_",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/damagesource/DamageSources;fallingBlock(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/damagesource/DamageSource;",
            remap = true
        )
    )
    private DamageSource arsarmsFix$useFrostFallDamageSource(
        DamageSources damageSources,
        Entity directEntity
    ) {
        DamageSource frostSource = arsarmsFix$getIceShardFrostSource();
        return frostSource == null ? damageSources.fallingBlock(directEntity) : frostSource;
    }

    private DamageSource arsarmsFix$getIceShardFrostSource() {
        if (!((Object) this instanceof IceShardEntity shard)
            || !ArsArmsSpellDamageEvents.isReactive(shard)
            || !(shard.shooter instanceof ServerPlayer shooter)) {
            return null;
        }

        return ArsArmsSpellDamageEvents.buildArsFrostSource(shooter.level(), shooter);
    }
}

