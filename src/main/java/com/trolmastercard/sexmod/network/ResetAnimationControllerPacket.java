package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.init.ModNetwork;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.FMLCommonHandler;

public class ResetAnimationControllerPacket implements IMessage {
   public static final int BROADCAST_RANGE = 100;
   boolean isValid;
   UUID girlUuid;
   UUID playerUuid;

   public ResetAnimationControllerPacket() {
      this.isValid = false;
   }

   public ResetAnimationControllerPacket(UUID uuid) {
      this.girlUuid = uuid;
      this.isValid = true;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid.toString());
   }

   public static class Handler implements IMessageHandler<ResetAnimationControllerPacket, IMessage> {
      public IMessage onMessage(ResetAnimationControllerPacket resetAnimationControllerPacket, MessageContext messageContext) {
         if (!resetAnimationControllerPacket.isValid) {
            System.out.println("received an invalid message @ResetController :(");
            return null;
         }

         if (messageContext.side.isServer()) {
            GirlEntity girlEntity = GirlEntity.getGirlByUuidServer(resetAnimationControllerPacket.girlUuid);
            if (girlEntity == null) {
               return null;
            }

            // BUGFIX (security): sender-trust — animation resets are now restricted to
            // the girl's master/partner (or anyone if the girl is unclaimed).
            UUID uUID = messageContext.getServerHandler().player.getPersistentID();
            UUID girlMasterUuid = girlEntity.getMasterUuid();
            UUID girlPartnerUuid = girlEntity.getPartnerUuid();
            boolean senderOwnsGirl = girlMasterUuid == null
                    || girlMasterUuid.equals(uUID)
                    || (girlPartnerUuid != null && girlPartnerUuid.equals(uUID));
            if (!senderOwnsGirl) {
               return null;
            }

            girlEntity.getCurrentAction().ticksPlaying = new int[]{0, 0};
            for (EntityPlayerMP entityPlayerMP : FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayers()) {
               if (!uUID.equals(entityPlayerMP.getPersistentID()) && entityPlayerMP.getDistance(girlEntity) < 100.0f) {
                  ModNetwork.network.sendTo((IMessage)new ResetAnimationControllerPacket(resetAnimationControllerPacket.girlUuid), entityPlayerMP);
               }
            }
            return null;
         }
         GirlEntity girlEntity = GirlEntity.getGirlByUuidClient(resetAnimationControllerPacket.girlUuid);
         if (girlEntity != null) {
            girlEntity.resetControllerTickOffset();
         }

         return null;
      }

   }
}
