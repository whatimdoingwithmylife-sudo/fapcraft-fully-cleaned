package com.trolmastercard.sexmod.item.renderer;

import com.trolmastercard.sexmod.entity.galath.GalathOwnershipData;
import com.trolmastercard.sexmod.item.ItemGalathCoin;
import com.trolmastercard.sexmod.model.geo.GalathCoinGeoModel;
import com.trolmastercard.sexmod.util.FloatVec3;
import com.trolmastercard.sexmod.util.MathUtil;
import javax.vecmath.Vector4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.geo.render.built.GeoCube;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.geo.render.built.GeoQuad;
import software.bernie.geckolib3.geo.render.built.GeoVertex;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;
import javax.vecmath.Tuple3f;
import javax.vecmath.Tuple4f;
import javax.vecmath.Vector3f;
import net.minecraft.nbt.NBTTagCompound;

public class GalathCoinItemRenderer extends GeoItemRenderer<ItemGalathCoin> {
   public static final FloatVec3 IDLE_COLOR = new FloatVec3(0.84705883F, 0.11764706F, 0.35686275F);
   public static final FloatVec3 SUMMONED_COLOR = new FloatVec3(0.44705883F, 0.44705883F, 0.44705883F);
   public static final float FULL_BRIGHTNESS = 240.0F;
   public static final float DIM_BRIGHTNESS = 120.0F;
   static final float IDLE_PULSE_SPEED = 0.05F;
   static final Minecraft mc = Minecraft.getMinecraft();
   boolean renderingPentagram = false;
   FloatVec3 pentagramColor;

   public GalathCoinItemRenderer() {
      super(new GalathCoinGeoModel());
   }

