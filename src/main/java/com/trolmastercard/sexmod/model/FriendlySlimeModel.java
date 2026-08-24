package com.trolmastercard.sexmod.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class FriendlySlimeModel extends ModelBase {
   private final ModelRenderer bodyModel;
   private final ModelRenderer leftEyeModel;
   private final ModelRenderer rightEyeModel;
   private final ModelRenderer mouthModel;
   private final ModelRenderer tailModel;

   public FriendlySlimeModel() {
      this.textureWidth = 64;
      this.textureHeight = 32;
      this.bodyModel = new ModelRenderer(this);
      this.bodyModel.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.bodyModel.cubeList.add(new ModelBox(this.bodyModel, 0, 16, -3.0F, 17.0F, -3.0F, 6, 6, 6, 0.0F, true));
      this.leftEyeModel = new ModelRenderer(this);
      this.leftEyeModel.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.leftEyeModel.cubeList.add(new ModelBox(this.leftEyeModel, 32, 0, 1.3F, 18.0F, -3.5F, 2, 2, 2, 0.0F, true));
      this.rightEyeModel = new ModelRenderer(this);
      this.rightEyeModel.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.rightEyeModel.cubeList.add(new ModelBox(this.rightEyeModel, 32, 4, -3.3F, 18.0F, -3.5F, 2, 2, 2, 0.0F, true));
      this.mouthModel = new ModelRenderer(this);
      this.mouthModel.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.mouthModel.cubeList.add(new ModelBox(this.mouthModel, 32, 8, -1.0F, 21.0F, -3.5F, 1, 1, 1, 0.0F, true));
      this.tailModel = new ModelRenderer(this);
      this.tailModel.setRotationPoint(-0.5F, 0.0F, 0.1F);
      ModelRenderer modelRenderer = new ModelRenderer(this);
      modelRenderer.setRotationPoint(2.0F, 20.7406F, 4.0504F);
      this.tailModel.addChild(modelRenderer);
      this.setRotation(modelRenderer, 1.0908F, 0.0F, 0.0F);
      modelRenderer.cubeList.add(new ModelBox(modelRenderer, 10, 11, -2.5F, 0.0F, 0.0F, 2, 2, 1, 0.0F, false));
      ModelRenderer modelRenderer2 = new ModelRenderer(this);
      modelRenderer2.setRotationPoint(2.0F, 19.9214F, 3.4768F);
      this.tailModel.addChild(modelRenderer2);
      this.setRotation(modelRenderer2, 0.6109F, 0.0F, 0.0F);
      modelRenderer2.cubeList.add(new ModelBox(modelRenderer2, 10, 11, -3.0F, 0.0F, 0.0F, 3, 1, 1, 0.0F, false));
      ModelRenderer modelRenderer3 = new ModelRenderer(this);
      modelRenderer3.setRotationPoint(2.0F, 19.0074F, 3.0643F);
      this.tailModel.addChild(modelRenderer3);
      this.setRotation(modelRenderer3, 0.3491F, 0.0F, 0.0F);
      modelRenderer3.cubeList.add(new ModelBox(modelRenderer3, 10, 11, -4.0F, 0.0F, 0.075F, 5, 1, 1, 0.0F, false));
      ModelRenderer modelRenderer4 = new ModelRenderer(this);
      modelRenderer4.setRotationPoint(0.0F, 17.925F, 3.5F);
      this.tailModel.addChild(modelRenderer4);
      this.setRotation(modelRenderer4, 0.1309F, 0.0F, 0.0F);
      modelRenderer4.cubeList.add(new ModelBox(modelRenderer4, 10, 11, -3.0F, -1.0F, -0.5F, 7, 2, 1, 0.0F, false));
   }

   @Override
   public void render(Entity entity, float f, float f7, float f8, float f9, float f10, float f11) {
      this.bodyModel.render(f11);
      this.leftEyeModel.render(f11);
      this.rightEyeModel.render(f11);
      this.mouthModel.render(f11);
      this.tailModel.render(f11);
   }

   public void setRotation(ModelRenderer modelRenderer, float f, float f4, float f5) {
      modelRenderer.rotateAngleX = f;
      modelRenderer.rotateAngleY = f4;
      modelRenderer.rotateAngleZ = f5;
   }
}
