package dev.abyssaledge.data;

import dev.abyssaledge.registry.ModRegistry;
import net.minecraft.world.entity.player.Player;

/** Временное серверное состояние (не сохраняется в мир). */
public class SkirkState {
    public int stanceTicks, dashTicks, witherStacks, combo;
    public int skillCooldown, burstCooldown, riftCooldown;
    public float witherMultiplier = 1f;
    public boolean dashing;
    public long nextAttackAt, comboResetAt, castingUntil;

    public static SkirkState of(Player player) {
        return player.getData(ModRegistry.STATE.get());
    }
}
