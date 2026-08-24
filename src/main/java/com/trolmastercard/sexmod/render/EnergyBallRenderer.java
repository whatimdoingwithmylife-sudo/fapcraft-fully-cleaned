package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.EnergyBallEntity;
import com.trolmastercard.sexmod.util.ColorRGBA;
import com.trolmastercard.sexmod.util.MathUtil;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

public class EnergyBallRenderer extends Render<EnergyBallEntity> {
   public static EnergyBallRenderer instance;
   static final ColorRGBA CYAN_COLOR = new ColorRGBA(0, 255, 251, 255);
   static final ColorRGBA MAGENTA_COLOR = new ColorRGBA(255, 0, 236, 255);
   static final ColorRGBA TRANSPARENT_COLOR = new ColorRGBA(255, 255, 255, 0);
   Minecraft mc = Minecraft.getMinecraft();

   public EnergyBallRenderer(RenderManager renderManager) {
      super(renderManager);
      instance = this;
   }

   @Nullable
   protected ResourceLocation getEntityTexture(EnergyBallEntity energyBallEntity) {
      return new ResourceLocation("sexmod", "textures/entity/galath/energy_ball.png");
   }

   public void doRender(EnergyBallEntity energyBallEntity, double d, double d5, double d6, float f, float f4) {
      GL11.glDisable(2896);
      GlStateManager.enableAlpha();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 0.5F);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      EntityPlayerSP playerSp = this.mc.player;
      Vec3d vec3d = MathUtil.lerp(new Vec3d(energyBallEntity.lastTickPosX, energyBallEntity.lastTickPosY, energyBallEntity.lastTickPosZ), energyBallEntity.getPositionVector(), (double)f4);
      Vec3d vec3d2 = MathUtil.lerp(new Vec3d(playerSp.lastTickPosX, playerSp.lastTickPosY, playerSp.lastTickPosZ), playerSp.getPositionVector(), (double)f4);
      Vec3d vec3d3 = vec3d.subtract(vec3d2);

      GlStateManager.pushMatrix();
      GlStateManager.translate(vec3d3.x, vec3d3.y, vec3d3.z);
      GlStateManager.rotate(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
      byte value = (byte)(this.renderManager.options.thirdPersonView == 2 ? -1 : 1);

      GlStateManager.rotate((float)value * -this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
      GlStateManager.scale(energyBallEntity.renderScale, energyBallEntity.renderScale, energyBallEntity.renderScale);
      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferBuilder = tessellator.getBuffer();
      this.mc.renderEngine.bindTexture(this.getEntityTexture(energyBallEntity));
      ColorRGBA color2;
      ColorRGBA color3;
      if (energyBallEntity.renderScale == 1.0) {
         float f5 = (float)this.mc.world.getTotalWorldTime() + this.mc.getRenderPartialTicks();
         double d7 = 0.5 * Math.sin((double)f5 * 0.5) + 0.5;
         color2 = MathUtil.lerp(CYAN_COLOR, MAGENTA_COLOR, d7);
         color3 = MathUtil.lerp(MAGENTA_COLOR, CYAN_COLOR, d7);
      } else {
         color2 = MathUtil.lerp(TRANSPARENT_COLOR, CYAN_COLOR, energyBallEntity.renderScale);
         color3 = MathUtil.lerp(TRANSPARENT_COLOR, CYAN_COLOR, energyBallEntity.renderScale);
      }

      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      this.renderQuad(bufferBuilder, color2, 0.0F);
      tessellator.draw();
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      GlStateManager.scale(0.75F, 0.75F, 0.75F);
      GlStateManager.translate(0.0F, 0.075F, 0.0F);
      this.renderQuad(bufferBuilder, color3, 0.001F);
      tessellator.draw();
      GlStateManager.popMatrix();
      GlStateManager.disableAlpha();
      GL11.glEnable(2896);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, OpenGlHelper.lastBrightnessX, OpenGlHelper.lastBrightnessY);
   }

   void renderQuad(BufferBuilder bufferBuilder, ColorRGBA color2, float f) {
      bufferBuilder.pos(-0.25, 0.0, (double)f).tex(0.0, 0.0).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
      bufferBuilder.pos(0.25, 0.0, (double)f).tex(1.0, 0.0).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
      bufferBuilder.pos(0.25, 0.5, (double)f).tex(1.0, 1.0).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
      bufferBuilder.pos(-0.25, 0.5, (double)f).tex(0.0, 1.0).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
   }

}
