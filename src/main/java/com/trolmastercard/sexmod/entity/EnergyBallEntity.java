package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.ModConstants;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.network.SpawnEnergyBallParticlesPacket;
import com.trolmastercard.sexmod.util.AngleUtil;
import com.trolmastercard.sexmod.util.MathUtil;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityWitherSkeleton;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class EnergyBallEntity extends EntityLiving {
   public static final float BALL_SPEED = 0.4F;
   public static final float DIRECTION_JITTER = 0.3F;
   static final int MAX_LIFE_TICKS = 200;
   static final int SHATTER_PARTICLE_COUNT = 100;
   static final float SMOKE_RING_RADIUS = 0.5F;
   static final float SMOKE_VELOCITY = 0.15F;
   public static final float HIT_BOX_HALF_SIZE = 0.75F;
   public double renderScale = 1.0;
   Vec3d motionVec = Vec3d.ZERO;
   boolean deflected = false;
   boolean shouldSummonSkeleton = true;
   GalathEntity ownerGalath;

   public EnergyBallEntity(World world) {
      super(world);
      this.setSize(0.5F, 0.5F);
   }

   public EnergyBallEntity(World world, GalathEntity galathEntity) {
      super(world);
      this.setSize(0.5F, 0.5F);
      this.ownerGalath = galathEntity;
   }

   public EnergyBallEntity(World world, GalathEntity galathEntity, Vec3d vec3d) {
      this(world);
      this.motionVec = vec3d;
      this.ownerGalath = galathEntity;
   }

   @Override
   protected boolean canTriggerWalking() {
      return false;
   }

   @Override
   protected void collideWithEntity(Entity entity) {
   }

   @Override
   public void onUpdate() {
      if (this.isDead) {
         return;
      }

      this.noClip = true;
      this.setNoGravity(true);
      this.motionX = this.motionVec.x;
      this.motionY = this.motionVec.y;
      this.motionZ = this.motionVec.z;
      super.onUpdate();
      if (this.world.isRemote) {
         this.spawnTrailParticles();
      }

      this.explodeOnGalathHit();
      if (this.world.isAirBlock(this.getPosition())) {
         return;
      }

      this.summonWitherSkeleton();
      this.world.removeEntity(this);
   }

   void explodeOnGalathHit() {
      if (this.world.isRemote) {
         return;
      }

      if (!this.deflected) {
         return;
      }

      Vec3d vec3d = this.getPositionVector();
      Vec3d vec3d2 = vec3d.subtract(0.75, 0.75, 0.75);
      Vec3d vec3d3 = vec3d.add(0.75, 0.75, 0.75);
      AxisAlignedBB boundingBox = new AxisAlignedBB(vec3d2.x, vec3d2.y, vec3d2.z, vec3d3.x, vec3d3.y, vec3d3.z);
      List<GalathEntity> list = this.world.getEntitiesWithinAABB(GalathEntity.class, boundingBox);

      if (list.isEmpty()) {
         return;
      }

      this.world.createExplosion(this, this.posX, this.posY, this.posZ, 1.0F, true);

      for (GalathEntity var7 : list) {
         var7.startKnockOutFly(this.getPositionVector());
      }

      this.world.removeEntity(this);
   }

   void spawnTrailParticles() {
      this.spawnTrailParticle(
         MathUtil.lerp(this.lastTickPosX, this.posX, 0.5), MathUtil.lerp(this.lastTickPosY, this.posY, 0.5), MathUtil.lerp(this.lastTickPosZ, this.posZ, 0.5)
      );
      this.spawnTrailParticle(this.posX, this.posY, this.posZ);
   }

   void spawnTrailParticle(double d, double d4, double d5) {
      Random random = this.getRNG();
      this.world
         .spawnParticle(
            EnumParticleTypes.DRAGON_BREATH,
            d + random.nextDouble() * 0.3F,
            d4 + 0.25 + random.nextDouble() * 0.3F,
            d5 + random.nextDouble() * 0.3F,
            0.0,
            0.0,
            0.0
         );
   }

   void summonWitherSkeleton() {
      if (this.world.isRemote) {
         return;
      }

      if (this.isDead) {
         return;
      }

      if (!this.shouldSummonSkeleton) {
         return;
      }

      Vec3d vec3d = new Vec3d(this.posX, (double)(this.getPosition().getY() + 1), this.posZ);

      if (!this.isValidSummonSpot(vec3d)) {
         this.world.createExplosion(this, this.posX, this.posY, this.posZ, 2.0F, true);
         this.shouldSummonSkeleton = false;
         return;
      }

      EntityWitherSkeleton entityWitherSkeleton = new EntityWitherSkeleton(this.world);
      entityWitherSkeleton.setHeldItem(EnumHand.MAIN_HAND, new ItemStack(Items.STONE_SWORD));
      entityWitherSkeleton.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
      this.world.spawnEntity(entityWitherSkeleton);
      ModNetwork.network.sendToAllTracking(new SpawnEnergyBallParticlesPacket(vec3d, true), this);
      // BUG (suspected): ownerGalath can be null (EnergyBallEntity(World) ctor); isValidSummonSpot()
      // returns true in that case, so this line would NPE. Server spawn path always passes an owner,
      // so it appears unreachable in practice.
      this.ownerGalath.summonedSkeletons.add(entityWitherSkeleton);
   }

   boolean isValidSummonSpot(Vec3d vec3d) {
      if (this.ownerGalath == null) {
         return true;
      }

      EntityLivingBase livingBase = this.ownerGalath.getAttackTarget();

      if (livingBase == null) {
         return true;
      }

      if (livingBase.getDistance(vec3d.x, vec3d.y, vec3d.z) < 15.0) {
         return true;
      }

      return false;
   }

   @SideOnly(Side.CLIENT)
   public static void spawnSmokeRing(Vec3d vec3d) {
      WorldClient worldClient = Minecraft.getMinecraft().world;
      float f = AngleUtil.toRadians(1.8F);
      Random random = ModConstants.RANDOM;

      for (float f3 = 0.0F; (double)f3 < Math.PI * 2; f3 += f) {
         double d = Math.sin((double)f3);
         double d9 = Math.cos((double)f3);
         double d10 = vec3d.x + d * 0.5;
         double d11 = d * 0.15F;
         double d12 = vec3d.z + d9 * 0.5;
         double d13 = d9 * 0.15F;
         double d14 = vec3d.y;
         double d15 = random.nextDouble() * 0.15F;
         worldClient.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d10, d14, d12, d11, d15, d13);
      }
   }

   @SideOnly(Side.CLIENT)
   public static void spawnShatterParticles(Vec3d vec3d) {
      WorldClient worldClient = Minecraft.getMinecraft().world;
      Random random = ModConstants.RANDOM;
      int i = 0;

      while (i < 100) {
         worldClient.spawnParticle(
            EnumParticleTypes.DRAGON_BREATH, vec3d.x, vec3d.y, vec3d.z, random.nextDouble() * 0.15F, random.nextDouble() * 0.15F, random.nextDouble() * 0.15F
         );
         i++;
      }

      worldClient.playSound(vec3d.x, vec3d.y, vec3d.z, ModSounds.MISC_SHATTER[0], SoundCategory.AMBIENT, 0.7F, 1.0F, false);
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      if (DamageSource.OUT_OF_WORLD.equals(damageSource)) {
         this.setHealth(0.0F);
         this.shouldSummonSkeleton = false;
         this.world.removeEntity(this);
         return true;
      }

      if (!this.world.isRemote && "arrow".equals(damageSource.damageType)) {
         this.setHealth(0.0F);
         this.shouldSummonSkeleton = false;
         ModNetwork.network.sendToAllTracking(new SpawnEnergyBallParticlesPacket(this.getPositionVector(), false), this);
         Entity entity2 = damageSource.getImmediateSource();

         if (entity2 != null) {
            this.world.removeEntity(entity2);
         }

         this.world.removeEntity(this);
         return true;
      }

      Entity entity = damageSource.getTrueSource();

      if (!(entity instanceof EntityPlayer)) {
         return false;
      }

      this.motionVec = entity.getLookVec();
      this.deflected = true;
      return true;
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbt) {
      this.world.removeEntity(this);
   }

}
