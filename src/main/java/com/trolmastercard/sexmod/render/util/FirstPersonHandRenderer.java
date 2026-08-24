package com.trolmastercard.sexmod.render.util;

import com.trolmastercard.sexmod.model.GirlHandModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.storage.MapData;
import net.minecraftforge.client.event.RenderSpecificHandEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.util.EnumHand;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import com.trolmastercard.sexmod.command.DevDebugCommands;
import java.io.PrintWriter;
import java.io.StringWriter;

public class FirstPersonHandRenderer {
   Minecraft mc;
   float equippedProgress = 2.0F;
   boolean renderedLastFrame = false;
   private static final ResourceLocation MAP_BACKGROUND_TEXTURE = new ResourceLocation("textures/map/map_background.png");
   GirlHandModel handModel;
   ResourceLocation handTexture;
   Vec3i handColor;
   float prevEquippedProgress = 0.0F;

   @SubscribeEvent
   public void onRenderSpecificHand(RenderSpecificHandEvent renderSpecificHandEvent) {
      PlayerGirlEntity.registerOwnedGirls();
      PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(Minecraft.getMinecraft().player.getPersistentID());
      if (playerGirlEntity == null) {
         return;
      }

      int n = playerGirlEntity.getCurrentModel();
      this.handModel = playerGirlEntity.getHandModel(n);
      this.handTexture = new ResourceLocation("sexmod", playerGirlEntity.getHandTexturePath(n));
      this.handColor = playerGirlEntity.getHandColor(n);
      if (this.handModel == null) {
         System.out.println("HAND IS NULL uwu did you forget to assign this girl a hand owo?");
         return;
      }

      this.mc = Minecraft.getMinecraft();
      this.prevEquippedProgress = 0.0F;
      float equippedProgressMainHand = 0.0F;
      try {
         ItemRenderer itemRenderer = this.mc.getItemRenderer();
         if (DevDebugCommands.isDevEnvironment()) {
            this.prevEquippedProgress = ((Float)ObfuscationReflectionHelper.getPrivateValue(ItemRenderer.class, itemRenderer, "prevEquippedProgressMainHand")).floatValue();
            equippedProgressMainHand = ((Float)ObfuscationReflectionHelper.getPrivateValue(ItemRenderer.class, itemRenderer, "equippedProgressMainHand")).floatValue();
         } else {
            this.prevEquippedProgress = ((Float)ObfuscationReflectionHelper.getPrivateValue(ItemRenderer.class, itemRenderer, "field_187470_g")).floatValue();
            equippedProgressMainHand = ((Float)ObfuscationReflectionHelper.getPrivateValue(ItemRenderer.class, itemRenderer, "field_187469_f")).floatValue();
         }

         this.equippedProgress = 2.0F - (this.prevEquippedProgress + (equippedProgressMainHand - this.prevEquippedProgress) * renderSpecificHandEvent.getPartialTicks());
      } catch (Exception exception) {
         // BUG (suspected): sendChatMessage() forwards the stack trace to the SERVER chat,
         // not just the local client console.
         System.out.println("couldnt do the reflection thingy");
         StringWriter stringWriter = new StringWriter();
         exception.printStackTrace(new PrintWriter(stringWriter));
         Minecraft.getMinecraft().player.sendChatMessage(stringWriter.toString());
      }

      AbstractClientPlayer player = this.mc.player;
      float swingProgress = player.getSwingProgress(renderSpecificHandEvent.getPartialTicks());
      ItemStack itemStack = this.mc.player.getHeldItemMainhand();
      GlStateManager.color((float)this.handColor.getX() / 255.0F, (float)this.handColor.getY() / 255.0F, (float)this.handColor.getZ() / 255.0F);
      if (renderSpecificHandEvent.getHand() != EnumHand.MAIN_HAND) {
         if (this.mc.player.getHeldItemOffhand().getItem() instanceof ItemMap) {
            renderSpecificHandEvent.setCanceled(true);
            this.renderHandHoldingMap(EnumHandSide.LEFT, this.equippedProgress - 1.0F, swingProgress, this.mc.player.getHeldItemOffhand());
         }

         GlStateManager.resetColor();
         return;
      }

      if (itemStack.isEmpty() || itemStack.getItem() instanceof ItemMap) {
         renderSpecificHandEvent.setCanceled(true);
         this.renderItemInFirstPerson(itemStack, renderSpecificHandEvent.getPartialTicks(), player, this.equippedProgress, swingProgress);
         this.renderedLastFrame = true;
      } else if (equippedProgressMainHand < this.prevEquippedProgress) {
         // Still inside the vanilla equip animation — keep the girl-hand rendered so it
         // doesn't pop back to the vanilla arm mid-animation.
         if (this.renderedLastFrame) {
            renderSpecificHandEvent.setCanceled(true);
            this.renderItemInFirstPerson(itemStack, renderSpecificHandEvent.getPartialTicks(), player, this.equippedProgress, swingProgress);
         }
      } else {
         this.renderedLastFrame = false;
      }

      GlStateManager.resetColor();
   }

