package com.trolmastercard.sexmod.client.gui;

import com.trolmastercard.sexmod.entity.CharacterType;
import com.trolmastercard.sexmod.entity.GirlEntity;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.network.UpdatePlayerModelPacket;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

public class GenderswapCharacterSelectScreen extends GuiScreen {
   List<EntityLivingBase> characters = new ArrayList<>();
   int selectedIndex = 0;
   static float previewRotation = 0.0F;

   public GenderswapCharacterSelectScreen(HashMap<CharacterType, String> map) {
      this.mc = Minecraft.getMinecraft();

      for (CharacterType var5 : CharacterType.values()) {
         if (var5.isNpcOnly) {
            continue;
         }

         try {
            Constructor constructor = var5.npcClass.getConstructor(World.class);
            GirlEntity girl = (GirlEntity)constructor.newInstance(this.mc.world);
            girl.setRegistered(true);
            this.characters.add(girl);
            String string = (String)map.get(var5);
            if (string != null) {
               girl.applyAppearanceIndices(GirlEntity.decodeAppearanceIndices(string));
            }
         } catch (Exception exception2) {
            exception2.printStackTrace();
         }
      }

      this.characters.add(this.mc.player);
   }

   @Override
   public void drawScreen(int i, int i3, float f) {
      super.drawScreen(i, i3, f);
      this.buttonList.clear();
      drawRotatingEntity(this.width / 2, this.height / 2 + 20, 30, this.characters.get(this.selectedIndex));
      this.buttonList.add(new GuiButton(1, this.width / 2 + 30, this.height / 2 - 10, 20, 20, ">"));
      this.buttonList.add(new GuiButton(2, this.width / 2 - 50, this.height / 2 - 10, 20, 20, "<"));
      this.buttonList.add(new GuiButton(0, this.width / 2 - 30, this.height / 2 + 30, 60, 20, "pick"));
   }

   @Override
   protected void actionPerformed(GuiButton guiButton) {
      // NOTE: action discrimination by displayString is fragile; original behavior preserved.
      if (">".equals(guiButton.displayString)) {
         if (++this.selectedIndex >= this.characters.size()) {
            this.selectedIndex = 0;
         }
      } else if ("<".equals(guiButton.displayString)) {
         if (--this.selectedIndex < 0) {
            this.selectedIndex = this.characters.size() - 1;
         }
      }

      if (guiButton.id == 0) {
           ModNetwork.network.sendToServer((IMessage)new UpdatePlayerModelPacket(CharacterType.ofEntity(this.characters.get(this.selectedIndex))));
           EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
            entityPlayerSP.closeScreen();
            entityPlayerSP.eyeHeight = entityPlayerSP.getDefaultEyeHeight();
            if (!entityPlayerSP.capabilities.allowFlying) {
                entityPlayerSP.capabilities.allowFlying = entityPlayerSP.capabilities.isCreativeMode;
            }

       }
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }

   public static void drawRotatingEntity(int i, int i4, int i5, EntityLivingBase livingBase) {
      float f = livingBase.renderYawOffset;
      float f7 = livingBase.rotationYaw;
      float f8 = livingBase.rotationPitch;
      float f9 = livingBase.prevRotationYawHead;
      float f10 = livingBase.rotationYawHead;

      if (!(livingBase instanceof EntityPlayer)) {
         livingBase.posX = 0.0;
         livingBase.posY = 0.0;
         livingBase.posZ = 0.0;
      }

      livingBase.renderYawOffset = 0.0F;
      livingBase.rotationYaw = 0.0F;
      livingBase.rotationPitch = 0.0F;
      livingBase.prevRotationYawHead = 0.0F;
      livingBase.rotationYawHead = 0.0F;
      float f11 = (float)Minecraft.getDebugFPS();
      if (f11 == 0.0F) {
         f11 = 0.1F;
      }

      previewRotation += 60.0F / f11;
      GlStateManager.enableColorMaterial();
      GlStateManager.pushMatrix();
      GlStateManager.translate((float)i, (float)i4, 50.0F);
      GlStateManager.scale((float)(-i5), (float)i5, (float)i5);
      GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotate(135.0F, 0.0F, 1.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GlStateManager.rotate(-135.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(previewRotation, 0.0F, 1.0F, 0.0F);
      GlStateManager.translate(0.0F, 0.0F, 0.0F);
      RenderManager renderManager = Minecraft.getMinecraft().getRenderManager();
      renderManager.setPlayerViewY(180.0F);
      renderManager.setRenderShadow(false);
      renderManager.renderEntity(livingBase, 0.0, 0.0, 0.0, 0.0F, 1.2345679F, false);
      renderManager.setRenderShadow(true);
      GlStateManager.popMatrix();
      RenderHelper.disableStandardItemLighting();
      GlStateManager.disableRescaleNormal();
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GlStateManager.disableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      livingBase.renderYawOffset = f;
      livingBase.rotationYaw = f7;
      livingBase.rotationPitch = f8;
      livingBase.prevRotationYawHead = f9;
      livingBase.rotationYawHead = f10;
   }

}
