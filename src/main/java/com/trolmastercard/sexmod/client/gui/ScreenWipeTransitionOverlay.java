package com.trolmastercard.sexmod.client.gui;

import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.MiscUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ScreenWipeTransitionOverlay extends GuiScreen {
   public static final int TRANSITION_DELAY_MS = 1200;
   private static boolean isActive = false;
   private static double animationProgress = 0.0;
   static ResourceLocation WIPE_TEXTURE = new ResourceLocation("sexmod", "textures/gui/transitionscreen.png");
   static ResourceLocation MIRRORED_WIPE_TEXTURE = new ResourceLocation("sexmod", "textures/gui/mirroredtransitionscreen.png");
   static ResourceLocation BLACKSCREEN_TEXTURE = new ResourceLocation("sexmod", "textures/gui/blackscreen.png");

   public static boolean isActive() {
      return isActive;
   }

   public static void start() {
      isActive = true;
   }

   public static void startWithAction(Runnable runnable) {
      isActive = true;
      MiscUtil.runDelayedAsync(1200, runnable);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }

   @SubscribeEvent
   public void onRenderGameOverlay(RenderGameOverlayEvent renderGameOverlayEvent) {
      if (!isActive) {
         return;
      }

      if (renderGameOverlayEvent.getType() != ElementType.TEXT) {
         return;
      }

      Minecraft minecraft = Minecraft.getMinecraft();
      animationProgress = animationProgress + (double)(minecraft.getTickLength() * 0.75F);
      int i = minecraft.gameSettings.guiScale;
      float f;
      if (i == 1) {
         f = (float)MathUtil.lerp(-1800.0, 1000.0, 0.5 * Math.cos(animationProgress / 25.0) + 0.5);
      } else if (i == 2) {
         f = (float)MathUtil.lerp(-900.0, 750.0, 0.5 * Math.cos(animationProgress / 25.0) + 0.5);
      } else {
         f = (float)MathUtil.lerp(-900.0, 600.0, 0.5 * Math.cos(animationProgress / 25.0) + 0.5);
      }

      GlStateManager.pushMatrix();
      if (i == 1) {
         GlStateManager.scale(2.0F, 2.0F, 2.0F);
      }

      if (i == 2) {
         GlStateManager.scale(1.5, 1.5, 1.5);
      }

      minecraft.renderEngine.bindTexture(WIPE_TEXTURE);
      this.drawTexturedModalRect(f, 0.0F, 0, (int)(animationProgress * 1.5), 256, 256);
      this.drawTexturedModalRect(f, 256.0F, 0, (int)(animationProgress * 1.5), 256, 256);
      this.drawTexturedModalRect(f, 512.0F, 0, (int)(animationProgress * 1.5), 256, 256);
      minecraft.renderEngine.bindTexture(MIRRORED_WIPE_TEXTURE);
      this.drawTexturedModalRect(f + 600.0F, 0.0F, 0, (int)(animationProgress * 1.5), 256, 256);
      this.drawTexturedModalRect(f + 600.0F, 256.0F, 0, (int)(animationProgress * 1.5), 256, 256);
      this.drawTexturedModalRect(f + 600.0F, 512.0F, 0, (int)(animationProgress * 1.5), 256, 256);
      minecraft.renderEngine.bindTexture(BLACKSCREEN_TEXTURE);
      this.drawTexturedModalRect(f + 200.0F, 0.0F, 0, 0, 400, 256);
      this.drawTexturedModalRect(f + 200.0F, 256.0F, 0, 0, 400, 256);
      this.drawTexturedModalRect(f + 200.0F, 512.0F, 0, 0, 400, 256);
      if (animationProgress > 30.0) {
         HornyMeterHudOverlay.hide();
      }

      if (animationProgress > 69.0) {
         animationProgress = 0.0;
         isActive = false;
      }

      GlStateManager.popMatrix();
   }

}
