package com.trolmastercard.sexmod.render.util;

import com.trolmastercard.sexmod.entity.GirlEntity;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class CumTrailRenderer {
   static final ResourceLocation TEXTURE = new ResourceLocation("sexmod", "textures/cummy.png");
   static Minecraft mc = Minecraft.getMinecraft();
   static List<CumTrail> trails = new ArrayList<>();

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent renderWorldLastEvent) {
      mc.renderEngine.bindTexture(TEXTURE);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferBuilder = tessellator.getBuffer();
      float f = renderWorldLastEvent.getPartialTicks();

      GlStateManager.disableLighting();
      GlStateManager.enableAlpha();
      if (mc.player == null) {
         return;
      }

      for (CumTrail var6 : trails) {
         var6.render(mc, tessellator, bufferBuilder, f);
      }

      GlStateManager.enableDepth();
      GlStateManager.enableLighting();
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onClientTick(ClientTickEvent clientTickEvent) {
      if (clientTickEvent.phase == Phase.END) {
         return;
      }

      for (CumTrail var3 : trails) {
         var3.update();
      }
   }

   public static void addTrail(CumTrail cumTrail) {
      trails.add(cumTrail);
   }

   public static void addTrail(int i, VelocitySupplier velocitySupplier, PositionSupplier positionSupplier, GirlEntity girl, float f, float f3) {
      trails.add(new CumTrail(i, velocitySupplier, positionSupplier, girl, f, f3));
   }

   public static void removeTrailsFor(@Nonnull GirlEntity girl2) {
      trails.removeIf(var3 -> var3.girl.getGirlUuid().equals(girl2.getGirlUuid()));
   }

}
