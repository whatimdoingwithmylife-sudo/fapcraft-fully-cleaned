package com.trolmastercard.sexmod.entity;

import java.util.UUID;
import javax.annotation.Nullable;

public interface IPlayerOwnedGirl {
   @Nullable
   UUID getOwnerUuid();

   void setOwnerUuid(UUID var1);

   int getPickupTicks();

   void setThrowTicks(int var1);

   int getThrowTicks();

   void setTicksOnGround(int var1);

   int getTicksOnGround();

   void setLastAction(SexAction var1);

   SexAction getLastAction();

   void setPickupTicks(int var1);
}
