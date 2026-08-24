package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerAllieEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.MiscUtil;
import java.util.ArrayList;
import java.util.Collection;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec2f;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class AlliePlayerRenderer extends PlayerGirlGeoRenderer {
   static final float SWAY_FACTOR = 8.0F;
   static final float MAX_SWAY_ANGLE = 1.68F;
   static final float BOUNCE_FACTOR = 5.0F;
   static Collection<AlliePlayerRenderer> INSTANCES = new ArrayList<>();
   double playerX = 0.0;
   double playerZ = 0.0;
   double prevPlayerX = 0.0;
   double prevPlayerZ = 0.0;
   float prevTailSwayX = 0.0F;
   float prevTailSwayZ = 0.0F;
   float tailSwayX;
   float tailSwayZ;
   double prevBounce = 0.0;
   double bounce = 0.0;

   public AlliePlayerRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel) {
      super(renderManager, animatedGeoModel);
      INSTANCES.add(this);
   }

   @Override
   protected void applyElytraTransform() {
      GlStateManager.translate(0.0F, -1.1F, 0.0F);
      GlStateManager.scale(0.7F, 0.7F, 0.7F);
   }

   @Override
   protected void applyItemRotation(boolean flag, ItemStack itemStack) {
      super.applyItemRotation(flag, itemStack);
      switch (itemStack.getItem().getItemUseAction(itemStack)) {
         case BLOCK:
         case BOW:
            return;
      }

      if (!flag) {
         GlStateManager.rotate(20.0F, 1.0F, 0.0F, 0.0F);
      }

      GlStateManager.translate(0.0, 0.05, 0.0);
   }

   @Override
   protected void applyItemTilt(boolean flag) {
      super.applyItemTilt(flag);
      if (flag) {
         GlStateManager.translate(0.15, 0.0, 0.0);
         return;
      }

      GlStateManager.translate(-0.05, 0.0, 0.0);
   }

   @Override
   protected void applyItemHandTransform(boolean bl, boolean flag) {
      super.applyItemHandTransform(bl, flag);
      if (bl && !flag) {
         GlStateManager.translate(-0.025, -0.1, -0.1);
         GlStateManager.rotate(10.0F, 1.0F, 0.0F, 0.0F);
      } else if (!bl && !flag) {
         GlStateManager.translate(-0.05, -0.125, 0.125);
         GlStateManager.rotate(50.0F, 1.0F, 0.0F, 0.0F);
      }
   }

   @Override
   protected void adjustBone(String string, GeoBone bone) {
      if (this.playerGirl.getDataManager().get(GirlEntity.SHOULD_BE_AT_TARGET_POS)) {
         return;
      }

      if ("tail".equals(string)) {
         this.applyTailSway(bone, 0.0F, 0.0F, 1.0F);
      }

      if ("body".equals(string)) {
         this.applyBodyBounce(bone);
      }

      if (this.playerGirl.getCurrentAction() == SexAction.BOW) {
         return;
      }

      if ("armL".equals(string)) {
         this.applyTailSway(bone, 0.0F, (float) (-Math.PI / 9), 0.15F);
      }

      if (this.playerGirl.getCurrentAction() == SexAction.ATTACK) {
         return;
      }

      if ("armR".equals(string)) {
         this.applyTailSway(bone, 0.0F, (float) (Math.PI / 9), 0.15F);
      }

   }

   void applyTailSway(GeoBone bone, float f, float f4, float f5) {
      double d = this.playerX - this.prevPlayerX;
      double d4 = this.playerZ - this.prevPlayerZ;
      double d5 = (Math.PI / 180.0) * (double)this.playerGirl.rotationYaw;
      Vec2f vec2f = new Vec2f((float)(d * Math.cos(d5) + d4 * Math.sin(d5)), (float)(-d * Math.sin(d5) + d4 * Math.cos(d5)));
      this.tailSwayX = vec2f.y * -SWAY_FACTOR;
      this.tailSwayZ = vec2f.x * SWAY_FACTOR;
      this.tailSwayX = MiscUtil.clamp(this.tailSwayX, -MAX_SWAY_ANGLE, MAX_SWAY_ANGLE);
      this.tailSwayZ = MiscUtil.clamp(this.tailSwayZ, -MAX_SWAY_ANGLE, MAX_SWAY_ANGLE);
      this.tailSwayX = MathUtil.lerp(this.prevTailSwayX, this.tailSwayX, this.partialTicks);
      this.tailSwayZ = MathUtil.lerp(this.prevTailSwayZ, this.tailSwayZ, this.partialTicks);
      bone.setRotationX(f + this.tailSwayX * f5);
      bone.setRotationZ(f4 + this.tailSwayZ * f5);
   }

   void applyBodyBounce(GeoBone bone) {
      double d = this.playerX - this.prevPlayerX;
      double d3 = this.playerZ - this.prevPlayerZ;

      this.bounce = (Math.abs(d) + Math.abs(d3)) * (double)BOUNCE_FACTOR;
      this.bounce = (double)MiscUtil.clamp((float)this.bounce, 0.0F, 1.0F);
      bone.setPositionY((float)MathUtil.smoothLerp(5.0, 0.0, MathUtil.lerp(this.prevBounce, this.bounce, (double)this.partialTicks)));
      if (this.playerGirl instanceof PlayerAllieEntity) {
         ((PlayerAllieEntity)this.playerGirl).hoverOffset = (float)MathUtil.smoothLerp(
            0.3F, 0.0, MathUtil.lerp(this.prevBounce, this.bounce, (double)this.partialTicks)
         );
      }

   }

   void updatePlayerPositions() {
      if (this.playerGirl == null) {
         return;
      }

      this.prevTailSwayX = this.tailSwayX;
      this.prevTailSwayZ = this.tailSwayZ;
      this.prevBounce = this.bounce;
      if (this.playerGirl.getOwnerUuid() == null) {
         return;
      }

      EntityPlayer player = this.girl.world.getPlayerEntityByUUID(this.playerGirl.getOwnerUuid());

      if (player == null) {
         return;
      }

      this.prevPlayerX = this.playerX;
      this.prevPlayerZ = this.playerZ;
      this.playerX = player.posX;
      this.playerZ = player.posZ;
   }

   // BUG (suspected): INSTANCES grows forever and renderers are never removed; old renderer
   // instances leak across world reloads / resource reloads when the RenderManager is recreated.
   public static class a {
      @SubscribeEvent
      public void onClientTick(ClientTickEvent clientTickEvent) {
         for (AlliePlayerRenderer var3 : AlliePlayerRenderer.INSTANCES) {
            var3.updatePlayerPositions();
         }
      }
   }
}
