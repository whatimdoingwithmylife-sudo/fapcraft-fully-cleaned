package com.trolmastercard.sexmod.render.util;

import net.minecraft.client.particle.ParticleDragonBreath;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class MagicParticle extends ParticleDragonBreath {
   public static final float DEFAULT_SCALE = 0.2F;
   public static final float LARGE_SCALE = 0.5F;
   public static float baseScale = 0.2F;

   public MagicParticle(World world, double d, double d4, double d5) {
      super(world, d, d4, d5, 0.0, 0.0, 0.0);
   }

   @Override
   public void renderParticle(BufferBuilder bufferBuilder, Entity entity, float f, float f20, float f21, float f22, float f23, float f24) {
      this.particleScale = baseScale;
      float f25 = (float)this.particleTextureIndexX / 16.0F;
      float f26 = f25 + 0.0624375F;
      float f27 = (float)this.particleTextureIndexY / 16.0F;
      float f28 = f27 + 0.0624375F;
      float f29 = 0.1F * this.particleScale;
      if (this.particleTexture != null) {
         f25 = this.particleTexture.getMinU();
         f26 = this.particleTexture.getMaxU();
         f27 = this.particleTexture.getMinV();
         f28 = this.particleTexture.getMaxV();
      }

      float f30 = (float)(this.prevPosX + (this.posX - this.prevPosX) * (double)f - interpPosX);
      float f31 = (float)(this.prevPosY + (this.posY - this.prevPosY) * (double)f - interpPosY);
      float f32 = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * (double)f - interpPosZ);
      int i = this.getBrightnessForRender(f);
      int i5 = i >> 16 & 65535;
      int i6 = i & 65535;
      Vec3d[] vec3dArray = new Vec3d[]{
         new Vec3d((double)(-f20 * f29 - f23 * f29), (double)(-f21 * f29), (double)(-f22 * f29 - f24 * f29)),
         new Vec3d((double)(-f20 * f29 + f23 * f29), (double)(f21 * f29), (double)(-f22 * f29 + f24 * f29)),
         new Vec3d((double)(f20 * f29 + f23 * f29), (double)(f21 * f29), (double)(f22 * f29 + f24 * f29)),
         new Vec3d((double)(f20 * f29 - f23 * f29), (double)(-f21 * f29), (double)(f22 * f29 - f24 * f29))
      };
      if (this.particleAngle != 0.0F) {
         float f33 = this.particleAngle + (this.particleAngle - this.prevParticleAngle) * f;
         float f34 = MathHelper.cos(f33 * 0.5F);
         float f35 = MathHelper.sin(f33 * 0.5F) * (float)cameraViewDir.x;
         float f36 = MathHelper.sin(f33 * 0.5F) * (float)cameraViewDir.y;
         float f37 = MathHelper.sin(f33 * 0.5F) * (float)cameraViewDir.z;
         Vec3d vec3d = new Vec3d((double)f35, (double)f36, (double)f37);
         for (int i7 = 0; i7 < 4; i7++) {
            vec3dArray[i7] = vec3d.scale(2.0 * vec3dArray[i7].dotProduct(vec3d))
               .add(vec3dArray[i7].scale((double)(f34 * f34) - vec3d.dotProduct(vec3d)))
               .add(vec3d.crossProduct(vec3dArray[i7]).scale((double)(2.0F * f34)));
         }

      }

      bufferBuilder.pos((double)f30 + vec3dArray[0].x, (double)f31 + vec3dArray[0].y, (double)f32 + vec3dArray[0].z)
         .tex((double)f26, (double)f28)
         .color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha)
         .lightmap(i5, i6)
         .endVertex();
      bufferBuilder.pos((double)f30 + vec3dArray[1].x, (double)f31 + vec3dArray[1].y, (double)f32 + vec3dArray[1].z)
         .tex((double)f26, (double)f27)
         .color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha)
         .lightmap(i5, i6)
         .endVertex();
      bufferBuilder.pos((double)f30 + vec3dArray[2].x, (double)f31 + vec3dArray[2].y, (double)f32 + vec3dArray[2].z)
         .tex((double)f25, (double)f27)
         .color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha)
         .lightmap(i5, i6)
         .endVertex();
      bufferBuilder.pos((double)f30 + vec3dArray[3].x, (double)f31 + vec3dArray[3].y, (double)f32 + vec3dArray[3].z)
         .tex((double)f25, (double)f28)
         .color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha)
         .lightmap(i5, i6)
         .endVertex();
   }

}
