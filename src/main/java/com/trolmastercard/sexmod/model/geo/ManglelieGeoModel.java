package com.trolmastercard.sexmod.model.geo;

import com.trolmastercard.sexmod.ClientProxy;
import com.trolmastercard.sexmod.entity.GalathEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.ManglelieEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.render.ManglelieNpcRenderer;
import com.trolmastercard.sexmod.render.util.RenderPositionUtil;
import com.trolmastercard.sexmod.util.AngleUtil;
import com.trolmastercard.sexmod.util.FloatVec3;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.MiscUtil;
import com.trolmastercard.sexmod.util.YawPitch;
import javax.annotation.Nonnull;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.processor.AnimationProcessor;
import software.bernie.geckolib3.core.processor.IBone;

public class ManglelieGeoModel extends GirlGeoModel {
   public static final float MAX_HEAD_TURN_SPEED = 7.0F;
   public static final float MAX_HEAD_PITCH_OFFSET = 0.75F;
   static final float HUG_LOWER_ARM_R_ANGLE = AngleUtil.toRadians(140.0F);
   static final float HUG_LOWER_ARM_L_ANGLE = AngleUtil.toRadians(35.0F);
   static final float ARM_OUT_ANGLE = 90.0F;
   static final float HUG_ARM_BEND_LIMIT = AngleUtil.toRadians(45.0F);
   static final float CORRUPT_LIMB_ANGLE = AngleUtil.toRadians(-45.0F);
   public static final ResourceLocation MANGLELIE_TEXTURE = new ResourceLocation("sexmod", "textures/entity/manglelie/manglelie.png");

   @Override
   protected ResourceLocation[] getOutfitModelLocations() {
      return new ResourceLocation[]{
         new ResourceLocation("sexmod", "geo/manglelie/manglelie.geo.json"),
         new ResourceLocation("sexmod", "geo/manglelie/manglelie.geo.json"),
         new ResourceLocation("sexmod", "geo/galath/galath_con_mang.geo.json")
      };
   }

   @Override
   public ResourceLocation getModelLocation(GirlEntity girl) {
      if (girl.world instanceof DummyWorldClient) {
         return this.outfitModelLocations[0];
      }

      if (isThreesomeAction(girl)) {
         return this.outfitModelLocations[2];
      }

      // BUG (suspected): no bounds check on CURRENT_MODEL before indexing
      // outfitModelLocations (the parent's out-of-range fallback is bypassed here),
      // so a CURRENT_MODEL >= 3 would throw an AIOOBE.
      return this.outfitModelLocations[girl.getDataManager().get(GirlEntity.CURRENT_MODEL)];
   }

   public static boolean isThreesomeAction(GirlEntity girl) {
      return SexAction.isGirlDoingAny(girl, SexAction.THREESOME_SLOW, SexAction.THREESOME_FAST, SexAction.THREESOME_CUM);
   }

   @Override
   public ResourceLocation getTexture() {
      return MANGLELIE_TEXTURE;
   }

   @Override
   public ResourceLocation getAnimationLocation(GirlEntity girl) {
      return new ResourceLocation("sexmod", "animations/manglelie/manglelie.animation.json");
   }

   @Override
   public void setLivingAnimations(GirlEntity girl, Integer integer, AnimationEvent animationEvent) {
      super.setLivingAnimations(girl, integer, animationEvent);
      updateAttachedManglelieBones(girl, this.getAnimationProcessor(), animationEvent.getPartialTick());
      this.updateHeadLookAtGalath(girl);
      this.updateHeldArmPose(girl);
      this.syncBodyPoseFromGalath(girl);
      this.applyCorruptCarryPose(girl);
   }

   void applyCorruptCarryPose(GirlEntity girl) {
      if (this.mc.isGamePaused()) {
         return;
      }

      if (isThreesomeAction(girl)) {
         return;
      }

      GalathEntity galathEntity = ManglelieEntity.getMommyOf(girl, false);

      if (galathEntity == null) {
         return;
      }

      if (!SexAction.isAnyOf(galathEntity.getCurrentAction(), SexAction.CORRUPT_CUM, SexAction.CARRY_FAST, SexAction.CORRUPT_INTRO, SexAction.CORRUPT_SLOW)) {
         return;
      }

      AnimationProcessor animationProcessor = this.getAnimationProcessor();
      IBone iBone = animationProcessor.getBone("legR");
      iBone.setRotationY(iBone.getRotationY() + CORRUPT_LIMB_ANGLE);
      IBone iBone2 = animationProcessor.getBone("lowerArmR");
      IBone iBone3 = animationProcessor.getBone("lowerArmL");
      iBone2.setRotationX(iBone2.getRotationX() + CORRUPT_LIMB_ANGLE);
      iBone3.setRotationX(iBone3.getRotationX() + CORRUPT_LIMB_ANGLE);
   }

