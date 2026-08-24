package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.ClientProxy;
import com.trolmastercard.sexmod.client.gui.CharacterCustomizationScreen;
import com.trolmastercard.sexmod.custommodel.CustomModelManager;
import com.trolmastercard.sexmod.entity.NpcGirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.model.geo.GirlGeoModel;
import com.trolmastercard.sexmod.render.CustomModelEntityRenderer;
import com.trolmastercard.sexmod.render.util.JigglePhysicsHelper;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.render.util.IBoneTintFilter;
import com.trolmastercard.sexmod.util.FloatVec3;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.MatrixUtil;
import com.trolmastercard.sexmod.util.MiscUtil;
import com.trolmastercard.sexmod.util.PlayerSkinDownloader;
import com.trolmastercard.sexmod.util.VectorUtil;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Objects;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import javax.imageio.ImageIO;
import javax.vecmath.Matrix4f;
import javax.vecmath.Vector4f;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.IAnimatableModel;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.geo.render.built.GeoQuad;
import software.bernie.geckolib3.geo.render.built.GeoVertex;
import software.bernie.geckolib3.geo.render.built.GeoCube;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.model.provider.GeoModelProvider;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;
import software.bernie.geckolib3.renderers.geo.RenderHurtColor;
import software.bernie.shadowed.eliotlash.mclib.utils.Interpolations;
import javax.vecmath.Tuple3f;
import javax.vecmath.Tuple4f;
import javax.vecmath.Vector3f;
import software.bernie.geckolib3.util.MatrixStack;

public abstract class GirlGeoRenderer<T extends GirlEntity & IAnimatable> extends GeoEntityRenderer<T> implements IBoneTintFilter {
   protected static final ResourceLocation LINE_TEXTURE = new ResourceLocation("sexmod", "textures/line.png");
   /** Fallback texture bound when player-skin download fails — vanilla Steve from Minecraft assets. */
   protected static final ResourceLocation FALLBACK_PLAYER_TEXTURE =
       new ResourceLocation("minecraft", "textures/entity/steve.png");
   static final float VISIBILITY_BOUNDING_SCALE = 1.5F;
   protected double leashYOffset;
   protected T girl;
   protected static Minecraft mc;
   protected static HashMap<UUID, ResourceLocation> playerSkinCache = new HashMap<>();
   Color skinColor = new Color(245, 199, 165);
   Color nippleColor = new Color(245, 157, 169);
   boolean skinDownloadFailed = false;
   protected HashSet<String> hiddenBones = new HashSet<>();
   Integer unusedIntegerK = null;
   Integer unusedIntegerB = null;
   Integer unusedIntegerD = null;
   float bowDrawProgress = 0.0F;
   public static BufferBuilder currentBufferBuilder;
   Matrix4f capturedModelMatrix = null;
   protected GeoBone currentBone = null;

   public GirlGeoRenderer(RenderManager renderManager, AnimatedGeoModel<T> animatedGeoModel, double d) {
      super(renderManager, animatedGeoModel);
      this.leashYOffset = d;
      mc = Minecraft.getMinecraft();
      this.shadowSize = 0.2F;
   }

   protected ResourceLocation getSkinTexture(T t) throws IOException {
      if (!(t.world instanceof DummyWorldClient) && t.getPartnerUuid() != null) {
         ResourceLocation resourceLocation2 = playerSkinCache.get(t.getPartnerUuid());
         if (resourceLocation2 == null) {
            return this.downloadSkinTexture(t.getPartnerUuid(), t.world);
         }

         return resourceLocation2;
      }

      ResourceLocation resourceLocation = playerSkinCache.get(mc.getSession().getProfile().getId());
      if (resourceLocation == null) {
         return this.downloadSkinTexture(mc.getSession().getProfile().getId(), t.world);
      }

      return resourceLocation;
   }

   protected ResourceLocation downloadSkinTexture(UUID uuid, World world) throws IOException {
      BufferedImage bufferedImage;
      try {
         bufferedImage = PlayerSkinDownloader.downloadSkin(uuid);
         Graphics graphics = bufferedImage.getGraphics();
         graphics.setColor(this.skinColor);
         graphics.fillRect(0, 0, 4, 3);
         graphics.setColor(this.nippleColor);
         graphics.fillRect(4, 0, 3, 3);
      } catch (Exception exception) {
         if (!this.skinDownloadFailed) {
            this.skinDownloadFailed = true;
         }

         bufferedImage = ImageIO.read(mc.getResourceManager().getResource(new ResourceLocation("sexmod", "textures/player/steve.png")).getInputStream());
      }

      playerSkinCache.put(uuid, this.renderManager.renderEngine.getDynamicTextureLocation("player" + uuid, new DynamicTexture(bufferedImage)));
      return playerSkinCache.get(uuid);
   }

   protected static float getInterpolatedBodyYaw(GirlEntity girl, float f) {
      if (girl.shouldBeAtTargetPos()) {
         return girl.getSyncedYaw();
      }

      return MathUtil.lerp(girl.prevRenderYawOffset, girl.renderYawOffset, f);
   }

   protected void applyBodyScale() {
   }

   protected void applySkinPassScale() {
   }

   float getForwardRaycastDistance(World world, Vec3d vec3d, float f, float f3) {
      RayTraceResult rayTraceResult = this.rayTraceBlocks(vec3d, vec3d.add(VectorUtil.rotateYawPitch(new Vec3d(0.0, 0.0, -4.0), f, f3)), world);

      if (rayTraceResult == null) {
         return 4.0F;
      }

      Vec3d vec3d2 = rayTraceResult.hitVec;

      if (vec3d2 == null) {
         return 4.0F;
      }

      return (float)vec3d.distanceTo(vec3d2);
   }

