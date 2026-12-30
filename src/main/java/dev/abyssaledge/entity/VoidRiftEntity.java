package dev.abyssaledge.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.UUID;

public class VoidRiftEntity extends Entity {
    private UUID owner;

    public VoidRiftEntity(EntityType<? extends VoidRiftEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    public void setOwner(Player p) { owner = p.getUUID(); }
    public boolean isOwnedBy(Player p) { return p.getUUID().equals(owner); }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount > 240) discard();
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) { }
    @Override protected void readAdditionalSaveData(CompoundTag tag) { }
    @Override protected void addAdditionalSaveData(CompoundTag tag) { }
}
