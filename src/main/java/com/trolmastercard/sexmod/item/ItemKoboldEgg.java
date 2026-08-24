package com.trolmastercard.sexmod.item;

import com.trolmastercard.sexmod.EyeAndKoboldColor;
import com.trolmastercard.sexmod.entity.KoboldEggEntity;
import com.trolmastercard.sexmod.item.renderer.KoboldEggItemRenderer;
import java.util.UUID;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent.Register;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

public class ItemKoboldEgg extends Item implements IAnimatable {
   private final AnimationFactory factory = new AnimationFactory(this);
   public static ItemKoboldEgg INSTANCE = new ItemKoboldEgg();

   public ItemKoboldEgg() {
      this.setMaxStackSize(1);
   }

   public static void init() {
      INSTANCE.setRegistryName("sexmod", "kobold_egg_item");
      INSTANCE.setTranslationKey("kobold_egg_item");
      MinecraftForge.EVENT_BUS.register(ItemKoboldEgg.class);
   }

   @Override
   public void registerControllers(AnimationData animationData) {
   }

   @Override
   public AnimationFactory getFactory() {
      return this.factory;
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public static void registerModels(ModelRegistryEvent modelRegistryEvent) {
      ModelResourceLocation modelResourceLocation = new ModelResourceLocation("sexmod:kobold_egg_item");
      ModelLoader.setCustomMeshDefinition(INSTANCE, var1x -> modelResourceLocation);
      ModelBakery.registerItemVariants(INSTANCE, new ResourceLocation[]{modelResourceLocation});
      INSTANCE.setTileEntityItemStackRenderer(new KoboldEggItemRenderer());
   }

   @SubscribeEvent
   public static void registerItems(Register register2) {
      // The dev mappings type Item/Block only as *raw* IForgeRegistryEntry, so Register<Item> no longer
      // compiles; the raw parameter loses Forge's generic event filter, so re-check the registry type
      // to only react to the item-registry event (equivalent to the original Register<Item> handler).
      if (register2.getRegistry().getRegistrySuperType() != Item.class) {
         return;
      }
      register2.getRegistry().register(INSTANCE);
   }

   @SubscribeEvent
   public static void onRightClickBlock(RightClickBlock rightClickBlock) {
      World world = rightClickBlock.getWorld();
      ItemStack itemStack = rightClickBlock.getItemStack();
      Vec3d vec3d = rightClickBlock.getHitVec();

      if (world.isRemote) {
         return;
      }

      if (itemStack.getItem() != INSTANCE) {
         return;
      }

      KoboldEggEntity koboldEggEntity = new KoboldEggEntity(world);
      koboldEggEntity.setPosition(vec3d.x, vec3d.y, vec3d.z);
      koboldEggEntity.getDataManager().set(KoboldEggEntity.EGG_COLOR, EyeAndKoboldColor.getColorByWoolId(itemStack.getMetadata()).toString());
      NBTTagCompound nbt = itemStack.getTagCompound();

      if (nbt != null) {
         koboldEggEntity.tribeId = UUID.fromString(nbt.getString("tribeID"));
      }

      world.spawnEntity(koboldEggEntity);
      // BUGFIX (R-e): the egg was consumed even in creative mode; every other
      // consumable item in this mod checks capabilities.isCreativeMode first.
      if (!rightClickBlock.getEntityPlayer().capabilities.isCreativeMode) {
         itemStack.shrink(1);
      }
   }

}
