package com.gusxsh.arsarmsplayersubject;

import com.hollingsworth.arsnouveau.api.event.SpellDamageEvent;
import com.hollingsworth.arsnouveau.api.perk.PerkAttributes;
import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.SpellStats;
import com.hollingsworth.arsnouveau.api.util.DamageUtil;
import com.hollingsworth.arsnouveau.setup.registry.DamageTypesRegistry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;

@Mod.EventBusSubscriber(
    modid = ArsArmsPlayerSubject.MOD_ID,
    bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class ArsArmsPlayerSubjectEvents {
    private static final ThreadLocal<Deque<LightningContext>> ACTIVE_LIGHTNING_CONTEXT =
        new ThreadLocal<>();

    private ArsArmsPlayerSubjectEvents() {
    }

    public static void replaceCasterModifiers(
        SpellStats.Builder builder,
        LivingEntity caster,
        SpellContext spellContext
    ) {
        ServerPlayer shooter = getShootingPlayer(caster, spellContext);
        if (shooter == null) {
            return;
        }

        // Reactive spells can use a hit target or marker as their caster. Only the player
        // who fired the gun should contribute equipment and Curios spell modifiers.
        builder.setItems(new ArrayList<>());
        builder.addItemsFromEntity(shooter);
    }

    @SubscribeEvent
    public static void onSpellDamage(SpellDamageEvent.Pre event) {
        ServerPlayer shooter = getShootingPlayer(event.caster, event.context);
        if (shooter == null) {
            return;
        }

        DamageSource originalSource = event.damageSource;
        event.damage += getSpellDamageDifference(shooter, event.caster);
        event.caster = shooter;
        event.damageSource = replaceDamageSource(originalSource, shooter);
    }

    public static ServerPlayer getShootingPlayer(LivingEntity caster, SpellContext spellContext) {
        UUID shooterId = ArsArmsPlayerSubjectContext.getShooterId(spellContext);
        if (shooterId == null || caster == null || caster.level().isClientSide()) {
            return null;
        }

        MinecraftServer server = caster.getServer();
        return server == null ? null : server.getPlayerList().getPlayer(shooterId);
    }

    public static ServerPlayer getActiveShooter(Level level) {
        return getServerPlayer(level, ArsArmsPlayerSubjectContext.getActiveShooterId());
    }

    public static void beginLightningContext(LivingEntity caster, SpellContext spellContext) {
        Deque<LightningContext> contexts = ACTIVE_LIGHTNING_CONTEXT.get();
        if (contexts == null) {
            contexts = new ArrayDeque<>();
            ACTIVE_LIGHTNING_CONTEXT.set(contexts);
        }
        contexts.push(new LightningContext(caster, spellContext));
    }

    public static ServerPlayer getActiveLightningShooter() {
        Deque<LightningContext> contexts = ACTIVE_LIGHTNING_CONTEXT.get();
        LightningContext context = contexts == null ? null : contexts.peek();
        return context == null ? null : getShootingPlayer(context.caster(), context.spellContext());
    }

    public static DamageSource buildArsSpellSource(Level level, ServerPlayer shooter) {
        return level == null || shooter == null
            ? null
            : DamageUtil.source(
                level,
                DamageTypesRegistry.GENERIC_SPELL_DAMAGE,
                shooter,
                shooter
            );
    }

    public static DamageSource buildArsFrostSource(Level level, ServerPlayer shooter) {
        return level == null || shooter == null
            ? null
            : DamageUtil.source(level, DamageTypesRegistry.COLD_SNAP, shooter, shooter);
    }

    private static DamageSource replaceDamageSource(
        DamageSource originalSource,
        ServerPlayer shooter
    ) {
        if (originalSource == null || shooter == null) {
            return originalSource;
        }

        DamageUtil.SpellDamageSource replacement =
            new DamageUtil.SpellDamageSource(
                originalSource.typeHolder(),
                shooter,
                shooter
            );
        if (originalSource instanceof DamageUtil.SpellDamageSource originalSpellSource) {
            replacement.setLuckLevel(originalSpellSource.getLuckLevel());
        }
        return replacement;
    }

    public static float getSpellDamageBonus(LivingEntity entity) {
        return (float) getAttributeValue(entity, PerkAttributes.SPELL_DAMAGE_BONUS.get());
    }

    public static float getSpellDamageDifference(
        LivingEntity preferredEntity,
        LivingEntity originalEntity
    ) {
        Attribute spellDamage = PerkAttributes.SPELL_DAMAGE_BONUS.get();
        return (float) (
            getAttributeValue(preferredEntity, spellDamage)
                - getAttributeValue(originalEntity, spellDamage)
        );
    }

    public static void endLightningContext() {
        Deque<LightningContext> contexts = ACTIVE_LIGHTNING_CONTEXT.get();
        if (contexts == null || contexts.isEmpty()) {
            ACTIVE_LIGHTNING_CONTEXT.remove();
            return;
        }

        contexts.pop();
        if (contexts.isEmpty()) {
            ACTIVE_LIGHTNING_CONTEXT.remove();
        }
    }

    public static void markReactive(Entity entity) {
        if (entity instanceof ReactiveSpellEntityMarker marker) {
            marker.playerSubject$markReactive();
        }
    }

    public static boolean isReactive(Entity entity) {
        return entity instanceof ReactiveSpellEntityMarker marker
            && marker.playerSubject$isReactive();
    }

    private static ServerPlayer getServerPlayer(Level level, UUID playerId) {
        if (playerId == null || level == null || level.isClientSide()) {
            return null;
        }

        MinecraftServer server = level.getServer();
        return server == null ? null : server.getPlayerList().getPlayer(playerId);
    }

    private static double getAttributeValue(LivingEntity entity, Attribute attribute) {
        return entity != null && entity.getAttributes().hasAttribute(attribute)
            ? entity.getAttributeValue(attribute)
            : 0.0D;
    }

    private record LightningContext(LivingEntity caster, SpellContext spellContext) {
    }
}

