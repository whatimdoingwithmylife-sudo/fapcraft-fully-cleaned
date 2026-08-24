package com.trolmastercard.sexmod.entity.tribe;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.KoboldEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLog;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;

public class TribeTask {
   public static final int MINE_TUNNEL_LENGTH = 30;
   BlockPos position;
   TribeTask.a kind;
   HashSet<BlockPos> blocks;
   List<KoboldEntity> workers = new ArrayList<>();
   EnumFacing facing = EnumFacing.NORTH;

   public TribeTask(BlockPos blockPos, TribeTask.a value, HashSet<BlockPos> set) {
      this.position = blockPos;
      this.kind = value;
      this.blocks = set;
   }

   public TribeTask(BlockPos blockPos, TribeTask.a value, HashSet<BlockPos> set, EnumFacing facing2) {
      this.position = blockPos;
      this.kind = value;
      this.blocks = set;
      this.facing = facing2;
   }

   public EnumFacing getFacing() {
      return this.facing;
   }

   public BlockPos getPosition() {
      return this.position;
   }

   public TribeTask.a getKind() {
      return this.kind;
   }

   public HashSet<BlockPos> getBlocks() {
      return this.blocks;
   }

   public void addBlock(BlockPos blockPos) {
      this.blocks.add(blockPos);
   }

   public void addBlocks(HashSet<BlockPos> set) {
      this.blocks.addAll(set);
   }

   public void removeBlock(BlockPos blockPos) {
      this.blocks.remove(blockPos);
   }

   public void removeBlocks(HashSet<BlockPos> set) {
      if (!set.isEmpty()) {
         this.blocks.removeAll(set);
      }
   }

   public boolean containsBlock(BlockPos blockPos) {
      return this.blocks.contains(blockPos);
   }

   public boolean tryAddWorker(KoboldEntity koboldEntity) {
      if (this.kind.maxWorkers <= this.workers.size()) {
         return false;
      }

      this.workers.add(koboldEntity);
      return true;
   }

   public List<KoboldEntity> getWorkers() {
      return this.workers;
   }

   public void clearWorkers() {
      for (KoboldEntity var2 : this.workers) {
         if (var2.getPartnerUuid() == null) {
            var2.setNoGravity(false);
            var2.noClip = false;
            var2.setCurrentAction(SexAction.NULL);
            var2.getDataManager().set(GirlEntity.SHOULD_BE_AT_TARGET_POS, false);
         }
      }

      this.workers.clear();
   }

   public void removeWorker(KoboldEntity koboldEntity) {
      this.workers.remove(koboldEntity);
   }

   public boolean isFull() {
      return this.kind.maxWorkers <= this.workers.size();
   }

   public boolean hasWorker(KoboldEntity koboldEntity) {
      return this.workers.contains(koboldEntity);
   }

   public static HashSet<BlockPos> createFallTreeTask(World world, BlockPos blockPos, UUID uUID) {
      BlockPos blockPos2 = blockPos;
      while (!TribeTask.hasGroundBelow(world, blockPos2)) {
         // BUGFIX (R-c): was `blockPos.down()`, re-assigning the same offset every iteration
         // (infinite loop whenever the ground is more than one block below the given position).
         blockPos2 = blockPos2.down();
      }
      BlockPos blockPos3 = blockPos;
      while (!TribeTask.isTreeTop(world, blockPos3)) {
         blockPos3 = blockPos3.up();
      }
      HashSet<BlockPos> hashSet = new HashSet<>();
      int n = blockPos3.getY() - blockPos2.getY();
      for (int i = 0; i <= n; ++i) {
         hashSet.add(blockPos2.add(0, i, 0));
      }
      HashSet<BlockPos> hashSet2 = TribeTask.collectConnectedLogs(world, blockPos2);
      HashSet<BlockPos> hashSet3 = new HashSet<>();
      for (BlockPos blockPos6 : hashSet2) {
         if (blockPos6.getX() == blockPos2.getX() && blockPos6.getZ() == blockPos2.getZ()) {
            hashSet3.add(blockPos6);
         }
      }
      for (BlockPos blockPos4 : hashSet3) {
         hashSet2.remove(blockPos4);
      }
      hashSet.addAll(hashSet2);
      HashSet<BlockPos> hashSet4 = new HashSet<>();
      for (BlockPos blockPos5 : hashSet) {
         for (TribeTask tribeTask : TribeManager.getTasks(uUID)) {
            if (tribeTask.getBlocks().contains(blockPos5)) {
               hashSet4.add(blockPos5);
               break;
            }
         }
      }
      hashSet.removeAll(hashSet4);
      TribeTask tribeTask = new TribeTask(blockPos2, a.FALL_TREE, hashSet);
      TribeManager.addTask(uUID, tribeTask);
      return hashSet;
   }

