package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.ModConstants;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.ai.EntityMoveHelper.Action;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraft.world.storage.loot.LootTableList;

public class FriendlySlimeEntity extends EntityLiving {
   public static int lifeSpanTicks = 8400;
   public static List<FriendlySlimeEntity> allSlimes = new ArrayList<>();
   private static final DataParameter<Integer> AGE_TICKS = EntityDataManager.createKey(FriendlySlimeEntity.class, DataSerializers.VARINT)
      .getSerializer()
      .createKey(111);
   private static final DataParameter<Integer> SIZE = EntityDataManager.createKey(FriendlySlimeEntity.class, DataSerializers.VARINT)
      .getSerializer()
      .createKey(110);
   public float squishAmount;
   public float squishFactor;
   public float prevSquishFactor;
   private boolean wasOnGround;

   public FriendlySlimeEntity(World world) {
      super(world);
      this.moveHelper = new FriendlySlimeEntity.b(this);
   }

   @Override
   protected void initEntityAI() {
      this.tasks.addTask(1, new FriendlySlimeEntity.d(this));
      this.tasks.addTask(5, new FriendlySlimeEntity.c(this));
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dataManager.register(SIZE, 1);
      this.dataManager.register(AGE_TICKS, 0);
   }

   @Override
   public void fall(float f, float f3) {
   }

   @Override
   protected boolean canDespawn() {
      return false;
   }

   protected void setSlimeSize(int i, boolean flag) {
      this.dataManager.set(SIZE, i);
      this.setSize(0.51000005F * (float)i, 0.51000005F * (float)i);
      this.setPosition(this.posX, this.posY, this.posZ);
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue((double)(i * i));
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue((double)(0.2F + 0.1F * (float)i));
      if (flag) {
         this.setHealth(this.getMaxHealth());
      }

      this.experienceValue = i;
   }

   public int getSlimeSize() {
      return this.dataManager.get(SIZE);
   }

   public static void registerSlimeFixes(DataFixer dataFixer) {
      EntityLiving.registerFixesMob(dataFixer, FriendlySlimeEntity.class);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setInteger("Size", this.getSlimeSize() - 1);
      nbt.setBoolean("wasOnGround", this.wasOnGround);
      nbt.setInteger("ageInTicks", this.dataManager.get(AGE_TICKS));
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      int i = nbt.getInteger("Size");
      if (i < 0) {
         i = 0;
      }

      this.setSlimeSize(i + 1, false);
      this.wasOnGround = nbt.getBoolean("wasOnGround");
      this.dataManager.set(AGE_TICKS, nbt.getInteger("ageInTicks"));
   }

   public boolean isSmallSlime() {
      if (this.getSlimeSize() <= 1) {
         return true;
      }

      return false;
   }

   protected EnumParticleTypes getParticleType() {
      return EnumParticleTypes.SLIME;
   }

   public static ArrayList<FriendlySlimeEntity> findSlimesNear(Vec3d vec3d) {
      ArrayList list2 = findSlimesNear(vec3d, 0.1);
      if (list2.isEmpty()) {
         list2 = findSlimesNear(vec3d, 0.5);
      }

      return list2;
   }

   private static ArrayList<FriendlySlimeEntity> findSlimesNear(Vec3d vec3d, double d) {
      ArrayList<FriendlySlimeEntity> arrayList = new ArrayList<FriendlySlimeEntity>();
      try {
         for (FriendlySlimeEntity friendlySlimeEntity : allSlimes) {
            if (friendlySlimeEntity == null) continue;
            double d2 = Math.abs(friendlySlimeEntity.prevPosX - vec3d.x) + Math.abs(friendlySlimeEntity.prevPosY - vec3d.y) + Math.abs(friendlySlimeEntity.prevPosZ - vec3d.z);
            if (friendlySlimeEntity.world == null) continue;
            if (d2 < d) {
               arrayList.add(friendlySlimeEntity);
            }
         }
      } catch (Exception exception) {
         System.out.println("couldnt find slimes at distance " + d);
      }
      return arrayList;
   }

