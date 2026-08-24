package com.trolmastercard.sexmod.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class KoboldGoblinHandModel extends ModelBase implements GirlHandModel {
   private final ModelRenderer armModel;

   public KoboldGoblinHandModel() {
      this.textureWidth = 16;
      this.textureHeight = 16;
      this.armModel = new ModelRenderer(this);
      this.armModel.setRotationPoint(-5.0F, 2.5F, 0.0F);
      this.armModel.cubeList.add(new ModelBox(this.armModel, 0, 0, -2.0F, -6.0F, 0.0F, 2, 6, 2, 0.0F, false));
   }

   @Override
   public void render(Entity entity, float f, float f7, float f8, float f9, float f10, float f11) {
      this.armModel.render(f11);
   }

   public void setRotation(ModelRenderer modelRenderer, float f, float f4, float f5) {
      modelRenderer.rotateAngleX = f;
      modelRenderer.rotateAngleY = f4;
      modelRenderer.rotateAngleZ = f5;
   }

   @Override
   public ModelRenderer getHandRenderer() {
      return this.armModel;
   }
}
