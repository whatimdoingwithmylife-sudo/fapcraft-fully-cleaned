package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.tribe.TribeManager;
import com.trolmastercard.sexmod.init.ModNetwork;
import java.util.HashSet;
import java.util.UUID;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class CancelTaskPacket implements IMessage {
   boolean isValid = false;
   BlockPos taskPos;

   public CancelTaskPacket() {
   }

   public CancelTaskPacket(BlockPos blockPos) {
      this.taskPos = blockPos;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.taskPos = new BlockPos(byteBuf.readInt(), byteBuf.readInt(), byteBuf.readInt());
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      byteBuf.writeInt(this.taskPos.getX());
      byteBuf.writeInt(this.taskPos.getY());
      byteBuf.writeInt(this.taskPos.getZ());
   }

   public static class Handler implements IMessageHandler<CancelTaskPacket, IMessage> {
      public IMessage onMessage(CancelTaskPacket cancelTaskPacket, MessageContext messageContext) {
         if (!cancelTaskPacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("received an invalid Message @CancelTask :(");
            return null;
         }
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
               UUID uUID = TribeManager.getTribeIdForPlayer(messageContext.getServerHandler().player.getPersistentID());
                if (uUID == null) {
                    return;
                }

               HashSet<BlockPos> hashSet = TribeManager.cancelTaskAt(uUID, cancelTaskPacket.taskPos);
                if (hashSet.isEmpty()) {
                    return;
                }

               ModNetwork.network.sendTo((IMessage)new SendBlocksPacket(hashSet, false), messageContext.getServerHandler().player);
           });
           return null;
       }

   }
}
