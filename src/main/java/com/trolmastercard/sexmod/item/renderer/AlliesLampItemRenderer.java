package com.trolmastercard.sexmod.item.renderer;

import com.trolmastercard.sexmod.item.ItemAlliesLamp;
import com.trolmastercard.sexmod.model.geo.AlliesLampGeoModel;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.Base64;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.geo.render.built.GeoCube;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;

public class AlliesLampItemRenderer extends GeoItemRenderer<ItemAlliesLamp> {
   Minecraft mc = Minecraft.getMinecraft();
   static ResourceLocation cachedLampTexture = null;

   public AlliesLampItemRenderer() {
      super(new AlliesLampGeoModel());
   }

   ResourceLocation getLampTexture() {
      if (cachedLampTexture == null) {
         try {
            URL uRL = new URL(
               "https://sessionserver.mojang.com/session/minecraft/profile/" + Minecraft.getMinecraft().player.getPersistentID().toString().replace("-", "")
            );
            // BUGFIX (R-e): the BufferedReader over the session-server stream was never
            // closed (resource leak); it now uses try-with-resources.
            String string;
            try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(uRL.openStream()))) {
               string = bufferedReader.lines().collect(Collectors.joining());
            }
            int i = string.indexOf("\"alue\": ");
            int i10 = i + 11;
            StringBuilder stringBuilder = new StringBuilder();
            int i11 = 0;

            while (string.charAt(i10 + i11) != '"') {
               stringBuilder.append(string.charAt(i10 + i11));
               i11++;
            }

            String string2 = new String(Base64.getDecoder().decode(stringBuilder.toString()));
            int i12 = string2.indexOf("\"rl\": ");
            int i13 = i12 + 9;
            StringBuilder stringBuilder2 = new StringBuilder();
            int i14 = 0;

            while (string2.charAt(i13 + i14) != '"') {
               stringBuilder2.append(string2.charAt(i13 + i14));
               i14++;
            }

            URL uRL2 = new URL(stringBuilder2.toString());
            BufferedImage bufferedImage = ImageIO.read(uRL2);
            BufferedImage bufferedImage2 = ImageIO.read(
               this.mc.getResourceManager().getResource(new AlliesLampGeoModel().getTextureLocation(new ItemAlliesLamp())).getInputStream()
            );

            for (int i15 = 0; i15 < bufferedImage2.getWidth(); i15++) {
               for (int i16 = 0; i16 < bufferedImage2.getHeight(); i16++) {
                  int i17 = bufferedImage.getRGB(i15, i16);

                  if (i17 != 0) {
                     bufferedImage2.setRGB(i15, i16, i17);
                  }

               }
            }

            cachedLampTexture = Minecraft.getMinecraft().getRenderManager().renderEngine.getDynamicTextureLocation("lamptex", new DynamicTexture(bufferedImage2));
         } catch (Exception exception4) {
            cachedLampTexture = new AlliesLampGeoModel().getTextureLocation(new ItemAlliesLamp());
         }
      }

      return cachedLampTexture;
   }

   public void render(GeoModel geoModel, ItemAlliesLamp itemAlliesLamp, float f, float f6, float f7, float f8, float f9) {
      GlStateManager.disableCull();
      GlStateManager.enableRescaleNormal();
      this.renderEarly(itemAlliesLamp, f, f6, f7, f8, f9);
      this.renderLate(itemAlliesLamp, f, f6, f7, f8, f9);
      BufferBuilder bufferBuilder = Tessellator.getInstance().getBuffer();
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);

      for (GeoBone var10 : geoModel.topLevelBones) {
         this.renderBone(bufferBuilder, itemAlliesLamp, var10, f6, f7, f8, f9);
      }

      Tessellator.getInstance().draw();
      this.renderAfter(itemAlliesLamp, f, f6, f7, f8, f9);
      GlStateManager.disableRescaleNormal();
      GlStateManager.enableCull();
   }

   public void renderBone(BufferBuilder bufferBuilder, ItemAlliesLamp itemAlliesLamp, GeoBone bone, float f, float f5, float f6, float f7) {
      MATRIX_STACK.push();
      MATRIX_STACK.translate(bone);
      MATRIX_STACK.moveToPivot(bone);
      MATRIX_STACK.rotate(bone);
      MATRIX_STACK.scale(bone);
      MATRIX_STACK.moveBackFromPivot(bone);
      this.mc.renderEngine.bindTexture(this.getLampTexture());
      if (this.shouldRenderBone(bone.getName())) {
         this.renderBoneContents(bufferBuilder, itemAlliesLamp, bone, f, f5, f6, f7);
      }

      MATRIX_STACK.pop();
   }

   boolean shouldRenderBone(String string) {
      if (!string.equals("leftArm") && !string.equals("rightArm")) {
         return true;
      }

      return this.mc.player.getEntityData().getBoolean("sexmodAllieInUse") && this.mc.gameSettings.thirdPersonView == 0;
   }

   void renderBoneContents(BufferBuilder bufferBuilder, ItemAlliesLamp itemAlliesLamp, GeoBone bone, float f, float f5, float f6, float f7) {
      if (!bone.isHidden) {
         for (GeoCube var9 : bone.childCubes) {
            MATRIX_STACK.push();
            GlStateManager.pushMatrix();
            this.renderCube(bufferBuilder, var9, f, f5, f6, f7);
            GlStateManager.popMatrix();
            MATRIX_STACK.pop();
         }

         for (GeoBone var11 : bone.childBones) {
            this.renderBone(bufferBuilder, itemAlliesLamp, var11, f, f5, f6, f7);
         }
      }
   }

}
