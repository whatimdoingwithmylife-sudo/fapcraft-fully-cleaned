package com.trolmastercard.sexmod.util;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.Base64;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class PlayerSkinDownloader {
   public static final int MAX_ATTEMPTS = 3;

   @SideOnly(Side.CLIENT)
   public static BufferedImage downloadSkin(UUID uuid) throws IOException {
      try {
         URL uRL = new URL("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid.toString().replace("-", ""));
         // BUGFIX (R-e): the BufferedReader over the session-server stream was never
         // closed (resource leak); it now uses try-with-resources.
         String string;
         try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(uRL.openStream()))) {
            string = bufferedReader.lines().collect(Collectors.joining());
         }
         int i = string.indexOf("\"alue\": ");
         int i7 = i + 11;
         StringBuilder stringBuilder = new StringBuilder();
         int i8 = 0;

         while (string.charAt(i7 + i8) != '"') {
            stringBuilder.append(string.charAt(i7 + i8));
            i8++;
         }

         String string2 = new String(Base64.getDecoder().decode(stringBuilder.toString()));
         int i9 = string2.indexOf("\"rl\": ");
         int i10 = i9 + 9;
         StringBuilder stringBuilder2 = new StringBuilder();
         int i11 = 0;

         while (string2.charAt(i10 + i11) != '"') {
            stringBuilder2.append(string2.charAt(i10 + i11));
            i11++;
         }

         // BUG (suspected): the skin URL is taken verbatim from the (base64-decoded)
         // session-server profile response and opened without any validation, so a
         // compromised/MITM'd profile endpoint could steer this request anywhere.
         URL uRL2 = new URL(stringBuilder2.toString());
         return ImageIO.read(uRL2);
      } catch (Exception exception3) {
         return ImageIO.read(
            Minecraft.getMinecraft().getResourceManager().getResource(new ResourceLocation("sexmod", "textures/player/steve.png")).getInputStream()
         );
      }
   }

}
