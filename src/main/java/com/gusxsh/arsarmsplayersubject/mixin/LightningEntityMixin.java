package com.gusxsh.arsarmsplayersubject.mixin;

import com.hollingsworth.arsnouveau.common.entity.LightningEntity;
import com.gusxsh.arsarmsplayersubject.ArsArmsPlayerSubjectEvents;
import com.gusxsh.arsarmsplayersubject.ReactiveSpellEntityMarker;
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
    private boolean playerSubject$reactive;

    @Shadow(remap = false)
    private ServerPlayer caster;

    @Override
    public void playerSubject$markReactive() {
        this.playerSubject$reactive = true;
    }

    @Override
    public boolean playerSubject$isReactive() {
        return this.playerSubject$reactive;
    }

    @Inject(
        method = "getDamage(Lnet/minecraft/world/entity/Entity;)F",
        at = @At("RETURN"),
        cancellable = true,
        remap = false
    )
    private void playerSubject$addShooterSpellDamage(
        Entity target,
        CallbackInfoReturnable<Float> cir
    ) {
        if (this.caster != null && this.playerSubject$reactive) {
            cir.setReturnValue(
                cir.getReturnValueF()
                    + ArsArmsPlayerSubjectEvents.getSpellDamageBonus(this.caster)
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
    private void playerSubject$useArsSpellDamageSource(
        Entity target,
        ServerLevel level,
        LightningBolt lightning
    ) {
        if (!this.playerSubject$reactive) {
            target.thunderHit(level, lightning);
            return;
        }

        DamageSource spellSource = ArsArmsPlayerSubjectEvents.buildArsSpellSource(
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

