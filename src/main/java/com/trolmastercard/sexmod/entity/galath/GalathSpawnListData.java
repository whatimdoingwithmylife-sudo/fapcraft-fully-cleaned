package com.trolmastercard.sexmod.entity.galath;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Save;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class GalathSpawnListData extends WorldSavedData {
   public static final List<BlockPos> galathSpawnPositions = new ArrayList<>();
   public static final List<BlockPos> manglelieSpawnPositions = new ArrayList<>();
   static final String NBT_KEY = "sexmod:galath_spawn_list";
   static final String DATA_NAME = "sexmod:galath_spawn_list";

   public GalathSpawnListData() {
      super("sexmod:galath_spawn_list");
   }

   public GalathSpawnListData(String string) {
      super("sexmod:galath_spawn_list");
   }

   public static void addSpawnPosition(BlockPos blockPos, List<BlockPos> list) {
      list.add(blockPos);
   }

   @SubscribeEvent
   public void onWorldSave(Save save) {
      World world = save.getWorld();
      world.getMapStorage().setData("sexmod:galath_spawn_list", this);
      this.markDirty();
   }

   @SubscribeEvent
   public void onWorldLoad(Load load) {
      World world = load.getWorld();
      world.getMapStorage().getOrLoadData(GalathSpawnListData.class, "sexmod:galath_spawn_list");
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      NBTTagCompound nbt2 = nbt.getCompoundTag("sexmod:galath_spawn_list");
      this.readPositionsFromNBT(nbt2, "", galathSpawnPositions);
      this.readPositionsFromNBT(nbt2, "mang", manglelieSpawnPositions);
   }

   @Override
   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      NBTTagCompound nbt2 = new NBTTagCompound();
      this.writePositionsToNBT(nbt2, "", galathSpawnPositions);
      this.writePositionsToNBT(nbt2, "mang", manglelieSpawnPositions);
      nbt.setTag("sexmod:galath_spawn_list", nbt2);
      return nbt;
   }

   void writePositionsToNBT(NBTTagCompound nbt, String string, List<BlockPos> list) {
      nbt.setInteger("sexmod:pos_amount" + string, list.size());
      int i = 0;

      for (BlockPos var6 : list) {
         nbt.setInteger("sexmod:x" + string + i, var6.getX());
         nbt.setInteger("sexmod:y" + string + i, var6.getY());
         nbt.setInteger("sexmod:z" + string + i, var6.getZ());
         i++;
      }
   }

   void readPositionsFromNBT(NBTTagCompound nbt, String string, List<BlockPos> list) {
      list.clear();
      int i = nbt.getInteger("sexmod:pos_amount" + string);
      int i3 = 0;

      while (i3 < i) {
         list.add(
            new BlockPos(nbt.getInteger("sexmod:x" + string + i3), nbt.getInteger("sexmod:y" + string + i3), nbt.getInteger("sexmod:z" + string + i3))
         );
         i3++;
      }

   }

}