   void renderItemInFirstPerson(ItemStack itemStack, float f, AbstractClientPlayer abstractClientPlayer, float f2, float f3) {
      if (itemStack.getItem() instanceof ItemMap) {
         if (abstractClientPlayer.getHeldItemOffhand().isEmpty()) {
            this.renderTwoHandedMap(itemStack, abstractClientPlayer, f3, f);
         } else {
            this.renderHandHoldingMap(EnumHandSide.RIGHT, f2 - 1.0F, f3, itemStack);
         }
      } else {
         this.renderEmptyHand(f3, f);
      }
   }

   void renderHandHoldingMap(EnumHandSide enumHandSide, float f, float f2, ItemStack itemStack) {
      float f3 = enumHandSide == EnumHandSide.RIGHT ? 1.0f : -1.0f;
      GlStateManager.translate(f3 * 0.125f, -0.125f, 0.0f);
      if (!this.mc.player.isInvisible()) {
         GlStateManager.pushMatrix();
         GlStateManager.rotate(f3 * 10.0f, 0.0f, 0.0f, 1.0f);
         this.applyHandTransform(f, f2, enumHandSide);
         GlStateManager.translate(-0.5f, -1.1f, 0.0f);
         if (enumHandSide == EnumHandSide.RIGHT) {
            GlStateManager.translate(0.48f, 0.15f, 0.0f);
         } else {
            GlStateManager.translate(0.44f, 1.3f, 1.0f);
         }

         Minecraft.getMinecraft().getTextureManager().bindTexture(this.handTexture);
         this.handModel.getHandRenderer().render(0.175f);
         GlStateManager.popMatrix();
      }

      GlStateManager.pushMatrix();
       GlStateManager.translate(f3 * 0.51f, -0.08f + f * -1.2f, -0.75f);
       float f5 = MathHelper.sqrt(f2);
       float f6 = MathHelper.sin(f5 * (float)Math.PI);
       float f7 = -0.5f * f6;
       float f8 = 0.4f * MathHelper.sin(f5 * ((float)Math.PI * 2));
       float f9 = -0.3f * MathHelper.sin(f2 * (float)Math.PI);
       GlStateManager.translate(f3 * f7, f8 - 0.3f * f6, f9);
       GlStateManager.rotate(f6 * -45.0f, 1.0f, 0.0f, 0.0f);
       GlStateManager.rotate(f3 * f6 * -30.0f, 0.0f, 1.0f, 0.0f);
       this.renderMap(itemStack);
       GlStateManager.popMatrix();
   }

