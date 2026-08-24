/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraftforge.event.entity.ProjectileImpactEvent$Arrow
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.Main;
import com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay;
import com.trolmastercard.sexmod.client.gui.ScreenWipeTransitionOverlay;
import com.trolmastercard.sexmod.custommodel.StaticCustomModelData;
import com.trolmastercard.sexmod.entity.CustomModelEntity;
import com.trolmastercard.sexmod.entity.GalathEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.entity.ai.AvoidPlayerAI;
import com.trolmastercard.sexmod.entity.ai.CombatTargetValidator;
import com.trolmastercard.sexmod.entity.galath.GalathOwnershipData;
import com.trolmastercard.sexmod.entity.galath.GalathSpawnListData;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.model.geo.ManglelieGeoModel;
import com.trolmastercard.sexmod.render.ManglelieNpcRenderer;
import com.trolmastercard.sexmod.render.util.CumTrail;
import com.trolmastercard.sexmod.render.util.CumTrailRenderer;
import com.trolmastercard.sexmod.render.util.RenderPositionUtil;
import com.trolmastercard.sexmod.util.AngleUtil;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.MiscUtil;
import com.trolmastercard.sexmod.util.VectorUtil;
import com.trolmastercard.sexmod.util.WorldUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;

public class ManglelieEntity
extends GirlEntity {
    public static final String NBT_KEY_MOMMY = "sexmod:mommy";
    public static final float TARGET_TIMEOUT_TICKS = 60.0f;
    public static final float ARROW_SPEED = 4.0f;
    public static final float ARROW_SPAWN_Y_OFFSET = 3.5f;
    public static final float ARROW_WINDUP_TICKS = 28.0f;
    public static final float SEARCH_RADIUS = 15.0f;
    public static final float MAX_TARGET_DISTANCE = 15.0f;
    public static final float RUN_TO_MOMMY_SPEED = 0.65f;
    public static final float MOMMY_HUG_DISTANCE = 3.65f;
    public static final float NEARBY_PLAYER_RANGE = 6.0f;
    public static final float MAX_HEAD_TURN_ANGLE = 80.0f;
    public static final float MIN_SPAWN_DISTANCE = 700.0f;
    public static final DataParameter<String> MOMMY_UUID = EntityDataManager.createKey(ManglelieEntity.class, DataSerializers.STRING).getSerializer().createKey(111);
    public static final DataParameter<Boolean> RIDING_MOMMY = EntityDataManager.createKey(ManglelieEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(112);
    public static final DataParameter<Integer> COMBAT_TARGET_ID = EntityDataManager.createKey(ManglelieEntity.class, DataSerializers.VARINT).getSerializer().createKey(113);
    public static final DataParameter<String> COMBAT_TARGET_TIME = EntityDataManager.createKey(ManglelieEntity.class, DataSerializers.STRING).getSerializer().createKey(114);
    public static final DataParameter<Boolean> FLEEING = EntityDataManager.createKey(ManglelieEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(115);
    private UUID pendingMommyUuid = null;
    public boolean armsIdle = true;
    public Vec3d aimTargetPos = Vec3d.ZERO;
    public float armPoseTransition = 0.0f;
    boolean isWild = true;
    boolean despawned = false;
    boolean hasShotAtTarget = false;
    public float headYawTarget = 0.0f;
    public float headPitchTarget = 0.0f;
    public float headYaw = 0.0f;
    public float headPitch = 0.0f;
    boolean pendingRemoval = false;
    boolean customModelApplied = false;
    boolean threesomeActive = false;
    boolean hardAnimPlayed = false;
    boolean resumingSlowThreesome = false;
    public int cockStage = 2;

    public ManglelieEntity(World world) {
        super(world);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.syncedData.register(MOMMY_UUID, "");
        this.syncedData.register(RIDING_MOMMY, false);
        this.syncedData.register(COMBAT_TARGET_ID, -1);
        this.syncedData.register(COMBAT_TARGET_TIME, "");
        this.syncedData.register(FLEEING, false);
    }

    @Override
    public String getCharacterName() {
        return "Manglelie";
    }

    @Override
    protected void initEntityAI() {
        super.initEntityAI();
        this.tasks.addTask(1, new AvoidPlayerAI(this, 20.0f, 1.0, 1.2));
    }

    @Override
    public float getNameplateOffset() {
        return 0.0f;
    }

    public void setRidingMommy(boolean bl) {
        this.syncedData.set(RIDING_MOMMY, bl);
    }

    public boolean isRidingMommy() {
        return this.syncedData.get(RIDING_MOMMY);
    }

    @Nullable
    public UUID getMommyUuid() {
        String string = this.syncedData.get(MOMMY_UUID);
         if ("".equals(string)) {
             return null;
         }

        try {
            return UUID.fromString(string);
        }
        catch (Exception exception) {
            exception.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean shouldRenderNameTag() {
        boolean bl;
         bl = !this.isRidingMommy();

        return bl;
    }

    @Nullable
    public GalathEntity getMommy(boolean bl) {
        GirlEntity girlEntity;
        UUID uUID = this.getMommyUuid();
         if (uUID == null) {
             return null;
         }

         girlEntity = bl ? GirlEntity.getGirlByUuidServer(uUID) : GirlEntity.getGirlByUuidClient(uUID);

        GirlEntity girlEntity2 = girlEntity;
         if (!(girlEntity2 instanceof GalathEntity)) {
             return null;
         }

        return (GalathEntity)girlEntity2;
    }

    public void setMommyUuid(UUID uUID) {
         if (uUID == null) {
             this.syncedData.set(MOMMY_UUID, "");
             return;
         }

        this.syncedData.set(MOMMY_UUID, uUID.toString());
    }

    @Override
    public Float getSyncedYaw() {
        float f = super.getSyncedYaw().floatValue();
        if (ManglelieGeoModel.isThreesomeAction(this)) {
            f += 180.0f;
        }
        return Float.valueOf(f);
    }

    public void markDespawned() {
        this.despawned = true;
    }

    @Override
    public void updateAITasks() {
         if (this.pendingRemoval) {
             this.world.removeEntity(this);
             return;
         }

        this.applyCustomModel();
        this.updateMommyRiding();
        super.updateAITasks();
        this.attachToPendingMommy();
        this.seekNearbyMommy();
        this.validateCombatTarget();
        this.expireCombatTarget();
        this.acquireCombatTarget();
        this.updatePhysicsFlags();
        this.shootArrowAtTarget();
        this.removeIfDisowned();
        this.despawnIfNoMommy();
    }

    void despawnIfNoMommy() {
         if (this.getMommyUuid() != null) {
             this.isWild = false;
         }

         if (this.isWild) {
             return;
         }

         if (this.getMommy(true) == null) {
             System.out.println("removed non-wild mang for lack of mommy");
             this.world.removeEntity(this);
         }

    }

    void removeIfDisowned() {
        GalathEntity galathEntity = this.getMommy(true);
         if (galathEntity == null) {
             return;
         }

         if (galathEntity.getMangUuid() == null) {
             return;
         }

         if (this.getGirlUuid().equals(galathEntity.getMangUuid())) {
             return;
         }

        System.out.println("removed non-wild mang cuz her mommy disowned her and got another mang");
        this.world.removeEntity(this);
    }

    public static GalathEntity getMommyOf(GirlEntity girlEntity, boolean bl) {
         if (!(girlEntity instanceof ManglelieEntity)) {
             return null;
         }

        return ((ManglelieEntity)girlEntity).getMommy(bl);
    }

    public long getCombatTargetTime() {
        String string = this.syncedData.get(COMBAT_TARGET_TIME);
         if ("".equals(string)) {
             return -1L;
         }

        try {
            return Long.parseLong(string);
        }
        catch (Exception exception) {
            return -1L;
        }
    }

    public void setCombatTargetTime(long l) {
        this.syncedData.set(COMBAT_TARGET_TIME, Long.toString(l));
        this.hasShotAtTarget = false;
    }

    void shootArrowAtTarget() {
        long l = this.getCombatTargetTime();
         if (l == -1L) {
             return;
         }

        long l2 = this.world.getTotalWorldTime();
         if ((float)l2 < 28.0f + (float)l) {
             return;
         }

         if (this.hasShotAtTarget) {
             return;
         }

        Entity entity = this.getCombatTarget();
         if (entity == null) {
             return;
         }

        GalathEntity galathEntity = this.getMommy(true);
         if (galathEntity == null) {
             return;
         }

        EntityTippedArrow entityTippedArrow = new EntityTippedArrow(this.world, this);
        Vec3d vec3d = galathEntity.getPositionVector().add(0.0, 3.5, 0.0);
        entityTippedArrow.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
        Vec3d vec3d2 = entity.getPositionVector();
        Vec3d vec3d3 = vec3d2.subtract(vec3d).normalize();
        entityTippedArrow.motionX = vec3d3.x * 4.0;
        entityTippedArrow.motionY = vec3d3.y * 4.0;
        entityTippedArrow.motionZ = vec3d3.z * 4.0;
        GirlEntity.playSoundForPlayersAround(galathEntity, SoundEvents.ENTITY_ARROW_SHOOT, true);
        this.world.spawnEntity(entityTippedArrow);
        this.hasShotAtTarget = true;
    }

    @Override
    public void addPotionEffect(PotionEffect potionEffect) {
    }

    void updatePhysicsFlags() {
        boolean bl;
         bl = this.getMommyUuid() != null;

        boolean flag = bl;
        this.setNoGravity(flag);
        this.noClip = flag;
    }

    @Override
    public boolean canBeCollidedWith() {
        boolean bl;
         bl = this.getMommyUuid() == null;

        return bl;
    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public Vec3d getCustomModelRenderPosition(Minecraft minecraft, CustomModelEntity customModelEntity, EntityLivingBase entityLivingBase, float f) {
         if (this.isRegistered()) {
             return super.getCustomModelRenderPosition(minecraft, customModelEntity, entityLivingBase, f);
         }

         if (!this.isRidingMommy()) {
             return super.getCustomModelRenderPosition(minecraft, customModelEntity, entityLivingBase, f);
         }

        GalathEntity galathEntity = this.getMommy(false);
         if (galathEntity == null) {
             return super.getCustomModelRenderPosition(minecraft, customModelEntity, entityLivingBase, f);
         }

        ManglelieNpcRenderer.copyGalathHeadYaw(galathEntity, f, customModelEntity);
        return ManglelieNpcRenderer.getMangPosRenderOffset(galathEntity, f);
    }

    public float getArrowWindupProgress(float f) {
        long l = this.getCombatTargetTime();
         if (l == -1L) {
             return 0.0f;
         }

        long l2 = this.world.getTotalWorldTime();
        float f2 = l2 - l;
        return (f2 + f) / 28.0f;
    }

    @Nullable
    public Entity getCombatTarget() {
        int n = this.syncedData.get(COMBAT_TARGET_ID);
         if (n == -1) {
             return null;
         }

        return this.world.getEntityByID(n);
    }

    void setCombatTargetId(int n) {
        long l;
        ManglelieEntity manglelieEntity;
         this.syncedData.set(COMBAT_TARGET_ID, n);
         manglelieEntity = this;
         l = n == -1 ? -1L : this.world.getTotalWorldTime();

        manglelieEntity.setCombatTargetTime(l);
    }

    void validateCombatTarget() {
        Entity entity = this.getCombatTarget();
         if (entity == null) {
             return;
         }

        GalathEntity galathEntity = this.getMommy(true);
         if (galathEntity == null) {
             this.setCombatTargetId(-1);
             return;
         }

         if (!this.isRidingMommy()) {
             this.setCombatTargetId(-1);
             return;
         }

         if (ManglelieEntity.isInvalidCombatTarget(entity, galathEntity)) {
             this.setCombatTargetId(-1);
         }

    }

    public static boolean isInvalidCombatTarget(Entity entity, GalathEntity galathEntity) {
        float f;
         if (entity.isDead) {
             return true;
         }

         if (entity.dimension != galathEntity.dimension) {
             return true;
         }

         if (!CombatTargetValidator.isAllowedCombatTarget(entity)) {
             return true;
         }

         if (!CombatTargetValidator.hasLineOfSight(galathEntity.world, galathEntity.getTargetPosition().add(0.0, galathEntity.getEyeHeight(), 0.0), entity)) {
             return true;
         }

        Vec3d vec3d = entity.getPositionVector().subtract(galathEntity.getPositionVector());
         if (vec3d.x * vec3d.x + vec3d.z * vec3d.z > 225.0) {
             return true;
         }

        Float float2 = GalathEntity.getSwordSlashFactor(galathEntity, 0.0f);
         f = float2 == null ? galathEntity.rotationYawHead : float2.floatValue();

        float f2 = f;
        Vec3d vec3d2 = VectorUtil.rotateYaw(vec3d, f2);
         if (vec3d2.z < 0.0) {
             return true;
         }

        return false;
    }

    void acquireCombatTarget() {
         if (this.getCombatTarget() != null) {
             return;
         }

         if (!this.isRidingMommy()) {
             return;
         }

        GalathEntity galathEntity = this.getMommy(true);
         if (galathEntity == null) {
             return;
         }

         if (galathEntity.getPartnerUuid() != null) {
             return;
         }

         if (galathEntity.getCurrentAction() == SexAction.MASTERBATE) {
             return;
         }

        BlockPos blockPos = galathEntity.getPosition();
        BlockPos blockPos2 = new BlockPos(15.0, 15.0, 15.0);
        List<EntityMob> list = this.world.getEntitiesWithinAABB(EntityMob.class, new AxisAlignedBB(blockPos.add(blockPos2), blockPos.subtract(blockPos2)));
        for (EntityMob entityMob : list) {
             if (ManglelieEntity.isInvalidCombatTarget(entityMob, galathEntity)) {
                 continue;
             }

            this.setCombatTargetId(entityMob.getEntityId());
            return;
        }
    }

    void expireCombatTarget() {
        Entity entity = this.getCombatTarget();
         if (entity == null) {
             return;
         }

        GalathEntity galathEntity = this.getMommy(true);
         if (galathEntity == null) {
             return;
         }

        long l = this.getCombatTargetTime();
         if (l == -1L) {
             return;
         }

        long l2 = this.world.getTotalWorldTime();
        long l3 = l2 - this.getCombatTargetTime();
         if ((float)l3 < 60.0f) {
             return;
         }

        this.hasShotAtTarget = false;
        this.setCombatTargetId(-1);
    }

    void attachToPendingMommy() {
         if (this.pendingMommyUuid == null) {
             return;
         }

        GirlEntity girlEntity = GirlEntity.getGirlByUuidServer(this.pendingMommyUuid);
         if (!(girlEntity instanceof GalathEntity)) {
             return;
         }

        GalathEntity galathEntity = (GalathEntity)girlEntity;
         this.setMommyUuid(this.pendingMommyUuid);
         galathEntity.setMangUuid(this.getGirlUuid());
         this.setRidingMommy(true);
         this.setCurrentAction(SexAction.RIDE_MOMMY_HEAD);
         this.pendingMommyUuid = null;
         if (galathEntity.getCurrentAction() == SexAction.HUG_MANG) {
             galathEntity.setShouldBeAtTargetPos(false);
             galathEntity.setCurrentAction(null);
         }

    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        SexAction currentAction = this.getCurrentAction();
        if (currentAction == SexAction.THREESOME_CUM && SexAction.isAnyOf(sexAction, SexAction.THREESOME_FAST, SexAction.THREESOME_SLOW)) {
            return;
        }

        if (!this.world.isRemote && sexAction == SexAction.THREESOME_CUM) {
            GalathOwnershipData.setLastCumDosageTime(this.getPartnerUuid(), this.world.getTotalWorldTime());
        }

        super.setCurrentAction(sexAction);
    }

    void updateMommyRiding() {
        if (!this.isRidingMommy() || SexAction.isGirlDoingAny(this, SexAction.THREESOME_SLOW, SexAction.THREESOME_CUM, SexAction.THREESOME_FAST)) {
            return;
        }

        GalathEntity galathEntity = this.getMommy(true);
        if (galathEntity == null) {
            return;
        }

        if (galathEntity.isDead || !this.getGirlUuid().equals(galathEntity.getMangUuid())) {
            Main.LOGGER.warn("A dead mommy has been saved onto a mang. Deleting her and creating a new one");
            this.world.removeEntity(this);
            return;
        }

        this.setSyncedYaw(0.0f);
        this.setTargetPosition(galathEntity.getPositionVector());
        this.setShouldBeAtTargetPos(true);
    }

    @Override
    public void setSyncedYaw(float f) {
        super.setSyncedYaw(f);
    }

    @Override
    public Vec3d adjustRenderPosition(Vec3d vec3d, float f) {
         if (!this.isRidingMommy()) {
             return vec3d;
         }

         if (ManglelieGeoModel.isThreesomeAction(this)) {
             return vec3d;
         }

        GalathEntity galathEntity = this.getMommy(false);
         if (galathEntity == null) {
             return vec3d;
         }

        return ManglelieNpcRenderer.getMangPosRenderOffset(galathEntity, f);
    }

    void seekNearbyMommy() {
        if (this.isRidingMommy()) {
            return;
        }

        if (this.getMommyUuid() != null) {
            return;
        }

        BlockPos blockPos = this.getPosition();
        BlockPos blockPos2 = blockPos.add(-15.0, -15.0, -15.0);
        BlockPos blockPos3 = blockPos.add(15.0, 15.0, 15.0);
        AxisAlignedBB axisAlignedBB = new AxisAlignedBB(blockPos2, blockPos3);
        List<GalathEntity> list = this.world.getEntitiesWithinAABB(GalathEntity.class, axisAlignedBB);
        Entity entity = null;
        for (GalathEntity object2 : list) {
            if (object2.isDead) {
                continue;
            }

            if (object2.getManglelie(true) != null) {
                continue;
            }

            if (!object2.onGround) {
                continue;
            }

            entity = object2;
            break;
        }

        if (entity == null) {
            if (this.getCurrentAction() == SexAction.RUN) {
                this.setCurrentAction(null);
                this.getNavigator().clearPath();
            }

            return;
        }

        if (this.getCurrentAction() == SexAction.RIDE_MOMMY_HEAD) {
            return;
        }

        this.setCurrentAction(SexAction.RUN);
        Vec3d vec3d = this.getPositionVector();
        Vec3d vec3d2 = entity.getPositionVector();
        Vec3d vec3d3 = vec3d2.subtract(vec3d);
        float f = (float)AngleUtil.toDegrees(Math.atan2(vec3d3.z, vec3d3.x)) - 90.0f;
        this.setSyncedYaw(f);
        this.pathNavigator = this.getNavigator();
        this.pathNavigator.clearPath();
        this.pathNavigator.tryMoveToEntityLiving(entity, 0.65f);
    }

    public boolean isEntityInFrontOfMommy(Entity entity, float f) {
        boolean bl;
        ManglelieEntity manglelieEntity;
         manglelieEntity = this;
         bl = f == 1.0f;

        GalathEntity galathEntity = manglelieEntity.getMommy(bl);
         if (galathEntity == null) {
             return false;
         }

        Vec3d vec3d = RenderPositionUtil.getInterpolatedPosition(this, f);
        return this.isInFrontOfMommyHead(RenderPositionUtil.getInterpolatedPosition(entity, f).subtract(vec3d), galathEntity, f);
    }

    public boolean isPositionInFrontOfMommy(Vec3d vec3d, float f) {
        boolean bl;
        ManglelieEntity manglelieEntity;
         manglelieEntity = this;
         bl = f == 1.0f;

        GalathEntity galathEntity = manglelieEntity.getMommy(bl);
         if (galathEntity == null) {
             return false;
         }

        Vec3d vec3d2 = RenderPositionUtil.getInterpolatedPosition(this, f);
        return this.isInFrontOfMommyHead(vec3d.subtract(vec3d2), galathEntity, f);
    }

    boolean isInFrontOfMommyHead(Vec3d vec3d, GalathEntity galathEntity, float f) {
        boolean bl;
        Vec3d vec3d2 = VectorUtil.rotateYaw(vec3d, MathUtil.lerpAngleDegrees(galathEntity.prevRotationYawHead, galathEntity.rotationYawHead, f));
         bl = vec3d2.x > 0.35;

        return bl;
    }

    @Override
    public void onUpdate() {
         super.onUpdate();
         if (this.world.isRemote) {
             this.updateHeadTracking();
         }

    }

    @SideOnly(value=Side.CLIENT)
    void updateHeadTracking() {
        float f;
        float f2;
         if ((float)Minecraft.getMinecraft().player.ticksExisted % 7.0f != 0.0f) {
             return;
         }

         if (!ManglelieNpcRenderer.isRidingGalath(this)) {
             return;
         }

        GalathEntity galathEntity = this.getMommy(false);
         if (galathEntity == null) {
             return;
         }

        Entity entity = this.getLookTarget();
         if (entity == null) {
             this.headYawTarget = 0.0f;
             this.headPitchTarget = 0.0f;
             return;
         }

        Vec3d vec3d = entity.getPositionVector().add(0.0, entity.getEyeHeight(), 0.0);
        Vec3d vec3d2 = galathEntity.getPositionVector().add(galathEntity.getBonePosition("mangPos")).add(this.getBonePosition("head"));
        Vec3d vec3d3 = vec3d2.subtract(vec3d);
        float f3 = (float)(AngleUtil.toDegrees(Math.atan2(vec3d3.z, vec3d3.x)) + 90.0);
        Float float2 = GalathEntity.getSwordSlashFactor(galathEntity, 0.0f);
        f3 -= galathEntity.rotationYawHead;
        if (float2 != null) {
            f3 -= float2.floatValue();
        }
         f2 = Math.abs(WorldUtil.angleDifference(0.0f, f3)) < 80.0f ? -AngleUtil.toRadians(f3) : 0.0f;

         this.headYawTarget = f2;
         f = this.headYawTarget == 0.0f ? 0.0f : (float)MiscUtil.clamp(-vec3d3.y / 2.0, -0.75, 0.75);

        this.headPitchTarget = f;
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float f) {
         if (damageSource == DamageSource.OUT_OF_WORLD) {
             return super.attackEntityFrom(damageSource, f);
         }

        GalathEntity galathEntity = this.getMommy(true);
         if (galathEntity == null) {
             return super.attackEntityFrom(damageSource, f);
         }

        galathEntity.attackEntityFrom(damageSource, f);
        return false;
    }

    @Nullable
    Entity getLookTarget() {
        Entity entity = this.getCombatTarget();
         if (entity != null) {
             return entity;
         }

        for (EntityPlayer entityPlayer : this.world.playerEntities) {
            float f = entityPlayer.getDistance(this);
             if (f > 6.0f) {
                 continue;
             }

             if (entity != null && !(entity.getDistance(this) > f)) continue;

            entity = entityPlayer;
        }
        return entity;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        String string;
        String string2;
        NBTTagCompound nBTTagCompound2;
        super.writeEntityToNBT(nBTTagCompound);
        UUID uUID = this.getMommyUuid();
         nBTTagCompound2 = nBTTagCompound;
         string2 = NBT_KEY_MOMMY;
         string = uUID == null ? "" : uUID.toString();

         nBTTagCompound2.setString(string2, string);
         nBTTagCompound.setBoolean("sexmod:iswild", this.isWild);
         if (this.despawned) {
             nBTTagCompound.setBoolean("sexmod:despawned", true);
         }

    }

    @Override
    public void readFromNBT(NBTTagCompound nBTTagCompound) {
        super.readFromNBT(nBTTagCompound);
        String string = nBTTagCompound.getString(NBT_KEY_MOMMY);
         if (!"".equals(string)) {
             this.pendingMommyUuid = UUID.fromString(string);
         }

         if (nBTTagCompound.getBoolean("sexmod:despawned")) {
             this.pendingRemoval = true;
         }

        this.isWild = nBTTagCompound.getBoolean("sexmod:iswild");
    }

    @Override
    protected boolean shouldPersistCustomModel() {
        return false;
    }

    @Override
    public void setCustomModel(String string) {
        super.setCustomModel(string);
        StaticCustomModelData.saveModelCode(this);
    }

    void applyCustomModel() {
         if (this.customModelApplied) {
             return;
         }

        this.setCustomModel(StaticCustomModelData.getModelCode(this));
        this.customModelApplied = true;
    }

    @Override
    @Nullable
    protected SexAction getAlternateAction(SexAction sexAction) {
        return null;
    }

    @Override
    protected SexAction getOrgasmAction(SexAction sexAction) {
         if (SexAction.isAnyOf(sexAction, SexAction.THREESOME_FAST, SexAction.THREESOME_SLOW)) {
             this.threesomeActive = true;
         }

        return null;
    }

    @Override
    public void resetAiTasks() {
         if (this.isRidingMommy()) {
             this.setCurrentAction(SexAction.RIDE_MOMMY_HEAD);
             this.setSyncedYaw(0.0f);
             this.syncedData.setDirty(SYNCED_YAW);
         }

    }

    @Override
    public boolean getCanSpawnHere() {
         if (!super.getCanSpawnHere()) {
             return false;
         }

        BlockPos blockPos = this.getPosition();
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>();
        arrayList.addAll(GalathSpawnListData.galathSpawnPositions);
        arrayList.addAll(GalathSpawnListData.manglelieSpawnPositions);
        for (BlockPos blockPos2 : arrayList) {
             if (!(Math.sqrt(blockPos.distanceSq(blockPos2)) < 700.0)) continue;
             return false;

        }
        GalathSpawnListData.addSpawnPosition(blockPos, GalathSpawnListData.manglelieSpawnPositions);
        return true;
    }

    @Override
    protected boolean handleCustomAnimation(SexAction sexAction, String string, boolean bl, AnimationEvent animationEvent) {
        if (sexAction == SexAction.THREESOME_CUM) {
            this.threesomeActive = false;
            this.hardAnimPlayed = false;
            this.resumingSlowThreesome = false;
            this.cockStage = 2;
            this.endInteraction();
            GalathEntity galathEntity = this.getMommy(false);
            if (galathEntity != null) {
                galathEntity.endInteraction();
                CumTrailRenderer.removeTrailsFor(galathEntity);
            }

            CumTrailRenderer.removeTrailsFor(this);
            return true;
        }

        if (this.threesomeActive && sexAction == SexAction.THREESOME_FAST) {
            this.setCurrentAction(SexAction.THREESOME_CUM);
            this.playAnimation("animation.shared.double_holding_cum", true, animationEvent, true);
            GalathEntity galathEntity = this.getMommy(false);
            if (galathEntity != null) {
                galathEntity.setCurrentAction(SexAction.MASTERBATE_SITTING_CUM);
            }

            return true;
        }

        if ((this.threesomeActive || bl) && sexAction == SexAction.THREESOME_SLOW) {
            this.hardAnimPlayed = false;
            this.setCurrentAction(SexAction.THREESOME_FAST);
            this.playAnimation("animation.shared.double_holding_soft", true, animationEvent, true);
            GalathEntity galathEntity = this.getMommy(false);
            if (galathEntity != null) {
                galathEntity.startMasturbateSitting();
            }

            return true;
        }

        if (this.threesomeActive) {
            return false;
        }

        if (bl && !this.hardAnimPlayed && sexAction == SexAction.THREESOME_FAST) {
            this.hardAnimPlayed = true;
            this.playAnimation("animation.shared.double_holding_hard", true, animationEvent, true);
            return true;
        }

        if (!bl && sexAction == SexAction.THREESOME_FAST) {
            this.resumingSlowThreesome = true;
            this.setCurrentAction(SexAction.THREESOME_SLOW);
            this.playAnimation("animation.shared.double_holding_back", true, animationEvent, true);
            GalathEntity galathEntity = this.getMommy(false);
            if (galathEntity != null) {
                galathEntity.startPussyLicking();
            }

            return true;
        }

        if (this.resumingSlowThreesome && sexAction == SexAction.THREESOME_SLOW) {
            this.resumingSlowThreesome = false;
            this.playAnimation("animation.shared.double_holding_slow", true, animationEvent, true);
            return true;
        }

        return false;
    }

    @Override
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        AnimationController animationController = animationEvent.getController();
        if (this.eyesController == animationController) {
            if (this.getCombatTarget() == null) {
                return PlayState.STOP;
            }
            this.playAnimation("animation.manglelie.angry_face", true, animationEvent);
            return PlayState.CONTINUE;
        }
        if (this.movementController == animationController) {
            if (this.getCurrentAction() != SexAction.NULL || this.isRidingMommy()) {
                return PlayState.STOP;
            }
            if (Math.abs(this.prevPosX - this.posX) + Math.abs(this.prevPosZ - this.posZ) > 0.0) {
                if (this.syncedData.get(FLEEING)) {
                    this.playAnimation("animation.manglelie.scared_run", true, animationEvent);
                } else {
                    this.playAnimation("animation.manglelie.walk", true, animationEvent);
                }
                this.rotationYaw = this.rotationYawHead;
                return PlayState.CONTINUE;
            }
            this.playAnimation("animation.manglelie.idle", true, animationEvent);
            return PlayState.CONTINUE;
        }
        switch (this.getCurrentAction()) {
            case RUN: {
                this.playAnimation("animation.manglelie.running", true, animationEvent);
                break;
            }
            case RIDE_MOMMY_HEAD: {
                this.playAnimation("animation.manglelie.sit_on_galath", true, animationEvent);
                break;
            }
            case THREESOME_SLOW: {
                if (this.resumingSlowThreesome) {
                    this.playAnimation("animation.shared.double_holding_back", true, animationEvent);
                } else {
                    this.playAnimationVariant("animation.shared.double_holding_slow", 4, 0.33f, animationEvent);
                }
                break;
            }
            case THREESOME_FAST: {
                if (this.hardAnimPlayed) {
                    this.playAnimationVariant("animation.shared.double_holding_hard", 3, 0.33f, animationEvent);
                } else {
                    this.playAnimation("animation.shared.double_holding_soft", true, animationEvent);
                }
                break;
            }
            case THREESOME_CUM: {
                this.playAnimation("animation.shared.double_holding_cum", true, animationEvent);
                break;
            }
            default: {
                return PlayState.STOP;
            }
        }
        return PlayState.CONTINUE;
    }

    @Override
    public void registerControllers(AnimationData animationData) {
        animationData.addAnimationController(this.movementController);
        animationData.addAnimationController(this.eyesController);
        this.actionController.registerSoundListener(soundEvent -> {
            String sound = soundEvent.sound;
            switch (sound) {
                case "pound": {
                    this.playRandomSoundAt(ModSounds.MISC_POUNDING, new int[0]);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "cs0": {
                    this.cockStage = 0;
                    break;
                }
                case "cs1": {
                    this.cockStage = 1;
                    break;
                }
                case "cs2": {
                    this.cockStage = 2;
                    break;
                }
                case "sexui": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "doubleSemen0": {
                    this.playRandomSoundAt(ModSounds.MISC_INSERTS, 6.0f);
                    this.playRandomSoundAt(ModSounds.MISC_POUNDING, new int[0]);
                }
                case "doubleSemen": {
                    CumTrailRenderer.addTrail(new CumTrail(10, girl -> {
                        Vec3d vec3d = girl.getBoneWorldPosition("semenEmitter");
                        Vec3d vec3d2 = girl.getBoneWorldPosition("semenDir");
                        return vec3d.subtract(vec3d2).normalize();
                    }, girl -> girl.getBonePosition("semenEmitter").add(girl.getTargetPosition()), this, 0.3f, 0.3f));
                    break;
                }
                case "blackScreen": {
                    if (this.isLocalPlayerPartner()) {
                        ScreenWipeTransitionOverlay.start();
                    }
                    break;
                }
            }
        });
        animationData.addAnimationController(this.actionController);
    }



    public static class b {
        @SubscribeEvent
        public void onArrowImpact(ProjectileImpactEvent.Arrow arrow) {
            RayTraceResult rayTraceResult = arrow.getRayTraceResult();
            EntityArrow entityArrow = arrow.getArrow();
             if (!(entityArrow.shootingEntity instanceof ManglelieEntity)) {
                 return;
             }

             if (rayTraceResult.entityHit instanceof GirlEntity) {
                 arrow.setCanceled(true);
             }

        }

    }
}

