package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.GirlEntity;
import java.util.ArrayList;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class RemoveGirlPacket implements IMessage {
   boolean isValid;
   UUID girlUuid;

   public RemoveGirlPacket() {
   }

   public RemoveGirlPacket(UUID uuid) {
      this.girlUuid = uuid;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid.toString());
   }

   public static class Handler implements IMessageHandler<RemoveGirlPacket, IMessage> {
      public IMessage onMessage(RemoveGirlPacket removeGirlPacket, MessageContext messageContext) {
         if (!removeGirlPacket.isValid || messageContext.side != Side.SERVER) {
            // note: log text is a copy/paste artifact from UploadInventoryToServer in the original source
            System.out.println("received an invalid message @UploadInventoryToServer :(");
            return null;
         }
         // BUGFIX (security): sender-trust — only the girl's master/partner (or anyone,
         // if the girl is unclaimed) may remove her now.
         UUID verifiedSenderUuid = messageContext.getServerHandler().player.getUniqueID();
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
               ArrayList<GirlEntity> arrayList = GirlEntity.getGirlsByUuid(removeGirlPacket.girlUuid);
               for (GirlEntity girlEntity : arrayList) {
                    if (girlEntity.world.isRemote) {
                        continue;
                    }

                    UUID masterUuid = girlEntity.getMasterUuid();
                    UUID partnerUuid = girlEntity.getPartnerUuid();
                    boolean senderOwnsGirl = masterUuid == null
                            || masterUuid.equals(verifiedSenderUuid)
                            || (partnerUuid != null && partnerUuid.equals(verifiedSenderUuid));
                    if (!senderOwnsGirl) {
                        continue;
                    }

                   girlEntity.world.removeEntity(girlEntity);
               }
           });
           return null;
       }

   }
}