   void renderTwoHandedMap(ItemStack itemStack, AbstractClientPlayer abstractClientPlayer, float f, float f9) {
      float f10 = abstractClientPlayer.prevRotationPitch + (abstractClientPlayer.rotationPitch - abstractClientPlayer.prevRotationPitch) * f9;
      float f11 = MathHelper.sqrt(f);
      float f12 = -0.2F * MathHelper.sin(f * (float) Math.PI);
      float f13 = -0.4F * MathHelper.sin(f11 * (float) Math.PI);
      GlStateManager.translate(0.0F, -f12 / 2.0F, f13);
      float f14 = this.getMapAngle(f10);
      GlStateManager.translate(0.0F, 0.04F + (this.equippedProgress - 1.0F) * -1.2F + f14 * -0.5F, -0.72F);
      GlStateManager.rotate(f14 * -85.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.disableCull();
      GlStateManager.pushMatrix();
      GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
      this.renderArm(EnumHandSide.RIGHT);
      this.renderArm(EnumHandSide.LEFT);
      GlStateManager.popMatrix();
      GlStateManager.enableCull();
      float f15 = MathHelper.sin(f11 * (float) Math.PI);
      GlStateManager.rotate(f15 * 20.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.scale(2.0F, 2.0F, 2.0F);
      this.renderMap(itemStack);
      GlStateManager.enableLighting();
   }

   void renderMap(ItemStack itemStack) {
      GlStateManager.resetColor();
      GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.scale(0.38F, 0.38F, 0.38F);
      GlStateManager.disableLighting();
      this.mc.getTextureManager().bindTexture(MAP_BACKGROUND_TEXTURE);
      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferBuilder = tessellator.getBuffer();
      GlStateManager.translate(-0.5F, -0.5F, 0.0F);
      GlStateManager.scale(0.0078125F, 0.0078125F, 0.0078125F);
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX);
      bufferBuilder.pos(-7.0, 135.0, 0.0).tex(0.0, 1.0).endVertex();
      bufferBuilder.pos(135.0, 135.0, 0.0).tex(1.0, 1.0).endVertex();
      bufferBuilder.pos(135.0, -7.0, 0.0).tex(1.0, 0.0).endVertex();
      bufferBuilder.pos(-7.0, -7.0, 0.0).tex(0.0, 0.0).endVertex();
      tessellator.draw();
      MapData mapData = ((ItemMap)itemStack.getItem()).getMapData(itemStack, this.mc.world);

      if (mapData != null) {
         this.mc.entityRenderer.getMapItemRenderer().renderMap(mapData, false);
      }

      GlStateManager.color((float)this.handColor.getX() / 255.0F, (float)this.handColor.getY() / 255.0F, (float)this.handColor.getZ() / 255.0F);
   }

   private void renderArm(EnumHandSide enumHandSide) {
      GlStateManager.pushMatrix();
      float f3 = enumHandSide == EnumHandSide.RIGHT ? 1.0F : -1.0F;
      GlStateManager.rotate(92.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(45.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotate(f3 * -41.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.translate(f3 * 0.3F, -1.1F, 0.45F);
      if (enumHandSide == EnumHandSide.RIGHT) {
         GlStateManager.translate(0.63F, 0.36F, 0.0F);
      } else {
         GlStateManager.translate(1.6F, 0.35F, 0.0F);
      }

      Minecraft.getMinecraft().getTextureManager().bindTexture(this.handTexture);
      this.handModel.getHandRenderer().render(0.175F);
      GlStateManager.popMatrix();
   }

   private float getMapAngle(float f) {
      float f3 = 1.0F - f / 45.0F + 0.1F;
      f3 = MathHelper.clamp(f3, 0.0F, 1.0F);
      return -MathHelper.cos(f3 * (float) Math.PI) * 0.5F + 0.5F;
   }

   void renderEmptyHand(float f, float f3) {
      GlStateManager.disableCull();
      GlStateManager.pushMatrix();
      this.applyHandTransform(this.equippedProgress, f, EnumHandSide.RIGHT);
      Minecraft.getMinecraft().getTextureManager().bindTexture(this.handTexture);
      this.handModel.getHandRenderer().render(0.175F);
      GlStateManager.disableBlend();
      GlStateManager.enableCull();
      GlStateManager.popMatrix();
   }

   private void applyHandTransform(float f, float f10, EnumHandSide enumHandSide) {
      float f11 = enumHandSide != EnumHandSide.LEFT ? 1.0F : -1.0F;
      float f12 = MathHelper.sqrt(f10);
      float f13 = -0.3F * MathHelper.sin(f12 * (float) Math.PI);
      float f14 = 0.4F * MathHelper.sin(f12 * (float) (Math.PI * 2));
      float f15 = -0.4F * MathHelper.sin(f10 * (float) Math.PI);
      GlStateManager.translate(f11 * (f13 + 0.64000005F), f14 + -0.6F + f * -0.6F, f15 + -0.71999997F);
      GlStateManager.rotate(f11 * 45.0F, 0.0F, 1.0F, 0.0F);
      float f16 = MathHelper.sin(f10 * f10 * (float) Math.PI);
      float f17 = MathHelper.sin(f12 * (float) Math.PI);
      GlStateManager.rotate(f11 * f17 * 70.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(f11 * f16 * -20.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.translate(f11 * -1.0F, 3.6F, 3.5F);
      GlStateManager.rotate(f11 * 120.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotate(200.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotate(f11 * -135.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.translate(f11 * 5.6F, 0.0F, 0.0F);
      GlStateManager.translate(0.5F, 1.1F, 0.0F);
   }

}