   void syncBodyPoseFromGalath(GirlEntity girl) {
      if (!(girl instanceof ManglelieEntity)) {
         return;
      }

      if (isThreesomeAction(girl)) {
         return;
      }

      ManglelieEntity manglelieEntity = (ManglelieEntity)girl;
      GalathEntity galathEntity = manglelieEntity.getMommy(false);

      if (galathEntity == null) {
         return;
      }

      IBone iBone = this.getAnimationProcessor().getBone("body");
      float f = galathEntity.bodyRotationY;
      float f3 = this.mc.isGamePaused() ? 0.0F : iBone.getRotationY();
      iBone.setRotationY(f + f3);
      iBone.setScaleX(galathEntity.bodyScaleY);
      iBone.setScaleY(galathEntity.bodyScaleY);
      iBone.setScaleZ(galathEntity.bodyScaleY);
   }

   Vec3d getEyePosition(@Nonnull Entity entity) {
      return RenderPositionUtil.getInterpolatedPosition(entity, this.mc.getRenderPartialTicks()).add(0.0, (double)entity.getEyeHeight(), 0.0);
   }

   void updateHeldArmPose(GirlEntity girlEntity) {
      if (ClientProxy.IS_PRELOADING) {
         return;
      }

      if (ManglelieGeoModel.isThreesomeAction(girlEntity)) {
         return;
      }

      if (this.mc.isGamePaused()) {
         return;
      }

      ManglelieEntity manglelieEntity = (ManglelieEntity)girlEntity;
      if (!manglelieEntity.isRidingMommy()) {
         return;
      }

      GalathEntity galathEntity = manglelieEntity.getMommy(false);
      if (galathEntity == null) {
         return;
      }

      AnimationProcessor animationProcessor = this.getAnimationProcessor();
      IBone iBone6 = animationProcessor.getBone("armL");
      IBone iBone5 = animationProcessor.getBone("armR");
      IBone iBone4 = animationProcessor.getBone("lowerArmL");
      IBone iBone3 = animationProcessor.getBone("lowerArmR");
      IBone iBone2 = animationProcessor.getBone("elbowR");
      IBone iBone = animationProcessor.getBone("elbowL");
      Entity entity = manglelieEntity.getCombatTarget();
      boolean bl = entity == null;

      if (!bl) {
         manglelieEntity.aimTargetPos = this.getEyePosition(entity);
      }

      float f = Minecraft.getDebugFPS();
      if (f == 0.0f) {
         f = 1.0f;
      }

      if (manglelieEntity.armsIdle != bl) {
         manglelieEntity.armPoseTransition += 1.5f / f;
      } else {
         manglelieEntity.armPoseTransition = 0.0f;
      }

      if (manglelieEntity.armPoseTransition >= 1.0f) {
         manglelieEntity.armPoseTransition = 0.0f;
         manglelieEntity.armsIdle = bl;
      }

      ManglelieGeoModel.a value;
      if (manglelieEntity.armPoseTransition != 0.0f) {
         ManglelieGeoModel.a value3 = this.createGalathArmPose(galathEntity, iBone5, iBone6, iBone4, iBone3);
         ManglelieGeoModel.a value2 = this.createManglelieArmPose(manglelieEntity, galathEntity, iBone3, iBone4, animationProcessor);
         double d2 = manglelieEntity.armsIdle ? MathUtil.easeOutBack(manglelieEntity.armPoseTransition) : 1.0 - MathUtil.easeOutBack(manglelieEntity.armPoseTransition);
         value = ManglelieGeoModel.a.a(value3, value2, (float)d2);
      } else if (bl) {
         value = this.createGalathArmPose(galathEntity, iBone5, iBone6, iBone4, iBone3);
      } else {
         value = this.createManglelieArmPose(manglelieEntity, galathEntity, iBone3, iBone4, animationProcessor);
      }

      iBone5.setRotationX(value.c.x);
      iBone5.setRotationY(value.c.y);
      iBone5.setRotationZ(value.c.z);
      iBone6.setRotationX(value.g.x);
      iBone6.setRotationY(value.g.y);
      iBone6.setRotationZ(value.g.z);
      iBone4.setRotationX(value.b.x);
      iBone4.setRotationY(value.b.y);
      iBone4.setRotationZ(value.b.z);
      iBone3.setRotationX(value.h.x);
      iBone3.setRotationY(value.h.y);
      iBone3.setRotationZ(value.h.z);
      iBone6.setScaleY(value.a);
      iBone5.setScaleY(value.f);
      iBone2.setRotationY(value.d);
      iBone.setRotationY(value.e);
   }

