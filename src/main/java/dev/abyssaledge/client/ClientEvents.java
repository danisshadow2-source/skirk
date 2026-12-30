package dev.abyssaledge.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.abyssaledge.AbyssalEdge;
import dev.abyssaledge.client.cutscene.CameraShake;
import dev.abyssaledge.client.cutscene.CutsceneManager;
import dev.abyssaledge.client.cutscene.PostFx;
import dev.abyssaledge.item.AbyssalBladeItem;
import dev.abyssaledge.network.AbilityPayload;
import dev.abyssaledge.network.AbilityPayload.Action;
import dev.abyssaledge.network.SyncStatePayload;
import dev.abyssaledge.registry.ModRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = AbyssalEdge.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private static final String CATEGORY = "key.categories.abyssaledge";
    public static final KeyMapping SKILL = new KeyMapping("key.abyssaledge.skill",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);
    public static final KeyMapping BURST = new KeyMapping("key.abyssaledge.burst",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY);
    private static final int HOLD_TICKS = 6;
    private static int held;

    private static void send(Action a) { PacketDistributor.sendToServer(new AbilityPayload(a)); }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        CutsceneManager.tick();
        if (mc.player == null || mc.level == null || mc.isPaused()) return;
        CameraShake.tick();

        // тап или удержание R
        if (SKILL.isDown() && mc.screen == null) {
            if (++held == HOLD_TICKS) send(Action.DASH_START);
        } else if (held > 0) {
            send(held >= HOLD_TICKS ? Action.DASH_END : Action.SKILL_TAP);
            held = 0;
        }
        while (SKILL.consumeClick()) { }
        while (BURST.consumeClick()) if (!CutsceneManager.isActive()) send(Action.BURST);

        for (Player p : mc.level.players()) aura(mc, p);
    }

    /** "Крылья" бездны и тёмный след — чисто клиентские частицы. */
    private static void aura(Minecraft mc, Player p) {
        SyncStatePayload s = ClientSkirkData.get(p.getId());
        if (s == null || (s.stanceTicks() <= 0 && !s.dashing())) return;
        boolean self = p == mc.player && mc.options.getCameraType().isFirstPerson();
        if (s.dashing()) {
            for (int i = 0; i < 6; i++) {
                mc.level.addParticle(ModRegistry.MOTE.get(), p.getRandomX(0.6),
                        self ? p.getY() + 0.2 : p.getRandomY(), p.getRandomZ(0.6), 0, 0, 0);
            }
        }
        if (s.stanceTicks() > 0 && !self && p.tickCount % 2 == 0) {
            double rad = Math.toRadians(p.yBodyRot);
            double fx = -Math.sin(rad), fz = Math.cos(rad);
            double rx = -fz, rz = fx;
            for (int side = -1; side <= 1; side += 2) {
                for (int i = 1; i <= 6; i++) {
                    double out = side * (0.2 + i * 0.18);
                    double up = 1.2 + Math.sin(i / 6.0 * Math.PI) * 0.6 + i * 0.05;
                    mc.level.addParticle(ModRegistry.MOTE.get(),
                            p.getX() + rx * out - fx * 0.4, p.getY() + up,
                            p.getZ() + rz * out - fz * 0.4, 0, -0.01, 0);
                }
            }
        }
    }

    @SubscribeEvent
    public static void click(InputEvent.InteractionKeyMappingTriggered e) {
        Minecraft mc = Minecraft.getInstance();
        if (CutsceneManager.isActive()) { e.setSwingHand(false); e.setCanceled(true); return; }
        if (!e.isAttack() || mc.player == null
                || !(mc.player.getMainHandItem().getItem() instanceof AbyssalBladeItem)) return;
        if (mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK) return; // копать можно
        e.setSwingHand(false);
        e.setCanceled(true);
        send(Action.ATTACK);
    }

    @SubscribeEvent
    public static void movement(MovementInputUpdateEvent e) {
        if (!CutsceneManager.isActive()) return;
        Input in = e.getInput();
        in.forwardImpulse = 0;
        in.leftImpulse = 0;
        in.up = in.down = in.left = in.right = in.jumping = in.shiftKeyDown = false;
    }

    @SubscribeEvent
    public static void angles(ViewportEvent.ComputeCameraAngles e) {
        float partial = (float) e.getPartialTick();
        CutsceneManager.View v = CutsceneManager.sample(partial);
        if (v != null) {
            e.setYaw(v.yaw());
            e.setPitch(v.pitch());
            e.setRoll(v.roll());
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        double time = mc.level.getGameTime() + partial;
        e.setYaw(e.getYaw() + CameraShake.offset(time, 0));
        e.setPitch(e.getPitch() + CameraShake.offset(time, 1));
        e.setRoll(e.getRoll() + CameraShake.offset(time, 2));
    }

    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov e) {
        CutsceneManager.View v = CutsceneManager.sample((float) e.getPartialTick());
        if (v != null) e.setFOV(v.fov());
    }

    @SubscribeEvent
    public static void frame(RenderFrameEvent.Pre e) {
        if (!CutsceneManager.isActive()) return;
        float partial = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        PostFx.update(CutsceneManager.fxIntensity(partial), (System.currentTimeMillis() % 100000) / 1000f);
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
        CutsceneManager.stop();
        CameraShake.clear();
        ClientSkirkData.clear();
        held = 0;
    }
}
