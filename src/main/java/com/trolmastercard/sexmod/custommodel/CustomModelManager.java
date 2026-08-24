package com.trolmastercard.sexmod.custommodel;

import com.trolmastercard.sexmod.ClientProxy;
import com.trolmastercard.sexmod.Main;
import com.trolmastercard.sexmod.entity.CharacterType;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.network.RequestServerModelAvailabilityPacket;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import javax.annotation.Nullable;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientConnectedToServerEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.logging.log4j.Level;
import software.bernie.geckolib3.geo.raw.pojo.Converter;
import software.bernie.geckolib3.geo.raw.pojo.RawGeoModel;
import software.bernie.geckolib3.geo.raw.tree.RawGeometryTree;
import software.bernie.geckolib3.geo.render.GeoBuilder;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.resource.GeckoLibCache;
import java.util.ArrayList;

public class CustomModelManager {
   public static final String CUSTOM_MODELS_FOLDER = "sexmod/custom_models";
   static final String WHITELIST_FILE = "sexmod/custom_models/whitelisted_servers.txt";
   public static final String SERVER_MODELS_FOLDER = "sexmod_custom_models";
   static Map<String, CustomModelManager.b> models = new HashMap<>();
   public static boolean modelLoadFailed = false;
   public static boolean modelsLoaded = false;

   public static Map<String, CustomModelManager.b> getModels() {
      return models;
   }

   public static boolean isModelRegistered(String string) {
      return models.get(string) != null;
   }

   public static int reloadModels(boolean flag) {
      clearModels(flag);
      return loadModels(flag);
   }

   static void log(Level level, String string) {
      if (Main.proxy instanceof ClientProxy) {
         logToClient(level, string);
         return;
      }

      Main.LOGGER.log(level, string);
   }

   public static void clearModels(boolean flag) {
      if (flag) {
         disposeClientResources();
      }

      models.clear();
   }

   public static void requestServerModels() {
      ModNetwork.network.sendToServer(new RequestServerModelAvailabilityPacket());
   }

   @SideOnly(Side.CLIENT)
   public static boolean isCurrentServerWhitelisted() {
      String string = getCurrentServerIp();
      if (string == null) {
         return false;
      }

      return isServerWhitelisted(string);
   }

   public static void addServerToWhitelist(String string) {
      File file = new File("sexmod/custom_models/whitelisted_servers.txt");
      file.mkdirs();
      HashSet<String> set = new HashSet<>();
      if (file.exists()) {
         set = readWhitelistedServers();
      }

      set.add(string);
      file.delete();
      file = new File("sexmod/custom_models/whitelisted_servers.txt");

      try (FileWriter fileWriter = new FileWriter(file)) {
         for (String var6 : set) {
            fileWriter.write(var6 + "\n");
         }
      } catch (IOException iOException) {
         iOException.printStackTrace();
      }
   }

   public static boolean isServerWhitelisted(String string) {
      return readWhitelistedServers().contains(string);
   }

