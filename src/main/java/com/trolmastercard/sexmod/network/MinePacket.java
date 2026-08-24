package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import java.util.HashSet;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.tribe.TribeManager;
import com.trolmastercard.sexmod.entity.tribe.TribeTask;
import com.trolmastercard.sexmod.init.ModNetwork;
import java.util.UUID;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class MinePacket implements IMessage {
   boolean isValid = false;
   BlockPos startPos;
   EnumFacing facing;

   public MinePacket() {
   }

   public MinePacket(BlockPos blockPos, EnumFacing facing2) {
      this.startPos = blockPos;
      this.facing = facing2;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.startPos = new BlockPos(byteBuf.readInt(), byteBuf.readInt(), byteBuf.readInt());
      this.facing = EnumFacing.byName(ByteBufUtils.readUTF8String(byteBuf));
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      byteBuf.writeInt(this.startPos.getX());
      byteBuf.writeInt(this.startPos.getY());
      byteBuf.writeInt(this.startPos.getZ());
      ByteBufUtils.writeUTF8String(byteBuf, this.facing.getName());
   }

   public static class Handler implements IMessageHandler<MinePacket, IMessage> {
      public IMessage onMessage(MinePacket minePacket, MessageContext messageContext) {
         if (!minePacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("received an invalid Message @Mine :(");
            return null;
         }
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            EntityPlayerMP entityPlayerMP = messageContext.getServerHandler().player;
            UUID uUID = TribeManager.getTribeIdForPlayer(entityPlayerMP.getPersistentID());
            if (uUID == null) {
               return;
            }

            int n = TribeManager.getMemberCount(uUID);
            int n2 = (int)Math.floor((double)TribeManager.getBeds(uUID).size() / 2.0);
            if (n > n2) {
               ((Entity)entityPlayerMP).sendMessage(new TextComponentString(String.format("sUr Tribe will only work for you, if %severyone%s of them has a %sbed", new Object[]{TextFormatting.RED, TextFormatting.WHITE, TextFormatting.RED})));
               ((Entity)entityPlayerMP).sendMessage(new TextComponentString(String.format("%s%d/%d Beds", new Object[]{TextFormatting.YELLOW, n2, n})));
               return;
            }

            HashSet<BlockPos> hashSet = this.buildTunnelBlocks(minePacket.startPos, minePacket.facing);
            World world = messageContext.getServerHandler().player.world;
            for (BlockPos blockPos : hashSet) {
               IBlockState iBlockState = world.getBlockState(blockPos);
               if (iBlockState.getBlock().getBlockHardness(iBlockState, world, blockPos) < 0.0f) {
                  ((EntityPlayer)entityPlayerMP).sendStatusMessage(new TextComponentString("This area contains Bedrock and cannot be mined"), true);
                  return;
               }
            }
            TribeTask tribeTask = new TribeTask(minePacket.startPos, TribeTask.a.MINE, hashSet, minePacket.facing);
            TribeManager.addTask(uUID, tribeTask);
            ModNetwork.network.sendTo((IMessage)new SendBlocksPacket(hashSet, true), messageContext.getServerHandler().player);
         });
         return null;
      }

      HashSet<BlockPos> buildTunnelBlocks(BlockPos blockPos, EnumFacing facing) {
         HashSet set = new HashSet();
         BlockPos blockPos2 = blockPos;

         for (int i = 0; i < 30; i++) {
            set.add(blockPos2.subtract(this.getPerpendicularOffset(facing)));
            set.add(blockPos2.subtract(this.getPerpendicularOffset(facing)).up());
            set.add(blockPos2.subtract(this.getPerpendicularOffset(facing)).up().up());
            set.add(blockPos2);
            set.add(blockPos2.up());
            set.add(blockPos2.up().up());
            set.add(blockPos2.add(this.getPerpendicularOffset(facing)));
            set.add(blockPos2.add(this.getPerpendicularOffset(facing)).up());
            set.add(blockPos2.add(this.getPerpendicularOffset(facing)).up().up());
            blockPos2 = blockPos2.add(facing.getDirectionVec());
         }

         return set;
      }

      BlockPos getPerpendicularOffset(EnumFacing facing) {
         Vec3i vec3i = facing.getDirectionVec();
         return new BlockPos(vec3i.getZ(), vec3i.getY(), -vec3i.getX());
      }

   }
}
