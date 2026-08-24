package com.trolmastercard.sexmod.client.gui;

import javax.swing.JFrame;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;

public class AgeWarningTriggerFrame extends JFrame {
   public boolean hasTriggered = false;

   @SubscribeEvent
   public void onClientTick(ClientTickEvent clientTickEvent) {
      if (this.hasTriggered) {
         return;
      }

      this.hasTriggered = true;
      AgeVerificationWarningWindow.showWarning();
   }

}