   static HashSet<String> readWhitelistedServers() {
      File file = new File("sexmod/custom_models/whitelisted_servers.txt");

      try {
         file.createNewFile();
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      HashSet<String> set = new HashSet<>();

      try (BufferedReader bufferedReader = new BufferedReader(new FileReader(file))) {
         String string;
         while ((string = bufferedReader.readLine()) != null) {
            set.add(string);
         }
      } catch (IOException iOException) {
         iOException.printStackTrace();
         return new HashSet<>();
      }

      return set;
   }

   public static float getModelVersion(String string) {
      CustomModelManager.b var1 = models.get(string);

         if (var1 == null) {
            return 0.0F;
         }

      return var1.getVersion();
   }

   @SideOnly(Side.CLIENT)
   static void disposeClientResources() {
      for (Entry<String, CustomModelManager.b> var1 : models.entrySet()) {
         CustomModelManager.b var2 = var1.getValue();

         if (var2 == null) {
            continue;
         }

         ResourceLocation resourceLocation = var2.getGeoModelLocation();
         ResourceLocation resourceLocation2 = var2.getTextureLocation();

         if (resourceLocation != null) {
            GeckoLibCache.getInstance().getGeoModels().remove(resourceLocation);
         }

         if (resourceLocation2 != null) {
            Minecraft.getMinecraft().renderEngine.deleteTexture(resourceLocation2);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   static void logToClient(Level level, String string) {
      EntityPlayerSP playerSp = Minecraft.getMinecraft().player;

         if (playerSp == null) {
            Main.LOGGER.log(level, string);
            return;
         }

      TextFormatting textFormatting;
      if (Level.DEBUG.equals(level)) {
         textFormatting = TextFormatting.DARK_GREEN;
      } else if (Level.ERROR.equals(level)) {
         textFormatting = TextFormatting.RED;
      } else {
         textFormatting = TextFormatting.WHITE;
      }

      playerSp.sendMessage(new TextComponentString(textFormatting.toString() + string));
   }

   public static String getModelsFolder() {
         return Main.proxy instanceof ClientProxy ? getClientModelsFolder() : "sexmod_custom_models";
   }

   @SideOnly(Side.CLIENT)
   public static String getClientModelsFolder() {
      String string = getCurrentServerIp();

      if (string == null) {
         return "sexmod/custom_models/singleplayer";
      }

      // BUG (suspected): the server IP is interpolated into a filesystem path without
      // sanitization; a crafted address containing path separators or ".." could escape
      // the custom_models directory (path traversal).
      return "sexmod/custom_models/" + string;
   }

   @SideOnly(Side.CLIENT)
   @Nullable
   public static String getCurrentServerIp() {
      Minecraft minecraft = Minecraft.getMinecraft();
      ServerData serverData = minecraft.getCurrentServerData();

         if (serverData == null) {
            return null;
         }

      String string = serverData.serverIP;
      int i = string.indexOf(":");
      if (i != -1) {
         string = string.substring(0, i);
      }

      return string;
   }

   public static int loadModels(boolean flag) {
      log(Level.INFO, "loading up custom models...");
      String string = getModelsFolder();
      File file = new File(string);
      file.mkdirs();
      String[] stringArray = file.list((var0x, var1x) -> new File(var0x, var1x).isDirectory());

      if (stringArray == null) {
         log(
            Level.ERROR,
            String.format(
               "Something is wrong with the custom models folder at '%s'. Check if it exists, if not - make the directory yourself because Minecraft cannot do it itself for some reason",
               file.getAbsolutePath()
            )
         );
         return -1;
      }

      log(Level.INFO, String.format("found %s custom model(s)", stringArray.length));
      int i = 0;

      for (String var8 : stringArray) {
         String string2 = validateModelFiles(var8, string);

         if (!"".equals(string2)) {
            log(Level.ERROR, string2);
            return -1;
         }

         string2 = registerModel(var8, string, flag);

         if (!"".equals(string2)) {
            log(Level.ERROR, string2);
            return -1;
         }

         i++;
      }

      log(Level.DEBUG, String.format("successfully registered %s custom models", i));
      modelsLoaded = true;
      return 0;
   }

   public static String validateModelFiles(String string, String string2) {
      String string3 = String.format("%s/%s", string2, string);
      File file = new File(String.format("%s/%s.geo.json", string3, string));
      File file2 = new File(String.format("%s/%s.png", string3, string));
      File file3 = new File(String.format("%s/%s.cfg", string3, string));

      if (!file.exists()) {
         return String.format("couldn't find model File for '%s'. It should have been at '%s'. Are you sure it exists?", string, file.getAbsolutePath());
      }

      if (!file2.exists()) {
         return String.format("couldn't find texture File for '%s'. It should have been at '%s'. Are you sure it exists?", string, file2.getAbsolutePath());
      }

      if (!file3.exists()) {
         return String.format("couldn't find cfg File for '%s'. It should have been at '%s'. Are you sure it exists?", string, file3.getAbsolutePath());
      }

      return "";
   }

   @SideOnly(Side.CLIENT)
   static ResourceLocation loadTexture(String string, File file) throws Exception {
      BufferedImage bufferedImage = ImageIO.read(file);
      return Minecraft.getMinecraft().renderEngine.getDynamicTextureLocation(string, new DynamicTexture(bufferedImage));
   }

   @SideOnly(Side.CLIENT)
   static RawGeoModel parseGeoModel(File file) throws IOException {
      StringBuilder stringBuilder = new StringBuilder();

      try (BufferedReader bufferedReader = new BufferedReader(new FileReader(file))) {
         String string;
         while ((string = bufferedReader.readLine()) != null) {
            stringBuilder.append(string);
         }
      }

      String string3 = stringBuilder.toString();
      return Converter.fromJsonString(string3);
   }

   public static String registerModel(String string, String string2, boolean flag) {
      if (models.get(string) != null) {
         return String.format("already registered '%s'... honestly, unsure how this could happen lol", string);
      }


      String string3 = String.format("%s/%s/", string2, string);
      String string4 = string3 + string + ".cfg";
      File file = new File(string4);

      if (!file.exists()) {
         return String.format("couldn't find cfg File for '%s'. It should have been at '%s'. Are you sure it exists?", string, string4);
      }


      CustomModelManager.b var6 = new CustomModelManager.b(file, string);

      if (var6.loadError != null) {
         return var6.loadError;
      }


      String string5 = string3 + string + ".png";
      File file2 = new File(string5);

      if (!file2.exists()) {
         return String.format("The texture for the custom model '%s' couldn't be found at '%s' are you sure it exists?", string, string5);
      }


      ResourceLocation resourceLocation = null;
      if (flag) {
         try {
            resourceLocation = loadTexture(string, file2);
         } catch (IOException iOException5) {
            return String.format("The texture for the custom model '%s' at '%s' appears to be corrupted. Try making a new one", string, string5);
         } catch (Exception exception) {
            return String.format(
               "Couldn't load the texture for the custom model '%s' at '%s'. Maybe try increasing the amount of RAM of ur Minecraft client", string, file2
            );
         }
      }

      ResourceLocation resourceLocation2 = new ResourceLocation("sexmod", string + "Model");
      String string6 = string3 + string + ".geo.json";
      File file3 = new File(string6);

      if (!file3.exists()) {
         return String.format("The geo model for the custom model '%s' couldn't be found at '%s' are you sure it exists?", string, string6);
      }


      if (flag) {
         RawGeoModel rawGeoModel;
         try {
            rawGeoModel = parseGeoModel(file3);
         } catch (IOException iOException7) {
            return String.format("The geo model for the custom model '%s' at '%s' appears to be corrupted. Try replacing it.", string, string6);
         }

         try {
            RawGeometryTree rawGeometryTree = RawGeometryTree.parseHierarchy(rawGeoModel, resourceLocation2);
            GeoModel geoModel = GeoBuilder.getGeoBuilder(resourceLocation2.getNamespace()).constructGeoModel(rawGeometryTree);
            GeckoLibCache.getInstance().getGeoModels().put(resourceLocation2, geoModel);
         } catch (Exception exception2) {
            return String.format("The geo model for the custom model '%s' at '%s' appears to be corrupted. Try replacing it.", string, string6);
         }
      }

      if (flag) {
         var6.setGeoModelLocation(resourceLocation2);
         var6.setTextureLocation(resourceLocation);
      }


      models.put(string, var6);
      log(Level.DEBUG, String.format("successfully registered custom model '%s'", string));
      return "";
   }

   public static ResourceLocation getGeoModelLocation(String string) {
      CustomModelManager.b value = models.get(string);
      if (value == null) {
         if (!string.equals("cross")) {
            System.out.printf("The custom model for '%s', hasn't been registered, but gamers tried to use it anyways. Crash is imminent%n", string);
         }
         return null;
      }
      return value.getGeoModelLocation();
   }

   public static ResourceLocation getTextureLocation(String string) {
      CustomModelManager.b value = models.get(string);
      if (value == null) {
         if (!string.equals("cross")) {
            System.out.printf("The custom texture for '%s', hasn't been registered, but gamers tried to use it anyways. Crash is imminent%n", string);
         }
         return null;
      }
      return value.getTextureLocation();
   }

   public static GeoModel getGeoModel(String string) {
      return GeckoLibCache.getInstance().getGeoModels().get(getGeoModelLocation(string));
   }

   public static CustomModelBone getWearType(String string) {
      CustomModelManager.b value = models.get(string);
      if (value == null) {
         if (!string.equals("cross")) {
            System.out.printf("The ClothingType for '%s', hasn't been registered, but gamers tried to use it anyways. Crash is imminent%n", string);
         }
         return CustomModelBone.HEAD;
      }
      return value.wearType;
   }

   public static HashSet<CharacterType> getSupportedGirls(String string) {
      CustomModelManager.b value = models.get(string);
      if (value == null) {
         if (!string.equals("cross")) {
            System.out.printf("The HashSet<GirlType> for '%s', hasn't been registered, but gamers tried to use it anyways. Crash is imminent%n", string);
         }
         return null;
      }
      return value.supportedGirls;
   }

   public static HashSet<String> getHiddenBones(String string) {
      CustomModelManager.b value = models.get(string);
      if (value == null) {
         if (!string.equals("cross")) {
            System.out.printf("The HashSet<String> for '%s', hasn't been registered, but gamers tried to use it anyways. Crash is imminent%n", string);
         }
         return new HashSet<String>();
      }
      return value.hiddenBones;
   }

   public static String getAuthor(String string) {
      CustomModelManager.b value = models.get(string);
      if (value == null) {
         if (!string.equals("cross")) {
            System.out.printf("The author for '%s', hasn't been registered, but gamers tried to use it anyways. Crash is imminent%n", string);
         }
         return "";
      }
      return value.author;
   }

   @Nullable
   public static CustomModelManager.b getModelData(String string) {
      return models.get(string);
   }

   public static HashMap<CustomModelBone, List<String>> getModelsForGirl(GirlEntity girlEntity) {
      HashMap<CustomModelBone, List<String>> hashMap = new HashMap<CustomModelBone, List<String>>();
      for (CustomModelBone customModelBone : CustomModelBone.values()) {
         hashMap.put(customModelBone, new ArrayList<>());
      }
      for (Entry<String, CustomModelManager.b> entry : models.entrySet()) {
         String string = entry.getKey();
         CustomModelManager.b value = entry.getValue();
         CustomModelBone customModelBone = value.wearType;
         List<String> list = hashMap.get(customModelBone);
         if (!value.supportedGirls.isEmpty() && !value.supportedGirls.contains(CharacterType.ofEntity(girlEntity))) {
            continue;
         }
         list.add(string);
         hashMap.put(customModelBone, list);
      }
      return hashMap;
   }

   public static HashMap<String, Float> getModelVersions() {
      HashMap<String, Float> map = new HashMap<>();

      for (Entry<String, CustomModelManager.b> var2 : getModels().entrySet()) {
         map.put(var2.getKey(), var2.getValue().getVersion());
      }

      return map;
   }

   @SideOnly(Side.CLIENT)
   public static class a {
      boolean modelRequestSent = false;

      @SideOnly(Side.CLIENT)
      @SubscribeEvent
      public void onClientChat(ClientChatEvent clientChatEvent) {
         String string = clientChatEvent.getOriginalMessage();

            if (!"id".equals(string)) {
               return;
            }

         EntityPlayerSP playerSp = Minecraft.getMinecraft().player;
         List<GirlEntity> list = playerSp.world.getEntitiesWithinAABB(GirlEntity.class, playerSp.getEntityBoundingBox().grow(10.0));
         GirlEntity girl = null;

         for (GirlEntity var7 : list) {
            if (girl == null) {
               girl = var7;
            } else if (playerSp.getDistance(var7) < playerSp.getDistance(girl)) {
               girl = var7;
            }
         }

            if (girl == null) {
               return;
            }

         playerSp.sendStatusMessage(new TextComponentString(girl.getGirlUuid().toString()), false);
         clientChatEvent.setCanceled(true);
      }

      @SideOnly(Side.CLIENT)
      @SubscribeEvent
      public void onClientConnected(ClientConnectedToServerEvent clientConnectedToServerEvent) {
         Minecraft minecraft = Minecraft.getMinecraft();
         minecraft.addScheduledTask(() -> CustomModelManager.loadModels(true));
         this.modelRequestSent = false;
      }

      @SideOnly(Side.CLIENT)
      @SubscribeEvent
      public void onEntityJoinWorld(EntityJoinWorldEvent entityJoinWorldEvent) {
            if (!entityJoinWorldEvent.getEntity().equals(Minecraft.getMinecraft().player)) {
               return;
            }

            if (this.modelRequestSent) {
               return;
            }

            this.modelRequestSent = true;
            if (CustomModelManager.isCurrentServerWhitelisted()) {
               CustomModelManager.requestServerModels();
            }
      }

      @SideOnly(Side.CLIENT)
      @SubscribeEvent
      public void onClientDisconnected(ClientDisconnectionFromServerEvent clientDisconnectionFromServerEvent) {
         Minecraft.getMinecraft().addScheduledTask(() -> CustomModelManager.clearModels(true));
         this.modelRequestSent = false;
      }

   }

   public static class b {
      CustomModelBone wearType;
      HashSet<CharacterType> supportedGirls;
      HashSet<String> hiddenBones;
      String author;
      String customBoneName;
      boolean enableWhenNude;
      CustomModelLighting lighting;
      float guiSizeFactor;
      float guiVerticalPosition;
      ResourceLocation textureLocation;
      ResourceLocation geoModelLocation;
      public String loadError;
      float version;

      public b(File cfgFile, String modelName) {
         this.supportedGirls = new HashSet<>();
         this.hiddenBones = new HashSet<>();
         this.guiSizeFactor = 1.0f;
         this.guiVerticalPosition = 0.0f;
         this.loadError = null;
         if (modelName.contains(" ") || modelName.contains("#") || modelName.contains("$")) {
            this.loadError = String.format("You cannot call your custom model '%s'. '#', '$' and spaces are illegal characters", modelName);
            return;
         }
         if ("cross".equalsIgnoreCase(modelName)) {
            this.loadError = "You cannot call your custom model 'cross'. Im sorry, but I need that specific name for internal stuff";
            return;
         }
         Properties properties = new Properties();
         // BUGFIX (R-e): the FileInputStream for the cfg file was never closed
         // (resource leak); it now uses try-with-resources.
         try (FileInputStream inputStream = new FileInputStream(cfgFile)) {
            properties.load(inputStream);
         }
         catch (FileNotFoundException fileNotFoundException) {
            this.loadError = String.format("couldn't find cfg File for '%s'. It should have been at '%s'. Are you sure it exists?", modelName, cfgFile.getAbsolutePath());
            return;
         }
         catch (IOException iOException) {
            this.loadError = String.format("couldn't read the cfg File for '%s' at '%s'. It appears to be corrupted. Try making a new one", modelName, cfgFile.getAbsolutePath());
            return;
         }
         String wearTypeString = properties.getProperty("wear_type");
         if (wearTypeString == null) {
            this.loadError = String.format("The cfg File for the model '%s' at '%s' is missing the 'wear_type'. Go to the bottom of the cfg File and write 'wear_type=HEAD'. Check the cfg files of my examples to see what values for 'wear_type' are possible", modelName, cfgFile.getAbsolutePath());
            return;
         }
         wearTypeString = wearTypeString.replace(" ", "");
         try {
            this.wearType = CustomModelBone.valueOf(wearTypeString);
         }
         catch (IllegalArgumentException illegalArgumentException) {
            this.loadError = String.format("you entered '%s' into the 'wear_type' field of the %s's cfg file at '%s'. This is not a valid value. Check my examples on what valid values are to enter into the field 'wear_type", wearTypeString, modelName, cfgFile.getAbsolutePath());
            return;
         }
         if (CustomModelBone.CUSTOM_BONE.equals(this.wearType)) {
            this.customBoneName = properties.getProperty("custom_bone");
            if ("".equals(this.customBoneName)) {
               this.loadError = String.format("You selected CUSTOM_BONE as the 'wear_type' in the cfg file for '%s' at '%s', yet you left the 'custom_bone' field right underneath it empty. If you want ur model to be parented to a specific bone, you have to enter the name of that bone at the field 'custom_bone'.", modelName, cfgFile.getAbsolutePath());
               return;
            }
         }
         // BUG (suspected): unlike 'wear_type' and 'which_lighting' above, 'which_girls'
         // is used without a null check — a cfg file missing that key NPEs here instead
         // of producing a friendly loadError.
         String whichGirls = properties.getProperty("which_girls");
         whichGirls = whichGirls.replace(" ", "");
         for (String girlName : whichGirls.split(",")) {
            if ("".equals(girlName)) continue;
            try {
               this.supportedGirls.add(CharacterType.valueOf(girlName));
            }
            catch (IllegalArgumentException illegalArgumentException) {
               this.loadError = String.format("you entered '%s' as one of the girls, you put into the 'which_girls' field of the %s's cfg file at '%s'. This is not a valid value. Check my examples on what valid values are to enter into the field 'which_girls'.", girlName, modelName, cfgFile.getAbsolutePath());
               return;
            }
         }
         String whichLighting = properties.getProperty("which_lighting");
         if (whichLighting == null) {
            this.loadError = String.format("The %s's cfg file at '%s' doesn't contain the field 'which_lighting'. Go to the bottom of the cfg file and write either 'which_lighting=DEFAULT', 'which_lighting=SEXMOD', or 'which_lighting=NONE'.", modelName, cfgFile.getAbsolutePath());
            return;
         }
         whichLighting = whichLighting.replace(" ", "");
         try {
            this.lighting = CustomModelLighting.valueOf(whichLighting);
         }
         catch (IllegalArgumentException illegalArgumentException) {
            this.loadError = String.format("you entered '%s' into the 'which_lighting' field of the %s's cfg file at '%s'. This is not a valid value. Check my examples on what valid values are to enter into the field 'which_lighting'.", whichLighting, modelName, cfgFile.getAbsolutePath());
         }
         String author = properties.getProperty("author");
         this.author = author == null || "".equals(author) ? "anon" : author;
         String bonesToHide = properties.getProperty("bones_to_hide");
         if (bonesToHide != null && !"".equals(bonesToHide)) {
            bonesToHide = bonesToHide.replace(" ", "");
            this.hiddenBones.addAll(Arrays.asList(bonesToHide.split(",")));
         }
         String enableWhenNude = properties.getProperty("enable_when_nude");
         if (enableWhenNude == null) {
            this.enableWhenNude = false;
         }
         else {
            enableWhenNude = enableWhenNude.replace(" ", "");
            this.enableWhenNude = enableWhenNude.equalsIgnoreCase("yes");
         }
         String guiSizeFactor = properties.getProperty("gui_size_factor");
         if (guiSizeFactor != null && !"".equals(guiSizeFactor)) {
            guiSizeFactor = guiSizeFactor.replace(" ", "").replace(",", ".");
            try {
               this.guiSizeFactor = Float.parseFloat(guiSizeFactor);
            }
            catch (NumberFormatException numberFormatException) {
               this.loadError = String.format("you entered '%s' into the 'gui_size_factor' field of the %s's cfg file at '%s'. This is not a valid value. Check my examples on what valid values are to enter into the field 'gui_size_factor'.", guiSizeFactor, modelName, cfgFile.getAbsolutePath());
            }
         }
         String guiVerticalPosition = properties.getProperty("gui_vertical_positioning");
         if (guiVerticalPosition != null && !"".equals(guiVerticalPosition)) {
            guiVerticalPosition = guiVerticalPosition.replace(" ", "").replace(",", ".");
            try {
               this.guiVerticalPosition = Float.parseFloat(guiVerticalPosition);
            }
            catch (NumberFormatException numberFormatException) {
               this.loadError = String.format("you entered '%s' into the 'gui_vertical_positioning' field of the %s's cfg file at '%s'. This is not a valid value. Check my examples on what valid values are to enter into the field 'gui_vertical_positioning'.", guiVerticalPosition, modelName, cfgFile.getAbsolutePath());
            }
         }
         // BUG (suspected): 'version' is also used without a null check — a cfg file
         // missing that key NPEs here instead of producing a friendly loadError.
         String version = properties.getProperty("version");
         version = version.replace(" ", "").replace(",", ".");
         try {
            this.version = Float.parseFloat(version);
         }
         catch (NumberFormatException numberFormatException) {
            this.loadError = String.format("you entered '%s' into the 'versionString' field of the %s's cfg file at '%s'. This is not a valid value. Check my examples on what valid values are to enter into the field 'versionString'.", version, modelName, cfgFile.getAbsolutePath());
         }
      }

      public String getCustomBoneName() {
         return this.customBoneName;
      }

      public CustomModelLighting getLighting() {
         return this.lighting;
      }

      public float getGuiVerticalPosition() {
         return this.guiVerticalPosition;
      }

      public float getGuiSizeFactor() {
         return this.guiSizeFactor;
      }

      public CustomModelBone getWearType() {
         return this.wearType;
      }

      public HashSet<CharacterType> getSupportedGirls() {
         return this.supportedGirls;
      }

      public String getAuthor() {
         return this.author;
      }

      public boolean isEnabledWhenNude() {
         return this.enableWhenNude;
      }

      public HashSet<String> getHiddenBones() {
         return this.hiddenBones;
      }

      public ResourceLocation getTextureLocation() {
         return this.textureLocation;
      }

      public void setTextureLocation(ResourceLocation resourceLocation) {
         this.textureLocation = resourceLocation;
      }

      public ResourceLocation getGeoModelLocation() {
         return this.geoModelLocation;
      }

      public void setGeoModelLocation(ResourceLocation resourceLocation) {
         this.geoModelLocation = resourceLocation;
      }

      public float getVersion() {
         return this.version;
      }

   }
}
