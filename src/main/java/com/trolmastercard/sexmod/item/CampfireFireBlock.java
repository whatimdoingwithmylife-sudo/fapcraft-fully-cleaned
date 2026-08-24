package com.trolmastercard.sexmod.item;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent.Register;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class CampfireFireBlock extends BlockFire {
   public static final Block INSTANCE = new CampfireFireBlock();

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState blockState, Random random) {
   }

   public static void init() {
      INSTANCE.setRegistryName("sexmod", "fire");
      INSTANCE.setTranslationKey("fire");
      MinecraftForge.EVENT_BUS.register(CampfireFireBlock.class);
   }

   @SubscribeEvent
   public static void registerBlocks(Register register2) {
      // The dev mappings type Item/Block only as *raw* IForgeRegistryEntry, so Register<Block> no longer
      // compiles; the raw parameter loses Forge's generic event filter, so re-check the registry type
      // to only react to the block-registry event (equivalent to the original Register<Block> handler).
      if (register2.getRegistry().getRegistrySuperType() != Block.class) {
         return;
      }
      register2.getRegistry().register(INSTANCE);
   }
}
