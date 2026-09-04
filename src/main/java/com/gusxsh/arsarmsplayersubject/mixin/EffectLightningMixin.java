package com.gusxsh.arsarmsplayersubject.mixin;

import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.SpellResolver;
import com.hollingsworth.arsnouveau.api.spell.SpellStats;
import com.hollingsworth.arsnouveau.common.entity.LightningEntity;
import com.hollingsworth.arsnouveau.common.spell.effect.EffectLightning;
import com.gusxsh.arsarmsplayersubject.ArsArmsPlayerSubjectEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EffectLightning.class, remap = false)
public abstract class EffectLightningMixin {
    @Inject(method = "onResolve", at = @At("HEAD"), remap = false)
    private void playerSubject$beginLightningContext(
        HitResult hitResult,
        Level level,
        LivingEntity caster,
        SpellStats spellStats,
        SpellContext spellContext,
        SpellResolver resolver,
        CallbackInfo ci
    ) {
        ArsArmsPlayerSubjectEvents.beginLightningContext(caster, spellContext);
    }

    @Redirect(
        method = "onResolve",
        at = @At(
            value = "INVOKE",
            target = "Lcom/hollingsworth/arsnouveau/common/entity/LightningEntity;m_20879_(Lnet/minecraft/server/level/ServerPlayer;)V",
            remap = false
        ),
        remap = false
    )
    private void playerSubject$redirectLightningOwner(
        LightningEntity lightning,
        ServerPlayer originalOwner
    ) {
        ServerPlayer shooter = ArsArmsPlayerSubjectEvents.getActiveLightningShooter();
        if (shooter != null) {
            ArsArmsPlayerSubjectEvents.markReactive(lightning);
        }
        lightning.setCause(shooter == null ? originalOwner : shooter);
    }

    @Inject(method = "onResolve", at = @At("RETURN"), remap = false)
    private void playerSubject$endLightningContext(
        HitResult hitResult,
        Level level,
        LivingEntity caster,
        SpellStats spellStats,
        SpellContext spellContext,
        SpellResolver resolver,
        CallbackInfo ci
    ) {
        ArsArmsPlayerSubjectEvents.endLightningContext();
    }
}

