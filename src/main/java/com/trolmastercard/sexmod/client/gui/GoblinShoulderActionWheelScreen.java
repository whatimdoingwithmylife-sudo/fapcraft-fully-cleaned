package com.trolmastercard.sexmod.client.gui;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.GoblinEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.util.MiscUtil;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.input.Keyboard;
import com.trolmastercard.sexmod.ClientProxy;

public class GoblinShoulderActionWheelScreen extends GuiScreen {
   static final float OFFSCREEN_OFFSET = 100.0F;
   static final float HOVER_SLIDE_DISTANCE = 15.0F;
   static final float ICON_SLIDE_DISTANCE = 5.0F;
   static final float HOVER_SCALE_FACTOR = 0.5F;
   static final float ICON_SCALE_FACTOR = 0.5F;
   static final ResourceLocation WHEEL_TEXTURE = new ResourceLocation("sexmod", "textures/gui/command.png");
   float openProgress = 0.0F;
   float leftHoverProgress = 0.0F;
   float rightHoverProgress = 0.0F;
   float upperHoverProgress = 0.0F;
   float lowerHoverProgress = 0.0F;
   GirlEntity girl;
   boolean isGoblin = false;

   public GoblinShoulderActionWheelScreen(GirlEntity girl2) {
      this.girl = girl2;
      this.isGoblin = girl2 instanceof GoblinEntity;
   }

   @Override
   public void onGuiClosed() {
      super.onGuiClosed();
      if (this.upperHoverProgress == 0.0f && this.lowerHoverProgress == 0.0f && this.leftHoverProgress == 0.0f) {
         return;
      }

      if (this.leftHoverProgress > 0.0f) {
         this.startThrowing();
         return;
      }

      if (!this.isGoblin) {
         return;
      }

      if (this.upperHoverProgress > this.lowerHoverProgress) {
         this.startPaizuri();
      } else {
         this.startNelson();
      }
   }

   void startPaizuri() {
      if (this.isGoblin) {
         ((GoblinEntity)this.girl).beginPaizuriScene(Minecraft.getMinecraft().player.getPersistentID());
      }

   }

   void startNelson() {
      ((GoblinEntity)this.girl).beginNelsonScene(Minecraft.getMinecraft().player.getPersistentID());
   }

   void startThrowing() {
      if (this.girl.getPartnerUuid() != null) {
         return;
      }

      this.girl.setCurrentAction(SexAction.START_THROWING);
   }

   @Override
   public void handleKeyboardInput() throws IOException {
      if (ClientProxy.keyBindings[0].getKeyCode() == Keyboard.getEventKey() && !Keyboard.getEventKeyState()) {
         Minecraft.getMinecraft().player.closeScreen();
         return;
      }

      super.handleKeyboardInput();
   }

