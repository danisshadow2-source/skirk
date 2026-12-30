package dev.abyssaledge.combat;

import dev.abyssaledge.AbyssalEdge;
import dev.abyssaledge.data.SkirkState;
import dev.abyssaledge.item.AbyssalBladeItem;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = AbyssalEdge.MODID)
public final class PlayerEvents {
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        SkirkState s = SkirkState.of(p);
        boolean active = s.skillCooldown > 0 || s.burstCooldown > 0 || s.stanceTicks > 0;
        if (s.skillCooldown > 0) s.skillCooldown--;
        if (s.burstCooldown > 0) s.burstCooldown--;
        if (s.riftCooldown > 0) s.riftCooldown--;

        if (s.stanceTicks > 0) {
            // Если игрок убрал основной меч из правой руки — досрочно завершаем стойку и убираем второй клинок
            if (!(p.getMainHandItem().getItem() instanceof AbyssalBladeItem)) {
                SkirkSkills.endStance(p);
            } else {
                SkirkSkills.equipOffhandBlade(p);
                if (--s.stanceTicks == 0) SkirkSkills.endStance(p);
            }
        } else if (SkirkSkills.isPhantomBlade(p.getOffhandItem())) {
            SkirkSkills.clearOffhandBlade(p);
        }

        if (s.dashing) {
            p.resetFallDistance();
            Combat.absorb(p, p.position(), 6, 3, 8);
            if (++s.dashTicks > 80 || !(p.getMainHandItem().getItem() instanceof AbyssalBladeItem)) {
                SkirkSkills.endDash(p);
            }
        }
        // последний пакет при обнулении таймера нужен, чтобы HUD не "завис" на 1 секунде
        boolean finished = active && s.skillCooldown == 0 && s.burstCooldown == 0 && s.stanceTicks == 0;
        if (finished || (active && p.tickCount % 5 == 0)) SkirkSkills.sync(p);
    }

    @SubscribeEvent
    public static void toss(ItemTossEvent e) {
        if (SkirkSkills.isPhantomBlade(e.getEntity().getItem())) {
            e.setCanceled(true);
            if (e.getPlayer() instanceof ServerPlayer p && SkirkState.of(p).stanceTicks > 0) {
                SkirkSkills.equipOffhandBlade(p);
            }
        }
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            if (SkirkState.of(p).stanceTicks <= 0) SkirkSkills.clearOffhandBlade(p);
            SkirkSkills.sync(p);
        }
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            SkirkSkills.clearOffhandBlade(p);
            SkirkSkills.sync(p);
        }
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) { SkirkSkills.endDash(p); SkirkSkills.sync(p); }
    }

    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking e) {
        if (e.getTarget() instanceof ServerPlayer target && e.getEntity() instanceof ServerPlayer viewer) {
            PacketDistributor.sendToPlayer(viewer, SkirkSkills.snapshot(target));
        }
    }

    @SubscribeEvent
    public static void death(LivingDeathEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) { SkirkSkills.endDash(p); SkirkSkills.endStance(p); }
    }
}
