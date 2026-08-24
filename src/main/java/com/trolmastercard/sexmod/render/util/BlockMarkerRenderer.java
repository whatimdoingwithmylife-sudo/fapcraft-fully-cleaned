package com.trolmastercard.sexmod.render.util;

import com.trolmastercard.sexmod.ModConstants;
import com.trolmastercard.sexmod.item.ItemDragonStaff;
import com.trolmastercard.sexmod.util.MathUtil;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockChest;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class BlockMarkerRenderer {
   static final Vec3i DEFAULT_COLOR = new Vec3i(255, 0, 0);
   static final Vec3i CHEST_COLOR = new Vec3i(0, 255, 0);
   static final Vec3i BED_COLOR = new Vec3i(0, 0, 255);
   static final ResourceLocation MARK_TEXTURE = new ResourceLocation("sexmod", "textures/mark.png");
   static HashSet<BlockPos> markedBlocks = new HashSet<>();
   static Minecraft mc = Minecraft.getMinecraft();
   static TextureManager textureManager = Minecraft.getMinecraft().getTextureManager();

   public static void clearMarkers() {
      markedBlocks.clear();
   }

   public static boolean isMarked(BlockPos blockPos) {
      return markedBlocks.contains(blockPos);
   }

   public static void renderMarkers() {
      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferBuilder = tessellator.getBuffer();
      Vec3d vec3d = MathUtil.lerp(ModConstants.prevCameraPosition, ModConstants.cameraPosition, (double)mc.getRenderPartialTicks());
      GlStateManager.pushMatrix();
      GlStateManager.disableCull();
      GlStateManager.disableDepth();
      textureManager.bindTexture(MARK_TEXTURE);
      GlStateManager.translate(-vec3d.x, -vec3d.y, -vec3d.z);
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);

      try {
         for (BlockPos var4 : markedBlocks) {
            Vec3i vec3i = getColorForBlock(var4);
            drawMarkerBox(bufferBuilder, var4, vec3i.getX(), vec3i.getY(), vec3i.getZ());
         }
      } catch (ConcurrentModificationException concurrentModificationException) {
         // BUG (suspected): CME swallowed by ZKM; markedBlocks is mutated from another thread/path
         // while being iterated here.
      }

      tessellator.draw();
      GlStateManager.enableDepth();
      GlStateManager.enableCull();
      GlStateManager.popMatrix();
   }

   static Vec3i getColorForBlock(BlockPos blockPos) {
      Block block = Minecraft.getMinecraft().world.getBlockState(blockPos).getBlock();

      if (block instanceof BlockBed) {
         return BED_COLOR;
      }

      if (block instanceof BlockChest) {
         return CHEST_COLOR;
      }

      return DEFAULT_COLOR;
   }

   static void drawMarkerBox(BufferBuilder bufferBuilder, BlockPos blockPos, int i, int i4, int i5) {
      bufferBuilder.pos((double)blockPos.getX(), (double)(blockPos.getY() + 1), (double)blockPos.getZ()).tex(0.0, 1.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)(1 + blockPos.getX()), (double)(blockPos.getY() + 1), (double)blockPos.getZ()).tex(1.0, 1.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)(1 + blockPos.getX()), (double)blockPos.getY(), (double)blockPos.getZ()).tex(1.0, 0.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ()).tex(0.0, 0.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)blockPos.getX(), (double)(blockPos.getY() + 1), (double)(1 + blockPos.getZ())).tex(0.0, 1.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)(1 + blockPos.getX()), (double)(blockPos.getY() + 1), (double)(1 + blockPos.getZ())).tex(1.0, 1.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)(1 + blockPos.getX()), (double)blockPos.getY(), (double)(1 + blockPos.getZ())).tex(1.0, 0.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)blockPos.getX(), (double)blockPos.getY(), (double)(1 + blockPos.getZ())).tex(0.0, 0.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)(1 + blockPos.getX()), (double)(blockPos.getY() + 1), (double)blockPos.getZ()).tex(0.0, 1.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)(1 + blockPos.getX()), (double)(blockPos.getY() + 1), (double)(1 + blockPos.getZ())).tex(1.0, 1.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)(1 + blockPos.getX()), (double)blockPos.getY(), (double)(1 + blockPos.getZ())).tex(1.0, 0.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)(1 + blockPos.getX()), (double)blockPos.getY(), (double)blockPos.getZ()).tex(0.0, 0.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)blockPos.getX(), (double)(blockPos.getY() + 1), (double)blockPos.getZ()).tex(0.0, 1.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)blockPos.getX(), (double)(blockPos.getY() + 1), (double)(1 + blockPos.getZ())).tex(1.0, 1.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)blockPos.getX(), (double)blockPos.getY(), (double)(1 + blockPos.getZ())).tex(1.0, 0.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ()).tex(0.0, 0.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)blockPos.getX(), (double)blockPos.getY(), (double)(1 + blockPos.getZ())).tex(0.0, 1.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)(1 + blockPos.getX()), (double)blockPos.getY(), (double)(1 + blockPos.getZ())).tex(1.0, 1.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)(1 + blockPos.getX()), (double)blockPos.getY(), (double)blockPos.getZ()).tex(1.0, 0.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ()).tex(0.0, 0.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)blockPos.getX(), (double)(blockPos.getY() + 1), (double)(1 + blockPos.getZ())).tex(0.0, 1.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)(1 + blockPos.getX()), (double)(blockPos.getY() + 1), (double)(1 + blockPos.getZ())).tex(1.0, 1.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)(1 + blockPos.getX()), (double)(blockPos.getY() + 1), (double)blockPos.getZ()).tex(1.0, 0.0).color(i, i4, i5, 255).endVertex();
      bufferBuilder.pos((double)blockPos.getX(), (double)(blockPos.getY() + 1), (double)blockPos.getZ()).tex(0.0, 0.0).color(i, i4, i5, 255).endVertex();
   }

   public static void addMarkers(HashSet<BlockPos> set) {
      markedBlocks.addAll(set);
   }

   public static void removeMarkers(HashSet<BlockPos> set) {
      markedBlocks.removeAll(set);
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent renderWorldLastEvent) {
      GlStateManager.enableColorMaterial();
      GL11.glDisable(2896);
      ItemStack itemStack = mc.player.getHeldItem(EnumHand.MAIN_HAND);
      if (itemStack.getItem() != ItemDragonStaff.INSTANCE) {
         itemStack = mc.player.getHeldItem(EnumHand.OFF_HAND);
      }

      if (itemStack.getItem() == ItemDragonStaff.INSTANCE) {
         renderMarkers();
      }

      GlStateManager.enableLighting();
      GlStateManager.enableDepth();
      GlStateManager.enableAlpha();
      GL11.glEnable(2896);
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onClientTick(ClientTickEvent clientTickEvent) {
      if (clientTickEvent.phase == Phase.START) {
         return;
      }

      EntityPlayerSP playerSp = Minecraft.getMinecraft().player;

      if (playerSp == null) {
         return;
      }

      ModConstants.prevCameraPosition = ModConstants.cameraPosition;
      ModConstants.cameraPosition = playerSp.getPositionVector();
   }

}
