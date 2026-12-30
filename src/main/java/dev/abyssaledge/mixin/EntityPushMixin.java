package dev.abyssaledge.mixin;

import dev.abyssaledge.client.ClientSkirkData;
import dev.abyssaledge.data.SkirkState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Во время рывка игрок проходит сквозь сущностей. */
@Mixin(Entity.class)
public abstract class EntityPushMixin {
    @Inject(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void abyssaledge$phase(Entity other, CallbackInfo ci) {
        if (abyssaledge$dashing((Entity) (Object) this) || abyssaledge$dashing(other)) ci.cancel();
    }

    private static boolean abyssaledge$dashing(Entity e) {
        if (!(e instanceof Player p)) return false;
        return p.level().isClientSide ? ClientSkirkData.isDashing(p.getId()) : SkirkState.of(p).dashing;
    }
}
