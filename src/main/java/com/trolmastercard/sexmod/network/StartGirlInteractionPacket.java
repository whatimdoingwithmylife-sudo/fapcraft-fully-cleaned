package com.trolmastercard.sexmod.network;

import com.trolmastercard.sexmod.entity.EllieEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.ISexReadyGirl;
import com.trolmastercard.sexmod.entity.JennyEntity;
import com.trolmastercard.sexmod.entity.LunaEntity;
import io.netty.buffer.ByteBuf;
import java.util.ConcurrentModificationException;
import java.util.UUID;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;

public class StartGirlInteractionPacket implements IMessage {
   boolean isValid;
   UUID girlUuid;
   boolean startInteraction;
   boolean saveTargetPos;
   UUID partnerUuid = null;

   public StartGirlInteractionPacket() {
      this.isValid = false;
   }

   public StartGirlInteractionPacket(UUID uuid, UUID uuid2, boolean flag, boolean flag2) {
      this.girlUuid = uuid;
      this.startInteraction = flag;
      this.partnerUuid = uuid2;
      this.saveTargetPos = flag2;
      this.isValid = true;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.startInteraction = byteBuf.readBoolean();
      this.saveTargetPos = byteBuf.readBoolean();
      String string = ByteBufUtils.readUTF8String(byteBuf);
      this.partnerUuid = string.equals("null") ? null : UUID.fromString(string);
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid.toString());
      byteBuf.writeBoolean(this.startInteraction);
      byteBuf.writeBoolean(this.saveTargetPos);
      // writeUTF8String would NPE on a null UUID — serialize null as the sentinel "null" (matching fromBytes round-trip).
      ByteBufUtils.writeUTF8String(byteBuf, this.partnerUuid == null ? "null" : this.partnerUuid.toString());
   }

   public static class Handler implements IMessageHandler<StartGirlInteractionPacket, IMessage> {
      public static void startInteraction(UUID param0, UUID param1, boolean param2, boolean param3) {
         try {
            for (GirlEntity girl : GirlEntity.getGirlsByUuid(param0)) {
               if (girl.world.isRemote) {
                  continue;
               }

               if (girl instanceof JennyEntity || girl instanceof EllieEntity || girl instanceof LunaEntity) {
                  girl.tasks.removeTask(girl.watchClosestAI);
                  girl.tasks.removeTask(girl.wanderAI);
               }

               girl.getNavigator().clearPath();
               girl.motionX = 0.0;
               girl.motionY = 0.0;
               girl.motionZ = 0.0;
               if (girl.getPartnerUuid() == null) {
                  girl.setPartnerUuid(param1);
               }

               if (param3) {
                  girl.setTargetPosition(girl.getPositionInFrontOfPartner());
               }

               girl.alignPlayerForSex(girl.getPartnerUuid());
               if (!param2) {
                  return;
               }

               if (!(girl instanceof ISexReadyGirl)) {
                  return;
               }

               ISexReadyGirl sexReadyGirl = (ISexReadyGirl)girl;
               sexReadyGirl.getReadyForSex();
            }
         } catch (ConcurrentModificationException concurrentModificationException) {
            // BUG (suspected): CME swallowed by ZKM; iterating GirlEntity.getGirlsByUuid while girl AI mutates the entity list can silently skip girls.
         }
      }

       public IMessage onMessage(StartGirlInteractionPacket startGirlInteractionPacket, MessageContext messageContext) {
           if (startGirlInteractionPacket.isValid && messageContext.side == Side.SERVER) {
                FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> Handler.startInteraction(startGirlInteractionPacket.girlUuid, startGirlInteractionPacket.partnerUuid, startGirlInteractionPacket.startInteraction, startGirlInteractionPacket.saveTargetPos));

           }
           return null;
       }

   }
}
