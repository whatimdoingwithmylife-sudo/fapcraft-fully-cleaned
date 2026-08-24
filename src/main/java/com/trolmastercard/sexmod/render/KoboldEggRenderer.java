package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.EyeAndKoboldColor;
import com.trolmastercard.sexmod.entity.KoboldEggEntity;
import java.awt.Color;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.math.Vec3i;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

public class KoboldEggRenderer extends GeoEntityRenderer<KoboldEggEntity> {
   public static final Color SHELL_COLOR = new Color(223, 206, 155);
   KoboldEggEntity currentEgg;

   public KoboldEggRenderer(RenderManager renderManager, AnimatedGeoModel<KoboldEggEntity> animatedGeoModel) {
      super(renderManager, animatedGeoModel);
   }

   public void render(GeoModel geoModel, KoboldEggEntity koboldEggEntity, float f, float f6, float f7, float f8, float f9) {
      this.currentEgg = koboldEggEntity;
      super.render(geoModel, koboldEggEntity, f, f6, f7, f8, f9);
   }

   @Override
   public void renderRecursively(BufferBuilder bufferBuilder, GeoBone bone, float f, float f5, float f6, float f7) {
      String string = bone.getName();
      if ("shell".equals(string)) {
         f = (float)SHELL_COLOR.getRed() / 255.0F;
         f5 = (float)SHELL_COLOR.getGreen() / 255.0F;
         f6 = (float)SHELL_COLOR.getBlue() / 255.0F;
      }

      if ("colorSpots".equals(string)) {
         Vec3i vec3i = EyeAndKoboldColor.safeValueOf(this.currentEgg.getDataManager().get(KoboldEggEntity.EGG_COLOR)).getMainColor();
         f = (float)vec3i.getX() / 255.0F;
         f5 = (float)vec3i.getY() / 255.0F;
         f6 = (float)vec3i.getZ() / 255.0F;
      }

      super.renderRecursively(bufferBuilder, bone, f, f5, f6, f7);
   }
}
