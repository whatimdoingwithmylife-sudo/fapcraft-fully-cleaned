package com.trolmastercard.sexmod.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class EllieHandModel extends ModelBase implements GirlHandModel {
   private final ModelRenderer armModel;
   private final ModelRenderer lowerArmModel;
   private final ModelRenderer anchorModel;

   public EllieHandModel() {
      this.textureWidth = 16;
      this.textureHeight = 16;
      this.armModel = new ModelRenderer(this);
      this.armModel.setRotationPoint(-5.0F, 1.5708F, 0.0F);
      this.lowerArmModel = new ModelRenderer(this);
      this.lowerArmModel.setRotationPoint(-1.0F, -3.0F, 1.0F);
      this.armModel.addChild(this.lowerArmModel);
      this.setRotation(this.lowerArmModel, 0.0F, 1.5708F, 0.0F);
      this.lowerArmModel.cubeList.add(new ModelBox(this.lowerArmModel, 0, 0, -1.0F, -3.0F, -1.0F, 2, 6, 2, 0.0F, false));
      this.anchorModel = new ModelRenderer(this);
      this.anchorModel.setRotationPoint(0.0F, 0.0F, 0.0F);
   }

   @Override
   public void render(Entity entity, float f, float f7, float f8, float f9, float f10, float f11) {
      this.armModel.render(f11);
      this.anchorModel.render(f11);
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
