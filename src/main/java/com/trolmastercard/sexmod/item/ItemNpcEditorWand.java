package com.trolmastercard.sexmod.item;

import com.trolmastercard.sexmod.entity.CharacterType;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.util.MiscUtil;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent.Register;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteract;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.LeftClickEmpty;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.trolmastercard.sexmod.client.gui.CharacterCustomizationScreen;
import com.trolmastercard.sexmod.custommodel.CustomModelManager;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.RayTraceResult;

public class ItemNpcEditorWand extends Item {
   public static final ItemNpcEditorWand INSTANCE = new ItemNpcEditorWand();

   public ItemNpcEditorWand() {
      this.setCreativeTab(CreativeTabs.TOOLS);
      this.maxStackSize = 1;
   }

   @Override
   public void onUpdate(ItemStack itemStack, World world, Entity entity, int i, boolean flag) {
      if (world.isRemote) {
         this.updateActiveState(entity, itemStack);
      }

      super.onUpdate(itemStack, world, entity, i, flag);
   }

   @SideOnly(Side.CLIENT)
   void updateActiveState(Entity entity, ItemStack itemStack) {
      if (!(entity instanceof EntityPlayer)) {
         return;
      }

      EntityPlayer entityPlayer = (EntityPlayer)entity;
      if (!itemStack.equals(entityPlayer.getHeldItemMainhand()) && !itemStack.equals(entityPlayer.getHeldItemOffhand())) {
         itemStack.setItemDamage(0);
         return;
      }

      RayTraceResult rayTraceResult = Minecraft.getMinecraft().objectMouseOver;
      itemStack.setItemDamage(rayTraceResult != null && GirlEntity.isGirl(rayTraceResult.entityHit) ? 1 : 0);
   }

   @SubscribeEvent
   public void onEntityInteract(EntityInteract entityInteract) {
      Entity target = entityInteract.getTarget();
      if (!(target instanceof GirlEntity)) {
         return;
      }

      if (!GirlEntity.isGirl(target)) {
         return;
      }

      EntityPlayer player = entityInteract.getEntityPlayer();
      if (player == null) {
         return;
      }

      ItemStack itemStack = player.getHeldItemMainhand();
      if (itemStack.getItem() != INSTANCE) {
         itemStack = player.getHeldItemOffhand();
      }

      if (itemStack.getItem() != INSTANCE) {
         return;
      }

      entityInteract.setCanceled(true);
      if (!entityInteract.getWorld().isRemote) {
         return;
      }

      if (CustomModelManager.modelLoadFailed) {
         CustomModelManager.modelLoadFailed = CustomModelManager.reloadModels(true) != 0;
      }

      if (CustomModelManager.modelLoadFailed) {
         return;
      }

      CharacterCustomizationScreen.openForGirl(((GirlEntity)target).getCustomizationGirl());
   }

   @SubscribeEvent
   public void onAttackEntity(AttackEntityEvent attackEntityEvent) {
      Entity entity = attackEntityEvent.getTarget();

      if (entity == null) {
         return;
      }

      if (!(entity instanceof GirlEntity)) {
         return;
      }

      EntityPlayer player = attackEntityEvent.getEntityPlayer();

      if (player == null) {
         return;
      }

      ItemStack itemStack = player.getHeldItemMainhand();
      if (itemStack.getItem() != INSTANCE) {
         itemStack = player.getHeldItemOffhand();
      }

      if (itemStack.getItem() != INSTANCE) {
         return;
      }

      attackEntityEvent.setCanceled(true);
      if (!player.world.isRemote) {
         return;
      }

      GirlEntity girl = (GirlEntity)entity;
      String string = girl.getCustomModel();
      String string2 = GirlEntity.encodeAppearanceIndices(GirlEntity.getAppearanceIndicesFor(girl.getGirlUuid()));
      player.sendMessage(new TextComponentString(String.format("%s's model-code: %s%s$%s", girl.getCharacterName(), TextFormatting.YELLOW, string, string2)));
      player.sendMessage(new TextComponentString(TextFormatting.ITALIC + "copied to clipboard"));
      MiscUtil.copyToClipboard(String.format("%s$%s", string, string2));
   }

   @SubscribeEvent
   public void onLeftClickBlock(LeftClickBlock leftClickBlock) {
      if (this.handleLeftClick(leftClickBlock.getEntityPlayer(), leftClickBlock.getWorld())) {
         leftClickBlock.setCanceled(true);
      }

   }

   @SubscribeEvent
   public void onLeftClickEmpty(LeftClickEmpty leftClickEmpty) {
      this.handleLeftClick(leftClickEmpty.getEntityPlayer(), leftClickEmpty.getWorld());
   }

   boolean handleLeftClick(EntityPlayer player, World world) {
      if (player == null) {
         return false;
      }

      ItemStack itemStack = player.getHeldItemMainhand();
      if (itemStack.getItem() != INSTANCE) {
         itemStack = player.getHeldItemOffhand();
      }

      if (itemStack.getItem() != INSTANCE) {
         return false;
      }

      if (!world.isRemote) {
         return true;
      }

      PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(player.getPersistentID());

      if (playerGirlEntity == null) {
         player.sendStatusMessage(new TextComponentString("you gotta turn into the girl, you want to copy the model-code off"), true);
         return true;
      }

      String string = playerGirlEntity.getCustomModel();
      String string2 = GirlEntity.encodeAppearanceIndices(GirlEntity.getAppearanceIndicesFor(playerGirlEntity.getGirlUuid()));
      player.sendMessage(
         new TextComponentString(
            String.format("%s's model-code: %s%s$%s", MiscUtil.capitalize(CharacterType.ofEntity(playerGirlEntity).toString()), TextFormatting.YELLOW, string, string2)
         )
      );
      player.sendMessage(new TextComponentString(TextFormatting.ITALIC + "copied to clipboard"));
      MiscUtil.copyToClipboard(String.format("%s$%s", string, string2));
      return true;
   }

   public static void init() {
      INSTANCE.setRegistryName("sexmod", "npc_editor_wand");
      INSTANCE.setTranslationKey("npc_editor_wand");
      MinecraftForge.EVENT_BUS.register(ItemNpcEditorWand.class);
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
      ModelLoader.setCustomModelResourceLocation(INSTANCE, 0, new ModelResourceLocation("sexmod:npc_editor_wand"));
      ModelLoader.setCustomModelResourceLocation(INSTANCE, 1, new ModelResourceLocation("sexmod:npc_editor_wand_active"));
   }

}
