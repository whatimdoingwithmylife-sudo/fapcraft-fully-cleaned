package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.custommodel.CustomModelBone;
import java.util.ArrayList;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.MatrixStack;

public class CustomModelEntity extends EntityLivingBase implements IAnimatable {
   static final float MAX_RENDER_DISTANCE_SQ = 11000.0F;
   public static final DataParameter<String> OWNER_UUID = EntityDataManager.createKey(CustomModelEntity.class, DataSerializers.STRING)
      .getSerializer()
      .createKey(101);
   public static final DataParameter<String> MODEL_NAME = EntityDataManager.createKey(CustomModelEntity.class, DataSerializers.STRING)
      .getSerializer()
      .createKey(102);
   AnimationFactory animationFactory = new AnimationFactory(this);
   public boolean hasDirectBone = false;
   public MatrixStack matrixStack = new MatrixStack();
   public CustomModelBone directBone = null;

   public CustomModelEntity(World world) {
      super(world);
      this.width = 0.1F;
      this.height = 0.1F;
   }

   public CustomModelEntity(World world, UUID uuid, String string) {
      this(world);
      this.dataManager.set(OWNER_UUID, uuid.toString());
      this.dataManager.set(MODEL_NAME, string);
   }

   public static CustomModelEntity createWithDirectBone(World world, UUID uuid, CustomModelBone customModelBone) {
      CustomModelEntity customModelEntity = new CustomModelEntity(world);
      customModelEntity.getDataManager().set(OWNER_UUID, uuid.toString());
      customModelEntity.hasDirectBone = true;
      customModelEntity.directBone = customModelBone;
      return customModelEntity;
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dataManager.register(OWNER_UUID, "");
      this.dataManager.register(MODEL_NAME, "");
   }

   @Override
   public AxisAlignedBB getRenderBoundingBox() {
      BlockPos blockPos = this.getPosition();
      Vec3i vec3i = new Vec3i(0.5, 0.5, 0.5);
      return new AxisAlignedBB(blockPos.subtract(vec3i), blockPos.add(vec3i));
   }

   @SideOnly(Side.CLIENT)
   @Override
   public boolean isInRangeToRender3d(double d, double d8, double d9) {
      double d10 = this.posX - d;
      double d11 = this.posY - d8;
      double d12 = this.posZ - d9;
      double d13 = d10 * d10 + d11 * d11 + d12 * d12;
      return this.isInRangeToRenderDist(d13);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public boolean isInRangeToRenderDist(double d) {
      if (d < 11000.0) {
         return true;
      }

      return false;
   }

   @Nullable
   public UUID getOwnerUuid() {
      String string = this.dataManager.get(OWNER_UUID);

      if ("".equals(string)) {
         return null;
      }

      return UUID.fromString(string);
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      if (damageSource != DamageSource.OUT_OF_WORLD) {
         return false;
      }

      return super.attackEntityFrom(damageSource, f);
   }

   @Nullable
   public String getModelName() {
      String string = this.dataManager.get(MODEL_NAME);

      return "".equals(string) ? null : string;

   }

   @Override
   public boolean canBePushed() {
      return false;
   }

   @Override
   public boolean canBeCollidedWith() {
      return false;
   }

   @Override
   public void onDeath(DamageSource damageSource) {
      super.onDeath(damageSource);
   }

   @Override
   public AnimationFactory getFactory() {
      return this.animationFactory;
   }

   @Override
   public void registerControllers(AnimationData animationData) {
   }

   @Override
   public Iterable<ItemStack> getArmorInventoryList() {
      return new ArrayList<>();
   }

   @Override
   public ItemStack getItemStackFromSlot(EntityEquipmentSlot entityEquipmentSlot) {
      return ItemStack.EMPTY;
   }

   @Override
   public void setItemStackToSlot(EntityEquipmentSlot entityEquipmentSlot, ItemStack itemStack) {
   }

   @Override
   public EnumHandSide getPrimaryHand() {
      return EnumHandSide.LEFT;
   }

}
