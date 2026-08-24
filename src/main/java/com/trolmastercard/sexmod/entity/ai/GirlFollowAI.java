package com.trolmastercard.sexmod.entity.ai;

import com.trolmastercard.sexmod.entity.GirlEntity;

public class GirlFollowAI extends GirlCompanionAI {
   int followLingerTicks = 0;
   int idleTicks = 0;

   public GirlFollowAI(GirlEntity girl) {
      super(girl);
   }

   @Override
   public void resetTask() {
      super.resetTask();
      this.girl.jumpMovementFactor = 0.02F;
   }

   @Override
   protected GirlCompanionAI.a computeState() {
      boolean bl = this.girl.getDistance(this.owner) > 5.0F;
      if (this.girl.getPartnerUuid() == null && !bl && this.currentState == GirlCompanionAI.a.FOLLOW) {
         // Near the owner while already following: linger in FOLLOW for up to 60 ticks.
         if (++this.followLingerTicks <= 60) {
            bl = true;
         } else {
            bl = false;
            this.followLingerTicks = 0;
         }
      }

      return bl ? GirlCompanionAI.a.FOLLOW : GirlCompanionAI.a.IDLE;
   }

   @Override
   protected void handleState(GirlCompanionAI.a value) {
      switch (value) {
         case FOLLOW:
            double d = (double)this.girl.getDistance(this.owner);

            if ((double)this.navigator.getPathSearchRange() > d) {
               this.navigator.clearPath();
               this.navigator.tryMoveToEntityLiving(this.owner, 0.5);
            } else {
               this.teleportToOwner();
            }

            this.idleTicks = 300;
            this.updateMovementSpeed();
            break;
         case IDLE:
            this.updateMovementSpeed();
      }
   }

   @Override
   protected double updateMovementSpeed() {
      float f = this.girl.getDistance(this.owner);
      float f3 = 0.02F;
      double d = Math.min(0.7, Math.floor((double)(f / 3.0F)) * 0.05);
      f3 = (float)((double)f3 + d);
      this.girl.jumpMovementFactor = f3;
      return (double)f3;
   }
}
