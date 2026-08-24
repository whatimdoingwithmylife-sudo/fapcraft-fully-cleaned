package com.trolmastercard.sexmod.model.geo;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.NpcGirlEntity;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.render.util.IBoneListProvider;
import com.trolmastercard.sexmod.util.AngleUtil;
import com.trolmastercard.sexmod.util.MathUtil;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.processor.AnimationProcessor;
import software.bernie.geckolib3.core.processor.IBone;
import com.trolmastercard.sexmod.entity.SexAction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.model.provider.data.EntityModelData;

public abstract class GirlGeoModel<T extends GirlEntity> extends ModAnimatedGeoModel<T> implements IBoneListProvider {
   public static final List<String> BRA_STRING_BONES = Arrays.asList(
      "braStringMidStartR",
      "braStringMidMid1R",
      "braStringMidMid2R",
      "braStringMidMid3R",
      "braStringMidEndR",
      "braStringBackR",
      "braStringRightEndR",
      "braStringRightStartR",
      "braStringRightL",
      "braStringMidMid1L",
      "braStringMidMid2L",
      "braStringMidMid3L",
      "braStringMidEndL",
      "braStringBackL",
      "braStringLeftEndL",
      "braStringLeftStartL",
      "braStringMidStartL",
      "braStringRightR"
   );
   public static final List<String> CAMERA_BONES = Arrays.asList("boyCam", "girlCam");
   // BUG (suspected): static flag is never reset when the world unloads, so the
   // "shouldLoadOtherSkins" decision from a previous world/session leaks into the next one.
   public static boolean shouldLoadOtherSkins = true;
   protected ResourceLocation[] outfitModelLocations = this.getOutfitModelLocations();
   protected Minecraft mc = Minecraft.getMinecraft();

   protected GirlGeoModel() {
   }

   protected abstract ResourceLocation[] getOutfitModelLocations();

   public abstract ResourceLocation getTexture();

   public abstract ResourceLocation getAnimationLocation(GirlEntity var1);

   public ResourceLocation getAnimationFileLocation(GirlEntity girl) {
      return this.getAnimationLocation(girl);
   }

   public ResourceLocation getModelLocation(GirlEntity girl) {
      if (girl.world instanceof DummyWorldClient) {
         return this.outfitModelLocations[0];
      }

      // BUGFIX (R-e): off-by-one bounds check; AIOOBE when CURRENT_MODEL == outfitModelLocations.length.
      if (girl.getDataManager().get(GirlEntity.CURRENT_MODEL) >= this.outfitModelLocations.length) {
         System.out.println("Girl doesn't have an outfit Nr." + girl.getDataManager().get(GirlEntity.CURRENT_MODEL) + " so im just making her nude lol");
         return this.outfitModelLocations[0];
      }

      return this.outfitModelLocations[girl.getDataManager().get(GirlEntity.CURRENT_MODEL)];
   }

   public ResourceLocation getTextureLocation(GirlEntity girl) {
      return this.getTexture();
   }

   @Override
   public void setMolangQueries(IAnimatable iAnimatable, double d) {
      if (Minecraft.getMinecraft().world != null) {
         super.setMolangQueries(iAnimatable, d);
      }

   }

   public void setLivingAnimations(T t, Integer n, AnimationEvent animationEvent) {
      super.setLivingAnimations(t, n, animationEvent);
      AnimationProcessor animationProcessor = this.getAnimationProcessor();
      this.updatePlayerArmBones(t, animationProcessor);
      if (((GirlEntity)t).world instanceof DummyWorldClient) {
         return;
      }

      if (((Entity)t).getDataManager().get(GirlEntity.SHOULD_BE_AT_TARGET_POS).booleanValue()) {
         ((EntityLivingBase)t).setPositionAndRotationDirect(((GirlEntity)t).getTargetPosition().x, ((GirlEntity)t).getTargetPosition().y, ((GirlEntity)t).getTargetPosition().z, ((GirlEntity)t).getSyncedYaw().floatValue(), 0.0f, 3, true);
      }

      if (((GirlEntity)t).actionController != null) {
         AnimationController animationController = ((GirlEntity)t).actionController;
         double transitionLength = 5.0;
         if (!(((GirlEntity)t).world instanceof DummyWorldClient) && ((GirlEntity)t).getCurrentAction() != null) {
            transitionLength = ((GirlEntity)t).getCurrentAction().transitionTick;
         }
         animationController.transitionLengthTicks = transitionLength;
      }

      this.applyHeadRotation(t, animationProcessor, animationEvent);
      boolean plainGirl = !(t instanceof NpcGirlEntity) || ((GirlEntity)t).isRegistered();
      if (plainGirl || ((GirlEntity)t).getCurrentModel() == 0) {
         this.hideAllArmor(animationProcessor);
      } else {
         this.applyArmorEquipment(animationProcessor, ((GirlEntity)t).syncedData.get(NpcGirlEntity.HELMET_ITEM), ((GirlEntity)t).syncedData.get(NpcGirlEntity.CHEST_ITEM), ((GirlEntity)t).syncedData.get(NpcGirlEntity.LEGS_ITEM), ((GirlEntity)t).syncedData.get(NpcGirlEntity.BOOTS_ITEM));
      }
   }

