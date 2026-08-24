package com.trolmastercard.sexmod.model.geo;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.GoblinEntity;
import com.trolmastercard.sexmod.entity.IPlayerOwnedGirl;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.util.AngleUtil;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.MiscUtil;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.processor.AnimationProcessor;
import software.bernie.geckolib3.core.processor.IBone;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;

public class GoblinGeoModel extends GirlGeoModel {
   final float MAX_LEG_SWING_ANGLE = 60.0F;
   Minecraft mc = Minecraft.getMinecraft();

   @Override
   protected ResourceLocation[] getOutfitModelLocations() {
      return new ResourceLocation[]{
         new ResourceLocation("sexmod", "geo/goblin/goblin.geo.json"), new ResourceLocation("sexmod", "geo/goblin/armored.geo.json")
      };
   }

   @Override
   public ResourceLocation getTexture() {
      return new ResourceLocation("sexmod", "textures/entity/goblin/goblin.png");
   }

   @Override
   public ResourceLocation getAnimationLocation(GirlEntity girl) {
      return new ResourceLocation("sexmod", "animations/goblin/goblin.animation.json");
   }

   @Override
   protected boolean hasDefaultSkin(GirlEntity girl) {
      if (!(girl instanceof GoblinEntity)) {
         return super.hasDefaultSkin(girl);
      }

      GoblinEntity goblinEntity = (GoblinEntity)girl;
      UUID uuid = goblinEntity.getPartnerUuid();
      if (uuid == null) {
         uuid = goblinEntity.getOwnerUuid();
      }

      if (uuid == null) {
         return true;
      }

      World world2 = goblinEntity.world;
      AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer)world2.getPlayerEntityByUUID(uuid);

      if (abstractClientPlayer == null) {
         return true;
      }

