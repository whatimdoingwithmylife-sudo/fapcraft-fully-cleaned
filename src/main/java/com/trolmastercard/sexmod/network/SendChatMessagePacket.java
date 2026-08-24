package com.trolmastercard.sexmod.network;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.init.ModNetwork;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class SendChatMessagePacket implements IMessage {
   boolean isValid;
   String message;
   int dimension;
   UUID girlUuid;

   public SendChatMessagePacket(String string, int i, UUID uuid) {
      this.message = string;
      this.dimension = i;
      this.girlUuid = uuid;
      this.isValid = true;
   }

   public SendChatMessagePacket() {
      this.isValid = false;
   }

   public void fromBytes(ByteBuf byteBuf) {
      try {
         int i = byteBuf.readInt();
         byte[] value = new byte[i];
         int i2 = 0;

         while (i2 < i) {
            value[i2] = byteBuf.readByte();
            i2++;
         }

         this.message = new String(value);
         this.dimension = byteBuf.readInt();
         this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
         this.isValid = true;
      } catch (IndexOutOfBoundsException indexOutOfBoundsException2) {
         this.isValid = false;
         System.out.println("couldn't read bytes @SendChatMessage :(");
      }
   }

   public void toBytes(ByteBuf byteBuf) {
      byteBuf.writeInt(this.message.getBytes().length);
      byteBuf.writeBytes(this.message.getBytes());
      byteBuf.writeInt(this.dimension);
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid.toString());
   }

   public static class Handler implements IMessageHandler<SendChatMessagePacket, IMessage> {
      public IMessage onMessage(SendChatMessagePacket sendChatMessagePacket, MessageContext ctx) {
         if (!sendChatMessagePacket.isValid) {
            System.out.println("recieved an unvalid message @SendChatMessage :(");
            return null;
         }

         if (ctx.side.isClient()) {
            Minecraft.getMinecraft().player.sendMessage(new TextComponentString(sendChatMessagePacket.message));
            return null;
         }

         FMLCommonHandler.instance()
            .getMinecraftServerInstance()
            .addScheduledTask(
               () -> {
                  // BUG (suspected): get(0) without an isEmpty() check — throws IndexOutOfBoundsException when no girl matches girlUuid.
                  Vec3d var1x = GirlEntity.getGirlsByUuid(sendChatMessagePacket.girlUuid).get(0).getPrevPositionVec();
                  ModNetwork.network
                     .sendToAllAround(
                        new SendChatMessagePacket(sendChatMessagePacket.message, sendChatMessagePacket.dimension, sendChatMessagePacket.girlUuid),
                        new TargetPoint(sendChatMessagePacket.dimension, var1x.x, var1x.y, var1x.z, 40.0)
                     );
               }
            );
         return null;
      }

   }
}