   static boolean isTreeTop(World world, BlockPos blockPos) {
      Block block = world.getBlockState(blockPos.up()).getBlock();
      return !(block instanceof BlockLog);
   }

   static boolean hasGroundBelow(World world, BlockPos blockPos) {
      IBlockState iBlockState = world.getBlockState(blockPos.down());
      return !(iBlockState instanceof BlockLog) && iBlockState.getMaterial() != Material.AIR;
   }

   static HashSet<BlockPos> collectConnectedLogs(World world, BlockPos blockPos) {
      return floodFillLogs(world, blockPos, new HashSet<>());
   }

   static HashSet<BlockPos> floodFillLogs(World world, BlockPos blockPos, HashSet<BlockPos> set) {
      if (set.contains(blockPos)) {
         return new HashSet<>();
      }

      set.add(blockPos);
      if (world.getBlockState(blockPos.add(1, 0, 0)).getBlock() instanceof BlockLog) {
         set.addAll(floodFillLogs(world, blockPos.add(1, 0, 0), set));
      }

      if (world.getBlockState(blockPos.add(-1, 0, 0)).getBlock() instanceof BlockLog) {
         set.addAll(floodFillLogs(world, blockPos.add(-1, 0, 0), set));
      }

      if (world.getBlockState(blockPos.add(0, 0, 1)).getBlock() instanceof BlockLog) {
         set.addAll(floodFillLogs(world, blockPos.add(0, 0, 1), set));
      }

      if (world.getBlockState(blockPos.add(0, 0, -1)).getBlock() instanceof BlockLog) {
         set.addAll(floodFillLogs(world, blockPos.add(0, 0, -1), set));
      }

      if (world.getBlockState(blockPos.add(1, 0, 1)).getBlock() instanceof BlockLog) {
         set.addAll(floodFillLogs(world, blockPos.add(1, 0, 1), set));
      }

      if (world.getBlockState(blockPos.add(-1, 0, -1)).getBlock() instanceof BlockLog) {
         set.addAll(floodFillLogs(world, blockPos.add(-1, 0, -1), set));
      }

      if (world.getBlockState(blockPos.add(-1, 0, 1)).getBlock() instanceof BlockLog) {
         set.addAll(floodFillLogs(world, blockPos.add(-1, 0, 1), set));
      }

      if (world.getBlockState(blockPos.add(1, 0, -1)).getBlock() instanceof BlockLog) {
         set.addAll(floodFillLogs(world, blockPos.add(1, 0, -1), set));
      }

      if (world.getBlockState(blockPos.add(0, 1, 0)).getBlock() instanceof BlockLog) {
         set.addAll(floodFillLogs(world, blockPos.add(0, 1, 0), set));
      }

      if (world.getBlockState(blockPos.add(1, 1, 0)).getBlock() instanceof BlockLog) {
         set.addAll(floodFillLogs(world, blockPos.add(1, 1, 0), set));
      }

      if (world.getBlockState(blockPos.add(-1, 1, 0)).getBlock() instanceof BlockLog) {
         set.addAll(floodFillLogs(world, blockPos.add(-1, 1, 0), set));
      }

      if (world.getBlockState(blockPos.add(0, 1, 1)).getBlock() instanceof BlockLog) {
         set.addAll(floodFillLogs(world, blockPos.add(0, 1, 1), set));
      }

      if (world.getBlockState(blockPos.add(0, 1, -1)).getBlock() instanceof BlockLog) {
         set.addAll(floodFillLogs(world, blockPos.add(0, 1, -1), set));
      }

      if (world.getBlockState(blockPos.add(1, 1, 1)).getBlock() instanceof BlockLog) {
         set.addAll(floodFillLogs(world, blockPos.add(1, 1, 1), set));
      }

      if (world.getBlockState(blockPos.add(-1, 1, -1)).getBlock() instanceof BlockLog) {
         set.addAll(floodFillLogs(world, blockPos.add(-1, 1, -1), set));
      }

      if (world.getBlockState(blockPos.add(-1, 1, 1)).getBlock() instanceof BlockLog) {
         set.addAll(floodFillLogs(world, blockPos.add(-1, 1, 1), set));
      }

      if (world.getBlockState(blockPos.add(1, 1, -1)).getBlock() instanceof BlockLog) {
         set.addAll(floodFillLogs(world, blockPos.add(1, 1, -1), set));
      }

      return set;
   }

   public static enum a {
      FALL_TREE(1),
      MINE(3);

      int maxWorkers;

      private a(int i) {
         this.maxWorkers = i;
      }

      int getMaxWorkers() {
         return this.maxWorkers;
      }
   }
}