   ManglelieGeoModel.a createManglelieArmPose(
      @Nonnull ManglelieEntity manglelieEntity, @Nonnull GalathEntity galathEntity, IBone lowerArmR, IBone lowerArmL, AnimationProcessor animationProcessor
   ) {
      ManglelieGeoModel.a value = new ManglelieGeoModel.a();
      value.b = new FloatVec3(HUG_LOWER_ARM_L_ANGLE, 0.0F, lowerArmR.getRotationZ());
      value.h = new FloatVec3(HUG_LOWER_ARM_R_ANGLE, 0.0F, lowerArmL.getRotationZ());
      float f = galathEntity.headPitch + animationProcessor.getBone("upperBody").getRotationX();
      float f2 = this.mc.getRenderPartialTicks();
      Vec3d vec3d = ManglelieNpcRenderer.getMangPosWorldPos(galathEntity, f2);
      Vec3d vec3d2 = manglelieEntity.getBonePosition("armR").add(vec3d);
      Vec3d vec3d3 = manglelieEntity.getBonePosition("armL").add(vec3d);
      YawPitch yawPitch = MiscUtil.getLookAngles(vec3d2, manglelieEntity.aimTargetPos);
      YawPitch yawPitch2 = MiscUtil.getLookAngles(vec3d3, manglelieEntity.aimTargetPos);
      Float swordSlashFactor = GalathEntity.getSwordSlashFactor(galathEntity, f2);
      float f3 = swordSlashFactor == null ? MathUtil.lerpAngleDegrees(galathEntity.prevRotationYawHead, galathEntity.rotationYawHead, (double)f2) : swordSlashFactor;
      float f4 = AngleUtil.toRadians(f3);
      float f5 = manglelieEntity.getArrowWindupProgress(f2);
      float f6 = (float)MathUtil.easeOutQuart((double)Math.min(1.0F, f5));
      float f7;
      if (f6 != 1.0F) {
         f7 = 0.0F;
      } else {
         f7 = (f5 * 28.0F - 28.0F) / 32.0F;
         f7 = Math.max(0.0F, f7 - 0.5F) * 2.0F;
      }

      float f8 = (float)MathUtil.easeInOutSine((double)f7);
      float f9 = AngleUtil.toRadians(MathUtil.lerp(0.0F, 90.0F, f6));
      boolean bl = manglelieEntity.isPositionInFrontOfMommy(manglelieEntity.aimTargetPos, f2);
      if (bl) {
         value.c = new FloatVec3(-f + yawPitch.pitch + AngleUtil.toRadians(90.0F), yawPitch.yaw, 0.0F);
         value.g = new FloatVec3(
            -f + yawPitch2.pitch + AngleUtil.toRadians(90.0F),
            (float)(
               (double)yawPitch2.yaw
                  + (double)AngleUtil.toRadians(-20.0F) * Math.cos((double)(yawPitch.yaw + f4 * 1.0F))
                  + (double)MathUtil.lerp(f9 / 2.0F, 0.0F, f8)
            ),
            0.0F
         );
         value.a = 1.0F + Math.abs(Math.abs(yawPitch.yaw) - Math.abs(f4)) * 0.1909F;
         value.e = AngleUtil.toRadians(90.0F);
         value.b.z = MathUtil.lerp(f9, 0.0F, f8);
         if (f7 > 0.5) {
            value.b.x = HUG_LOWER_ARM_L_ANGLE + (float)MathUtil.lerp((double)HUG_ARM_BEND_LIMIT, 0.0, MathUtil.easeInOutSine((double)((f7 - 0.5F) * 2.0F)));
         } else if (f7 != 0.0F && f7 < 0.5) {
            value.b.x = HUG_LOWER_ARM_L_ANGLE + (float)MathUtil.lerp(0.0, (double)HUG_ARM_BEND_LIMIT, MathUtil.easeInOutSine((double)(f7 * 2.0F)));
         }
      } else {
         value.g = new FloatVec3(-f + yawPitch2.pitch + AngleUtil.toRadians(90.0F), yawPitch2.yaw, 0.0F);
         value.c = new FloatVec3(
            -f + yawPitch.pitch + AngleUtil.toRadians(90.0F),
            (float)((double)yawPitch.yaw + (double)AngleUtil.toRadians(20.0F) * Math.cos((double)(yawPitch2.yaw + f4 * 1.0F)))
               - MathUtil.lerp(f9 / 2.0F, 0.0F, f8),
            0.0F
         );
         value.f = 1.0F + Math.abs(Math.abs(yawPitch2.yaw) - Math.abs(f4)) * 0.1909F;
         value.d = AngleUtil.toRadians(90.0F);
         value.h.z = -MathUtil.lerp(f9, 0.0F, f8);
         if (f7 > 0.5) {
            value.h.x = HUG_LOWER_ARM_R_ANGLE + (float)MathUtil.lerp((double)HUG_ARM_BEND_LIMIT, 0.0, MathUtil.easeInOutSine((double)((f7 - 0.5F) * 2.0F)));
         } else if (f7 != 0.0F && f7 < 0.5) {
            value.h.x = HUG_LOWER_ARM_R_ANGLE + (float)MathUtil.lerp(0.0, (double)HUG_ARM_BEND_LIMIT, MathUtil.easeInOutSine((double)(f7 * 2.0F)));
         }
      }

      value.c.y += f4;
      value.g.y += f4;
      return value;
   }

