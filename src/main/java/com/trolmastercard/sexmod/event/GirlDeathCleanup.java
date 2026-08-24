package com.trolmastercard.sexmod.event;

import com.trolmastercard.sexmod.entity.GirlEntity;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class GirlDeathCleanup {
   @SubscribeEvent(
      priority = EventPriority.LOW
   )
   public void onLivingDeath(LivingDeathEvent livingDeathEvent) {
      if (livingDeathEvent.getEntity() instanceof GirlEntity) {
         GirlEntity girl = (GirlEntity)livingDeathEvent.getEntity();
         GirlEntity.getAllGirls().remove(girl);
      }
   }
}
