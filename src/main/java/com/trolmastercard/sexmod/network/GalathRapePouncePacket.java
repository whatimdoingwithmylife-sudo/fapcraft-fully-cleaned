package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.GalathEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class GalathRapePouncePacket implements IMessage {
   boolean isValid = false;
   boolean pounce;

   public GalathRapePouncePacket() {
   }

   public GalathRapePouncePacket(boolean flag) {
      this.pounce = flag;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.pounce = byteBuf.readBoolean();
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      byteBuf.writeBoolean(this.pounce);
   }

   public static class Handler implements IMessageHandler<GalathRapePouncePacket, IMessage> {
      public IMessage onMessage(GalathRapePouncePacket galathRapePouncePacket, MessageContext messageContext) {
         if (!galathRapePouncePacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("received an invalid message @GalathRapePounce :(");
            return null;
         }
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            GirlEntity girlEntity = GirlEntity.getGirlByPartnerCurrentSide(messageContext.getServerHandler().player.getPersistentID());
            if (girlEntity instanceof GalathEntity) {
               ((GalathEntity)girlEntity).drainRapeTarget(galathRapePouncePacket.pounce);
            }
         });
         return null;
      }

   }
}
