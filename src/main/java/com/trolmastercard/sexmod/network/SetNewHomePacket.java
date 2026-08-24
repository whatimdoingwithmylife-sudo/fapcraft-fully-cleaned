package com.trolmastercard.sexmod.network;

import com.trolmastercard.sexmod.entity.GirlEntity;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class SetNewHomePacket implements IMessage {
   boolean isValid;
   UUID girlUuid;
   Vec3d homePos;

   public SetNewHomePacket() {
   }

   public SetNewHomePacket(UUID uuid, Vec3d vec3d) {
      this.girlUuid = uuid;
      this.homePos = vec3d;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.homePos = new Vec3d(byteBuf.readDouble(), byteBuf.readDouble(), byteBuf.readDouble());
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid.toString());
      byteBuf.writeDouble(this.homePos.x);
      byteBuf.writeDouble(this.homePos.y);
      byteBuf.writeDouble(this.homePos.z);
   }

   public static class Handler implements IMessageHandler<SetNewHomePacket, IMessage> {
      public IMessage onMessage(SetNewHomePacket setNewHomePacket, MessageContext ctx) {
         if (!setNewHomePacket.isValid) {
            System.out.println("received an invalid message @SetNewHome :(");
            return null;
         }

         // BUGFIX (security): sender-trust — only the girl's master/partner (or anyone,
         // if the girl is unclaimed) may move her home now.
         UUID verifiedSenderUuid = ctx.getServerHandler().player.getUniqueID();
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            ArrayList<GirlEntity> var1x = GirlEntity.getGirlsByUuid(setNewHomePacket.girlUuid);

            if (var1x.isEmpty()) {
               return;
            }

            for (GirlEntity var3x : var1x) {
               UUID masterUuid = var3x.getMasterUuid();
               UUID partnerUuid = var3x.getPartnerUuid();
               boolean senderOwnsGirl = masterUuid == null
                       || masterUuid.equals(verifiedSenderUuid)
                       || (partnerUuid != null && partnerUuid.equals(verifiedSenderUuid));
               if (!senderOwnsGirl) {
                  continue;
               }
               var3x.homePos = new Vec3d(setNewHomePacket.homePos.x, Math.floor(setNewHomePacket.homePos.y), setNewHomePacket.homePos.z);
            }
         });
         return null;
      }

   }
}
