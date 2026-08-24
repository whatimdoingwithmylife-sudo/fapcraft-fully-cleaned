package com.trolmastercard.sexmod;

import com.trolmastercard.sexmod.custommodel.CustomModelManager;
import com.trolmastercard.sexmod.init.EventHandlerRegistrar;
import com.trolmastercard.sexmod.init.ModEntities;
import com.trolmastercard.sexmod.init.ModGuiHandler;
import com.trolmastercard.sexmod.init.ModItems;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.worldgen.GirlHouseGenerator;
import java.io.IOException;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;

public class CommonProxy {
   public void preInitRegistries(FMLPreInitializationEvent fMLPreInitializationEvent) {
      GameRegistry.registerWorldGenerator(GirlHouseGenerator.getInstance(), 0);
      ModEntities.registerEntities();
      ModItems.registerItems();
   }

   public void initRegistries(FMLInitializationEvent fMLInitializationEvent) throws IOException {
      Main.setConfigs();
      ModSounds.registerSounds();
      NetworkRegistry.INSTANCE.registerGuiHandler(Main.instance, new ModGuiHandler());
      EventHandlerRegistrar.registerEventHandlers(false);
      ModNetwork.registerPackets();
   }

   public void postInit(FMLPostInitializationEvent fMLPostInitializationEvent) throws IOException {
      this.setUpCustomModelsOnServer();
   }

   void setUpCustomModelsOnServer() {
      if (!FMLCommonHandler.instance().getMinecraftServerInstance().isDedicatedServer()) {
         return;
      }

      CustomModelManager.loadModels(false);
   }

}
