package dev.abyssaledge.registry;

import dev.abyssaledge.AbyssalEdge;
import dev.abyssaledge.data.SerpentsSubtlety;
import dev.abyssaledge.data.SkirkState;
import dev.abyssaledge.effect.AbyssalFrostEffect;
import dev.abyssaledge.entity.CrystalSpearEntity;
import dev.abyssaledge.entity.VoidRiftEntity;
import dev.abyssaledge.item.AbyssalBladeItem;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModRegistry {
    private static final String ID = AbyssalEdge.MODID;
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, ID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, ID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ID);

    public static final DeferredItem<AbyssalBladeItem> ABYSSAL_BLADE =
            ITEMS.register("abyssal_blade", () -> new AbyssalBladeItem());

    public static final Supplier<EntityType<VoidRiftEntity>> VOID_RIFT = ENTITIES.register("void_rift",
            () -> EntityType.Builder.<VoidRiftEntity>of(VoidRiftEntity::new, MobCategory.MISC)
                    .sized(1.0f, 1.6f).clientTrackingRange(8).updateInterval(2).noSave().build("void_rift"));
    public static final Supplier<EntityType<CrystalSpearEntity>> CRYSTAL_SPEAR = ENTITIES.register("crystal_spear",
            () -> EntityType.Builder.<CrystalSpearEntity>of(CrystalSpearEntity::new, MobCategory.MISC)
                    .sized(0.6f, 0.6f).clientTrackingRange(8).updateInterval(1).noSave().build("crystal_spear"));

    public static final Supplier<SimpleParticleType> SLASH =
            PARTICLES.register("abyssal_slash", () -> new SimpleParticleType(true));
    public static final Supplier<SimpleParticleType> SHARD =
            PARTICLES.register("void_shard", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> MOTE =
            PARTICLES.register("abyss_mote", () -> new SimpleParticleType(false));

    public static final DeferredHolder<MobEffect, MobEffect> ABYSSAL_FROST =
            EFFECTS.register("abyssal_frost", () -> new AbyssalFrostEffect());

    public static final Supplier<AttachmentType<SerpentsSubtlety>> SUBTLETY = ATTACHMENTS.register("serpents_subtlety",
            () -> AttachmentType.builder(() -> new SerpentsSubtlety(0)).serialize(SerpentsSubtlety.CODEC).build());
    public static final Supplier<AttachmentType<SkirkState>> STATE = ATTACHMENTS.register("skirk_state",
            () -> AttachmentType.builder(() -> new SkirkState()).build());

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        ENTITIES.register(bus);
        PARTICLES.register(bus);
        EFFECTS.register(bus);
        ATTACHMENTS.register(bus);
    }
}
