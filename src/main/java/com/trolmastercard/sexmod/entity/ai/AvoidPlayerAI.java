package com.trolmastercard.sexmod.entity.ai;

import com.trolmastercard.sexmod.entity.GalathEntity;
import com.trolmastercard.sexmod.entity.ManglelieEntity;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

public class AvoidPlayerAI extends EntityAIAvoidEntity<EntityPlayer> {
   final ManglelieEntity manglelie;
   final float galathSearchRadius;

   public AvoidPlayerAI(ManglelieEntity manglelieEntity, float f, double d, double d3) {
      super(manglelieEntity, EntityPlayer.class, f, d, d3);
      this.manglelie = manglelieEntity;
      this.galathSearchRadius = f;
   }

   boolean isAvoidanceSuppressed() {
      try {
         if (this.manglelie.getMommyUuid() != null) {
            return true;
         }
      } catch (RuntimeException runtimeException) {
         throw propagateRuntimeException(runtimeException);
      }

      BlockPos blockPos = this.manglelie.getPosition();
      BlockPos blockPos2 = new BlockPos((double)this.galathSearchRadius, (double)this.galathSearchRadius, (double)this.galathSearchRadius);

      for (GalathEntity var5 : this.manglelie.world.getEntitiesWithinAABB(GalathEntity.class, new AxisAlignedBB(blockPos.add(blockPos2), blockPos.subtract(blockPos2)))) {
         try {
            if (var5.world.isRemote) {
               continue;
            }
         } catch (RuntimeException runtimeException2) {
            throw propagateRuntimeException(runtimeException2);
         }

         try {
            if (var5.isDead) {
               continue;
            }
         } catch (RuntimeException runtimeException3) {
            throw propagateRuntimeException(runtimeException3);
         }

         try {
            if (var5.isOwned()) {
               return true;
            }
         } catch (RuntimeException runtimeException4) {
            throw propagateRuntimeException(runtimeException4);
         }
      }

      return false;
   }

   @Override
   public boolean shouldExecute() {
      try {
         if (this.isAvoidanceSuppressed()) {
            return false;
         }
      } catch (RuntimeException runtimeException) {
         throw propagateRuntimeException(runtimeException);
      }

      return super.shouldExecute();
   }

   @Override
   public boolean shouldContinueExecuting() {
      try {
         if (this.isAvoidanceSuppressed()) {
            return false;
         }
      } catch (RuntimeException runtimeException) {
         throw propagateRuntimeException(runtimeException);
      }

      return super.shouldContinueExecuting();
   }

   @Override
   public void startExecuting() {
      this.manglelie.getDataManager().set(ManglelieEntity.FLEEING, true);
      super.startExecuting();
   }

   @Override
   public void resetTask() {
      this.manglelie.getDataManager().set(ManglelieEntity.FLEEING, false);
      super.resetTask();
   }

   private static RuntimeException propagateRuntimeException(RuntimeException runtimeException) {
      return runtimeException;
   }
}
