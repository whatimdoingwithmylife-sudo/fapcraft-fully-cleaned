package com.trolmastercard.sexmod.init;

import com.trolmastercard.sexmod.client.camera.GirlCameraController;
import com.trolmastercard.sexmod.client.gui.AgeVerificationWarningWindow;
import com.trolmastercard.sexmod.client.gui.AgeWarningTriggerFrame;
import com.trolmastercard.sexmod.client.gui.CharacterCustomizationScreen;
import com.trolmastercard.sexmod.client.gui.EscapeMinigameHudOverlay;
import com.trolmastercard.sexmod.client.gui.GalathFlightHudOverlay;
import com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay;
import com.trolmastercard.sexmod.client.gui.ScreenWipeTransitionOverlay;
import com.trolmastercard.sexmod.command.DevDebugCommands;
import com.trolmastercard.sexmod.custommodel.CustomModelManager;
import com.trolmastercard.sexmod.custommodel.GirlNameTagHandler;
import com.trolmastercard.sexmod.custommodel.StaticCustomModelData;
import com.trolmastercard.sexmod.data.CustomGirlNameData;
import com.trolmastercard.sexmod.entity.GalathEntity;
import com.trolmastercard.sexmod.entity.GirlEnderPearl;
import com.trolmastercard.sexmod.entity.GoblinEntity;
import com.trolmastercard.sexmod.entity.HornyPotion;
import com.trolmastercard.sexmod.entity.KoboldEntity;
import com.trolmastercard.sexmod.entity.LunaEntity;
import com.trolmastercard.sexmod.entity.ManglelieEntity;
import com.trolmastercard.sexmod.entity.PlayerGoblinEntity;
import com.trolmastercard.sexmod.entity.ai.GirlCombatAI;
import com.trolmastercard.sexmod.entity.galath.GalathOwnershipData;
import com.trolmastercard.sexmod.entity.galath.GalathSpawnListData;
import com.trolmastercard.sexmod.entity.tribe.TribeManager;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.event.BedBreakProtectionHandler;
import com.trolmastercard.sexmod.event.GirlArmorHandler;
import com.trolmastercard.sexmod.event.GirlDamageHandler;
import com.trolmastercard.sexmod.event.GirlDeathCleanup;
import com.trolmastercard.sexmod.event.PlayerGirlCacheCleaner;
import com.trolmastercard.sexmod.event.PlayerGirlInteractionHandler;
import com.trolmastercard.sexmod.event.PlayerHideHandler;
import com.trolmastercard.sexmod.event.PlayerLoginHandler;
import com.trolmastercard.sexmod.item.CampfireFireBlock;
import com.trolmastercard.sexmod.item.ItemAlliesLamp;
import com.trolmastercard.sexmod.item.ItemDragonStaff;
import com.trolmastercard.sexmod.item.ItemGalathCoin;
import com.trolmastercard.sexmod.item.ItemKoboldEgg;
import com.trolmastercard.sexmod.item.ItemLunaRod;
import com.trolmastercard.sexmod.item.ItemNpcEditorWand;
import com.trolmastercard.sexmod.item.ItemWinchester;
import com.trolmastercard.sexmod.network.GenderSwapPromptManager;
import com.trolmastercard.sexmod.render.AlliePlayerRenderer;
import com.trolmastercard.sexmod.render.util.BlockMarkerRenderer;
import com.trolmastercard.sexmod.render.util.CumTrailRenderer;
import com.trolmastercard.sexmod.render.util.FirstPersonGirlRenderer;
import com.trolmastercard.sexmod.render.util.FirstPersonHandRenderer;
import com.trolmastercard.sexmod.worldgen.GirlHouseGenerator;
import java.io.File;
import java.io.IOException;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class EventHandlerRegistrar {
   public static void registerEventHandlers(boolean flag) throws IOException {
      try {
         MinecraftForge.EVENT_BUS.register(new GirlDamageHandler());
         MinecraftForge.EVENT_BUS.register(new GirlDeathCleanup());
         MinecraftForge.EVENT_BUS.register(new PlayerLoginHandler());
         MinecraftForge.EVENT_BUS.register(new HornyPotion());
         MinecraftForge.EVENT_BUS.register(new GirlArmorHandler());
         MinecraftForge.EVENT_BUS.register(new GirlEnderPearl.a());
         MinecraftForge.EVENT_BUS.register(new GirlCombatAI.a());
         MinecraftForge.EVENT_BUS.register(ItemAlliesLamp.INSTANCE);
         MinecraftForge.EVENT_BUS.register(ItemDragonStaff.INSTANCE);
         MinecraftForge.EVENT_BUS.register(ItemNpcEditorWand.INSTANCE);
         MinecraftForge.EVENT_BUS.register(new ItemLunaRod());
         MinecraftForge.EVENT_BUS.register(new PlayerGirlInteractionHandler());
         MinecraftForge.EVENT_BUS.register(new LunaEntity.a());
         MinecraftForge.EVENT_BUS.register(new BedBreakProtectionHandler());
         MinecraftForge.EVENT_BUS.register(CampfireFireBlock.INSTANCE);
         MinecraftForge.EVENT_BUS.register(new KoboldEntity.c());
         MinecraftForge.EVENT_BUS.register(new ItemDragonStaff.a());
         MinecraftForge.EVENT_BUS.register(new TribeManager.b("tribes"));
         MinecraftForge.EVENT_BUS.register(new ItemKoboldEgg());
         MinecraftForge.EVENT_BUS.register(new FirstPersonGirlRenderer());
         MinecraftForge.EVENT_BUS.register(new GoblinEntity.c());
         MinecraftForge.EVENT_BUS.register(new PlayerGoblinEntity.a());
         MinecraftForge.EVENT_BUS.register(new ItemAlliesLamp.a());
         MinecraftForge.EVENT_BUS.register(new DevDebugCommands());
         MinecraftForge.EVENT_BUS.register(new GalathEntity.a());
         MinecraftForge.EVENT_BUS.register(new GalathOwnershipData());
         MinecraftForge.EVENT_BUS.register(ItemGalathCoin.INSTANCE);
         MinecraftForge.EVENT_BUS.register(ItemWinchester.INSTANCE);
         MinecraftForge.EVENT_BUS.register(new GalathSpawnListData());
         MinecraftForge.EVENT_BUS.register(new CustomGirlNameData());
         MinecraftForge.EVENT_BUS.register(new StaticCustomModelData());
         MinecraftForge.EVENT_BUS.register(GirlHouseGenerator.getInstance());
         MinecraftForge.EVENT_BUS.register(new ManglelieEntity.b());
         MinecraftForge.EVENT_BUS.register(new GirlNameTagHandler());
         if (flag) {
            registerClientEventHandlers();
         }
      } catch (RuntimeException runtimeException) {
         throw new RuntimeException(runtimeException);
      }
   }

   @SideOnly(Side.CLIENT)
   static void registerClientEventHandlers() {
      try {
         if (shouldShowAgeWarning()) {
            MinecraftForge.EVENT_BUS.register(new AgeWarningTriggerFrame());
         } else {
            AgeVerificationWarningWindow.isAgeCheckPending = false;
         }
      } catch (RuntimeException runtimeException) {
         throw new RuntimeException(runtimeException);
      }

      MinecraftForge.EVENT_BUS.register(new HornyMeterHudOverlay());
      MinecraftForge.EVENT_BUS.register(new ScreenWipeTransitionOverlay());
      MinecraftForge.EVENT_BUS.register(new AnimationInputLock());
      MinecraftForge.EVENT_BUS.register(new PlayerHideHandler());
      MinecraftForge.EVENT_BUS.register(new PlayerGirlCacheCleaner());
      MinecraftForge.EVENT_BUS.register(new FirstPersonHandRenderer());
      MinecraftForge.EVENT_BUS.register(new GirlCameraController());
      MinecraftForge.EVENT_BUS.register(new GenderSwapPromptManager());
      MinecraftForge.EVENT_BUS.register(new AlliePlayerRenderer.a());
      MinecraftForge.EVENT_BUS.register(new BlockMarkerRenderer());
      MinecraftForge.EVENT_BUS.register(new UpdateChecker());
      MinecraftForge.EVENT_BUS.register(new CharacterCustomizationScreen.b());
      MinecraftForge.EVENT_BUS.register(new CustomModelManager.a());
      MinecraftForge.EVENT_BUS.register(new EscapeMinigameHudOverlay());
      MinecraftForge.EVENT_BUS.register(new CumTrailRenderer());
      MinecraftForge.EVENT_BUS.register(new GalathFlightHudOverlay());
   }

   static boolean shouldShowAgeWarning() {
      File file = new File("sexmod/dontAskAgain");

      try {
         file.getParentFile().mkdirs();
         if (!file.exists()) {
            return true;
         }
      } catch (RuntimeException runtimeException) {
         throw new RuntimeException(runtimeException);
      }

      return false;
   }

}
