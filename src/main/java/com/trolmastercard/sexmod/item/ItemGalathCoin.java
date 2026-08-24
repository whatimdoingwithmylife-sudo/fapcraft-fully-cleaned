package com.trolmastercard.sexmod.item;

import com.trolmastercard.sexmod.entity.GalathEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.entity.galath.GalathOwnershipData;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.item.renderer.GalathCoinItemRenderer;
import com.trolmastercard.sexmod.network.InformOfOwnershipPacket;
import java.util.ConcurrentModificationException;
import java.util.Random;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent.Register;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteract;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import com.trolmastercard.sexmod.render.util.MagicParticle;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.VectorUtil;
import software.bernie.geckolib3.core.builder.ILoopType;
import software.bernie.geckolib3.core.builder.AnimationBuilder;

public class ItemGalathCoin extends Item implements IAnimatable {
   public static final ItemGalathCoin INSTANCE = new ItemGalathCoin();
   public static final long SUMMON_DURATION = 4000L;
   public static final long STREAM_START = 1000L;
   public static final long STREAM_END = 3000L;
   public static final float HAND_OFFSET_X = 0.1F;
   public static final float HAND_OFFSET_Y = -0.01F;
   public static final float PITCH_OFFSET_FACTOR = 0.0015F;
   public static final float SUMMON_DISTANCE = 2.0F;
   public static final float PARTICLE_HEIGHT_OFFSET = 1.5F;
   public static final float PARTICLE_SPEED_SCALE = 0.03F;
   public static final float PARTICLE_COUNT = 100.0F;
   public static final float MAGIC_PARTICLE_SCALE = 0.2F;
   public static final float PARTICLE_SPREAD = 1.5F;
   public static final String ACTIVATION_TIME_KEY = "sexmod:galath_coin_activation_time";
   public static final String DEACTIVATION_TIME_KEY = "sexmod:galath_coin_deactivation_time";
   public static final String DE_SUMMONING_ANIMATION_KEY = "sexmod:galath_coin_de_summoning_animation_time";
   public static final String TOOLTIP_TEXT = "Defeating a succubus makes her accept the victor as her master, granting him a coin to which her soul is bound. Using the coin summons her, offering services on demand. If her master uses the coin on her or goes too far, she returns to the coin";
   private final AnimationFactory factory = new AnimationFactory(this);
   AnimationController<ItemGalathCoin> controller;

   public ItemGalathCoin() {
      this.maxStackSize = 1;
   }

   public static void init() {
      INSTANCE.setRegistryName("sexmod", "galath_coin");
      INSTANCE.setTranslationKey("galath_coin");
      MinecraftForge.EVENT_BUS.register(ItemGalathCoin.class);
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
      ModelLoader.setCustomModelResourceLocation(INSTANCE, 0, new ModelResourceLocation("sexmod:galath_coin"));
      INSTANCE.setTileEntityItemStackRenderer(new GalathCoinItemRenderer());
   }

   @Override
   public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
      NBTTagCompound nbt = player.getEntityData();
      ActionResult actionResult = new ActionResult<>(EnumActionResult.FAIL, player.getHeldItem(hand));

      if (nbt.getLong("sexmod:galath_coin_deactivation_time") != 0L) {
         return actionResult;
      }

      if (nbt.getLong("sexmod:galath_coin_activation_time") != 0L) {
         return actionResult;
      }

      if (!this.canActivateCoin(world, player)) {
         world.playSound(player.posX, player.posY, player.posZ, ModSounds.MISC_BEEW[0], SoundCategory.PLAYERS, 1.0F, 1.0F, false);
         return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
      }

