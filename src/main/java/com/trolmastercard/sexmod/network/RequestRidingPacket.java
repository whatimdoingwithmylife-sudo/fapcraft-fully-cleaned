package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.relauncher.Side;
import com.trolmastercard.sexmod.entity.galath.GalathOwnershipData;

public class RequestRidingPacket implements IMessage {
   boolean isValid = false;

   public void fromBytes(ByteBuf byteBuf) {
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
   }

   public static class Handler implements IMessageHandler<RequestRidingPacket, IMessage> {
      public IMessage onMessage(RequestRidingPacket requestRidingPacket, MessageContext messageContext) {
         if (!requestRidingPacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("received an invalid message @RequestRiding :(");
            return null;
         }
         // BUG (suspected): server-side handler mutates world/entity state directly on the netty thread instead of scheduling via addScheduledTask.
         EntityPlayerMP entityPlayerMP = messageContext.getServerHandler().player;
           UUID uUID = GalathOwnershipData.getGalathUuid(entityPlayerMP);
           GirlEntity girlEntity = GirlEntity.getGirlByUuidServer(uUID);
            if (girlEntity == null) {
                return null;
            }

           ((Entity)entityPlayerMP).startRiding(girlEntity, true);
           girlEntity.setCurrentAction(SexAction.CONTROLLED_FLIGHT);
           girlEntity.setPartner(entityPlayerMP);
           girlEntity.motionY = 0.25;
           entityPlayerMP.world.getChunk(girlEntity.getPosition()).removeEntity(girlEntity);
           return null;
       }

   }
}
