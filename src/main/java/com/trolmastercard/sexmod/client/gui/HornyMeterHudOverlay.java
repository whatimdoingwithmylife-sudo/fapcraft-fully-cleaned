package com.trolmastercard.sexmod.client.gui;

import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.util.MathUtil;
import net.minecraft.client.Minecraft;

@SideOnly(Side.CLIENT)
public class HornyMeterHudOverlay extends Gui {
   static ResourceLocation BUTTONS_TEXTURE = new ResourceLocation("sexmod", "textures/gui/buttons.png");
   static ResourceLocation HORNY_METER_TEXTURE = new ResourceLocation("sexmod", "textures/gui/hornymeter.png");
   public static boolean isVisible = false;
   public static double hornyLevel = 0.0;
   static double displayedLevel = hornyLevel;
   static float slideProgress = 0.0F;
   static float climaxAnimProgress = 0.0F;
   static boolean isClimaxing = false;
   static boolean hasControlsHint = true;

   public static void show() {
      if (isVisible) {
         return;
      }

      reset();
      isVisible = true;
      hasControlsHint = true;
   }

   public static void show(boolean flag) {
      if (isVisible) {
         return;
      }

      reset();
      isVisible = true;
      hasControlsHint = flag;
   }

   public static void hide() {
      reset();
      isVisible = false;
      hasControlsHint = true;
   }

   public static boolean isVisible() {
      return isVisible;
   }

   @SubscribeEvent
   public void onRenderGameOverlay(RenderGameOverlayEvent renderGameOverlayEvent) {
      if (!isVisible || renderGameOverlayEvent.getType() != RenderGameOverlayEvent.ElementType.TEXT) {
         return;
      }

      Minecraft minecraft = Minecraft.getMinecraft();
      if (slideProgress < 1.0f) {
         slideProgress += minecraft.getTickLength() / 25.0f;
      } else {
         slideProgress = 1.0f;
      }

      GL11.glPushMatrix();
      minecraft.renderEngine.bindTexture(BUTTONS_TEXTURE);
      GL11.glScalef(0.35f, 0.35f, 0.35f);
      if (hornyLevel >= 1.0) {
         if (AnimationInputLock.jumping) {
            isClimaxing = true;
         }

         int n = isClimaxing ? 54 : 0;
         this.drawTexturedModalRect(240, 160, 0, 108 + n, 256, 52);
      }

      if (hasControlsHint && !isClimaxing) {
         int i = AnimationInputLock.sneaking ? 54 : 0;
         this.drawTexturedModalRect((int)MathUtil.lerp(-200.0f, 98.0f, slideProgress), 405, 0, i, 158, 54);
      }

      GL11.glScalef(2.857143f, 2.857143f, 2.857143f);
      minecraft.renderEngine.bindTexture(HORNY_METER_TEXTURE);
      GL11.glScalef(0.75f, 0.75f, 0.75f);
      this.drawTexturedModalRect(10, (int)MathUtil.lerp(-200.0f, 10.0f, slideProgress), 0, 0, 146, 175);
      displayedLevel = MathUtil.lerp(displayedLevel, hornyLevel, (double)minecraft.getTickLength());
      int n = (int)MathUtil.lerp(0.0, 160.0, displayedLevel);
      int i5 = (int)MathUtil.lerp(167.0, 8.0, displayedLevel);
      double d = MathUtil.lerp(178.0, 18.0, displayedLevel);
      if (isClimaxing) {
         this.drawTexturedModalRect(67, (int)MathUtil.lerp(18.0f, -300.0f, climaxAnimProgress += minecraft.getTickLength() / 15.0f), 159, 8, 32, 160);
      } else {
         this.drawTexturedModalRect(67, (int)MathUtil.lerp(-45.0, d, (double)slideProgress), 159, i5, 32, n);
         this.drawTexturedModalRect(120, (int)MathUtil.lerp(-58.0, MathUtil.lerp(178.0, 149.0, 1.0 - displayedLevel), (double)slideProgress), 212, (int)MathUtil.lerp(169.0, 141.0, 1.0 - displayedLevel), 28, (int)MathUtil.lerp(1.0, 29.0, 1.0 - displayedLevel));
         this.drawTexturedModalRect(18, (int)MathUtil.lerp(-58.0, MathUtil.lerp(178.0, 149.0, 1.0 - displayedLevel), (double)slideProgress), 212, (int)MathUtil.lerp(169.0, 141.0, 1.0 - displayedLevel), 28, (int)MathUtil.lerp(1.0, 29.0, 1.0 - displayedLevel));
      }

      GL11.glPopMatrix();
   }

   public static void addProgress(double d) {
      hornyLevel = Math.min(hornyLevel + d, 1.0);
   }

   public static void reset() {
      // BUG (suspected): slideProgress, displayedLevel and climaxAnimProgress are not reset here,
      // so the slide-in / climax animations only play fully the first time the HUD is shown.
      hornyLevel = 0.0;
      isClimaxing = false;
   }

}
