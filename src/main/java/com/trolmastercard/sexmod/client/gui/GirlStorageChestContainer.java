package com.trolmastercard.sexmod.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class GirlStorageChestContainer extends Container {
   private final IInventory chestInventory;
   private final int chestRows;
   // BUG (suspected): entries are never removed from OPEN_CONTAINERS (memory leak; multiple containers may share a sessionId).
   public static List<GirlStorageChestContainer> OPEN_CONTAINERS = new ArrayList<>();
   public UUID sessionId;

   public GirlStorageChestContainer(IInventory iInventory, IInventory iInventory2, EntityPlayer player, UUID uuid) {
      this.sessionId = uuid;
      OPEN_CONTAINERS.add(this);
      this.chestInventory = iInventory2;
      iInventory2.openInventory(player);
      this.chestRows = 3;
      byte value = -18;

      for (int i = 0; i < 3; i++) {
         int i6 = 0;

         while (i6 < 9) {
            this.addSlotToContainer(new Slot(iInventory2, i6 + i * 9, 8 + i6 * 18, 18 + i * 18));
            i6++;
         }

      }

      for (int i7 = 0; i7 < 3; i7++) {
         int i8 = 0;

         while (i8 < 9) {
            this.addSlotToContainer(new Slot(iInventory, i8 + i7 * 9 + 9, 8 + i8 * 18, 103 + i7 * 18 + value));
            i8++;
         }

      }

      int i9 = 0;

      while (i9 < 9) {
         this.addSlotToContainer(new Slot(iInventory, i9, 8 + i9 * 18, 161 + value));
         i9++;
      }

   }

   @Override
   public boolean canInteractWith(EntityPlayer player) {
      return this.chestInventory.isUsableByPlayer(player);
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
      ItemStack itemStack = ItemStack.EMPTY;
      Slot slot = (Slot)this.inventorySlots.get(n);
      if (slot != null && slot.getHasStack()) {
         ItemStack itemStack2 = slot.getStack();
         itemStack = itemStack2.copy();
         if (n < this.chestRows * 9) {
            if (!this.mergeItemStack(itemStack2, this.chestRows * 9, this.inventorySlots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.mergeItemStack(itemStack2, 0, this.chestRows * 9, false)) {
            return ItemStack.EMPTY;
         }

         if (itemStack2.isEmpty()) {
            slot.putStack(ItemStack.EMPTY);
         } else {
            slot.onSlotChanged();
         }
      }

      return itemStack;
   }

   @Override
   public void onContainerClosed(EntityPlayer player) {
      super.onContainerClosed(player);
      this.chestInventory.closeInventory(player);
   }

   public IInventory getChestInventory() {
      return this.chestInventory;
   }

}
