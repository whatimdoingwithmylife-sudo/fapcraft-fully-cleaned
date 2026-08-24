package com.trolmastercard.sexmod.entity;

import com.google.common.base.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootTableList;
import net.minecraftforge.event.entity.player.ItemFishedEvent;

public class LunaHookEntity extends Entity {
   public static final int REEL_IN_TICKS = 15;
   private static final DataParameter<Integer> HOOKED_ENTITY_ID = EntityDataManager.createKey(LunaHookEntity.class, DataSerializers.VARINT)
      .getSerializer()
      .createKey(111);
   private static final DataParameter<Optional<UUID>> LUNA_UUID = EntityDataManager.createKey(LunaHookEntity.class, DataSerializers.OPTIONAL_UNIQUE_ID)
      .getSerializer()
      .createKey(110);
   private boolean inGround;
   private int ticksInGround;
   private int ticksInAir;
   public int ticksCatchable;
   private int ticksCatchableDelay;
   private int fishTravelCountdown;
   private float fishApproachAngle;
   public Entity hookedEntity;
   private LunaHookEntity.a currentState = LunaHookEntity.a.FLYING;
   private int luck;
   private int lureSpeed;
   public static LunaEntity currentLuna = null;

   public LunaHookEntity(World world, LunaEntity lunaEntity, double d) {
      super(world);
      this.attachToLuna(lunaEntity);
      this.castHook(d);
   }

   public LunaHookEntity(World world) {
      super(world);
   }

   private void attachToLuna(LunaEntity lunaEntity) {
      this.setSize(0.25F, 0.25F);
      this.ignoreFrustumCheck = true;
      lunaEntity.fishHook = this;
   }

   @Override
   protected void entityInit() {
      this.getDataManager().register(HOOKED_ENTITY_ID, 0);
      this.getDataManager().register(LUNA_UUID, Optional.of(currentLuna.getGirlUuid()));
   }

   @Override
   public AxisAlignedBB getRenderBoundingBox() {
      return this.getEntityBoundingBox().grow(10.0);
   }

   LunaEntity getLuna() {
      Optional optional = this.dataManager.get(LUNA_UUID);

      if (!optional.isPresent()) {
         return null;
      }

      GirlEntity girl = GirlEntity.getGirlByUuidServer((UUID)optional.get());

      if (girl == null) {
         return null;
      }

      if (!(girl instanceof LunaEntity)) {
         return null;
      }

      return (LunaEntity)girl;
   }

   public LunaEntity getClientLuna() {
      Optional optional = this.dataManager.get(LUNA_UUID);

      if (!optional.isPresent()) {
         return null;
      }

      GirlEntity girl = GirlEntity.getGirlByUuidClient((UUID)optional.get());

      if (!(girl instanceof LunaEntity)) {
         return null;
      }

      return (LunaEntity)girl;
   }

   public void setLureSpeed(int i) {
      this.lureSpeed = i;
   }

   public void setLuck(int i) {
      this.luck = i;
   }

   @Override
   public void onEntityUpdate() {
      super.onEntityUpdate();
      if (this.world.isRemote) {
         return;
      }

      if ((this.hookedEntity != null || this.onGround) && this.ticksCatchable == 0) {
         this.getLuna().abandonFishingSpot();
      }
   }