   public Vec3d getPrevPosition() {
      return new Vec3d(this.prevPosX, this.prevPosY, this.prevPosZ);
   }

   void spawnBodyParticle(EnumParticleTypes enumParticleTypes) {
      double d = ModConstants.RANDOM.nextGaussian() * 0.02;
      double d4 = ModConstants.RANDOM.nextGaussian() * 0.02;
      double d5 = ModConstants.RANDOM.nextGaussian() * 0.02;
      this.world
         .spawnParticle(
            enumParticleTypes,
            this.posX + (double)(ModConstants.RANDOM.nextFloat() * this.width * 2.0F) - (double)this.width,
            this.posY + 0.15 + (double)(ModConstants.RANDOM.nextFloat() * this.height),
            this.posZ + (double)(ModConstants.RANDOM.nextFloat() * this.width * 2.0F) - (double)this.width,
            d,
            d4,
            d5
         );
   }

   @Override
   public void onUpdate() {
      this.dataManager.set(FriendlySlimeEntity.AGE_TICKS, this.dataManager.get(FriendlySlimeEntity.AGE_TICKS) + 1);
      if (this.world.isRemote) {
         if ((double)this.dataManager.get(FriendlySlimeEntity.AGE_TICKS).intValue() > (double)FriendlySlimeEntity.lifeSpanTicks * 0.95) {
            this.spawnBodyParticle(EnumParticleTypes.CLOUD);
         } else if ((double)this.dataManager.get(FriendlySlimeEntity.AGE_TICKS).intValue() > (double)FriendlySlimeEntity.lifeSpanTicks * 0.7 && this.ticksExisted % 10 == 0) {
            this.spawnBodyParticle(EnumParticleTypes.VILLAGER_HAPPY);
         }
      } else if (this.dataManager.get(FriendlySlimeEntity.AGE_TICKS) > FriendlySlimeEntity.lifeSpanTicks) {
         SlimeGirlEntity slimeGirlEntity = new SlimeGirlEntity(this.world);
         slimeGirlEntity.setPositionAndRotation(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
         this.world.spawnEntity(slimeGirlEntity);
         slimeGirlEntity.playSoundAt(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP);
         this.world.removeEntity(this);
      }
      this.squishFactor += (this.squishAmount - this.squishFactor) * 0.5f;
      this.prevSquishFactor = this.squishFactor;
      super.onUpdate();
      if (this.onGround && !this.wasOnGround) {
         int size = this.getSlimeSize();
         if (this.isSuppressingLandingParticles()) {
            size = 0;
         }
         for (int i = 0; i < size * 8; ++i) {
            float angle = this.rand.nextFloat() * 6.2831855f;
            float scaleFactor = this.rand.nextFloat() * 0.5f + 0.5f;
            float xOffset = MathHelper.sin(angle) * (float)size * 0.5f * scaleFactor;
            float zOffset = MathHelper.cos(angle) * (float)size * 0.5f * scaleFactor;
            this.world.spawnParticle(this.getParticleType(), this.posX + (double)xOffset, this.getEntityBoundingBox().minY, this.posZ + (double)zOffset, 0.0, 0.0, 0.0, new int[0]);
         }
         this.playSound(this.getSquishSound(), this.getSoundVolume(), ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.2f + 1.0f) / 0.8f);
      } else if (!this.onGround && this.wasOnGround) {
         this.squishAmount = 1.0f;
      }
      this.wasOnGround = this.onGround;
      this.alterSquishAmount();
   }

   protected void alterSquishAmount() {
      this.squishAmount *= 0.6F;
   }

   protected int getJumpDelay() {
      return this.rand.nextInt(100) + 50;
   }

   protected FriendlySlimeEntity createInstance() {
      return new FriendlySlimeEntity(this.world);
   }

