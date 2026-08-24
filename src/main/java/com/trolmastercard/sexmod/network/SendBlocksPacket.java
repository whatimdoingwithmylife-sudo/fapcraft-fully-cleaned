package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import java.util.HashSet;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.render.util.BlockMarkerRenderer;
import com.trolmastercard.sexmod.entity.tribe.TribeManager;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.util.WorldUtil;
import java.util.UUID;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockChest;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;

public class SendBlocksPacket implements IMessage {
   boolean isValid = false;
   HashSet<BlockPos> blocks = new HashSet<>();
   boolean add;

   public SendBlocksPacket() {
   }

   public SendBlocksPacket(HashSet<BlockPos> set, boolean flag) {
      this.blocks = set;
      this.add = flag;
   }

   public SendBlocksPacket(BlockPos blockPos, boolean flag) {
      this.blocks.add(blockPos);
      this.add = flag;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.add = byteBuf.readBoolean();
      int i = byteBuf.readInt();
      int i2 = 0;

      while (i2 < i) {
         this.blocks.add(new BlockPos(byteBuf.readInt(), byteBuf.readInt(), byteBuf.readInt()));
         i2++;
      }

      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      byteBuf.writeBoolean(this.add);
      byteBuf.writeInt(this.blocks.size());

      for (BlockPos var3 : this.blocks) {
         byteBuf.writeInt(var3.getX());
         byteBuf.writeInt(var3.getY());
         byteBuf.writeInt(var3.getZ());
      }
   }

   public static class Handler implements IMessageHandler<SendBlocksPacket, IMessage> {
      public IMessage onMessage(SendBlocksPacket sendBlocksPacket, MessageContext messageContext) {
         if (!sendBlocksPacket.isValid) {
            System.out.println("received an invalid Message @SendBlocks :(");
            return null;
         }

         if (messageContext.side.isClient()) {
            if (sendBlocksPacket.add) {
               BlockMarkerRenderer.addMarkers(sendBlocksPacket.blocks);
            } else {
               BlockMarkerRenderer.removeMarkers(sendBlocksPacket.blocks);
            }
            return null;
         }

         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            UUID uUID = messageContext.getServerHandler().player.getPersistentID();
            UUID uUUID2 = TribeManager.getTribeIdForPlayer(uUID);
            if (uUUID2 == null) {
               return;
            }

            if (sendBlocksPacket.blocks.size() != 1) {
               return;
            }

            World world = messageContext.getServerHandler().player.world;
            for (BlockPos blockPos : sendBlocksPacket.blocks) {
               IBlockState iBlockState = world.getBlockState(blockPos);
               BlockPos blockPos2 = null;
               if (iBlockState.getBlock() instanceof BlockBed) {
                  blockPos2 = WorldUtil.getBedHeadPos(blockPos, iBlockState);
               }
               if (iBlockState.getBlock() instanceof BlockChest) {
                  // find an adjacent chest of the same type (last match wins: N, E, S, W)
                  Object chestType = ((BlockChest)iBlockState.getBlock()).chestType;
                  if (world.getBlockState(blockPos.north()).getBlock() instanceof BlockChest && chestType.equals(((BlockChest)world.getBlockState(blockPos.north()).getBlock()).chestType)) {
                     blockPos2 = blockPos.north();
                  }
                  if (world.getBlockState(blockPos.east()).getBlock() instanceof BlockChest && chestType.equals(((BlockChest)world.getBlockState(blockPos.east()).getBlock()).chestType)) {
                     blockPos2 = blockPos.east();
                  }
                  if (world.getBlockState(blockPos.south()).getBlock() instanceof BlockChest && chestType.equals(((BlockChest)world.getBlockState(blockPos.south()).getBlock()).chestType)) {
                     blockPos2 = blockPos.south();
                  }
                  if (world.getBlockState(blockPos.west()).getBlock() instanceof BlockChest && chestType.equals(((BlockChest)world.getBlockState(blockPos.west()).getBlock()).chestType)) {
                     blockPos2 = blockPos.west();
                  }
               }

               // beds must resolve to their head position — abort if the head could not be found
               if (blockPos2 == null && iBlockState.getBlock() instanceof BlockBed) {
                  return;
               }

               if (sendBlocksPacket.add) {
                  if (iBlockState.getBlock() instanceof BlockBed) {
                     TribeManager.addBed(uUUID2, blockPos);
                     TribeManager.addBed(uUUID2, blockPos2);
                  } else {
                     TribeManager.addChest(uUUID2, blockPos);
                     TribeManager.addChest(uUUID2, blockPos2);
                  }
               } else if (iBlockState.getBlock() instanceof BlockBed) {
                  TribeManager.removeBed(uUUID2, blockPos);
                  TribeManager.removeBed(uUUID2, blockPos2);
               } else {
                  TribeManager.removeChest(uUUID2, blockPos);
                  TribeManager.removeChest(uUUID2, blockPos2);
               }

               HashSet<BlockPos> confirmedBlocks = new HashSet<>();
               confirmedBlocks.add(blockPos);
               if (blockPos2 != null) {
                  confirmedBlocks.add(blockPos2);
               }

               ModNetwork.network.sendTo((IMessage)new SendBlocksPacket(confirmedBlocks, sendBlocksPacket.add), messageContext.getServerHandler().player);
            }
         });
         return null;
      }

   }
}