   public void castHook(double d) {
      LunaEntity lunaEntity = this.getLuna();

      if (lunaEntity == null) {
         return;
      }

      BlockPos blockPos = lunaEntity.fishingSpotPos;
      float f = (float)Math.sqrt(lunaEntity.getPositionVector().squareDistanceTo((double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ()));
      float f10 = -22.5F + 45.0F * (f / 7.0F);
      float f11 = lunaEntity.getSyncedYaw();
      float f12 = MathHelper.cos(-f11 * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f13 = MathHelper.sin(-f11 * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f14 = -MathHelper.cos(-f10 * (float) (Math.PI / 180.0));
      float f15 = MathHelper.sin(-f10 * (float) (Math.PI / 180.0));
      double d5 = lunaEntity.prevPosX + (lunaEntity.posX - lunaEntity.prevPosX) - (double)f13 * 0.3;
      double d6 = lunaEntity.prevPosY + (lunaEntity.posY - lunaEntity.prevPosY) + (double)lunaEntity.getEyeHeight();
      double d7 = lunaEntity.prevPosZ + (lunaEntity.posZ - lunaEntity.prevPosZ) - (double)f12 * 0.3;
      this.setLocationAndAngles(d5, d6, d7, f11, f10);
      this.motionX = d * (double)(-f13);
      this.motionY = d * (double)MathHelper.clamp(-(f15 / f14), -5.0F, 5.0F);
      this.motionZ = d * (double)(-f12);
      float f16 = MathHelper.sqrt(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
      this.motionX = this.motionX * (0.6 / (double)f16 + 0.5 + this.rand.nextGaussian() * 0.0045);
      this.motionY = this.motionY * (0.6 / (double)f16 + 0.5 + this.rand.nextGaussian() * 0.0045);
      this.motionZ = this.motionZ * (0.6 / (double)f16 + 0.5 + this.rand.nextGaussian() * 0.0045);
      float f17 = MathHelper.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
      this.rotationYaw = (float)(MathHelper.atan2(this.motionX, this.motionZ) * (180.0 / Math.PI));
      this.rotationPitch = (float)(MathHelper.atan2(this.motionY, (double)f17) * (180.0 / Math.PI));
      this.prevRotationYaw = this.rotationYaw;
      this.prevRotationPitch = this.rotationPitch;
   }

   @Override
   public void notifyDataManagerChange(DataParameter<?> dataParameter) {
      if (HOOKED_ENTITY_ID.equals(dataParameter)) {
         int i = this.getDataManager().get(HOOKED_ENTITY_ID);
         Entity entity = i > 0 ? this.world.getEntityByID(i - 1) : null;
         this.hookedEntity = entity;
      }

      super.notifyDataManagerChange(dataParameter);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public boolean isInRangeToRenderDist(double d) {
      double d3 = 64.0;

      if (d < 4096.0) {
         return true;
      }

      return false;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void setPositionAndRotationDirect(double d, double d4, double d5, float f, float f3, int i, boolean flag) {
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (this.getLuna() == null) {
         this.setDead();
         return;
      }

      if (!this.world.isRemote && this.shouldStopFishing()) {
         return;
      }

      if (this.inGround) {
         ++this.ticksInGround;
         if (this.ticksInGround >= 1200) {
            this.setDead();
            return;
         }
      }

      float f = 0.0F;
      BlockPos blockPos = new BlockPos(this);
      IBlockState iBlockState = this.world.getBlockState(blockPos);
      if (iBlockState.getMaterial() == Material.WATER) {
         f = BlockLiquid.getBlockLiquidHeight(iBlockState, this.world, blockPos);
      }

      if (this.currentState == a.FLYING) {
         if (this.hookedEntity != null) {
            this.motionX = 0.0;
            this.motionY = 0.0;
            this.motionZ = 0.0;
            this.currentState = a.HOOKED_IN_ENTITY;
            return;
         }

         if (f > 0.0F) {
            this.motionX *= 0.3;
            this.motionY *= 0.2;
            this.motionZ *= 0.3;
            this.currentState = a.BOBBING;
            return;
         }

         if (!this.world.isRemote) {
            this.checkCollision();
         }

         if (this.inGround || this.onGround || this.collidedHorizontally) {
            this.ticksInAir = 0;
            this.motionX = 0.0;
            this.motionY = 0.0;
            this.motionZ = 0.0;
         } else {
            ++this.ticksInAir;
         }
      } else if (this.currentState == a.HOOKED_IN_ENTITY) {
         if (this.hookedEntity == null) {
            return;
         }

         if (this.hookedEntity.isDead) {
            this.hookedEntity = null;
            this.currentState = a.FLYING;
            return;
         }

         this.posX = this.hookedEntity.posX;
         double d2 = this.hookedEntity.height;
         this.posY = this.hookedEntity.getEntityBoundingBox().minY + d2 * 0.8;
         this.posZ = this.hookedEntity.posZ;
         this.setPosition(this.posX, this.posY, this.posZ);
         return;
      }

      if (this.currentState == a.BOBBING) {
         this.motionX *= 0.9;
         this.motionZ *= 0.9;
         double d = this.posY + this.motionY - (double)blockPos.getY() - (double)f;
         if (Math.abs(d) < 0.01) {
            d += Math.signum(d) * 0.1;
         }

         this.motionY -= d * (double)this.rand.nextFloat() * 0.2;
         if (!this.world.isRemote && f > 0.0F) {
            this.catchingFish(blockPos);
         }
      }

      if (iBlockState.getMaterial() != Material.WATER) {
         this.motionY -= 0.03;
      }

      this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);
      this.updateRotation();
      this.motionX *= 0.92;
      this.motionY *= 0.92;
      this.motionZ *= 0.92;
      this.setPosition(this.posX, this.posY, this.posZ);
   }

   private boolean shouldStopFishing() {
      return false;
   }

   private void updateRotation() {
      float f = MathHelper.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
      this.rotationYaw = (float)(MathHelper.atan2(this.motionX, this.motionZ) * (180.0 / Math.PI));
      this.rotationPitch = (float)(MathHelper.atan2(this.motionY, (double)f) * (180.0 / Math.PI));

      while (this.rotationPitch - this.prevRotationPitch < -180.0F) {
         this.prevRotationPitch -= 360.0F;
      }

      while (this.rotationPitch - this.prevRotationPitch >= 180.0F) {
         this.prevRotationPitch += 360.0F;
      }

      while (this.rotationYaw - this.prevRotationYaw < -180.0F) {
         this.prevRotationYaw -= 360.0F;
      }

      while (this.rotationYaw - this.prevRotationYaw >= 180.0F) {
         this.prevRotationYaw += 360.0F;
      }

      this.rotationPitch = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * 0.2F;
      this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 0.2F;
   }

   private void checkCollision() {
      Vec3d vec3d = new Vec3d(this.posX, this.posY, this.posZ);
      Vec3d vec3d2 = new Vec3d(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
      RayTraceResult rayTraceResult = this.world.rayTraceBlocks(vec3d, vec3d2, false, true, false);
      vec3d = new Vec3d(this.posX, this.posY, this.posZ);
      vec3d2 = new Vec3d(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
      if (rayTraceResult != null) {
         vec3d2 = new Vec3d(rayTraceResult.hitVec.x, rayTraceResult.hitVec.y, rayTraceResult.hitVec.z);
      }

      Entity entity = null;
      List<Entity> list = this.world.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox().expand(this.motionX, this.motionY, this.motionZ).grow(1.0));
      double d = 0.0;
      for (Entity entity2 : list) {
         if (!this.isValidTarget(entity2)) {
            continue;
         }

         if (entity2 == this.getLuna() && this.ticksInAir < 5) {
            continue;
         }

         AxisAlignedBB axisAlignedBB = entity2.getEntityBoundingBox().grow(0.3F);
         RayTraceResult rayTraceResult2 = axisAlignedBB.calculateIntercept(vec3d, vec3d2);
         if (rayTraceResult2 == null) {
            continue;
         }

         double d2 = vec3d.squareDistanceTo(rayTraceResult2.hitVec);
         if (!(d2 < d) && d != 0.0) {
            continue;
         }

         entity = entity2;
         d = d2;
      }

      if (entity != null) {
         rayTraceResult = new RayTraceResult(entity);
      }

      if (rayTraceResult != null && rayTraceResult.typeOfHit != RayTraceResult.Type.MISS) {
         if (rayTraceResult.typeOfHit == RayTraceResult.Type.ENTITY) {
            this.hookedEntity = rayTraceResult.entityHit;
            this.syncHookedEntityId();
         } else {
            this.inGround = true;
         }
      }
   }

   private void syncHookedEntityId() {
      this.getDataManager().set(HOOKED_ENTITY_ID, this.hookedEntity.getEntityId() + 1);
   }

   private void catchingFish(BlockPos blockPos) {
      WorldServer worldServer = (WorldServer)this.world;
      int n = 1;
      BlockPos blockPos2 = blockPos.up();
      if (this.rand.nextFloat() < 0.25F && this.world.isRainingAt(blockPos2)) {
         ++n;
      }

      if (this.rand.nextFloat() < 0.5F && !this.world.canSeeSky(blockPos2)) {
         --n;
      }

      if (this.ticksCatchable > 0) {
         --this.ticksCatchable;
         if (this.ticksCatchable <= 0) {
            this.ticksCatchableDelay = 0;
            this.fishTravelCountdown = 0;
         } else {
            this.motionY -= 0.2 * (double)this.rand.nextFloat() * (double)this.rand.nextFloat();
         }

         return;
      }

      if (this.fishTravelCountdown > 0) {
         this.fishTravelCountdown -= n;
         if (this.fishTravelCountdown > 0) {
            this.fishApproachAngle = (float)((double)this.fishApproachAngle + this.rand.nextGaussian() * 4.0);
            float f3 = this.fishApproachAngle * ((float)Math.PI / 180);
            float f2 = MathHelper.sin(f3);
            float f = MathHelper.cos(f3);
            double d3 = this.posX + (double)(f2 * (float)this.fishTravelCountdown * 0.1F);
            double d2 = (float)MathHelper.floor(this.getEntityBoundingBox().minY) + 1.0F;
            double d = this.posZ + (double)(f * (float)this.fishTravelCountdown * 0.1F);
            IBlockState iBlockState = worldServer.getBlockState(new BlockPos(d3, d2 - 1.0, d));
            if (iBlockState.getMaterial() != Material.WATER) {
               return;
            }

            if (this.rand.nextFloat() < 0.15F) {
               worldServer.spawnParticle(EnumParticleTypes.WATER_BUBBLE, d3, d2 - (double)0.1F, d, 1, (double)f2, 0.1, (double)f, 0.0, new int[0]);
            }

            float f4 = f2 * 0.04F;
            float f5 = f * 0.04F;
            worldServer.spawnParticle(EnumParticleTypes.WATER_WAKE, d3, d2, d, 0, (double)f5, 0.01, (double)(-f4), 1.0, new int[0]);
            worldServer.spawnParticle(EnumParticleTypes.WATER_WAKE, d3, d2, d, 0, (double)(-f5), 0.01, (double)f4, 1.0, new int[0]);
         } else {
            // Fish has reached the bobber.
            this.motionY = -0.4F * MathHelper.nextFloat(this.rand, 0.6F, 1.0F);
            this.playSound(SoundEvents.ENTITY_BOBBER_SPLASH, 0.25F, 1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.4F);
            double d4 = this.getEntityBoundingBox().minY + 0.5;
            worldServer.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX, d4, this.posZ, (int)(1.0F + this.width * 20.0F), (double)this.width, 0.0, (double)this.width, (double)0.2F, new int[0]);
            worldServer.spawnParticle(EnumParticleTypes.WATER_WAKE, this.posX, d4, this.posZ, (int)(1.0F + this.width * 20.0F), (double)this.width, 0.0, (double)this.width, (double)0.2F, new int[0]);
            this.ticksCatchable = MathHelper.getInt(this.rand, 20, 40);
         }

         return;
      }

      if (this.ticksCatchableDelay > 0) {
         this.ticksCatchableDelay -= n;
         float f = 0.15F;
         if (this.ticksCatchableDelay < 20) {
            f = (float)((double)f + (double)(20 - this.ticksCatchableDelay) * 0.05);
         } else if (this.ticksCatchableDelay < 40) {
            f = (float)((double)f + (double)(40 - this.ticksCatchableDelay) * 0.02);
         } else if (this.ticksCatchableDelay < 60) {
            f = (float)((double)f + (double)(60 - this.ticksCatchableDelay) * 0.01);
         }

         if (this.rand.nextFloat() < f) {
            float f6 = MathHelper.nextFloat(this.rand, 0.0F, 360.0F) * ((float)Math.PI / 180);
            float f7 = MathHelper.nextFloat(this.rand, 25.0F, 60.0F);
            double d5 = this.posX + (double)(MathHelper.sin(f6) * f7 * 0.1F);
            double d6 = (float)MathHelper.floor(this.getEntityBoundingBox().minY) + 1.0F;
            double d7 = this.posZ + (double)(MathHelper.cos(f6) * f7 * 0.1F);
            IBlockState iBlockState = worldServer.getBlockState(new BlockPos((int)d5, (int)d6 - 1, (int)d7));
            if (iBlockState.getMaterial() == Material.WATER) {
               worldServer.spawnParticle(EnumParticleTypes.WATER_SPLASH, d5, d6, d7, 2 + this.rand.nextInt(2), (double)0.1F, 0.0, (double)0.1F, 0.0, new int[0]);
            }
         }

         if (this.ticksCatchableDelay > 0) {
            return;
         }

         this.fishApproachAngle = MathHelper.nextFloat(this.rand, 0.0F, 360.0F);
         this.fishTravelCountdown = MathHelper.getInt(this.rand, 20, 80);
         return;
      }

      this.ticksCatchableDelay = MathHelper.getInt(this.rand, 100, 600);
      this.ticksCatchableDelay -= this.lureSpeed * 20 * 5;
   }

   protected boolean isValidTarget(Entity entity) {
      return entity.canBeCollidedWith() || entity instanceof EntityItem;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbt) {
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbt) {
   }

   public int getRodDamage() {
      if (this.world.isRemote || this.getLuna() == null) {
         return 0;
      }

      int i = 0;
      ItemFishedEvent var2_2 = null;
      if (this.hookedEntity != null) {
         this.bringInHookedEntity();
         this.world.setEntityState(this, (byte)31);
         i = this.hookedEntity instanceof EntityItem ? 3 : 5;
      }

      if (this.ticksCatchable > 0) {
         LootContext.Builder builder = new LootContext.Builder((WorldServer)this.world);
         List<ItemStack> list = this.world.getLootTableManager().getLootTableFromLocation(LootTableList.GAMEPLAY_FISHING).generateLootForPools(this.rand, builder.build());
         for (ItemStack itemStack : list) {
            LunaEntity lunaEntity = this.getLuna();
            lunaEntity.setCaughtItem(itemStack);
         }
         this.ticksCatchable = 9999;
         i = 1;
      }

      if (this.inGround) {
         i = 2;
      }

      return var2_2 == null ? i : var2_2.getRodDamage();
   }

   protected void bringInHookedEntity() {
      LunaEntity lunaEntity = this.getLuna();
      if (lunaEntity != null) {
         double d = lunaEntity.posX - this.posX;
         double d5 = lunaEntity.posY - this.posY;
         double d6 = lunaEntity.posZ - this.posZ;
         double d7 = 0.1;
         this.hookedEntity.motionX += d * 0.1;
         this.hookedEntity.motionY += d5 * 0.1;
         this.hookedEntity.motionZ += d6 * 0.1;
      }
   }

   @Override
   protected boolean canTriggerWalking() {
      return false;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
   }

   @Override
   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      return null;
   }

   static enum a {
      FLYING,
      HOOKED_IN_ENTITY,
      BOBBING;
   }
}
