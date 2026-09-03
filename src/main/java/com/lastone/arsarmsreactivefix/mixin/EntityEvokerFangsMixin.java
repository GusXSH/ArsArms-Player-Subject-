package com.lastone.arsarmsreactivefix.mixin;

import com.hollingsworth.arsnouveau.common.entity.EntityEvokerFangs;
import com.lastone.arsarmsreactivefix.ArsArmsSpellDamageEvents;
import com.lastone.arsarmsreactivefix.ReactiveSpellEntityMarker;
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
    private boolean arsarmsFix$reactive;

    @Override
    public void arsarmsFix$markReactive() {
        this.arsarmsFix$reactive = true;
    }

    @Override
    public boolean arsarmsFix$isReactive() {
        return this.arsarmsFix$reactive;
    }

    @Redirect(
        method = "damage",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/damagesource/DamageSources;indirectMagic(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/damagesource/DamageSource;",
            remap = true
        )
    )
    private DamageSource arsarmsFix$useArsSpellDamageSource(
        DamageSources damageSources,
        Entity directEntity,
        Entity causingEntity
    ) {
        if (this.arsarmsFix$reactive && causingEntity instanceof ServerPlayer player) {
            DamageSource arsSource = ArsArmsSpellDamageEvents.buildArsSpellSource(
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

