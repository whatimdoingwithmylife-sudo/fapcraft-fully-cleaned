package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.EllieEntity;
import net.minecraft.client.renderer.entity.RenderManager;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class EllieNpcRenderer extends GirlGeoRenderer<EllieEntity> {
   public EllieNpcRenderer(RenderManager renderManager, AnimatedGeoModel<EllieEntity> animatedGeoModel, double d) {
      super(renderManager, animatedGeoModel, d);
   }
}
