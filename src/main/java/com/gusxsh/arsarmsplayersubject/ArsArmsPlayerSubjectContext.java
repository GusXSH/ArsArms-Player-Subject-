package com.gusxsh.arsarmsplayersubject;

import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;

public final class ArsArmsPlayerSubjectContext {
    public static final String SHOOTER_UUID_TAG =
        "arsarms_player_subject.shooter_uuid";
    private static final UUID EMPTY_FRAME = new UUID(0L, 0L);
    private static final ThreadLocal<Deque<UUID>> ACTIVE_SHOOTERS = new ThreadLocal<>();

    private ArsArmsPlayerSubjectContext() {
    }

    public static UUID getActiveShooterId() {
        Deque<UUID> shooters = ACTIVE_SHOOTERS.get();
        UUID shooterId = shooters == null ? null : shooters.peek();
        return EMPTY_FRAME.equals(shooterId) ? null : shooterId;
    }

    public static void beginActiveShooter(Player player) {
        Deque<UUID> shooters = ACTIVE_SHOOTERS.get();
        if (shooters == null) {
            shooters = new ArrayDeque<>();
            ACTIVE_SHOOTERS.set(shooters);
        }
        shooters.push(player == null ? EMPTY_FRAME : player.getUUID());
    }

    public static void endActiveShooter() {
        Deque<UUID> shooters = ACTIVE_SHOOTERS.get();
        if (!shooters.isEmpty()) {
            shooters.pop();
        }
        if (shooters.isEmpty()) {
            ACTIVE_SHOOTERS.remove();
        }
    }

    public static void clearActiveShooters() {
        ACTIVE_SHOOTERS.remove();
    }

    public static void tagSpellContext(SpellContext spellContext) {
        UUID shooterId = getActiveShooterId();
        if (shooterId == null || spellContext == null) {
            return;
        }

        if (spellContext.tag == null) {
            spellContext.tag = new CompoundTag();
        }
        spellContext.tag.putUUID(SHOOTER_UUID_TAG, shooterId);
    }

    public static UUID getShooterId(SpellContext spellContext) {
        if (spellContext == null || spellContext.tag == null
            || !spellContext.tag.hasUUID(SHOOTER_UUID_TAG)) {
            return null;
        }
        return spellContext.tag.getUUID(SHOOTER_UUID_TAG);
    }
}

