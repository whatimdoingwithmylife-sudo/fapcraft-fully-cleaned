package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.JennyEntity;
import java.util.ArrayList;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.PlayerList;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class SetPlayerForGirlPacket implements IMessage {
   boolean isValid;
   UUID girlUuid;
   UUID playerUuid;

   public SetPlayerForGirlPacket() {
      this.isValid = false;
   }

   public SetPlayerForGirlPacket(UUID uuid, UUID uuid2) {
      this.girlUuid = uuid;
      this.playerUuid = uuid2;
      this.isValid = true;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.playerUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid.toString());
      ByteBufUtils.writeUTF8String(byteBuf, this.playerUuid.toString());
   }

   public static class Handler implements IMessageHandler<SetPlayerForGirlPacket, IMessage> {
      public IMessage onMessage(SetPlayerForGirlPacket setPlayerForGirlPacket, MessageContext messageContext) {
         if (!setPlayerForGirlPacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("received an invalid message @SetPlayerForGirl :(");
            return null;
         }
         // BUGFIX (security): sender-trust — the handler previously trusted the packet's
         // 'playerUuid' field, letting any client claim/set any player as a girl's partner.
         // The acting player is now always the VERIFIED sender of the packet.
         UUID verifiedSenderUuid = messageContext.getServerHandler().player.getUniqueID();
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            ArrayList<GirlEntity> arrayList = GirlEntity.getGirlsByUuid(setPlayerForGirlPacket.girlUuid);
            for (GirlEntity girlEntity : arrayList) {
               PlayerList playerList = FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList();
               // BUGFIX (R-d): replaced ZKM NPE-driven control flow (calling getName() purely to trigger NPE) with an explicit null check.
               if (playerList.getPlayerByUUID(verifiedSenderUuid) == null) {
                  System.out.println("couldn't find player with UUID: " + verifiedSenderUuid);
                  continue;
               }
               if (girlEntity instanceof JennyEntity) {
                  ((JennyEntity)girlEntity).waitingForPlayerArrival = true;
               }
               girlEntity.setPartnerUuid(verifiedSenderUuid);
            }
         });
         return null;
      }

   }
}
