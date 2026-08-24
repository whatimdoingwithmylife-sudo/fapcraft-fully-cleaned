package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.GalathEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class GalathBackOffRapePacket implements IMessage {
   boolean isValid = false;

   public void fromBytes(ByteBuf byteBuf) {
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
   }

   public static class Handler implements IMessageHandler<GalathBackOffRapePacket, IMessage> {
      public IMessage onMessage(GalathBackOffRapePacket galathBackOffRapePacket, MessageContext messageContext) {
         if (!galathBackOffRapePacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("received an invalid Message @GalathBackOffRape :(");
            return null;
         }
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            GirlEntity girlEntity = GirlEntity.getGirlByPartnerUuid(messageContext.getServerHandler().player.getPersistentID(), true);
            if (girlEntity instanceof GalathEntity) {
               ((GalathEntity)girlEntity).backOffRape();
            }
         });
         return null;
      }

   }
}
