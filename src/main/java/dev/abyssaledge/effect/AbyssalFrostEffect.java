package dev.abyssaledge.effect;

import dev.abyssaledge.AbyssalEdge;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class AbyssalFrostEffect extends MobEffect {
    public AbyssalFrostEffect() {
        super(MobEffectCategory.HARMFUL, 0x6AD8FF);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, AbyssalEdge.id("frost_slow"), -0.35,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        // как в рыхлом снегу: иней на экране и урон от полного замерзания
        entity.setTicksFrozen(Math.min(entity.getTicksRequiredToFreeze() + 5, entity.getTicksFrozen() + 8));
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) { return true; }
}
