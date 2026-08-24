package com.trolmastercard.sexmod;

import java.util.Random;
import net.minecraft.util.math.Vec3d;

public class ModConstants {
   public static final String MODID = "sexmod";
   public static final String MOD_NAME = "Fapcraft";
   public static final String VERSION = "1.1.0";
   public static final String CLIENT_PROXY_CLASS = "com.trolmastercard.sexmod.ClientProxy";
   public static final String COMMON_PROXY_CLASS = "com.trolmastercard.sexmod.CommonProxy";
   public static final Random RANDOM = new Random();
   public static int nextCharacterEditorId = 0;
   public static int nextModelButtonId = 0;
   public static final int COLOR_BLUE = 4674237;
   public static final int COLOR_GREEN = 6281823;
   public static Vec3d cameraPosition = Vec3d.ZERO;
   public static Vec3d prevCameraPosition = Vec3d.ZERO;
}
