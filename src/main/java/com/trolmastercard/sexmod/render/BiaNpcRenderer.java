package com.trolmastercard.sexmod.render;

import java.util.Arrays;
import java.util.HashSet;
import net.minecraft.client.renderer.entity.RenderManager;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class BiaNpcRenderer extends GirlGeoRenderer {
   public BiaNpcRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel, double d) {
      super(renderManager, animatedGeoModel, d);
   }

   @Override
   public HashSet<String> getExcludedBones() {
      return new HashSet<>(Arrays.asList("boobs", "booty", "vagina", "fuckhole", "leaf7", "leaf8"));
   }
}
