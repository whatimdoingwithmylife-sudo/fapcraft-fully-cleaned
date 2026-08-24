package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.EyeAndKoboldColor;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.KoboldEntity;
import com.trolmastercard.sexmod.entity.PlayerKoboldEntity;
import com.trolmastercard.sexmod.entity.RandomizedAppearanceGirlEntity;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import java.util.Arrays;
import java.util.HashSet;
import javax.annotation.Nullable;
import javax.vecmath.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.math.Vec3i;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import net.minecraft.util.math.BlockPos;

public class KoboldNpcRenderer extends ArmedGirlGeoRenderer<KoboldEntity> {
   static final HashSet<String> MAIN_COLOR_BONES = new HashSet<>(
      Arrays.asList(
         "colorSpots",
         "neck",
         "head",
         "snout",
         "midSectionR",
         "midSectionL",
         "innerCheekLR",
         "innerCheekRR",
         "gayL",
         "gayR",
         "legR",
         "legL",
         "shinL",
         "toesL",
         "kneeL",
         "curvesL",
         "shinR",
         "toesR",
         "kneeR",
         "curvesR",
         "sideL",
         "sideR",
         "hip",
         "torsoL",
         "torsoR",
         "armR",
         "lowerArmR",
         "ellbowR",
         "armL",
         "lowerArmL",
         "ellbowL",
         "hornUL",
         "hornUR",
         "tail",
         "tail2",
         "tail3",
         "tail4",
         "tail5",
         "hornDL2",
         "hornDR2",
         "hornDR3M",
         "hornDL3M",
         "frecklesAL1",
         "frecklesAL2",
         "frecklesAR1",
         "frecklesAR2",
         "frecklesHL1",
         "frecklesHL2",
         "frecklesHR1",
         "frecklesHR2"
      )
   );
   static final HashSet<String> SECONDARY_COLOR_BONES = new HashSet<>(
      Arrays.asList(
         "boobR",
         "boobL",
         "frontNeck",
         "Rside",
         "Lside",
         "frontAndInside",
         "innerCheekLL",
         "innerCheekRL",
         "layer",
         "layer2",
         "down",
         "down2",
         "down3",
         "down4",
         "down5",
         "fuckhole",
         "hornDR3S",
         "hornDL3S",
         "assholeCoverUp",
         "assholeCoverUp2"
      )
   );
   Minecraft mc = Minecraft.getMinecraft();
   Vector3f lastRenderPos;

   public KoboldNpcRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel, double d) {
      super(renderManager, animatedGeoModel, d);
   }

   @Override
   protected Vec3i computeBoneColor(String string) {
      EntityDataManager entityDataManager = ((KoboldEntity)this.girl).getDataManager();
      EyeAndKoboldColor eyeAndKoboldColor = EyeAndKoboldColor.valueOf((String)entityDataManager.get(KoboldEntity.BODY_COLOR));
      BlockPos blockPos = (BlockPos)entityDataManager.get(KoboldEntity.EYE_COLOR);
      if (MAIN_COLOR_BONES.contains(string)) {
         return eyeAndKoboldColor.getMainColor();
      }

      if (SECONDARY_COLOR_BONES.contains(string)) {
         return eyeAndKoboldColor.getSecondaryColor();
      }

      if ("irisR".equals(string) || "irisL".equals(string)) {
         return blockPos;
      }

      return DEFAULT_BONE_COLOR;
   }

   @Override
   protected ItemStack resolveHeldItem(@Nullable ItemStack itemStack) {
      KoboldEntity koboldEntity = (KoboldEntity)this.girl;
      switch (koboldEntity.getCurrentAction()) {
         case MINE:
            if (koboldEntity.getDataManager().get(KoboldEntity.CHOPPING_TREE)) {
               return new ItemStack(Items.IRON_AXE);
            }

            return new ItemStack(Items.IRON_PICKAXE);
         case NULL:
            if (koboldEntity.getDataManager().get(KoboldEntity.TRIBE_IN_DANGER)) {
               return new ItemStack(Items.IRON_SWORD);
            }
            break;
         case ATTACK:
            return new ItemStack(Items.IRON_SWORD);
      }

      return itemStack;
   }

   @Override
   public void renderBoneRecursively(BufferBuilder bufferBuilder, GeoBone bone, float f, float f5, float f6, float f7, double d) {
      if (this.girl.world instanceof DummyWorldClient) {
         return;
      }

      String string = bone.getName();
      if ("blowOpening".equals(string)) {
         d = 0.0;
      }

      if ("mouth".equals(string)) {
         String[] stringArray = RandomizedAppearanceGirlEntity.getModelSeedParts(this.girl);
         int i = Integer.parseInt(stringArray[7]);
         if (i == 1) {
            d = -0.078125;
         }
      }

      super.renderBoneRecursively(bufferBuilder, bone, f, f5, f6, f7, d);
   }

   @Override
   protected void applyBodyScale() {
      float f = 0.25F - this.girl.getDataManager().get(PlayerKoboldEntity.SIZE);
      GlStateManager.scale(1.0F - f, 1.0F - f, 1.0F - f);
   }

   @Override
   protected void applySkinPassScale() {
      float f = 0.25F - this.girl.getDataManager().get(PlayerKoboldEntity.SIZE);
      double d = 1.0 / (1.0 - (double)f);
      GlStateManager.scale(d, d, d);
   }

   @Override
   protected ItemStack getActionDisplayItem() {
      String string = this.girl.getDataManager().get(GirlEntity.QUEUED_ACTION);

      if ("STARTBLOWJOB".equals(string)) {
         return new ItemStack(Items.IRON_PICKAXE);
      }

      return "ANAL_START".equals(string) ? new ItemStack(Items.GOLD_INGOT, 3) : null;

   }

   public void renderGirl(KoboldEntity koboldEntity, double d, double d4, double d5, float f, float f3) {
      String string = koboldEntity.getDataManager().get(RandomizedAppearanceGirlEntity.BODY_COLOR);

      if (koboldEntity.cachedBodyColor == null) {
         koboldEntity.cachedBodyColor = string;
      }

      if (!koboldEntity.cachedBodyColor.equals(string)) {
         clearBoneColorCache();
         koboldEntity.cachedBodyColor = string;
      }

      this.lastRenderPos = new Vector3f((float)d, (float)d4, (float)d5);
      super.renderGirl(koboldEntity, d, d4, d5, f, f3);
   }

   @Override
   protected void renderNameTag(double d, double d4, double d5) {
      EntityDataManager entityDataManager = this.girl.getDataManager();
      String string = entityDataManager.get(KoboldEntity.TRIBE_NAME);

      if ("null".equals(string)) {
         super.renderNameTag(d, d4, d5);
         return;
      }

      EyeAndKoboldColor eyeAndKoboldColor = EyeAndKoboldColor.valueOf(entityDataManager.get(KoboldEntity.BODY_COLOR));
      string = eyeAndKoboldColor.getTextColor() + " -" + string + "-";
      this.renderLivingLabel(this.girl, this.girl.getChatName() + string, d, d4 + (double)this.girl.getNameplateOffset(), d5, 300);
   }

}
