package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.LunaHookEntity;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import com.trolmastercard.sexmod.entity.LunaEntity;
import com.trolmastercard.sexmod.util.MathUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class LunaHookRenderer extends Render<LunaHookEntity> {
   static final double ROD_TIP_SIDE_OFFSET = 0.1896224320030116;
   static final double ROD_TIP_VERTICAL_OFFSET = -0.5;
   static final double ROD_TIP_BACKWARD_OFFSET = 0.08742380916962415;
   private static final ResourceLocation PARTICLE_TEXTURE = new ResourceLocation("textures/particle/particles.png");

   public LunaHookRenderer(RenderManager renderManager) {
      super(renderManager);
   }

   public void doRender(LunaHookEntity lunaHookEntity, double d, double d2, double d3, float f, float f2) {
      LunaEntity lunaEntity = lunaHookEntity.getClientLuna();
      if (lunaEntity == null || this.renderOutlines || lunaEntity.caughtItemFlyProgress == 1.0F) {
         return;
      }

      lunaEntity.fishHook = lunaHookEntity;
      ItemStack itemStack = lunaEntity.getDataManager().get(LunaEntity.CAUGHT_ITEM);
      if (!itemStack.getItem().equals(Items.AIR)) {
         float f3 = Minecraft.getDebugFPS();
         if (f3 == 0.0F) {
            f3 = 0.1F;
         }

         lunaEntity.caughtItemFlyProgress += 60.0F / f3 * 0.01666F * 2.0F;
         lunaEntity.caughtItemFlyProgress = Math.min(1.0F, lunaEntity.caughtItemFlyProgress);
         EntityPlayer player = Minecraft.getMinecraft().player;
         Vec3d vec3d = MathUtil.lerp(new Vec3d(player.lastTickPosX, player.lastTickPosY, player.lastTickPosZ), player.getPositionVector(), (double)f2);
         Vec3d vec3d1 = new Vec3d(d, d2, d3);
         Vec3d vec3d2 = MathUtil.lerp(new Vec3d(lunaEntity.lastTickPosX, lunaEntity.lastTickPosY + 0.875, lunaEntity.lastTickPosZ), lunaEntity.getPositionVector().add(0.0, 0.875, 0.0), (double)f2);
         vec3d2 = vec3d2.subtract(vec3d);
         vec3d1 = MathUtil.lerp(vec3d1, vec3d2, (double)lunaEntity.caughtItemFlyProgress);
         d = vec3d1.x;
         d2 = vec3d1.y;
         d3 = vec3d1.z;
      } else {
         lunaEntity.caughtItemFlyProgress = 0.0F;
      }

      GlStateManager.pushMatrix();
      GlStateManager.translate((float)d, (float)d2, (float)d3);
      GlStateManager.enableRescaleNormal();
      GlStateManager.scale(0.5F, 0.5F, 0.5F);
      this.bindEntityTexture(lunaHookEntity);
      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferBuilder = tessellator.getBuffer();
      GlStateManager.rotate(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
      int i4 = this.renderManager.options.thirdPersonView == 2 ? -1 : 1;
      GlStateManager.rotate((float)i4 * -this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
      if (this.renderOutlines) {
         GlStateManager.enableColorMaterial();
         GlStateManager.enableOutlineMode(this.getTeamColor(lunaHookEntity));
      }

      if (!itemStack.getItem().equals(Items.AIR)) {
         GlStateManager.scale(2.0F, 2.0F, 2.0F);
         GlStateManager.translate(0.0F, -0.2F, 0.0F);
         Minecraft.getMinecraft().getItemRenderer().renderItem(lunaEntity, itemStack, ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND);
         GlStateManager.translate(0.0F, 0.2F, 0.0F);
         GlStateManager.scale(0.5F, 0.5F, 0.5F);
      }

      this.bindEntityTexture(lunaHookEntity);
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
      bufferBuilder.pos(-0.5, -0.5, 0.0).tex(0.0625, 0.1875).normal(0.0F, 1.0F, 0.0F).endVertex();
      bufferBuilder.pos(0.5, -0.5, 0.0).tex(0.125, 0.1875).normal(0.0F, 1.0F, 0.0F).endVertex();
      bufferBuilder.pos(0.5, 0.5, 0.0).tex(0.125, 0.125).normal(0.0F, 1.0F, 0.0F).endVertex();
      bufferBuilder.pos(-0.5, 0.5, 0.0).tex(0.0625, 0.125).normal(0.0F, 1.0F, 0.0F).endVertex();
      tessellator.draw();
      if (this.renderOutlines) {
         GlStateManager.disableOutlineMode();
         GlStateManager.disableColorMaterial();
      }

      GlStateManager.disableRescaleNormal();
      GlStateManager.popMatrix();
      int i5 = lunaEntity.getPrimaryHand() == EnumHandSide.RIGHT ? 1 : -1;
      if (!(lunaEntity.getHeldItemMainhand().getItem() instanceof ItemFishingRod)) {
         i5 = -i5;
      }

      lunaEntity.rotationYaw = lunaEntity.getSyncedYaw().floatValue();
      lunaEntity.renderYawOffset = lunaEntity.getSyncedYaw().floatValue();
      lunaEntity.posX = lunaEntity.getTargetPosition().x;
      lunaEntity.posY = lunaEntity.getTargetPosition().y;
      lunaEntity.posZ = lunaEntity.getTargetPosition().z;
      lunaEntity.prevPosX = lunaEntity.getTargetPosition().x;
      lunaEntity.prevPosY = lunaEntity.getTargetPosition().y;
      lunaEntity.prevPosZ = lunaEntity.getTargetPosition().z;
      float f4 = (lunaEntity.prevRenderYawOffset + (lunaEntity.renderYawOffset - lunaEntity.prevRenderYawOffset) * f2) * ((float)Math.PI / 180);
      double d5 = MathHelper.sin(f4);
      double d6 = MathHelper.cos(f4);
      double d7 = (double)i5 * 0.35;
      double d8 = lunaEntity.prevPosX + (lunaEntity.posX - lunaEntity.prevPosX) * (double)f2 - d6 * d7 - d5 * 0.8;
      double d9 = lunaEntity.prevPosY + (double)lunaEntity.getEyeHeight() + (lunaEntity.posY - lunaEntity.prevPosY) * (double)f2 - 0.45;
      double d10 = lunaEntity.prevPosZ + (lunaEntity.posZ - lunaEntity.prevPosZ) * (double)f2 - d5 * d7 + d6 * 0.8;
      double d11 = lunaEntity.isSneaking() ? -0.1875 : 0.0;
      double d12 = lunaHookEntity.prevPosX + (lunaHookEntity.posX - lunaHookEntity.prevPosX) * (double)f2 - Math.sin((double)(lunaEntity.getSyncedYaw().floatValue() + 90.0F) * (Math.PI / 180)) * ROD_TIP_SIDE_OFFSET - Math.sin((double)lunaEntity.getSyncedYaw().floatValue() * (Math.PI / 180)) * ROD_TIP_BACKWARD_OFFSET;
      double d13 = lunaHookEntity.prevPosY + (lunaHookEntity.posY - lunaHookEntity.prevPosY) * (double)f2 + 0.25 + ROD_TIP_VERTICAL_OFFSET;
      double d14 = lunaHookEntity.prevPosZ + (lunaHookEntity.posZ - lunaHookEntity.prevPosZ) * (double)f2 + Math.cos((double)(lunaEntity.getSyncedYaw().floatValue() + 90.0F) * (Math.PI / 180)) * ROD_TIP_SIDE_OFFSET + Math.cos((double)lunaEntity.getSyncedYaw().floatValue() * (Math.PI / 180)) * ROD_TIP_BACKWARD_OFFSET;
      double d15 = (float)(d8 - d12);
      double d16 = (double)((float)(d9 - d13)) + d11;
      double d17 = (float)(d10 - d14);
      GlStateManager.disableTexture2D();
      GlStateManager.disableLighting();
      if (itemStack.getItem().equals(Items.AIR)) {
         bufferBuilder.begin(3, DefaultVertexFormats.POSITION_COLOR);
         for (int i = 0; i <= 16; ++i) {
            float f5 = (float)i / 16.0F;
            bufferBuilder.pos(d + d15 * (double)f5, d2 + d16 * (double)(f5 * f5 + f5) * 0.5 + 0.25, d3 + d17 * (double)f5).color(0, 0, 0, 255).endVertex();
         }

         tessellator.draw();
      }

      GlStateManager.enableLighting();
      GlStateManager.enableTexture2D();
      super.doRender(lunaHookEntity, d, d2, d3, f, f2);
   }

   @Nullable
   protected ResourceLocation getEntityTexture(LunaHookEntity lunaHookEntity) {
      return PARTICLE_TEXTURE;
   }

}
