package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.entity.ai.GirlCombatAI;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.network.OpenEquipmentGuiPacket;
import com.trolmastercard.sexmod.network.SendCompanionHomePacket;
import com.trolmastercard.sexmod.network.SetNewHomePacket;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import java.util.List;
import com.trolmastercard.sexmod.ModConstants;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;

public abstract class NpcGirlEntity extends GirlEntity {
   public int attackTransformVariant = 1;
   public int heldItemRotationX;
   public int attackItemRotationX = 0;
   public int bowItemRotationX;
   public Vec3d attackItemOffset = Vec3d.ZERO;
   public boolean downed;
   public ItemStackHandler equipmentInventory = new ItemStackHandler(7);
   public static final DataParameter<ItemStack> MAIN_HAND_ITEM = EntityDataManager.createKey(NpcGirlEntity.class, DataSerializers.ITEM_STACK)
      .getSerializer()
      .createKey(117);
   public static final DataParameter<ItemStack> OFF_HAND_ITEM = EntityDataManager.createKey(NpcGirlEntity.class, DataSerializers.ITEM_STACK)
      .getSerializer()
      .createKey(116);
   public static final DataParameter<ItemStack> HELMET_ITEM = EntityDataManager.createKey(NpcGirlEntity.class, DataSerializers.ITEM_STACK)
      .getSerializer()
      .createKey(115);
   public static final DataParameter<ItemStack> CHEST_ITEM = EntityDataManager.createKey(NpcGirlEntity.class, DataSerializers.ITEM_STACK)
      .getSerializer()
      .createKey(114);
   public static final DataParameter<ItemStack> LEGS_ITEM = EntityDataManager.createKey(NpcGirlEntity.class, DataSerializers.ITEM_STACK)
      .getSerializer()
      .createKey(113);
   public static final DataParameter<ItemStack> BOOTS_ITEM = EntityDataManager.createKey(NpcGirlEntity.class, DataSerializers.ITEM_STACK)
      .getSerializer()
      .createKey(112);
   public static final DataParameter<Integer> ATTACK_STATE = EntityDataManager.createKey(NpcGirlEntity.class, DataSerializers.VARINT)
      .getSerializer()
      .createKey(111);

   protected NpcGirlEntity(World world) {
      super(world);
      if (this.equipmentInventory.getStackInSlot(0) == ItemStack.EMPTY) {
         this.equipmentInventory.setStackInSlot(0, new ItemStack(Items.IRON_SWORD));
      }

      if (this.equipmentInventory.getStackInSlot(1) == ItemStack.EMPTY) {
         this.equipmentInventory.setStackInSlot(1, new ItemStack(Items.BOW));
      }

   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.syncedData.register(ATTACK_STATE, 0);
      this.syncedData.register(MAIN_HAND_ITEM, ItemStack.EMPTY);
      this.syncedData.register(OFF_HAND_ITEM, ItemStack.EMPTY);
      this.syncedData.register(HELMET_ITEM, ItemStack.EMPTY);
      this.syncedData.register(CHEST_ITEM, ItemStack.EMPTY);
      this.syncedData.register(LEGS_ITEM, ItemStack.EMPTY);
      this.syncedData.register(BOOTS_ITEM, ItemStack.EMPTY);
   }

   @Override
   protected void initEntityAI() {
      super.initEntityAI();
      this.tasks.addTask(1, new GirlCombatAI(this));
   }

   public void onNewHomeSet() {
   }

   @Override
   public void updateAITasks() {
      super.updateAITasks();
      if (this.ticksExisted % 80 == 0 && this.getHealth() != this.getMaxHealth()) {
         if (this.hasMaster()) {
            List<EntityMob> list = this.world.getEntitiesWithinAABB(
               EntityMob.class, new AxisAlignedBB(new BlockPos(this.posX - 7.0, this.posY - 1.0, this.posZ - 7.0), new BlockPos(this.posX + 7.0, this.posY + 1.0, this.posZ + 7.0))
            );
            int i = list.isEmpty() ? 4 : 1;
            this.heal(i);
            ((WorldServer)this.world)
               .spawnParticle(
                  EnumParticleTypes.HEART, false, this.posX, this.posY + 1.0 + ModConstants.RANDOM.nextDouble(), this.posZ, i, 1.0, 1.0, 1.0, ModConstants.RANDOM.nextGaussian(), new int[0]
               );
         } else {
            this.heal(1.0F);
         }
      }

      if (this.downed && !this.hasMaster()) {
         this.downed = false;
      }

      this.syncedData.set(HAND_STATES, (byte)1);
      this.syncedData.set(MAIN_HAND_ITEM, this.equipmentInventory.getStackInSlot(0));
      this.syncedData.set(OFF_HAND_ITEM, this.equipmentInventory.getStackInSlot(1));
      this.syncedData.set(HELMET_ITEM, this.equipmentInventory.getStackInSlot(2));
      this.syncedData.set(CHEST_ITEM, this.equipmentInventory.getStackInSlot(3));
      this.syncedData.set(LEGS_ITEM, this.equipmentInventory.getStackInSlot(4));
      this.syncedData.set(BOOTS_ITEM, this.equipmentInventory.getStackInSlot(5));
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void onActionMenuClick(String string, UUID uuid) {
      if ("action.names.followme".equals(string)) {
         this.sendDataParameterChange("master", uuid.toString());
         return;
      }

      if ("action.names.stopfollowme".equals(string)) {
         this.resetMasterState();
         return;
      }

      if ("action.names.equipment".equals(string)) {
         EntityPlayerSP playerSp = Minecraft.getMinecraft().player;
         ModNetwork.network.sendToServer(new OpenEquipmentGuiPacket(this.getGirlUuid(), playerSp.getPersistentID()));
      } else {
         if ("action.names.gohome".equals(string)) {
            this.resetMasterState();
            ModNetwork.network.sendToServer(new SendCompanionHomePacket(this.getGirlUuid()));
            return;
         }

         if ("action.names.setnewhome".equals(string)) {
            this.onNewHomeSet();
            ModNetwork.network.sendToServer(new SetNewHomePacket(this.getGirlUuid(), new Vec3d(this.getPosition())));
         }

      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbt) {
      nbt.setTag("inventory", this.equipmentInventory.serializeNBT());
      super.writeEntityToNBT(nbt);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.equipmentInventory.deserializeNBT(nbt.getCompoundTag("inventory"));
   }

   public boolean hasCapability(Capability<?> capability, EnumFacing enumFacing) {
      return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(capability, enumFacing);
   }

   public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
      if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
         return (T)this.equipmentInventory;
      }

      return (T)super.getCapability(capability, facing);
   }

}
