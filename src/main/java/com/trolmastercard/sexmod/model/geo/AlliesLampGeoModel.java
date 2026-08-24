package com.trolmastercard.sexmod.model.geo;

import com.trolmastercard.sexmod.item.ItemAlliesLamp;
import com.trolmastercard.sexmod.util.PlayerSkinDownloader;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class AlliesLampGeoModel extends AnimatedGeoModel<ItemAlliesLamp> {
   ResourceLocation cachedLampTexture = null;

   public ResourceLocation getModelLocation(ItemAlliesLamp itemAlliesLamp) {
      return new ResourceLocation("sexmod", "geo/allie/lamp.geo.json");
   }

   public ResourceLocation getTextureLocation(ItemAlliesLamp itemAlliesLamp) {
      if (this.cachedLampTexture != null) {
         return this.cachedLampTexture;
      }

      try {
         Minecraft minecraft = Minecraft.getMinecraft();
         BufferedImage bufferedImage = PlayerSkinDownloader.downloadSkin(minecraft.player.getPersistentID());
         Graphics graphics = bufferedImage.getGraphics();
         graphics.setColor(new Color(185, 254, 255));
         graphics.fillRect(0, 0, 2, 2);
         graphics.setColor(new Color(255, 255, 255));
         graphics.fillRect(2, 0, 1, 2);
         graphics.setColor(new Color(0, 0, 0));
         graphics.fillRect(3, 0, 1, 2);
         this.cachedLampTexture = minecraft.renderEngine.getDynamicTextureLocation("alliesLamp", new DynamicTexture(bufferedImage));
      } catch (IOException iOException2) {
         iOException2.printStackTrace();
         this.cachedLampTexture = new ResourceLocation("sexmod", "textures/entity/allie/lamp.png");
      }

      return this.cachedLampTexture;
   }

   public ResourceLocation getAnimationFileLocation(ItemAlliesLamp itemAlliesLamp) {
      return new ResourceLocation("sexmod", "animations/allie/lamp.animation.json");
   }

}
