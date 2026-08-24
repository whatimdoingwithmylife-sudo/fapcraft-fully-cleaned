package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.JennyEntity;
import net.minecraft.client.renderer.entity.RenderManager;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class JennyNpcRenderer extends GirlGeoRenderer<JennyEntity> {
   public JennyNpcRenderer(RenderManager renderManager, AnimatedGeoModel<JennyEntity> animatedGeoModel, double d) {
      super(renderManager, animatedGeoModel, d);
   }
}
