/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.fml.common.network.NetworkRegistry$TargetPoint
 *  net.minecraftforge.fml.common.network.simpleimpl.IMessage
 */
package com.trolmastercard.sexmod.entity.galath;

import com.trolmastercard.sexmod.ModConstants;
import com.trolmastercard.sexmod.entity.EnergyBallEntity;
import com.trolmastercard.sexmod.entity.GalathAttackDamageSource;
import com.trolmastercard.sexmod.entity.GalathEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.entity.galath.GalathActionCondition;
import com.trolmastercard.sexmod.entity.galath.GalathActionFinishedCheck;
import com.trolmastercard.sexmod.entity.galath.GalathActionStart;
import com.trolmastercard.sexmod.entity.galath.GalathActionStop;
import com.trolmastercard.sexmod.entity.galath.GalathActionUpdate;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.network.ResetAnimationControllerPacket;
import com.trolmastercard.sexmod.network.SetPlayerMovementPacket;
import com.trolmastercard.sexmod.network.SpawnEnergyBallParticlesPacket;
import com.trolmastercard.sexmod.util.AngleUtil;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.MiscUtil;
import com.trolmastercard.sexmod.util.Vec2D;
import com.trolmastercard.sexmod.util.VectorUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockLiquid;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityWitherSkeleton;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.play.server.SPacketEntity;
import net.minecraft.network.play.server.SPacketEntityVelocity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

