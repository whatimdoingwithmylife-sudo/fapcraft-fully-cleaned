package com.trolmastercard.sexmod.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;

public class EnderCrystalCubeModel extends ModelBase {
   private final ModelRenderer cubeModel;
   private final ModelRenderer glassModel = new ModelRenderer(this, "glass");

   public EnderCrystalCubeModel() {
      this.glassModel.setTextureOffset(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8);
      this.cubeModel = new ModelRenderer(this, "cube");
      this.cubeModel.setTextureOffset(32, 0).addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8);
   }

   @Override
   public void render(Entity entity, float f, float f7, float f8, float f9, float f10, float f11) {
      GlStateManager.pushMatrix();
      GlStateManager.scale(2.0F, 2.0F, 2.0F);
      GlStateManager.rotate(f7, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(60.0F, 0.7071F, 0.0F, 0.7071F);
      this.glassModel.render(f11);
      GlStateManager.scale(0.875F, 0.875F, 0.875F);
      GlStateManager.rotate(60.0F, 0.7071F, 0.0F, 0.7071F);
      GlStateManager.rotate(f7, 0.0F, 1.0F, 0.0F);
      this.glassModel.render(f11);
      GlStateManager.scale(0.875F, 0.875F, 0.875F);
      GlStateManager.rotate(60.0F, 0.7071F, 0.0F, 0.7071F);
      GlStateManager.rotate(f7, 0.0F, 1.0F, 0.0F);
      this.cubeModel.render(f11);
      GlStateManager.popMatrix();
   }
}
