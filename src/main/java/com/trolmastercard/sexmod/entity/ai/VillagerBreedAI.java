package com.trolmastercard.sexmod.entity.ai;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.world.World;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.fml.common.eventhandler.Event;

public class VillagerBreedAI extends EntityAIBase {
   private final EntityVillager villager;
   private EntityVillager mate;
   private final World world;
   private int breedingTicks;

   public VillagerBreedAI(EntityVillager entityVillager) {
      this.villager = entityVillager;
      this.world = entityVillager.world;
      this.setMutexBits(3);
   }

   @Override
   public boolean shouldExecute() {
      if (this.breedingTicks != 0) {
         return false;
      }

      Entity entity = this.world.findNearestEntityWithinAABB(EntityVillager.class, this.villager.getEntityBoundingBox().grow(8.0, 3.0, 8.0), this.villager);

      if (entity == null) {
         return false;
      }

      this.mate = (EntityVillager)entity;
      return true;
   }

   @Override
   public void startExecuting() {
      this.breedingTicks = 300;
      this.villager.setMating(true);
   }

   @Override
   public void resetTask() {
   }

   @Override
   public boolean shouldContinueExecuting() {
      return true;
   }

   @Override
   public void updateTask() {
      this.breedingTicks--;
      this.villager.getLookHelper().setLookPositionWithEntity(this.mate, 10.0F, 30.0F);
      if (this.villager.getDistanceSq(this.mate) > 2.25) {
         this.villager.getNavigator().tryMoveToEntityLiving(this.mate, 0.25);
      }

      if (this.breedingTicks <= 0) {
         this.spawnBaby();
         this.villager.tasks.removeTask(this);
      }

      if (this.villager.getRNG().nextInt(35) == 0) {
         this.world.setEntityState(this.villager, (byte)12);
      }
   }

   private void spawnBaby() {
      EntityAgeable entityAgeable = this.villager.createChild(this.mate);
      this.mate.setGrowingAge(6000);
      this.villager.setGrowingAge(6000);
      this.mate.setIsWillingToMate(false);
      this.villager.setIsWillingToMate(false);
      BabyEntitySpawnEvent babyEntitySpawnEvent = new BabyEntitySpawnEvent((EntityLiving)this.villager, (EntityLiving)this.mate, entityAgeable);
      if (MinecraftForge.EVENT_BUS.post((Event)babyEntitySpawnEvent) || babyEntitySpawnEvent.getChild() == null) {
         return;
      }

      entityAgeable = babyEntitySpawnEvent.getChild();
      entityAgeable.setGrowingAge(-24000);
      entityAgeable.setLocationAndAngles(this.villager.posX, this.villager.posY, this.villager.posZ, 0.0F, 0.0F);
      this.world.spawnEntity(entityAgeable);
      this.world.setEntityState(entityAgeable, (byte)12);
   }
}
