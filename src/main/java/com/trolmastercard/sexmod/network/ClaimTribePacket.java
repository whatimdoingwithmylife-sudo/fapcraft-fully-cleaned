package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.EyeAndKoboldColor;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.KoboldEntity;
import com.trolmastercard.sexmod.entity.tribe.TribeManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.server.management.PlayerList;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;
import java.util.List;

public class ClaimTribePacket implements IMessage {
   boolean isValid = false;
   UUID tribeUuid;
   UUID ownerUuid;
   String tribeName;

   public ClaimTribePacket() {
   }

   public ClaimTribePacket(UUID uuid, UUID uuid2, String string) {
      this.tribeUuid = uuid;
      this.ownerUuid = uuid2;
      this.tribeName = string;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.tribeUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.ownerUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.tribeName = ByteBufUtils.readUTF8String(byteBuf);
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.tribeUuid.toString());
      ByteBufUtils.writeUTF8String(byteBuf, this.ownerUuid.toString());
      ByteBufUtils.writeUTF8String(byteBuf, this.tribeName);
   }

   public static class Handler implements IMessageHandler<ClaimTribePacket, IMessage> {
      public IMessage onMessage(ClaimTribePacket claimTribePacket, MessageContext messageContext) {
         if (!claimTribePacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("received an invalid message @ClaimTribe :(");
            return null;
         }
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            // BUGFIX (security): sender-trust — tribe MASTER is now set from the VERIFIED
            // sender instead of the packet's 'ownerUuid' (setTribeMasterId already used the
            // verified sender; the datamanager MASTER now matches it).
            UUID verifiedSenderUuid = messageContext.getServerHandler().player.getUniqueID();
            List<KoboldEntity> list = TribeManager.getMembers(claimTribePacket.tribeUuid);
            EyeAndKoboldColor eyeAndKoboldColor = null;
            for (KoboldEntity object2 : list) {
               if (object2.hasMaster()) {
                  continue;
               }

               EntityDataManager entityDataManager = object2.getDataManager();
               entityDataManager.set(GirlEntity.MASTER, verifiedSenderUuid.toString());
               entityDataManager.set(KoboldEntity.TRIBE_NAME, claimTribePacket.tribeName);
               eyeAndKoboldColor = EyeAndKoboldColor.valueOf((String)entityDataManager.get(KoboldEntity.BODY_COLOR));
            }
            if (eyeAndKoboldColor == null) {
               return;
            }

            PlayerList playerList = FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList();
            String string = messageContext.getServerHandler().player.getName();
            for (EntityPlayer entityPlayer : playerList.getPlayers()) {
               entityPlayer.sendMessage(new TextComponentString(String.format("%s formed the " + (Object)((Object)eyeAndKoboldColor.getTextColor()) + "%s " + (Object)((Object)TextFormatting.WHITE) + "Tribe", string, claimTribePacket.tribeName)));
            }
            TribeManager.setFollowMode(claimTribePacket.tribeUuid, true);
            TribeManager.setTribeMasterId(claimTribePacket.tribeUuid, messageContext.getServerHandler().player.getPersistentID());
         });
         return null;
      }

   }
}
