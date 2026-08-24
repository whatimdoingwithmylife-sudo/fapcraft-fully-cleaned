package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.NpcGirlEntity;
import com.trolmastercard.sexmod.entity.galath.IGalath;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.render.util.JigglePhysicsHelper;
import com.trolmastercard.sexmod.util.FloatVec3;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import javax.annotation.Nullable;
import javax.vecmath.Vector4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;

public class GalathPlayerRenderer extends PlayerGirlGeoRenderer {
   static final HashSet<String> EXCLUDED_BONES = new HashSet<>(
      Arrays.asList(
         "kneeL",
         "kneeR",
         "shinL",
         "shinR",
         "armorHelmet",
         "sockL",
         "sockR",
         "braBoobL",
         "braBoobR",
         "armorNippleR",
         "armorNippleL",
         "slip",
         "turnable",
         "static"
      )
   );

   public GalathPlayerRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel) {
      super(renderManager, animatedGeoModel);
   }

   @Nullable
   @Override
   protected FloatVec3 getOverlayLineColor(GirlEntity girl) {
      if (girl.world instanceof DummyWorldClient) {
         return null;
      }

      if (((IGalath)girl).isNaked()) {
         return null;
      }

      return GalathNpcRenderer.ZERO_OFFSET;
   }

   @Override
   public HashSet<String> getExcludedBones() {
      GalathNpcRenderer.EXCLUDED_BONES.addAll(JigglePhysicsHelper.EXCLUDED_BONES);
      return GalathNpcRenderer.EXCLUDED_BONES;
   }

   @Override
   protected void drawOverlayLines(Tessellator tessellator, BufferBuilder bufferBuilder, GirlEntity girl, FloatVec3 floatVec3, float f) {
      drawBraStrings(tessellator, bufferBuilder, girl, floatVec3, f);
   }

   @Override
   public void renderGirl(GirlEntity girlEntity, double d, double d2, double d3, float f, float f2) {
      super.renderGirl(girlEntity, d, d2, d3, f, f2);
      if (GalathPlayerRenderer.mc.gameSettings.thirdPersonView == 0
         && GalathPlayerRenderer.mc.player.getPersistentID().equals(((PlayerGirlEntity)girlEntity).getOwnerUuid())
         && !girlEntity.shouldBeAtTargetPos()) {
         return;
      }

      GalathNpcRenderer.renderMagicCircle(girlEntity, f2);
   }

   @Override
   protected void applyItemTilt(boolean flag) {
      super.applyItemTilt(flag);
      if (flag) {
         GlStateManager.translate(0.15, 0.0, 0.0);
      }

   }

   @Override
   protected void applyItemHandTransform(boolean bl, boolean flag) {
      super.applyItemHandTransform(bl, flag);
      if (bl) {
         GlStateManager.translate(0.0, -0.05, -0.05);
         GlStateManager.rotate(15.0f, 1.0f, 0.0f, 0.0f);
         if (flag) {
            GlStateManager.translate(0.3, 0.2, 0.0);
            GlStateManager.rotate(-30.0f, 1.0f, 0.0f, 0.0f);
            GlStateManager.rotate(15.0f, 0.0f, 0.0f, 1.0f);
         }
      } else {
         GlStateManager.translate(0.0, 0.0, 0.1);
         GlStateManager.rotate(30.0f, 1.0f, 0.0f, 0.0f);
         if (flag) {
            GlStateManager.rotate(-29.0f, 1.0f, 0.0f, 0.0f);
         }
      }
   }

   @Override
   protected Vector4f getBoneTint(String string, float f, float f7, float f8) {
      if (!EXCLUDED_BONES.contains(string)) {
         return this.getDefaultBoneTint(f, f7, f8);
      }

      if ("armorHelmet".equals(string)) {
         return super.getBoneTint(string, f, f7, f8);
      }

      ItemStack itemStack = ItemStack.EMPTY;
      switch (string) {
         case "braBoobL":
         case "braBoobR":
         case "armorNippleR":
         case "armorNippleL":
            itemStack = this.girl.getDataManager().get(NpcGirlEntity.CHEST_ITEM);
            break;
         case "turnable":
         case "static":
         case "slip":
            itemStack = this.girl.getDataManager().get(NpcGirlEntity.LEGS_ITEM);
            break;
         case "shinL":
         case "shinR":
         case "sockL":
         case "sockR":
         case "kneeL":
         case "kneeR":
            itemStack = this.girl.getDataManager().get(NpcGirlEntity.BOOTS_ITEM);
      }

      if (!(itemStack.getItem() instanceof ItemArmor)) {
         return this.getDefaultBoneTint(f, f7, f8);
      }

      ItemArmor itemArmor = (ItemArmor)itemStack.getItem();

      switch (itemArmor.getArmorMaterial()) {
         case GOLD:
            return new Vector4f(f, f7, f8, -0.15625F);
         case IRON:
         case CHAIN:
            return new Vector4f(f, f7, f8, -0.125F);
         case LEATHER:
            break;
         default:
            return new Vector4f(f, f7, f8, -0.1875F);
      }

      int i = itemArmor.getColor(itemStack);
      float f9 = (float)(i >> 16 & 0xFF) / 255.0F;
      float f10 = (float)(i >> 8 & 0xFF) / 255.0F;
      float f11 = (float)(i & 0xFF) / 255.0F;
      f *= f9;
      f7 *= f10;
      f8 *= f11;
      return new Vector4f(f, f7, f8, -0.09375F);
   }

   @Override
   protected void renderTopLevelBones(GeoModel geoModel, BufferBuilder bufferBuilder, GirlEntity girl2, float f, float f6, float f7, float f8, float f9) {
      GeoBone bone = geoModel.topLevelBones.get(0);
      GeoBone bone2 = null;
      GeoBone bone3 = null;

      for (GeoBone var13 : bone.childBones) {
         switch (var13.getName()) {
            case "steve":
               bone3 = var13;
               break;
            case "body":
               bone2 = var13;
               break;
         }
      }

      MATRIX_STACK.push();
      MATRIX_STACK.translate(bone);
      MATRIX_STACK.moveToPivot(bone);
      MATRIX_STACK.rotate(bone);
      MATRIX_STACK.scale(bone);
      MATRIX_STACK.moveBackFromPivot(bone);
      this.renderRecursively(bufferBuilder, bone2, f, f6, f7, f8);
      Tessellator.getInstance().draw();
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);

      try {
         Minecraft.getMinecraft().renderEngine.bindTexture(this.getSkinTexture(this.girl));
      } catch (IOException iOException2) {
         // Skin download failed — bind vanilla Steve as fallback.
         iOException2.printStackTrace();
         Minecraft.getMinecraft().renderEngine.bindTexture(FALLBACK_PLAYER_TEXTURE);
      }

      this.renderRecursively(bufferBuilder, bone3, f, f6, f7, this.girl.getRenderScale());
      Tessellator.getInstance().draw();
      MATRIX_STACK.pop();
   }

}
