package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.PyrocinicalEntity;
import com.trolmastercard.sexmod.util.MiscUtil;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.util.MathUtil;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;

public class PyrocinicalRenderer extends Render<PyrocinicalEntity> {
   static final ResourceLocation STANDING_TEXTURE = new ResourceLocation("sexmod", "textures/entity/pyrocinical/standing.png");
   static final ResourceLocation PRAISING_TEXTURE = new ResourceLocation("sexmod", "textures/entity/pyrocinical/praising.png");
   static final ResourceLocation WALKING_1_TEXTURE = new ResourceLocation("sexmod", "textures/entity/pyrocinical/walking1.png");
   static final ResourceLocation WALKING_2_TEXTURE = new ResourceLocation("sexmod", "textures/entity/pyrocinical/walking2.png");
   static final String FAT_TEXTURE_DIR = "textures/entity/pyrocinical/fat/";
   static final int MAX_GROWTH_TICKS = 30;
   static final float BASE_SCALE = 1.4F;
   static final float ANIMATION_SPEED = 0.75F;
   Minecraft mc;
   ResourceLocation lastTexture = null;
   long lastSoundTime = 0L;

   public PyrocinicalRenderer(RenderManager renderManager) {
      super(renderManager);
      this.mc = Minecraft.getMinecraft();
   }

   @Nullable
   protected ResourceLocation getEntityTexture(PyrocinicalEntity pyrocinicalEntity) {
      return null;
   }

   public void doRender(PyrocinicalEntity pyrocinicalEntity, double d, double d2, double d3, float f, float f2) {
      GL11.glDisable(2896);
      GlStateManager.enableAlpha();
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      EntityPlayerSP entityPlayerSP = this.mc.player;
      Vec3d vec3d = MathUtil.lerp(new Vec3d(pyrocinicalEntity.lastTickPosX, pyrocinicalEntity.lastTickPosY, pyrocinicalEntity.lastTickPosZ), pyrocinicalEntity.getPositionVector(), (double)f2);
      Vec3d vec3d2 = MathUtil.lerp(new Vec3d(entityPlayerSP.lastTickPosX, entityPlayerSP.lastTickPosY, entityPlayerSP.lastTickPosZ), entityPlayerSP.getPositionVector(), (double)f2);
      Vec3d vec3d3 = vec3d.subtract(vec3d2);
      ResourceLocation resourceLocation = this.getTextureForDistance(pyrocinicalEntity, Math.abs(vec3d3.x) + Math.abs(vec3d3.y) + Math.abs(vec3d3.z));
      this.mc.renderEngine.bindTexture(resourceLocation);
      GlStateManager.pushMatrix();
      GlStateManager.color(1.0F, 1.0F, 1.0F, this.getAlpha(pyrocinicalEntity, f2));
      GlStateManager.translate(vec3d3.x, vec3d3.y + this.getBobOffset(resourceLocation), vec3d3.z);
      GlStateManager.rotate(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
      float f3 = 1.4F + this.getGrowthProgress(pyrocinicalEntity, f2);
      GlStateManager.scale(f3, f3, f3);
      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferBuilder = tessellator.getBuffer();
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX);
      bufferBuilder.pos(-1.0, 0.0, 0.0).tex(0.0, 1.0).endVertex();
      bufferBuilder.pos(1.0, 0.0, 0.0).tex(1.0, 1.0).endVertex();
      bufferBuilder.pos(1.0, 2.0, 0.0).tex(1.0, 0.0).endVertex();
      bufferBuilder.pos(-1.0, 2.0, 0.0).tex(0.0, 0.0).endVertex();
      tessellator.draw();
      GlStateManager.popMatrix();
      GL11.glEnable(2896);
      GlStateManager.disableAlpha();
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, OpenGlHelper.lastBrightnessX, OpenGlHelper.lastBrightnessY);
      long l = System.currentTimeMillis();
      if (this.lastTexture != PRAISING_TEXTURE && resourceLocation == PRAISING_TEXTURE && l > this.lastSoundTime + 60000L) {
         this.mc.player.playSound(ModSounds.MISC_PYRO[0], 1.0F, 1.0F);
         this.lastSoundTime = l;
      }

      this.lastTexture = resourceLocation;
   }

   ResourceLocation getTextureForDistance(PyrocinicalEntity pyrocinicalEntity, double d) {
      if (pyrocinicalEntity.hitTick != -1) {
         return new ResourceLocation("sexmod", String.format("%s%s.png", FAT_TEXTURE_DIR, this.getGrowthStage(pyrocinicalEntity)));
      }

      if (d < 3.0) {
         return PRAISING_TEXTURE;
      }

      Vec3d vec3d = new Vec3d(pyrocinicalEntity.lastTickPosX, pyrocinicalEntity.lastTickPosY, pyrocinicalEntity.lastTickPosZ).subtract(pyrocinicalEntity.getPositionVector());

      if (Math.abs(vec3d.x) + Math.abs(vec3d.y) + Math.abs(vec3d.z) == 0.0) {
         return STANDING_TEXTURE;
      }

      if (Math.sin((double)((float)this.mc.player.ticksExisted * 0.75F)) > 0.0) {
         return WALKING_1_TEXTURE;
      }

      return WALKING_2_TEXTURE;
   }

   double getBobOffset(ResourceLocation resourceLocation) {
      if (!WALKING_1_TEXTURE.equals(resourceLocation) && !WALKING_2_TEXTURE.equals(resourceLocation)) {
         return 0.0;
      }

      return Math.sin((float)this.mc.player.ticksExisted * 0.75F) * (double)0.1F;
   }

   int getGrowthStage(PyrocinicalEntity pyrocinicalEntity) {
      if (pyrocinicalEntity.hitTick == -1) {
         return 0;
      }

      return (int)MiscUtil.clamp((float)(this.mc.player.ticksExisted - pyrocinicalEntity.hitTick), 1.0F, 30.0F);
   }

   float getGrowthProgress(PyrocinicalEntity pyrocinicalEntity, float f) {
      if (pyrocinicalEntity.hitTick == -1) {
         return 0.0F;
      }

      int i = this.getGrowthStage(pyrocinicalEntity);

      if (i == 30) {
         return 1.0F;
      }

      return ((float)i + f) / 30.0F;
   }

   float getAlpha(PyrocinicalEntity pyrocinicalEntity, float f) {
      if (pyrocinicalEntity.hitTick == -1) {
         return 1.0F;
      }

      if (this.mc.player.ticksExisted - pyrocinicalEntity.hitTick > 120) {
         return 0.0F;
      }

      byte value = 90;
      float f4 = MiscUtil.clamp((float)(this.mc.player.ticksExisted - pyrocinicalEntity.hitTick), (float)value, 120.0F) - (float)value;
      float f5 = (f4 + f) / 30.0F;
      return 1.0F - f5;
   }

}
