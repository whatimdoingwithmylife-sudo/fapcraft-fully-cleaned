package com.trolmastercard.sexmod.worldgen;

import com.trolmastercard.sexmod.entity.GoblinEntity;
import com.trolmastercard.sexmod.entity.tribe.TribeManager;
import com.trolmastercard.sexmod.util.Point2I;
import com.trolmastercard.sexmod.util.WorldUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Biomes;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Save;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class GirlHouseGenerator extends WorldSavedData implements IWorldGenerator {
   static final String SAVED_DATA_NAME = "sexmod:generation";
   static final int SAME_GIRL_MIN_CHUNK_DISTANCE = 156;
   static final int DEFAULT_MIN_CHUNK_DISTANCE = 62;
   static final int GOBLIN_HOUSE_HALF_SIZE = 6;
   final double tribeSpawnChance = 0.004F;
   public static boolean housesEnabled = true;
   final List<GirlHouseGenerator.b> houseTemplates = new ArrayList<>();
   final List<GirlHouseGenerator.a> placedHouses = new ArrayList<>();
   private static GirlHouseGenerator instance = null;
   static boolean canGenerateHouses = true;

   public static GirlHouseGenerator getInstance() {
      if (instance == null) {
         instance = new GirlHouseGenerator();
      }

      return instance;
   }

   public GirlHouseGenerator(String string) {
      this();
   }

   private GirlHouseGenerator() {
      super("sexmod:generation");
      instance = this;
      this.houseTemplates
         .add(
            new GirlHouseGenerator.b(
               "ellie",
               new HashSet<>(Arrays.asList(Biomes.REDWOOD_TAIGA, Biomes.COLD_TAIGA, Biomes.TAIGA, Biomes.ROOFED_FOREST)),
               new Vec3i(30, 27, 26),
               9,
               true
            )
         );
      this.houseTemplates.add(new GirlHouseGenerator.b("jenny", new HashSet<>(Arrays.asList(Biomes.PLAINS, Biomes.FOREST)), new Vec3i(9, 4, 9), 1, true));
      // BUG (suspected): the "ellie" template is registered twice (see the identical entry
      // above); the second entry was probably meant to be a different girl's house.
      this.houseTemplates
         .add(
            new GirlHouseGenerator.b(
               "ellie",
               new HashSet<>(Arrays.asList(Biomes.REDWOOD_TAIGA, Biomes.COLD_TAIGA, Biomes.TAIGA, Biomes.ROOFED_FOREST)),
               new Vec3i(30, 27, 26),
               9,
               true
            )
         );
      this.houseTemplates
         .add(new GirlHouseGenerator.b("bia", new HashSet<>(Arrays.asList(Biomes.MUTATED_BIRCH_FOREST, Biomes.BIRCH_FOREST)), new Vec3i(11, 9, 15), 2, true));
      this.houseTemplates.add(new GirlHouseGenerator.b("luna", new HashSet<>(Arrays.asList(Biomes.OCEAN, Biomes.DEEP_OCEAN)), new Vec3i(3, 7, 10), 0, false));
   }

   public void clearPlacedHouses() {
      this.placedHouses.clear();
   }

   @SubscribeEvent
   public void onWorldSave(Save save) {
      World world = save.getWorld();
      world.getMapStorage().setData("sexmod:generation", this);
      this.markDirty();
   }

   @SubscribeEvent
   public void onWorldLoad(Load load) {
      World world = load.getWorld();
      world.getMapStorage().getOrLoadData(GirlHouseGenerator.class, "sexmod:generation");
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      this.clearPlacedHouses();
      NBTTagCompound nbt2 = nbt.getCompoundTag("sexmod:generation");
      int i = 0;

      while (true) {
         String string = nbt2.getString("sexmod:name" + i);
         String string2 = nbt2.getString("sexmod:pos" + i);
         if ("".equals(string)) {
            break;
         }

         if ("".equals(string2)) {
            break;
         }

         this.placedHouses.add(new GirlHouseGenerator.a(parsePoint(string2), string));
         i++;
      }
   }

   @Override
   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      // BUGFIX: a cleanup pass dropped this placeholder setTag; restore it so the
      // "sexmod:generation" compound exists even if the loop below fails midway
      // (matches the original bytecode exactly).
      nbt.setTag("sexmod:generation", new NBTTagCompound());
      NBTTagCompound nbt2 = new NBTTagCompound();
      int i = 0;

      for (GirlHouseGenerator.a var5 : this.placedHouses) {
         nbt2.setString("sexmod:name" + i, var5.girlName);
         nbt2.setString("sexmod:pos" + i, pointToString(var5.chunkPos));
         i++;
      }

      nbt.setTag("sexmod:generation", nbt2);
      return nbt;
   }

   static String pointToString(Point2I point2I) {
      return point2I.x + "|" + point2I.y;
   }

   static Point2I parsePoint(String string) {
      String[] stringArray = string.split("\\|");
      return new Point2I(Integer.parseInt(stringArray[0]), Integer.parseInt(stringArray[1]));
   }

   public void generate(Random random, int i, int i3, World world, IChunkGenerator iChunkGenerator, IChunkProvider iChunkProvider) {
      if (!housesEnabled) {
         return;
      }

      if (world.getWorldType() == WorldType.FLAT) {
         return;
      }

      this.trySpawnWildTribe(world, random, i, i3);
      this.tryGenerateGoblinHouse(world, random, i, i3);
      this.generateGirlHouses(random, i, i3, world);
   }

   void generateGirlHouses(Random random, int i, int i3, World world) {
      if (!canGenerateHouses) {
         return;
      }

      canGenerateHouses = false;

      for (GirlHouseGenerator.b var6 : this.houseTemplates) {
         this.generateHouse(var6, random, i, i3, world);
      }

      canGenerateHouses = true;
   }

   void generateHouse(GirlHouseGenerator.b template, Random random, int chunkX, int chunkZ, World world) {
      for (GirlHouseGenerator.a placedHouse : this.placedHouses) {
         int minChunkDistance = placedHouse.girlName.equals(template.girlName) ? SAME_GIRL_MIN_CHUNK_DISTANCE : DEFAULT_MIN_CHUNK_DISTANCE;
         if (placedHouse.chunkPos.distanceTo(chunkX, chunkZ) < (float)minChunkDistance) {
            return;
         }
      }

      int sizeX = template.size.getX();
      int sizeZ = template.size.getZ();
      int startX = chunkX * 16 + (16 - sizeX) / 2;
      int startZ = chunkZ * 16 + (16 - sizeZ) / 2;
      // BUGFIX (runtime): was a reflective getBiomeForCoordsCompat shim (old stripped dev jar
      // workaround). In production the runtime is SRG-named so the reflection threw
      // NoSuchMethodException, silently killing girl-house/goblin-lair worldgen.
      Biome biome = world.provider.getBiomeForCoords(new BlockPos(startX, 80, startZ));
      if (!template.allowedBiomes.contains(biome)) {
         return;
      }

      int maxHeight = Integer.MIN_VALUE;
      int minHeight = Integer.MAX_VALUE;

      for (int x = startX; x < startX + sizeX; x++) {
         for (int z = startZ; z < startZ + sizeZ; z++) {
            int groundHeight = WorldUtil.findGroundHeight(world, x, z);
            if (template.requiresLand && world.getBlockState(new BlockPos(x, groundHeight, z)).getBlock() == Blocks.WATER) {
               return;
            }

            if (groundHeight > maxHeight) {
               maxHeight = groundHeight;
            }

            if (groundHeight < minHeight) {
               minHeight = groundHeight;
            }
         }
      }

      if (maxHeight - minHeight > template.maxHeightDifference) {
         return;
      }

      int baseY = maxHeight;
      this.placedHouses.add(new GirlHouseGenerator.a(new Point2I(chunkX, chunkZ), template.girlName));
      template.template.generate(world, random, new BlockPos(startX, baseY, startZ));
      if (!template.requiresLand) {
         return;
      }

      boolean filledAnything = true;
      int fillY = baseY - 1;

      while (filledAnything) {
         filledAnything = false;
         Vec3i fillSize = new Vec3i(sizeX + 2, 0, sizeZ + 2);
         startX--;
         startZ--;

         for (int x = startX; x < startX + fillSize.getX(); x++) {
            for (int z = startZ; z < startZ + fillSize.getZ(); z++) {
               BlockPos pos = new BlockPos(x, fillY, z);
               IBlockState state = world.getBlockState(pos);
               if (state.getBlock().isPassable(world, pos)) {
                  world.setBlockState(pos, world.canSeeSky(pos) ? Blocks.GRASS.getDefaultState() : Blocks.DIRT.getDefaultState());
                  filledAnything = true;
               }
            }
         }

         fillY--;
      }
   }

   void trySpawnWildTribe(World world, Random random, int i, int i6) {
      if (random.nextDouble() > 0.004F) {
         return;
      }

      int i7 = i * 16 + 8;
      int i8 = i6 * 16 + 8;
      int i9 = WorldUtil.findGroundHeight(world, i7, i8);

      if (world.getBlockState(new BlockPos(i7, i9, i8)).getMaterial().isLiquid()) {
         return;
      }

      TribeManager.spawnWildTribeAt(world, new Vec3d((double)i7, (double)i9, (double)i8));
   }

   void tryGenerateGoblinHouse(World world, Random random, int n, int i6) {
      int i7 = 16 * n + 3;
      int i8 = 16 * i6 + 3;
      int i9 = random.nextInt(255);
      BlockPos blockPos = new BlockPos(i7, i9, i8);
      ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>();
      for (int i = 0; i <= GoblinEntity.LAIR_SIZE.getX(); ++i) {
         for (int j = -1; j <= GoblinEntity.LAIR_SIZE.getY(); ++j) {
            for (int k = 0; k <= GoblinEntity.LAIR_SIZE.getZ(); ++k) {
               BlockPos vec3i = blockPos.add(i, j, k);
               boolean bl = world.getBlockState(vec3i).getMaterial().isSolid();
               if (bl) {
                  continue;
               }
               // The floor (j == -1) and the ceiling (j == LAIR_SIZE.getY()) must be solid;
               // a non-solid block in either layer aborts the whole lair.
               if (j == -1 || j == GoblinEntity.LAIR_SIZE.getY()) {
                  return;
               }
               // Only positions along the lair walls can become spawn markers.
               if (i != 0 && i != GoblinEntity.LAIR_SIZE.getX() && k != 0 && k != GoblinEntity.LAIR_SIZE.getZ()) {
                  continue;
               }
               if (j != 0) {
                  continue;
               }
               if (!world.isAirBlock(vec3i)) {
                  continue;
               }
               if (!world.isAirBlock(vec3i.up())) {
                  continue;
               }
               arrayList.add(vec3i);
            }
         }
      }

      if (arrayList.isEmpty() || arrayList.size() > 4) {
         return;
      }

      Vec3i vec3i2 = null;
      for (BlockPos blockPos2 : arrayList) {
         Vec3i vec3i = blockPos2.subtract(blockPos.add(6, 0, 6));
         if (Math.abs(vec3i.getX()) == Math.abs(vec3i.getZ())) {
            continue;
         }
         if (Math.abs(vec3i.getX()) == Math.abs(vec3i.getZ()) - 1) {
            continue;
         }
         if (Math.abs(vec3i.getX()) - 1 == Math.abs(vec3i.getZ())) {
            continue;
         }
         vec3i2 = vec3i;
         break;
      }

      if (vec3i2 == null) {
         return;
      }

      Vec3i vec3i = new Vec3i(0, 0, 0);
      Rotation rotation;
      Vec3d throneOffset;
      float f = 0.0f;
      if (vec3i2.getZ() == -6) {
         rotation = Rotation.NONE;
         throneOffset = GoblinEntity.THRONE_AREA_OFFSET_YAW_180;
         f = 180.0f;
      } else if (vec3i2.getX() == 5) {
         rotation = Rotation.CLOCKWISE_90;
         throneOffset = GoblinEntity.THRONE_AREA_OFFSET_YAW_NEG90;
         vec3i = new Vec3i(GoblinEntity.LAIR_SIZE.getX() - 1, 0, 0);
         f = -90.0f;
      } else if (vec3i2.getZ() == 5) {
         rotation = Rotation.CLOCKWISE_180;
         throneOffset = GoblinEntity.THRONE_AREA_OFFSET_YAW_0;
         vec3i = new Vec3i(GoblinEntity.LAIR_SIZE.getX() - 1, 0, GoblinEntity.LAIR_SIZE.getZ() - 1);
      } else {
         rotation = Rotation.COUNTERCLOCKWISE_90;
         throneOffset = GoblinEntity.THRONE_AREA_OFFSET_YAW_90;
         vec3i = new Vec3i(0, 0, GoblinEntity.LAIR_SIZE.getZ() - 1);
         f = 90.0f;
      }
      new StructureTemplateGenerator("goblin").placeStructure(world, blockPos.add(0, -1, 0).add(vec3i), rotation);
      // BUGFIX (R-e): the result of Vec3d#add was discarded (Vec3d is immutable), so the
      // rotation offset was never applied to the throne spawn position of the goblin.
      throneOffset = throneOffset.add(vec3i.getX(), vec3i.getY(), vec3i.getZ());
      Vec3d vec3d = new Vec3d((double)blockPos.getX() + throneOffset.x + 0.5, (double)blockPos.getY() + throneOffset.y, (double)blockPos.getZ() + throneOffset.z + 0.5);
      GoblinEntity goblinEntity = new GoblinEntity(world, true, f, vec3d);
      goblinEntity.forceSpawn = true;
      world.spawnEntity(goblinEntity);
      world.getChunk(n, i6).markDirty();
   }

   static class a {
      Point2I chunkPos;
      String girlName;

      public a(Point2I point2I, String string) {
         this.chunkPos = point2I;
         this.girlName = string;
      }
   }

   static class b {
      public final String girlName;
      public final StructureTemplateGenerator template;
      public final HashSet<Biome> allowedBiomes;
      public final Vec3i size;
      public final boolean requiresLand;
      public final int maxHeightDifference;

      public b(String string, HashSet<Biome> set, Vec3i vec3i, int i, boolean flag) {
         this.girlName = string;
         this.allowedBiomes = set;
         this.size = vec3i;
         this.requiresLand = flag;
         this.maxHeightDifference = i;
         this.template = new StructureTemplateGenerator(string);
      }
   }
}
