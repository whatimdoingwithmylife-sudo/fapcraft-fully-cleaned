package com.trolmastercard.sexmod.item;

import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;

public class GirlEquipmentSlot extends SlotItemHandler {
   GirlEquipmentSlot.b slotType;

   public GirlEquipmentSlot(GirlEquipmentSlot.b value, IItemHandler iItemHandler, int i, int i4, int i5) {
      super(iItemHandler, i, i4, i5);
      this.slotType = value;
   }

   public static boolean isValidForSlot(ItemStack itemStack, int i) {
      return isValidForSlot(itemStack, GirlEquipmentSlot.b.a(i));
   }

   public boolean isItemValid(ItemStack itemStack) {
      return isValidForSlot(itemStack, this.slotType);
   }

   static boolean isValidForSlot(ItemStack itemStack, GirlEquipmentSlot.b slotType) {
      Item item = itemStack.getItem();
      switch (slotType) {
         case WEAPON:
            return item instanceof ItemSword || item instanceof ItemTool;
         case BOW:
            return item instanceof ItemBow;
         case HELMET:
            return item instanceof ItemArmor && ((ItemArmor)item).armorType == EntityEquipmentSlot.HEAD;
         case CHEST_PLATE:
            return item instanceof ItemArmor && ((ItemArmor)item).armorType == EntityEquipmentSlot.CHEST;
         case PANTS:
            return item instanceof ItemArmor && ((ItemArmor)item).armorType == EntityEquipmentSlot.LEGS;
         case SHOES:
            return item instanceof ItemArmor && ((ItemArmor)item).armorType == EntityEquipmentSlot.FEET;
         case ROD:
            return item instanceof ItemFishingRod;
         default:
            return false;
      }
   }

   public static enum b {
      WEAPON(0),
      BOW(1),
      HELMET(2),
      CHEST_PLATE(3),
      PANTS(4),
      SHOES(5),
      ROD(6);

      public int id;

      public static GirlEquipmentSlot.b a(int i) {
         try {
            switch (i) {
               case 0:
                  return WEAPON;
               case 1:
                  return BOW;
               case 2:
                  return HELMET;
               case 3:
                  return CHEST_PLATE;
               case 4:
                  return PANTS;
               case 5:
                  return SHOES;
               case 6:
                  return ROD;
            }
         } catch (NullPointerException nullPointerException) {
            throw a(nullPointerException);
         }

         throw new NullPointerException("Girls don't have a slot nr. " + i);
      }

      private b(int i) {
         this.id = i;
      }

      private static NullPointerException a(NullPointerException nullPointerException) {
         return nullPointerException;
      }
   }
}