   public void render(GeoModel geoModel, ItemGalathCoin itemGalathCoin, float f, float f7, float f8, float f9, float f10) {
      GlStateManager.disableCull();
      GlStateManager.enableRescaleNormal();
      BufferBuilder bufferBuilder = Tessellator.getInstance().getBuffer();
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
      GeoBone bone = null;
      this.renderingPentagram = false;
      GeoBone bone2 = geoModel.topLevelBones.get(0);
      MATRIX_STACK.push();
      MATRIX_STACK.translate(bone2);
      MATRIX_STACK.moveToPivot(bone2);
      MATRIX_STACK.rotate(bone2);
      MATRIX_STACK.scale(bone2);
      MATRIX_STACK.moveBackFromPivot(bone2);

      for (GeoBone var12 : bone2.childBones) {
         if ("pentagram".equals(var12.getName())) {
            bone = var12;
         } else {
            this.renderRecursively(bufferBuilder, var12, f7, f8, f9, f10);
         }
      }

      Tessellator.getInstance().draw();
      float f11 = this.getPentagramBrightness(f);

      this.pentagramColor = this.getPentagramColor();
      if (!GalathOwnershipData.galathSummoned) {
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, f11, f11);
         GL11.glDisable(2896);
      }

      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      this.renderingPentagram = true;
      this.renderRecursively(bufferBuilder, bone, f7, f8, f9, f10);
      Tessellator.getInstance().draw();
      GL11.glEnable(2896);
      MATRIX_STACK.pop();
      GlStateManager.disableRescaleNormal();
      GlStateManager.enableCull();
      GlStateManager.resetColor();
   }

   float getPentagramBrightness(float f) {
      if (GalathCoinItemRenderer.mc.player.getHeldItemMainhand() != this.currentItemStack && GalathCoinItemRenderer.mc.player.getHeldItemOffhand() != this.currentItemStack) {
         return this.getIdleBrightness(f);
      }

      long l = System.currentTimeMillis();
       NBTTagCompound nBTTagCompound = GalathCoinItemRenderer.mc.player.getEntityData();
       long l2 = nBTTagCompound.getLong("sexmod:galath_coin_activation_time");
       long l3 = nBTTagCompound.getLong("sexmod:galath_coin_deactivation_time");
        if (l2 != 0L) {
            return this.getActivatingBrightness(l, l2, f);
        }

        if (l3 != 0L) {
            return this.getDeactivatingBrightness(l, l3, f);
        }

        if (GalathOwnershipData.galathSummoned) {
            return 120.0f;
        }

       return this.getIdleBrightness(f);
   }

   float getDeactivatingBrightness(long l, long l3, float f) {
      float f3 = (float)(l - l3);

      if (f3 < 1000.0F) {
         return 120.0F;
      }

      return f3 <= 3000.0F ? MathUtil.lerp(120.0F, 240.0F, (f3 - 1000.0F) / 2000.0F) : 240.0F;

   }

   float getActivatingBrightness(long l, long l3, float f) {
      float f3 = (float)(l - l3);

      if (f3 < 1000.0F) {
         return 240.0F;
      }

      return f3 <= 3000.0F ? MathUtil.lerp(240.0F, 120.0F, (f3 - 1000.0F) / 2000.0F) : 120.0F;

   }

   FloatVec3 getPentagramColor() {
      if (GalathCoinItemRenderer.mc.player.getHeldItemMainhand() != this.currentItemStack && GalathCoinItemRenderer.mc.player.getHeldItemOffhand() != this.currentItemStack) {
         return IDLE_COLOR;
      }

      long l = System.currentTimeMillis();
       NBTTagCompound nBTTagCompound = GalathCoinItemRenderer.mc.player.getEntityData();
       long l2 = nBTTagCompound.getLong("sexmod:galath_coin_activation_time");
       long l3 = nBTTagCompound.getLong("sexmod:galath_coin_deactivation_time");
        if (l2 != 0L) {
            return this.getActivatingColor(l2, l);
        }

        if (l3 != 0L) {
            return this.getDeactivatingColor(l3, l);
        }

        if (GalathOwnershipData.galathSummoned) {
            return SUMMONED_COLOR;
        }

       return IDLE_COLOR;
   }

   FloatVec3 getDeactivatingColor(long l, long l3) {
      float f = (float)(l3 - l);

      if (f < 1000.0F) {
         return SUMMONED_COLOR;
      }

      if (f <= 3000.0F) {
         return MathUtil.lerp(SUMMONED_COLOR, IDLE_COLOR, (double)((f - 1000.0F) / 2000.0F));
      }

      return IDLE_COLOR;
   }

   FloatVec3 getActivatingColor(long l, long l3) {
      float f = (float)(l3 - l);

      if (f < 1000.0F) {
         return IDLE_COLOR;
      }

      if (f <= 3000.0F) {
         return MathUtil.lerp(IDLE_COLOR, SUMMONED_COLOR, (double)((f - 1000.0F) / 2000.0F));
      }

      return SUMMONED_COLOR;
   }

   float getIdleBrightness(float f) {
      return (float)(60.0 * Math.sin((double)(((float)mc.player.ticksExisted + f) * 0.05F)) + 180.0);
   }

   void renderPentagramCube(BufferBuilder bufferBuilder, GeoCube cube) {
      for (GeoQuad var6 : cube.quads) {
         if (var6 == null) {
            continue;
         }

         for (GeoVertex var10 : var6.vertices) {
            Vector4f vector4f = new Vector4f(var10.position.getX(), var10.position.getY(), var10.position.getZ(), 1.0F);
            MATRIX_STACK.getModelMatrix().transform(vector4f);
            bufferBuilder.pos((double)vector4f.getX(), (double)vector4f.getY(), (double)vector4f.getZ())
               .tex((double)var10.textureU, (double)var10.textureV)
               .color(this.pentagramColor.x, this.pentagramColor.y, this.pentagramColor.z, 1.0F)
               .endVertex();
         }
      }
   }

   @Override
   public void renderCube(BufferBuilder bufferBuilder, GeoCube geoCube, float f, float f2, float f3, float f4) {
        MATRIX_STACK.moveToPivot(geoCube);
        MATRIX_STACK.rotate(geoCube);
        MATRIX_STACK.moveBackFromPivot(geoCube);
        if (this.renderingPentagram) {
            this.renderPentagramCube(bufferBuilder, geoCube);
            return;
        }

       for (GeoQuad geoQuad : geoCube.quads) {
           if (geoQuad == null) {
               continue;
           }

           Vector3f vector3f = new Vector3f((float)geoQuad.normal.getX(), (float)geoQuad.normal.getY(), (float)geoQuad.normal.getZ());
           MATRIX_STACK.getNormalMatrix().transform((Tuple3f)vector3f);
           if (geoCube.size.y == 0.0f || geoCube.size.z == 0.0f) {
              if (vector3f.getX() < 0.0f) {
                 vector3f.x *= -1.0f;
              }
           }

           if (geoCube.size.x == 0.0f || geoCube.size.z == 0.0f) {
              if (vector3f.getY() < 0.0f) {
                 vector3f.y *= -1.0f;
              }
           }

           if (geoCube.size.x == 0.0f || geoCube.size.y == 0.0f) {
              if (vector3f.getZ() < 0.0f) {
                 vector3f.z *= -1.0f;
              }
           }

           for (GeoVertex geoVertex : geoQuad.vertices) {
               Vector4f vector4f = new Vector4f(geoVertex.position.getX(), geoVertex.position.getY(), geoVertex.position.getZ(), 1.0f);
               MATRIX_STACK.getModelMatrix().transform((Tuple4f)vector4f);
               bufferBuilder.pos(vector4f.getX(), vector4f.getY(), vector4f.getZ()).tex(geoVertex.textureU, geoVertex.textureV).color(f, f2, f3, f4).normal(vector3f.getX(), vector3f.getY(), vector3f.getZ()).endVertex();
           }
       }
   }

}
