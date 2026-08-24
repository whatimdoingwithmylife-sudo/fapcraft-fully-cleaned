package com.trolmastercard.sexmod.render.util;

import com.trolmastercard.sexmod.ModConstants;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.util.MathUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.Vec3d;

public class CumTrail {
   static final int DEFAULT_MAX_PARTICLES = 30;
   static final int SPAWN_BATCH_SIZE = 6;
   static final int PARTICLES_PER_TICK = 6;
   static final float DEFAULT_SPREAD = 0.15F;
   List<PhysicsParticle> particles = new ArrayList<>();
   final int maxParticles;
   final VelocitySupplier velocitySupplier;
   final PositionSupplier positionSupplier;
   final GirlEntity girl;
   final float spread;
   final float maxSegmentDistance;

   public CumTrail(int i, VelocitySupplier velocitySupplier2, PositionSupplier positionSupplier2, GirlEntity girl2, float f, float f3) {
      this.maxParticles = i;
      this.velocitySupplier = velocitySupplier2;
      this.positionSupplier = positionSupplier2;
      this.girl = girl2;
      this.spread = f;
      this.maxSegmentDistance = f3;
   }

   void render(Minecraft minecraft, Tessellator tessellator, BufferBuilder bufferBuilder, float f) {
      if (this.particles.size() < this.maxParticles) {
         for (int i = 0; i < 6; i++) {
            Vec3d vec3d = this.velocitySupplier.getVelocity(this.girl);
            this.particles
               .add(
                  new PhysicsParticle(
                     minecraft.world,
                     this.positionSupplier.getPosition(this.girl),
                     new Vec3d(
                        vec3d.x + (double)((ModConstants.RANDOM.nextFloat() * 2.0F - 1.0F) * this.spread),
                        vec3d.y + (double)((ModConstants.RANDOM.nextFloat() * 2.0F - 1.0F) * this.spread),
                        vec3d.z + (double)((ModConstants.RANDOM.nextFloat() * 2.0F - 1.0F) * this.spread)
                     )
                  )
               );
         }
      }

      GlStateManager.disableCull();
      GlStateManager.disableAlpha();
      Vec3d vec3d2 = MathUtil.lerp(
         new Vec3d(minecraft.player.lastTickPosX, minecraft.player.lastTickPosY, minecraft.player.lastTickPosZ), minecraft.player.getPositionVector(), (double)f
      );
      bufferBuilder.begin(9, DefaultVertexFormats.POSITION_COLOR);
      this.sortParticles();
      Vec3d vec3d3 = null;

      for (PhysicsParticle var8 : this.particles) {
         Vec3d vec3d4 = MathUtil.lerp(var8.prevPos, var8.pos, (double)f);
         if (vec3d3 == null) {
            vec3d3 = vec3d4;
         }

         if (vec3d3.distanceTo(vec3d4) > (double)this.maxSegmentDistance) {
            tessellator.draw();
            bufferBuilder.begin(9, DefaultVertexFormats.POSITION_COLOR);
         }

         bufferBuilder.pos(vec3d4.x - vec3d2.x, vec3d4.y - vec3d2.y, vec3d4.z - vec3d2.z).color(255, 255, 255, 255).endVertex();
         vec3d3 = vec3d4;
      }

      tessellator.draw();
      GlStateManager.enableCull();
   }

   void update() {
      for (PhysicsParticle var2 : this.particles) {
         var2.update();
      }
   }

   void sortParticles() {
      if (this.particles.isEmpty() || this.particles.size() <= 1) {
         return;
      }

      for (int i = 1; i < this.particles.size(); ++i) {
         PhysicsParticle physicsParticle = this.particles.get(i);
         Vec3d vec3d = physicsParticle.pos;
         int n = i - 1;
         while (n >= 0 && vec3d.distanceTo(this.particles.get(n).pos) < vec3d.distanceTo(this.particles.get(n + 1).pos)) {
            this.particles.set(n + 1, this.particles.get(n));
            --n;
         }

         this.particles.set(n + 1, physicsParticle);
      }
   }

}
