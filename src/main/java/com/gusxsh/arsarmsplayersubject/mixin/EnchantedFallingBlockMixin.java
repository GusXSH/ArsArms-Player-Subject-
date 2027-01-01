package com.gusxsh.arsarmsplayersubject.mixin;

import com.hollingsworth.arsnouveau.common.entity.EnchantedFallingBlock;
import com.hollingsworth.arsnouveau.common.entity.IceShardEntity;
import com.gusxsh.arsarmsplayersubject.ArsArmsPlayerSubjectEvents;
import com.gusxsh.arsarmsplayersubject.ReactiveSpellEntityMarker;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = EnchantedFallingBlock.class, remap = false)
public abstract class EnchantedFallingBlockMixin implements ReactiveSpellEntityMarker {
    @Unique
    private boolean playerSubject$reactive;

    @Override
    public void playerSubject$markReactive() {
        this.playerSubject$reactive = true;
    }

    @Override
    public boolean playerSubject$isReactive() {
        return this.playerSubject$reactive;
    }

    @Redirect(
        method = "m_5790_",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/damagesource/DamageSources;thrown(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/damagesource/DamageSource;",
            remap = true
        )
    )
    private DamageSource playerSubject$useFrostDamageSource(
        DamageSources damageSources,
        Entity directEntity,
        Entity causingEntity
    ) {
        DamageSource frostSource = playerSubject$getIceShardFrostSource();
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
    private DamageSource playerSubject$useFrostFallDamageSource(
        DamageSources damageSources,
        Entity directEntity
    ) {
        DamageSource frostSource = playerSubject$getIceShardFrostSource();
        return frostSource == null ? damageSources.fallingBlock(directEntity) : frostSource;
    }

    private DamageSource playerSubject$getIceShardFrostSource() {
        if (!((Object) this instanceof IceShardEntity shard)
            || !ArsArmsPlayerSubjectEvents.isReactive(shard)
            || !(shard.shooter instanceof ServerPlayer shooter)) {
            return null;
        }

        return ArsArmsPlayerSubjectEvents.buildArsFrostSource(shooter.level(), shooter);
    }
}