   ManglelieGeoModel.a createGalathArmPose(GalathEntity galathEntity, IBone iBone, IBone iBone2, IBone iBone3, IBone iBone4) {
      float f = galathEntity.headPitch;
      ManglelieGeoModel.a value = new ManglelieGeoModel.a();

      if (f > 0.0F) {
         value.c = new FloatVec3(iBone.getRotationX() - f, iBone.getRotationY() - f * -25.0F / 45.0F, iBone.getRotationZ() + f * 12.5F / 45.0F);
         value.g = new FloatVec3(iBone2.getRotationX() - f, iBone2.getRotationY() + f * 15.0F / 45.0F, iBone2.getRotationZ());
         value.b = new FloatVec3(iBone3.getRotationX(), iBone3.getRotationY(), iBone3.getRotationZ());
         value.h = new FloatVec3(iBone4.getRotationX(), iBone4.getRotationY(), iBone4.getRotationZ());
         return value;
      }

      value.h = new FloatVec3(iBone4.getRotationX() + 2.0F * f, iBone4.getRotationY(), iBone4.getRotationZ());
      value.b = new FloatVec3(iBone3.getRotationX() + 2.2222223F * f, iBone3.getRotationY(), iBone3.getRotationZ());
      value.c = new FloatVec3(iBone.getRotationX() - f, iBone.getRotationY(), iBone.getRotationZ() + f * 5.0F / 45.0F);
      value.g = new FloatVec3(iBone2.getRotationX() - f, iBone2.getRotationY(), iBone2.getRotationZ() - f * 5.0F / 45.0F);
      return value;
   }

