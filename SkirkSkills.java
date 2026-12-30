package dev.abyssaledge.combat;

import dev.abyssaledge.AbyssalEdge;
import dev.abyssaledge.data.SerpentsSubtlety;
import dev.abyssaledge.data.SkirkState;
import dev.abyssaledge.item.AbyssalBladeItem;
import dev.abyssaledge.network.AbilityPayload;
import dev.abyssaledge.network.CutscenePayload;
import dev.abyssaledge.network.SyncStatePayload;
import dev.abyssaledge.registry.ModRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public final class SkirkSkills {
    public static final String PHANTOM_TAG = "abyssaledge_phantom_blade";
    private static final ResourceLocation STANCE_SPEED = AbyssalEdge.id("stance_speed");
    private static final ResourceLocation STANCE_KB = AbyssalEdge.id("stance_knockback");
    private static final ResourceLocation DASH_SPEED = AbyssalEdge.id("dash_speed");
    private static final ResourceLocation DASH_GRAVITY = AbyssalEdge.id("dash_gravity");

    public static void handle(ServerPlayer p, AbilityPayload.Action action) {
        if (action == AbilityPayload.Action.DASH_END) { endDash(p); return; }
        if (!p.isAlive() || p.isSpectator() || !(p.getMainHandItem().getItem() instanceof AbyssalBladeItem)) return;
        if (p.level().getGameTime() < SkirkState.of(p).castingUntil) return;
        switch (action) {
            case ATTACK -> NormalAttackHandler.attack(p);
            case SKILL_TAP -> warpTap(p);
            case DASH_START -> startDash(p);
            case BURST -> burst(p);
            default -> { }
        }
    }

    // ---------- Havoc: Warp (активация стойки парных клинков на R) ----------
    private static void warpTap(ServerPlayer p) {
        SkirkState s = SkirkState.of(p);
        if (s.skillCooldown > 0) return;
        SerpentsSubtlety.add(p, 45);
        s.stanceTicks = 240;
        s.skillCooldown = 360;
        modifier(p, Attributes.MOVEMENT_SPEED, STANCE_SPEED, 0.3, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        modifier(p, Attributes.KNOCKBACK_RESISTANCE, STANCE_KB, 0.8, AttributeModifier.Operation.ADD_VALUE);
        equipOffhandBlade(p);
        Combat.sound(p, SoundEvents.AMETHYST_CLUSTER_BREAK, 1.5f, 0.6f);
        sync(p);
    }

    public static void equipOffhandBlade(ServerPlayer p) {
        ItemStack offhand = p.getOffhandItem();
        if (isPhantomBlade(offhand)) return;
        if (!offhand.isEmpty()) {
            if (!p.getInventory().add(offhand.copy())) {
                p.drop(offhand.copy(), false);
            }
        }
        ItemStack phantom = new ItemStack(ModRegistry.ABYSSAL_BLADE.get());
        CompoundTag tag = new CompoundTag();
        tag.putBoolean(PHANTOM_TAG, true);
        phantom.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        p.setItemInHand(InteractionHand.OFF_HAND, phantom);
    }

    public static void clearOffhandBlade(ServerPlayer p) {
        if (isPhantomBlade(p.getOffhandItem())) {
            p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        }
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack st = p.getInventory().getItem(i);
            if (isPhantomBlade(st)) {
                p.getInventory().setItem(i, ItemStack.EMPTY);
            }
        }
    }

    public static boolean isPhantomBlade(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof AbyssalBladeItem)) return false;
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().getBoolean(PHANTOM_TAG);
    }

    public static void endStance(ServerPlayer p) {
        SkirkState s = SkirkState.of(p);
        s.stanceTicks = 0;
        s.witherStacks = 0;
        remove(p, Attributes.MOVEMENT_SPEED, STANCE_SPEED);
        remove(p, Attributes.KNOCKBACK_RESISTANCE, STANCE_KB);
        clearOffhandBlade(p);
        sync(p);
    }

    private static void startDash(ServerPlayer p) {
        SkirkState s = SkirkState.of(p);
        if (s.dashing || s.skillCooldown > 0) return;
        s.dashing = true;
        s.dashTicks = 0;
        modifier(p, Attributes.MOVEMENT_SPEED, DASH_SPEED, 0.9, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        modifier(p, Attributes.GRAVITY, DASH_GRAVITY, -0.85, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        Vec3 look = p.getLookAngle();
        p.push(look.x * 1.2, Math.max(0.25, look.y * 0.6), look.z * 1.2);
        p.hurtMarked = true;
        Combat.sound(p, SoundEvents.ENDERMAN_TELEPORT, 1f, 0.7f);
        sync(p);
    }

    public static void endDash(ServerPlayer p) {
        SkirkState s = SkirkState.of(p);
        if (!s.dashing) return;
        s.dashing = false;
        s.skillCooldown = Math.max(s.skillCooldown, 100);
        remove(p, Attributes.MOVEMENT_SPEED, DASH_SPEED);
        remove(p, Attributes.GRAVITY, DASH_GRAVITY);
        sync(p);
    }

    // ---------- Бёрсты ----------
    private static void burst(ServerPlayer p) {
        SkirkState s = SkirkState.of(p);
        if (s.burstCooldown > 0) return;
        if (s.stanceTicks > 0) extinction(p, s);
        else if (SerpentsSubtlety.get(p) >= 50) ruin(p, s);
    }

    private static void extinction(ServerPlayer p, SkirkState s) {
        endDash(p);
        int absorbed = Combat.absorb(p, p.position(), 16, 3, 0);
        s.witherStacks = 10;
        s.witherMultiplier = 1.5f + 0.35f * absorbed;
        s.burstCooldown = 300;
        lock(p, s, 24);
        PacketDistributor.sendToPlayer(p, new CutscenePayload(true, p.getYRot()));
        Combat.sound(p, SoundEvents.WARDEN_SONIC_CHARGE, 1f, 1.6f);
        ServerScheduler.later(p, 16, () -> {
            Combat.slash(p.serverLevel(), p.position().add(0, 1, 0), p.getYRot(), 0, 5f);
            Combat.shake(p, 0.8f, 10);
        });
        sync(p);
    }

    private static void ruin(ServerPlayer p, SkirkState s) {
        endDash(p);
        float mult = 1f + Math.min(62, SerpentsSubtlety.get(p)) * 0.01f;
        SerpentsSubtlety.set(p, 0);
        s.burstCooldown = 300;
        lock(p, s, 92);

        float yaw = p.getYRot();
        Vec3 forward = Vec3.directionFromRotation(0, yaw);
        Vec3 center = p.position().add(forward.scale(4)).add(0, 1, 0);
        ServerLevel level = p.serverLevel();

        for (LivingEntity t : Combat.targets(p, center, 12)) {
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 6), p);
        }
        PacketDistributor.sendToPlayer(p, new CutscenePayload(false, yaw));
        Combat.sound(p, SoundEvents.WARDEN_SONIC_CHARGE, 2f, 0.8f);

        for (int i = 0; i < 5; i++) {
            int n = i;
            ServerScheduler.later(p, 44 + i * 5, () -> {
                double a = n * 2.4;
                Vec3 at = center.add(Math.cos(a) * 2, (n % 2) * 0.8, Math.sin(a) * 2);
                Combat.slash(level, at, yaw + n * 72, -60 + n * 30, 6f);
                Combat.targets(p, center, 8).forEach(t -> Combat.damage(p, t, 6f * mult, true));
                Combat.sound(p, SoundEvents.PLAYER_ATTACK_SWEEP, 2f, 0.6f + n * 0.1f);
                Combat.shake(p, 0.5f, 5);
            });
        }
        ServerScheduler.later(p, 76, () -> {
            Combat.targets(p, center, 10).forEach(t -> Combat.damage(p, t, 24f * mult, true));
            level.sendParticles(ModRegistry.SHARD.get(), center.x, center.y, center.z, 250, 2, 1.5, 2, 0.6);
            level.sendParticles(ModRegistry.MOTE.get(), center.x, center.y, center.z, 120, 3, 2, 3, 0.2);
            for (int i = 0; i < 4; i++) Combat.slash(level, center, yaw + i * 45, i % 2 == 0 ? 45 : -45, 9f);
            Combat.sound(p, SoundEvents.GLASS_BREAK, 3f, 0.5f);
            Combat.sound(p, SoundEvents.GENERIC_EXPLODE.value(), 2f, 0.8f);
            Combat.shake(p, 2.5f, 25);
        });
        sync(p);
    }

    private static void lock(ServerPlayer p, SkirkState s, int ticks) {
        s.castingUntil = p.level().getGameTime() + ticks;
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, ticks, 4, false, false));
    }

    // ---------- утилиты ----------
    private static void modifier(ServerPlayer p, Holder<Attribute> attr, ResourceLocation id,
                                 double amount, AttributeModifier.Operation op) {
        AttributeInstance i = p.getAttribute(attr);
        if (i != null) i.addOrUpdateTransientModifier(new AttributeModifier(id, amount, op));
    }

    private static void remove(ServerPlayer p, Holder<Attribute> attr, ResourceLocation id) {
        AttributeInstance i = p.getAttribute(attr);
        if (i != null) i.removeModifier(id);
    }

    public static void sync(ServerPlayer p) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, snapshot(p));
    }

    public static SyncStatePayload snapshot(ServerPlayer p) {
        SkirkState s = SkirkState.of(p);
        return new SyncStatePayload(p.getId(), SerpentsSubtlety.get(p), s.stanceTicks, s.witherStacks,
                s.dashing, s.skillCooldown, s.burstCooldown);
    }
}
