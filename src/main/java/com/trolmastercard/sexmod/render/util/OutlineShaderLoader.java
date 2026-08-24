package com.trolmastercard.sexmod.render.util;

import com.google.gson.JsonSyntaxException;
import com.trolmastercard.sexmod.Main;
import com.trolmastercard.sexmod.entity.GirlEntity;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.client.shader.ShaderLinkHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.ClientRegistry;

public class OutlineShaderLoader {
   public static ShaderGroup shaderGroup;
   static final ResourceLocation SHADER_LOCATION = new ResourceLocation("sexmod", "shaders/post/outline.json");
   static Framebuffer framebuffer;

   public static void loadOutlineShader() {
      Minecraft minecraft = Minecraft.getMinecraft();

      if (!OpenGlHelper.shadersSupported) {
         Main.LOGGER.warn("Shaders not supported");
         return;
      }

      if (ShaderLinkHelper.getStaticShaderLinkHelper() == null) {
         ShaderLinkHelper.setNewStaticShaderLinkHelper();
      }

      try {
         shaderGroup = new ShaderGroup(minecraft.getTextureManager(), minecraft.getResourceManager(), minecraft.getFramebuffer(), SHADER_LOCATION);
         shaderGroup.createBindFramebuffers(minecraft.displayWidth, minecraft.displayHeight);
         framebuffer = shaderGroup.getFramebufferRaw("final");
         ClientRegistry.registerEntityShader(GirlEntity.class, SHADER_LOCATION);
         System.out.println("succ registered the outline shader :)");
      } catch (IOException iOException3) {
         Main.LOGGER.warn("Failed to load shader: {}", SHADER_LOCATION, iOException3);
      } catch (JsonSyntaxException jsonSyntaxException) {
         Main.LOGGER.warn("Failed to load shader: {}", SHADER_LOCATION, jsonSyntaxException);
      }
   }

}
