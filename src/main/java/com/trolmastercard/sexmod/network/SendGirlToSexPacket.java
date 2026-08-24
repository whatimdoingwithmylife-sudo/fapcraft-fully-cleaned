package com.trolmastercard.sexmod.network;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.ISexPreparableGirl;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class SendGirlToSexPacket implements IMessage {
   boolean isValid;
   UUID girlUuid;

   public SendGirlToSexPacket() {
      this.isValid = false;
   }

   public SendGirlToSexPacket(UUID uuid) {
      this.girlUuid = uuid;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid.toString());
   }

   public static class Handler implements IMessageHandler<SendGirlToSexPacket, IMessage> {
      public IMessage onMessage(SendGirlToSexPacket sendGirlToSexPacket, MessageContext ctx) {
         if (!sendGirlToSexPacket.isValid) {
            System.out.println("received an invalid message @SendGirlToSex :(");
            return null;
         }

         // BUGFIX (security): sender-trust — only the girl's master/partner (or anyone,
         // if the girl is unclaimed) may send her to sex now.
         UUID verifiedSenderUuid = ctx.getServerHandler().player.getUniqueID();
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            for (GirlEntity var3x : GirlEntity.getGirlsByUuid(sendGirlToSexPacket.girlUuid)) {
               if (var3x.world.isRemote) {
                  continue;
               }

               UUID masterUuid = var3x.getMasterUuid();
               UUID partnerUuid = var3x.getPartnerUuid();
               boolean senderOwnsGirl = masterUuid == null
                       || masterUuid.equals(verifiedSenderUuid)
                       || (partnerUuid != null && partnerUuid.equals(verifiedSenderUuid));
               if (!senderOwnsGirl) {
                  continue;
               }

               if (var3x instanceof ISexPreparableGirl) {
                  ((ISexPreparableGirl)var3x).prepareForSex();
               }

            }
         });
         return null;
      }

   }
}
