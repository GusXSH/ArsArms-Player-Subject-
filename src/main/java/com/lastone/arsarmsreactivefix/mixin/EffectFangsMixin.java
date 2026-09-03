package com.lastone.arsarmsreactivefix.mixin;

import com.hollingsworth.arsnouveau.common.entity.EntityEvokerFangs;
import com.lastone.arsarmsreactivefix.ArsArmsSpellDamageEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityEvokerFangs.class, remap = false)
public abstract class EffectFangsMixin {
    @Shadow(remap = false)
    float damage;

    @Inject(
        method = "<init>(Lnet/minecraft/world/level/Level;DDDFILnet/minecraft/world/entity/LivingEntity;F)V",
        at = @At("RETURN"),
        remap = false
    )
    private void arsarmsFix$bridgeFangCaster(
        Level level,
        double x,
        double y,
        double z,
        float yRot,
        int warmupDelayTicks,
        LivingEntity originalCaster,
        float originalDamage,
        CallbackInfo ci
    ) {
        if (level == null || level.isClientSide()) {
            return;
        }

        ServerPlayer shooter = ArsArmsSpellDamageEvents.getActiveShooter(level);
        if (shooter != null) {
            EntityEvokerFangs fangs = (EntityEvokerFangs) (Object) this;
            ArsArmsSpellDamageEvents.markReactive(fangs);
            fangs.setOwner(shooter);
            this.damage += ArsArmsSpellDamageEvents.getSpellDamageBonus(shooter);
            return;
        }
    }
}

