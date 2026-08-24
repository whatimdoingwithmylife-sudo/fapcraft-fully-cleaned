package com.trolmastercard.sexmod.entity.ai;

import com.trolmastercard.sexmod.ModConstants;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import java.util.UUID;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public abstract class GirlCompanionAI extends EntityAIBase {
   public GirlEntity girl;
   public EntityPlayer owner;
   public PathNavigate navigator;
   public EntityDataManager dataManager;
   public GirlCompanionAI.a currentState = GirlCompanionAI.a.IDLE;
   public static final double WALK_SPEED = 0.5;
   public static final double RUN_SPEED = 0.7;
   public static final int FOLLOW_LINGER_TICKS = 60;

   public GirlCompanionAI(GirlEntity girl2) {
      this.girl = girl2;
      this.navigator = girl2.getNavigator();
      this.dataManager = girl2.getDataManager();
   }

   protected void teleportToOwner() {
      int i = 0;

      BlockPos blockPos;
      do {
         blockPos = this.owner.getPosition().add(ModConstants.RANDOM.nextInt(10), 0, ModConstants.RANDOM.nextInt(10));
      } while (++i < 20 && !this.girl.attemptTeleport((double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ()));

      if (i >= 20) {
         this.girl.setPosition(this.owner.posX, this.owner.posY, this.owner.posZ);
      }

      this.girl.motionX = 0.0;
      this.girl.motionY = 0.0;
      this.girl.motionZ = 0.0;
   }

   protected double updateMovementSpeed() {
      float f = this.girl.getDistance(this.owner);
      double d;
      GirlEntity.a var4;
      if (this.owner.isSprinting()) {
         d = 0.7;
         var4 = GirlEntity.a.RUN;
      } else {
         d = 0.5;
         var4 = GirlEntity.a.WALK;
      }

      double d3 = Math.floor((double)(f / 5.0F)) * 0.2;
      d += d3;
      if (this.girl.isInWater()) {
         d *= 60.0;
         var4 = GirlEntity.a.WALK;
      }

      this.navigator.setSpeed(d);
      this.girl.setMovementState(var4);
      return d;
   }

   @Override
   public void resetTask() {
      this.navigator.clearPath();
      this.currentState = GirlCompanionAI.a.IDLE;
      this.girl.setCurrentAction(SexAction.NULL);
      this.dataManager.set(GirlEntity.MASTER, "");
      this.navigator = null;
      this.dataManager = null;
      this.owner = null;
   }

   @Override
   public boolean shouldExecute() {
      return !this.girl.getDataManager().get(GirlEntity.MASTER).equals("");
   }

   @Override
   public boolean shouldContinueExecuting() {
      String string = this.dataManager.get(GirlEntity.MASTER);
      return !string.equals("") && this.girl.world.getPlayerEntityByUUID(UUID.fromString(string)) != null;
   }

   @Override
   public void startExecuting() {
      this.navigator = this.girl.getNavigator();
      this.dataManager = this.girl.getDataManager();
      this.owner = this.girl.world.getPlayerEntityByUUID(UUID.fromString(this.dataManager.get(GirlEntity.MASTER)));
   }

   @Override
   public void updateTask() {
      this.currentState = this.computeState();
      if (this.girl.watchClosestAI != null) {
         this.girl.watchClosestAI.enabled = this.currentState == GirlCompanionAI.a.IDLE;
      }

      this.handleState(this.currentState);
   }

   protected abstract GirlCompanionAI.a computeState();

   protected abstract void handleState(GirlCompanionAI.a var1);

   @SubscribeEvent
   public void onGirlDeath(LivingDeathEvent livingDeathEvent) {
      if (livingDeathEvent.getEntityLiving() instanceof GirlEntity) {
         GirlEntity girl = (GirlEntity)livingDeathEvent.getEntityLiving();
         if (!girl.getDataManager().get(GirlEntity.MASTER).equals("")) {
            livingDeathEvent.setCanceled(true);
         }
      }
   }

   public static enum a {
      ATTACK,
      FOLLOW,
      IDLE,
      RIDE,
      DOWNED;
   }
}
