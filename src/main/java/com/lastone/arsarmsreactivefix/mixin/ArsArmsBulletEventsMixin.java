package com.lastone.arsarmsreactivefix.mixin;

import com.lastone.arsarmsreactivefix.ArsArmsCastContext;
import com.mumu17.arsarms.event.ArsArmsBulletEvents;
import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.api.event.server.AmmoHitBlockEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ArsArmsBulletEvents.class, remap = false)
public abstract class ArsArmsBulletEventsMixin {
    @Inject(method = "onEntityHurtPre", at = @At("HEAD"), remap = false)
    private static void arsarmsFix$beginEntityHit(
        EntityHurtByGunEvent.Pre event,
        CallbackInfo ci
    ) {
        ArsArmsCastContext.beginActiveShooter(
            event.getAttacker() instanceof Player player ? player : null
        );
    }

    @Inject(method = "onEntityHurtPre", at = @At("RETURN"), remap = false)
    private static void arsarmsFix$endEntityHit(
        EntityHurtByGunEvent.Pre event,
        CallbackInfo ci
    ) {
        ArsArmsCastContext.endActiveShooter();
    }

    @Inject(method = "onAmmoHitBlock", at = @At("HEAD"), remap = false)
    private static void arsarmsFix$beginBlockHit(
        AmmoHitBlockEvent event,
        CallbackInfo ci
    ) {
        Entity owner = event.getAmmo().getOwner();
        ArsArmsCastContext.beginActiveShooter(
            owner instanceof Player player ? player : null
        );
    }

    @Inject(method = "onAmmoHitBlock", at = @At("RETURN"), remap = false)
    private static void arsarmsFix$endBlockHit(
        AmmoHitBlockEvent event,
        CallbackInfo ci
    ) {
        ArsArmsCastContext.endActiveShooter();
    }
}

