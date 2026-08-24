package com.trolmastercard.sexmod.item;

import com.trolmastercard.sexmod.client.gui.KoboldTribeTaskWheelScreen;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.item.renderer.DragonStaffItemRenderer;
import com.trolmastercard.sexmod.network.GetTribeUIValuesPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent.Register;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import com.trolmastercard.sexmod.entity.KoboldEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockChest;

public class ItemDragonStaff extends Item implements IAnimatable {
   public static final ItemDragonStaff INSTANCE = new ItemDragonStaff();
   private final AnimationFactory factory = new AnimationFactory(this);

   public ItemDragonStaff() {
      this.setCreativeTab(CreativeTabs.TOOLS);
      this.maxStackSize = 1;
   }

   public static void init() {
      INSTANCE.setRegistryName("sexmod", "dragon_staff");
      INSTANCE.setTranslationKey("dragon_staff");
      MinecraftForge.EVENT_BUS.register(ItemDragonStaff.class);
   }

   @Override
   public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
      return new ActionResult<>(EnumActionResult.FAIL, player.getHeldItem(hand));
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
      ModelLoader.setCustomModelResourceLocation(INSTANCE, 0, new ModelResourceLocation("sexmod:dragon_staff"));
      INSTANCE.setTileEntityItemStackRenderer(new DragonStaffItemRenderer());
   }

   @Override
   public void registerControllers(AnimationData animationData) {
   }

   @Override
   public AnimationFactory getFactory() {
      return this.factory;
   }

   public static class a {
      @SubscribeEvent
      public void a(RightClickItem rightClickItem) {
         World world = rightClickItem.getWorld();
         if (!world.isRemote) {
            return;
         }

         EntityPlayer player = rightClickItem.getEntityPlayer();
         if (player.getHeldItem(EnumHand.MAIN_HAND).getItem() != ItemDragonStaff.INSTANCE
               && player.getHeldItem(EnumHand.OFF_HAND).getItem() != ItemDragonStaff.INSTANCE) {
            return;
         }

         if (KoboldEntity.tribeWaypoints.isEmpty()) {
            return;
         }

         this.a();
      }

      @SideOnly(Side.CLIENT)
      void a() {
         Minecraft.getMinecraft().displayGuiScreen(new KoboldTribeTaskWheelScreen());
         ModNetwork.network.sendToServer(new GetTribeUIValuesPacket());
      }

      @SubscribeEvent
      public void a(RightClickBlock rightClickBlock) {
         EntityPlayer player = rightClickBlock.getEntityPlayer();
         if (player.getHeldItem(EnumHand.MAIN_HAND).getItem() != ItemDragonStaff.INSTANCE
               && player.getHeldItem(EnumHand.OFF_HAND).getItem() != ItemDragonStaff.INSTANCE) {
            return;
         }

         Block block = rightClickBlock.getWorld().getBlockState(rightClickBlock.getPos()).getBlock();
         if (block instanceof BlockBed) {
            rightClickBlock.setCancellationResult(EnumActionResult.FAIL);
            rightClickBlock.setResult(Event.Result.DENY);
            rightClickBlock.setCanceled(true);
         }

         if (block instanceof BlockChest) {
            rightClickBlock.setCancellationResult(EnumActionResult.FAIL);
            rightClickBlock.setResult(Event.Result.DENY);
            rightClickBlock.setCanceled(true);
         }
      }

      private static RuntimeException a(RuntimeException runtimeException) {
         return runtimeException;
      }
   }
}
