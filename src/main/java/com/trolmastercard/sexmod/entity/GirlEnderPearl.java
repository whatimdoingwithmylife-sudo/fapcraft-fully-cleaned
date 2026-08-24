package com.trolmastercard.sexmod.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityEndGateway;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.MinecraftForge;

public class GirlEnderPearl extends EntityEnderPearl {
   public GirlEnderPearl(World world) {
      super(world);
   }

   public GirlEnderPearl(World world, EntityLivingBase livingBase) {
      super(world, livingBase);
   }

   @Override
   protected void onImpact(RayTraceResult rayTraceResult) {
      EntityLivingBase entityLivingBase = this.getThrower();
      if (rayTraceResult.typeOfHit == RayTraceResult.Type.BLOCK) {
         BlockPos blockPos = rayTraceResult.getBlockPos();
         TileEntity tileEntity = this.world.getTileEntity(blockPos);
         if (tileEntity instanceof TileEntityEndGateway) {
            TileEntityEndGateway tileEntityEndGateway = (TileEntityEndGateway)tileEntity;
            if (entityLivingBase == null) {
               tileEntityEndGateway.teleportEntity(this);
               return;
            }

            if (entityLivingBase instanceof EntityPlayerMP) {
               CriteriaTriggers.ENTER_BLOCK.trigger((EntityPlayerMP)entityLivingBase, this.world.getBlockState(blockPos));
            }

            tileEntityEndGateway.teleportEntity(entityLivingBase);
            this.setDead();
            return;
         }
      }

      for (int i = 0; i < 32; ++i) {
         this.world.spawnParticle(EnumParticleTypes.PORTAL, this.posX, this.posY + this.rand.nextDouble() * 2.0, this.posZ, this.rand.nextGaussian(), 0.0, this.rand.nextGaussian(), new int[0]);
      }

      if (this.world.isRemote) {
         return;
      }

      if (entityLivingBase != null) {
         GirlEntity girlEntity = (GirlEntity)entityLivingBase;
         if (girlEntity.homePos.distanceTo(this.getPositionVector()) < 5.0) {
            EnderTeleportEvent enderTeleportEvent = new EnderTeleportEvent(entityLivingBase, this.posX, this.posY, this.posZ, 5.0F);
            if (!MinecraftForge.EVENT_BUS.post(enderTeleportEvent)) {
               if (entityLivingBase.isRiding()) {
                  entityLivingBase.dismountRidingEntity();
               }

               entityLivingBase.setPositionAndUpdate(this.posX, this.posY, this.posZ);
               entityLivingBase.fallDistance = 0.0F;
            }
         }
      }

      this.setDead();
   }

   public static class a {
      @SubscribeEvent
      public void onEnderTeleport(EnderTeleportEvent enderTeleportEvent) {
         if (enderTeleportEvent.getEntityLiving() instanceof GirlEntity) {
            GirlEntity girl = (GirlEntity)enderTeleportEvent.getEntityLiving();
            girl.thrownPearl = null;
            girl.setCurrentAction(SexAction.NULL);
            girl.getDataManager().set(GirlEntity.SHOULD_BE_AT_TARGET_POS, false);
            girl.resetMasterState();
         }
      }
   }
}
