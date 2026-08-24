package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.GoblinEntity;
import com.trolmastercard.sexmod.entity.GoblinEyeColor;
import com.trolmastercard.sexmod.entity.GoblinHairColor;
import com.trolmastercard.sexmod.entity.GoblinSkinColor;
import com.trolmastercard.sexmod.entity.NpcGirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGoblinEntity;
import com.trolmastercard.sexmod.entity.RandomizedAppearanceGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.util.AngleUtil;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.MiscUtil;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import javax.annotation.Nullable;
import javax.vecmath.Vector4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.geo.render.built.GeoCube;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import net.minecraft.item.ItemBlock;

public class GoblinNpcRenderer extends ArmedGirlGeoRenderer<GoblinEntity> {
   static final Vec3i BAND_COLOR = new Vec3i(255, 255, 255);
   static final float GUI_RENDER_YAW = -420.69F;
   static final float SHOULDER_PIVOT_Y = 8.0F;
   static final float unusedOffsetConstant = 3.0F;
   public static final Vec3d unusedSpawnOffset = new Vec3d(10.0, -20.0, -10.0);
   static final float unusedJiggleAmount = 0.1F;
   static final HashSet<String> MEAT_BODY_BONES = new HashSet<>(
      Arrays.asList(
         "meatTorso",
         "meatCheekR",
         "meatCheekL",
         "meatFootR",
         "meatFootL",
         "meatShinR",
         "meatShinL",
         "meatLegL",
         "meatLegR",
         "nippleR",
         "nippleL",
         "preggy",
         "shoeL",
         "shoeR",
         "frontAndInside",
         "Lside",
         "Rside",
         "cheekR",
         "cheekL",
         "fuckhole",
         "head",
         "nose",
         "neck",
         "armL",
         "lowerArmL",
         "armR",
         "lowerArmR",
         "torso",
         "LegL",
         "LegR",
         "shinL",
         "shinR"
      )
   );
   static final HashSet<String> FACE_DETAIL_BONES = new HashSet<>(Arrays.asList("lashR", "lashL", "closedR", "closedL", "browL", "browR", "closedL", "closedL"));
   static final HashSet<String> RIGHT_SIDE_BONES = new HashSet<>(Arrays.asList("meatLegR", "meatShinR", "meatFootR", "boobR", "boobR1", "boobR2"));
   static Minecraft mc;
   float cachedPartialTicks = 0.0F;
   boolean isShoulderIdlePass = false;
   boolean isPickUpPass = false;
   static float cachedRenderYaw = 0.0F;
   float cachedLightLevel = 0.0F;
   public static float jiggleCache1 = 0.0F;
   public static float jiggleCache2 = 0.0F;
   public static float jiggleCache3 = 0.0F;
   public static float jiggleCache4 = 0.0F;
   public static float jiggleAmplitudeZ = 0.0F;
   public static float jiggleAmplitudeX = 0.0F;