   boolean isGirlVisible(T t, EntityPlayer player) {
      if (t instanceof PlayerGirlEntity) {
         return true;
      }

      World world2 = t.world;
      Vec3d vec3d = t.getPositionVector();
      float f = t.width * VISIBILITY_BOUNDING_SCALE;
      float f6 = t.height * VISIBILITY_BOUNDING_SCALE;
      Vec3d vec3d2 = player.getPositionVector().add(0.0, (double)player.getEyeHeight(), 0.0);
      int i = mc.gameSettings.thirdPersonView;

      if (i != 0) {
         return true;
      }

      // BUG (suspected): the third-person camera-offset block below is dead code — i is
      // always 0 here because of the early return above.
      if (i > 0) {
         float f7 = player.rotationYaw;
         float f8 = player.rotationPitch;
         if (i == 2) {
            f8 += 180.0F;
         }

         float f9 = 4.0F;
         Vec3d vec3d3 = vec3d2.add(
            (double)(MathHelper.sin(f7 * (float) (Math.PI / 180.0)) * MathHelper.cos(f8 * (float) (Math.PI / 180.0)) * f9),
            (double)(MathHelper.sin(f8 * (float) (Math.PI / 180.0)) * f9),
            (double)(-MathHelper.cos(f7 * (float) (Math.PI / 180.0)) * MathHelper.cos(f8 * (float) (Math.PI / 180.0)) * f9)
         );
         BlockPos blockPos = new BlockPos(vec3d3);
         boolean flag = world2.isAirBlock(blockPos);
         if (!flag) {
            vec3d2 = vec3d3;
         } else if (world2.isAirBlock(blockPos.add(0, 1, 0))) {
            vec3d2 = new Vec3d(vec3d3.x, (double)(blockPos.getY() + 1), vec3d3.z);
         }
      }

      Vec3d[] vec3dArray = new Vec3d[]{
         vec3d.add((double)(-f / 2.0F), 0.0, (double)(-f / 2.0F)),
         vec3d.add((double)(-f / 2.0F), 0.0, (double)(f / 2.0F)),
         vec3d.add((double)(f / 2.0F), 0.0, (double)(-f / 2.0F)),
         vec3d.add((double)(f / 2.0F), 0.0, (double)(f / 2.0F)),
         vec3d.add((double)(-f / 2.0F), (double)f6, (double)(-f / 2.0F)),
         vec3d.add((double)(-f / 2.0F), (double)f6, (double)(f / 2.0F)),
         vec3d.add((double)(f / 2.0F), (double)f6, (double)(-f / 2.0F)),
         vec3d.add((double)(f / 2.0F), (double)f6, (double)(f / 2.0F))
      };

      for (Vec3d var25 : vec3dArray) {
         RayTraceResult rayTraceResult = this.rayTraceBlocks(vec3d2, var25, world2);

         if (rayTraceResult == null) {
            return true;
         }

         IBlockState blockState = world2.getBlockState(rayTraceResult.getBlockPos());

         if (blockState.isTranslucent()) {
            return true;
         }

         if (blockState.getBlock().getRenderLayer() != BlockRenderLayer.SOLID) {
            return true;
         }

      }

      return false;
   }

   HashSet<String> collectHiddenBones(Boolean bl, boolean flag) {
      if (ClientProxy.IS_PRELOADING) {
         return new HashSet<String>();
      }

      HashSet<String> hashSet = bl ? CharacterCustomizationScreen.getSelectedModelNames() : ((GirlEntity)this.girl).getCustomModelNames();
       HashSet<String> hashSet2 = new HashSet<String>();
       for (String string : hashSet) {
           CustomModelManager.b b2 = CustomModelManager.getModelData(string);
            if (b2 == null) {
                continue;
            }

             if (!b2.isEnabledWhenNude() && flag) {
                 continue;
             }

           hashSet2.addAll(b2.getHiddenBones());
       }
       return hashSet2;
   }

   public void renderGeoModel(GeoModel geoModel, T t, float f, float f2, float f3, float f4, float f5) {
      if (GirlGeoRenderer.mc.player != null
         && !((GirlEntity)t).isRegistered()
         && ((GirlEntity)t).shouldCullWhenOccluded()
         && !this.isGirlVisible(t, GirlGeoRenderer.mc.player)) {
         return;
      }

      GlStateManager.enableRescaleNormal();
      this.captureModelMatrix(t, f, f2, f3, f4, f5);
      this.renderLate(t, f, f2, f3, f4, f5);
      BufferBuilder bufferBuilder = Tessellator.getInstance().getBuffer();
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
      this.bindTexture(Objects.requireNonNull(this.getEntityTexture(this.girl)));
      this.hiddenBones.clear();
      this.hiddenBones = this.collectHiddenBones(((GirlEntity)t).isRegistered(), ((GirlEntity)t).getCurrentModel() == 0);
      this.applyBodyScale();
      JigglePhysicsHelper.cacheBoneTints(((GirlEntity)t).getAnimationProcessor().getModelRendererList(), this.getExcludedBones(), this);
      JigglePhysicsHelper.updateLightDirection(t, f);
      this.renderTopLevelBones(geoModel, bufferBuilder, t, f2, f3, f4, f5, f);
      this.renderAfter(t, f, f2, f3, f4, f5);
      GlStateManager.disableRescaleNormal();
      GlStateManager.enableCull();
      GL20.glUseProgram(0);
   }

   protected void renderTopLevelBones(GeoModel geoModel, BufferBuilder bufferBuilder, T t, float f, float f6, float f7, float f8, float f9) {
      GeoBone bone = null;

      for (GeoBone var11 : geoModel.topLevelBones) {
         if (var11.getName().equals("steve")) {
            bone = var11;
         } else {
            this.renderRecursively(bufferBuilder, var11, f, f6, f7, f8);
         }
      }

      Tessellator.getInstance().draw();
      this.applySkinPassScale();
      if (bone == null) {
         return;
      }

      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);

      try {
         Minecraft.getMinecraft().renderEngine.bindTexture(this.getSkinTexture(this.girl));
      } catch (IOException iOException) {
         iOException.printStackTrace();
         // Skin download failed — bind a known-good fallback so the "steve" bone
         // doesn't render with the previously-bound entity texture (goblin.png, etc.).
         // Vanilla Steve is always available since it ships with Minecraft itself.
         Minecraft.getMinecraft().renderEngine.bindTexture(FALLBACK_PLAYER_TEXTURE);
      }

