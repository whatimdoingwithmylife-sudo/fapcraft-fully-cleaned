package com.trolmastercard.sexmod.model.geo;

import com.trolmastercard.sexmod.render.util.MappedAnimationProcessor;
import java.lang.reflect.Field;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.geo.exception.GeoModelException;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public abstract class ModAnimatedGeoModel<T extends IAnimatable> extends AnimatedGeoModel<T> {
   protected ModAnimatedGeoModel() {
      try {
         Field field = Class.forName("software.bernie.geckolib3.model.AnimatedGeoModel").getDeclaredField("animationProcessor");
         field.setAccessible(true);
         field.set(this, new MappedAnimationProcessor(this));
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   @Override
   public GeoModel getModel(ResourceLocation resourceLocation) {
      GeoModel geoModel = super.getModel(resourceLocation);

      if (geoModel == null) {
         throw new GeoModelException(resourceLocation, "Could not find model.");
      }

      this.getAnimationProcessor().clearModelRendererList();

      for (GeoBone var4 : geoModel.topLevelBones) {
         this.registerBone(var4);
      }

      return geoModel;
   }

}
