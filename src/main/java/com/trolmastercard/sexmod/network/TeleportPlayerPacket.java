package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.SPacketPlayerPosLook;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class TeleportPlayerPacket implements IMessage {
   boolean isValid;
   String playerUuid;
   Vec3d pos;
   float yaw;
   float pitch;

   public TeleportPlayerPacket() {
      this.isValid = false;
   }

   public TeleportPlayerPacket(String string, Vec3d vec3d) {
      this.playerUuid = string;
      this.pos = vec3d;
      this.yaw = 0.0F;
      this.pitch = 0.0F;
      this.isValid = true;
   }

   public TeleportPlayerPacket(String string, Vec3d vec3d, float f, float f2) {
      this.playerUuid = string;
      this.pos = vec3d;
      this.yaw = f;
      this.pitch = f2;
      this.isValid = true;
   }

   public TeleportPlayerPacket(String string, double d, double d2, double d3, float f, float f2) {
      this.playerUuid = string;
      this.pos = new Vec3d(d, d2, d3);
      this.yaw = f;
      this.pitch = f2;
      this.isValid = true;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.playerUuid = ByteBufUtils.readUTF8String(byteBuf);
      this.pos = new Vec3d(byteBuf.readDouble(), byteBuf.readDouble(), byteBuf.readDouble());
      this.yaw = byteBuf.readFloat();
      this.pitch = byteBuf.readFloat();
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.playerUuid);
      byteBuf.writeDouble(this.pos.x);
      byteBuf.writeDouble(this.pos.y);
      byteBuf.writeDouble(this.pos.z);
      byteBuf.writeFloat(this.yaw);
      byteBuf.writeFloat(this.pitch);
      this.isValid = true;
   }

   public static class Handler implements IMessageHandler<TeleportPlayerPacket, IMessage> {
      public IMessage onMessage(TeleportPlayerPacket teleportPlayerPacket, MessageContext messageContext) {
         if (!teleportPlayerPacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("received an invalid message @TeleportPlayer :(");
            return null;
         }
         // BUGFIX (security): sender-trust — a client can now only teleport ITSELF
         // (the verified sender), never another player.
         EntityPlayerMP verifiedSender = messageContext.getServerHandler().player;
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
               try {
                   teleportPlayerPacket.yaw = MathHelper.wrapDegrees(teleportPlayerPacket.yaw);
                   teleportPlayerPacket.pitch = MathHelper.wrapDegrees(teleportPlayerPacket.pitch);
                   verifiedSender.setLocationAndAngles(teleportPlayerPacket.pos.x, teleportPlayerPacket.pos.y, teleportPlayerPacket.pos.z, teleportPlayerPacket.yaw, teleportPlayerPacket.pitch);
                   verifiedSender.setRotationYawHead(teleportPlayerPacket.yaw);
                   verifiedSender.motionX = 0.0;
                   verifiedSender.motionY = 0.0;
                   verifiedSender.motionZ = 0.0;
                   verifiedSender.connection.setPlayerLocation(teleportPlayerPacket.pos.x, teleportPlayerPacket.pos.y, teleportPlayerPacket.pos.z, teleportPlayerPacket.yaw, teleportPlayerPacket.pitch, EnumSet.noneOf(SPacketPlayerPosLook.EnumFlags.class));
               }
               catch (Exception exception) {
                   System.out.println("couldn't teleport verified sender: " + exception);
               }
           });
           return null;
       }

   }
}
