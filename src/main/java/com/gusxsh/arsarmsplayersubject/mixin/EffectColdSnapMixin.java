package com.gusxsh.arsarmsplayersubject.mixin;

import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.SpellResolver;
import com.hollingsworth.arsnouveau.api.spell.SpellStats;
import com.hollingsworth.arsnouveau.common.entity.IceShardEntity;
import com.hollingsworth.arsnouveau.common.spell.effect.EffectColdSnap;
import com.gusxsh.arsarmsplayersubject.ArsArmsPlayerSubjectEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = EffectColdSnap.class, remap = false)
public abstract class EffectColdSnapMixin {
    @Redirect(
        method = "spawnIce(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/Vec3;Lcom/hollingsworth/arsnouveau/api/spell/SpellStats;Lcom/hollingsworth/arsnouveau/api/spell/SpellContext;Lcom/hollingsworth/arsnouveau/api/spell/SpellResolver;Lnet/minecraft/world/entity/LivingEntity;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;m_7967_(Lnet/minecraft/world/entity/Entity;)Z",
            remap = false
        )
    )
    private boolean playerSubject$prepareAndSpawnIceShard(
        Level level,
        Entity entity,
        Level originalLevel,
        BlockPos shardPos,
        BlockPos originPos,
        Vec3 velocity,
        SpellStats spellStats,
        SpellContext spellContext,
        SpellResolver resolver,
        LivingEntity caster
    ) {
        if (entity instanceof IceShardEntity shard) {
            ServerPlayer player = ArsArmsPlayerSubjectEvents.getShootingPlayer(
                caster,
                spellContext
            );

            if (player != null) {
                ArsArmsPlayerSubjectEvents.markReactive(shard);
                shard.shooter = player;
                shard.baseDamage += ArsArmsPlayerSubjectEvents.getSpellDamageBonus(player);
            }
        }

        return level.addFreshEntity(entity);
    }
}

