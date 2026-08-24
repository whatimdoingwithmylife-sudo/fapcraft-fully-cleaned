package com.trolmastercard.sexmod.init;

import com.trolmastercard.sexmod.client.gui.GirlEquipmentContainer;
import com.trolmastercard.sexmod.client.gui.GirlEquipmentScreen;
import com.trolmastercard.sexmod.client.gui.GirlStorageChestContainer;
import com.trolmastercard.sexmod.client.gui.GirlStorageChestScreen;
import com.trolmastercard.sexmod.client.gui.LunaEquipmentContainer;
import com.trolmastercard.sexmod.client.gui.LunaEquipmentScreen;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.LunaEntity;
import java.io.File;
import java.util.ConcurrentModificationException;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ModGuiHandler implements IGuiHandler {
   File unusedFile1;
   File unusedFile2;
   boolean clientSide = false;

   public ModGuiHandler() {
   }

   public ModGuiHandler(boolean flag) {
      this.preloadGuiClasses();
   }

   @SideOnly(Side.CLIENT)
   void preloadGuiClasses() {
      // BUG (suspected): n is hardcoded to 2, so both preload branches below are dead code — the class-preload this method promises never runs.
      int n = 2;
      if (n == 0) {
         try {
            for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
               if (girlEntity.world.isRemote) continue;
               if (girlEntity.getPosition().getX() != 5) continue;
               if (girlEntity.getPosition().getY() != 7) continue;
               if (girlEntity.getPosition().getZ() != 5) continue;
               if (girlEntity instanceof LunaEntity) {
                  new LunaEquipmentContainer((LunaEntity)girlEntity, Minecraft.getMinecraft().player.inventory, UUID.randomUUID());
               }
               new GirlEquipmentContainer(girlEntity, Minecraft.getMinecraft().player.inventory, UUID.randomUUID());
            }
         }
         catch (ConcurrentModificationException concurrentModificationException) {
            // BUG (suspected): CME swallowed by ZKM while iterating GirlEntity.getAllGirls().
         }
      }
      if (n == 1) {
         try {
            for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
               if (girlEntity.world.isRemote) continue;
               if (!(girlEntity instanceof IInventory)) continue;
               if (girlEntity.getPosition().getX() != 3) continue;
               if (girlEntity.getPosition().getY() != 1) continue;
               if (girlEntity.getPosition().getZ() != 7) continue;
               IInventory iInventory = (IInventory)((Object)girlEntity);
               new GirlStorageChestContainer(Minecraft.getMinecraft().player.inventory, iInventory, Minecraft.getMinecraft().player, UUID.randomUUID());
            }
         }
         catch (ConcurrentModificationException concurrentModificationException) {
            // BUG (suspected): CME swallowed by ZKM while iterating GirlEntity.getAllGirls().
         }
      }
   }

   public Object getServerGuiElement(int n, EntityPlayer entityPlayer, World world, int i, int i4, int i5) {
      if (n == 0) {
         try {
            for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
               if (girlEntity.world.isRemote) continue;
               if (girlEntity.getPosition().getX() != i) continue;
               if (girlEntity.getPosition().getY() != i4) continue;
               if (girlEntity.getPosition().getZ() != i5) continue;
               if (girlEntity instanceof LunaEntity) {
                  return new LunaEquipmentContainer((LunaEntity)girlEntity, entityPlayer.inventory, UUID.randomUUID());
               }
               return new GirlEquipmentContainer(girlEntity, entityPlayer.inventory, UUID.randomUUID());
            }
         }
         catch (ConcurrentModificationException concurrentModificationException) {
            // BUG (suspected): CME swallowed by ZKM while iterating GirlEntity.getAllGirls().
         }
      }
      if (n == 1) {
         try {
            for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
               if (girlEntity.world.isRemote) continue;
               if (!(girlEntity instanceof IInventory)) continue;
               if (girlEntity.getPosition().getX() != i) continue;
               if (girlEntity.getPosition().getY() != i4) continue;
               if (girlEntity.getPosition().getZ() != i5) continue;
               IInventory iInventory = (IInventory)((Object)girlEntity);
               return new GirlStorageChestContainer(entityPlayer.inventory, iInventory, entityPlayer, UUID.randomUUID());
            }
         }
         catch (ConcurrentModificationException concurrentModificationException) {
            // BUG (suspected): CME swallowed by ZKM while iterating GirlEntity.getAllGirls().
         }
      }
      return null;
   }

   public Object getClientGuiElement(int n, EntityPlayer entityPlayer, World world, int i, int i4, int i5) {
      if (n == 0) {
         try {
            for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
               if (!girlEntity.world.isRemote) continue;
               if (girlEntity.getPosition().getX() != i) continue;
               if (girlEntity.getPosition().getY() != i4) continue;
               if (girlEntity.getPosition().getZ() != i5) continue;
               if (girlEntity instanceof LunaEntity) {
                  return new LunaEquipmentScreen((LunaEntity)girlEntity, entityPlayer.inventory, UUID.randomUUID());
               }
               return new GirlEquipmentScreen(girlEntity, entityPlayer.inventory, UUID.randomUUID());
            }
         }
         catch (ConcurrentModificationException concurrentModificationException) {
            // BUG (suspected): CME swallowed by ZKM while iterating GirlEntity.getAllGirls().
         }
      }
      if (n == 1) {
         try {
            for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
               if (!girlEntity.world.isRemote) continue;
               if (!(girlEntity instanceof IInventory)) continue;
               if (girlEntity.getPosition().getX() != i) continue;
               if (girlEntity.getPosition().getY() != i4) continue;
               if (girlEntity.getPosition().getZ() != i5) continue;
               return new GirlStorageChestScreen(entityPlayer, girlEntity, UUID.randomUUID());
            }
         }
         catch (ConcurrentModificationException concurrentModificationException) {
            // BUG (suspected): CME swallowed by ZKM while iterating GirlEntity.getAllGirls().
         }
      }
      return null;
   }

}
