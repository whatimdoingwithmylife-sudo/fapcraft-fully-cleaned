package com.trolmastercard.sexmod.item;

import com.trolmastercard.sexmod.item.renderer.AlliesLampItemRenderer;
import com.trolmastercard.sexmod.util.VectorUtil;
import java.util.HashSet;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.storage.loot.LootEntryItem;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.LootTableList;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraft.world.storage.loot.functions.LootFunction;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.RegistryEvent.Register;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import com.trolmastercard.sexmod.entity.AllieEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.WorldUtil;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;

public class ItemAlliesLamp extends Item implements IAnimatable {
   static final String ALLIE_IN_USE_KEY = "sexmodAllieInUse";
   static final String ALLIE_IN_USE_TICKS_KEY = "sexmodAllieInUseTicks";
   public static final String USES_KEY = "sexmodUses";
   public static final String ALLIE_ID_KEY = "sexmodAllieID";
   static final Integer SUMMON_TICK = 95;
   static final Integer PARTICLE_START_TICK = 50;
   public static final int PARTICLE_COUNT = 150;
   public static final float PARTICLE_SPREAD = 0.75F;
   public static final ItemAlliesLamp INSTANCE = new ItemAlliesLamp();
   private final AnimationFactory factory = new AnimationFactory(this);
   AnimationController<ItemAlliesLamp> controller;

   public ItemAlliesLamp() {
      this.setCreativeTab(CreativeTabs.MISC);
      this.maxStackSize = 1;
   }

   public static void init() {
      INSTANCE.setRegistryName("sexmod", "allies_lamp");
      INSTANCE.setTranslationKey("allies_lamp");
      MinecraftForge.EVENT_BUS.register(ItemAlliesLamp.class);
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
      ModelLoader.setCustomModelResourceLocation(INSTANCE, 0, new ModelResourceLocation("sexmod:allies_lamp"));
      // BUGFIX (runtime): reflective shim replaced by the original direct call.
      INSTANCE.setTileEntityItemStackRenderer(new AlliesLampItemRenderer());
   }



   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onRenderGameOverlay(Pre pre) {
      NBTTagCompound nbt = Minecraft.getMinecraft().player.getEntityData();

      if (nbt.getBoolean("sexmodAllieInUse")) {
         pre.setCanceled(true);
      }

   }

   @SubscribeEvent
   public void onLootTableLoad(LootTableLoadEvent lootTableLoadEvent) {
      HashSet set = new HashSet();
      set.add(LootTableList.CHESTS_ABANDONED_MINESHAFT);
      set.add(LootTableList.CHESTS_DESERT_PYRAMID);
      set.add(LootTableList.CHESTS_SIMPLE_DUNGEON);
      set.add(LootTableList.CHESTS_WOODLAND_MANSION);
      if (set.contains(lootTableLoadEvent.getName())) {
         // BUGFIX (runtime): reflective loot shims only resolved names in the dev
         // environment; production (SRG runtime) threw NoSuchMethodException and
         // broke loot injection. Restored the original direct calls.
         LootPool lootPool = lootTableLoadEvent.getTable().getPool("pool3");
         if (lootPool == null) {
            lootPool = lootTableLoadEvent.getTable().getPool("pool2");
         }

         if (lootPool != null) {
            lootPool.addEntry(new LootEntryItem(INSTANCE, 5, 0, new LootFunction[0], new LootCondition[0], "sexmod:allies_lamp"));
         }

      }
   }

