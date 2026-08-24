package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import com.trolmastercard.sexmod.entity.galath.GalathOwnershipData;

public class InformOfOwnershipPacket implements IMessage {
   boolean isValid = false;
   boolean ownsGalath;

   public InformOfOwnershipPacket() {
   }

   public InformOfOwnershipPacket(boolean flag) {
      this.ownsGalath = flag;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.ownsGalath = byteBuf.readBoolean();
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      byteBuf.writeBoolean(this.ownsGalath);
   }

   public static class Handler implements IMessageHandler<InformOfOwnershipPacket, IMessage> {
      public IMessage onMessage(InformOfOwnershipPacket informOfOwnershipPacket, MessageContext messageContext) {
         if (!informOfOwnershipPacket.isValid || messageContext.side != Side.CLIENT) {
            System.out.println("received an invalid message @InformOfOwnership :(");
            return null;
         }
         GalathOwnershipData.galathSummoned = informOfOwnershipPacket.ownsGalath;
         return null;
      }

   }
}
