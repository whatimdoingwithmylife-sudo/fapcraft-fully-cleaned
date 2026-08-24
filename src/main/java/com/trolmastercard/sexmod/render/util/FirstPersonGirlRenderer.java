package com.trolmastercard.sexmod.render.util;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.IPlayerOwnedGirl;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.render.GoblinNpcRenderer;
import com.trolmastercard.sexmod.util.MathUtil;
import java.util.ConcurrentModificationException;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.RenderPlayerEvent.Pre;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class FirstPersonGirlRenderer {
   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void renderFirstPersonGirl(RenderWorldLastEvent renderWorldLastEvent) {
      Minecraft minecraft = Minecraft.getMinecraft();

      if (minecraft.gameSettings.thirdPersonView != 0) {
         return;
      }

      // BUG (suspected): minecraft.player is used without a null check here (renderThrownGirl
      // below does check it); RenderWorldLastEvent normally only fires in-game, though.
      UUID uuid = minecraft.player.getPersistentID();
      GirlEntity girl = null;

      try {
         for (GirlEntity var6 : GirlEntity.getAllGirls()) {
            if (var6 == null) {
               continue;
            }

            if (var6.isDead) {
               continue;
            }

            if (!var6.world.isRemote) {
               continue;
            }

            if (!(var6 instanceof IPlayerOwnedGirl)) {
               continue;
            }

            IPlayerOwnedGirl iPlayerOwnedGirl = (IPlayerOwnedGirl)var6;
            if (uuid.equals(iPlayerOwnedGirl.getOwnerUuid())) {
               girl = var6;
               break;
            }
         }
      } catch (ConcurrentModificationException concurrentModificationException6) {
         // BUG (suspected): CME swallowed by ZKM; the girl list is mutated while being iterated.
      }

      if (girl == null) {
         return;
      }

      Render render = minecraft.getRenderManager().getEntityRenderObject(girl);

      if (render == null) {
         return;
      }

      float f = minecraft.player.rotationYaw;
      GoblinNpcRenderer.jiggleAmplitudeZ = (float)((double)minecraft.player.movementInput.moveStrafe * GoblinNpcRenderer.unusedSpawnOffset.x);
      GoblinNpcRenderer.jiggleAmplitudeZ = GoblinNpcRenderer.jiggleAmplitudeZ + -(f - GoblinNpcRenderer.jiggleCache1) * 3.0F;
      GoblinNpcRenderer.jiggleAmplitudeZ = MathUtil.lerp(GoblinNpcRenderer.jiggleCache3, GoblinNpcRenderer.jiggleAmplitudeZ, 0.1F);
      float f3 = -minecraft.player.rotationPitch;
      GoblinNpcRenderer.jiggleAmplitudeX = (float)(
         (double)minecraft.player.movementInput.moveForward * GoblinNpcRenderer.unusedSpawnOffset.z
            + (double)((float)minecraft.player.motionY) * GoblinNpcRenderer.unusedSpawnOffset.y
      );
      GoblinNpcRenderer.jiggleAmplitudeX = GoblinNpcRenderer.jiggleAmplitudeX + -(f3 - GoblinNpcRenderer.jiggleCache2) * 3.0F;
      GoblinNpcRenderer.jiggleAmplitudeX = MathUtil.lerp(GoblinNpcRenderer.jiggleCache4, GoblinNpcRenderer.jiggleAmplitudeX, 0.1F);
      GoblinNpcRenderer.renderGoblinForGui(girl, renderWorldLastEvent.getPartialTicks());
      GoblinNpcRenderer.jiggleCache1 = f;
      GoblinNpcRenderer.jiggleCache3 = GoblinNpcRenderer.jiggleAmplitudeZ;
      GoblinNpcRenderer.jiggleCache2 = f3;
      GoblinNpcRenderer.jiggleCache4 = GoblinNpcRenderer.jiggleAmplitudeX;
      GlStateManager.enableLighting();
      GlStateManager.enableDepth();
      GlStateManager.enableAlpha();
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void renderThrownGirl(RenderWorldLastEvent renderWorldLastEvent) {
      Minecraft minecraft = Minecraft.getMinecraft();
      if (minecraft.player == null) {
         return;
      }

      UUID uUID = minecraft.player.getPersistentID();
      try {
         for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
            if (!girlEntity.world.isRemote) {
               continue;
            }
            if (girlEntity.isDead) {
               continue;
            }
            if (!(girlEntity instanceof IPlayerOwnedGirl)) {
               continue;
            }
            IPlayerOwnedGirl iPlayerOwnedGirl = (IPlayerOwnedGirl)((Object)girlEntity);
            if (girlEntity.getCurrentAction() != SexAction.START_THROWING) continue;
            girlEntity.setRegistered(true);
            // NOTE: GoblinNpcRenderer.GUI_RENDER_YAW is package-private and not accessible
            // from this package, so the literal is used here instead.
            float f = !uUID.equals(iPlayerOwnedGirl.getOwnerUuid()) ? 0.0f : -420.69f;
            minecraft.getRenderManager().renderEntity(girlEntity, 0.0, 0.0, 0.0, f, minecraft.getRenderPartialTicks(), false);
            girlEntity.setRegistered(false);
            return;
         }
      }
      catch (ConcurrentModificationException concurrentModificationException) {
         // BUG (suspected): CME swallowed by ZKM; the girl list is mutated while being iterated.
      }
      GlStateManager.enableLighting();
      GlStateManager.enableDepth();
      GlStateManager.enableAlpha();
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void cancelHandRendering(RenderHandEvent renderHandEvent) {
      Minecraft minecraft = Minecraft.getMinecraft();
      UUID uUID = minecraft.player.getPersistentID();
      try {
         for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
            if (!(girlEntity instanceof IPlayerOwnedGirl)) {
               continue;
            }
            SexAction sexAction = girlEntity.getCurrentAction();
            if (sexAction != SexAction.PICK_UP && sexAction != SexAction.START_THROWING) continue;
            IPlayerOwnedGirl iPlayerOwnedGirl = (IPlayerOwnedGirl)((Object)girlEntity);
            UUID uUID2 = iPlayerOwnedGirl.getOwnerUuid();
            if (!uUID.equals(uUID2)) continue;
            renderHandEvent.setCanceled(true);
            return;

         }
      }
      catch (ConcurrentModificationException concurrentModificationException) {
         // BUG (suspected): CME swallowed by ZKM; the girl list is mutated while being iterated.
      }
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void cancelPlayerRendering(Pre pre) {
      UUID uUID = pre.getEntityPlayer().getPersistentID();

      try {
         for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
            if (!(girlEntity instanceof IPlayerOwnedGirl)) {
               continue;
            }

            IPlayerOwnedGirl iPlayerOwnedGirl = (IPlayerOwnedGirl)girlEntity;
            SexAction sexAction = girlEntity.getCurrentAction();
            if (sexAction != SexAction.PICK_UP && sexAction != SexAction.START_THROWING) {
               continue;
            }

            if (!uUID.equals(iPlayerOwnedGirl.getOwnerUuid())) {
               continue;
            }

            pre.setCanceled(true);
            break;
         }
      } catch (ConcurrentModificationException concurrentModificationException) {
         // BUG (suspected): CME swallowed by ZKM; the girl list is mutated while being iterated.
      }
   }

}
