package com.trolmastercard.sexmod.client.gui;

import com.trolmastercard.sexmod.entity.LunaEntity;
import com.trolmastercard.sexmod.item.GirlEquipmentSlot;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

public class LunaEquipmentContainer extends Container {
   LunaEntity luna;
   public Slot[] equipmentSlots;
   public UUID sessionId;
   // BUG (suspected): entries are never removed from OPEN_CONTAINERS (memory leak; multiple containers may share a sessionId).
   public static List<LunaEquipmentContainer> OPEN_CONTAINERS = new ArrayList<>();

   public LunaEquipmentContainer(LunaEntity lunaEntity, InventoryPlayer inventoryPlayer, UUID uuid) {
      this.sessionId = uuid;
      OPEN_CONTAINERS.add(this);
      if (lunaEntity.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, EnumFacing.NORTH)) {
         IItemHandler iItemHandler = lunaEntity.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, EnumFacing.NORTH);
         this.luna = lunaEntity;
         this.equipmentSlots = new Slot[]{
            new GirlEquipmentSlot(GirlEquipmentSlot.b.WEAPON, iItemHandler, GirlEquipmentSlot.b.WEAPON.id, 41, 60),
            new GirlEquipmentSlot(GirlEquipmentSlot.b.BOW, iItemHandler, GirlEquipmentSlot.b.BOW.id, 59, 60),
            new GirlEquipmentSlot(GirlEquipmentSlot.b.HELMET, iItemHandler, GirlEquipmentSlot.b.HELMET.id, 81, 60),
            new GirlEquipmentSlot(GirlEquipmentSlot.b.CHEST_PLATE, iItemHandler, GirlEquipmentSlot.b.CHEST_PLATE.id, 100, 60),
            new GirlEquipmentSlot(GirlEquipmentSlot.b.PANTS, iItemHandler, GirlEquipmentSlot.b.PANTS.id, 119, 60),
            new GirlEquipmentSlot(GirlEquipmentSlot.b.SHOES, iItemHandler, GirlEquipmentSlot.b.SHOES.id, 138, 60),
            new GirlEquipmentSlot(GirlEquipmentSlot.b.ROD, iItemHandler, GirlEquipmentSlot.b.ROD.id, 22, 60)
         };
         ArrayList<Slot> list2 = new ArrayList();

         for (int i = 0; i < 3; i++) {
            int i4 = 0;

            while (i4 < 9) {
               list2.add(new Slot(inventoryPlayer, i4 + i * 9 + 9, 8 + i4 * 18, 84 + i * 18));
               i4++;
            }

         }

         int i5 = 0;

         while (i5 < 9) {
            list2.add(new Slot(inventoryPlayer, i5, 8 + i5 * 18, 142));
            i5++;
         }

         for (Slot var9 : this.equipmentSlots) {
            this.addSlotToContainer(var9);
         }

         for (Slot var16 : list2) {
            this.addSlotToContainer(var16);
         }
      }
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
      ItemStack itemStack = ItemStack.EMPTY;
      Slot slot = (Slot)this.inventorySlots.get(n);
      if (slot != null && slot.getHasStack()) {
         ItemStack itemStack2 = slot.getStack();
         itemStack = itemStack2.copy();
         int i = this.inventorySlots.size() - entityPlayer.inventory.mainInventory.size();
         if (n < i) {
            if (!this.mergeItemStack(itemStack2, i, this.inventorySlots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.mergeItemStack(itemStack2, 0, i, false)) {
            return ItemStack.EMPTY;
         }

         if (itemStack2.getCount() == 0) {
            slot.putStack(ItemStack.EMPTY);
         } else {
            slot.onSlotChanged();
         }

         slot.onTake(entityPlayer, itemStack2);
      }

      return itemStack;
   }

   @Override
   public void putStackInSlot(int i, ItemStack itemStack) {
      super.putStackInSlot(i, itemStack);
   }

   @Override
   public boolean canInteractWith(EntityPlayer player) {
      return true;
   }

   @Override
   public void onContainerClosed(EntityPlayer player) {
      super.onContainerClosed(player);
   }

}
