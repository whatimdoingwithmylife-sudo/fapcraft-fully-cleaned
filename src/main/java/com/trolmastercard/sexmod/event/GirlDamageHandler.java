package com.trolmastercard.sexmod.event;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SuccubusDrainDamageSource;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;

public class GirlDamageHandler {
   @SubscribeEvent
   public void onGirlAttacked(LivingAttackEvent livingAttackEvent) {
      if (livingAttackEvent.getSource() == DamageSource.OUT_OF_WORLD) {
         return;
      }

      if (!(livingAttackEvent.getEntity() instanceof GirlEntity)) {
         return;
      }

      GirlEntity girl = (GirlEntity)livingAttackEvent.getEntity();

      if (girl instanceof PlayerGirlEntity) {
         livingAttackEvent.setCanceled(true);
         return;
      }

      // girls with an active partner are protected from damage
      livingAttackEvent.setCanceled(girl.getPartnerUuid() != null);
   }

   @SubscribeEvent
   public void onPlayerAttacked(LivingAttackEvent livingAttackEvent) {
      DamageSource damageSource = livingAttackEvent.getSource();
      if (damageSource == DamageSource.OUT_OF_WORLD || damageSource instanceof SuccubusDrainDamageSource) {
         return;
      }

      if (!(livingAttackEvent.getEntity() instanceof EntityPlayer)) {
         return;
      }

      EntityPlayer entityPlayer = (EntityPlayer)livingAttackEvent.getEntity();
      GirlEntity girlEntity = GirlEntity.getGirlByPartnerUuid(entityPlayer.getPersistentID());
      if (girlEntity == null) {
         return;
      }

      if (girlEntity.getDistance(entityPlayer) < 1.0f) {
         livingAttackEvent.setCanceled(true);
      }
   }

}
