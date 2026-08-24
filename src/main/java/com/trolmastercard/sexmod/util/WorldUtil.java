package com.trolmastercard.sexmod.util;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import com.trolmastercard.sexmod.ModConstants;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed.EnumPartType;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraft.tileentity.TileEntity;

public class WorldUtil {
   public static float angleDifference(float f, float f6) {
      f = AngleUtil.wrapAngle(f);
      f6 = AngleUtil.wrapAngle(f6);
      float f7 = Math.abs(f - f6);
      float f8 = 360.0F - f7;
      float f9 = Math.min(f7, f8);

      return f > f6 ? -f9 : f9;

   }

   public static Vec3d getLightDirection(EntityLivingBase livingBase, float f) {
      World world2 = livingBase.world;

      if (world2 instanceof DummyWorldClient) {
         return new Vec3d(0.0, 1.0, 0.0);
      }

      BlockPos blockPos = new BlockPos(Math.floor(livingBase.posX), Math.floor(livingBase.posY), Math.floor(livingBase.posZ));
      HashMap<Vec3d, Integer> map = new HashMap<Vec3d, Integer>();
      int i = 0;

      for (int i6 = -1; i6 < 2; i6++) {
         for (int i7 = -1; i7 < 2; i7++) {
            for (int i8 = -1; i8 < 2; i8++) {
               int i9 = world2.getLight(blockPos.add(i6, i7, i8), false);
               map.put(new Vec3d((double)i6, (double)i7, (double)i8), i9);
               if (i9 > i) {
                  i = i9;
               }
            }
         }
      }

      Vec3d vec3d = null;

      for (Entry<Vec3d, Integer> var17 : map.entrySet()) {
         if (var17.getValue() != i) {
            continue;
         }

         if (vec3d != null) {
            vec3d = null;
            break;
         }

         vec3d = var17.getKey();
      }

      if (vec3d == null) {
         vec3d = new Vec3d(0.2, 0.8, 0.0);
      } else {
         vec3d = new Vec3d(vec3d.x, vec3d.y, -vec3d.z);
         float f3 = -MathUtil.lerp(livingBase.prevRenderYawOffset, livingBase.renderYawOffset, f);
         vec3d = VectorUtil.rotateYaw(vec3d, f3);
      }

      return vec3d.normalize();
   }

   public static int findGroundHeight(World world, int i, int i4) {
      HashSet set = Sets.newHashSet(new Block[]{Blocks.GRASS, Blocks.SAND, Blocks.RED_SANDSTONE, Blocks.WATER, Blocks.STONE, Blocks.COBBLESTONE});
      int i5 = world.getHeight();
      boolean flag = false;

      while (true) {
         if (flag || i5-- < 0) {
            return i5;
         }

         Block block = world.getBlockState(new BlockPos(i, i5, i4)).getBlock();
         flag = set.contains(block);
      }
   }

   public static BlockPos getGroundPos(World world, BlockPos blockPos) {
      return new BlockPos(blockPos.getX(), findGroundHeight(world, blockPos.getX(), blockPos.getZ()), blockPos.getZ());
   }

   public static boolean isBed(World world, BlockPos blockPos) {
      return isBed(world, blockPos, null, null, null);
   }

   public static boolean isBed(World world, BlockPos blockPos, Vec3d vec3d, EnumFacing enumFacing, EntityPlayer entityPlayer) {
      IBlockState iBlockState = world.getBlockState(blockPos);
      Block block = iBlockState.getBlock();
      if (block.isBed(iBlockState, world, blockPos, null)) {
         return true;
      }

      TileEntity tileEntity = world.getTileEntity(blockPos);
      if (tileEntity != null) {
         Object object = tileEntity.getDisplayName();
         if (object != null && (object.toString().contains(" bed") || object.toString().contains("bed "))) {
            return true;
         }
      }

      if (enumFacing == null || vec3d == null) {
         return false;
      }

      String string = block.getPickBlock(iBlockState, new RayTraceResult(vec3d, enumFacing), world, blockPos, entityPlayer).getDisplayName().toLowerCase();
      return string.contains(" bed") || string.contains("bed ");
   }

   public static void spawnParticleRing(World world, EnumParticleTypes enumParticleTypes, Vec3d vec3d, int i, double d, double d6) {
      for (int i3 = 0; i3 < i; i3++) {
         float f = (float)i3 / (float)i;
         double d7 = (Math.PI * 2) * (double)f;
         double d8 = Math.sin(d7);
         double d9 = Math.cos(d7);
         d8 *= d;
         d9 *= d;
         world.spawnParticle(enumParticleTypes, vec3d.x + d8, vec3d.y, vec3d.z + d9, 0.0, (double)ModConstants.RANDOM.nextFloat() * d6, 0.0);
      }
   }

   public static BlockPos getBedHeadPos(BlockPos blockPos, IBlockState blockState) {
      ImmutableMap immutableMap = blockState.getProperties();
      EnumFacing facing2 = null;
      EnumPartType enumPartType = null;

      for (Object entryObject : immutableMap.entrySet()) {
         Entry entry = (Entry)entryObject;
         if (entry.getKey() instanceof PropertyDirection) {
            facing2 = (EnumFacing)entry.getValue();
         } else if (entry.getKey() instanceof PropertyEnum) {
            enumPartType = (EnumPartType)entry.getValue();
         }
      }

      if (facing2 == null) {
         System.out.println("bed is fucked up - it has no facing value");
         return null;
      }

      if (enumPartType == null) {
         System.out.println("bed is fucked up - it has no partType value");
         return null;
      }

      BlockPos blockPos2 = null;

      if (enumPartType == EnumPartType.FOOT) {
         if (facing2 == EnumFacing.NORTH) {
            blockPos2 = blockPos.north();
         }

         if (facing2 == EnumFacing.EAST) {
            blockPos2 = blockPos.east();
         }

         if (facing2 == EnumFacing.SOUTH) {
            blockPos2 = blockPos.south();
         }

         if (facing2 == EnumFacing.WEST) {
            blockPos2 = blockPos.west();
         }
      } else {
         if (facing2 == EnumFacing.NORTH) {
            blockPos2 = blockPos.south();
         }

         if (facing2 == EnumFacing.EAST) {
            blockPos2 = blockPos.west();
         }

         if (facing2 == EnumFacing.SOUTH) {
            blockPos2 = blockPos.north();
         }

         if (facing2 == EnumFacing.WEST) {
            blockPos2 = blockPos.east();
         }
      }

      if (blockPos2 == null) {
         System.out.println("bed is fucked up - it appears to be positioned vertically (wtf?)");
         return null;
      } else {
         return blockPos2;
      }

   }

   public static Set<? extends EntityPlayer> getTrackingPlayers(Entity entity) {
      if (entity == null) {
         return Collections.emptySet();
      }

      // BUGFIX (runtime): was a reflective *Compat shim (added for an old stripped dev jar).
      // In production the runtime is SRG-named, so getMethod("getTrackingPlayers") threw
      // NoSuchMethodException and killed every caller (girl chat/interaction radius checks).
      // Direct call compiles fine against real ForgeGradle userdev and reobfs correctly.
      return FMLCommonHandler.instance().getMinecraftServerInstance().getWorld(entity.dimension).getEntityTracker().getTrackingPlayers(entity);
   }

   // BUGFIX (runtime): isBed/getPickBlock were likewise reflective shims that only worked
   // in the dev environment; restored to the original direct calls.
}
