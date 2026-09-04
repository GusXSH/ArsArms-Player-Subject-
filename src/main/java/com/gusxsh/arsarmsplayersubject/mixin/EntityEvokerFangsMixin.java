package com.gusxsh.arsarmsplayersubject.mixin;

import com.hollingsworth.arsnouveau.common.entity.EntityEvokerFangs;
import com.gusxsh.arsarmsplayersubject.ArsArmsPlayerSubjectEvents;
import com.gusxsh.arsarmsplayersubject.ReactiveSpellEntityMarker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = EntityEvokerFangs.class, remap = false)
public abstract class EntityEvokerFangsMixin implements ReactiveSpellEntityMarker {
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
        method = "damage",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/damagesource/DamageSources;indirectMagic(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/damagesource/DamageSource;",
            remap = true
        )
    )
    private DamageSource playerSubject$useArsSpellDamageSource(
        DamageSources damageSources,
        Entity directEntity,
        Entity causingEntity
    ) {
        if (this.playerSubject$reactive && causingEntity instanceof ServerPlayer player) {
            DamageSource arsSource = ArsArmsPlayerSubjectEvents.buildArsSpellSource(
                player.level(),
                player
            );
            if (arsSource != null) {
                return arsSource;
            }
        }

        return damageSources.indirectMagic(directEntity, causingEntity);
    }
}