   @Override
   public void notifyDataManagerChange(DataParameter<?> dataParameter) {
      if (SIZE.equals(dataParameter)) {
         int n = this.getSlimeSize();
         this.setSize(0.51000005F * (float)n, 0.51000005F * (float)n);
         this.rotationYaw = this.rotationYawHead;
         this.renderYawOffset = this.rotationYawHead;
         if (this.isInWater() && this.rand.nextInt(20) == 0) {
            this.doWaterSplashEffect();
         }
      }

      super.notifyDataManagerChange(dataParameter);
   }

   @Override
   public void setDead() {
      int n = this.getSlimeSize();
      if (!this.world.isRemote && n > 1 && this.getHealth() <= 0.0F) {
         int i3 = 2 + this.rand.nextInt(3);
         for (int i = 0; i < i3; ++i) {
            float f = ((float)(i % 2) - 0.5F) * (float)n / 4.0F;
            float f2 = ((float)(i / 2) - 0.5F) * (float)n / 4.0F;
            FriendlySlimeEntity friendlySlimeEntity = this.createInstance();
            if (this.hasCustomName()) {
               friendlySlimeEntity.setCustomNameTag(this.getCustomNameTag());
            }

            if (this.isNoDespawnRequired()) {
               friendlySlimeEntity.enablePersistence();
            }

            friendlySlimeEntity.setSlimeSize(n / 2, true);
            friendlySlimeEntity.setLocationAndAngles(this.posX + (double)f, this.posY + 0.5, this.posZ + (double)f2, this.rand.nextFloat() * 360.0F, 0.0F);
            this.world.spawnEntity(friendlySlimeEntity);
         }
      }

      super.setDead();
   }

   @Override
   public float getEyeHeight() {
      return 0.625F * this.height;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSource) {
      if (this.isSmallSlime()) {
         return SoundEvents.ENTITY_SMALL_SLIME_HURT;
      }

      return SoundEvents.ENTITY_SLIME_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      if (this.isSmallSlime()) {
         return SoundEvents.ENTITY_SMALL_SLIME_DEATH;
      }

      return SoundEvents.ENTITY_SLIME_DEATH;
   }

   protected SoundEvent getSquishSound() {
      if (this.isSmallSlime()) {
         return SoundEvents.ENTITY_SMALL_SLIME_SQUISH;
      }

      return SoundEvents.ENTITY_SLIME_SQUISH;
   }

   @Override
   protected Item getDropItem() {
      if (this.getSlimeSize() == 1) {
         return Items.SLIME_BALL;
      }

      return null;
   }

   @Nullable
   @Override
   protected ResourceLocation getLootTable() {
      if (this.getSlimeSize() == 1) {
         return LootTableList.ENTITIES_SLIME;
      }

      return LootTableList.EMPTY;
   }

   @Override
   protected float getSoundVolume() {
      return 0.4F * (float)this.getSlimeSize();
   }

   @Override
   public int getVerticalFaceSpeed() {
      return 0;
   }

   protected boolean makesSound() {
      if (this.getSlimeSize() > 0) {
         return true;
      }

      return false;
   }

   @Override
   protected void jump() {
      this.motionY = 0.42F;
      this.isAirBorne = true;
   }

   @Nullable
   @Override
   public IEntityLivingData onInitialSpawn(DifficultyInstance difficultyInstance, @Nullable IEntityLivingData iEntityLivingData) {
      this.setSlimeSize(1, true);
      return super.onInitialSpawn(difficultyInstance, iEntityLivingData);
   }

   protected SoundEvent getJumpSound() {
      if (this.isSmallSlime()) {
         return SoundEvents.ENTITY_SMALL_SLIME_JUMP;
      }

      return SoundEvents.ENTITY_SLIME_JUMP;
   }

   protected boolean isSuppressingLandingParticles() {
      return false;
   }

   static class a extends EntityAIBase {
      private final FriendlySlimeEntity slime;
      private float chosenYaw;
      private int faceChangeTimer;

