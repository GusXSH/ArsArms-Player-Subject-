package com.lastone.arsarmsreactivefix.mixin;

import com.hollingsworth.arsnouveau.common.entity.LightningEntity;
import com.lastone.arsarmsreactivefix.ArsArmsSpellDamageEvents;
import com.lastone.arsarmsreactivefix.ReactiveSpellEntityMarker;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LightningEntity.class, remap = false)
public abstract class LightningEntityMixin implements ReactiveSpellEntityMarker {
    @Unique
    private boolean arsarmsFix$reactive;

    @Shadow(remap = false)
    private ServerPlayer caster;

    @Override
    public void arsarmsFix$markReactive() {
        this.arsarmsFix$reactive = true;
    }

    @Override
    public boolean arsarmsFix$isReactive() {
        return this.arsarmsFix$reactive;
    }

    @Inject(
        method = "getDamage(Lnet/minecraft/world/entity/Entity;)F",
        at = @At("RETURN"),
        cancellable = true,
        remap = false
    )
    private void arsarmsFix$addShooterSpellDamage(
        Entity target,
        CallbackInfoReturnable<Float> cir
    ) {
        if (this.caster != null && this.arsarmsFix$reactive) {
            cir.setReturnValue(
                cir.getReturnValueF()
                    + ArsArmsSpellDamageEvents.getSpellDamageBonus(this.caster)
            );
        }
    }

    @Redirect(
        method = "m_8119_",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;thunderHit(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LightningBolt;)V",
            remap = true
        )
    )
    private void arsarmsFix$useArsSpellDamageSource(
        Entity target,
        ServerLevel level,
        LightningBolt lightning
    ) {
        if (!this.arsarmsFix$reactive) {
            target.thunderHit(level, lightning);
            return;
        }

        DamageSource spellSource = ArsArmsSpellDamageEvents.buildArsSpellSource(
            level,
            this.caster
        );
        if (spellSource == null) {
            target.thunderHit(level, lightning);
            return;
        }

        target.setRemainingFireTicks(target.getRemainingFireTicks() + 1);
        if (target.getRemainingFireTicks() == 0) {
            target.setSecondsOnFire(8);
        }
        target.hurt(spellSource, ((LightningEntity) (Object) this).getDamage());
    }
}

