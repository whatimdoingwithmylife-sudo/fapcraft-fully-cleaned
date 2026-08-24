package com.trolmastercard.sexmod.render.util;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class PhysicsParticle {
   public static final float GRAVITY = 9.81F;
   public static final float TIME_STEP = 0.05F;
   public static final float MOTION_SCALE = 0.05F;
   public static final float COLLISION_OFFSET = 0.03F;
   World world;
   Vec3d prevPos;
   Vec3d pos;
   Vec3d velocity;

   public PhysicsParticle(World world2, Vec3d vec3d, Vec3d vec3d2) {
      this.world = world2;
      this.pos = vec3d;
      this.prevPos = vec3d;
      this.velocity = vec3d2;
   }

   public void update() {
      if (Vec3d.ZERO.equals(this.velocity)) {
         this.prevPos = this.pos;
         return;
      }

      this.velocity = new Vec3d(this.velocity.x * 0.95F, (this.velocity.y - 0.49050003F) * 0.95F, this.velocity.z * 0.95F);
      this.prevPos = this.pos;
      this.pos = new Vec3d(this.pos.x + this.velocity.x * 0.05F, this.pos.y + this.velocity.y * 0.05F, this.pos.z + this.velocity.z * 0.05F);
      BlockPos blockPos = new BlockPos(this.prevPos);
      BlockPos blockPos2 = null;

      for (BlockPos var4 : bresenhamLine(new BlockPos(this.prevPos), new BlockPos(this.pos))) {
         if (this.world.getBlockState(var4).getBlock() != Blocks.AIR) {
            blockPos2 = var4;
            break;
         }

         blockPos = var4;
      }

      if (blockPos2 == null) {
         return;
      }

      int i = blockPos2.getX();
      int i7 = blockPos.getX();
      if (i - i7 != 0) {
         double d = (double)Math.max(i, i7);
         double d28 = (this.prevPos.y - this.pos.y) / (this.prevPos.x - this.pos.x);
         double d29 = this.pos.y - d28 * this.pos.x;
         double d30 = d28 * d + d29;
         double d31 = (this.prevPos.z - this.pos.z) / (this.prevPos.x - this.pos.x);
         double d32 = this.pos.z - d31 * this.pos.x;
         double d33 = d31 * d + d32;
         this.pos = new Vec3d(d + (double)(COLLISION_OFFSET * (float)(i > i7 ? -1 : 1)), d30, d33);
         this.velocity = new Vec3d(0.0, 0.0, 0.0);
      } else {
         int i8 = blockPos2.getY();
         int i9 = blockPos.getY();
         if (i8 - i9 != 0) {
            double d35 = (double)Math.max(i8, i9);
            double d36 = (this.prevPos.x - this.pos.x) / (this.prevPos.y - this.pos.y);
            double d37 = this.pos.x - d36 * this.pos.y;
            double d38 = d36 * d35 + d37;
            double d39 = (this.prevPos.z - this.pos.z) / (this.prevPos.y - this.pos.y);
            double d40 = this.pos.z - d39 * this.pos.y;
            double d41 = d39 * d35 + d40;
            this.pos = new Vec3d(d38, d35 + (double)(COLLISION_OFFSET * (float)(i8 > i9 ? -1 : 1)), d41);
            this.velocity = new Vec3d(0.0, 0.0, 0.0);
         } else {
            int i10 = blockPos2.getZ();
            int i11 = blockPos.getZ();
            if (i10 - i11 != 0) {
               double d44 = (double)Math.max(i10, i11);
               double d45 = (this.prevPos.y - this.pos.y) / (this.prevPos.z - this.pos.z);
               double d46 = this.pos.y - d45 * this.pos.z;
               double d47 = d45 * d44 + d46;
               double d48 = (this.prevPos.x - this.pos.x) / (this.prevPos.z - this.pos.z);
               double d49 = this.pos.x - d48 * this.pos.z;
               double d50 = d48 * d44 + d49;
               this.pos = new Vec3d(d50, d47, d44 + (double)(COLLISION_OFFSET * (float)(i10 > i11 ? -1 : 1)));
               this.velocity = new Vec3d(0.0, 0.0, 0.0);
            }
         }
      }
   }

   static List<BlockPos> bresenhamLine(BlockPos blockPos, BlockPos blockPos2) {
      ArrayList<BlockPos> list2 = new ArrayList<>();
      list2.add(blockPos);
      int i = blockPos.getX();
      int i18 = blockPos.getY();
      int i19 = blockPos.getZ();
      int i20 = blockPos2.getX();
      int i21 = blockPos2.getY();
      int i22 = blockPos2.getZ();
      int i23 = Math.abs(i20 - i);
      int i24 = Math.abs(i21 - i18);
      int i25 = Math.abs(i22 - i19);
      byte value2 = (byte)(i < i20 ? 1 : -1);
      byte value3 = (byte)(i18 < i21 ? 1 : -1);
      byte value4 = (byte)(i19 < i22 ? 1 : -1);
      int i26 = Math.max(i23, Math.max(i24, i25));
      int i27 = i;
      int i28 = i18;
      int i29 = i19;
      int i30 = i26 / 2;
      int i31 = i26 / 2;
      int i32 = i26 / 2;

      for (int i33 = 0; i33 < i26; i33++) {
         list2.add(new BlockPos(i27, i28, i29));
         i30 -= i23;
         i31 -= i24;
         i32 -= i25;
         if (i30 < 0) {
            i27 += value2;
            i30 += i26;
         } else if (i31 < 0) {
            i28 += value3;
            i31 += i26;
         } else if (i32 < 0) {
            i29 += value4;
            i32 += i26;
         }
      }

      list2.add(blockPos2);
      return list2;
   }

}
