package com.trolmastercard.sexmod.util;

import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.math.BlockPos;
import java.util.ArrayList;

public class PathUtils {
   public static BlockPos getPathTarget(Path path) {
      if (path == null) {
         return BlockPos.ORIGIN;
      }

      PathPoint pathPoint = path.getFinalPathPoint();

      if (pathPoint == null) {
         return BlockPos.ORIGIN;
      }

      return new BlockPos(pathPoint.x, pathPoint.y, pathPoint.z);
   }

   public static BlockPos getNavigationTarget(EntityLiving living) {
      PathNavigate navigator = living.getNavigator();
      Path path = navigator.getPath();
      return getPathTarget(path);
   }

   public static boolean pathContainsAny(Path path, BlockPos[] blockPosArray) {
       int n = path.getCurrentPathLength();
       ArrayList<PathPoint> arrayList = new ArrayList<PathPoint>();
        for (int i = 0; i < n; ++i) {
            arrayList.add(path.getPathPointFromIndex(i));
        }

       for (PathPoint pathPoint : arrayList) {
           for (BlockPos blockPos : blockPosArray) {
              if (pathPoint.x == blockPos.getX() && pathPoint.y == blockPos.getY() && pathPoint.z == blockPos.getZ()) {
                 return true;
              }
           }
       }
       return false;
   }

}
