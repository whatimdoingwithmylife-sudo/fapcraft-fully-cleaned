package com.trolmastercard.sexmod.custommodel;

import com.trolmastercard.sexmod.entity.GirlEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.eventhandler.Event.Result;

public class GirlNameTagHandler {
   @SubscribeEvent
   public void onEntityInteractSpecific(EntityInteractSpecific entityInteractSpecific) {
      Entity entity = entityInteractSpecific.getTarget();

      if (!(entity instanceof GirlEntity)) {
         return;
      }

      EntityPlayer player = entityInteractSpecific.getEntityPlayer();
      ItemStack itemStack;
      if (player.getHeldItemMainhand().getItem() == Items.NAME_TAG) {
         itemStack = player.getHeldItemMainhand();
      } else {
         if (player.getHeldItemOffhand().getItem() != Items.NAME_TAG) {
            return;
         }

         itemStack = player.getHeldItemOffhand();
      }

      String string = itemStack.getDisplayName();

      if ("".equals(string)) {
         return;
      }

      ((GirlEntity)entity).setCustomName(string);
      if (!player.capabilities.isCreativeMode) {
         itemStack.shrink(1);
      }

      entityInteractSpecific.setCanceled(true);
      entityInteractSpecific.setResult(Result.DENY);
   }

}
