package com.trolmastercard.sexmod.client.gui;

import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.item.renderer.DragonStaffItemRenderer;
import com.trolmastercard.sexmod.network.CancelTaskPacket;
import com.trolmastercard.sexmod.network.FallTreePacket;
import com.trolmastercard.sexmod.network.MinePacket;
import com.trolmastercard.sexmod.network.SetTribeFollowModePacket;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import com.trolmastercard.sexmod.render.util.BlockMarkerRenderer;
import org.lwjgl.opengl.GL11;
import com.trolmastercard.sexmod.network.SendBlocksPacket;
import com.trolmastercard.sexmod.util.MiscUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockLog;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

public class KoboldTribeTaskWheelScreen extends GuiScreen {
   static final float OFFSCREEN_OFFSET = 100.0F;
   static final float HOVER_SLIDE_DISTANCE = 15.0F;
   static final float HOVER_SCALE_FACTOR = 0.5F;
   static final ResourceLocation WHEEL_TEXTURE = new ResourceLocation("sexmod", "textures/gui/command.png");
   static final HashSet<Material> MINEABLE_MATERIALS = new HashSet<>(Arrays.asList(Material.CLAY, Material.ROCK, Material.SAND, Material.GROUND));
   public static boolean isFollowMode = false;
   float openProgress = 0.0F;
   float bottomLeftHoverProgress = 0.0F;
   float topLeftHoverProgress = 0.0F;
   float bottomRightHoverProgress = 0.0F;
   float topRightHoverProgress = 0.0F;
   IBlockState targetState;
   BlockPos targetPos;
   EnumFacing targetFacing;

   public KoboldTribeTaskWheelScreen() {
      Minecraft minecraft = Minecraft.getMinecraft();
      this.targetPos = minecraft.objectMouseOver.getBlockPos();
      this.targetFacing = minecraft.objectMouseOver.sideHit == null ? EnumFacing.NORTH : minecraft.objectMouseOver.sideHit.getOpposite();

      if (this.targetPos == null) {
         this.targetPos = BlockPos.ORIGIN;
      }

      this.targetState = minecraft.world.getBlockState(this.targetPos);
   }

   @Override
   public void onGuiClosed() {
      super.onGuiClosed();
      List<Float> list = Arrays.asList(this.bottomLeftHoverProgress, this.topLeftHoverProgress, this.bottomRightHoverProgress, this.topRightHoverProgress);
      float f = Collections.max(list);

      if (f == 0.0F) {
         return;
      }

      // Use else-if chain so only ONE action fires even when multiple quadrants
      // tie for the max hover progress. Previously, four separate `if` blocks
      // meant that two equal-progress quadrants would BOTH dispatch their
      // actions, causing the "buttons work wrong when you choose first" bug
      // (the very first selection sometimes triggered multiple task sends).
      if (this.bottomLeftHoverProgress == f) {
         this.sendTargetBlockTask();
      } else if (this.topLeftHoverProgress == f) {
         this.toggleFollowMode();
      } else if (this.bottomRightHoverProgress == f) {
         this.toggleStaffOverlay();
      } else if (this.topRightHoverProgress == f) {
         this.sendChopOrMineTask();
      }

   }

   void sendTargetBlockTask() {
      IBlockState iBlockState = this.mc.world.getBlockState(this.targetPos);
      if (iBlockState.getBlock() instanceof BlockBed || iBlockState.getBlock() instanceof BlockChest) {
         ModNetwork.network.sendToServer(
            (IMessage)new SendBlocksPacket(this.targetPos, !BlockMarkerRenderer.isMarked(this.targetPos))
         );
      }
   }

   void toggleFollowMode() {
      // Originally a ZKM-emulated labeled-break block; equivalent to: flag = !isFollowMode.
      ModNetwork.network.sendToServer(new SetTribeFollowModePacket(!isFollowMode));
   }

   void toggleStaffOverlay() {
      DragonStaffItemRenderer.toggleTargetingMode();
   }

   void sendChopOrMineTask() {
      Block block = this.targetState.getBlock();
      if (block instanceof BlockLog) {
         if (BlockMarkerRenderer.isMarked(this.targetPos)) {
            ModNetwork.network.sendToServer((IMessage)new CancelTaskPacket(this.targetPos));
            return;
         }

         ModNetwork.network.sendToServer((IMessage)new FallTreePacket(this.targetPos));
      }

      Object[] objectArray = this.findMineTarget();
      if (objectArray != null) {
         if (BlockMarkerRenderer.isMarked(this.targetPos)) {
            ModNetwork.network.sendToServer((IMessage)new CancelTaskPacket(this.targetPos));
            return;
         }

         ModNetwork.network.sendToServer((IMessage)new MinePacket((BlockPos)objectArray[0], (EnumFacing)objectArray[1]));
      }
   }