   public static Vec3d computeCurrentMotionAngles(GirlEntity girl) {
      return computeMotionAngles(new Vec3d(girl.lastTickPosX, girl.lastTickPosY, girl.lastTickPosZ), girl.getPositionVector());
   }

   public static Vec3d computeMotionAnglesToGirl(GirlEntity girl, Vec3d vec3d) {
      return computeMotionAngles(vec3d, girl.getPositionVector());
   }

   public static Vec3d computeMotionAngles(Vec3d vec3d, Vec3d vec3d2) {
      Vec3d vec3d3 = vec3d2.subtract(vec3d);
      Vec3d vec3d4 = new Vec3d(Math.abs(vec3d3.x), Math.abs(vec3d3.y), Math.abs(vec3d3.z));
      // BUG (suspected): if the entity did not move between the two points, the shared
      // denominator below is 0.0 and all three shares become NaN (0.0/0.0); the NaN guards
      // further down only patch up some of the derived values.
      double d = vec3d4.x / (vec3d4.x + vec3d4.y + vec3d4.z);
      double d5 = vec3d4.y / (vec3d4.x + vec3d4.y + vec3d4.z);
      double d6 = vec3d4.z / (vec3d4.x + vec3d4.y + vec3d4.z);

      int value = vec3d3.x > 0.0 ? 1 : -1;
      Vec3d vec3d5 = new Vec3d((double)value * d, (double)(vec3d3.y > 0.0 ? 1 : -1) * d5, (double)(vec3d3.z > 0.0 ? 1 : -1) * d6);
      double d7 = vec3d5.y / 2.0 + 0.5;
      float f = (float)MathUtil.lerp(-180.0, 0.0, d7);
      if (Float.isNaN(f)) {
         f = -90.0F;
      }

      float f4 = d7 < 0.5 ? 0.0F : (float)MathUtil.lerp(0.0, 16.0, -d7);
      if (Float.isNaN(f4)) {
         f4 = 0.0F;
      }

      float f5 = (float)(4.0 - Math.sin((Math.PI / 2) + d7 * 2.0 * Math.PI) * 4.0);
      if (Float.isNaN(f5)) {
         f5 = 8.0F;
      }

      return new Vec3d((double)AngleUtil.toRadians(f), (double)f4, (double)f5);
   }

   void applyArmorEquipment(AnimationProcessor<T> animationProcessor, ItemStack itemStack, ItemStack itemStack2, ItemStack itemStack3, ItemStack itemStack4) {
      this.updateHelmetBones(animationProcessor, !itemStack.isEmpty());
      this.updateChestplateBones(animationProcessor, itemStack2.getItem() instanceof ItemArmor);
      this.updateLeggingsBones(animationProcessor, !itemStack3.isEmpty());
      this.updateBootsBones(animationProcessor, !itemStack4.isEmpty());
   }

   protected void hideAllArmor(AnimationProcessor<T> animationProcessor) {
      this.updateHelmetBones(animationProcessor, false);
      this.updateChestplateBones(animationProcessor, false);
      this.updateLeggingsBones(animationProcessor, false);
      this.updateBootsBones(animationProcessor, false);
   }

   void updateHelmetBones(AnimationProcessor animationProcessor, boolean flag) {
      this.setBonesVisible(this.getHelmetBones(), flag, animationProcessor);
      this.setBonesVisible(this.getHeadAccessoryBones(), !flag, animationProcessor);
   }

   void updateChestplateBones(AnimationProcessor<T> animationProcessor, boolean flag) {
      this.setBonesVisible(this.getChestArmorBones(), flag, animationProcessor);
      this.setBonesVisible(this.getUpperBodyBones(), !flag, animationProcessor);
   }

