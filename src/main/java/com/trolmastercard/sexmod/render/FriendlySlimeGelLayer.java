package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.FriendlySlimeEntity;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelSlime;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;

public class FriendlySlimeGelLayer implements LayerRenderer<FriendlySlimeEntity> {
   private final FriendlySlimeRenderer slimeRenderer;
   private final ModelBase slimeModel = new ModelSlime(0);

   public FriendlySlimeGelLayer(FriendlySlimeRenderer friendlySlimeRenderer) {
      this.slimeRenderer = friendlySlimeRenderer;
   }

   @Override
   public void doRenderLayer(FriendlySlimeEntity friendlySlimeEntity, float f, float f8, float f9, float f10, float f11, float f12, float f13) {
      if (!friendlySlimeEntity.isInvisible()) {
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.enableNormalize();
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
         this.slimeModel.setModelAttributes(this.slimeRenderer.getMainModel());
         this.slimeModel.render(friendlySlimeEntity, f, f8, f10, f11, f12, f13);
         GlStateManager.disableBlend();
         GlStateManager.disableNormalize();
      }

   }

   @Override
   public boolean shouldCombineTextures() {
      return true;
   }

}