   @Nullable
   Object[] findMineTarget() {
      Material material = this.mc.world.getBlockState(this.targetPos).getMaterial();
      EntityPlayerSP playerSp = this.mc.player;

      if (!MINEABLE_MATERIALS.contains(material)) {
         return null;
      }

      if (playerSp.getPosition().getY() > this.targetPos.getY()) {
         return null;
      }

      BlockPos blockPos = this.targetPos;

      while (this.mc.world.getBlockState(blockPos.down().add(this.targetFacing.getOpposite().getDirectionVec())).getBlock() == Blocks.AIR) {
         blockPos = blockPos.down();
      }

      if (this.targetPos.getY() - blockPos.getY() > 3) {
         return null;
      }

      return new Object[]{blockPos, this.targetFacing};
   }

   @Override
   public void drawScreen(int n, int i, float f) {
      super.drawScreen(n, i, f);
      GL11.glEnable(3042);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glBlendFunc(770, 771);

      try {
         this.openProgress = Math.min(1.0f, this.openProgress + this.mc.getTickLength() / 5.0f);
      } catch (NullPointerException nullPointerException) {
         // BUG (suspected): NPE swallowed by ZKM; most likely this.mc is null when the screen renders before initGui/transition frames.
      }

      float f4 = (float)this.easeOutBack(this.openProgress);
      float f2 = (1.0f - f4) * 100.0f;
      this.bottomLeftHoverProgress += (n < this.width / 2 && i > this.height / 2 ? 1.0F : -1.0F) * this.mc.getTickLength();
      this.topLeftHoverProgress += (n < this.width / 2 && i < this.height / 2 ? 1.0F : -1.0F) * this.mc.getTickLength();
      this.bottomRightHoverProgress += (n > this.width / 2 && i > this.height / 2 ? 1.0F : -1.0F) * this.mc.getTickLength();
      this.topRightHoverProgress += (n > this.width / 2 && i < this.height / 2 ? 1.0F : -1.0F) * this.mc.getTickLength();
      this.bottomLeftHoverProgress = MiscUtil.clamp(this.bottomLeftHoverProgress, 0.0f, 1.0f);
      this.topLeftHoverProgress = MiscUtil.clamp(this.topLeftHoverProgress, 0.0f, 1.0f);
      this.bottomRightHoverProgress = MiscUtil.clamp(this.bottomRightHoverProgress, 0.0f, 1.0f);
      this.topRightHoverProgress = MiscUtil.clamp(this.topRightHoverProgress, 0.0f, 1.0f);
      GlStateManager.pushMatrix();
      GlStateManager.translate((float)this.width / 2.0f, (float)this.height / 2.0f, 0.0f);
      GlStateManager.scale(f4, f4, f4);
      this.mc.renderEngine.bindTexture(WHEEL_TEXTURE);
      GlStateManager.pushMatrix();
      GlStateManager.scale(1.0f + this.topLeftHoverProgress * 0.5f, 1.0f + this.topLeftHoverProgress * 0.5f, 1.0f);
      this.drawTexturedModalRect(-62.0f + f2 - this.topLeftHoverProgress * 15.0f, -62.0f + f2 - this.topLeftHoverProgress * 15.0f, 0, 0, 64, 64);
      this.drawFollowModeIcon(f2);

      if (isFollowMode) {
         this.drawTexturedModalRect(-62.0f + f2 - this.topLeftHoverProgress * 15.0f, -62.0f + f2 - this.topLeftHoverProgress * 15.0f, 128, 64, 64, 64);
      }

      GlStateManager.popMatrix();
      GlStateManager.pushMatrix();
      GlStateManager.scale(1.0f + this.bottomRightHoverProgress * 0.5f, 1.0f + this.bottomRightHoverProgress * 0.5f, 1.0f);
      this.drawTexturedModalRect(-2.0f - f2 + this.bottomRightHoverProgress * 15.0f, -2.0f - f2 + this.bottomRightHoverProgress * 15.0f, 0, 0, 64, 64);
      this.drawMarkerModeIcon(f2);

      if (DragonStaffItemRenderer.isTargetingMode()) {
         this.drawTexturedModalRect(-2.0f - f2 + this.bottomRightHoverProgress * 15.0f, -2.0f - f2 + this.bottomRightHoverProgress * 15.0f, 128, 64, 64, 64);
      }

      GlStateManager.popMatrix();
      Block block = this.targetState.getBlock();
      boolean flag3 = block instanceof BlockChest;
      boolean flag2 = block instanceof BlockBed;

      if (flag3 || flag2) {
         GlStateManager.pushMatrix();
         GlStateManager.scale(1.0f + this.bottomLeftHoverProgress * 0.5f, 1.0f + this.bottomLeftHoverProgress * 0.5f, 1.0f);
         this.drawTexturedModalRect(-62.0f + f2 - this.bottomLeftHoverProgress * 15.0f, -2.0f - f2 + this.bottomLeftHoverProgress * 15.0f, 0, 0, 64, 64);

         if (flag3) {
            this.drawChestIcon(f2);
         }

         if (flag2) {
            this.drawBedIcon(f2);
         }

         if (BlockMarkerRenderer.isMarked(this.targetPos)) {
            this.drawTexturedModalRect(-62.0f + f2 - this.bottomLeftHoverProgress * 15.0f, -2.0f - f2 + this.bottomLeftHoverProgress * 15.0f, 128, 64, 64, 64);
         }

         GlStateManager.popMatrix();
      }

      boolean flag4 = block instanceof BlockLog;
      boolean bl = this.findMineTarget() != null;

      if (flag4 || bl) {
         GlStateManager.pushMatrix();
         GlStateManager.scale(1.0f + this.topRightHoverProgress * 0.5f, 1.0f + this.topRightHoverProgress * 0.5f, 1.0f);
         this.drawTexturedModalRect(-2.0f - f2 + this.topRightHoverProgress * 15.0f, -62.0f + f2 - this.topRightHoverProgress * 15.0f, 0, 0, 64, 64);

         if (flag4) {
            this.drawChopTreeIcon(f2);
         }

         if (bl) {
            this.drawMineIcon(f2);
         }

         if (BlockMarkerRenderer.isMarked(this.targetPos)) {
            this.drawTexturedModalRect(-2.0f - f2 + this.topRightHoverProgress * 15.0f, -62.0f + f2 - this.topRightHoverProgress * 15.0f, 128, 64, 64, 64);
         }

         GlStateManager.popMatrix();
      }

      GlStateManager.popMatrix();
      GL11.glDisable(3042);
   }