      world.playSound(player.posX, player.posY, player.posZ, ModSounds.MISC_WEOWEO[1], SoundCategory.PLAYERS, 1.0F, 1.0F, false);
      nbt.setLong("sexmod:galath_coin_activation_time", System.currentTimeMillis());
      return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
   }

   boolean canActivateCoin(World world, EntityPlayer entityPlayer) {
      if (world.isRemote) {
         return !GalathOwnershipData.galathSummoned;
      }

      return !GalathOwnershipData.hasGalath(entityPlayer.getPersistentID());
   }

   @SubscribeEvent
   public void onEntityInteract(EntityInteract entityInteract) {
      EntityPlayer player = entityInteract.getEntityPlayer();
      ItemStack itemStack = player.getHeldItem(entityInteract.getHand());

      if (!INSTANCE.equals(itemStack.getItem())) {
         return;
      }

      Entity entity = entityInteract.getTarget();

      if (!(entity instanceof GalathEntity)) {
         return;
      }

      GalathEntity galathEntity = (GalathEntity)entity;

      if (!player.getPersistentID().equals(galathEntity.getMasterUuid())) {
         return;
      }

      player.world.playSound(player.posX, player.posY, player.posZ, ModSounds.MISC_WEOWEO[0], SoundCategory.PLAYERS, 1.0F, 1.0F, false);
      player.getEntityData().setLong("sexmod:galath_coin_deactivation_time", System.currentTimeMillis());
      entityInteract.setCanceled(true);
   }

   @Override
   public void onUpdate(ItemStack itemStack, World world, Entity entity, int n, boolean bl) {
      super.onUpdate(itemStack, world, entity, n, bl);
      if (!(entity instanceof EntityPlayer)) {
         return;
      }

      EntityPlayer entityPlayer = (EntityPlayer)entity;
      NBTTagCompound nBTTagCompound = entityPlayer.getEntityData();
      long l3 = nBTTagCompound.getLong(ACTIVATION_TIME_KEY);
      long l2 = nBTTagCompound.getLong(DEACTIVATION_TIME_KEY);
      long l = System.currentTimeMillis();
      this.updateActivation(entityPlayer, nBTTagCompound, l, l3);
      this.updateDeactivation(entityPlayer, nBTTagCompound, l, l2);
      if (l2 != 0L && l > l2 + 4000L) {
         nBTTagCompound.setLong(DEACTIVATION_TIME_KEY, 0L);
         nBTTagCompound.setBoolean(DE_SUMMONING_ANIMATION_KEY, false);
      }

      if (!world.isRemote) {
         return;
      }

      this.spawnSummonStreamParticles(entityPlayer, l, l3);
      this.spawnDesummonStreamParticles(entityPlayer, l, l2);
   }

   @SideOnly(Side.CLIENT)
   void spawnDesummonStreamParticles(EntityPlayer entityPlayer, long l, long l2) {
      if (l2 == 0L) {
         return;
      }
      if (l <= l2 + 1000L) {
         return;
      }
      if (l >= l2 + 3000L) {
         return;
      }
      GalathEntity galathEntity = null;
      try {
         for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
            if (girlEntity.isDead) {
               continue;
            }
            if (!girlEntity.world.isRemote) {
               continue;
            }
            if (!(girlEntity instanceof GalathEntity)) {
               continue;
            }
            if (!entityPlayer.equals(girlEntity.getMasterPlayer())) {
               continue;
            }
            galathEntity = (GalathEntity)girlEntity;
            break;
         }
      }
      catch (ConcurrentModificationException concurrentModificationException) {
         // BUG (suspected): CME swallowed by ZKM; GirlEntity.getAllGirls() is mutated
         // concurrently while this runs on the client render/update thread, so the
         // particle stream silently stops when the race hits.
      }
      if (galathEntity == null) {
         return;
      }
      Vec3d vec3d = galathEntity.getTargetPosition().add(0.0, 1.5, 0.0);
      Vec3d vec3d2 = entityPlayer.getPositionVector().add(0.0, entityPlayer.getEyeHeight(), 0.0);
      int n = entityPlayer.getHeldItemMainhand().getItem().equals(INSTANCE) ? 1 : -1;
      Vec3d vec3d3 = vec3d2.add(VectorUtil.rotateYaw((float)n * 0.1f, -0.01f + entityPlayer.rotationPitch * 0.0015f, 0.0, entityPlayer.renderYawOffset));
      float f = (float)(l - l2 - 1000L) / 2000.0f;
      Vec3d vec3d4 = MathUtil.lerp(vec3d, vec3d3, (double)f);
      MagicParticle.baseScale = 0.2f;
      Minecraft.getMinecraft().effectRenderer.addEffect(new MagicParticle(entityPlayer.world, vec3d4.x, vec3d4.y, vec3d4.z));
   }

   @SideOnly(Side.CLIENT)
   void markGalathSummoned(EntityPlayer player2) {
      if (!Minecraft.getMinecraft().player.getPersistentID().equals(player2.getPersistentID())) {
         return;
      }

      GalathOwnershipData.galathSummoned = true;
   }

   @SideOnly(Side.CLIENT)
   void spawnSummonStreamParticles(EntityPlayer entityPlayer, long l, long l2) {
      if (l <= l2 + 1000L || l >= l2 + 3000L) {
         return;
      }

      Vec3d vec3d2 = entityPlayer.getPositionVector().add(0.0, entityPlayer.getEyeHeight(), 0.0);
      int n = entityPlayer.getHeldItemMainhand().getItem().equals(INSTANCE) ? 1 : -1;

      Vec3d vec3d3 = vec3d2.add(VectorUtil.rotateYaw((float)n * 0.1f, -0.01f + entityPlayer.rotationPitch * 0.0015f, 0.0, entityPlayer.renderYawOffset));
      Vec3d vec3d4 = vec3d2.add(entityPlayer.getLookVec().normalize().scale(2.0));
      float f = (float)(l - l2 - 1000L) / 2000.0f;
      Vec3d vec3d5 = MathUtil.lerp(vec3d3, vec3d4, (double)f);
      MagicParticle.baseScale = 0.2f;
      Minecraft.getMinecraft().effectRenderer.addEffect(new MagicParticle(entityPlayer.world, vec3d5.x, vec3d5.y, vec3d5.z));
   }

   @SubscribeEvent
   public void onPlayerChangedDimension(PlayerChangedDimensionEvent playerChangedDimensionEvent) {
      EntityPlayer player2 = playerChangedDimensionEvent.player;

      if (player2.world.isRemote) {
         return;
      }

      UUID uuid = GalathOwnershipData.getGalathUuid(player2);
      GirlEntity girl = GirlEntity.getGirlByUuidServer(uuid);

      if (girl == null) {
         return;
      }

      GalathOwnershipData.despawnGalath((GalathEntity)girl);
      ModNetwork.network.sendTo(new InformOfOwnershipPacket(false), (EntityPlayerMP)player2);
   }

   void updateActivation(EntityPlayer player, NBTTagCompound nbt, long l, long l3) {
      if (l3 == 0L) {
         return;
      }

      if (l - l3 <= 4000L) {
         return;
      }

      nbt.setLong("sexmod:galath_coin_activation_time", 0L);
      Vec3d vec3d = player.getPositionVector().add(0.0, (double)player.getEyeHeight(), 0.0);
      Vec3d vec3d2 = vec3d.add(player.getLookVec().normalize().scale(2.0));
      Random random = player.getRNG();
      int i = 0;

      while ((float)i < 100.0F) {
         player.world
            .spawnParticle(
               EnumParticleTypes.DRAGON_BREATH,
               vec3d2.x,
               vec3d2.y,
               vec3d2.z,
               (double)((2.0F * random.nextFloat() - 1.0F) * 0.2F),
               (double)((2.0F * random.nextFloat() - 1.0F) * 0.2F),
               (double)((2.0F * random.nextFloat() - 1.0F) * 0.2F)
            );
         i++;
      }

      World world2 = player.world;

      if (world2.isRemote) {
         this.markGalathSummoned(player);
         return;
      }

      GalathEntity galathEntity = new GalathEntity(player.world, player, vec3d2);

      galathEntity.setPositionAndUpdate(vec3d2.x, vec3d2.y, vec3d2.z);
      GalathOwnershipData.registerOwnership(player, galathEntity);
      player.world.spawnEntity(galathEntity);
      if (GalathOwnershipData.hasManglelie(player.getPersistentID())) {
         galathEntity.trySpawnManglelie();
      }

   }

   void desummonGalath(EntityPlayer player) {
      if (player.world.isRemote) {
         this.playClientDesummonEffect(player);
         return;
      }

      this.desummonOwnedGalath(player);
   }

   void desummonOwnedGalath(EntityPlayer player) {
      UUID uuid = GalathOwnershipData.getGalathUuid(player);
      GirlEntity girl = GirlEntity.getGirlByUuidServer(uuid);

      if (girl instanceof GalathEntity) {
         desummonGalath((GalathEntity)girl);
      }

   }

   public static void desummonGalath(GalathEntity galathEntity) {
      galathEntity.setCurrentAction(SexAction.GALATH_DE_SUMMON);
      galathEntity.onDesummon();
      galathEntity.setShouldBeAtTargetPos(true);
      galathEntity.setTargetPosition(galathEntity.getPositionVector());
      galathEntity.setSyncedYaw(galathEntity.rotationYaw);
   }

   @SideOnly(Side.CLIENT)
   void playClientDesummonEffect(EntityPlayer player) {
      GalathEntity galathEntity = null;

      try {
         // BUG (suspected): CME swallowed by ZKM; GirlEntity.getAllGirls() is mutated
         // concurrently while this runs on the client render/update thread, so the
         // desummon effect silently does nothing when the race hits.
         for (GirlEntity girl : GirlEntity.getAllGirls()) {
            if (girl.isDead) {
               continue;
            }
            if (!girl.world.isRemote) {
               continue;
            }
            if (!(girl instanceof GalathEntity)) {
               continue;
            }
            if (!player.equals(girl.getMasterPlayer())) {
               continue;
            }

            galathEntity = (GalathEntity)girl;
            break;
         }
      } catch (ConcurrentModificationException concurrentModificationException5) {
      }

      if (galathEntity == null) {
         return;
      }

      spawnDesummonParticles(player, galathEntity);
   }

   @SideOnly(Side.CLIENT)
   public static void spawnDesummonParticles(UUID uuid, GalathEntity galathEntity) {
      World world2 = galathEntity.world;

      Vec3d vec3d = galathEntity.shouldBeAtTargetPos() ? galathEntity.getTargetPosition() : galathEntity.getPositionVector();
      Vec3d vec3d3 = vec3d.add(0.0, 1.5, 0.0);
      Random random = galathEntity.getRNG();

      for (int i = 0; (float)i < 100.0F; i++) {
         Vec3d vec3d4 = new Vec3d(
            (double)((random.nextFloat() * 2.0F - 1.0F) * 1.5F),
            (double)((random.nextFloat() * 2.0F - 1.0F) * 1.5F),
            (double)((random.nextFloat() * 2.0F - 1.0F) * 1.5F)
         );
         Vec3d vec3d5 = vec3d3.add(vec3d4);
         Vec3d vec3d6 = vec3d4.scale(-0.03F);
         world2.spawnParticle(EnumParticleTypes.DRAGON_BREATH, vec3d5.x, vec3d5.y, vec3d5.z, vec3d6.x, vec3d6.y, vec3d6.z);
      }

      if (Minecraft.getMinecraft().player.getPersistentID().equals(uuid)) {
         GalathOwnershipData.galathSummoned = false;
      }

   }

   public static void spawnDesummonParticles(EntityPlayer player, GalathEntity galathEntity) {
      spawnDesummonParticles(player.getPersistentID(), galathEntity);
   }

   void updateDeactivation(EntityPlayer entityPlayer, NBTTagCompound nBTTagCompound, long l, long l2) {
      if (l2 == 0L) {
         return;
      }

      long l5 = l - l2;
      World world = entityPlayer.world;
      if (!nBTTagCompound.getBoolean(DE_SUMMONING_ANIMATION_KEY)) {
         int n = world.isRemote ? 0 : 150;
         if (l5 > 1000L - (long)n) {
            nBTTagCompound.setBoolean(DE_SUMMONING_ANIMATION_KEY, true);
            this.desummonGalath(entityPlayer);
         }
      }

      if (world.isRemote) {
         return;
      }

      if (l - l2 <= 3000L) {
         return;
      }

      UUID uUID = GalathOwnershipData.getGalathUuid(entityPlayer);
      GirlEntity girlEntity = GirlEntity.getGirlByUuidServer(uUID);
      if (!(girlEntity instanceof GalathEntity)) {
         return;
      }

      GalathOwnershipData.despawnGalath((GalathEntity)girlEntity);
   }

   @Override
   public void registerControllers(AnimationData animationData) {
      this.controller = new AnimationController<>(this, "controller", 0.0F, this::animationPredicate);
      animationData.addAnimationController(this.controller);
   }

   @SideOnly(Side.CLIENT)
   protected <segs extends IAnimatable> PlayState animationPredicate(AnimationEvent<segs> animationEvent) {
      NBTTagCompound nBTTagCompound = Minecraft.getMinecraft().player.getEntityData();
      if (nBTTagCompound.getLong(ACTIVATION_TIME_KEY) == 0L && nBTTagCompound.getLong(DEACTIVATION_TIME_KEY) == 0L) {
         animationEvent.getController().clearAnimationCache();
         return PlayState.STOP;
      }

      this.controller.setAnimation(new AnimationBuilder().addAnimation("animation.galath_coin.summon", ILoopType.EDefaultLoopTypes.PLAY_ONCE));
      return PlayState.CONTINUE;
   }

   @Override
   public AnimationFactory getFactory() {
      return this.factory;
   }

}
