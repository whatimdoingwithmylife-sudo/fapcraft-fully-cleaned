package com.trolmastercard.sexmod.item;

import net.minecraft.item.Item;
import net.minecraftforge.common.MinecraftForge;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

public class ItemWinchester extends Item implements IAnimatable {
   public static final ItemWinchester INSTANCE = new ItemWinchester();
   private final AnimationFactory factory = new AnimationFactory(this);

   public static void init() {
      INSTANCE.setRegistryName("sexmod", "winchester");
      INSTANCE.setTranslationKey("winchester");
      MinecraftForge.EVENT_BUS.register(ItemWinchester.class);
   }

   @Override
   public void registerControllers(AnimationData animationData) {
   }

   @Override
   public AnimationFactory getFactory() {
      return this.factory;
   }
}
