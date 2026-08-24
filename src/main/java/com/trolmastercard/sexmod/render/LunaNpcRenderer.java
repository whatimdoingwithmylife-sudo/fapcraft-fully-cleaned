package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.LunaEntity;
import com.trolmastercard.sexmod.util.AngleUtil;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.MatrixUtil;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.IGeoRenderer;

public class LunaNpcRenderer extends GirlGeoRenderer {
   float headRotationX;

   public LunaNpcRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel, double d) {
      super(renderManager, animatedGeoModel, d);
   }

   @Override
   protected ItemStack resolveHeldItem(@Nullable ItemStack itemStack) {
      switch (this.girl.getCurrentAction()) {
         case FISHING_IDLE:
         case FISHING_START:
            ItemStack itemStack2 = ((LunaEntity)this.girl).lunaRodStack;
            ItemStack itemStack3 = this.girl.getDataManager().get(LunaEntity.EQUIPPED_ROD);

            if (itemStack3.equals(ItemStack.EMPTY)) {
               return itemStack2;
            }

            Map map = EnchantmentHelper.getEnchantments(itemStack3);
            EnchantmentHelper.setEnchantments(map, itemStack2);
            this.girl.setHeldItem(EnumHand.MAIN_HAND, itemStack2);
            return itemStack2;
         default:
            return itemStack;
      }
   }

   boolean isSentHome() {
      return this.girl.getDataManager().get(GirlEntity.SHOULD_BE_AT_TARGET_POS);
   }

   @Override
   protected void handleBone(BufferBuilder bufferBuilder, String string, GeoBone bone) {
      if (Minecraft.getMinecraft().isGamePaused()) {
         return;
      }

      switch (string) {
         case "head":
            this.headRotationX = bone.getRotationX();
            return;
         case "backHair": {
            if (this.isSentHome()) {
               return;
            }

            double d3 = (double)(this.headRotationX / AngleUtil.toRadians(45.0F));
            float f3 = (float)MathUtil.lerp(0.0, 0.75, d3);
            bone.setPositionZ(f3);
            bone.setPositionY(f3);
            bone.setRotationX(-this.headRotationX);
            return;
         }
         case "sideHairL":
         case "sideHairR": {
            if (this.isSentHome()) {
               return;
            }

            double d = (double)(this.headRotationX / AngleUtil.toRadians(45.0F));
            float f = (float)MathUtil.lerp(0.0, 1.3F, d);
            bone.setPositionZ(-f);
            bone.setPositionY(f);
            bone.setRotationX(-this.headRotationX);
            return;
         }
         case "frontHairL":
         case "frontHairR":
            if (this.isSentHome()) {
               return;
            }

            bone.setRotationX(-this.headRotationX);
            return;
         case "offhand": {
            LunaEntity lunaEntity = (LunaEntity)this.girl;
            ItemStack itemStack = this.girl.getDataManager().get(LunaEntity.CAUGHT_ITEM);

            if (itemStack.equals(ItemStack.EMPTY)) {
               return;
            }

            if (lunaEntity.caughtItemFlyProgress != 1.0F) {
               return;
            }

            GlStateManager.pushMatrix();
            Tessellator.getInstance().draw();
            MatrixUtil.applyBoneTransform(IGeoRenderer.MATRIX_STACK, bone);
            GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.scale(lunaEntity.eatingProgress, lunaEntity.eatingProgress, lunaEntity.eatingProgress);
            Minecraft.getMinecraft().getItemRenderer().renderItem(this.girl, itemStack, TransformType.THIRD_PERSON_RIGHT_HAND);
            GirlGeoRenderer.currentBufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
            this.bindTexture(Objects.requireNonNull(this.getEntityTexture(this.girl)));
            GlStateManager.popMatrix();
            return;
         }
      }
   }

}