   void drawMarkerModeIcon(float f) {
      this.drawTexturedModalRect(-2.0F - f + this.bottomRightHoverProgress * 15.0F, -2.0F - f + this.bottomRightHoverProgress * 15.0F, 192, 64, 64, 64);
   }

   void drawFollowModeIcon(float f) {
      this.drawTexturedModalRect(-62.0F + f - this.topLeftHoverProgress * 15.0F, -62.0F + f - this.topLeftHoverProgress * 15.0F, 64, 64, 64, 64);
   }

   void drawChopTreeIcon(float f) {
      this.drawTexturedModalRect(-2.0F - f + this.topRightHoverProgress * 15.0F, -62.0F + f - this.topRightHoverProgress * 15.0F, 64, 0, 64, 64);
   }

   void drawMineIcon(float f) {
      this.drawTexturedModalRect(-2.0F - f + this.topRightHoverProgress * 15.0F, -62.0F + f - this.topRightHoverProgress * 15.0F, 128, 0, 64, 64);
   }

   void drawBedIcon(float f) {
      this.drawTexturedModalRect(-62.0F + f - this.bottomLeftHoverProgress * 15.0F, -2.0F - f + this.bottomLeftHoverProgress * 15.0F, 0, 64, 64, 64);
   }

   void drawChestIcon(float f) {
      this.drawTexturedModalRect(-62.0F + f - this.bottomLeftHoverProgress * 15.0F, -2.0F - f + this.bottomLeftHoverProgress * 15.0F, 192, 0, 64, 64);
   }

   double easeOutBack(double d) {
      double d4 = 1.70158;
      double d5 = d4 + 1.0;
      return 1.0 + d5 * Math.pow(d - 1.0, 3.0) + d4 * Math.pow(d - 1.0, 2.0);
   }

   @Override
   protected void mouseReleased(int i, int i4, int i5) {
      this.mc.player.closeScreen();
      super.mouseReleased(i, i4, i5);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }

}
