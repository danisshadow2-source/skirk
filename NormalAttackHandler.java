package dev.abyssaledge.combat;

import dev.abyssaledge.data.SkirkState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class NormalAttackHandler {
    private static final float[] DAMAGE = {6f, 6.5f, 4f, 7f, 11f};
    private static final float[] ROLL = {20f, -25f, 75f, -75f, 0f};

    public static void attack(ServerPlayer player) {
        SkirkState s = SkirkState.of(player);
        long now = player.level().getGameTime();
        if (now < s.nextAttackAt) return;
        if (now > s.comboResetAt) s.combo = 0;

        int hit = s.combo;
        boolean stance = s.stanceTicks > 0;
        boolean dualWield = stance && SkirkSkills.isPhantomBlade(player.getOffhandItem());
        boolean finisher = hit == 4;
        float damage = DAMAGE[hit] * (stance ? 1.25f : 1f);

        boolean empowered = s.witherStacks > 0;
        if (empowered) {
            damage *= s.witherMultiplier;
            s.witherStacks--;
        }

        double reach = stance ? 5.0 : 3.5;
        double minDot = stance ? -0.3 : 0.35; // шире дуга в стойке
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z).normalize();

        for (LivingEntity t : Combat.targets(player, eye, reach + 1)) {
            Vec3 to = t.getBoundingBox().getCenter().subtract(eye);
            Vec3 dir = new Vec3(to.x, 0, to.z).normalize();
            if (dir.dot(flat) < minDot && to.length() > 1.5) continue;
            if (!player.hasLineOfSight(t)) continue;
            Combat.damage(player, t, damage, stance || finisher);
        }

        Vec3 at = eye.add(look.scale(1.6)).add(0, -0.4, 0);
        float scale = (stance ? 3.2f : 2.0f) * (finisher ? 1.4f : 1f) * (empowered ? 1.2f : 1f);
        Combat.slash(player.serverLevel(), at, player.getYRot(), ROLL[hit], scale);
        Combat.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.8f, 1.1f + hit * 0.08f);

        // В стойке чередуем взмах правой и левой рукой, а на финальном ударе бьём обеими сразу
        if (dualWield) {
            if (finisher) {
                player.swing(InteractionHand.MAIN_HAND, true);
                ServerScheduler.later(player, 2, () -> {
                    if (!player.isAlive() || SkirkState.of(player).stanceTicks <= 0) return;
                    player.swing(InteractionHand.OFF_HAND, true);
                    Combat.slash(player.serverLevel(), eye.add(player.getLookAngle().scale(1.6)).add(0, -0.3, 0),
                            player.getYRot(), -35f, scale * 0.95f);
                    Combat.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.85f, 1.45f);
                });
            } else {
                InteractionHand hand = (hit % 2 == 0) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
                player.swing(hand, true);
                // Второй клинок наносит дополнительный режущий взмах со сдвигом в 2 тика
                final float offhandDamage = damage * 0.55f;
                final float offhandRoll = -ROLL[hit];
                ServerScheduler.later(player, 2, () -> {
                    if (!player.isAlive() || SkirkState.of(player).stanceTicks <= 0) return;
                    InteractionHand secondHand = (hand == InteractionHand.MAIN_HAND) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
                    player.swing(secondHand, true);
                    Vec3 eye2 = player.getEyePosition();
                    Vec3 look2 = player.getLookAngle();
                    Vec3 flat2 = new Vec3(look2.x, 0, look2.z).normalize();
                    for (LivingEntity t : Combat.targets(player, eye2, reach + 1)) {
                        Vec3 to = t.getBoundingBox().getCenter().subtract(eye2);
                        Vec3 dir = new Vec3(to.x, 0, to.z).normalize();
                        if (dir.dot(flat2) < minDot && to.length() > 1.5) continue;
                        if (!player.hasLineOfSight(t)) continue;
                        t.invulnerableTime = 0;
                        Combat.damage(player, t, offhandDamage, false);
                    }
                    Combat.slash(player.serverLevel(), eye2.add(look2.scale(1.6)).add(0, -0.35, 0),
                            player.getYRot(), offhandRoll, scale * 0.85f);
                    Combat.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.7f, 1.35f + hit * 0.08f);
                });
            }
        } else {
            player.swing(InteractionHand.MAIN_HAND, true);
        }

        s.combo = (hit + 1) % DAMAGE.length;
        s.nextAttackAt = now + (finisher ? 10 : 6);
        s.comboResetAt = now + 30;
        SkirkSkills.sync(player);
    }
}
