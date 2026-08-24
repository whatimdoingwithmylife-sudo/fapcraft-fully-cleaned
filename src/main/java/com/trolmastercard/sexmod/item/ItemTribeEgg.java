package com.trolmastercard.sexmod.item;

import com.trolmastercard.sexmod.entity.tribe.TribeManager;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.RayTraceResult.Type;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent.Register;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemTribeEgg extends Item {
   public static final ItemTribeEgg INSTANCE = new ItemTribeEgg();

   public ItemTribeEgg() {
      this.setCreativeTab(CreativeTabs.MISC);
      this.maxStackSize = 1;
   }

   @Override
   public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
      ItemStack itemStack = player.getHeldItem(hand);
      Vec3d vec3d = player.getPositionEyes(0.0F);
      Vec3d vec3d2 = player.getLook(0.0F);
      Vec3d vec3d3 = vec3d.add(vec3d2.x * 5.0, vec3d2.y * 5.0, vec3d2.z * 5.0);
      RayTraceResult rayTraceResult = world.rayTraceBlocks(vec3d, vec3d3, false, false, true);

      if (rayTraceResult == null) {
         return new ActionResult<>(EnumActionResult.FAIL, player.getHeldItem(hand));
      }

      if (rayTraceResult.typeOfHit == Type.MISS) {
         return new ActionResult<>(EnumActionResult.FAIL, player.getHeldItem(hand));
      }

      if (!player.capabilities.isCreativeMode) {
         itemStack.shrink(1);
      }

      if (!world.isRemote) {
         TribeManager.spawnWildTribeAt(world, rayTraceResult.hitVec);
      }

      return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
   }

   public static void init() {
      INSTANCE.setRegistryName("sexmod", "tribe_egg");
      INSTANCE.setTranslationKey("tribe_egg");
      MinecraftForge.EVENT_BUS.register(ItemTribeEgg.class);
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

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public static void registerModels(ModelRegistryEvent modelRegistryEvent) {
      ModelLoader.setCustomModelResourceLocation(INSTANCE, 0, new ModelResourceLocation("sexmod:tribe_egg"));
   }

}
