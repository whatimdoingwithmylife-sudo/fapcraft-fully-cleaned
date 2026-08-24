package com.trolmastercard.sexmod.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.world.World;
import net.minecraftforge.items.ItemStackHandler;

public abstract class InventoryGirlEntity extends GirlEntity implements IInventory {
   public static final DataParameter<Boolean> HAS_CHEST = EntityDataManager.createKey(GirlEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(111);
   public ItemStackHandler chestInventory = new ItemStackHandler(27);

   protected InventoryGirlEntity(World world) {
      super(world);
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.syncedData.register(HAS_CHEST, false);
   }

   @Override
   public int getSizeInventory() {
      return 27;
   }

   @Override
   public boolean isEmpty() {
      return false;
   }

   @Override
   public ItemStack getStackInSlot(int i) {
      if (i >= this.chestInventory.getSlots()) {
         return ItemStack.EMPTY;
      }

      return this.chestInventory.getStackInSlot(i);
   }

   @Override
   public ItemStack decrStackSize(int i, int i3) {
      return this.chestInventory.extractItem(i, i3, false);
   }

   @Override
   public ItemStack removeStackFromSlot(int i) {
      return this.chestInventory.extractItem(i, this.chestInventory.getStackInSlot(i).getCount(), false);
   }

   @Override
   public void setInventorySlotContents(int i, ItemStack itemStack) {
      this.chestInventory.setStackInSlot(i, itemStack);
   }

   @Override
   public int getInventoryStackLimit() {
      return 64;
   }

   @Override
   public void markDirty() {
   }

   @Override
   public boolean isUsableByPlayer(EntityPlayer player) {
      return true;
   }

   @Override
   public void openInventory(EntityPlayer player) {
   }

   @Override
   public void closeInventory(EntityPlayer player) {
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return true;
   }

   @Override
   public int getField(int i) {
      return i;
   }

   @Override
   public void setField(int i, int i3) {
   }

   @Override
   public int getFieldCount() {
      return 0;
   }

   @Override
   public void clear() {
   }

}
