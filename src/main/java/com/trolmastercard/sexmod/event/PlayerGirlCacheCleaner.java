package com.trolmastercard.sexmod.event;

import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;

public class PlayerGirlCacheCleaner {
   @SubscribeEvent
   public void onGuiOpen(GuiOpenEvent guiOpenEvent) {
      if (guiOpenEvent.getGui() instanceof GuiMainMenu || guiOpenEvent.getGui() instanceof GuiMultiplayer) {
         PlayerGirlEntity.unassignedGirls.clear();
         PlayerGirlEntity.girlsByOwnerUuid.clear();
      }
   }

}
