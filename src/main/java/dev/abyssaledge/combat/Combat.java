package dev.abyssaledge.combat;

import dev.abyssaledge.data.SerpentsSubtlety;
import dev.abyssaledge.data.SkirkState;
import dev.abyssaledge.entity.VoidRiftEntity;
import dev.abyssaledge.network.ShakePayload;
import dev.abyssaledge.registry.ModRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Comparator;
import java.util.List;

/** Общие серверные операции: выбор целей, урон, мороз, разломы, эффекты. */
public final class Combat {
    public static final int MAX_RIFTS = 3;

    public static boolean canHit(Player owner, LivingEntity t) {
        if (t == owner || !t.isAlive() || t.isSpectator() || t instanceof ArmorStand) return false;
        if (owner.isAlliedTo(t)) return false;
        if (t instanceof TamableAnimal pet && pet.isOwnedBy(owner)) return false;
        return !(t instanceof Player other) || owner.canHarmPlayer(other);
    }

    public static List<LivingEntity> targets(Player owner, Vec3 center, double radius) {
        return owner.level().getEntitiesOfClass(LivingEntity.class,
                new AABB(center, center).inflate(radius),
                t -> canHit(owner, t) && t.distanceToSqr(center) <= radius * radius);
    }

    public static void damage(ServerPlayer owner, LivingEntity target, float amount, boolean frost) {
        target.invulnerableTime = 0; // чтобы быстрые серии не "съедались"
        if (!target.hurt(owner.damageSources().playerAttack(owner), amount)) return;
        if (frost && target.isAlive()) {
            target.addEffect(new MobEffectInstance(ModRegistry.ABYSSAL_FROST, 80, 0), owner);
        }
        if (frost || target.isFullyFrozen()) spawnRift(owner, target.position().add(0, target.getBbHeight() + 0.6, 0));
    }

    public static List<VoidRiftEntity> rifts(ServerPlayer owner, Vec3 center, double radius) {
        return owner.serverLevel().getEntitiesOfClass(VoidRiftEntity.class,
                new AABB(center, center).inflate(radius),
                r -> r.isAlive() && r.isOwnedBy(owner));
    }

    public static void spawnRift(ServerPlayer owner, Vec3 pos) {
        SkirkState state = SkirkState.of(owner);
        if (state.riftCooldown > 0) return;
        List<VoidRiftEntity> own = rifts(owner, owner.position(), 64);
        if (own.size() >= MAX_RIFTS) {
            own.stream().max(Comparator.comparingInt(r -> r.tickCount)).ifPresent(VoidRiftEntity::discard);
        }
        VoidRiftEntity rift = new VoidRiftEntity(ModRegistry.VOID_RIFT.get(), owner.level());
        rift.setOwner(owner);
        rift.setPos(pos);
        owner.level().addFreshEntity(rift);
        state.riftCooldown = 30;
    }

    /** Поглощает до limit разломов и возвращает их число. */
    public static int absorb(ServerPlayer owner, Vec3 center, double radius, int limit, int pointsEach) {
        int count = 0;
        for (VoidRiftEntity rift : rifts(owner, center, radius)) {
            if (count >= limit) break;
            Vec3 from = rift.position(), to = owner.position().add(0, 1, 0);
            for (int i = 0; i <= 10; i++) {
                Vec3 p = from.lerp(to, i / 10.0);
                owner.serverLevel().sendParticles(ModRegistry.MOTE.get(), p.x, p.y, p.z, 2, .05, .05, .05, .01);
            }
            rift.discard();
            count++;
        }
        if (count > 0 && pointsEach > 0) SerpentsSubtlety.add(owner, count * pointsEach);
        return count;
    }

    /** Полумесяц: при count=0 скорость частицы несёт (yaw, roll, scale). */
    public static void slash(ServerLevel level, Vec3 pos, float yawDeg, float rollDeg, float scale) {
        level.sendParticles(ModRegistry.SLASH.get(), pos.x, pos.y, pos.z, 0,
                Math.toRadians(yawDeg), Math.toRadians(rollDeg), scale, 1.0);
    }

    public static void sound(ServerPlayer p, SoundEvent sound, float volume, float pitch) {
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
    }

    public static void shake(ServerPlayer source, float strength, int ticks) {
        PacketDistributor.sendToPlayersNear(source.serverLevel(), null,
                source.getX(), source.getY(), source.getZ(), 32, new ShakePayload(strength, ticks));
    }
}
