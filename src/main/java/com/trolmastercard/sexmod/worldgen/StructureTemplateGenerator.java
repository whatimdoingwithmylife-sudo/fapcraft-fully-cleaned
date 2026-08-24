package com.trolmastercard.sexmod.worldgen;

import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraft.world.gen.structure.template.Template;
import net.minecraft.world.gen.structure.template.TemplateManager;

public class StructureTemplateGenerator extends WorldGenerator implements StructureGenConstants {
   public String structureName;

   public StructureTemplateGenerator(String string) {
      this.structureName = string;
   }

   public void placeStructure(World world, BlockPos blockPos) {
      MinecraftServer minecraftServer = world.getMinecraftServer();
      TemplateManager templateManager = TEMPLATE_WORLD.getStructureTemplateManager();
      ResourceLocation resourceLocation = new ResourceLocation("sexmod", this.structureName);
      Template template = templateManager.get(minecraftServer, resourceLocation);
      if (template != null) {
         IBlockState blockState = world.getBlockState(blockPos);
         world.notifyBlockUpdate(blockPos, blockState, blockState, 3);
         template.addBlocksToWorld(world, blockPos, DEFAULT_PLACEMENT_SETTINGS);
      }
   }

   public void placeStructure(World world, BlockPos blockPos, Rotation rotation) {
      MinecraftServer minecraftServer = world.getMinecraftServer();
      TemplateManager templateManager = TEMPLATE_WORLD.getStructureTemplateManager();
      ResourceLocation resourceLocation = new ResourceLocation("sexmod", this.structureName);
      Template template = templateManager.get(minecraftServer, resourceLocation);
      if (template != null) {
         IBlockState blockState = world.getBlockState(blockPos);
         world.notifyBlockUpdate(blockPos, blockState, blockState, 2);
         template.addBlocksToWorld(world, blockPos, DEFAULT_PLACEMENT_SETTINGS.setRotation(rotation));
      }
   }

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      this.placeStructure(world, blockPos);
      return true;
   }
}