   void updateHeadLookAtGalath(GirlEntity girl) {
      if (ClientProxy.IS_PRELOADING) {
         return;
      }

      if (this.mc.isGamePaused()) {
         return;
      }

      ManglelieEntity manglelieEntity = (ManglelieEntity)girl;

      if (!ManglelieNpcRenderer.isRidingGalath(manglelieEntity)) {
         return;
      }

      GalathEntity galathEntity = manglelieEntity.getMommy(false);

      if (galathEntity == null) {
         return;
      }

      AnimationProcessor animationProcessor = this.getAnimationProcessor();
      float f = galathEntity.headPitch;
      animationProcessor.getBone("rotationTool").setRotationX(f);
      IBone iBone = animationProcessor.getBone("head");
      IBone iBone2 = animationProcessor.getBone("upperBody");
      IBone iBone3 = animationProcessor.getBone("boobs");

      if (f > 0.0F) {
         iBone2.setRotationX(-1.1111112F * f);
         iBone.setRotationX(0.1333F * f);
         iBone3.setRotationX(f * 22.5F / 45.0F);
      } else {
         iBone2.setRotationX(-1.6666666F * f);
         iBone.setRotationX(f * 0.666F);
      }

      float f11 = MiscUtil.angleDifference((double)manglelieEntity.headYaw, (double)manglelieEntity.headYawTarget);
      float f12 = MiscUtil.angleDifference((double)manglelieEntity.headPitch, (double)manglelieEntity.headPitchTarget);
      float f13 = (float)Minecraft.getDebugFPS();
      if (f13 == 0.0F) {
         f13 = 1.0F;
      }

      float f15 = Math.abs(f11) < 7.0F ? f11 : (f11 > 0.0F ? 7.0F : -7.0F);
      float f16 = 7.0F * f15 * (1.0F / f13);
      float f15b = Math.abs(f12) < 7.0F ? f12 : (f12 > 0.0F ? 7.0F : -7.0F);
      float f17 = 7.0F * f15b * (1.0F / f13);
      float f18 = manglelieEntity.headYaw + f16;
      float f19 = manglelieEntity.headPitch + f17;
      iBone.setRotationY(iBone.getRotationY() + f18);
      iBone.setRotationX(iBone.getRotationX() + f19);
      manglelieEntity.headYaw = f18;
      manglelieEntity.headPitch = f19;
   }

   public static void updateAttachedManglelieBones(GirlEntity girl, AnimationProcessor animationProcessor, float f) {
      if (ClientProxy.IS_PRELOADING) {
         return;
      }

      boolean flag = ManglelieNpcRenderer.isNotInThreesome(girl);
      updateSkirtVariantBones(animationProcessor, flag);
      updateSkirtBone(animationProcessor, flag);
      updateCockStageBones(girl, animationProcessor, f);
   }

   static void updateCockStageBones(GirlEntity girlEntity, AnimationProcessor animationProcessor, float f) {
        if (!(girlEntity instanceof ManglelieEntity)) {
            return;
        }

       for (int i = 0; i < 3; ++i) {
           IBone iBone = animationProcessor.getBone("cockStage" + i);
           if (iBone == null) continue;
           iBone.setHidden(i > ((ManglelieEntity)girlEntity).cockStage);
       }
   }

   static void updateSkirtBone(AnimationProcessor animationProcessor, boolean flag) {
      animationProcessor.getBone("skirt").setHidden(!flag);
   }

   static void updateSkirtVariantBones(AnimationProcessor animationProcessor, boolean flag) {
      animationProcessor.getBone("cheekRBelowSkirt").setHidden(flag);
      animationProcessor.getBone("cheekLBelowSkirt").setHidden(flag);
      animationProcessor.getBone("sideRNoSkirt").setHidden(flag);
      animationProcessor.getBone("sideRSkirt").setHidden(!flag);
      animationProcessor.getBone("sideLNoSkirt").setHidden(flag);
      animationProcessor.getBone("sideLSkirt").setHidden(!flag);
   }

   private static class a {
      private FloatVec3 c;
      private FloatVec3 g;
      private FloatVec3 h;
      private FloatVec3 b;
      private float f = 1.0F;
      private float a = 1.0F;
      private float e = 0.0F;
      private float d = 0.0F;

      private a() {
      }

      static ManglelieGeoModel.a a(ManglelieGeoModel.a value, ManglelieGeoModel.a value2, float f3) {
         ManglelieGeoModel.a value3 = new ManglelieGeoModel.a();
         value3.c = MathUtil.lerp(value.c, value2.c, (double)f3);
         value3.g = MathUtil.lerp(value.g, value2.g, (double)f3);
         value3.h = MathUtil.lerp(value.h, value2.h, (double)f3);
         value3.b = MathUtil.lerp(value.b, value2.b, (double)f3);
         value3.f = MathUtil.lerp(value.f, value2.f, f3);
         value3.a = MathUtil.lerp(value.a, value2.a, f3);
         value3.e = MathUtil.lerp(value.e, value2.e, f3);
         value3.d = MathUtil.lerp(value.d, value2.d, f3);
         return value3;
      }
   }
}
