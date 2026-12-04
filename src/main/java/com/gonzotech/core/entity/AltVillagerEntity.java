package com.gonzotech.core.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

/** Persistent factory resident. Server-only finite-state AI owns its pocket and transactions. */
public class AltVillagerEntity extends PathfinderMob {

    final AltLife life = new AltLife(this);
    private static final EntityDataAccessor<Boolean> DRINKING = SynchedEntityData.defineId(AltVillagerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> COMA = SynchedEntityData.defineId(AltVillagerEntity.class, EntityDataSerializers.BOOLEAN);
    public boolean isDrinking() { return entityData.get(DRINKING); }
    public boolean isInComa() { return entityData.get(COMA); }
    void visual(boolean drinking, boolean coma) { entityData.set(DRINKING, drinking); entityData.set(COMA, coma); }
    public void setFactoryHome(net.minecraft.core.BlockPos pos, int radius) { life.home(pos, radius); }
    public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
        return net.minecraft.world.entity.npc.Villager.createAttributes()
            .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, 3.0);
    }
    @Override public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level,
        net.minecraft.world.DifficultyInstance difficulty, net.minecraft.world.entity.EntitySpawnReason reason,
        net.minecraft.world.entity.SpawnGroupData data) {
        var result=super.finalizeSpawn(level,difficulty,reason,data);life.initialize();return result;
    }
    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new net.minecraft.world.entity.ai.goal.FloatGoal(this));
    }
    @Override protected void customServerAiStep(net.minecraft.server.level.ServerLevel level) {
        super.customServerAiStep(level);
        life.tick(level);
    }
    @Override public net.minecraft.world.InteractionResult mobInteract(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        if (!level().isClientSide && !isInComa()) {
            getLookControl().setLookAt(player,30,30);
            if (tickCount >= life.nextGreeting) {
                life.nextGreeting = tickCount + 60;
                life.say("talkingtoplayer" + (1+random.nextInt(3)));
            }
        }
        return net.minecraft.world.InteractionResult.SUCCESS;
    }
    @Override protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return isInComa() || isDrinking() ? null : AltSounds.get("ambient"+(1+random.nextInt(4)));
    }
    @Override protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) { return AltSounds.get("hurt"+(1+random.nextInt(3))); }
    @Override protected net.minecraft.sounds.SoundEvent getDeathSound() { return AltSounds.get("death"+(1+random.nextInt(2))); }
    @Override protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel level, net.minecraft.world.damagesource.DamageSource source, boolean hit) {
        // Neither the pocket, escrow nor equipped/display items become death loot.
        life.discardOnDeath();
        for (var slot : net.minecraft.world.entity.EquipmentSlot.values())
            setItemSlot(slot, net.minecraft.world.item.ItemStack.EMPTY);
    }

    @Override public boolean hurtServer(net.minecraft.server.level.ServerLevel level,
        net.minecraft.world.damagesource.DamageSource source, float amount) {
        boolean accepted=super.hurtServer(level,source,amount);
        if(accepted && isAlive() && source.getEntity() instanceof net.minecraft.server.level.ServerPlayer player)
            life.onPlayerHit(player);
        return accepted;
    }

    /** Id варианта скина; синхронизируется на клиент средствами SynchedEntityData. */
    private static final EntityDataAccessor<Integer> DATA_VARIANT =
        SynchedEntityData.defineId(AltVillagerEntity.class, EntityDataSerializers.INT);

    public AltVillagerEntity(EntityType<? extends AltVillagerEntity> type, Level level) {
        super(type, level);
        // Рулетка скинов 70/15/11/4 — выполняется на любом пути создания сущности.
        this.setVariant(AltVariant.weightedPick(this.getRandom()));
        setPersistenceRequired();
        setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, AltVariant.ALT.id());
        builder.define(DRINKING, false); builder.define(COMA, false);
    }

    public AltVariant getVariant() {
        return AltVariant.byId(this.entityData.get(DATA_VARIANT));
    }

    public void setVariant(AltVariant variant) {
        this.entityData.set(DATA_VARIANT, variant.id());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("AltVariant", this.getVariant().name());
        tag.put("AltLife", life.save());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        life.load(tag.getCompound("AltLife"));
        // Сущности до 0.3.36 без тега получают новую рулетку.
        this.setVariant(AltVariant.byName(tag.getString("AltVariant"),
            AltVariant.weightedPick(this.getRandom())));
    }

    /** Как у вилладжера: не деспавнится, оказавшись далеко от игрока. */
    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
}
