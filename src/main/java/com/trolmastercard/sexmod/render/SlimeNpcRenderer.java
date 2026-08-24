package com.trolmastercard.sexmod.render;

import java.util.HashSet;
import net.minecraft.client.renderer.entity.RenderManager;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class SlimeNpcRenderer extends GirlGeoRenderer {
   public SlimeNpcRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel, double d) {
      super(renderManager, animatedGeoModel, d);
   }

   @Override
   public HashSet<String> getExcludedBones() {
      HashSet<String> set = super.getExcludedBones();
      set.add("figure");
      return set;
   }
}
