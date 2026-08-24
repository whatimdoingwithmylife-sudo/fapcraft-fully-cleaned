package com.trolmastercard.sexmod.entity.ai;

import net.minecraft.block.BlockDoor;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;

public class OpenDoorAI extends EntityAIBase {
   protected EntityLiving entity;
   protected BlockPos doorPosition = BlockPos.ORIGIN;
   protected BlockDoor doorBlock;
   boolean doorClosed;
   float startOffsetX;
   float startOffsetZ;
   int closeDoorDelayTicks = 10;

   public OpenDoorAI(EntityLiving living) {
      this.entity = living;
      if (!(living.getNavigator() instanceof PathNavigateGround)) {
         throw new IllegalArgumentException("Unsupported mob type for DoorInteractGoal");
      }
   }

   @Override
   public boolean shouldExecute() {
      boolean flag = true;
      for (int i = -3; i < 5 && flag; ++i) {
         for (int j = -3; j < 5 && flag; ++j) {
            IBlockState iBlockState = this.entity.world.getBlockState(this.entity.getPosition().add(i, 0, j));
            if (iBlockState.getBlock() instanceof BlockDoor && iBlockState.getMaterial() == Material.WOOD) {
               flag = false;
            }
         }
      }

      if (flag) {
         return false;
      }

      PathNavigateGround pathNavigateGround = (PathNavigateGround)this.entity.getNavigator();
      Path path = pathNavigateGround.getPath();
      if (path == null || path.isFinished() || !pathNavigateGround.getEnterDoors()) {
         return false;
      }

      for (int i = 0; i < Math.min(path.getCurrentPathIndex() + 2, path.getCurrentPathLength()); ++i) {
         PathPoint pathPoint = path.getPathPointFromIndex(i);
         this.doorPosition = new BlockPos(pathPoint.x, pathPoint.y + 1, pathPoint.z);
         if (this.entity.getDistanceSq(this.doorPosition.getX(), this.entity.posY, this.doorPosition.getZ()) <= 2.25) {
            this.doorBlock = this.getWoodenDoorAt(this.doorPosition);
            if (this.doorBlock != null) {
               return true;
            }
         }
      }

      this.doorPosition = new BlockPos(this.entity).up();
      this.doorBlock = this.getWoodenDoorAt(this.doorPosition);
      return this.doorBlock != null;
   }

   @Override
   public boolean shouldContinueExecuting() {
      return this.closeDoorDelayTicks >= 0;
   }

   @Override
   public void startExecuting() {
      this.doorClosed = false;
      this.startOffsetX = (float)((double)((float)this.doorPosition.getX() + 0.5F) - this.entity.posX);
      this.startOffsetZ = (float)((double)((float)this.doorPosition.getZ() + 0.5F) - this.entity.posZ);
      this.doorBlock.toggleDoor(this.entity.world, this.doorPosition, true);
   }

   @Override
   public void updateTask() {
      float f = (float)((double)((float)this.doorPosition.getX() + 0.5F) - this.entity.posX);
      float f2 = (float)((double)((float)this.doorPosition.getZ() + 0.5F) - this.entity.posZ);
      float f3 = this.startOffsetX * f + this.startOffsetZ * f2;
      if (f3 < 0.0F && --this.closeDoorDelayTicks <= 0) {
         this.doorBlock.toggleDoor(this.entity.world, this.doorPosition, false);
         this.doorClosed = true;
      }
   }

   @Override
   public void resetTask() {
      this.closeDoorDelayTicks = 10;
   }

   private BlockDoor getWoodenDoorAt(BlockPos blockPos) {
      IBlockState iBlockState = this.entity.world.getBlockState(blockPos);
      Block block = iBlockState.getBlock();
      if (block instanceof BlockDoor && iBlockState.getMaterial() == Material.WOOD) {
         return (BlockDoor)block;
      }

      return null;
   }
}
