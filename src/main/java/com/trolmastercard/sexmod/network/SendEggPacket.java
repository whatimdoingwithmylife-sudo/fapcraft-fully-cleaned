package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.EyeAndKoboldColor;
import com.trolmastercard.sexmod.entity.tribe.TribeManager;
import com.trolmastercard.sexmod.item.ItemKoboldEgg;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class SendEggPacket implements IMessage {
   boolean isValid;

   public void fromBytes(ByteBuf byteBuf) {
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
   }

   public static class Handler implements IMessageHandler<SendEggPacket, IMessage> {
      public IMessage onMessage(SendEggPacket sendEggPacket, MessageContext messageContext) {
         if (!sendEggPacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("received an invalid Message @SendEgg :(");
            return null;
         }
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
               EntityPlayerMP entityPlayerMP = messageContext.getServerHandler().player;
               UUID uUID = TribeManager.getTribeIdForPlayer(entityPlayerMP.getPersistentID());
                if (uUID == null) {
                    return;
                }

               EyeAndKoboldColor eyeAndKoboldColor = TribeManager.getTribeColor(uUID);
               ItemStack itemStack = new ItemStack(ItemKoboldEgg.INSTANCE, 1, eyeAndKoboldColor.getWoolMeta());
               NBTTagCompound nBTTagCompound = itemStack.getTagCompound();
               if (nBTTagCompound == null) {
                   nBTTagCompound = new NBTTagCompound();
               }
               nBTTagCompound.setString("tribeID", uUID.toString());
               itemStack.setTagCompound(nBTTagCompound);
               entityPlayerMP.inventory.addItemStackToInventory(itemStack);
           });
           return null;
       }

   }
}
