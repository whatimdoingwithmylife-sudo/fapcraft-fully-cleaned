package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.BeeEntity;
import net.minecraft.client.renderer.entity.RenderManager;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class BeeNpcRenderer extends GirlGeoRenderer<BeeEntity> {
   public BeeNpcRenderer(RenderManager renderManager, AnimatedGeoModel<BeeEntity> animatedGeoModel, double d) {
      super(renderManager, animatedGeoModel, d);
   }
}
