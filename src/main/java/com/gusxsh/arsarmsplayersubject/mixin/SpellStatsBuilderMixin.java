package com.gusxsh.arsarmsplayersubject.mixin;

import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.SpellStats;
import com.gusxsh.arsarmsplayersubject.ArsArmsPlayerSubjectEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SpellStats.Builder.class, remap = false)
public abstract class SpellStatsBuilderMixin {
    @Inject(
        method = "build",
        at = @At("HEAD"),
        remap = false
    )
    private void playerSubject$replaceCasterModifiers(
        AbstractSpellPart spellPart,
        HitResult hitResult,
        Level level,
        LivingEntity caster,
        SpellContext spellContext,
        CallbackInfoReturnable<SpellStats> cir
    ) {
        ArsArmsPlayerSubjectEvents.replaceCasterModifiers(
            (SpellStats.Builder) (Object) this,
            caster,
            spellContext
        );
    }
}