public enum GalathAction {
    CHANGE_POSITION(galathEntity -> {
        World world = galathEntity.world;
        BlockPos blockPos = galathEntity.getPosition();
        BlockPos blockPos2 = galathEntity.getAttackTarget().getPosition();
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>();
        HashMap<BlockPos, Integer> hashMap = new HashMap<BlockPos, Integer>();
        int n = 0;
        boolean flag = !world.isAirBlock(blockPos.down());

        for (int i = -10; i < 10; ++i) {
            for (int j = -10; j < 10; ++j) {
                for (int i2 = -10; i2 < 10; ++i2) {
                    if (i == 0 && j == 0 && i2 == 0) {
                        continue;
                    }

                    BlockPos blockPos3 = blockPos2.add(new BlockPos(i, j, i2));
                    if (flag && blockPos.getY() >= blockPos3.getY()) {
                        continue;
                    }

                    if (!world.isAirBlock(blockPos3)) {
                        continue;
                    }

                    if (!world.isAirBlock(blockPos3.up())) {
                        continue;
                    }

                    if (!world.isAirBlock(blockPos3.up().up())) {
                        continue;
                    }

                    RayTraceResult rayTraceResult = world.rayTraceBlocks(new Vec3d(blockPos), new Vec3d(blockPos3), true, true, true);
                    if (rayTraceResult != null) {
                        continue;
                    }

                    int i9 = blockPos3.getY();
                    while (--i9 >= 0 && world.getBlockState(new BlockPos(blockPos3.getX(), i9, blockPos3.getZ())).getBlock() instanceof BlockAir) {
                    }

                    if (world.getBlockState(new BlockPos(blockPos3.getX(), i9, blockPos3.getZ())).getBlock() instanceof BlockLiquid) {
                        continue;
                    }

                    arrayList.add(blockPos3);
                    if (world.isAirBlock(blockPos3.down()) && world.isAirBlock(blockPos3.down().down())) {
                        continue;
                    }

                    if (!(blockPos2.getDistance(blockPos3.getX(), blockPos3.getY(), blockPos3.getZ()) < 5.0)) {
                        continue;
                    }

                    if (!(blockPos.getDistance(blockPos3.getX(), blockPos3.getY(), blockPos3.getZ()) < 3.0)) {
                        continue;
                    }

                    int i8 = 0;
                    for (int k = -1; k < 2; ++k) {
                        for (int i10 = -1; i10 < 2; ++i10) {
                            for (int i11 = -1; i11 < 4; ++i11) {
                                if (world.isAirBlock(blockPos3.add(k, i11, i10))) {
                                    ++i8;
                                }
                            }
                        }
                    }

                    if (i8 < 25) {
                        continue;
                    }

                    hashMap.put(blockPos3, i8);
                    if (i8 > n) {
                        n = i8;
                    }
                }
            }
        }

        if (!hashMap.isEmpty()) {
            ArrayList<Map.Entry> arrayList2 = new ArrayList<Map.Entry>(hashMap.entrySet());
            arrayList2.sort((entry, entry2) -> ((Integer)entry2.getValue()).compareTo((Integer)entry.getValue()));
            galathEntity.actionTargetPosition = new Vec3d((Vec3i)((Map.Entry)arrayList2.get(MiscUtil.weightedRandomInt(arrayList2.size() - 1))).getKey());
        } else {
             galathEntity.actionTargetPosition = arrayList.isEmpty() ? new Vec3d(blockPos2.add(MiscUtil.randomFloat(10.0f, true), MiscUtil.randomFloat(10.0f, false), MiscUtil.randomFloat(10.0f, true))) : new Vec3d((Vec3i)arrayList.get(ModConstants.RANDOM.nextInt(arrayList.size())));

        }
        galathEntity.flightStartPos = null;
        galathEntity.setActionPhaseTicks(0);
        galathEntity.setCurrentAction(SexAction.FLY);
        ModNetwork.network.sendToAllTracking((IMessage)new ResetAnimationControllerPacket(galathEntity.getGirlUuid()), (Entity)galathEntity);
    }, galathEntity -> {
        Vec3d vec3d = galathEntity.getPositionVector();
        Vec3d vec3d2 = galathEntity.actionTargetPosition;
         if (vec3d2 == null) {
             return;
         }

        galathEntity.flightStartPos = vec3d;
        int n = galathEntity.getActionPhaseTicks();
         galathEntity.setActionPhaseTicks(n + 1);
         if (n != 0) {
             return;
         }

        Vec3d vec3d3 = vec3d2.subtract(vec3d);
        Vec3d vec3d4 = vec3d3.normalize();
        galathEntity.motionX = vec3d4.x * (double)0.6f;
        galathEntity.motionZ = vec3d4.z * (double)0.6f;
        galathEntity.motionY = MiscUtil.clamp(vec3d3.y * (double)0.6f, (double)-0.6f, (double)0.6f);
    }, galathEntity -> {
        boolean bl;
         bl = galathEntity.getActionPhaseTicks() > 23;

        return bl;
    }, galathEntity -> {
        galathEntity.setVelocityVec(Vec3d.ZERO);
        galathEntity.setActionPhaseTicks(0);
        galathEntity.flightStartPos = null;
    }, false, galathEntity -> true, false),
    SUMMON_SKELETON(galathEntity -> {
        galathEntity.setCurrentAction(SexAction.SUMMON_SKELETON);
        galathEntity.attackActionTicks = 0;
        EntityDataManager entityDataManager = galathEntity.getDataManager();
        entityDataManager.set(GalathEntity.ENERGY_BALL_RIGHT_ACTIVE, true);
        entityDataManager.set(GalathEntity.ENERGY_BALL_LEFT_ACTIVE, true);
        entityDataManager.set(GalathEntity.MIRROR_SUMMON_ANIM, galathEntity.getRNG().nextBoolean());
        GirlEntity.playRandomSoundForPlayersAround(galathEntity, ModSounds.GIRLS_GALATH_STRONGCHARGE, true);
    }, galathEntity -> {
        galathEntity.setVelocityVec(Vec3d.ZERO);
        if ((float)galathEntity.attackActionTicks != 30.0f) {
            return;
        }

        GalathEntity.getSwordSlashFactor(galathEntity, 0.0f);
        Vec3d vec3d7 = galathEntity.getPositionVector();
        Vec3d vec3d6 = galathEntity.getAttackTarget().getPositionVector();
        Random random = galathEntity.getRNG();
        boolean bl = galathEntity.getDataManager().get(GalathEntity.MIRROR_SUMMON_ANIM);
        if (galathEntity.getDataManager().get(GalathEntity.ENERGY_BALL_RIGHT_ACTIVE).booleanValue()) {
            Vec3d vec3d9 = vec3d7;
            Vec3d vec3d8 = bl ? VectorUtil.rotate180Y(GalathEntity.RIGHT_ENERGY_BALL_OFFSET) : GalathEntity.RIGHT_ENERGY_BALL_OFFSET;
            Vec3d vec3d5 = vec3d9.add(VectorUtil.rotateYaw(vec3d8, 180.0f + galathEntity.renderYawOffset));
            Vec3d vec3d4 = vec3d6.subtract(vec3d5).normalize();
            vec3d4 = new Vec3d(vec3d4.x + random.nextDouble() * (double)0.3f, vec3d4.y + random.nextDouble() * (double)0.3f, vec3d4.z + random.nextDouble() * (double)0.3f);
            vec3d4 = vec3d4.normalize();
            Vec3d vec3d3 = new Vec3d(vec3d4.x * (double)0.4f, vec3d4.y * (double)0.4f, vec3d4.z * (double)0.4f);
            EnergyBallEntity energyBallEntity = new EnergyBallEntity(galathEntity.world, galathEntity, vec3d3);
            energyBallEntity.setPositionAndUpdate(vec3d5.x, vec3d5.y, vec3d5.z);
            galathEntity.world.spawnEntity(energyBallEntity);
        }

        if (galathEntity.getDataManager().get(GalathEntity.ENERGY_BALL_LEFT_ACTIVE).booleanValue()) {
            Vec3d vec3d2 = vec3d7;
            Vec3d vec3d = bl ? VectorUtil.rotate180Y(GalathEntity.LEFT_ENERGY_BALL_OFFSET) : GalathEntity.LEFT_ENERGY_BALL_OFFSET;
            Vec3d vec3d5 = vec3d2.add(VectorUtil.rotateYaw(vec3d, 180.0f + galathEntity.renderYawOffset));
            Vec3d vec3d4 = vec3d6.subtract(vec3d5).normalize();
            vec3d4 = new Vec3d(vec3d4.x + random.nextDouble() * (double)0.3f, vec3d4.y + random.nextDouble() * (double)0.3f, vec3d4.z + random.nextDouble() * (double)0.3f);
            vec3d4 = vec3d4.normalize();
            Vec3d vec3d3 = new Vec3d(vec3d4.x * (double)0.4f, vec3d4.y * (double)0.4f, vec3d4.z * (double)0.4f);
            EnergyBallEntity energyBallEntity = new EnergyBallEntity(galathEntity.world, galathEntity, vec3d3);
            energyBallEntity.setPositionAndUpdate(vec3d5.x, vec3d5.y, vec3d5.z);
            galathEntity.world.spawnEntity(energyBallEntity);
        }
    }, galathEntity -> {
        boolean bl;
         bl = galathEntity.attackActionTicks >= 45;

        return bl;
    }, galathEntity -> {
        galathEntity.attackActionTicks = 0;
    }, true, galathEntity -> {
        boolean bl;
         bl = galathEntity.summonedSkeletons.size() < 2;

        return bl;
    }, true),
    ATTACK_SWORD(galathEntity -> {
        galathEntity.setSwordAttackTicks(0);
        galathEntity.setCurrentAction(SexAction.ATTACK_SWORD);
        galathEntity.setVelocityVec(Vec3d.ZERO);
        Vec3d vec3d = galathEntity.getPositionVector();
        galathEntity.setSwordAttackStartPos(vec3d);
        Vec3d vec3d2 = galathEntity.getAttackTarget().getPositionVector();
        Vec2D vec2D = new Vec2D(vec3d2.x - vec3d.x, vec3d2.z - vec3d.z);
        double d = AngleUtil.toDegrees(Math.atan2(vec2D.y, vec2D.x)) - 90.0;
        galathEntity.setShouldBeAtTargetPos(true);
        galathEntity.setTargetPosition(vec3d);
        galathEntity.setSyncedYaw((float)d);
        GirlEntity.playRandomSoundForPlayersAround(galathEntity, ModSounds.GIRLS_GALATH_STRONGCHARGE, true);
    }, galathEntity -> {
        EntityLivingBase entityLivingBase = galathEntity.getAttackTarget();
        int n = galathEntity.getSwordAttackTicks() + 1;
        galathEntity.setSwordAttackTicks(n);
        if (MiscUtil.isInRange(n, 24.0, 32.0)) {
            Vec3d vec3d = entityLivingBase.getPositionVector().add(0.0, entityLivingBase.getEyeHeight(), 0.0);
            Vec2D vec2D = new Vec2D(vec3d.x - galathEntity.posX, vec3d.z - galathEntity.posZ);
            double d2 = AngleUtil.toDegrees(Math.atan2(vec2D.y, vec2D.x)) - 90.0;
            galathEntity.setSyncedYaw((float)d2);
            Vec3d vec3d2 = VectorUtil.rotateYaw(new Vec3d(0.0, 0.0, 3.0), (float)(d2 + 180.0));
            Vec3d vec3d3 = galathEntity.getSyncedPosition();
            Vec3d vec3d4 = vec3d.add(vec3d2);
            float f = (float)(n - 24) / 8.0f;
            Vec3d vec3d5 = MathUtil.lerp(vec3d3, vec3d4, (double)f);
            galathEntity.setTargetPosition(vec3d5);
            return;
        }
        if (MiscUtil.isInRange(n, 32.0, 54.0)) {
            Vec3d vec3d = VectorUtil.rotateYaw(new Vec3d(0.0, 0.0, 1.5), galathEntity.getSyncedYaw().floatValue() + 180.0f);
            Vec3d vec3d6 = entityLivingBase.getPositionVector().add(vec3d);
            galathEntity.setTargetPosition(vec3d6);
            GalathAttackDamageSource galathAttackDamageSource = new GalathAttackDamageSource(galathEntity);
             entityLivingBase.hurtTime = 0;
             entityLivingBase.hurtResistantTime = 0;
             if (n == 36) {
                 entityLivingBase.attackEntityFrom(galathAttackDamageSource, 5.0f);
             }

             if (n != 40) return;
             entityLivingBase.attackEntityFrom(galathAttackDamageSource, 5.0f);
             return;

        }
        if (n == 54) {
            galathEntity.setShouldBeAtTargetPos(false);
            galathEntity.setCurrentAction(SexAction.FLY);
            Vec3d vec3d = galathEntity.getSyncedPosition().subtract(galathEntity.getPositionVector()).normalize();
            galathEntity.motionX = vec3d.x * (double)0.6f;
            galathEntity.motionY = vec3d.y * (double)0.6f;
            galathEntity.motionZ = vec3d.z * (double)0.6f;
            galathEntity.setActionPhaseTicks(1);
            return;
        } else {
            galathEntity.setActionPhaseTicks(galathEntity.getActionPhaseTicks() + 1);
        }
    }, galathEntity -> {
        boolean bl;
         bl = galathEntity.getActionPhaseTicks() > 23;

        return bl;
    }, galathEntity -> {
        galathEntity.setActionPhaseTicks(0);
        galathEntity.setVelocityVec(Vec3d.ZERO);
        galathEntity.setSwordAttackTicks(-1);
        galathEntity.setShouldBeAtTargetPos(false);
    }, true, galathEntity -> true, false),
    RAPE(galathEntity -> {
        galathEntity.setCurrentAction(SexAction.RAPE_PREPARE);
        galathEntity.rapeChargeTimer = 0;
        galathEntity.rapeOrbitStartPos = null;
        galathEntity.actionTargetPosition = null;
        galathEntity.getDataManager().set(GalathEntity.RAPE_ORBIT_PROGRESS, Float.valueOf(0.0f));
    }, galathEntity -> {
        if (++galathEntity.rapeChargeTimer < 48) {
            return;
        }

        galathEntity.setCurrentAction(SexAction.RAPE_CHARGE);
        EntityLivingBase entityLivingBase = galathEntity.getAttackTarget();
        if (galathEntity.rapeOrbitStartPos == null) {
            galathEntity.actionTargetPosition = entityLivingBase.getPositionVector().add(0.0, entityLivingBase.getEyeHeight() / 2.0f, 0.0);
            galathEntity.rapeOrbitStartPos = galathEntity.getPositionVector();
            Vec3d dir = entityLivingBase.getPositionVector().subtract(galathEntity.getPositionVector()).normalize();
            galathEntity.setSyncedYaw((float)(AngleUtil.toDegrees(Math.atan2(dir.z, dir.x)) - 90.0));
        }

        Vec3d vec3d32 = galathEntity.getPositionVector();
        Vec3d vec3d5 = vec3d32.subtract(0.65f, 0.65f, 0.65f);
        Vec3d vec3d6 = vec3d32.add(0.65f, 0.65f, 0.65f);
        AxisAlignedBB axisAlignedBB = new AxisAlignedBB(vec3d5.x, vec3d5.y, vec3d5.z, vec3d6.x, vec3d6.y, vec3d6.z);
        List<EntityPlayer> list = galathEntity.world.getEntitiesWithinAABB(EntityPlayer.class, axisAlignedBB);
        for (EntityPlayer object2 : list) {
             if (object2.isDead) {
                 continue;
             }

             if (!object2.onGround) {
                 continue;
             }

             if (GirlEntity.getGirlByPartnerUuid(object2.getPersistentID(), true) != null) {
                 continue;
             }

            Vec3d vec3d4 = object2.getPositionVector();
            Vec3d vec3d3 = vec3d32.subtract(vec3d4);
            Vec3d bl2 = VectorUtil.rotateYaw(vec3d3, galathEntity.getSyncedYaw().floatValue());
            double d2 = Math.abs(bl2.x);
             if (d2 > (double)0.65f) {
                 continue;
             }

            for (EntityWitherSkeleton by : galathEntity.summonedSkeletons) {
                Vec3d d4 = by.getPositionVector();
                by.world.removeEntity(by);
                ModNetwork.network.sendToAllTracking((IMessage)new SpawnEnergyBallParticlesPacket(d4, true), new NetworkRegistry.TargetPoint(by.dimension, d4.x, d4.y, d4.z, 50.0));
            }
            galathEntity.summonedSkeletons.clear();
            EntityPlayerMP d32 = (EntityPlayerMP)object2;
            galathEntity.setTargetPosition(object2.getPositionVector());
            galathEntity.setPartnerUuid(object2.getPersistentID());
            galathEntity.setShouldBeAtTargetPos(true);
            galathEntity.setCurrentAction(SexAction.RAPE_INTRO);
            byte by = (byte)MathHelper.floor((galathEntity.getSyncedYaw().floatValue() + 180.0f) * 256.0f / 360.0f);
            ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(false), d32);
            d32.connection.sendPacket(new SPacketEntityVelocity(d32.getEntityId(), 0.0, 0.0, 0.0));
            d32.connection.sendPacket(new SPacketEntity.S16PacketEntityLook(d32.getEntityId(), by, (byte)-14, true));
            return;
        }

        Vec3d vec3d2 = galathEntity.rapeOrbitStartPos;
        Vec3d vec3d = galathEntity.actionTargetPosition;
        Vec3d vec3d4 = vec3d.subtract(vec3d2);
        Vec3d vec3d3 = vec3d.add(vec3d4);
        vec3d3 = new Vec3d(vec3d3.x, vec3d2.y, vec3d3.z);
        boolean bl = vec3d32.distanceTo(new Vec3d(vec3d2.x, vec3d32.y, vec3d2.z)) > vec3d32.distanceTo(new Vec3d(vec3d3.x, vec3d32.y, vec3d3.z));

        double d2;
        double d3;
        if (bl) {
            d2 = VectorUtil.fractionBetweenX(vec3d, vec3d3, vec3d32);
            d3 = vec3d.distanceTo(vec3d3);
        } else {
            d2 = VectorUtil.fractionBetweenX(vec3d2, vec3d, vec3d32);
            d3 = vec3d2.distanceTo(vec3d);
        }

        double d4 = d3 / (double)0.05f;
        double d5 = 1.0 / d4 * 20.0;
        d2 += d5;
        if (!bl && d2 < (double)0.9f) {
            galathEntity.actionTargetPosition = entityLivingBase.getPositionVector().add(0.0, entityLivingBase.getEyeHeight() / 2.0f, 0.0);
        }

        vec3d32 = bl ? new Vec3d(MathUtil.lerp(vec3d.x, vec3d3.x, Math.min(1.0, d2)), MathUtil.lerp(vec3d.y, vec3d3.y, Math.min(1.0, MathUtil.easeInCubic(d2))), MathUtil.lerp(vec3d.z, vec3d3.z, Math.min(1.0, d2))) : new Vec3d(MathUtil.lerp(vec3d2.x, vec3d.x, d2), MathUtil.lerp(vec3d2.y, vec3d.y, MathUtil.easeOutCubic(d2)), MathUtil.lerp(vec3d2.z, vec3d.z, d2));
        galathEntity.setPosition(vec3d32.x, vec3d32.y, vec3d32.z);
        if (bl) {
            galathEntity.getDataManager().set(GalathEntity.RAPE_ORBIT_PROGRESS, Float.valueOf((float)d2));
        }

    }, galathEntity -> {
        boolean bl;
         if (galathEntity.getCurrentAction() == SexAction.RAPE_INTRO) {
             return true;
         }

        Vec3d vec3d = galathEntity.rapeOrbitStartPos;
        Vec3d vec3d2 = galathEntity.actionTargetPosition;
         if (vec3d == null) {
             return false;
         }

        Vec3d vec3d3 = vec3d2.subtract(vec3d);
        Vec3d vec3d4 = vec3d2.add(vec3d3);
        vec3d4 = new Vec3d(vec3d4.x, vec3d.y, vec3d4.z);
         bl = galathEntity.getDistance(vec3d4.x, vec3d4.y, vec3d4.z) < (double)0.1f;

        return bl;
    }, galathEntity -> {
        galathEntity.actionTargetPosition = null;
        galathEntity.rapeOrbitStartPos = null;
        galathEntity.rapeChargeTimer = 0;
        galathEntity.getDataManager().set(GalathEntity.RAPE_ORBIT_PROGRESS, Float.valueOf(0.0f));
    }, true, galathEntity -> true, true);

    final GalathActionFinishedCheck finishedCheck;
    final GalathActionStart startAction;
    final GalathActionUpdate updateAction;
    final GalathActionStop stopAction;
    final GalathActionCondition conditionCheck;
    public final boolean applyAttackCoolDown;
    public final boolean onlyDoThisOnPlayers;

    private GalathAction(GalathActionStart galathActionStart, GalathActionUpdate galathActionUpdate, GalathActionFinishedCheck galathActionFinishedCheck, GalathActionStop galathActionStop, boolean bl, GalathActionCondition galathActionCondition, boolean flag) {
        this.finishedCheck = galathActionFinishedCheck;
        this.startAction = galathActionStart;
        this.updateAction = galathActionUpdate;
        this.stopAction = galathActionStop;
        this.applyAttackCoolDown = bl;
        this.conditionCheck = galathActionCondition;
        this.onlyDoThisOnPlayers = flag;
    }

    public void start(GalathEntity galathEntity) {
        this.startAction.start(galathEntity);
    }

    public boolean isFinished(GalathEntity galathEntity) {
        return this.finishedCheck.isFinished(galathEntity);
    }

    public void update(GalathEntity galathEntity) {
        this.updateAction.update(galathEntity);
    }

    public void stop(GalathEntity galathEntity) {
        this.stopAction.stop(galathEntity);
    }

    public boolean checkCondition(GalathEntity galathEntity) {
        return this.conditionCheck.checkCondition(galathEntity);
    }

}