   @Override
   public void drawScreen(int i, int i3, float f) {
      super.drawScreen(i, i3, f);
      GL11.glEnable(3042);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glBlendFunc(770, 771);

      try {
         this.openProgress = Math.min(1.0F, this.openProgress + this.mc.getTickLength() / 5.0F);
      } catch (NullPointerException nullPointerException) {
         // BUG (suspected): NPE swallowed by ZKM; most likely this.mc is null when the screen renders before initGui/transition frames.
      }

      float f5 = (float)this.easeOutBack((double)this.openProgress);
      float f6 = (1.0F - f5) * 100.0F;

      this.leftHoverProgress += (i < this.width / 2 ? 1 : -1) * this.mc.getTickLength();
      this.rightHoverProgress += (i > this.width / 2 ? 1 : -1) * this.mc.getTickLength();
      this.upperHoverProgress += (i3 < this.height / 2 - 1 ? 1 : -1) * this.mc.getTickLength();
      this.lowerHoverProgress += (i3 > this.height / 2 ? 1 : -1) * this.mc.getTickLength();
      this.leftHoverProgress = MiscUtil.clamp(this.leftHoverProgress, 0.0F, 1.0F);
      this.rightHoverProgress = MiscUtil.clamp(this.rightHoverProgress, 0.0F, 1.0F);
      this.upperHoverProgress = MiscUtil.clamp(this.upperHoverProgress, 0.0F, 1.0F);
      this.lowerHoverProgress = MiscUtil.clamp(this.lowerHoverProgress, 0.0F, 1.0F);
      GlStateManager.pushMatrix();
      GlStateManager.translate((float)this.width / 2.0F, (float)this.height / 2.0F, 0.0F);
      GlStateManager.scale(f5, f5, f5);
      this.mc.renderEngine.bindTexture(WHEEL_TEXTURE);
      GlStateManager.pushMatrix();
      GlStateManager.scale(1.0F + this.leftHoverProgress * 0.5F, 1.0F + this.leftHoverProgress * 0.5F, 1.0F);
      this.drawTexturedModalRect(-62.0F + f6 - this.leftHoverProgress * 15.0F, f6 - 32.0F, 0, 0, 64, 64);
      this.drawTexturedModalRect(-62.0F + f6 - this.leftHoverProgress * 15.0F, f6 - 32.0F, 64, 128, 64, 64);
      GlStateManager.popMatrix();
      if (!this.isGoblin) {
         GlStateManager.popMatrix();
         GL11.glDisable(3042);
         return;
      }

      GlStateManager.pushMatrix();
      GlStateManager.scale(1.0F - this.rightHoverProgress, 1.0F - this.rightHoverProgress, 1.0F);
      this.drawTexturedModalRect(-2.0F - f6 + this.rightHoverProgress * 32.0F, -f6 - 32.0F, 0, 0, 64, 64);
      this.drawTexturedModalRect(-2.0F - f6 + this.rightHoverProgress * 32.0F, -f6 - 32.0F, 0, 128, 64, 64);
      GlStateManager.popMatrix();
      if (this.rightHoverProgress > 0.0F) {
         GlStateManager.pushMatrix();
         GlStateManager.scale(
            -1.0F + this.rightHoverProgress + 1.0F + this.upperHoverProgress * 0.5F,
            -1.0F + this.rightHoverProgress + 1.0F + this.upperHoverProgress * 0.5F,
            1.0F
         );
         this.drawTexturedModalRect(-2.0F - f6 + this.upperHoverProgress * 5.0F, -f6 - 64.0F - this.upperHoverProgress * 5.0F / 2.0F, 0, 0, 64, 64);
         this.drawTexturedModalRect(-2.0F - f6 + this.upperHoverProgress * 5.0F, -f6 - 64.0F - this.upperHoverProgress * 5.0F / 2.0F, 128, 128, 64, 64);
         GlStateManager.popMatrix();
         GlStateManager.pushMatrix();
         GlStateManager.scale(
            -1.0F + this.rightHoverProgress + 1.0F + this.lowerHoverProgress * 0.5F,
            -1.0F + this.rightHoverProgress + 1.0F + this.lowerHoverProgress * 0.5F,
            1.0F
         );
         this.drawTexturedModalRect(-2.0F - f6 + this.lowerHoverProgress * 5.0F, -f6 + this.lowerHoverProgress * 5.0F / 2.0F, 0, 0, 64, 64);
         this.drawTexturedModalRect(-2.0F - f6 + this.lowerHoverProgress * 5.0F, -f6 + this.lowerHoverProgress * 5.0F / 2.0F, 192, 128, 64, 64);
         GlStateManager.popMatrix();
      }

      GlStateManager.popMatrix();
      GL11.glDisable(3042);
   }

   double easeOutBack(double d) {
      double d4 = 1.70158;
      double d5 = d4 + 1.0;
      return 1.0 + d5 * Math.pow(d - 1.0, 3.0) + d4 * Math.pow(d - 1.0, 2.0);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }

}