      return "default".equals(abstractClientPlayer.getSkinType());
   }

   @Override
   public void setLivingAnimations(GirlEntity girlEntity, Integer n, AnimationEvent animationEvent) {
      super.setLivingAnimations(girlEntity, n, animationEvent);
      if (girlEntity.world instanceof DummyWorldClient) {
         return;
      }

      AnimationProcessor animationProcessor = this.getAnimationProcessor();
      boolean bl = girlEntity instanceof GoblinEntity;
      animationProcessor.getBone("preggy").setHidden(!girlEntity.getDataManager().get(GoblinEntity.PREGNANT));
      IBone iBone = animationProcessor.getBone("body");
      IBone iBone2 = animationProcessor.getBone("head");
      SexAction sexAction = girlEntity.getCurrentAction();

      boolean breeding = sexAction == SexAction.BREEDING_SLOW_2 || sexAction == SexAction.BREEDING_FAST_2 || sexAction == SexAction.BREEDING_CUM_2;
      if (breeding && this.mc.gameSettings.thirdPersonView == 0) {
         iBone.setPositionY(iBone.getPositionY() + 1.5f);
      }

      IPlayerOwnedGirl iPlayerOwnedGirl = (IPlayerOwnedGirl)((Object)girlEntity);
      if (bl && sexAction == SexAction.AWAIT_PICK_UP || sexAction == SexAction.VANISH) {
         this.lookAtClosestPlayer(girlEntity, iBone, iBone2);
      }

      if (bl && sexAction == SexAction.SIT) {
         this.rotateSittingHeadTowardsPlayer(girlEntity, iBone2);
      }

      if (sexAction != SexAction.START_THROWING) {
         iBone.setHidden(false);
      } else if (this.mc.player.getPersistentID().equals(iPlayerOwnedGirl.getOwnerUuid())) {
         this.updateThrownBodyVisibilityForOwner(iBone, animationProcessor, girlEntity, iPlayerOwnedGirl);
      } else {
         this.updateThrownBodyVisibility(iBone, animationProcessor, girlEntity);
      }

      if (sexAction == SexAction.THROWN) {
         Vec3d vec3d = GoblinGeoModel.computeCurrentMotionAngles(girlEntity);
         iBone.setRotationX((float)vec3d.x);
         iBone.setPositionY((float)vec3d.y);
         iBone.setPositionZ((float)vec3d.z);
      }

      if (sexAction == SexAction.START_THROWING || sexAction == SexAction.PICK_UP) {
         this.updateOwnerLegSwing(animationProcessor, iPlayerOwnedGirl, girlEntity);
      }

      if (!bl) {
         this.lowerBodyWhenPickedUpFirstPerson(animationProcessor, girlEntity);
         this.hideBodyWhenThrownFirstPerson(animationProcessor, girlEntity);
      }

   }

   void hideBodyWhenThrownFirstPerson(AnimationProcessor animationProcessor, GirlEntity girlEntity) {
      if (girlEntity.getCurrentAction() != SexAction.START_THROWING) {
         return;
      }

      if (this.mc.gameSettings.thirdPersonView != 0 || !this.mc.player.getPersistentID().equals(((PlayerGirlEntity)girlEntity).getOwnerUuid())) {
         return;
      }

      IBone iBone = animationProcessor.getBone("body");
      if (iBone == null) {
         return;
      }

      iBone.setHidden(true);
   }

   void lowerBodyWhenPickedUpFirstPerson(AnimationProcessor animationProcessor, GirlEntity girlEntity) {
      if (girlEntity.getCurrentAction() != SexAction.PICK_UP) {
         return;
      }

      if (this.mc.gameSettings.thirdPersonView != 0 || !this.mc.player.getPersistentID().equals(((IPlayerOwnedGirl)((Object)girlEntity)).getOwnerUuid())) {
         return;
      }

      IBone iBone = animationProcessor.getBone("body");
      if (iBone == null) {
         return;
      }

      IBone iBone2 = animationProcessor.getBone("steve");
      if (iBone2 == null) {
         return;
      }

      iBone.setPositionY(iBone.getPositionY() - 32.0f);
      iBone2.setPositionY(iBone2.getPositionY() - 32.0f);
   }

   void updateOwnerLegSwing(AnimationProcessor animationProcessor, IPlayerOwnedGirl iPlayerOwnedGirl, GirlEntity girl) {
      UUID uuid = iPlayerOwnedGirl.getOwnerUuid();

      if (uuid == null) {
         // BUGFIX (R-e): return value was discarded; fallback-to-partner branch was dead.
         uuid = girl.getPartnerUuid();
      }

      if (uuid == null) {
         return;
      }

      EntityPlayer player = girl.world.getPlayerEntityByUUID(uuid);

      if (player == null) {
         return;
      }

      float f = MathUtil.lerp(player.prevLimbSwingAmount, player.limbSwingAmount, this.mc.getRenderPartialTicks());
      float f5 = player.limbSwing;
      float f6 = (float)Math.sin((double)f5);
      // BUG (suspected): bone names use CamelCase ("LeftLeg"/"RightLeg") while every other
      // model in this mod uses the "legL"/"legR" convention; if the goblin geo json does not
      // actually contain these bones, getBone returns null and this throws an NPE.
      IBone iBone = animationProcessor.getBone("LeftLeg");
      IBone iBone2 = animationProcessor.getBone("RightLeg");
      float f7 = AngleUtil.toRadians(60.0F * f6 * f);
      iBone.setRotationX(f7);
      iBone2.setRotationX(-f7);
   }

   void rotateSittingHeadTowardsPlayer(GirlEntity girl, IBone iBone) {
      EntityPlayer player = girl.world.getClosestPlayerToEntity(girl, 15.0);

      if (player == null) {
         return;
      }

      Vec3d vec3d = player.getPositionVector();
      Vec3d vec3d2 = girl.getPositionVector();
      Vec3d vec3d3 = vec3d.subtract(vec3d2);
      float f = girl.rotationYaw;
      int n = 0;
      switch ((int)f) {
         case 0:
            n = vec3d.z > vec3d2.z ? 1 : 0;
            break;
         case 180:
            n = vec3d.z < vec3d2.z ? 1 : 0;
            break;
         case 90:
            n = vec3d.x < vec3d2.x ? 1 : 0;
            break;
         case -90:
            n = vec3d.x > vec3d2.x ? 1 : 0;
      }

      if (n == 0) {
         iBone.setRotationY(0.0F);
         return;
      }

      float f2 = 0.0F;
      switch ((int)f) {
         case 180:
            f2 = 90.0F;
            break;
         case 90:
            f2 = 180.0F;
            break;
         case 0:
            f2 = -90.0F;
      }

      float f3 = (float)(-(MathHelper.atan2(vec3d3.z, vec3d3.x) * (180.0 / Math.PI) + (double)f2));
      float f4 = MiscUtil.clamp((float)((double)player.getEyeHeight() + vec3d.y - ((double)girl.getEyeHeight() + vec3d2.y)), -0.75F, 0.75F);
      iBone.setRotationY(AngleUtil.toRadians(f3));
      iBone.setRotationX(f4);
   }

   void lookAtClosestPlayer(GirlEntity girl, IBone iBone, IBone iBone2) {
      EntityPlayer player = girl.world.getClosestPlayerToEntity(girl, 15.0);

      if (player == null) {
         return;
      }

      Vec3d vec3d = player.getPositionVector();
      Vec3d vec3d2 = girl.getPositionVector();
      Vec3d vec3d3 = vec3d.subtract(vec3d2);
      float f = (float)(-(Math.atan2(vec3d3.z, vec3d3.x) * (180.0 / Math.PI))) + 90.0F;
      float f3 = MiscUtil.clamp((float)((double)player.getEyeHeight() + vec3d.y - ((double)girl.getEyeHeight() + vec3d2.y)), -0.75F, 0.75F);
      iBone.setRotationY(AngleUtil.toRadians(f));
      iBone2.setRotationX(f3);
   }

   void updateThrownBodyVisibility(IBone iBone, AnimationProcessor animationProcessor, GirlEntity girl) {
      if (girl.isRegistered()) {
         iBone.setHidden(true);
         return;
      }

      iBone.setHidden(false);
      animationProcessor.getBone("steve").setHidden(true);
   }

   void updateThrownBodyVisibilityForOwner(IBone iBone, AnimationProcessor animationProcessor, GirlEntity girl, IPlayerOwnedGirl iPlayerOwnedGirl) {
      if (girl.isRegistered()) {
         iBone.setHidden(true);
      } else {
         iBone.setHidden(iPlayerOwnedGirl.getThrowTicks() < 15);
      }

      if (!girl.isRegistered()) {
         animationProcessor.getBone("steve").setHidden(true);
      }

   }

   @Override
   public String[] getHelmetBones() {
      return new String[]{"armorHelmet"};
   }

   @Override
   public String[] getChestArmorBones() {
      return new String[]{"armorBoobL", "armorBoobR"};
   }

   @Override
   public String[] getUpperBodyBones() {
      return new String[]{"nippleL", "nippleR"};
   }

   @Override
   public String[] getLegArmorBones() {
      return new String[]{"armorCheekR", "armorCheekL", "armorLegL", "armorLegR", "armorShinL", "armorShinR", "armorTorso"};
   }

   @Override
   public String[] getLowerBodyBones() {
      return new String[]{"fuckhole", "vagina", "meatCheekR", "meatCheekL", "meatLegL", "meatLegR", "meatShinL", "meatShinR"};
   }

   @Override
   public String[] getShoeBones() {
      return new String[]{"armorFootL", "armorFootR"};
   }

   @Override
   public String[] getFootBones() {
      return new String[]{"meatFootL", "meatFootR"};
   }

}