      this.renderRecursively(bufferBuilder, bone, f, f6, f7, this.girl.getRenderScale());
      Tessellator.getInstance().draw();
   }

   String readFileContents(String string) {
      StringBuilder stringBuilder = new StringBuilder();

      try (BufferedReader bufferedReader = new BufferedReader(new FileReader(string))) {
         String string2;
         while ((string2 = bufferedReader.readLine()) != null) {
            stringBuilder.append(string2).append("//\n");
         }
      } catch (IOException iOException2) {
         iOException2.printStackTrace();
      }

      return stringBuilder.toString();
   }

   protected void renderNameTag(double d, double d4, double d5) {
      if (this.girl.isRegistered()) {
         return;
      }

      if (this.girl.getCurrentAction().hideNameTag) {
         return;
      }

      if (mc.getRenderManager().renderViewEntity == null) {
         return;
      }

      this.renderLivingLabel(this.girl, this.girl.getChatName(), d, d4 + (double)this.girl.getNameplateOffset(), d5, 300);
   }

   Vec3d computeHorsebackOffset(EntityPlayer player2, float f) {
      EntityLiving living = (EntityLiving)player2.getRidingEntity();
      EntityPlayerSP playerSp = mc.player;
      Vec3d vec3d = living.getLookVec();
      Vec3d vec3d2 = MathUtil.lerp(new Vec3d(player2.lastTickPosX, player2.lastTickPosY, player2.lastTickPosZ), player2.getPositionVector(), (double)f);
      Vec3d vec3d3 = MathUtil.lerp(new Vec3d(playerSp.lastTickPosX, playerSp.lastTickPosY, playerSp.lastTickPosZ), playerSp.getPositionVector(), (double)f);
      vec3d3 = vec3d2.subtract(vec3d3);
      this.girl.renderYawOffset = living.renderYawOffset;
      return new Vec3d(vec3d3.x + vec3d.x * -0.5, vec3d3.y + 0.15F, vec3d3.z + vec3d.z * -0.5);
   }

   protected Vec3d adjustRenderOffset(T t, float f, Vec3d vec3d) {
      return vec3d;
   }

   Vec3d computeRenderOffset(T t, float f, double d, double d2, double d3) {
      Vec3d vec3d = new Vec3d(d, d2, d3);
      if (((GirlEntity)t).world instanceof DummyWorldClient) {
         return vec3d;
      }

      if (((GirlEntity)t).shouldRenderNameTag()
         && (!(t instanceof PlayerGirlEntity) || GirlGeoRenderer.mc.gameSettings.thirdPersonView != 0)) {
         this.renderNameTag(d, d2, d3);
      }

      EntityPlayer entityPlayer = ((GirlEntity)t).getMasterPlayer();
      if (entityPlayer != null
         && entityPlayer.isRiding()
         && entityPlayer.getRidingEntity() instanceof EntityHorse
         && ((EntityHorse)entityPlayer.getRidingEntity()).isHorseSaddled()) {
         return this.computeHorsebackOffset(entityPlayer, f);
      }

      // BUGFIX (walking freeze): the original returns EARLY when the girl is not in
      // target-position mode; the yaw-sync below belongs INSIDE this branch. A ZKM
      // cleanup pass collapsed the early return, which forced every girl's yaw to a
      // stale SYNCED_YAW each frame — girls kept walking but always faced one
      // direction. Structure restored to match the original bytecode exactly
      // (shouldBeAtTargetPos()==false must skip this entire block).
      if (((GirlEntity)t).shouldBeAtTargetPos()) {
         boolean ownedByLocalPlayer = t instanceof PlayerGirlEntity && ((PlayerGirlEntity)t).isOwnedByLocalPlayer();
         if (!ownedByLocalPlayer || GirlGeoRenderer.mc.gameSettings.thirdPersonView == 0) {
            Vec3d vec3d2 = MathUtil.lerp(
               new Vec3d(GirlGeoRenderer.mc.player.lastTickPosX, GirlGeoRenderer.mc.player.lastTickPosY, GirlGeoRenderer.mc.player.lastTickPosZ),
               GirlGeoRenderer.mc.player.getPositionVector(),
               (double)f);
            vec3d = ((GirlEntity)t).getTargetPosition().subtract(vec3d2);
         }

         float f2 = ((GirlEntity)t).getSyncedYaw().floatValue();
         ((GirlEntity)t).rotationYaw = f2;
         ((GirlEntity)t).prevRenderYawOffset = f2;
         ((GirlEntity)t).renderYawOffset = f2;
         ((GirlEntity)t).prevRotationYawHead = f2;
         ((GirlEntity)t).rotationYawHead = f2;
      }

      return vec3d;
   }

   protected void onRenderStart(T t) {
   }

   // Forge's Render#doRender entry point: run the mod's render pipeline (which sets
   // this.girl) instead of GeckoLib's default path.
   @Override
   public void doRender(T t, double d, double d2, double d3, float f, float f2) {
      this.renderGirl(t, d, d2, d3, f, f2);
   }

   // GeckoLib entry points: route the generic IGeoRenderer pipeline into this
   // renderer's own pipeline (renderGirl calls renderGeoModel/captureModelMatrix/
   // applyGirlRotations directly; these keep GeckoLib-internal callers consistent).
   @Override
   public void render(GeoModel geoModel, T t, float f, float f2, float f3, float f4, float f5) {
      this.renderGeoModel(geoModel, t, f, f2, f3, f4, f5);
   }

   @Override
   public void renderEarly(T t, float f, float f2, float f3, float f4, float f5) {
      this.captureModelMatrix(t, f, f2, f3, f4, f5);
   }

   @Override
   protected void applyRotations(T t, float f, float f2, float f3) {
      this.applyGirlRotations(t, f, f2, f3);
   }

   public void renderGirl(T t, double d, double d2, double d3, float f, float f2) {
      this.girl = t;
      Vec3d vec3d = this.computeRenderOffset(t, f2, d, d2, d3);
      vec3d = this.adjustRenderOffset(t, f2, vec3d);
      d = vec3d.x;
      d2 = vec3d.y;
      d3 = vec3d.z;
      this.onRenderStart(t);
      if (((EntityLiving)t).getLeashed()) {
         this.drawLeash((GirlEntity)t, d, d2 + this.leashYOffset, d3, f2);
      }

      GlStateManager.pushMatrix();
      GlStateManager.translate(d, d2, d3);
      GL11.glDisable(2896);
      GlStateManager.color(1.0f, 1.0f, 1.0f, 0.5f);
      GlStateManager.enableNormalize();
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
      boolean flag = ((Entity)t).getRidingEntity() != null && ((Entity)t).getRidingEntity().shouldRiderSit();
      EntityModelData entityModelData = new EntityModelData();
      entityModelData.isSitting = flag;
      entityModelData.isChild = ((EntityLivingBase)t).isChild();
      float f11 = Interpolations.lerpYaw(((GirlEntity)t).prevRenderYawOffset, ((GirlEntity)t).renderYawOffset, f2);
      float f12 = Interpolations.lerpYaw(((GirlEntity)t).prevRotationYawHead, ((GirlEntity)t).rotationYawHead, f2);
      float f9 = f12 - f11;
      if (flag && ((Entity)t).getRidingEntity() instanceof EntityLivingBase) {
         EntityLivingBase entityLivingBase = (EntityLivingBase)((Entity)t).getRidingEntity();
         f11 = Interpolations.lerpYaw(entityLivingBase.prevRenderYawOffset, entityLivingBase.renderYawOffset, f2);
         f9 = f12 - f11;
         float f10 = MathHelper.wrapDegrees(f9);
         if (f10 < -85.0f) {
            f10 = -85.0f;
         }

         if (f10 >= 85.0f) {
            f10 = 85.0f;
         }

         f11 = f12 - f10;
         if (f10 * f10 > 2500.0f) {
            f11 += f10 * 0.2f;
         }

         f9 = f12 - f11;
      }

      float f8 = Interpolations.lerp(((GirlEntity)t).prevRotationPitch, ((GirlEntity)t).rotationPitch, f2);
      float f10 = this.handleRotationFloat(t, f2);
      this.applyGirlRotations(t, f10, f11, f2);
      float f7 = 0.0f;
      float f6 = 0.0f;
      if (!flag && ((EntityLivingBase)t).isEntityAlive()) {
         f7 = Interpolations.lerp(((GirlEntity)t).prevLimbSwingAmount, ((GirlEntity)t).limbSwingAmount, f2);
         f6 = ((GirlEntity)t).limbSwing - ((GirlEntity)t).limbSwingAmount * (1.0f - f2);
         if (((EntityLivingBase)t).isChild()) {
            f6 *= 3.0f;
         }

         if (f7 > 1.0f) {
            f7 = 1.0f;
         }
      }

      entityModelData.headPitch = -f8;
      entityModelData.netHeadYaw = -f9;
      boolean bl = !(f7 > -0.15f && f7 < 0.15f);
      AnimationEvent<T> animationEvent4 = new AnimationEvent<>(t, f6, f7, f2, bl, Collections.singletonList(entityModelData));
      GeoModelProvider geoModelProvider = super.getGeoModelProvider();
       ResourceLocation resourceLocation = geoModelProvider.getModelLocation(t);
       GeoModel geoModel = geoModelProvider.getModel(resourceLocation);
        if (geoModelProvider instanceof IAnimatableModel) {
            ((IAnimatableModel)((Object)geoModelProvider)).setLivingAnimations(t, ((Entity)t).getUniqueID().hashCode(), animationEvent4);
        }

       GlStateManager.pushMatrix();
       GlStateManager.translate(0.0f, 0.01f, 0.0f);
       Minecraft.getMinecraft().renderEngine.bindTexture(this.getEntityTexture(t));
       software.bernie.geckolib3.core.util.Color color = this.getRenderColor(t, f2);
       boolean flag3 = this.setDoRenderBrightness(t, f2);
        this.renderGeoModel(geoModel, t, f2, (float)color.getRed() / 255.0f, (float)color.getBlue() / 255.0f, (float)color.getGreen() / 255.0f, (float)color.getAlpha() / 255.0f);
        if (flag3) {
            RenderHurtColor.unset();
        }

       for (GeoLayerRenderer geoLayerRenderer : this.layerRenderers) {
           geoLayerRenderer.render(t, f6, f7, f2, f6, f9, f8, color);
       }
       GL11.glEnable((int)2896);
       GlStateManager.disableBlend();
       GlStateManager.disableNormalize();
       GlStateManager.popMatrix();
       GlStateManager.popMatrix();
       this.updateAttachmentPoints(t);
       CustomModelEntityRenderer.renderAttachedCustomModels(t, f2);
       FloatVec3 floatVec3 = this.getOverlayLineColor(t);
        if (floatVec3 != null) {
            this.renderOverlayLines((GirlEntity)t, f2, floatVec3);
        }

   }

   void updateAttachmentPoints(T t) {
      List<String> list2 = new ArrayList<>(GirlGeoModel.CAMERA_BONES);
      list2.addAll(t.requestedBones);

      for (String var4 : list2) {
         boolean flag = !t.isRegistered();
         MatrixStack matrixStack = t.getBoneMatrix(var4, flag);
         Matrix4f matrix4f = matrixStack.getModelMatrix();
         Vec3d vec3d = new Vec3d((double)(-matrix4f.m03), (double)matrix4f.m13, (double)(-matrix4f.m23));
         t.setBonePosition(var4, vec3d);
      }
   }

   @Nullable
   protected FloatVec3 getOverlayLineColor(T t) {
      return null;
   }

   public Entity getAnchorEntity(GirlEntity girl) {
      return girl;
   }

   void renderOverlayLines(GirlEntity girl, float f, FloatVec3 floatVec3) {
      EntityPlayerSP playerSp = mc.player;
      floatVec3 = new FloatVec3(floatVec3.x / 255.0F, floatVec3.y / 255.0F, floatVec3.z / 255.0F);
      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferBuilder = tessellator.getBuffer();
      GlStateManager.pushMatrix();
      GlStateManager.translate(0.0, 0.01, 0.0);
      Entity entity = this.getAnchorEntity(girl);
      Vec3d vec3d2 = girl.shouldBeAtTargetPos()
         ? girl.getTargetPosition()
         : MathUtil.lerp(new Vec3d(entity.lastTickPosX, entity.lastTickPosY, entity.lastTickPosZ), entity.getPositionVector(), (double)f);
      Vec3d vec3d3 = MathUtil.lerp(new Vec3d(playerSp.lastTickPosX, playerSp.lastTickPosY, playerSp.lastTickPosZ), playerSp.getPositionVector(), (double)f);
      Vec3d vec3d4 = vec3d2.subtract(vec3d3);
      GlStateManager.translate(vec3d4.x, vec3d4.y, vec3d4.z);
      mc.getTextureManager().bindTexture(LINE_TEXTURE);
      float f3 = getOverlayLineWidth(girl, f, 1.0F, 5.0F);
      this.drawOverlayLines(tessellator, bufferBuilder, girl, floatVec3, f3);
      GlStateManager.popMatrix();
   }

   protected static float getOverlayLineWidth(GirlEntity girl, float f, float f6, float f7) {
      EntityPlayerSP playerSp = mc.player;
      Entity entity = ((GirlGeoRenderer)mc.getRenderManager().getEntityRenderObject(girl)).getAnchorEntity(girl);
      Vec3d vec3d2 = girl.shouldBeAtTargetPos()
         ? girl.getTargetPosition()
         : MathUtil.lerp(new Vec3d(entity.lastTickPosX, entity.lastTickPosY, entity.lastTickPosZ), entity.getPositionVector(), (double)f);
      Vec3d vec3d3 = MathUtil.lerp(new Vec3d(playerSp.lastTickPosX, playerSp.lastTickPosY, playerSp.lastTickPosZ), playerSp.getPositionVector(), (double)f);
      Vec3d vec3d4 = ActiveRenderInfo.getCameraPosition().add(vec3d3);
      float f8 = (float)vec3d4.distanceTo(vec3d2);
      float f9 = Math.abs(f8) / 5.0F;
      return MathUtil.lerp(f7, f6, MiscUtil.clamp(f9, 0.0F, 1.0F));
   }

   protected void drawOverlayLines(Tessellator tessellator, BufferBuilder bufferBuilder, GirlEntity girl, FloatVec3 floatVec3, float f) {
   }

   protected static void drawLineBetweenBones(
      BufferBuilder var0, Tessellator var1, GirlEntity var2, String var3, String var4, float var5, float var6, float var7, float var8
   ) {
      var0.begin(1, DefaultVertexFormats.POSITION_TEX_COLOR);
      GlStateManager.glLineWidth(var8);
      Vec3d var9 = var2.getBonePosition(var3);
      Vec3d var10 = var2.getBonePosition(var4);
      var0.pos(var9.x, var9.y, var9.z).tex(0.0, 0.0).color(var5, var6, var7, 1.0F).endVertex();
      var0.pos(var10.x, var10.y, var10.z).tex(0.0, 0.0).color(var5, var6, var7, 1.0F).endVertex();
      var1.draw();
   }

   protected static void drawBraStrings(Tessellator tessellator, BufferBuilder bufferBuilder, GirlEntity girl, FloatVec3 floatVec3, float f) {
      drawLineBetweenBones(bufferBuilder, tessellator, girl, "braStringMidStartR", "braStringMidMid1R", floatVec3.x, floatVec3.y, floatVec3.z, f);
      drawLineBetweenBones(bufferBuilder, tessellator, girl, "braStringMidMid1R", "braStringMidMid2R", floatVec3.x, floatVec3.y, floatVec3.z, f);
      drawLineBetweenBones(bufferBuilder, tessellator, girl, "braStringMidMid2R", "braStringMidMid3R", floatVec3.x, floatVec3.y, floatVec3.z, f);
      drawLineBetweenBones(bufferBuilder, tessellator, girl, "braStringMidMid3R", "braStringMidEndR", floatVec3.x, floatVec3.y, floatVec3.z, f);
      drawLineBetweenBones(bufferBuilder, tessellator, girl, "braStringMidEndR", "braStringBackR", floatVec3.x, floatVec3.y, floatVec3.z, f);
      drawLineBetweenBones(bufferBuilder, tessellator, girl, "braStringBackR", "braStringRightEndR", floatVec3.x, floatVec3.y, floatVec3.z, f);
      drawLineBetweenBones(bufferBuilder, tessellator, girl, "braStringRightEndR", "braStringRightStartR", floatVec3.x, floatVec3.y, floatVec3.z, f);
      drawLineBetweenBones(bufferBuilder, tessellator, girl, "braStringRightR", "braStringRightL", floatVec3.x, floatVec3.y, floatVec3.z, f);
      drawLineBetweenBones(bufferBuilder, tessellator, girl, "braStringMidStartL", "braStringMidMid1L", floatVec3.x, floatVec3.y, floatVec3.z, f);
      drawLineBetweenBones(bufferBuilder, tessellator, girl, "braStringMidMid1L", "braStringMidMid2L", floatVec3.x, floatVec3.y, floatVec3.z, f);
      drawLineBetweenBones(bufferBuilder, tessellator, girl, "braStringMidMid2L", "braStringMidMid3L", floatVec3.x, floatVec3.y, floatVec3.z, f);
      drawLineBetweenBones(bufferBuilder, tessellator, girl, "braStringMidMid3L", "braStringMidEndL", floatVec3.x, floatVec3.y, floatVec3.z, f);
      drawLineBetweenBones(bufferBuilder, tessellator, girl, "braStringMidEndL", "braStringBackL", floatVec3.x, floatVec3.y, floatVec3.z, f);
      drawLineBetweenBones(bufferBuilder, tessellator, girl, "braStringBackL", "braStringLeftEndL", floatVec3.x, floatVec3.y, floatVec3.z, f);
      drawLineBetweenBones(bufferBuilder, tessellator, girl, "braStringLeftEndL", "braStringLeftStartL", floatVec3.x, floatVec3.y, floatVec3.z, f);
   }

   protected void applyGirlRotations(T t, float f, float f6, float f7) {
      super.applyRotations((T)t, f, f6, f7);
      if (!(t instanceof PlayerGirlEntity)) {
         return;
      }

      UUID uuid = ((PlayerGirlEntity)t).getOwnerUuid();

      if (uuid == null) {
         return;
      }

      EntityPlayer player = t.world.getPlayerEntityByUUID(uuid);

      if (player == null) {
         return;
      }

      if (!player.isElytraFlying()) {
         return;
      }

      float f8 = (float)player.getTicksElytraFlying() + f7;
      float f9 = MathHelper.clamp(f8 * f8 / 100.0F, 0.0F, 1.0F);
      GlStateManager.rotate(f9 * (-90.0F - player.rotationPitch), 1.0F, 0.0F, 0.0F);
      Vec3d vec3d = player.getLook(f7);
      double d = player.motionX * player.motionX + player.motionZ * player.motionZ;
      double d5 = vec3d.x * vec3d.x + vec3d.z * vec3d.z;

      if (!(d > 0.0) || !(d5 > 0.0)) {
         return;
      }

      double d6 = (player.motionX * vec3d.x + player.motionZ * vec3d.z) / (Math.sqrt(d) * Math.sqrt(d5));
      double d7 = player.motionX * vec3d.z - player.motionZ * vec3d.x;
      GlStateManager.rotate((float)(Math.signum(d7) * Math.acos(d6)) * 180.0F / (float) Math.PI, 0.0F, 1.0F, 0.0F);
   }

   protected void handleBone(BufferBuilder bufferBuilder, String string, GeoBone bone) {
   }

   protected void drawLeash(GirlEntity girl, double d, double d20, double d21, float f) {
      Entity entity = girl.getLeashHolder();
      d20 -= (1.6 - (double)girl.height) * 0.5;
      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferBuilder = tessellator.getBuffer();
      double d22 = (double)MathUtil.lerp(entity.prevRotationYaw, entity.rotationYaw, f * 0.5F) * (float) (Math.PI / 180.0);
      double d23 = (double)MathUtil.lerp(entity.prevRotationPitch, entity.rotationPitch, f * 0.5F) * (float) (Math.PI / 180.0);
      double d24 = Math.cos(d22);
      double d25 = Math.sin(d22);
      double d26 = Math.sin(d23);
      if (entity instanceof EntityHanging) {
         d24 = 0.0;
         d25 = 0.0;
         d26 = -1.0;
      }

      double d27 = Math.cos(d23);
      double d28 = MathUtil.lerp(entity.prevPosX, entity.posX, (double)f) - d24 * 0.7 - d25 * 0.5 * d27;
      double d29 = MathUtil.lerp(entity.prevPosY + (double)entity.getEyeHeight() * 0.7, entity.posY + (double)entity.getEyeHeight() * 0.7, (double)f)
         - d26 * 0.5
         - 0.25;
      double d30 = MathUtil.lerp(entity.prevPosZ, entity.posZ, (double)f) - d25 * 0.7 + d24 * 0.5 * d27;
      double d31 = (double)MathUtil.lerp(girl.prevRenderYawOffset, girl.renderYawOffset, f) * (float) (Math.PI / 180.0) + (Math.PI / 2);
      d24 = Math.cos(d31) * (double)girl.width * 0.4;
      d25 = Math.sin(d31) * (double)girl.width * 0.4;
      double d32 = MathUtil.lerp(girl.prevPosX, girl.posX, (double)f) + d24;
      double d33 = MathUtil.lerp(girl.prevPosY, girl.posY, (double)f);
      double d34 = MathUtil.lerp(girl.prevPosZ, girl.posZ, (double)f) + d25;
      d += d24;
      d21 += d25;
      double d35 = (double)((float)(d28 - d32));
      double d36 = (double)((float)(d29 - d33));
      double d37 = (double)((float)(d30 - d34));
      GlStateManager.disableTexture2D();
      GlStateManager.disableLighting();
      GlStateManager.disableCull();
      bufferBuilder.begin(5, DefaultVertexFormats.POSITION_COLOR);

      for (int i = 0; i <= 24; i++) {
         float f10 = 0.5F;
         float f11 = 0.4F;
         float f12 = 0.3F;
         if (i % 2 == 0) {
            f10 *= 0.7F;
            f11 *= 0.7F;
            f12 *= 0.7F;
         }

         float f13 = (float)i / 24.0F;
         bufferBuilder.pos(
               d + d35 * (double)f13 + 0.0,
               d20 + d36 * (double)(f13 * f13 + f13) * 0.5 + (double)((24.0F - (float)i) / 18.0F + 0.125F),
               d21 + d37 * (double)f13
            )
            .color(f10, f11, f12, 1.0F)
            .endVertex();
         bufferBuilder.pos(
               d + d35 * (double)f13 + 0.025,
               d20 + d36 * (double)(f13 * f13 + f13) * 0.5 + (double)((24.0F - (float)i) / 18.0F + 0.125F) + 0.025,
               d21 + d37 * (double)f13
            )
            .color(f10, f11, f12, 1.0F)
            .endVertex();
      }

      tessellator.draw();
      bufferBuilder.begin(5, DefaultVertexFormats.POSITION_COLOR);

      for (int i3 = 0; i3 <= 24; i3++) {
         float f14 = 0.5F;
         float f15 = 0.4F;
         float f16 = 0.3F;
         if (i3 % 2 == 0) {
            f14 *= 0.7F;
            f15 *= 0.7F;
            f16 *= 0.7F;
         }

         float f17 = (float)i3 / 24.0F;
         bufferBuilder.pos(
               d + d35 * (double)f17 + 0.0,
               d20 + d36 * (double)(f17 * f17 + f17) * 0.5 + (double)((24.0F - (float)i3) / 18.0F + 0.125F) + 0.025,
               d21 + d37 * (double)f17
            )
            .color(f14, f15, f16, 1.0F)
            .endVertex();
         bufferBuilder.pos(
               d + d35 * (double)f17 + 0.025,
               d20 + d36 * (double)(f17 * f17 + f17) * 0.5 + (double)((24.0F - (float)i3) / 18.0F + 0.125F),
               d21 + d37 * (double)f17 + 0.025
            )
            .color(f14, f15, f16, 1.0F)
            .endVertex();
      }

      tessellator.draw();
      GlStateManager.enableLighting();
      GlStateManager.enableTexture2D();
      GlStateManager.enableCull();
   }

   @Override
   public void renderRecursively(BufferBuilder bufferBuilder, GeoBone geoBone, float f, float f2, float f3, float f4) {
      if (((GirlEntity)this.girl).world instanceof DummyWorldClient) {
         return;
      }

      String string = geoBone.getName();
      if (string.equals("weapon")) {
         if (this.girl instanceof NpcGirlEntity) {
            this.renderHeldItem(bufferBuilder, geoBone);
         }

      }
      if (string.equals("itemRenderer")) {
         if (((GirlEntity)this.girl).getCurrentAction() == SexAction.PAYMENT) {
            this.renderActionItems(bufferBuilder, geoBone);
         }

      }
      if (string.equals("ballL") || string.equals("ballR") || string.equals("cock")) {
         f4 = 1.0f;
      }
      currentBufferBuilder = bufferBuilder;
      this.handleBone(bufferBuilder, string, geoBone);
      MATRIX_STACK.push();
      MATRIX_STACK.translate(geoBone);
      MATRIX_STACK.moveToPivot(geoBone);
      MATRIX_STACK.rotate(geoBone);
      MATRIX_STACK.scale(geoBone);
      MATRIX_STACK.moveBackFromPivot(geoBone);
      if ("Head2".equals(string) && !this.shouldRenderHead2()) {
         MATRIX_STACK.pop();
         return;
      }
      if (!this.shouldRenderBone(string)) {
         MATRIX_STACK.pop();
         return;
      }

       if (!geoBone.isHidden) {
           Vector4f vector4f = this.getBoneTint(string, f, f2, f3);
           f = vector4f.x;
           f2 = vector4f.y;
           f3 = vector4f.z;
           double d = vector4f.w;
           if (!this.hiddenBones.contains(string)) {
               for (Object object : geoBone.childCubes) {
                   MATRIX_STACK.push();
                   this.currentBone = geoBone;
                   this.renderCube(bufferBuilder, (GeoCube)object, f, f2, f3, f4, d);
                   MATRIX_STACK.pop();
               }
           }
           for (Object object : geoBone.childBones) {
                if (d == 0.0) {
                    this.renderRecursively(bufferBuilder, (GeoBone)object, f, f2, f3, f4);
                    continue;
                }

               this.renderBoneRecursively(bufferBuilder, (GeoBone)object, f, f2, f3, f4, d);
           }
       }
       try {
           MATRIX_STACK.pop();
       }
       catch (IllegalStateException illegalStateException) {
           // BUG (suspected): IllegalStateException swallowed by ZKM; hides MATRIX_STACK
           // push/pop imbalance instead of letting it surface during rendering.
       }
   }

   protected Vector4f getDefaultBoneTint(float f, float f4, float f5) {
      return new Vector4f(f, f4, f5, 0.0F);
   }

   boolean shouldRenderBone(String string) {
      if (!string.startsWith("armor")) {
         return true;
      }

      return this.girl instanceof NpcGirlEntity;
   }

   protected Vector4f getBoneTint(String string, float f, float f8, float f9) {
      if (!string.startsWith("armor")) {
         return this.getDefaultBoneTint(f, f8, f9);
      }

      if (!(this.girl instanceof NpcGirlEntity)) {
         return this.getDefaultBoneTint(f, f8, f9);
      }

      if (this.girl.syncedData.get(GirlEntity.CURRENT_MODEL) == 0) {
         return this.getDefaultBoneTint(f, f8, f9);
      }

      GeoModelProvider geoModelProvider = this.getGeoModelProvider();

      if (!(geoModelProvider instanceof GirlGeoModel)) {
         return this.getDefaultBoneTint(f, f8, f9);
      }

      GirlGeoModel girlGeoModel = (GirlGeoModel)geoModelProvider;
      ItemStack itemStack = girlGeoModel.getArmorForBone(this.girl, string);

      if (!(itemStack.getItem() instanceof ItemArmor)) {
         return this.getDefaultBoneTint(f, f8, f9);
      }

      ItemArmor itemArmor = (ItemArmor)itemStack.getItem();
      ArmorMaterial armorMaterial = itemArmor.getArmorMaterial();
      float f10 = 0.0F;
      switch (armorMaterial) {
         case GOLD:
            f10 = 1.0F;
            break;
         case CHAIN:
         case IRON:
            f10 = 2.0F;
            break;
         case LEATHER:
            f10 = 4.0F;
            int i = itemArmor.getColor(itemStack);
            float f11 = (float)(i >> 16 & 0xFF) / 255.0F;
            float f12 = (float)(i >> 8 & 0xFF) / 255.0F;
            float f13 = (float)(i & 0xFF) / 255.0F;
            f *= f11;
            f8 *= f12;
            f9 *= f13;
      }

      return new Vector4f(f, f8, f9, 72.0F * f10 / 4096.0F);
   }

   public void captureModelMatrix(T t, float f, float f6, float f7, float f8, float f9) {
      this.capturedModelMatrix = (Matrix4f)MATRIX_STACK.getModelMatrix().clone();
   }

   public void renderBoneRecursively(BufferBuilder bufferBuilder, GeoBone geoBone, float f, float f2, float f3, float f4, double d) {
      if (((GirlEntity)this.girl).world instanceof DummyWorldClient) {
         return;
      }

      String string = geoBone.getName();
      if (string.equals("weapon")) {
         this.renderHeldItem(bufferBuilder, geoBone);
      }

      if (string.equals("ballL") || string.equals("ballR") || string.equals("cock")) {
         f4 = 1.0f;
      }

      this.handleBone(bufferBuilder, geoBone.getName(), geoBone);
      MATRIX_STACK.push();
      MATRIX_STACK.translate(geoBone);
      MATRIX_STACK.moveToPivot(geoBone);
      MATRIX_STACK.rotate(geoBone);
      MATRIX_STACK.scale(geoBone);
      MATRIX_STACK.moveBackFromPivot(geoBone);
      if (!geoBone.isHidden) {
         if (!this.hiddenBones.contains(string)) {
            for (GeoCube object : geoBone.childCubes) {
               MATRIX_STACK.push();
               GlStateManager.pushMatrix();
               this.currentBone = geoBone;
               this.renderCube(bufferBuilder, object, f, f2, f3, f4, d);
               GlStateManager.popMatrix();
               MATRIX_STACK.pop();
            }
         }

         for (GeoBone geoBone2 : geoBone.childBones) {
            this.renderBoneRecursively(bufferBuilder, geoBone2, f, f2, f3, f4, d);
         }
      }

      MATRIX_STACK.pop();
   }

   protected boolean shouldRenderHead2() {
      if (!this.girl.isLocalPlayerPartner()) {
         return true;
      }

      if (mc.gameSettings.thirdPersonView != 0) {
         return true;
      }

      return false;
   }

   public void renderCube(BufferBuilder bufferBuilder, GeoCube geoCube, float f, float f2, float f3, float f4, double d) {
      MATRIX_STACK.moveToPivot(geoCube);
      MATRIX_STACK.rotate(geoCube);
      MATRIX_STACK.moveBackFromPivot(geoCube);
      for (GeoQuad geoQuad : geoCube.quads) {
         if (geoQuad == null) {
            continue;
         }

         Vector3f vector3f = new Vector3f((float)geoQuad.normal.getX(), (float)geoQuad.normal.getY(), (float)geoQuad.normal.getZ());
         MATRIX_STACK.getNormalMatrix().transform((Tuple3f)vector3f);
         if ((geoCube.size.y == 0.0f || geoCube.size.z == 0.0f) && vector3f.getX() < 0.0f) {
            vector3f.x *= -1.0f;
         }

         if ((geoCube.size.x == 0.0f || geoCube.size.z == 0.0f) && vector3f.getY() < 0.0f) {
            vector3f.y *= -1.0f;
         }

         if ((geoCube.size.x == 0.0f || geoCube.size.y == 0.0f) && vector3f.getZ() < 0.0f) {
            vector3f.z *= -1.0f;
         }

         Vec3d vec3d = JigglePhysicsHelper.getTintedColor(this, this.currentBone, new Vec3d(f, f2, f3), vector3f);
           for (GeoVertex geoVertex : geoQuad.vertices) {
               Vector4f vector4f = new Vector4f(geoVertex.position.getX(), geoVertex.position.getY(), geoVertex.position.getZ(), 1.0f);
               MATRIX_STACK.getModelMatrix().transform((Tuple4f)vector4f);
               bufferBuilder.pos(vector4f.getX(), vector4f.getY(), vector4f.getZ()).tex((double)geoVertex.textureU + d, geoVertex.textureV).color((float)vec3d.x, (float)vec3d.y, (float)vec3d.z, f4).normal(vector3f.getX(), vector3f.getY(), vector3f.getZ()).endVertex();
           }
       }
   }

   protected ItemStack getActionDisplayItem() {
      String string = this.girl.syncedData.get(GirlEntity.QUEUED_ACTION);
      switch (string) {
         case "doggy":
            return new ItemStack(Items.DIAMOND, 2);
         case "blowjob":
            return new ItemStack(Items.EMERALD, 3);
         case "strip":
            return new ItemStack(Items.GOLD_INGOT, 1);
         case "boobjob":
            return new ItemStack(Items.ENDER_PEARL, 2);
         case "touch_boobs":
            return new ItemStack(Items.FISH, 2, 1);
         case "sex":
            return new ItemStack(Items.FISH, 3, 0);
         default:
            return null;
      }

   }

   protected void renderActionItems(BufferBuilder bufferBuilder, GeoBone geoBone) {
      ItemStack itemStack = this.getActionDisplayItem();
      if (itemStack == null) {
         return;
      }

      ItemRenderer itemRenderer = Minecraft.getMinecraft().getItemRenderer();
      for (int i = 0; i < itemStack.getCount(); i++) {
         GlStateManager.pushMatrix();
         Tessellator.getInstance().draw();
         MatrixUtil.applyBoneTransform(MATRIX_STACK, geoBone);
         GL11.glEnable((int)2896);
         GL11.glRotated((double)geoBone.getRotationX() + 2.5, 0.0, 0.0, 1.0);
         GL11.glRotated((double)geoBone.getRotationY(), 0.0, 1.0, 0.0);
         GL11.glRotated((double)geoBone.getRotationZ(), 1.0, 0.0, 0.0);
         switch (i) {
            case 1:
               GL11.glRotated(-15.0, 0.0, 0.0, 1.0);
               GlStateManager.translate(0.0, 0.0, -0.025);
               break;
            case 2:
               GL11.glRotated(15.0, 0.0, 0.0, 1.0);
               GlStateManager.translate(0.0, 0.0, 0.025);
               break;
         }

         GlStateManager.scale(this.girl.baseScale, this.girl.baseScale, this.girl.baseScale);
         itemRenderer.renderItem(this.girl, new ItemStack(itemStack.getItem(), 1), ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND);
         this.bindTexture(Objects.requireNonNull(this.getEntityTexture(this.girl)));
         bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
         GL11.glDisable((int)2896);
         GlStateManager.popMatrix();
      }
   }

   protected ItemStack resolveHeldItem(@Nullable ItemStack itemStack) {
      return itemStack;
   }

   protected void renderHeldItem(BufferBuilder bufferBuilder, GeoBone geoBone) {
      if (this.girl == null) {
         return;
      }

      if (!(this.girl instanceof NpcGirlEntity)) {
         return;
      }

      EntityDataManager entityDataManager = ((Entity)this.girl).getDataManager();
      NpcGirlEntity npcGirlEntity = (NpcGirlEntity)this.girl;
      int n = entityDataManager.get(NpcGirlEntity.ATTACK_STATE);
      if (npcGirlEntity.getCurrentAction() != SexAction.BOW) {
         this.bowDrawProgress = 0.0f;
      }

      ItemStack itemStack = null;
      if (n == 1) {
         itemStack = entityDataManager.get(NpcGirlEntity.MAIN_HAND_ITEM);
      } else if (n == 2) {
         itemStack = entityDataManager.get(NpcGirlEntity.OFF_HAND_ITEM);
      }

      itemStack = this.resolveHeldItem(itemStack);
      if (itemStack == null) {
         return;
      }

      if (itemStack.getItem().equals(Items.BOW) && npcGirlEntity.getCurrentAction() == SexAction.BOW) {
         this.bowDrawProgress += 0.015f;
         npcGirlEntity.setActiveItemStackUseCount(Math.round(-this.bowDrawProgress * 20.0f + (float)itemStack.getMaxItemUseDuration()));
         npcGirlEntity.setActiveItemStackDirect(itemStack);
      }

      GlStateManager.pushMatrix();
      Tessellator.getInstance().draw();
      MatrixUtil.applyBoneTransform(MATRIX_STACK, geoBone);
      GL11.glEnable(2896);
      if (itemStack.getItem() instanceof ItemBow) {
         GL11.glRotatef((float)npcGirlEntity.bowItemRotationX, (float)1.0f, (float)0.0f, (float)0.0f);
      } else if (npcGirlEntity.getCurrentAction() == SexAction.ATTACK && npcGirlEntity.attackTransformVariant == 0) {
         GlStateManager.translate(npcGirlEntity.attackItemOffset.x, npcGirlEntity.attackItemOffset.y, npcGirlEntity.attackItemOffset.z);
         GL11.glRotatef((float)npcGirlEntity.attackItemRotationX, (float)1.0f, (float)0.0f, (float)0.0f);
      } else {
         GL11.glRotatef((float)npcGirlEntity.heldItemRotationX, (float)1.0f, (float)0.0f, (float)0.0f);
      }

      Minecraft.getMinecraft().getItemRenderer().renderItem((EntityLivingBase)this.girl, itemStack, ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND);
      this.bindTexture(Objects.requireNonNull(this.getEntityTexture(this.girl)));
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
      GL11.glDisable(2896);
      GlStateManager.popMatrix();
   }

   RayTraceResult rayTraceBlocks(Vec3d vec31, Vec3d vec32, World world) {
      if (Double.isNaN(vec31.x) || Double.isNaN(vec31.y) || Double.isNaN(vec31.z)) {
         return null;
      } else if (Double.isNaN(vec32.x) || Double.isNaN(vec32.y) || Double.isNaN(vec32.z)) {
         return null;
      } else {
         int i = MathHelper.floor(vec32.x);
         int j = MathHelper.floor(vec32.y);
         int k = MathHelper.floor(vec32.z);
         int l = MathHelper.floor(vec31.x);
         int i1 = MathHelper.floor(vec31.y);
         int j1 = MathHelper.floor(vec31.z);
         BlockPos blockpos = new BlockPos(l, i1, j1);
         IBlockState iblockstate = world.getBlockState(blockpos);
         if (iblockstate.getCollisionBoundingBox(world, blockpos) != Block.NULL_AABB && iblockstate.getBlock().getRenderLayer() == BlockRenderLayer.SOLID) {
            return iblockstate.collisionRayTrace(world, blockpos, vec31, vec32);
         } else {
            int k1 = 200;

            while (k1-- >= 0) {
               if (Double.isNaN(vec31.x) || Double.isNaN(vec31.y) || Double.isNaN(vec31.z)) {
                  return null;
               }

               if (l == i && i1 == j && j1 == k) {
                  return null;
               }

               boolean flag = true;
               boolean flag1 = true;
               boolean flag2 = true;
               double d0 = 999.0;
               double d1 = 999.0;
               double d2 = 999.0;
               if (i > l) {
                  d0 = (double)l + 1.0;
               } else if (i < l) {
                  d0 = (double)l + 0.0;
               } else {
                  flag = false;
               }

               if (j > i1) {
                  d1 = (double)i1 + 1.0;
               } else if (j < i1) {
                  d1 = (double)i1 + 0.0;
               } else {
                  flag1 = false;
               }

               if (k > j1) {
                  d2 = (double)j1 + 1.0;
               } else if (k < j1) {
                  d2 = (double)j1 + 0.0;
               } else {
                  flag2 = false;
               }

               double d3 = 999.0;
               double d4 = 999.0;
               double d5 = 999.0;
               double d6 = vec32.x - vec31.x;
               double d7 = vec32.y - vec31.y;
               double d8 = vec32.z - vec31.z;
               if (flag) {
                  d3 = (d0 - vec31.x) / d6;
               }

               if (flag1) {
                  d4 = (d1 - vec31.y) / d7;
               }

               if (flag2) {
                  d5 = (d2 - vec31.z) / d8;
               }

               if (d3 == -0.0) {
                  d3 = -1.0E-4;
               }

               if (d4 == -0.0) {
                  d4 = -1.0E-4;
               }

               if (d5 == -0.0) {
                  d5 = -1.0E-4;
               }

               EnumFacing enumfacing;
               if (d3 < d4 && d3 < d5) {
                  enumfacing = i > l ? EnumFacing.WEST : EnumFacing.EAST;
                  vec31 = new Vec3d(d0, vec31.y + d7 * d3, vec31.z + d8 * d3);
               } else if (d4 < d5) {
                  enumfacing = j > i1 ? EnumFacing.DOWN : EnumFacing.UP;
                  vec31 = new Vec3d(vec31.x + d6 * d4, d1, vec31.z + d8 * d4);
               } else {
                  enumfacing = k > j1 ? EnumFacing.NORTH : EnumFacing.SOUTH;
                  vec31 = new Vec3d(vec31.x + d6 * d5, vec31.y + d7 * d5, d2);
               }

               l = MathHelper.floor(vec31.x) - (enumfacing == EnumFacing.EAST ? 1 : 0);
               i1 = MathHelper.floor(vec31.y) - (enumfacing == EnumFacing.UP ? 1 : 0);
               j1 = MathHelper.floor(vec31.z) - (enumfacing == EnumFacing.SOUTH ? 1 : 0);
               blockpos = new BlockPos(l, i1, j1);
               IBlockState iblockstate1 = world.getBlockState(blockpos);
               if (iblockstate1.getMaterial() == Material.PORTAL || iblockstate1.getCollisionBoundingBox(world, blockpos) != Block.NULL_AABB) {
                  if (iblockstate1.getBlock().getRenderLayer() == BlockRenderLayer.SOLID) {
                     return iblockstate1.collisionRayTrace(world, blockpos, vec31, vec32);
                  }
               }
            }

            return null;
         }
      }
   }

}