   void updateLeggingsBones(AnimationProcessor<T> animationProcessor, boolean flag) {
      this.setBonesVisible(this.getLegArmorBones(), flag, animationProcessor);
      this.setBonesVisible(this.getLowerBodyBones(), !flag, animationProcessor);
   }

   void updateBootsBones(AnimationProcessor<T> animationProcessor, boolean flag) {
      this.setBonesVisible(this.getShoeBones(), flag, animationProcessor);
      this.setBonesVisible(this.getFootBones(), !flag, animationProcessor);
   }

   void setBonesVisible(String[] stringArray, boolean flag, AnimationProcessor<T> animationProcessor) {
      for (String var7 : stringArray) {
         this.setBoneVisible(var7, flag, animationProcessor);
      }
   }

   void setBoneVisible(String string, boolean flag, AnimationProcessor<T> animationProcessor) {
      if (animationProcessor.getBone(string) == null) {
         return;
      }

      animationProcessor.getBone(string).setHidden(!flag);
   }

   protected boolean hasDefaultSkin(T t) {
      UUID uuid = t.getPartnerUuid();

      if (uuid == null) {
         return true;
      }

      World world2 = t.world;
      AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer)world2.getPlayerEntityByUUID(uuid);

      if (abstractClientPlayer == null) {
         return true;
      }

      return "default".equals(abstractClientPlayer.getSkinType());
   }

   void updatePlayerArmBones(T t, AnimationProcessor<T> animationProcessor) {
      boolean flag5 = this.hasDefaultSkin(t);
      animationProcessor.getBone("rightArmAlex").setHidden(flag5);
      animationProcessor.getBone("rightLowerArmAlex").setHidden(flag5);
      animationProcessor.getBone("rightArmSteve").setHidden(!flag5);
      animationProcessor.getBone("rightLowerArmSteve").setHidden(!flag5);
      animationProcessor.getBone("leftArmAlex").setHidden(flag5);
      animationProcessor.getBone("leftLowerArmAlex").setHidden(flag5);
      animationProcessor.getBone("leftArmSteve").setHidden(!flag5);
      animationProcessor.getBone("leftLowerArmSteve").setHidden(!flag5);

      IBone iBone6 = animationProcessor.getBone("steve");
      if (iBone6 == null) {
         return;
      }
      iBone6.setHidden(!((GirlEntity)t).getCurrentAction().hasPlayer);
   }

   protected boolean shouldRotateHead(T t) {
      return true;
   }

   protected void applyHeadRotation(T t, AnimationProcessor<T> animationProcessor, AnimationEvent<T> animationEvent) {
      if (((GirlEntity)t).world instanceof DummyWorldClient) {
         return;
      }

      if (!this.shouldRotateHead(t)) {
         return;
      }

      SexAction sexAction = ((GirlEntity)t).getCurrentAction();
      if (sexAction != SexAction.NULL && sexAction != SexAction.ATTACK && sexAction != SexAction.BOW) {
         return;
      }

      EntityModelData entityModelData = animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
      IBone iBone2 = animationProcessor.getBone("neck");
      iBone2.setRotationY(entityModelData.netHeadYaw * 0.5f * ((float)Math.PI / 180));
      IBone iBone3 = animationProcessor.getBone("head");
      iBone3.setRotationY(entityModelData.netHeadYaw * ((float)Math.PI / 180));
      iBone3.setRotationX(entityModelData.headPitch * ((float)Math.PI / 180));
      IBone iBone = animationProcessor.getBone("body");
      if (iBone == null) {
         iBone = animationProcessor.getBone("dd");
      }
      iBone.setRotationY(0.0f);
   }

   public ItemStack getArmorForBone(GirlEntity girl, String string) {
      if (Arrays.asList(this.getHelmetBones()).contains(string)) {
         return girl.syncedData.get(NpcGirlEntity.HELMET_ITEM);
      }

      if (Arrays.asList(this.getChestArmorBones()).contains(string)) {
         return girl.syncedData.get(NpcGirlEntity.CHEST_ITEM);
      }

      if (Arrays.asList(this.getLegArmorBones()).contains(string)) {
         return girl.syncedData.get(NpcGirlEntity.LEGS_ITEM);
      }

      if (Arrays.asList(this.getShoeBones()).contains(string)) {
         return girl.syncedData.get(NpcGirlEntity.BOOTS_ITEM);
      }

      return ItemStack.EMPTY;
   }

}
