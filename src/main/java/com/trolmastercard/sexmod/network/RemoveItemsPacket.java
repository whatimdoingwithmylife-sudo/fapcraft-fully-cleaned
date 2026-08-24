package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class RemoveItemsPacket implements IMessage {
   boolean isValid = false;
   UUID playerUuid;
   ItemStack itemToRemove;

   public RemoveItemsPacket() {
   }

   public RemoveItemsPacket(UUID uuid, ItemStack itemStack) {
      this.playerUuid = uuid;
      this.itemToRemove = itemStack;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.playerUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.itemToRemove = ByteBufUtils.readItemStack(byteBuf);
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.playerUuid.toString());
      ByteBufUtils.writeItemStack(byteBuf, this.itemToRemove);
   }

   public static class Handler implements IMessageHandler<RemoveItemsPacket, IMessage> {
      public IMessage onMessage(RemoveItemsPacket removeItemsPacket, MessageContext messageContext) {
         if (!removeItemsPacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("recieved an unvalid message @RemoveItems :(");
            return null;
         }
         // BUGFIX (security): sender-trust — payment items are now removed from the
         // VERIFIED sender's inventory, not whichever player the packet names.
         EntityPlayerMP verifiedSender = messageContext.getServerHandler().player;
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            InventoryPlayer inventoryPlayer = verifiedSender.inventory;
            for (int i = 0; i < inventoryPlayer.getSizeInventory(); ++i) {
               ItemStack itemStack = inventoryPlayer.getStackInSlot(i);
               // BUGFIX: skip empty slots before comparing items (was: NPE on empty slot).
               if (!itemStack.isEmpty() && itemStack.getItem().equals(removeItemsPacket.itemToRemove.getItem())) {
                  itemStack.shrink(removeItemsPacket.itemToRemove.getCount());
                  break;
               }
            }
         });
         return null;
      }

   }
}
