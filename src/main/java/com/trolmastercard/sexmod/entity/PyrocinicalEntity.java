package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.util.MiscUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.trolmastercard.sexmod.util.WorldUtil;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.DimensionType;

public class PyrocinicalEntity extends EntityLiving {
   public static final long SOUND_COOLDOWN_MS = 60000L;
   public static final float PLAYER_STOP_DISTANCE = 3.0F;
   static final float HIT_ANIMATION_TICKS = 30.0F;
   static final int MAX_STAY_TICKS = 175;
   static final int WANDER_RANGE = 10;
   BlockPos wanderTarget = null;
   int ticksAtTarget = 0;
   boolean panicking = false;
   public int hitTick = -1;

   public PyrocinicalEntity(World world) {
      super(world);
   }

   @Override
   protected void updateAITasks() {
      super.updateAITasks();
      this.updateWanderTarget();
   }

   void updateWanderTarget() {
      if (this.panicking) {
         this.getNavigator().clearPath();
         return;
      }

      EntityPlayer entityPlayer = this.world.getClosestPlayerToEntity(this, 15.0);
      if (entityPlayer != null && entityPlayer.getDistance(this) < 3.0F) {
         this.getNavigator().clearPath();
         return;
      }

      if (this.wanderTarget == null
         || this.getDistance(this.wanderTarget.getX(), this.wanderTarget.getY(), this.wanderTarget.getZ()) > this.getMaxWanderDistance()
         || this.ticksAtTarget > 175) {
         int i6 = this.getRNG().nextBoolean() ? 1 : -1;
         int i7 = i6 * this.getRNG().nextInt(10);
         int i = this.getRNG().nextBoolean() ? 1 : -1;
         int i8 = i * this.getRNG().nextInt(10);
         int n = this.world.provider.getDimensionType() == DimensionType.NETHER
            ? (int)Math.ceil(this.posY)
            : WorldUtil.findGroundHeight(this.world, this.getPosition().getX() + i7, this.getPosition().getZ() + i8);
         this.wanderTarget = new BlockPos(this.getPosition().getX() + i7, n, this.getPosition().getZ() + i8);
         this.ticksAtTarget = 0;
      }

      if (Math.sqrt(this.wanderTarget.distanceSq(this.getPosition())) > 2.0) {
         this.getNavigator().tryMoveToXYZ(this.wanderTarget.getX(), this.wanderTarget.getY(), this.wanderTarget.getZ(), 0.35F);
         this.dashAlongPath();
      } else {
         ++this.ticksAtTarget;
      }
   }

   protected void dashAlongPath() {
      Path path = this.getNavigator().getPath();
      if (path == null) {
         return;
      }

      if (this.onGround || this.isInWater()) {
         return;
      }

      int n = path.getCurrentPathIndex();
      int i = path.getCurrentPathLength();
      if (i != n && i - 1 != n) {
         return;
      }

      PathPoint pathPoint = path.getPathPointFromIndex(n);
      PathPoint pathPoint2 = path.getPathPointFromIndex(n + 1);
      Vec3d vec3d = new Vec3d(pathPoint2.x - pathPoint.x, pathPoint2.y - pathPoint.y, pathPoint2.z - pathPoint.z);
      this.motionX = vec3d.x / 7.0;
      this.motionZ = vec3d.z / 7.0;
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      if (damageSource == DamageSource.OUT_OF_WORLD) {
         this.world.removeEntity(this);
         return true;
      }

      if (!(damageSource.getTrueSource() instanceof EntityPlayer)) {
         return false;
      }

      if (this.world.isRemote) {
         this.playWeoweoSound();
      }

      this.panicking = true;
      MiscUtil.runDelayedAsync(6250, () -> this.world.removeEntity(this));
      return false;
   }

   @SideOnly(Side.CLIENT)
   void playWeoweoSound() {
      EntityPlayerSP playerSp = Minecraft.getMinecraft().player;
      this.hitTick = playerSp.ticksExisted;
      playerSp.playSound(ModSounds.MISC_WEOWEO[3], 1.0F, 1.0F);
   }

   double getMaxWanderDistance() {
      return Math.sqrt(1800.0);
   }

   @Override
   public boolean getCanSpawnHere() {
      if (this.getRNG().nextInt(100) < 1 && this.getRNG().nextInt(100) < 10) {
         return true;
      }

      this.world.removeEntity(this);
      return false;
   }

}
