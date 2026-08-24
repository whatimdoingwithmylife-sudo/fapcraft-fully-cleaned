package com.trolmastercard.sexmod.client.gui;

import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.MiscUtil;
import com.trolmastercard.sexmod.util.TextureRect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class GalathFlightHudOverlay extends Gui {
   static final ResourceLocation FLIGHT_UI_TEXTURE = new ResourceLocation("sexmod", "textures/gui/galath_flight_ui.png");
   static final TextureRect BACKGROUND_RECT = new TextureRect(0, 77, 128, 41);
   static final TextureRect WING_RECT = new TextureRect(0, 0, 23, 36);
   static final TextureRect WING_HIGHLIGHT_RECT = new TextureRect(0, 36, 23, 36);
   static final TextureRect WING_JOINT_RECT = new TextureRect(23, 2, 20, 31);
   static long BOOST_COOLDOWN_MS = 3000L;
   static long REGEN_INTERVAL_MS = 5000L;
   static final long FADE_DURATION_MS = 500L;
   static final float BOOST_ANIMATION_MS = 150.0F;
   static final float DEPLETED_SCALE_FACTOR = 0.075F;
   static final float DEPLETED_Y_OFFSET = -11.25F;
   static final float[] DEPLETED_X_OFFSETS = new float[]{-14.25F, -15.5F, -16.875F};
   static final float REGEN_ANIMATION_MS = 500.0F;
   static final float REGEN_SCALE_FACTOR = -0.15F;
   static final float REGEN_Y_OFFSET = 37.5F;
   static final float[] REGEN_X_OFFSETS = new float[]{37.5F, 43.0F, 45.0F};
   static final int HUD_BOTTOM_MARGIN = 70;
   static final int HUD_BOTTOM_OFFSET = 70;
   static boolean isVisible = false;
   static Minecraft mc = Minecraft.getMinecraft();
   static int boostCharges = 3;
   static long lastBoostTime = 0L;
   static long lastRegenTime = 0L;
   static long showStartTime = 0L;
   static long hideStartTime = 9223372036854775307L;

   public static boolean canBoost() {
      if (boostCharges <= 0) {
         return false;
      }

      if (System.currentTimeMillis() - lastBoostTime > BOOST_COOLDOWN_MS) {
         return true;
      }

      return false;
   }

   public static void consumeBoost() {
      boostCharges--;
      lastBoostTime = System.currentTimeMillis();
   }

   void regenerateCharge() {
      if (boostCharges == 3) {
         return;
      }

      long l = System.currentTimeMillis();

      if (l - Math.max(lastBoostTime, lastRegenTime) < REGEN_INTERVAL_MS) {
         return;
      }

      boostCharges++;
      lastRegenTime = l;
   }

   @SubscribeEvent
   public void onRenderGameOverlay(RenderGameOverlayEvent renderGameOverlayEvent) {
      this.regenerateCharge();
      if (!isVisible) {
         return;
      }

      ScaledResolution scaledResolution = renderGameOverlayEvent.getResolution();
      int i = scaledResolution.getScaledWidth();
      int i4 = scaledResolution.getScaledHeight();
      int i5 = i / 2;
      long l = System.currentTimeMillis();

      if (l - hideStartTime > 500L) {
         hide();
         return;
      }

      mc.getTextureManager().bindTexture(FLIGHT_UI_TEXTURE);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
      GlStateManager.enableAlpha();
      float f;
      if (l < showStartTime + 500L) {
         f = (float)(l - showStartTime) / 500.0F;
      } else if (l < hideStartTime + 500L) {
         f = 1.0F + (float)(hideStartTime - l) / 500.0F;
      } else {
         f = 1.0F;
      }

      f = MiscUtil.clamp(f, 0.0F, 1.0F);
      GlStateManager.color(1.0F, 1.0F, 1.0F, f);
      this.drawTexturedRect(BACKGROUND_RECT, i5 - BACKGROUND_RECT.width / 2, i4 - 70);
      this.drawTexturedRect(WING_JOINT_RECT, (int)((float)i5 - 1.5F * (float)WING_RECT.width + 1.0F), i4 - 70 + 3);
      this.drawTexturedRect(WING_JOINT_RECT, i5 - WING_RECT.width / 2 + 1, i4 - 70 + 3);
      this.drawTexturedRect(WING_JOINT_RECT, i5 + WING_RECT.width / 2 + 1, i4 - 70 + 3);
      float f5 = (float)MathUtil.easeOutSine((double)Math.min(1.0F, (float)(l - lastBoostTime) / 150.0F));

      float f7 = f5 == 1.0F ? MiscUtil.clamp(1.0F - (float)(l - lastRegenTime) / 500.0F, 0.0F, 1.0F) : 0.0F;
      this.drawWing(1, -1.5F * (float)WING_RECT.width, f7, f5, i5, i4, f);
      this.drawWing(2, (float)(-WING_RECT.width) / 2.0F, f7, f5, i5, i4, f);
      this.drawWing(3, (float)WING_RECT.width / 2.0F, f7, f5, i5, i4, f);
   }

   void drawWing(int i, float f, float f8, float f9, int i4, int i5, float f10) {
      float f11;
      if (boostCharges >= i) {
         f11 = 0.0F;
      } else if (boostCharges < i - 1) {
         f11 = 1.0F;
      } else {
         f11 = f9;
      }

      float f12;
      if (boostCharges == i) {
         f12 = f8;
      } else {
         f12 = 0.0F;
      }

      float f13 = 1.0F + f11 * 0.075F + f12 * -0.15F;
      GlStateManager.pushMatrix();
      GlStateManager.scale(f13, f13, f13);
      GlStateManager.translate(f11 * DEPLETED_X_OFFSETS[i - 1] + f12 * REGEN_X_OFFSETS[i - 1], f11 * -11.25F + f12 * 37.5F, 0.0F);
      GlStateManager.color(1.0F, 1.0F, 1.0F, f10 - f11 - f12);
      this.drawTexturedRect(WING_RECT, (int)((float)i4 + f), i5 - 70);
      GlStateManager.resetColor();
      GlStateManager.color(1.0F, 1.0F, 1.0F, (float)Math.sin(Math.PI * (double)f11) * 0.5F);
      this.drawTexturedRect(WING_HIGHLIGHT_RECT, (int)((float)i4 + f), i5 - 70);
      GlStateManager.popMatrix();
      GlStateManager.resetColor();
   }

   public static void show() {
      if (isVisible) {
         return;
      }

      isVisible = true;
      showStartTime = System.currentTimeMillis();
      hideStartTime = 9223372036854775307L;
   }

   public static void beginHide() {
      hideStartTime = System.currentTimeMillis();
   }

   public static void hide() {
      isVisible = false;
      hideStartTime = 9223372036854775307L;
      showStartTime = 0L;
   }

   void drawTexturedRect(TextureRect textureRect, int i, int i3) {
      this.drawTexturedModalRect(i, i3, textureRect.x, textureRect.y, textureRect.width, textureRect.height);
   }

}
