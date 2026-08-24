package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.block.BlockLog;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.tribe.TribeManager;
import com.trolmastercard.sexmod.entity.tribe.TribeTask;
import com.trolmastercard.sexmod.init.ModNetwork;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class FallTreePacket implements IMessage {
   Boolean isValid = false;
   BlockPos treePos;

   public FallTreePacket() {
   }

   public FallTreePacket(BlockPos blockPos) {
      this.treePos = blockPos;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.treePos = new BlockPos(byteBuf.readInt(), byteBuf.readInt(), byteBuf.readInt());
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      byteBuf.writeInt(this.treePos.getX());
      byteBuf.writeInt(this.treePos.getY());
      byteBuf.writeInt(this.treePos.getZ());
   }

   public static class Handler implements IMessageHandler<FallTreePacket, IMessage> {
      public IMessage onMessage(FallTreePacket fallTreePacket, MessageContext messageContext) {
         if (!fallTreePacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("received an invalid Message @FallTree :(");
            return null;
         }
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
               EntityPlayerMP entityPlayerMP = messageContext.getServerHandler().player;
               UUID uUID = TribeManager.getTribeIdForPlayer(entityPlayerMP.getPersistentID());
                if (uUID == null) {
                    System.out.println("not tribe for player");
                    return;
                }

               int n = TribeManager.getMemberCount(uUID);
               int n2 = (int)Math.floor((double)TribeManager.getBeds(uUID).size() / 2.0);
                if (n > n2) {
                    ((Entity)entityPlayerMP).sendMessage(new TextComponentString(String.format("Ur Tribe will only work for you, if %severyone%s of them has a %sbed", new Object[]{TextFormatting.RED, TextFormatting.WHITE, TextFormatting.RED})));
                    ((Entity)entityPlayerMP).sendMessage(new TextComponentString(String.format("%s%d/%d Beds", new Object[]{TextFormatting.YELLOW, n2, n})));
                    return;
                }

               World world = entityPlayerMP.world;
               BlockPos blockPos = this.findTreeBase(world, fallTreePacket.treePos);
               HashSet<BlockPos> hashSet = TribeTask.createFallTreeTask(world, blockPos, uUID);
               ModNetwork.network.sendTo((IMessage)new SendBlocksPacket(hashSet, true), messageContext.getServerHandler().player);
           });
           return null;
       }

      BlockPos findTreeBase(World world, BlockPos blockPos) {
         if (world.getBlockState(blockPos.add(0, -1, 0)).getBlock() instanceof BlockLog) {
            return this.findTreeBase(world, blockPos.add(0, -1, 0));
         }

         if (world.getBlockState(blockPos.add(1, -1, 0)).getBlock() instanceof BlockLog) {
            return this.findTreeBase(world, blockPos.add(1, -1, 0));
         }

         if (world.getBlockState(blockPos.add(-1, -1, 0)).getBlock() instanceof BlockLog) {
            return this.findTreeBase(world, blockPos.add(-1, -1, 0));
         }

         if (world.getBlockState(blockPos.add(0, -1, 1)).getBlock() instanceof BlockLog) {
            return this.findTreeBase(world, blockPos.add(0, -1, 1));
         }

         if (world.getBlockState(blockPos.add(0, -1, -1)).getBlock() instanceof BlockLog) {
            return this.findTreeBase(world, blockPos.add(0, -1, -1));
         }

         if (world.getBlockState(blockPos.add(-1, -1, -1)).getBlock() instanceof BlockLog) {
            return this.findTreeBase(world, blockPos.add(-1, -1, -1));
         }

         if (world.getBlockState(blockPos.add(1, -1, 1)).getBlock() instanceof BlockLog) {
            return this.findTreeBase(world, blockPos.add(1, -1, 1));
         }

         if (world.getBlockState(blockPos.add(-1, -1, 1)).getBlock() instanceof BlockLog) {
            return this.findTreeBase(world, blockPos.add(-1, -1, 1));
         }

         return world.getBlockState(blockPos.add(1, -1, -1)).getBlock() instanceof BlockLog ? this.findTreeBase(world, blockPos.add(1, -1, -1)) : blockPos;

      }

   }
}
