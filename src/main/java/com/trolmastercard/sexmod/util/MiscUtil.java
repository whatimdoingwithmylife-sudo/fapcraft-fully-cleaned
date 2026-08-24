package com.trolmastercard.sexmod.util;

import com.trolmastercard.sexmod.ModConstants;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.util.Random;
import java.util.UUID;
import net.minecraft.util.math.Vec3d;

public class MiscUtil {
   public static float angleDifference(double d, double d4) {
      d = (d + (Math.PI * 2)) % (Math.PI * 2);
      d4 = (d4 + (Math.PI * 2)) % (Math.PI * 2);
      double d5 = d4 - d;

      while (d5 < -Math.PI) {
         d5 += Math.PI * 2;
      }

      while (d5 >= Math.PI) {
         d5 -= Math.PI * 2;
      }

      return (float)d5;
   }

   public static YawPitch getLookAngles(Vec3d vec3d, Vec3d vec3d2) {
      Vec3d vec3d3 = vec3d2.subtract(vec3d).normalize();
      return new YawPitch((float)Math.atan2(vec3d3.x, vec3d3.z), (float)Math.atan2(vec3d3.y, Math.sqrt(vec3d3.x * vec3d3.x + vec3d3.z * vec3d3.z)));
   }

   public static void copyToClipboard(String string) {
      Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
      StringSelection stringSelection = new StringSelection(string);
      clipboard.setContents(stringSelection, null);
   }

   public static String capitalize(String string) {
      if (string == null || string.isEmpty()) {
         return string;
      }

      return Character.toUpperCase(string.charAt(0)) + string.substring(1).toLowerCase();
   }

   public static boolean isInRange(double d, double d4, double d5) {
      if (d < d4) {
         return false;
      }

      return !(d >= d5);

   }

   public static int weightedRandomInt(int i) {
      if (i <= 0) {
         return i;
      }

      Random random = new Random();
      int i7 = 0;

      for (int i8 = 0; i8 <= i; i8++) {
         i7 += i8;
      }

      int i9 = random.nextInt(i7) + 1;
      int i10 = 0;

      for (int i11 = 0; i11 <= i; i11++) {
         i10 += i11;

         if (i10 >= i9) {
            return i11;
         }

      }

      return i;
   }

   public static int randomSign() {
      if (ModConstants.RANDOM.nextBoolean()) {
         return 1;
      }

      return -1;
   }

   public static float clamp(float f, float f4, float f5) {
      return Math.max(f4, Math.min(f5, f));
   }

   public static double clamp(double d, double d4, double d5) {
      return Math.max(d4, Math.min(d5, d));
   }

   public static float randomFloat(float f, boolean bl) {
      Random random = new Random();
      float f2 = random.nextFloat() * f;
      int n = bl && random.nextBoolean() ? -1 : 1;
      return f2 * (float)n;
   }

   public static float approach(float f, float f2, float f3) {
      if (Math.abs(f - f2) <= f3) {
         return f;
      }

      if (Math.abs(f) < Math.abs(f2)) {
         return f2 > 0.0f ? f2 - f3 : f2 + f3;
      }

      return f > 0.0f ? f - f3 : f + f3;
   }

   public static int roundToInt(double d) {
      return Math.round((float)d);
   }

   public static void runDelayedAsync(int i, Runnable runnable) {
      String string = UUID.randomUUID().toString();
      Runnable runnable2 = () -> {
         try {
            Thread.sleep((long)i);
         } catch (Exception var3x) {
            var3x.printStackTrace();
         }

         runnable.run();
      };
      String string2 = ThreadSideDetector.isServerThread() ? "server sexmod thread " : "client sexmod thread ";
      new Thread(runnable2, string2 + string).start();
   }

}
