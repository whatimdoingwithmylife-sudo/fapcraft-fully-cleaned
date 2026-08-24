package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import net.minecraft.client.renderer.entity.RenderManager;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import com.trolmastercard.sexmod.entity.AllieEntity;
import net.minecraft.client.renderer.GlStateManager;

public class AllieNpcRenderer extends GirlGeoRenderer {
   public AllieNpcRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel, double d) {
      super(renderManager, animatedGeoModel, d);
   }

   @Override
   public void renderGeoModel(GeoModel geoModel, GirlEntity girlEntity, float f, float f2, float f3, float f4, float f5) {
      AllieEntity allieEntity = (AllieEntity)girlEntity;
      if (girlEntity.getCurrentAction() == SexAction.NULL && !girlEntity.isRegistered()) {
         return;
      }

      allieEntity.despawnCountdown = allieEntity.despawnCountdown == 1.0F ? allieEntity.despawnCountdown : allieEntity.despawnCountdown - 0.01F;
      f5 = allieEntity.despawnCountdown;
      GlStateManager.scale(f5, f5, f5);
      float f6 = f5 == 1.0F ? 0.0F : 3.0F - f5 * 3.0F;
      GlStateManager.translate(0.0F, f6, 0.0F);
      super.renderGeoModel(geoModel, girlEntity, f, f2, f3, f4, f5);
   }

   @Override
   protected void renderNameTag(double d, double d4, double d5) {
      if (this.girl.getCurrentAction() == SexAction.NULL) {
         return;
      }

      if (this.girl.isRegistered()) {
         return;
      }

      if (this.girl.getCurrentAction().hideNameTag) {
         return;
      }

      if (mc.getRenderManager().renderViewEntity == null) {
         return;
      }

      this.renderLivingLabel(this.girl, this.girl.getChatName(), d, d4 + (double)this.girl.getNameplateOffset(), d5, 300);
   }

}
