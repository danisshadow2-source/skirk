package dev.abyssaledge.entity;

import dev.abyssaledge.combat.Combat;
import dev.abyssaledge.registry.ModRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

/** Пронзающее самонаводящееся копьё, собирает разломы по пути. */
public class CrystalSpearEntity extends Entity {
    private static final double SPEED = 1.4;
    private ServerPlayer owner;
    private final Set<Integer> hit = new HashSet<>();

    public CrystalSpearEntity(EntityType<? extends CrystalSpearEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    public void launch(ServerPlayer p) {
        owner = p;
        setPos(p.getEyePosition().add(p.getLookAngle()));
        setDeltaMovement(p.getLookAngle().scale(SPEED));
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 velocity = getDeltaMovement();
        if (level() instanceof ServerLevel server) {
            if (owner == null || !owner.isAlive() || owner.level() != level() || tickCount > 40) { discard(); return; }

            Vec3 dir = velocity.normalize();
            LivingEntity target = Combat.targets(owner, position(), 12).stream()
                    .filter(t -> !hit.contains(t.getId()))
                    .filter(t -> t.getBoundingBox().getCenter().subtract(position()).normalize().dot(dir) > 0.4)
                    .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
            if (target != null) {
                Vec3 want = target.getBoundingBox().getCenter().subtract(position()).normalize();
                velocity = dir.lerp(want, 0.3).normalize().scale(SPEED);
                setDeltaMovement(velocity);
                hasImpulse = true;
            }

            Vec3 next = position().add(velocity);
            for (LivingEntity t : Combat.targets(owner, position().add(velocity.scale(0.5)), 3)) {
                if (t.getBoundingBox().inflate(0.5).clip(position(), next).isPresent()
                        || t.getBoundingBox().inflate(0.5).contains(position())) {
                    if (hit.add(t.getId())) Combat.damage(owner, t, 12f, true);
                }
            }
            Combat.absorb(owner, position(), 3.5, 3, 8);
            server.sendParticles(ModRegistry.MOTE.get(), getX(), getY(), getZ(), 4, .15, .15, .15, .02);

            if (level().clip(new ClipContext(position(), next, ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) {
                server.sendParticles(ModRegistry.SHARD.get(), getX(), getY(), getZ(), 30, .2, .2, .2, .3);
                discard();
                return;
            }
        }
        setPos(position().add(velocity));
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) { }
    @Override protected void readAdditionalSaveData(CompoundTag tag) { }
    @Override protected void addAdditionalSaveData(CompoundTag tag) { }
}
