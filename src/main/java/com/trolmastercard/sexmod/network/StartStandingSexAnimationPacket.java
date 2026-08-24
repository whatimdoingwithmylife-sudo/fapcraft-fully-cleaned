package com.trolmastercard.sexmod.network;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;

public class StartStandingSexAnimationPacket implements IMessage {
   boolean isValid;
   UUID ownerUuid;
   UUID partnerUuid;
   String actionKey;

   public StartStandingSexAnimationPacket() {
   }

   public StartStandingSexAnimationPacket(UUID uuid, UUID uuid2, String string) {
      this.ownerUuid = uuid;
      this.partnerUuid = uuid2;
      this.actionKey = string;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.ownerUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.partnerUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.actionKey = ByteBufUtils.readUTF8String(byteBuf);
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.ownerUuid.toString());
      ByteBufUtils.writeUTF8String(byteBuf, this.partnerUuid.toString());
      ByteBufUtils.writeUTF8String(byteBuf, this.actionKey);
   }

   public static class Handler implements IMessageHandler<StartStandingSexAnimationPacket, IMessage> {
      public IMessage onMessage(StartStandingSexAnimationPacket param1, MessageContext param2) {
         if (!param1.isValid || param2.side != Side.SERVER) {
            System.out.println("received an invalid message @StartStandingSexAnimation :(");
            return null;
         }

         // BUGFIX (security): sender-trust — a client can now only start actions on its
         // OWN player-girl (the ownerUuid must match the VERIFIED sender).
         UUID verifiedSenderUuid = param2.getServerHandler().player.getUniqueID();
         if (!verifiedSenderUuid.equals(param1.ownerUuid)) {
            return null;
         }

         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            // (ownerUuid was verified against the sender above.)
            PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(param1.ownerUuid);
            if (playerGirlEntity == null) {
               return;
            }

            if (!FMLCommonHandler.instance().getMinecraftServerInstance().isDedicatedServer()) {
               try {
                  // BUG (suspected): if no girl matches, playerGirlEntity is left pointing at the last PlayerGirlEntity iterated (possibly remote/foreign) instead of keeping the looked-up girl.
                  for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
                     if (girlEntity instanceof PlayerGirlEntity) {
                        playerGirlEntity = (PlayerGirlEntity)girlEntity;
                        if (!playerGirlEntity.world.isRemote && playerGirlEntity.getOwnerUuid().equals(param1.ownerUuid)) {
                           break;
                        }
                     }
                  }
               } catch (Exception exception) {
                  // BUG (suspected): exception swallowed by ZKM while iterating GirlEntity.getAllGirls().
               }
            }

            playerGirlEntity.startPromptedAction(param1.actionKey, param1.partnerUuid);
         });
         return null;
      }

   }
}
