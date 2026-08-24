package com.trolmastercard.sexmod.network;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.entity.SlimeGirlEntity;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class ChangeDataParameterPacket implements IMessage {
   boolean isValid;
   UUID girlUuid;
   String key;
   String value;

   public ChangeDataParameterPacket() {
      this.isValid = false;
   }

   public ChangeDataParameterPacket(UUID uuid, String string, String string2) {
      this.girlUuid = uuid;
      this.key = string;
      this.value = string2;
      this.isValid = true;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.key = ByteBufUtils.readUTF8String(byteBuf);
      this.value = ByteBufUtils.readUTF8String(byteBuf);
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid.toString());
      ByteBufUtils.writeUTF8String(byteBuf, this.key);
      // writeUTF8String would NPE on a null value — serialize null as the sentinel "null" (matching fromBytes/handler round-trip).
      ByteBufUtils.writeUTF8String(byteBuf, this.value == null ? "null" : this.value);
   }

   public static class Handler implements IMessageHandler<ChangeDataParameterPacket, IMessage> {
      public IMessage onMessage(ChangeDataParameterPacket changeDataParameterPacket, MessageContext messageContext) {
         if (!changeDataParameterPacket.isValid) {
            System.out.println("received an invalid message @ChangeDataParameter :(");
            return null;
         }

         // BUGFIX (security): sender-trust — data-parameter rewrites are now restricted
         // to the girl's master/partner (or anyone if the girl is unclaimed).
         UUID verifiedSenderUuid = messageContext.getServerHandler().player.getUniqueID();
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            GirlEntity girl = GirlEntity.getGirlByUuidServer(changeDataParameterPacket.girlUuid);
            if (girl == null) {
               return;
            }

            UUID girlMasterUuid = girl.getMasterUuid();
            UUID girlPartnerUuid = girl.getPartnerUuid();
            boolean senderOwnsGirl = girlMasterUuid == null
                    || girlMasterUuid.equals(verifiedSenderUuid)
                    || (girlPartnerUuid != null && girlPartnerUuid.equals(verifiedSenderUuid));
            if (!senderOwnsGirl) {
               return;
            }

            switch (changeDataParameterPacket.key) {
               case "pregnant":
                  girl.getDataManager().set(SlimeGirlEntity.TICKS_UNTIL_BIRTH, Integer.valueOf(changeDataParameterPacket.value));
                  break;
               case "currentModel":
                  girl.getDataManager().set(GirlEntity.CURRENT_MODEL, Integer.valueOf(changeDataParameterPacket.value));
                  break;
               case "currentAction":
                  if (SexAction.valueOf(changeDataParameterPacket.value) == SexAction.ATTACK
                     && girl.getCurrentAction() != SexAction.NULL) {
                     return;
                  }

                  girl.setCurrentAction(SexAction.valueOf(changeDataParameterPacket.value));
                  break;
               case "animationFollowUp":
                  girl.getDataManager().set(GirlEntity.QUEUED_ACTION, changeDataParameterPacket.value);
                  break;
               case "playerSheHasSexWith":
                  if (changeDataParameterPacket.value.equals("null")) {
                     girl.setPartnerUuid(null);
                  } else {
                     girl.setPartnerUuid(UUID.fromString(changeDataParameterPacket.value));
                  }
                  break;
               case "targetPos": {
                  String[] targetPosParts = changeDataParameterPacket.value.split("f");
                  Vec3d targetPosition = new Vec3d(
                     Double.parseDouble(targetPosParts[0]),
                     Double.parseDouble(targetPosParts[1]),
                     Double.parseDouble(targetPosParts[2]));
                  girl.setTargetPosition(targetPosition);
                  break;
               }
               case "master":
                  girl.getDataManager().set(GirlEntity.MASTER, changeDataParameterPacket.value);
                  break;
               case "walk speed":
                  girl.getDataManager().set(GirlEntity.MOVEMENT_STATE, changeDataParameterPacket.value);
                  break;
               case "shouldbeattargetpos":
                  girl.getDataManager().set(GirlEntity.SHOULD_BE_AT_TARGET_POS, Boolean.valueOf(changeDataParameterPacket.value));
                  break;
            }
         });
         return null;
      }
   }
}