   @Override
   public void registerControllers(AnimationData animationData) {
      this.controller = new AnimationController<>(this, "controller", 2.0F, this::animationPredicate);
      animationData.addAnimationController(this.controller);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void addInformation(ItemStack itemStack, World world, List<String> list, ITooltipFlag iTooltipFlag) {
      NBTTagCompound nbt = itemStack.getTagCompound();

      if (nbt == null) {
         return;
      }

      int i = 3 - itemStack.getTagCompound().getInteger("sexmodUses");

      if (i == 0) {
         list.add("no wishes left");
      } else if (i == 1) {
         list.add("1 wish left");
      } else if (i == 2) {
         list.add("2 wishes left");
      }
   }

   @SideOnly(Side.CLIENT)
   protected <segs extends IAnimatable> PlayState animationPredicate(AnimationEvent<segs> animationEvent) {
      EntityPlayerSP playerSp = Minecraft.getMinecraft().player;
      NBTTagCompound nbt = playerSp.getEntityData();
      boolean flag = nbt.getBoolean("sexmodAllieInUse");

      if (!flag) {
         animationEvent.getController().clearAnimationCache();
         return PlayState.STOP;
      }

      animationEvent.getController().setAnimation(new AnimationBuilder().addAnimation("animation.lamp.rub", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
      return PlayState.CONTINUE;
   }

   @Override
   public void onUpdate(ItemStack itemStack, World world, Entity entity, int n, boolean bl) {
      if (!(entity instanceof EntityPlayer)) {
         return;
      }

      EntityPlayer entityPlayer = (EntityPlayer)entity;
      NBTTagCompound nBTTagCompound2 = entity.getEntityData();
      if (!itemStack.equals(entityPlayer.getHeldItemMainhand()) && !itemStack.equals(entityPlayer.getHeldItemOffhand())) {
         return;
      }

      if (!nBTTagCompound2.getBoolean(ALLIE_IN_USE_KEY)) {
         return;
      }

      int i = nBTTagCompound2.getInteger(ALLIE_IN_USE_TICKS_KEY);
      nBTTagCompound2.setInteger(ALLIE_IN_USE_TICKS_KEY, i + 1);
      if (i > PARTICLE_START_TICK && i < SUMMON_TICK) {
         double d = (float)(i - PARTICLE_START_TICK) / (float)(SUMMON_TICK - PARTICLE_START_TICK);
         d = MathUtil.easeInOutSine(d);
         Vec3d vec3d = new Vec3d(0.0, (double)entityPlayer.eyeHeight * (1.0 - d), 0.0);
         WorldUtil.spawnParticleRing(world, EnumParticleTypes.CRIT_MAGIC, this.getSummonPosition(entityPlayer).add(vec3d), (int)(d * 150.0), d * 0.75, d);
      }

      if (i < SUMMON_TICK) {
         return;
      }

      WorldUtil.spawnParticleRing(world, EnumParticleTypes.CRIT_MAGIC, this.getSummonPosition(entityPlayer), 150, 0.75, 2.0);
      nBTTagCompound2.setBoolean(ALLIE_IN_USE_KEY, false);
      nBTTagCompound2.setInteger(ALLIE_IN_USE_TICKS_KEY, 0);
      if (world.isRemote) {
         AnimationInputLock.setInputEnabled(false);
         return;
      }

      NBTTagCompound nBTTagCompound = itemStack.getTagCompound();
      if (nBTTagCompound == null) {
         nBTTagCompound = new NBTTagCompound();
      }
      nBTTagCompound.setInteger(USES_KEY, nBTTagCompound.getInteger(USES_KEY) + 1);
      AllieEntity allieEntity2 = new AllieEntity(entityPlayer.world, entityPlayer.getHeldItemMainhand());
      allieEntity2.setPartnerUuid(entityPlayer.getPersistentID());
      Vec3d vec3d = this.getSummonPosition(entityPlayer);
      allieEntity2.setPositionAndRotation(vec3d.x, vec3d.y, vec3d.z, entityPlayer.rotationYaw + 180.0f, entityPlayer.rotationPitch);
      allieEntity2.setTargetPosition(allieEntity2.getPositionVector());
      allieEntity2.setSyncedYaw(entityPlayer.rotationYaw + 180.0f);
      allieEntity2.setShouldBeAtTargetPos(true);
      allieEntity2.setNoGravity(true);
      allieEntity2.noClip = true;
      entityPlayer.world.spawnEntity(allieEntity2);
      BlockPos blockPos = allieEntity2.getPosition().add(0, -1, 0);
      if (allieEntity2.world.getBlockState(blockPos).getBlock().equals(Blocks.SAND)) {
         allieEntity2.setCurrentAction(SexAction.SUMMON_SAND);
      } else {
         allieEntity2.setCurrentAction(allieEntity2.isFirstWish() ? SexAction.SUMMON : SexAction.SUMMON_NORMAL);
      }
      itemStack.setTagCompound(nBTTagCompound);
   }

   Vec3d getSummonPosition(EntityPlayer player) {
      return player.getPositionVector().add(VectorUtil.rotateYaw(new Vec3d(0.0, 0.0, 2.0), player.rotationYawHead));
   }

   @Override
   public AnimationFactory getFactory() {
      return this.factory;
   }

   public static class a {
      @SubscribeEvent
      public void a(PlayerLoggedOutEvent playerLoggedOutEvent) {
         playerLoggedOutEvent.player.getEntityData().setBoolean("sexmodAllieInUse", false);
      }

      @SubscribeEvent
      public void a(RightClickItem rightClickItem) {
         EntityPlayer player = rightClickItem.getEntityPlayer();
         EnumHand hand = rightClickItem.getHand();
         ItemStack heldItem = player.getHeldItem(hand);
         if (PlayerGirlEntity.hasGirlForPlayer(player)) {
            return;
         }

         if (player.world.isRemote && !AnimationInputLock.isInputEnabled()) {
            return;
         }

         if (!player.world.isRemote) {
            for (GirlEntity girl : GirlEntity.getAllGirls()) {
               if (girl.isDead || !(girl instanceof AllieEntity)) {
                  continue;
               }

               AllieEntity allie = (AllieEntity)girl;
               ItemStack lampStack = allie.getDataManager().get(AllieEntity.LAMP);
               if (heldItem.equals(lampStack)) {
                  return;
               }
            }
         }

         if (heldItem.getItem() != ItemAlliesLamp.INSTANCE) {
            return;
         }

         NBTTagCompound nbt = heldItem.getTagCompound();
         if (nbt != null && nbt.getInteger(USES_KEY) >= 3) {
            return;
         }

         NBTTagCompound playerData = player.getEntityData();
         if (playerData.getBoolean(ALLIE_IN_USE_KEY)) {
            return;
         }

         playerData.setBoolean(ALLIE_IN_USE_KEY, true);
         playerData.setInteger(ALLIE_IN_USE_TICKS_KEY, 0);
      }
   }
}