      public a(FriendlySlimeEntity friendlySlimeEntity) {
         this.slime = friendlySlimeEntity;
         this.setMutexBits(2);
      }

      @Override
       public boolean shouldExecute() {
           return true;
       }

      @Override
      public void updateTask() {
         if (--this.faceChangeTimer <= 0) {
            this.faceChangeTimer = 40 + this.slime.getRNG().nextInt(60);
            this.chosenYaw = (float)this.slime.getRNG().nextInt(360);
         }

         ((FriendlySlimeEntity.b)this.slime.getMoveHelper()).setDirection(this.chosenYaw, false);
      }

   }

   static class b extends EntityMoveHelper {
      private float targetYaw;
      private int jumpDelay;
      private final FriendlySlimeEntity slime;
      private boolean aggressive;

      public b(FriendlySlimeEntity friendlySlimeEntity) {
         super(friendlySlimeEntity);
         this.slime = friendlySlimeEntity;
         this.targetYaw = 180.0F * friendlySlimeEntity.rotationYaw / (float) Math.PI;
      }

      public void setDirection(float f, boolean flag) {
         this.targetYaw = f;
         this.aggressive = flag;
      }

      public void setSpeed(double d) {
         this.speed = d;
         this.action = Action.MOVE_TO;
      }

      @Override
       public void onUpdateMoveHelper() {
           this.entity.rotationYawHead = this.entity.rotationYaw = this.limitAngle(this.entity.rotationYaw, this.targetYaw, 90.0F);
           this.entity.renderYawOffset = this.entity.rotationYaw;
           if (this.action != EntityMoveHelper.Action.MOVE_TO) {
               this.entity.setMoveForward(0.0F);
               return;
           }

           this.action = EntityMoveHelper.Action.WAIT;
           this.entity.setAIMoveSpeed((float)(this.speed * this.entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue()));
           if (!this.entity.onGround) {
               return;
           }

           if (this.jumpDelay-- > 0) {
               this.slime.moveStrafing = 0.0F;
               this.slime.moveForward = 0.0F;
               this.entity.setAIMoveSpeed(0.0F);
               return;
           }

           this.jumpDelay = this.slime.getJumpDelay();
           if (this.aggressive) {
               this.jumpDelay /= 3;
           }

           float f = ModConstants.RANDOM.nextInt(360);
           ((b)this.slime.getMoveHelper()).setDirection(f, false);
           this.slime.getJumpHelper().setJumping();
           if (this.slime.makesSound()) {
               this.slime.playSound(this.slime.getJumpSound(), this.slime.getSoundVolume(), ((this.slime.getRNG().nextFloat() - this.slime.getRNG().nextFloat()) * 0.2F + 1.0F) * 0.8F);
           }
       }

   }

   static class c extends EntityAIBase {
      private final FriendlySlimeEntity slime;

      public c(FriendlySlimeEntity friendlySlimeEntity) {
         this.slime = friendlySlimeEntity;
         this.setMutexBits(5);
      }

      @Override
      public boolean shouldExecute() {
         return true;
      }

      @Override
      public void updateTask() {
         ((FriendlySlimeEntity.b)this.slime.getMoveHelper()).setSpeed(1.0);
      }
   }

   static class d extends EntityAIBase {
      private final FriendlySlimeEntity slime;

      public d(FriendlySlimeEntity friendlySlimeEntity) {
         this.slime = friendlySlimeEntity;
         this.setMutexBits(5);
         ((PathNavigateGround)friendlySlimeEntity.getNavigator()).setCanSwim(true);
      }

      @Override
       public boolean shouldExecute() {
           return true;
       }

      @Override
      public void updateTask() {
         if (this.slime.getRNG().nextFloat() < 0.8F) {
            this.slime.getJumpHelper().setJumping();
         }

         ((FriendlySlimeEntity.b)this.slime.getMoveHelper()).setSpeed(1.2);
      }

   }
}
