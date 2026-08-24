package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.fml.relauncher.Side;

public class SetPlayerCamPacket implements IMessage {
   boolean isValid = false;
   float pitch;
   float yaw;
   int thirdPersonView;

   public SetPlayerCamPacket() {
   }

   public SetPlayerCamPacket(float f, float f2, int i) {
      this.pitch = f;
      this.yaw = f2;
      this.thirdPersonView = i;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.pitch = byteBuf.readFloat();
      this.yaw = byteBuf.readFloat();
      this.thirdPersonView = byteBuf.readInt();
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      byteBuf.writeFloat(this.pitch);
      byteBuf.writeFloat(this.yaw);
      byteBuf.writeInt(this.thirdPersonView);
   }

   public static class Handler implements IMessageHandler<SetPlayerCamPacket, IMessage> {
      public IMessage onMessage(SetPlayerCamPacket setPlayerCamPacket, MessageContext messageContext) {
         if (!setPlayerCamPacket.isValid || messageContext.side != Side.CLIENT) {
            System.out.println("received an invalid message @SetPlayerCam :(");
            return null;
         }
         System.out.println(Thread.currentThread().getName());
           Minecraft minecraft = Minecraft.getMinecraft();
           minecraft.addScheduledTask(() -> {
               minecraft.gameSettings.thirdPersonView = setPlayerCamPacket.thirdPersonView;
               EntityPlayerSP entityPlayerSP = minecraft.player;
               entityPlayerSP.rotationYaw = setPlayerCamPacket.yaw;
               entityPlayerSP.prevRotationYaw = setPlayerCamPacket.yaw;
               entityPlayerSP.prevRotationYawHead = setPlayerCamPacket.yaw;
               entityPlayerSP.rotationYawHead = setPlayerCamPacket.yaw;
               entityPlayerSP.renderYawOffset = setPlayerCamPacket.yaw;
               entityPlayerSP.rotationPitch = setPlayerCamPacket.pitch;
               entityPlayerSP.prevRotationPitch = setPlayerCamPacket.pitch;
           });
           return null;
       }

   }
}