   public GoblinNpcRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel, double d) {
      super(renderManager, animatedGeoModel, d);
      mc = Minecraft.getMinecraft();
   }

   protected ResourceLocation getOwnerSkinTexture(GoblinEntity goblinEntity) throws IOException {
      UUID uuid = goblinEntity.getPartnerUuid();
      if (uuid == null) {
         uuid = goblinEntity.getOwnerUuid();
      }

      if (goblinEntity.world instanceof DummyWorldClient || uuid == null) {
         ResourceLocation resourceLocation = playerSkinCache.get(mc.getSession().getProfile().getId());
         if (resourceLocation == null) {
            return this.downloadSkinTexture(mc.getSession().getProfile().getId(), goblinEntity.world);
         }

         return resourceLocation;
      }

      ResourceLocation resourceLocation2 = playerSkinCache.get(uuid);
      if (resourceLocation2 == null) {
         return this.downloadSkinTexture(uuid, goblinEntity.world);
      }

      return resourceLocation2;
   }

   public static void renderGoblinForGui(GirlEntity girl, float f) {
      mc.getRenderManager().renderEntity(girl, 0.0, 0.0, 0.0, GUI_RENDER_YAW, f, false);
   }

   public static void applyViewBobbing(float f) {
      if (!(mc.getRenderViewEntity() instanceof EntityPlayer)) {
         return;
      }

      EntityPlayer player2 = (EntityPlayer)mc.getRenderViewEntity();
      float f6 = player2.distanceWalkedModified - player2.prevDistanceWalkedModified;
      float f7 = -(player2.distanceWalkedModified + f6 * f);
      float f8 = player2.prevCameraYaw + (player2.cameraYaw - player2.prevCameraYaw) * f;
      float f9 = MathHelper.sin(f7 * (float) Math.PI) * f8 * 0.5F;
      GlStateManager.translate(
         Math.cos((double)mc.player.rotationYaw * (Math.PI / 180.0)) * (double)f9,
         (double)Math.abs(MathHelper.cos(f7 * (float) Math.PI) * f8),
         Math.sin((double)mc.player.rotationYaw * (Math.PI / 180.0)) * (double)f9
      );
   }

   // NOTE: the original obfuscated jar held this in a ZKM-renamed method ("render")
   // reached via a compiler bridge from renderGeoModel; the decompiler dropped the
   // bridge, so the goblin always rendered at full opacity. Restored as the direct
   // override — the pre-obfuscation structure: vanishProgress is the model alpha.
   @Override
   public void renderGeoModel(GeoModel geoModel, GoblinEntity goblinEntity, float f, float f6, float f7, float f8, float f9) {
      super.renderGeoModel(geoModel, goblinEntity, f, f6, f7, f8, goblinEntity.vanishProgress);
   }

   @Override
   public void doRenderShadowAndFire(Entity entity, double d, double d2, double d3, float f, float f2) {
      if (!(entity instanceof GoblinEntity)) {
         super.doRenderShadowAndFire(entity, d, d2, d3, f, f2);
         return;
      }

      GoblinEntity goblinEntity = (GoblinEntity)entity;
      if (goblinEntity.getCurrentAction() != SexAction.PICK_UP && goblinEntity.getCurrentAction() != SexAction.SHOULDER_IDLE) {
         super.doRenderShadowAndFire(entity, d, d2, d3, f, f2);
      }
   }

   public static Vec3d computeShoulderRenderOffset(World world, GirlEntity girl, UUID uuid, double d, double d4, double d5) {
      if (world == null) {
         return new Vec3d(d, d4, d5);
      }

      if (uuid == null) {
         return new Vec3d(d, d4, d5);
      }

      if (girl == null) {
         return new Vec3d(d, d4, d5);
      }

      EntityPlayer player2 = world.getPlayerEntityByUUID(uuid);

      if (player2 == null) {
         return new Vec3d(d, d4, d5);
      }

      Vec3d vec3d = player2.getPositionVector();
      Vec3d vec3d2 = mc.player.getPositionVector();
      girl.prevRenderYawOffset = player2.prevRotationYawHead;
      girl.renderYawOffset = player2.rotationYawHead;
      girl.setCurrentAction(SexAction.START_THROWING);
      return vec3d.subtract(vec3d2);
   }

   public void renderGirl(GoblinEntity var1_1, double var2_2, double var4_3, double var6_4, float var8_5, float var9_6) {
      this.girl = var1_1;
      this.isShoulderIdlePass = GUI_RENDER_YAW == var8_5 && var1_1.getCurrentAction() == SexAction.SHOULDER_IDLE;
      this.isPickUpPass = GUI_RENDER_YAW == var8_5 && var1_1.getCurrentAction() == SexAction.PICK_UP;
      this.cachedLightLevel = (float)var1_1.world.getLight(var1_1.getPosition(), true);
      this.cachedPartialTicks = var9_6;
      GoblinNpcRenderer.cachedRenderYaw = var8_5;
      SexAction var10_7 = var1_1.getCurrentAction();
      UUID var11_8 = var1_1.getOwnerUuid();
      if (var1_1.isRegistered()) {
         Vec3d var12_9 = GoblinNpcRenderer.computeShoulderRenderOffset(var1_1.world, var1_1, var11_8, var2_2, var4_3, var6_4);
         var2_2 = var12_9.x;
         var4_3 = var12_9.y;
         var6_4 = var12_9.z;
      }
      if ((var10_7 == SexAction.THROWN || var10_7 == SexAction.START_THROWING) && GoblinNpcRenderer.mc.gameSettings.thirdPersonView == 0 && var8_5 == GUI_RENDER_YAW && !var1_1.isRegistered()) {
         return;
      }
      if (!var1_1.isRegistered()) {
         float var12_10 = var1_1.getSyncedYaw().floatValue();
         var1_1.prevRenderYawOffset = var12_10;
         var1_1.renderYawOffset = var12_10;
      }
      if (GoblinNpcRenderer.isFirstPersonCarryAction(var1_1, var10_7)) {
         if (GoblinNpcRenderer.mc.player.getPersistentID().equals(var11_8)) {
            if (var8_5 != GUI_RENDER_YAW) {
               return;
            }
            var1_1.renderYawOffset = GoblinNpcRenderer.mc.player.rotationYaw + 180.0f;
            var1_1.prevRenderYawOffset = GoblinNpcRenderer.mc.player.rotationYaw + 180.0f;
            Vec3d var12_11 = GoblinNpcRenderer.mc.player.getLookVec();
            GlStateManager.pushMatrix();
            GlStateManager.translate(var12_11.x, var12_11.y + (double)GoblinNpcRenderer.mc.player.getEyeHeight(), var12_11.z);
            Vec3d var13_17 = GoblinEntity.rotateAroundY(new Vec3d(-Math.abs(GoblinNpcRenderer.mc.player.rotationPitch), 0.0, 0.0), GoblinNpcRenderer.mc.player.rotationYaw);
            GlStateManager.rotate(GoblinNpcRenderer.mc.player.rotationPitch, (float)var13_17.x, 0.0f, (float)var13_17.z);
            var2_2 = 0.0;
            var4_3 = 0.0;
            var6_4 = 0.0;
         } else {
            if (!var1_1.isRegistered() || var11_8 == null || GoblinNpcRenderer.mc.player.getPersistentID().equals(var11_8)) {
               if (var11_8 != null && !GoblinNpcRenderer.mc.player.getPersistentID().equals(var11_8)) {
                  EntityPlayer var12_12 = var1_1.world.getPlayerEntityByUUID(var11_8);
                  if (var12_12 != null) {
                     var1_1.renderYawOffset = var12_12.rotationYaw;
                     var1_1.prevRenderYawOffset = var12_12.rotationYaw;
                  }
               } else {
                  var1_1.renderYawOffset = GoblinNpcRenderer.mc.player.rotationYaw;
                  var1_1.prevRenderYawOffset = GoblinNpcRenderer.mc.player.rotationYaw;
               }
            }
            Vec3d var12_13 = GoblinNpcRenderer.getRelativePlayerPosition(var1_1, var1_1.getOwnerUuid(), var9_6);
            var2_2 = var12_13.x;
            var4_3 = var12_13.y;
            var6_4 = var12_13.z;
         }
      } else if (this.isShoulderIdlePass) {
         GoblinNpcRenderer.applyViewBobbing(var9_6);
         Vec3d var12_14 = new Vec3d(MathUtil.lerp(-0.1f, 0.2f, GoblinNpcRenderer.mc.gameSettings.fovSetting / 110.0f), 0.0, 0.0);
         var12_14 = GoblinEntity.rotateAroundY(var12_14, GoblinNpcRenderer.mc.player.rotationYaw);
         var2_2 = var12_14.x;
         var4_3 = var12_14.y;
         var6_4 = var12_14.z;
         var1_1.renderYawOffset = GoblinNpcRenderer.mc.player.rotationYaw;
         var1_1.prevRenderYawOffset = GoblinNpcRenderer.mc.player.prevRotationYaw;
         if (GoblinNpcRenderer.mc.player.isSneaking()) {
            var4_3 -= 0.075;
         }
      } else if (var10_7 == SexAction.SHOULDER_IDLE) {
         if (var11_8 == null) {
            return;
         }
         if (GoblinNpcRenderer.mc.player.getPersistentID().equals(var11_8) && GoblinNpcRenderer.mc.gameSettings.thirdPersonView == 0) {
            return;
         }
         EntityPlayer var12_15 = var1_1.world.getPlayerEntityByUUID(var11_8);
         if (var12_15 == null) {
            return;
         }
         Vector4f var13_18 = GoblinNpcRenderer.getRelativePlayerTransform(var12_15, var9_6);
         var2_2 = var13_18.x;
         var4_3 = var13_18.y;
         var6_4 = var13_18.z;
         var1_1.renderYawOffset = var13_18.w;
         if (var12_15.isSneaking()) {
            var4_3 -= 0.32;
         }
      } else if (var10_7 == SexAction.PICK_UP && var11_8 != null) {
         EntityPlayer var12_16 = var1_1.world.getPlayerEntityByUUID(var11_8);
         if (var12_16 != null) {
            var1_1.prevRenderYawOffset = var12_16.prevRotationYawHead;
            var1_1.renderYawOffset = var12_16.rotationYawHead;
         }
      }
      super.renderGirl(var1_1, var2_2, var4_3, var6_4, var8_5, var9_6);
      if (GoblinNpcRenderer.isFirstPersonCarryAction(var1_1, var10_7) && GoblinNpcRenderer.mc.gameSettings.thirdPersonView == 0 && GoblinNpcRenderer.mc.player.getPersistentID().equals(var11_8)) {
         GlStateManager.popMatrix();
      }
   }

   public static boolean isFirstPersonCarryAction(GirlEntity girlEntity, SexAction sexAction) {
      if (sexAction == SexAction.START_THROWING && !girlEntity.isRegistered()) {
         return false;
      }

      if (GoblinNpcRenderer.mc.gameSettings.thirdPersonView != 0
         && (sexAction == SexAction.START_THROWING || sexAction == SexAction.PICK_UP)) {
         return false;
      }

      switch (sexAction) {
         case PICK_UP:
         case CATCH:
         case CATCH_BJ:
         case CATCH_BJ_IDLE:
         case START_THROWING:
            return true;
         default:
            return false;
      }
   }

   public static Vec3d getRelativePlayerPosition(GirlEntity girl, UUID uuid, float f) {
      if (uuid == null) {
         return Vec3d.ZERO;
      }

      EntityPlayer player2 = girl.world.getPlayerEntityByUUID(uuid);

      if (player2 == null) {
         return Vec3d.ZERO;
      }

      Vec3d vec3d = MathUtil.lerp(new Vec3d(player2.prevPosX, player2.prevPosY, player2.prevPosZ), player2.getPositionVector(), (double)f);
      Vec3d vec3d2 = MathUtil.lerp(new Vec3d(mc.player.prevPosX, mc.player.prevPosY, mc.player.prevPosZ), mc.player.getPositionVector(), (double)f);
      return vec3d.subtract(vec3d2);
   }

   public static Vector4f getRelativePlayerTransform(EntityPlayer player2, float f) {
      EntityPlayerSP playerSp = mc.player;
      float f3 = MathUtil.lerp(player2.prevRenderYawOffset, player2.renderYawOffset, f);
      Vec3d vec3d = MathUtil.lerp(new Vec3d(player2.lastTickPosX, player2.lastTickPosY, player2.lastTickPosZ), player2.getPositionVector(), (double)f);
      Vec3d vec3d2 = MathUtil.lerp(new Vec3d(playerSp.lastTickPosX, playerSp.lastTickPosY, playerSp.lastTickPosZ), playerSp.getPositionVector(), (double)f);
      Vec3d vec3d3 = vec3d.subtract(vec3d2);
      return new Vector4f((float)vec3d3.x, (float)vec3d3.y, (float)vec3d3.z, f3);
   }

   @Override
   protected Vec3i computeBoneColor(String string) {
      String[] stringArray = RandomizedAppearanceGirlEntity.getModelSeedParts(this.girl);
      if (stringArray.length < 8) {
         return DEFAULT_BONE_COLOR;
      }

      if (string.contains("band")) {
         return BAND_COLOR;
      }

      // BUG (suspected): the length guard only checks < 8, but indices 8/9 are read below;
      // a seed with exactly 8 parts would throw ArrayIndexOutOfBoundsException.
      if (string.contains("eyeColor") || string.contains("eyeColor2")) {
         return GoblinNpcRenderer.parseEyeColor(stringArray[8]);
      }

      if (string.contains("variant") || string.contains("boob")) {
         return GoblinNpcRenderer.parseSkinColor(stringArray[7]);
      }

      if (string.contains("hair")) {
         return GoblinNpcRenderer.parseHairColor(stringArray[6]);
      }

      if (MEAT_BODY_BONES.contains(string)) {
         return GoblinNpcRenderer.parseSkinColor(stringArray[7]);
      }

      if (FACE_DETAIL_BONES.contains(string)) {
         return GoblinNpcRenderer.parseHairColor(stringArray[6]);
      }

      return DEFAULT_BONE_COLOR;
   }

   public static Vec3i parseEyeColor(String string) {
      return GoblinEyeColor.values()[Integer.parseInt(string)].getColor();
   }

   public static Vec3i parseSkinColor(String string) {
      return GoblinSkinColor.values()[Integer.parseInt(string)].getColor();
   }

   public static Vec3i parseHairColor(String string) {
      return GoblinHairColor.values()[Integer.parseInt(string)].getColor();
   }

   @Override
   protected void handleBone(BufferBuilder bufferBuilder, String string, GeoBone bone) {
      if (this.girl.world instanceof DummyWorldClient) {
         return;
      }

      String[] stringArray = RandomizedAppearanceGirlEntity.getModelSeedParts(this.girl);

      if (stringArray.length < 8) {
         return;
      }

      switch (string) {
         case "earL":
            updateFreckleBones(bone, stringArray[0], stringArray[1], stringArray[3]);
            break;
         case "earR":
            updateFreckleBones(bone, stringArray[0], stringArray[2], stringArray[4]);
            break;
         case "hair":
            getChildBoneByIndex(bone, stringArray[5]);
            break;
         case "body":
            bone.setPivotY(-0.15F);
            applyShoulderHeadTilt(this.girl, bone);
            break;
         case "LegR":
            applyJiggleRotation(this.isShoulderIdlePass, bone, 25.0F, 25.0F);
            break;
         case "boobR":
            applyJiggleRotation(this.isShoulderIdlePass, bone, 30.0F, 30.0F);
            break;
         case "boobR1":
            applyJiggleRotation(this.isShoulderIdlePass, bone, 10.0F, 15.0F);
            break;
         case "boobR2":
            applyJiggleRotation(this.isShoulderIdlePass, bone, 5.0F, 3.0F);
            break;
      }

      if (string.contains("crown")) {
         updateVariantBoneVisibility(this.girl, bone, stringArray[9]);
      }

   }

   public static void updateVariantBoneVisibility(GirlEntity girl, GeoBone bone, String string) {
      if (girl.isRegistered()) {
         bone.setHidden(true);
         return;
      }

      if (girl instanceof GoblinEntity) {
         int i = Integer.parseInt(string);
         bone.setHidden(i == 0);
      } else {
         if (girl instanceof PlayerGoblinEntity) {
            bone.setHidden(girl.getDataManager().get(NpcGirlEntity.HELMET_ITEM).isEmpty());
         }

      }
   }

   public static void applyJiggleRotation(boolean flag, GeoBone bone, float f, float f3) {
      if (mc.isGamePaused()) {
         return;
      }

      if (!flag) {
         return;
      }

      bone.setRotationX(bone.getRotationX() + AngleUtil.toRadians(MiscUtil.clamp(jiggleAmplitudeX, -f, f)));
      bone.setRotationZ(bone.getRotationZ() + AngleUtil.toRadians(MiscUtil.clamp(jiggleAmplitudeZ, -f3, f3)));
   }

   public static void applyShoulderHeadTilt(GirlEntity girlEntity, GeoBone geoBone) {
      if (GoblinNpcRenderer.cachedRenderYaw != GUI_RENDER_YAW || girlEntity.getCurrentAction() != SexAction.SHOULDER_IDLE) {
         return;
      }

      float f = -GoblinNpcRenderer.mc.getRenderManager().playerViewX;
      geoBone.setPivotY(SHOULDER_PIVOT_Y);
      if (mc.isGamePaused()) {
         return;
      }

      geoBone.setRotationX(geoBone.getRotationX() + AngleUtil.toRadians(f));
   }

   public static void getChildBoneByIndex(GeoBone bone, String string) {
      int i = Integer.parseInt(string);
      selectChildBone(bone, i);
   }

   static HashSet<Integer> pickPowerSetSubset(int i, String string) {
      int i4 = Integer.parseInt(string);
      int i5 = i - 1;
      ArrayList list2 = generatePowerSet(i5);

      while (i4 >= list2.size()) {
         i4 -= list2.size();
      }

      return (HashSet<Integer>)list2.get(i4);
   }

   static ArrayList<HashSet<Integer>> generatePowerSet(int i) {
      ArrayList list2 = new ArrayList();
      buildPowerSet(0, new HashSet<>(), i, list2);
      return list2;
   }

   static void buildPowerSet(int i, HashSet<Integer> set, int i3, ArrayList<HashSet<Integer>> list2) {
      if (i > i3) {
         list2.add(set);
         return;
      }

      HashSet set2 = new HashSet(set);
      buildPowerSet(i + 1, set, i3, list2);
      set2.add(i);
      buildPowerSet(i + 1, set2, i3, list2);
   }

   static HashSet<Integer> generateSeededIndices(int i, String string) {
      HashSet set = new HashSet();
      int i6 = Integer.parseInt(string);
      i6 = (int)(0.01F * (float)i6 * (float)i6);
      int i7 = Math.round((float)i6 / 100.0F * (float)i);
      Random random = new Random((long)i6);

      for (int i8 = 0; i8 < i7; i8++) {
         int i9 = random.nextInt(i);

         if (!set.contains(i9)) {
            set.add(i9);
            continue;
         }

         i8--;
      }

      return set;
   }

   static void updateFreckleBones(GeoBone bone, String string, String string2, String string3) {
      GeoBone bone2 = selectChildBone(bone, Integer.parseInt(string));
      GeoBone bone3 = selectChildBone(bone2, Integer.parseInt(string2));
      List list = bone3.childBones;
      int i = list.size();
      HashSet<Integer> set = pickPowerSetSubset(i, string3);
      bone3.childBones.forEach(var0x -> var0x.setHidden(true));
      set.forEach(var1x -> showChildBone(bone3, var1x));
   }

   @Override
   protected Vec3i adjustBoneColor(Vec3i vec3i) {
      if (!this.isShoulderIdlePass && !this.isPickUpPass) {
         return vec3i;
      }

      float f = MiscUtil.clamp(this.cachedLightLevel, 2.0f, 15.0f) / 15.0f;
      return new Vec3i((float)vec3i.getX() * f, (float)vec3i.getY() * f, (float)vec3i.getZ() * f);
   }

   @Override
   protected ItemStack resolveHeldItem(@Nullable ItemStack itemStack) {
      SexAction sexAction = ((GoblinEntity)this.girl).getCurrentAction();
      if (sexAction == SexAction.RUN || sexAction == SexAction.CATCH) {
         return ((GoblinEntity)this.girl).getDataManager().get(GoblinEntity.STOLEN_ITEM);
      }

      return itemStack;
   }

   @Override
   public HashSet<String> getExcludedBones() {
      return new HashSet<>(
         Arrays.asList(
            "boobs",
            "booty",
            "vagina",
            "fuckhole",
            "preggy",
            "LegL",
            "LegR",
            "cheekR",
            "cheekL"
         )
      );
   }

   @Override
   protected float getItemRenderScale() {
      return this.girl.getCurrentAction() == SexAction.CATCH ? 0.5F : 1.0F;

   }

   @Override
   protected Vec3d getItemRotation(ItemStack itemStack) {
      if (itemStack == null) {
         return Vec3d.ZERO;
      }

      if (itemStack.getItem() instanceof ItemBlock || itemStack.getMaxStackSize() == 1) {
         return super.getItemRotation(itemStack);
      }

      return new Vec3d(180.0, 0.0, 0.0);
   }

   @Override
   public void renderTintedCube(BufferBuilder bufferBuilder, GeoCube geoCube, GeoBone geoBone, float f, float f2, float f3, float f4, double d) {
      if (this.isShoulderIdlePass && !RIGHT_SIDE_BONES.contains(geoBone.getName())) {
         return;
      }

      if (this.hiddenBones.contains(geoBone.getName())) {
         return;
      }

      this.currentBone = geoBone;
      super.renderTintedCube(bufferBuilder, geoCube, geoBone, f, f2, f3, f4, d);
   }

}
