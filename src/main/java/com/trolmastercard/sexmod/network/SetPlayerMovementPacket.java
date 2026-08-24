package com.trolmastercard.sexmod.network;

import com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;

public class SetPlayerMovementPacket implements IMessage {
   boolean isValid;
   boolean allowMovement;

   public SetPlayerMovementPacket(boolean flag) {
      this.allowMovement = flag;
      this.isValid = true;
   }

   public SetPlayerMovementPacket() {
      this.isValid = false;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.allowMovement = byteBuf.readBoolean();
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      byteBuf.writeBoolean(this.allowMovement);
      this.isValid = true;
   }

   public static class Handler implements IMessageHandler<SetPlayerMovementPacket, IMessage> {
      @Override
      public IMessage onMessage(SetPlayerMovementPacket message, MessageContext context) {
         if (!message.isValid || context.side != Side.CLIENT) {
            System.out.println("received an invalid message @SetPlayerMovement :(");
            return null;
         }
         AnimationInputLock.setInputEnabled(message.allowMovement);
         try {
            Minecraft.getMinecraft().player.setVelocity(0.0, 0.0, 0.0);
         } catch (Exception exception) {
            // empty catch block - velocity reset is best-effort
         }
         if (message.allowMovement) {
            HornyMeterHudOverlay.hide();
         }

         return null;
      }

      // Sneaky-throw helper: the original bytecode simply re-throws the caught exception (athrow),
      // which Java source can only express with this generic trick (throws the original unchanged).
      @SuppressWarnings("unchecked")
      private static <T extends Throwable> RuntimeException rethrow(Exception exception) throws T {
         throw (T)exception;
      }
   }
}
