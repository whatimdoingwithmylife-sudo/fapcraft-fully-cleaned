package com.trolmastercard.sexmod.init;

import com.trolmastercard.sexmod.Main;
import com.trolmastercard.sexmod.entity.AllieEntity;
import com.trolmastercard.sexmod.entity.BeeEntity;
import com.trolmastercard.sexmod.entity.BiaEntity;
import com.trolmastercard.sexmod.entity.CharacterType;
import com.trolmastercard.sexmod.entity.CustomModelEntity;
import com.trolmastercard.sexmod.entity.EllieEntity;
import com.trolmastercard.sexmod.entity.EnergyBallEntity;
import com.trolmastercard.sexmod.entity.FriendlySlimeEntity;
import com.trolmastercard.sexmod.entity.GalathEntity;
import com.trolmastercard.sexmod.entity.GoblinEntity;
import com.trolmastercard.sexmod.entity.JennyEntity;
import com.trolmastercard.sexmod.entity.KoboldEggEntity;
import com.trolmastercard.sexmod.entity.KoboldEntity;
import com.trolmastercard.sexmod.entity.LunaEntity;
import com.trolmastercard.sexmod.entity.LunaHookEntity;
import com.trolmastercard.sexmod.entity.ManglelieEntity;
import com.trolmastercard.sexmod.entity.PlayerAllieEntity;
import com.trolmastercard.sexmod.entity.PlayerBeeEntity;
import com.trolmastercard.sexmod.entity.PlayerBiaEntity;
import com.trolmastercard.sexmod.entity.PlayerEllieEntity;
import com.trolmastercard.sexmod.entity.PlayerGalathEntity;
import com.trolmastercard.sexmod.entity.PlayerGoblinEntity;
import com.trolmastercard.sexmod.entity.PlayerJennyEntity;
import com.trolmastercard.sexmod.entity.PlayerKoboldEntity;
import com.trolmastercard.sexmod.entity.PlayerLunaEntity;
import com.trolmastercard.sexmod.entity.PlayerSlimeEntity;
import com.trolmastercard.sexmod.entity.PyrocinicalEntity;
import com.trolmastercard.sexmod.entity.SlimeGirlEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Biomes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.registry.EntityRegistry;

public class ModEntities {
   public static void registerEntities() {
      registerEntityWithEgg("jenny", JennyEntity.class, CharacterType.JENNY.npcID, 3286592, 12655237);
      registerEntityWithEgg("ellie", EllieEntity.class, CharacterType.ELLIE.npcID, 1447446, 9961472);
      registerEntityWithEgg("slime", SlimeGirlEntity.class, CharacterType.SLIME.npcID, 13167780, 8244330);
      registerEntityWithEgg("bia", BiaEntity.class, CharacterType.BIA.npcID, 7488816, 7254603);
      registerEntityWithEgg("bee", BeeEntity.class, CharacterType.BEE.npcID, 16701032, 4400155);
      registerEntityWithEgg("luna", LunaEntity.class, CharacterType.LUNA.npcID, 7881787, 7940422);
      registerEntity("allie", AllieEntity.class, CharacterType.ALLIE.npcID);
      registerEntity("kobold", KoboldEntity.class, CharacterType.KOBOLD.npcID);
      registerEntity("kobold_egg", KoboldEggEntity.class, 4674237);
      registerEntityWithEgg("goblin", GoblinEntity.class, CharacterType.GOBLIN.npcID, 39424, 19456);
      registerEntityWithEgg("galath", GalathEntity.class, CharacterType.GALATH.npcID, 16711680, 16711680);
      registerEntityWithEgg("manglelie", ManglelieEntity.class, CharacterType.MANGLELIE.npcID, 16382457, 8485574);
      registerEntity("custom_model", CustomModelEntity.class, 6281823);
      registerPlayerEntity("player_jenny", PlayerJennyEntity.class, CharacterType.JENNY.playerID);
      registerPlayerEntity("player_ellie", PlayerEllieEntity.class, CharacterType.ELLIE.playerID);
      registerPlayerEntity("player_slime", PlayerSlimeEntity.class, CharacterType.SLIME.playerID);
      registerPlayerEntity("player_bia", PlayerBiaEntity.class, CharacterType.BIA.playerID);
      registerPlayerEntity("player_bee", PlayerBeeEntity.class, CharacterType.BEE.playerID);
      registerPlayerEntity("player_allie", PlayerAllieEntity.class, CharacterType.ALLIE.playerID);
      registerPlayerEntity("player_kobold", PlayerKoboldEntity.class, CharacterType.KOBOLD.playerID);
      registerPlayerEntity("player_goblin", PlayerGoblinEntity.class, CharacterType.GOBLIN.playerID);
      registerPlayerEntity("player_luna", PlayerLunaEntity.class, CharacterType.LUNA.playerID);
      registerPlayerEntity("player_galath", PlayerGalathEntity.class, CharacterType.GALATH.playerID);
      registerEntity("friendly_slime", FriendlySlimeEntity.class, 5548484);
      registerEntity("luna_hook", LunaHookEntity.class, 4768742);
      registerEntity("energy_ball", EnergyBallEntity.class, 2565153);
      registerEntity("pyrocinical", PyrocinicalEntity.class, 515153);
      EntityRegistry.addSpawn(SlimeGirlEntity.class, 10, 1, 1, EnumCreatureType.CREATURE, new Biome[]{Biomes.SWAMPLAND, Biomes.MUTATED_SWAMPLAND});
      EntityRegistry.addSpawn(BeeEntity.class, 5, 1, 1, EnumCreatureType.CREATURE, new Biome[]{Biomes.FOREST, Biomes.FOREST_HILLS});
      EntityRegistry.addSpawn(PyrocinicalEntity.class, 3, 1, 1, EnumCreatureType.AMBIENT, new Biome[]{Biomes.HELL});
      EntityRegistry.addSpawn(ManglelieEntity.class, 5, 1, 1, EnumCreatureType.AMBIENT, new Biome[]{Biomes.HELL});
   }

   private static void registerPlayerEntity(String string, Class<? extends Entity> entityClass, int i) {
      EntityRegistry.registerModEntity(new ResourceLocation("sexmod:" + string), entityClass, string, i, Main.instance, 100, 1, false);
   }

   private static void registerEntityWithEgg(String string, Class<? extends Entity> entityClass, int i, int i4, int i5) {
      EntityRegistry.registerModEntity(new ResourceLocation("sexmod:" + string), entityClass, string, i, Main.instance, 50, 1, true, i4, i5);
   }

   private static void registerEntity(String string, Class<? extends Entity> entityClass, int i) {
      EntityRegistry.registerModEntity(new ResourceLocation("sexmod:" + string), entityClass, string, i, Main.instance, 50, 1, true);
   }
}
