package com.trolmastercard.sexmod.item.renderer;

import com.trolmastercard.sexmod.EyeAndKoboldColor;
import com.trolmastercard.sexmod.item.ItemKoboldEgg;
import com.trolmastercard.sexmod.model.geo.KoboldEggItemGeoModel;
import com.trolmastercard.sexmod.render.KoboldEggRenderer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3i;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;

public class KoboldEggItemRenderer extends GeoItemRenderer<ItemKoboldEgg> {
   ItemStack currentStack = null;

   public KoboldEggItemRenderer() {
      super(new KoboldEggItemGeoModel());
   }

   public void render(ItemKoboldEgg itemKoboldEgg, ItemStack itemStack) {
      this.currentStack = itemStack;
      super.render(itemKoboldEgg, itemStack);
   }

   @Override
   public void renderRecursively(BufferBuilder bufferBuilder, GeoBone bone, float f, float f5, float f6, float f7) {
      String string = bone.getName();
      if ("shell".equals(string)) {
         f = (float)KoboldEggRenderer.SHELL_COLOR.getRed() / 255.0F;
         f5 = (float)KoboldEggRenderer.SHELL_COLOR.getGreen() / 255.0F;
         f6 = (float)KoboldEggRenderer.SHELL_COLOR.getBlue() / 255.0F;
      }

      if ("colorSpots".equals(string)) {
         Vec3i vec3i = this.getEggColor(this.currentStack).getMainColor();
         f = (float)vec3i.getX() / 255.0F;
         f5 = (float)vec3i.getY() / 255.0F;
         f6 = (float)vec3i.getZ() / 255.0F;
      }

      super.renderRecursively(bufferBuilder, bone, f, f5, f6, f7);
   }

   EyeAndKoboldColor getEggColor(ItemStack itemStack) {
      return EyeAndKoboldColor.getColorByWoolId(itemStack.getMetadata());
   }
}
