package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.LunaEntity;
import com.trolmastercard.sexmod.entity.NpcGirlEntity;
import java.util.ArrayList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;
import com.trolmastercard.sexmod.entity.InventoryGirlEntity;

public class UploadInventoryToServerPacket implements IMessage {
   boolean isValid = false;
   ItemStack[] inventoryStacks;
   UUID girlUuid;
   UUID playerUuid;

   public UploadInventoryToServerPacket() {
   }

   public UploadInventoryToServerPacket(UUID uuid, UUID uuid2, ItemStack[] itemStackArray) {
      this.girlUuid = uuid;
      this.inventoryStacks = itemStackArray;
      this.playerUuid = uuid2;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.playerUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      int i = byteBuf.readInt();
      this.inventoryStacks = new ItemStack[i];
      int i2 = 0;

      while (i2 < i) {
         this.inventoryStacks[i2] = ByteBufUtils.readItemStack(byteBuf);
         i2++;
      }

      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid.toString());
      ByteBufUtils.writeUTF8String(byteBuf, this.playerUuid.toString());
      byteBuf.writeInt(this.inventoryStacks.length);

      for (ItemStack var5 : this.inventoryStacks) {
         ByteBufUtils.writeItemStack(byteBuf, var5);
      }
   }

   public static class Handler implements IMessageHandler<UploadInventoryToServerPacket, IMessage> {
      public IMessage onMessage(UploadInventoryToServerPacket uploadInventoryToServerPacket, MessageContext messageContext) {
         if (!uploadInventoryToServerPacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("received an invalid message @UploadInventoryToServer :(");
            return null;
         }
         // BUGFIX (security): sender-trust — the uploaded inventory is now applied to
         // the VERIFIED sender's inventory, not whichever player the packet names.
         // Also validates the array length before indexing up to [42].
         EntityPlayerMP verifiedSender = messageContext.getServerHandler().player;
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            ArrayList<GirlEntity> arrayList = GirlEntity.getGirlsByUuid(uploadInventoryToServerPacket.girlUuid);
            for (GirlEntity girlEntity : arrayList) {
               if (girlEntity.world.isRemote) {
                  continue;
               }
               InventoryPlayer inventoryPlayer = verifiedSender.inventory;
               // BUGFIX: length validation — a short array from a modified client previously threw AIOOBE.
               if (uploadInventoryToServerPacket.inventoryStacks != null && uploadInventoryToServerPacket.inventoryStacks.length >= 43) {
                  for (int i = 0; i < 36; ++i) {
                     inventoryPlayer.setInventorySlotContents(i, uploadInventoryToServerPacket.inventoryStacks[i]);
                  }
                  if (girlEntity instanceof LunaEntity) {
                     NpcGirlEntity npcGirlEntity = (NpcGirlEntity)girlEntity;
                     npcGirlEntity.equipmentInventory.setStackInSlot(0, uploadInventoryToServerPacket.inventoryStacks[36]);
                     npcGirlEntity.equipmentInventory.setStackInSlot(1, uploadInventoryToServerPacket.inventoryStacks[37]);
                     npcGirlEntity.equipmentInventory.setStackInSlot(2, uploadInventoryToServerPacket.inventoryStacks[38]);
                     npcGirlEntity.equipmentInventory.setStackInSlot(3, uploadInventoryToServerPacket.inventoryStacks[39]);
                     npcGirlEntity.equipmentInventory.setStackInSlot(4, uploadInventoryToServerPacket.inventoryStacks[40]);
                     npcGirlEntity.equipmentInventory.setStackInSlot(5, uploadInventoryToServerPacket.inventoryStacks[41]);
                     npcGirlEntity.equipmentInventory.setStackInSlot(6, uploadInventoryToServerPacket.inventoryStacks[42]);
                  } else if (girlEntity instanceof NpcGirlEntity) {
                     NpcGirlEntity npcGirlEntity = (NpcGirlEntity)girlEntity;
                     npcGirlEntity.equipmentInventory.setStackInSlot(0, uploadInventoryToServerPacket.inventoryStacks[36]);
                     npcGirlEntity.equipmentInventory.setStackInSlot(1, uploadInventoryToServerPacket.inventoryStacks[37]);
                     npcGirlEntity.equipmentInventory.setStackInSlot(2, uploadInventoryToServerPacket.inventoryStacks[38]);
                     npcGirlEntity.equipmentInventory.setStackInSlot(3, uploadInventoryToServerPacket.inventoryStacks[39]);
                     npcGirlEntity.equipmentInventory.setStackInSlot(4, uploadInventoryToServerPacket.inventoryStacks[40]);
                     npcGirlEntity.equipmentInventory.setStackInSlot(5, uploadInventoryToServerPacket.inventoryStacks[41]);
                  }
                  if (girlEntity instanceof InventoryGirlEntity) {
                     InventoryGirlEntity inventoryGirlEntity = (InventoryGirlEntity)girlEntity;
                     for (int i = 0; i < 27; ++i) {
                        inventoryGirlEntity.chestInventory.setStackInSlot(i, uploadInventoryToServerPacket.inventoryStacks[i + 36]);
                     }
                  }
               }
            }
         });
         return null;
      }

   }
}
