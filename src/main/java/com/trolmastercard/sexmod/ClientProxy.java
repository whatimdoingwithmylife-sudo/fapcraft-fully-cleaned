package com.trolmastercard.sexmod;

import com.trolmastercard.sexmod.command.FutaCommand;
import com.trolmastercard.sexmod.command.SetModelCodeCommand;
import com.trolmastercard.sexmod.command.WhitelistServerCommand;
import com.trolmastercard.sexmod.entity.CharacterType;
import com.trolmastercard.sexmod.init.EventHandlerRegistrar;
import com.trolmastercard.sexmod.init.ModGuiHandler;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModRenderers;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.network.GenderSwapPromptManager;
import com.trolmastercard.sexmod.render.util.MagicParticle;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.world.World;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;

public class ClientProxy extends CommonProxy {
   public static boolean IS_PRELOADING = false;
   public static KeyBinding[] keyBindings;

   @Override
   public void postInit(FMLPostInitializationEvent fMLPostInitializationEvent) throws IOException {
   }

   @Override
   public void preInitRegistries(FMLPreInitializationEvent fMLPreInitializationEvent) {
      super.preInitRegistries(fMLPreInitializationEvent);
      ModRenderers.registerEntityRenderers();
   }

   @Override
   public void initRegistries(FMLInitializationEvent fMLInitializationEvent) throws IOException {
      keyBindings = new KeyBinding[2];
      keyBindings[0] = new KeyBinding("Interact with your goblin", 34, "Sex mod");
      keyBindings[1] = new KeyBinding("open character customisation menu", 76, "Sex mod");

      for (KeyBinding var5 : keyBindings) {
         ClientRegistry.registerKeyBinding(var5);
      }

      Main.setConfigs();
      ModSounds.registerSounds();
      NetworkRegistry.INSTANCE.registerGuiHandler(Main.instance, new ModGuiHandler(true));
      EventHandlerRegistrar.registerEventHandlers(true);
      ModNetwork.registerPackets();
      Minecraft minecraft = Minecraft.getMinecraft();
      RenderManager renderManager = minecraft.getRenderManager();
      DummyWorldClient dummyWorldClient = new DummyWorldClient();
      IS_PRELOADING = true;

      try {
         for (CharacterType var8 : CharacterType.values()) {
            renderManager.renderEntity(var8.npcClass.getDeclaredConstructor(World.class).newInstance(dummyWorldClient), 0.0, 0.0, 0.0, 0.0F, 0.0F, false);
         }
      } catch (Exception exception) {
         System.out.println("error while preloading:");
         exception.printStackTrace();
      }

      IS_PRELOADING = false;
      GenderSwapPromptManager.INSTANCE = new GenderSwapPromptManager();
      ClientCommandHandler.instance.registerCommand(WhitelistServerCommand.INSTANCE);
      ClientCommandHandler.instance.registerCommand(SetModelCodeCommand.INSTANCE);
      ClientCommandHandler.instance.registerCommand(FutaCommand.INSTANCE);
      Minecraft.getMinecraft()
         .effectRenderer
         .registerParticle(625115, (var0, var1x, var2, var4, var6, var8x, var10x, var12x, var14) -> new MagicParticle(var1x, var2, var4, var6));
   }
}
