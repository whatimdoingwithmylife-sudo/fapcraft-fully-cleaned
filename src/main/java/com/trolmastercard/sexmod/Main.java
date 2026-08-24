package com.trolmastercard.sexmod;

import com.trolmastercard.sexmod.command.LocateGoblinLairCommand;
import com.trolmastercard.sexmod.command.ReloadCustomModelsCommand;
import com.trolmastercard.sexmod.custommodel.CustomModelManager;
import com.trolmastercard.sexmod.custommodel.StaticCustomModelData;
import com.trolmastercard.sexmod.data.GirlUuidRegistry;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.KoboldEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.galath.GalathOwnershipData;
import com.trolmastercard.sexmod.entity.tribe.TribeManager;
import com.trolmastercard.sexmod.model.geo.GirlGeoModel;
import com.trolmastercard.sexmod.render.ArmedGirlGeoRenderer;
import com.trolmastercard.sexmod.render.util.BlockMarkerRenderer;
import com.trolmastercard.sexmod.worldgen.GirlHouseGenerator;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppedEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import software.bernie.geckolib3.GeckoLib;

@Mod(
   modid = "sexmod",
   name = "Fapcraft",
   version = "1.1.0",
   dependencies = "after:geckolib"
)
public class Main {
   @Instance
   public static Main instance;
   @SidedProxy(
      clientSide = "com.trolmastercard.sexmod.ClientProxy",
      serverSide = "com.trolmastercard.sexmod.CommonProxy"
   )
   public static CommonProxy proxy;
   public static final Logger LOGGER = LogManager.getLogger("sexmod");

   @EventHandler
   public void preInit(FMLPreInitializationEvent fMLPreInitializationEvent) {
      GeckoLib.initialize();
      proxy.preInitRegistries(fMLPreInitializationEvent);
   }

   @EventHandler
   public void init(FMLInitializationEvent fMLInitializationEvent) throws IOException {
      proxy.initRegistries(fMLInitializationEvent);
   }

   @EventHandler
   public void postInit(FMLPostInitializationEvent fMLPostInitializationEvent) throws IOException {
      proxy.postInit(fMLPostInitializationEvent);
   }

   @EventHandler
   public static void onWorldClosed(FMLServerStoppedEvent fMLServerStoppedEvent) {
      try {
         GirlEntity.getAllGirls().clear();
         TribeManager.reset();
         KoboldEntity.tribeWaypoints.clear();
         GalathOwnershipData.clearAll();
         GirlHouseGenerator.getInstance().clearPlacedHouses();
         GirlUuidRegistry.clear();
         CustomModelManager.modelsLoaded = false;
         StaticCustomModelData.clear();
         if (FMLCommonHandler.instance().getSide() == Side.CLIENT) {
            clientReset();
         }
      } catch (RuntimeException runtimeException) {
         throw new RuntimeException(runtimeException);
      }
   }

   @EventHandler
   public static void onWorldStart(FMLServerStartingEvent fMLServerStartingEvent) {
      fMLServerStartingEvent.registerServerCommand(LocateGoblinLairCommand.INSTANCE);
      fMLServerStartingEvent.registerServerCommand(ReloadCustomModelsCommand.INSTANCE);
   }

   @SideOnly(Side.CLIENT)
   static void clientReset() {
      BlockMarkerRenderer.clearMarkers();
      ArmedGirlGeoRenderer.clearBoneColorCache();
   }

   @SideOnly(Side.CLIENT)
   @EventHandler
   public void registerReplacedRenderers(FMLInitializationEvent fMLInitializationEvent) {
      GeckoLib.initialize();
   }

   public static void setConfigs() throws IOException {
      File file = new File("config");
      file.mkdir();
      File file2 = new File("config/sexmod.json");
      if (!file2.exists()) {
         file2.createNewFile();
         // BUGFIX (R-e): default template was invalid JSON with typo'd keys
         // ("houldGenBuildings"true, ... — missing the leading 's' and the ':'),
         // so the generated config never matched "shouldGenBuildings" and was
         // deleted and rewritten on every launch. Values match the fallback
         // defaults applied below (true/false/true).
         try (FileWriter fileWriter = new FileWriter(file2)) {
            fileWriter.write("{\"shouldGenBuildings\":true,\"shouldLoadOtherSkins\":false,\"allowFlying\":true}");
         }
      }

      StringBuilder stringBuilder = new StringBuilder();
      try (BufferedReader bufferedReader = new BufferedReader(new FileReader(file2))) {
         String string;
         while ((string = bufferedReader.readLine()) != null) {
            stringBuilder.append(string);
         }
      }

      String string3 = stringBuilder.toString();
      if (!string3.contains("shouldGenBuildings")) {
         file2.delete();
         file2 = new File("config/sexmod.json");
         file2.createNewFile();
         try (FileWriter fileWriter2 = new FileWriter(file2)) {
            fileWriter2.write("{\"shouldGenBuildings\":true,\"shouldLoadOtherSkins\":false,\"allowFlying\":true}");
         }
         GirlHouseGenerator.housesEnabled = true;
         GirlGeoModel.shouldLoadOtherSkins = false;
         PlayerGirlEntity.allowFlying = true;
      } else {
         int i = string3.indexOf("shouldGenBuildings");
         int i4 = string3.indexOf("shouldLoadOtherSkins");
         int i5 = string3.indexOf("allowFlying");

         boolean flag = 't' == string3.charAt(i + 20);

         try {
            GirlHouseGenerator.housesEnabled = flag;
            GirlGeoModel.shouldLoadOtherSkins = 't' == string3.charAt(i4 + 22);
            PlayerGirlEntity.allowFlying = 't' == string3.charAt(i5 + 13);
         } catch (Throwable throwable) {
            throw new RuntimeException(throwable);
         }
      }
   }

}
