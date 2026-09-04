package com.gusxsh.arsarmsplayersubject.mixin;

import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.SpellResolver;
import com.hollingsworth.arsnouveau.common.spell.casters.ReactiveCaster;
import com.gusxsh.arsarmsplayersubject.ArsArmsPlayerSubjectContext;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ReactiveCaster.class, remap = false)
public abstract class ReactiveCasterMixin {
    @Inject(method = "getSpellResolver", at = @At("HEAD"), remap = false)
    private void playerSubject$tagSpellContext(
        SpellContext spellContext,
        Level level,
        LivingEntity caster,
        InteractionHand hand,
        CallbackInfoReturnable<SpellResolver> cir
    ) {
        ArsArmsPlayerSubjectContext.tagSpellContext(spellContext);
    }
}

