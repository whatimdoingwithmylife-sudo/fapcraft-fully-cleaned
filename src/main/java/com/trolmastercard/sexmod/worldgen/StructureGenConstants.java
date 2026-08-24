package com.trolmastercard.sexmod.worldgen;

import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraftforge.fml.common.FMLCommonHandler;

public interface StructureGenConstants {
   WorldServer TEMPLATE_WORLD = FMLCommonHandler.instance().getMinecraftServerInstance().getWorld(0);
   PlacementSettings DEFAULT_PLACEMENT_SETTINGS = new PlacementSettings()
      .setChunk(null)
      .setIgnoreEntities(false)
      .setMirror(Mirror.NONE)
      .setRotation(Rotation.NONE);
}
