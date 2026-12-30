package dev.abyssaledge.mixin;

import dev.abyssaledge.client.cutscene.CutsceneManager;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Только позиция: углы и FOV идут через события NeoForge. */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setPosition(Vec3 pos);

    @Inject(method = "setup", at = @At("TAIL"))
    private void abyssaledge$cutscene(BlockGetter level, Entity entity, boolean detached, boolean mirrored,
                                      float partial, CallbackInfo ci) {
        CutsceneManager.View view = CutsceneManager.sample(partial);
        if (view != null) setPosition(view.pos());
    }
}
