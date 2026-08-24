package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.FriendlySlimeEntity;
import com.trolmastercard.sexmod.model.FriendlySlimeModel;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class FriendlySlimeRenderer extends RenderLiving<FriendlySlimeEntity> {
   private static final ResourceLocation SLIME_TEXTURE = new ResourceLocation("textures/entity/slime/slime.png");

   public FriendlySlimeRenderer(RenderManager renderManager) {
      super(renderManager, new FriendlySlimeModel(), 0.25F);
      this.addLayer(new FriendlySlimeGelLayer(this));
   }

   public void doRender(FriendlySlimeEntity friendlySlimeEntity, double d, double d4, double d5, float f, float f3) {
      this.shadowSize = 0.25F * (float)friendlySlimeEntity.getSlimeSize();
      super.doRender(friendlySlimeEntity, d, d4, d5, f, f3);
   }

   protected void preRenderCallback(FriendlySlimeEntity friendlySlimeEntity, float f) {
      float f6 = 0.999F;
      GlStateManager.scale(0.999F, 0.999F, 0.999F);
      float f7 = (float)friendlySlimeEntity.getSlimeSize();
      float f8 = (friendlySlimeEntity.prevSquishFactor + (friendlySlimeEntity.squishFactor - friendlySlimeEntity.prevSquishFactor) * f) / (f7 * 0.5F + 1.0F);
      float f9 = 1.0F / (f8 + 1.0F);
      GlStateManager.scale(f9 * f7, 1.0F / f9 * f7, f9 * f7);
   }

   protected ResourceLocation getEntityTexture(FriendlySlimeEntity friendlySlimeEntity) {
      return SLIME_TEXTURE;
   }
}
