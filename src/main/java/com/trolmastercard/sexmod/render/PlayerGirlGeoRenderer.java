package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.util.MatrixUtil;
import java.util.Objects;
import javax.vecmath.Vector4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import org.lwjgl.opengl.GL11;
import software.bernie.geckolib3.core.util.Color;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.geo.render.built.GeoCube;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.IGeoRenderer;

public class PlayerGirlGeoRenderer extends GirlGeoRenderer {
   public static boolean pendingForceRender = false;
   ItemStack mainhandStack = ItemStack.EMPTY;
   ItemStack offhandStack = ItemStack.EMPTY;
   boolean sneaking = false;
   boolean usingItem = false;
   protected PlayerGirlEntity playerGirl;
   protected float partialTicks;
   float bowDrawProgress = 0.0F;

   public PlayerGirlGeoRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel) {
      super(renderManager, animatedGeoModel, 0.0);
   }

   @Override
   public void doRenderShadowAndFire(Entity entity, double d, double d4, double d5, float f, float f3) {
   }

   boolean shouldRenderGirl(GirlEntity girl) {
      if (girl.isRegistered()) {
         return true;
      }

      boolean flag = pendingForceRender;
      pendingForceRender = false;
      return flag;
   }

   @Override
   public void renderGirl(GirlEntity girl, double d, double d4, double d5, float f, float f3) {
      if (!this.shouldRenderGirl(girl)) {
         return;
      }

      PlayerGirlEntity playerGirlEntity = (PlayerGirlEntity)girl;

      if (playerGirlEntity.getOwnerUuid() == null) {
         return;
      }

      EntityPlayer player2 = Minecraft.getMinecraft().player.world.getPlayerEntityByUUID(playerGirlEntity.getOwnerUuid());

      if (player2 == null) {
         return;
      }

      this.mainhandStack = player2.getHeldItemMainhand();
      this.offhandStack = player2.getHeldItemOffhand();
      this.usingItem = playerGirlEntity.playerUsingItem;
      this.sneaking = playerGirlEntity.playerSneaking;
      this.playerGirl = (PlayerGirlEntity)girl;
      this.partialTicks = f3;
      playerGirlEntity.syncArmorFromPlayer(player2);
      if (this.shouldRenderNameTag(player2, girl)) {
         this.renderLivingLabel(girl, player2.getName(), d, d4 + (double)playerGirlEntity.getNameplateOffset(), d5, 300);
      }

      super.renderGirl(girl, d, d4, d5, f, f3);
   }

   @Override
   public Entity getAnchorEntity(GirlEntity girl) {
      if (!(girl instanceof PlayerGirlEntity)) {
         return girl;
      }

      PlayerGirlEntity playerGirlEntity = (PlayerGirlEntity)girl;
      EntityPlayer player = playerGirlEntity.getOwnerPlayer();

      return (Entity)(player == null ? girl : player);

   }

   boolean shouldRenderNameTag(EntityPlayer player2, GirlEntity girl) {
      if (player2.getPersistentID().equals(Minecraft.getMinecraft().player.getPersistentID())) {
         return false;
      }

      SexAction sexAction = girl.getCurrentAction();

      if (sexAction == null) {
         return true;
      }

      if (!sexAction.hideNameTag) {
         return true;
      }

      return false;
   }

   protected void adjustBone(String string, GeoBone bone) {
   }

   protected void renderBoneExtras(String string, GeoBone bone, PlayerGirlEntity playerGirlEntity, BufferBuilder bufferBuilder) {
   }

   @Override
   public void renderRecursively(BufferBuilder var1_1, GeoBone var2_2, float var3_3, float var4_4, float var5_5, float var6_6) {
      String var7_7 = var2_2.getName();
      if (this.sneaking) {
         if (var7_7.equals("upperBody")) {
            var2_2.setRotationX(var2_2.getRotationX() - 0.5f);
         }
         if (var7_7.equals("head")) {
            var2_2.setRotationX(var2_2.getRotationX() + 0.5f);
         }
      }
      if (var7_7.equals("head")) {
         this.renderElytra(var1_1, var2_2, Color.ofRGB(var3_3, var4_4, var5_5));
      }
      this.adjustBone(var7_7, var2_2);
      this.renderBoneExtras(var7_7, var2_2, this.playerGirl, var1_1);
      if (this.usingItem && (this.mainhandStack.getItem() instanceof ItemBow || this.offhandStack.getItem() instanceof ItemBow)) {
         if (var7_7.equals("armR")) {
            var2_2.setRotationX(var2_2.getRotationX() - this.girl.rotationPitch / 50.0f);
         }
         if (var7_7.equals("armL")) {
            var2_2.setRotationY(var2_2.getRotationY() - this.girl.rotationPitch / 50.0f);
         }
         // BUG (suspected): this mainhand/offhand swap runs for EVERY bone while a bow is used,
         // so the rendered stack depends on the parity of bones processed before "weapon"/"offhand"
         // are reached. The original intent was probably a single swap per frame.
         if (this.offhandStack.getItem() instanceof ItemBow) {
            ItemStack var8_8 = this.offhandStack;
            this.offhandStack = this.mainhandStack;
            this.mainhandStack = var8_8;
         }
      }
      if (this.usingItem && this.mainhandStack.getItem() instanceof ItemShield) {
         if (var7_7.equals("armR")) {
            var2_2.setRotationZ(0.0f);
            var2_2.setRotationX(0.5f);
         } else if (this.offhandStack.getItem() instanceof ItemShield && var7_7.equals("armL")) {
            var2_2.setRotationZ(0.0f);
            var2_2.setRotationX(0.5f);
         }
      }
      if (var7_7.equals("weapon") && !this.mainhandStack.isEmpty()) {
         this.renderItemInHand(var1_1, var2_2, false);
      }
      if (var7_7.equals("offhand") && !this.offhandStack.isEmpty()) {
         this.renderItemInHand(var1_1, var2_2, true);
      }
      PlayerGirlGeoRenderer.MATRIX_STACK.push();
      PlayerGirlGeoRenderer.MATRIX_STACK.translate(var2_2);
      PlayerGirlGeoRenderer.MATRIX_STACK.moveToPivot(var2_2);
      PlayerGirlGeoRenderer.MATRIX_STACK.rotate(var2_2);
      PlayerGirlGeoRenderer.MATRIX_STACK.scale(var2_2);
      PlayerGirlGeoRenderer.MATRIX_STACK.moveBackFromPivot(var2_2);
      if ("Head2".equals(var7_7) && !this.shouldRenderHead2()) {
         PlayerGirlGeoRenderer.MATRIX_STACK.pop();
         return;
      }
      if (("neck".equals(var7_7) || "head".equals(var7_7)) && !this.shouldRenderHead()) {
         PlayerGirlGeoRenderer.MATRIX_STACK.pop();
         return;
      }
      if (!var2_2.isHidden) {
         Vector4f var8_8 = this.getBoneTint(var7_7, var3_3, var4_4, var5_5);
         var3_3 = var8_8.x;
         var4_4 = var8_8.y;
         var5_5 = var8_8.z;
         double var9_10 = var8_8.w;
         if (!this.hiddenBones.contains(var7_7)) {
            for (Object var12_12 : var2_2.childCubes) {
               PlayerGirlGeoRenderer.MATRIX_STACK.push();
               GlStateManager.pushMatrix();
               this.currentBone = var2_2;
               this.renderCube(var1_1, (GeoCube)var12_12, var3_3, var4_4, var5_5, var6_6, var9_10);
               GlStateManager.popMatrix();
               PlayerGirlGeoRenderer.MATRIX_STACK.pop();
            }
         }
         for (Object var12_12 : var2_2.childBones) {
            if (var9_10 == 0.0) {
               this.renderRecursively(var1_1, (GeoBone)var12_12, var3_3, var4_4, var5_5, var6_6);
            } else {
               this.renderBoneRecursively(var1_1, (GeoBone)var12_12, var3_3, var4_4, var5_5, var6_6, var9_10);
            }
         }
      }
      try {
         PlayerGirlGeoRenderer.MATRIX_STACK.pop();
      }
      catch (IllegalStateException var8_9) {
         // BUG (suspected): IllegalStateException swallowed by ZKM; hides MATRIX_STACK push/pop
         // imbalance instead of letting it surface during rendering.
      }
   }

   boolean shouldRenderHead() {
      if (!((PlayerGirlEntity)this.girl).isOwnedByLocalPlayer()) {
         return true;
      }

      if (PlayerGirlGeoRenderer.mc.gameSettings.thirdPersonView != 0) {
         return true;
      }

      return PlayerGirlGeoRenderer.mc.currentScreen instanceof GuiInventory || PlayerGirlGeoRenderer.mc.currentScreen instanceof GuiContainerCreative;
   }

   void renderElytra(BufferBuilder bufferBuilder, GeoBone bone, Color color) {
      GlStateManager.pushMatrix();
      Tessellator.getInstance().draw();
      MatrixUtil.applyBoneTransform(IGeoRenderer.MATRIX_STACK, bone);
      GL11.glEnable(2896);
      this.applyElytraTransform();
      new ElytraGeoLayer(this).render(this.girl, this.girl.limbSwing, this.girl.limbSwingAmount, this.partialTicks, 0.0F, 0.0F, 0.0F, color);
      this.bindTexture(Objects.requireNonNull(this.getEntityTexture(this.girl)));
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
      GL11.glDisable(2896);
      GlStateManager.popMatrix();
   }

   protected void applyElytraTransform() {
   }

   void renderItemInHand(BufferBuilder bufferBuilder, GeoBone geoBone, boolean offhand) {
      ItemRenderer itemRenderer = Minecraft.getMinecraft().getItemRenderer();
      GlStateManager.pushMatrix();
      Tessellator.getInstance().draw();
      MatrixUtil.applyBoneTransform(IGeoRenderer.MATRIX_STACK, geoBone);
      GL11.glEnable(2896);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
      ItemStack itemStack = offhand ? this.offhandStack : this.mainhandStack;
      switch (itemStack.getItem().getItemUseAction(itemStack)) {
         case BOW:
            this.applyItemTilt(offhand);
            break;
         case BLOCK:
            this.applyItemHandTransform(offhand, this.usingItem);
            break;
      }

      if (this.usingItem && !offhand && itemStack.getItem() instanceof ItemBow) {
         this.bowDrawProgress += 0.015f;
         this.girl.setActiveItemStackUseCount(Math.round(-this.bowDrawProgress * 20.0f + (float)itemStack.getMaxItemUseDuration()));
         this.girl.setActiveItemStackDirect(itemStack);
         this.girl.setActiveHand(EnumHand.MAIN_HAND);
         this.girl.swingHand();
      } else {
         this.bowDrawProgress = 0.0f;
         this.girl.setActiveItemStackUseCount(0);
         this.girl.setActiveItemStackDirect(ItemStack.EMPTY);
         this.girl.swingHand();
      }

      this.applyItemRotation(offhand, itemStack);
      GlStateManager.scale(0.75f, 0.75f, 0.75f);
      itemRenderer.renderItem(this.girl, itemStack, ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND);
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
      this.bindTexture(Objects.requireNonNull(this.getEntityTexture(this.girl)));
      GL11.glDisable(2896);
      GlStateManager.popMatrix();
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
   }

   protected void applyItemRotation(boolean flag, ItemStack itemStack) {
      float f = flag ? 200.0F : 90.0F;
      GlStateManager.rotate(f, 1.0F, 0.0F, 0.0F);
   }

   protected void applyItemTilt(boolean flag) {
      GlStateManager.rotate(20.0F, 1.0F, 0.0F, 0.0F);
   }

   protected void applyItemHandTransform(boolean bl, boolean flag) {
      if (bl) {
         GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
         GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
         if (flag) {
            GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(35.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(-20.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.translate(0.0F, 0.0F, 0.228F);
         }
      } else if (flag) {
         GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
         GlStateManager.rotate(-90.0F, 0.0F, 0.0F, 1.0F);
         GlStateManager.translate(0.0F, 0.165F, 0.0F);
      }
   }

}
