package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.tribe.TribeManager;
import java.util.UUID;
import net.minecraftforge.fml.common.FMLCommonHandler;

public class SetTribeFollowModePacket implements IMessage {
   boolean isValid = false;
   boolean followMode;

   public SetTribeFollowModePacket() {
   }

   public SetTribeFollowModePacket(boolean flag) {
      this.followMode = flag;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.followMode = byteBuf.readBoolean();
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      byteBuf.writeBoolean(this.followMode);
   }

   public static class Handler implements IMessageHandler<SetTribeFollowModePacket, IMessage> {
      public IMessage onMessage(SetTribeFollowModePacket setTribeFollowModePacket, MessageContext messageContext) {
         if (!setTribeFollowModePacket.isValid || messageContext.side.isClient()) {
            System.out.println("received an invalid message @SetTribeFollowMode :(");
            return null;
         }
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
               UUID uUID = TribeManager.getTribeIdForPlayer(messageContext.getServerHandler().player.getPersistentID());
                if (uUID == null) {
                    return;
                }

               TribeManager.setFollowMode(uUID, setTribeFollowModePacket.followMode);
           });
           return null;
       }

   }
}
