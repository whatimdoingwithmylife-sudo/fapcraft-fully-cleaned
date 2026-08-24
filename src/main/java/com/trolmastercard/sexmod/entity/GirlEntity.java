package com.trolmastercard.sexmod.entity;

import com.mojang.realmsclient.util.Pair;
import com.trolmastercard.sexmod.Main;
import com.trolmastercard.sexmod.ModConstants;
import com.trolmastercard.sexmod.client.gui.GirlActionMenuScreen;
import com.trolmastercard.sexmod.custommodel.CustomModelBone;
import com.trolmastercard.sexmod.custommodel.CustomModelManager;
import com.trolmastercard.sexmod.data.GirlUuidRegistry;
import com.trolmastercard.sexmod.entity.ai.OpenDoorAI;
import com.trolmastercard.sexmod.entity.ai.ToggleableWatchClosestAI;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModLootTables;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.network.ChangeDataParameterPacket;
import com.trolmastercard.sexmod.network.ResetAnimationControllerPacket;
import com.trolmastercard.sexmod.network.ResetGirlPacket;
import com.trolmastercard.sexmod.network.SendChatMessagePacket;
import com.trolmastercard.sexmod.network.StartGirlInteractionPacket;
import com.trolmastercard.sexmod.network.TeleportPlayerPacket;
import com.trolmastercard.sexmod.render.CustomModelEntityRenderer;
import com.trolmastercard.sexmod.render.GirlGeoRenderer;
import com.trolmastercard.sexmod.util.Point2I;
import com.trolmastercard.sexmod.util.ThreadSideDetector;
import com.trolmastercard.sexmod.util.WorldUtil;
import com.trolmastercard.sexmod.model.geo.GirlGeoModel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.logging.log4j.Level;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.processor.AnimationProcessor;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.GeoModelProvider;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.util.MatrixStack;
import com.trolmastercard.sexmod.ClientProxy;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.util.MathUtil;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.pathfinding.PathPoint;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import software.bernie.geckolib3.core.builder.ILoopType;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.geo.render.built.GeoBone;

public abstract class GirlEntity extends EntityCreature implements IAnimatable {
   public static int BLOCK_SEARCH_RADIUS = 22;
   protected static final long TICKS_PER_SECOND = 20L;
   private final AnimationFactory factory;
   public EntityAIWanderAvoidWater wanderAI;
   public ToggleableWatchClosestAI watchClosestAI;
   public static HashSet<GirlEntity> trackedGirls = new HashSet<>();
   public Vec3d savedPlayerPosition;
   protected float cameraYaw;
   public EntityDataManager syncedData;
   public PathNavigate pathNavigator;
   public Vec3d homePos;
   public EntityEnderPearl thrownPearl;
   public float baseScale;
   public boolean legacyFlag;
   private boolean registered;
   HashMap<String, Vec3d> bonePositions;
   public static final DataParameter<String> MASTER = EntityDataManager.createKey(GirlEntity.class, DataSerializers.STRING).getSerializer().createKey(110);
   public static final DataParameter<Boolean> SHOULD_BE_AT_TARGET_POS = EntityDataManager.createKey(GirlEntity.class, DataSerializers.BOOLEAN)
      .getSerializer()
      .createKey(109);
   public static final DataParameter<String> TARGET_POSITION = EntityDataManager.createKey(GirlEntity.class, DataSerializers.STRING)
      .getSerializer()
      .createKey(108);
   public static final DataParameter<Float> SYNCED_YAW = EntityDataManager.createKey(GirlEntity.class, DataSerializers.FLOAT).getSerializer().createKey(107);
   public static final DataParameter<String> GIRL_ID = EntityDataManager.createKey(GirlEntity.class, DataSerializers.STRING).getSerializer().createKey(106);
   public static final DataParameter<Integer> CURRENT_MODEL = EntityDataManager.createKey(GirlEntity.class, DataSerializers.VARINT)
      .getSerializer()
      .createKey(105);
   public static final DataParameter<String> CURRENT_ACTION = EntityDataManager.createKey(GirlEntity.class, DataSerializers.STRING)
      .getSerializer()
      .createKey(104);
   public static final DataParameter<String> QUEUED_ACTION = EntityDataManager.createKey(GirlEntity.class, DataSerializers.STRING)
      .getSerializer()
      .createKey(103);
   public static final DataParameter<String> PARTNER_UUID = EntityDataManager.createKey(GirlEntity.class, DataSerializers.STRING)
      .getSerializer()
      .createKey(102);
   public static final DataParameter<String> MOVEMENT_STATE = EntityDataManager.createKey(GirlEntity.class, DataSerializers.STRING)
      .getSerializer()
      .createKey(101);
   public static final DataParameter<String> CUSTOM_MODEL = EntityDataManager.createKey(GirlEntity.class, DataSerializers.STRING)
      .getSerializer()
      .createKey(100);
   public static final DataParameter<String> SYNCED_CUSTOM_NAME = EntityDataManager.createKey(GirlEntity.class, DataSerializers.STRING)
      .getSerializer()
      .createKey(99);
   protected static final List<Item> TEMPTATION_ITEMS = Arrays.asList(Items.EMERALD, Items.DIAMOND, Items.GOLD_INGOT, Items.ENDER_PEARL);
   public AnimationController actionController;
   public AnimationController movementController;
   public AnimationController eyesController;
   HashMap<String, Pair<Integer, Integer>> animationVariants;
   AnimationProcessor<?> animationProcessor;
   public List<String> requestedBones;
   protected List<Entry<CustomModelBone, Entry<List<String>, Integer>>> customModelEntries;

   public void setMovementState(GirlEntity.a value) {
      this.syncedData.set(MOVEMENT_STATE, value.toString());
   }

   public GirlEntity.a getMovementState() {
      return GirlEntity.a.valueOf(this.syncedData.get(MOVEMENT_STATE));
   }

   @SideOnly(Side.CLIENT)
   protected void sendDataParameterChange(String string, String string2) {
      ModNetwork.network.sendToServer(new ChangeDataParameterPacket(this.getGirlUuid(), string, string2));
   }

   public UUID getGirlUuid() {
      try {
         return UUID.fromString(this.syncedData.get(GIRL_ID));
      } catch (Exception exception) {
         UUID uuid = UUID.randomUUID();
         this.syncedData.set(GIRL_ID, uuid.toString());
         return uuid;
      }
   }

   public SexAction getCurrentAction() {
      return SexAction.valueOf(this.syncedData.get(CURRENT_ACTION));
   }

   public void setCurrentAction(SexAction sexAction) {
      SexAction sexAction3 = this.getCurrentAction();
      if (sexAction3 == sexAction) {
         return;
      }

      if (sexAction == SexAction.ATTACK && sexAction3 != SexAction.NULL) {
         return;
      }

      SexAction sexAction2 = sexAction == null ? SexAction.NULL : sexAction;
      sexAction = sexAction2;
      if (this.world.isRemote) {
         this.sendDataParameterChange("currentAction", sexAction.toString());
         return;
      }

      sexAction3.ticksPlaying = new int[]{0, 0};
      this.syncedData.set(CURRENT_ACTION, sexAction.toString());
   }

   public int getCurrentModel() {
      return this.syncedData.get(CURRENT_MODEL);
   }

   public void setCurrentModel(int i) {
      if (this.world.isRemote) {
         this.sendDataParameterChange("currentModel", "0");
         return;
      }

      this.syncedData.set(CURRENT_MODEL, i);
   }

   public boolean shouldShowPlayer() {
      return false;
   }

   @Nullable
   public EntityPlayer getPartnerPlayer() {
      UUID uuid = this.getPartnerUuid();

      if (uuid == null) {
         return null;
      }

      return this.world.getPlayerEntityByUUID(uuid);
   }

   public static void sendMessageToPlayersAround(GirlEntity girl, String string) {
      for (EntityPlayer var3 : WorldUtil.getTrackingPlayers(girl)) {
         var3.sendMessage(new TextComponentString(string));
      }
   }

   public static void playSoundForPlayersAround(GirlEntity girl, SoundEvent soundEvent, boolean flag) {
      Vec3d vec3d = girl.getPositionVector();

      for (EntityPlayer var5 : WorldUtil.getTrackingPlayers(girl)) {
         Vec3d vec3d2;
         if (!flag) {
            vec3d2 = vec3d;
         } else {
            Vec3d vec3d3 = var5.getPositionVector();
            Vec3d vec3d4 = vec3d.subtract(vec3d3).normalize();
            vec3d2 = vec3d3.add(vec3d4);
         }

         ((EntityPlayerMP)var5).connection.sendPacket(new SPacketSoundEffect(soundEvent, SoundCategory.AMBIENT, vec3d2.x, vec3d2.y, vec3d2.z, 1.0F, 1.0F));
      }
   }

   public static void playSoundForPlayersAround(GirlEntity girl, SoundEvent soundEvent) {
      playSoundForPlayersAround(girl, soundEvent, false);
   }

   public static void playRandomSoundForPlayersAround(GirlEntity girl, SoundEvent[] soundEventArray) {
      playSoundForPlayersAround(girl, ModSounds.pickRandomSound(soundEventArray));
   }

   public static void playRandomSoundForPlayersAround(GirlEntity girl, SoundEvent[] soundEventArray, boolean flag) {
      playSoundForPlayersAround(girl, ModSounds.pickRandomSound(soundEventArray), flag);
   }

   @SideOnly(Side.CLIENT)
   public Vec3d getPositionTowardsLocalPlayer() {
      Vec3d vec3d = Minecraft.getMinecraft().player.getPositionVector();
      Vec3d vec3d2 = this.getPositionVector();
      Vec3d vec3d3 = vec3d2.subtract(vec3d).normalize();
      return vec3d.add(vec3d3);
   }

   @Nullable
   public UUID getPartnerUuid() {
      String string = this.syncedData.get(PARTNER_UUID);

      if (string.equals("null")) {
         return null;
      }

      return UUID.fromString(string);
   }

   public void setPartnerUuid(UUID uUID) {
      if (this.world.isRemote) {
         if (uUID != null) {
            this.sendDataParameterChange("playerSheHasSexWith", uUID.toString());
         } else {
            this.sendDataParameterChange("playerSheHasSexWith", null);
         }

         return;
      }

      if (uUID != null) {
         this.syncedData.set(PARTNER_UUID, uUID.toString());
      } else {
         this.syncedData.set(PARTNER_UUID, "null");
      }
   }

   public void setPartner(@Nonnull EntityPlayer player) {
      this.setPartnerUuid(player.getPersistentID());
   }

   public Vec3d getTargetPosition() {
      String[] stringArray = this.syncedData.get(TARGET_POSITION).split("\\|");
      return new Vec3d(Double.parseDouble(stringArray[0]), Double.parseDouble(stringArray[1]), Double.parseDouble(stringArray[2]));
   }

   public void setTargetPosition(Vec3d vec3d) {
      if (this.world.isRemote) {
         String string = vec3d.x + "f" + vec3d.y + "f" + vec3d.z + "f";
         this.sendDataParameterChange("targetPos", string);
      } else {
         this.syncedData.set(TARGET_POSITION, vec3d.x + "|" + vec3d.y + "|" + vec3d.z);
      }
   }

   public void setTargetPositionDirect(Vec3d vec3d) {
      this.syncedData.set(TARGET_POSITION, vec3d.x + "|" + vec3d.y + "|" + vec3d.z);
   }

   public Float getSyncedYaw() {
      return this.syncedData.get(SYNCED_YAW);
   }

   public void setSyncedYaw(float f) {
      this.syncedData.set(SYNCED_YAW, f);
   }

   public void setShouldBeAtTargetPos(boolean flag) {
      if (this.world.isRemote) {
         this.sendDataParameterChange("shouldbeattargetpos", String.valueOf(flag));
         return;
      }

      this.syncedData.set(SHOULD_BE_AT_TARGET_POS, flag);
   }

   public boolean shouldBeAtTargetPos() {
      return this.syncedData.get(SHOULD_BE_AT_TARGET_POS);
   }

   @Override
   protected boolean canDespawn() {
      return false;
   }

   public boolean hasCapability(net.minecraftforge.common.capabilities.Capability<?> capability, net.minecraft.util.EnumFacing facing) {
      return false;
   }

   public <T> T getCapability(net.minecraftforge.common.capabilities.Capability<T> capability, net.minecraft.util.EnumFacing facing) {
      return null;
   }

   protected GirlEntity(World world) {
      super(world);
      this.factory = new AnimationFactory(this);
      this.homePos = Vec3d.ZERO;
      this.baseScale = 1.0f;
      this.legacyFlag = false;
      this.registered = false;
      this.bonePositions = new HashMap<>();
      this.animationVariants = new HashMap<>();
      this.animationProcessor = null;
      this.requestedBones = new ArrayList<>();
      this.customModelEntries = null;
      if (world.isRemote) {
         this.createAnimationControllers();
      }

      if (world.isRemote && world instanceof DummyWorldClient) {
         return;
      }

      PathNavigate pathNavigate = this.getNavigator();
      if (pathNavigate instanceof PathNavigateGround) {
         ((PathNavigateGround)pathNavigate).setBreakDoors(true);
      }
   }

   @SideOnly(Side.CLIENT)
   protected void createAnimationControllers() {
      this.actionController = new AnimationController<>(this, "action", 0.0F, this::animationPredicate);
      this.movementController = new AnimationController<>(this, "movement", 5.0F, this::animationPredicate);
      this.eyesController = new AnimationController<>(this, "eyes", 10.0F, this::animationPredicate);
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.pathNavigator = this.getNavigator();
      this.syncedData = this.getDataManager();
      this.syncedData.register(GIRL_ID, UUID.randomUUID().toString());
      this.syncedData.register(CURRENT_MODEL, 1);
      this.syncedData.register(CURRENT_ACTION, SexAction.NULL.toString());
      this.syncedData.register(QUEUED_ACTION, "");
      this.syncedData.register(PARTNER_UUID, "null");
      this.syncedData.register(SHOULD_BE_AT_TARGET_POS, false);
      this.syncedData.register(SYNCED_YAW, 0.0F);
      this.syncedData.register(TARGET_POSITION, "0|0|0");
      this.syncedData.register(MASTER, "");
      this.syncedData.register(MOVEMENT_STATE, GirlEntity.a.WALK.toString());
      this.syncedData.register(CUSTOM_MODEL, "");
      this.syncedData.register(SYNCED_CUSTOM_NAME, "");
   }

   public void setRegistered(boolean flag) {
      this.registered = flag;
      if (flag) {
         GirlUuidRegistry.register(this);
         return;
      }

      GirlUuidRegistry.unregister(this);
   }

   public boolean isRegistered() {
      return this.registered;
   }

   public static List<GirlEntity> getAllGirls() {
      if (!ThreadSideDetector.isServerThread()) {
         return getAllGirlsClient();
      }

      WorldServer[] worldServerArray = FMLCommonHandler.instance().getMinecraftServerInstance().worlds;

      if (worldServerArray.length == 0) {
         return new ArrayList<>();
      }

      ArrayList<GirlEntity> list2 = new ArrayList<>();

      for (WorldServer var5 : worldServerArray) {
         list2.addAll(var5.getEntities(GirlEntity.class, var0x -> true));
      }

      return list2;
   }

   @SideOnly(Side.CLIENT)
   private static List<GirlEntity> getAllGirlsClient() {
      WorldClient worldClient = Minecraft.getMinecraft().world;

      if (worldClient == null) {
         return new ArrayList<>();
      }

      return worldClient.getEntities(GirlEntity.class, var0x -> true);
   }

   public boolean isRegularGirl() {
      return true;
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0);
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.5);
      this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(30.0);
   }

   @Override
   protected void initEntityAI() {
      this.wanderAI = new EntityAIWanderAvoidWater(this, 0.35);
      this.watchClosestAI = new ToggleableWatchClosestAI(this, EntityPlayer.class, 3.0F, 1.0F);
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(2, new EntityAITempt(this, 0.4, false, new HashSet<>(TEMPTATION_ITEMS)));
      this.tasks.addTask(3, new OpenDoorAI(this));
      this.tasks.addTask(5, this.watchClosestAI);
      this.tasks.addTask(5, this.wanderAI);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbt) {
      // BUG (suspected): NBT save/load asymmetry — MASTER, PARTNER_UUID, CURRENT_ACTION/QUEUED_ACTION,
      // MOVEMENT_STATE and TARGET_POSITION are never persisted, so a reloaded girl loses her master,
      // partner and action state (only homePos/girlID/custom name/custom model are saved).
      nbt.setDouble("homeX", this.homePos.x);
      nbt.setDouble("homeY", this.homePos.y);
      nbt.setDouble("homeZ", this.homePos.z);
      nbt.setString("girlID", this.syncedData.get(GIRL_ID));
      String string = this.getCustomName();

      if (!"".equals(string)) {
         nbt.setString("sexmod:customname", string);
      }

      if (this.shouldPersistCustomModel()) {
         nbt.setString("sexmod:customModel", this.getCustomModel());
      }

      super.writeEntityToNBT(nbt);
   }

   protected boolean shouldPersistCustomModel() {
      return isGirl(this);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.homePos = new Vec3d(nbt.getDouble("homeX"), nbt.getDouble("homeY"), nbt.getDouble("homeZ"));
      String string = nbt.getString("sexmod:customname");

      if (!"".equals(string)) {
         this.setCustomName(string);
      }

      String string2 = nbt.getString("girlID");

      if ("".equals(string2)) {
         return;
      }

      UUID uuid = UUID.fromString(string2);
      boolean flag = false;

      for (GirlEntity var7 : getGirlsByUuid(uuid)) {
         if (var7.world.isRemote) {
            continue;
         }

         if (var7 == this) {
            continue;
         }

         if (var7.isDead) {
            continue;
         }

         if (!var7.isAddedToWorld()) {
            continue;
         }

         flag = true;
         break;
      }

      if (flag) {
         Main.LOGGER.log(Level.WARN, String.format("got a duped %s with id '%s'. Deleted her", this.getCharacterName(), uuid));
         this.world.removeEntity(this);
         return;
      }

      this.syncedData.set(GIRL_ID, uuid.toString());
      if (this.shouldPersistCustomModel()) {
         this.setCustomModel(nbt.getString("sexmod:customModel"));
      }

   }

   public boolean shouldCullWhenOccluded() {
      return true;
   }

   @Override
   public void setVelocity(double d, double d4, double d5) {
      this.motionX = d;
      this.motionY = d4;
      this.motionZ = d5;
   }

   public void setVelocityVec(Vec3d vec3d) {
      this.motionX = vec3d.x;
      this.motionY = vec3d.y;
      this.motionZ = vec3d.z;
   }

   public Vec3d getLastTickPositionVec() {
      return new Vec3d(this.lastTickPosX, this.lastTickPosY, this.lastTickPosZ);
   }

   @Override
   public void updateAITasks() {
      if (this.syncedData.get(SHOULD_BE_AT_TARGET_POS)) {
         this.setRotationYawHead(this.getSyncedYaw());
         this.setPositionAndRotation(this.getTargetPosition().x, this.getTargetPosition().y, this.getTargetPosition().z, this.getSyncedYaw(), 0.0F);
         this.setRotation(this.getSyncedYaw(), this.rotationPitch);
      }

      if (this.homePos.equals(Vec3d.ZERO)) {
         this.homePos = new Vec3d(this.getPosition());
      }

      this.updateCustomModels();
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      this.updateSexActionTicks();
   }

   protected void updateCustomModels() {
      if (!CustomModelManager.modelsLoaded) {
         return;
      }

      HashSet<String> set = this.getCustomModelNames();
      CharacterType characterType = CharacterType.ofEntity(this);
      HashSet<String> set2 = new HashSet<>();
      String string = CustomModelManager.getModelsFolder();

      for (String var6 : set) {
         if (!"".equals(CustomModelManager.validateModelFiles(var6, string))) {
            set2.add(var6);
            continue;
         }

         HashSet set3 = CustomModelManager.getSupportedGirls(var6);

         if (set3 == null) {
            set2.add(var6);
            continue;
         }

         if (set3.isEmpty()) {
            continue;
         }

         if (!set3.contains(characterType)) {
            set2.add(var6);
         }

      }

      if (set2.isEmpty()) {
         return;
      }

      set.removeAll(set2);
      this.setCustomModel(encodeModelSet(set));
   }

   protected void updateSexActionTicks() {
      SexAction sexAction = this.getCurrentAction();
      int[] value = sexAction.ticksPlaying;
      // ticksPlaying[0] is advanced on the server, ticksPlaying[1] on the client
      int value2 = this.world.isRemote ? 1 : 0;

      if (++value[value2] < sexAction.length) {
         return;
      }

      if (sexAction.followUp == null) {
         return;
      }

      if (!this.world.isRemote) {
         this.setCurrentAction(sexAction.followUp);
      }

   }

   protected void updatePathMotion() {
      Path path = this.getNavigator().getPath();
      if (path == null) {
         return;
      }

      if (this.onGround || this.isInWater()) {
         return;
      }

      int n = path.getCurrentPathIndex();
      int i = path.getCurrentPathLength();
      if (i == n || i - 1 == n) {
         return;
      }

      PathPoint pathPoint = path.getPathPointFromIndex(n);
       PathPoint pathPoint2 = path.getPathPointFromIndex(n + 1);
       Vec3d vec3d = new Vec3d(pathPoint2.x - pathPoint.x, pathPoint2.y - pathPoint.y, pathPoint2.z - pathPoint.z);
       this.motionX = vec3d.x / 7.0;
       this.motionZ = vec3d.z / 7.0;
   }

   public void resetAiTasks() {
   }

   @SideOnly(Side.CLIENT)
   public boolean onPlayerInteract(EntityPlayer player) {
      return false;
   }

   @SideOnly(Side.CLIENT)
   protected static void openActionMenu(EntityPlayer player, GirlEntity girl) {
      Minecraft.getMinecraft().displayGuiScreen(new GirlActionMenuScreen(girl, player));
   }

   @SideOnly(Side.CLIENT)
   protected static void openActionMenu(EntityPlayer player, GirlEntity girl, String[] stringArray, ItemStack[] itemStackArray, boolean flag) {
      Minecraft.getMinecraft().displayGuiScreen(new GirlActionMenuScreen(girl, player, stringArray, itemStackArray, flag));
   }

   @SideOnly(Side.CLIENT)
   protected static void openActionMenu(EntityPlayer player, GirlEntity girl, String[] stringArray, boolean flag) {
      Minecraft.getMinecraft().displayGuiScreen(new GirlActionMenuScreen(girl, player, stringArray, null, flag));
   }

   public void setActiveItemStackDirect(ItemStack itemStack) {
      this.activeItemStack = itemStack;
   }

   public void setActiveItemStackUseCount(int i) {
      this.activeItemStackUseCount = i;
   }

   public Vec3d getPrevPositionVec() {
      return new Vec3d(this.prevPosX, this.prevPosY, this.prevPosZ);
   }

   protected static Vec3d getPrevPositionOf(GirlEntity girl) {
      return new Vec3d(girl.prevPosX, girl.prevPosY, girl.prevPosZ);
   }

   public GirlEntity getSelf() {
      return this;
   }

   public void resetMasterState() {
      if (this.world.isRemote) {
         this.sendDataParameterChange("master", "");
         this.sendDataParameterChange("walk speed", GirlEntity.a.WALK.toString());
         return;
      }

      this.syncedData.set(MASTER, "");
      this.syncedData.set(MOVEMENT_STATE, GirlEntity.a.WALK.toString());
   }

   protected void stopPlayerNearGirl(EntityPlayerMP playerMp, boolean flag) {
      playerMp.motionX = 0.0;
      playerMp.motionY = 0.0;
      playerMp.motionZ = 0.0;
      if (flag) {
         Vec3d vec3d = this.getPositionInFrontOfPartner(0.35);
         playerMp.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
      }
   }

   public void alignPlayerForSex(UUID uuid) {
      // BUG (suspected): no null check on the player lookup — NPEs if uuid does not resolve to an online player
      EntityPlayer player = this.world.getPlayerEntityByUUID(uuid);
      player.motionX = 0.0;
      player.motionY = 0.0;
      player.motionZ = 0.0;
      Vec3d vec3d = this.getPositionInFrontOfPartner(0.35);
      player.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
      this.setSyncedYaw(player.rotationYawHead + 180.0F);
   }

   protected void startInteraction(boolean flag, boolean flag2, UUID uuid) {
      if (this.world.isRemote) {
         ModNetwork.network.sendToServer(new StartGirlInteractionPacket(this.getGirlUuid(), uuid, flag, flag2));
         return;
      }

      StartGirlInteractionPacket.Handler.startInteraction(this.getGirlUuid(), uuid, flag, flag2);
   }

   public static GirlEntity getGirlByUuidClient(UUID uuid) {
      if (uuid == null) {
         return null;
      }

      for (GirlEntity value : getGirlsByUuid(uuid)) {
         if (value.world.isRemote) {
            return value;
         }

      }

      return null;
   }

   public static GirlEntity getGirlByUuidServer(UUID uuid) {
      if (uuid == null) {
         return null;
      }

      for (GirlEntity value : getGirlsByUuid(uuid)) {
         if (!value.world.isRemote) {
            return value;
         }

      }

      return null;
   }

   public static ArrayList<GirlEntity> getGirlsByUuid(UUID uuid) {
      ArrayList<GirlEntity> list2 = new ArrayList<>();

      try {
         for (GirlEntity var3 : getAllGirls()) {
            if (var3 == null) {
               continue;
            }

            if (var3.getGirlUuid().equals(uuid)) {
               list2.add(var3);
            }

         }
      } catch (ConcurrentModificationException concurrentModificationException3) {
         System.out.println("had a ConcurrentModificationException while cycling through the girl list... hopefully nothin borke owo");
         concurrentModificationException3.printStackTrace();
      }

      return list2;
   }

   protected BlockPos findNearestBlock(BlockPos blockPos) {
      return this.findNearestBlock(blockPos, 1);
   }

   public BlockPos findNearestBlock(BlockPos blockPos, int i) {
      return this.findNearestBlock(blockPos, i, Blocks.BED, 22, 3, null);
   }

   public void swingHand() {
      this.syncedData.set(HAND_STATES, (byte)1);
   }

   public void resetHandSwing() {
      this.syncedData.set(HAND_STATES, (byte)0);
   }

   public BlockPos findNearestBlock(BlockPos blockPos, int n, Block block, int i9, int i10, @Nullable HashSet<Biome> hashSet) {
      int i11 = 1;
      int i12 = -1;
      BlockPos blockPos2 = blockPos;
      int i13 = 0;
      while (i11 < i9) {
         for (int i = 0; i < 2; ++i) {
            i12 *= -1;
            // north/south leg: scan blocks at (0, i14, i12) relative to the walking position
            for (int i15 = 0; i15 < i11; ++i15) {
               blockPos2 = blockPos2.add(0, 0, i12);
               for (int i14 = -i10; i14 <= i10; ++i14) {
                  if (this.world.getBlockState(blockPos2.add(0, i14, i12)).getBlock() != block) {
                     continue;
                  }

                  if (++i13 < n) {
                     continue;
                  }

                  // BUG (suspected): biome is checked at blockPos2.add(i12, i14, 0) instead of the actual block
                  // position blockPos2.add(0, i14, i12) (copy-paste from the east/west leg below); differs at biome borders.
                  if (hashSet != null && !hashSet.contains(this.world.getBiome(blockPos2.add(i12, i14, 0)))) {
                     continue;
                  }

                  return blockPos2.add(0, i14, i12);
               }
            }

            // east/west leg: scan blocks at (i12, i14, 0) relative to the walking position
            for (int i15 = 0; i15 < i11; ++i15) {
               blockPos2 = blockPos2.add(i12, 0, 0);
               for (int i14 = -i10; i14 <= i10; ++i14) {
                  if (this.world.getBlockState(blockPos2.add(i12, i14, 0)).getBlock() != block) {
                     continue;
                  }

                  if (++i13 < n) {
                     continue;
                  }

                  if (hashSet != null && !hashSet.contains(this.world.getBiome(blockPos2.add(i12, i14, 0)))) {
                     continue;
                  }

                  return blockPos2.add(i12, i14, 0);
               }
            }

            ++i11;
         }
      }

      return null;
   }

   protected List<BlockPos> findAllBlocks(BlockPos blockPos, Class clazz, int n, int i7, @Nullable HashSet<Biome> hashSet) {
      int i8 = 1;
      int i9 = -1;
      BlockPos blockPos2 = blockPos;
      ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>();
      while (i8 < n) {
         for (int i = 0; i < 2; ++i) {
            i9 *= -1;
            // north/south leg: scan blocks at (0, i10, i9) relative to the walking position
            for (int i11 = 0; i11 < i8; ++i11) {
               blockPos2 = blockPos2.add(0, 0, i9);
               for (int i10 = -i7; i10 <= i7; ++i10) {
                  if (!clazz.isInstance(this.world.getBlockState(blockPos2.add(0, i10, i9)).getBlock())) {
                     continue;
                  }

                  // BUG (suspected): biome is checked at blockPos2.add(i9, i10, 0) instead of the actual block
                  // position blockPos2.add(0, i10, i9) (copy-paste from the east/west leg below); differs at biome borders.
                  if (hashSet != null && !hashSet.contains(this.world.getBiome(blockPos2.add(i9, i10, 0)))) {
                     continue;
                  }

                  arrayList.add(blockPos2.add(0, i10, i9));
               }
            }

            // east/west leg: scan blocks at (i9, i10, 0) relative to the walking position
            for (int i11 = 0; i11 < i8; ++i11) {
               blockPos2 = blockPos2.add(i9, 0, 0);
               for (int i10 = -i7; i10 <= i7; ++i10) {
                  if (!clazz.isInstance(this.world.getBlockState(blockPos2.add(i9, i10, 0)).getBlock())) {
                     continue;
                  }

                  if (hashSet != null && !hashSet.contains(this.world.getBiome(blockPos2.add(i9, i10, 0)))) {
                     continue;
                  }

                  arrayList.add(blockPos2.add(i9, i10, 0));
               }
            }

            ++i8;
         }
      }

      return arrayList;
   }

   public boolean hasMaster() {
      return !this.syncedData.get(MASTER).equals("");
   }

   @Nullable
   public UUID getMasterUuid() {
      String string = this.syncedData.get(MASTER);

      if ("".equals(string)) {
         return null;
      }

      try {
         return UUID.fromString(string);
      } catch (IllegalArgumentException illegalArgumentException2) {
         return null;
      }
   }

   @Nullable
   public EntityPlayer getMasterPlayer() {
      UUID uuid = this.getMasterUuid();

      if (uuid == null) {
         return null;
      }

      return this.world.getPlayerEntityByUUID(uuid);
   }

   @Override
   protected ResourceLocation getLootTable() {
      return ModLootTables.JENNY;
   }

   @SideOnly(Side.CLIENT)
   public void onActionMenuClick(String string, UUID uuid) {
   }

   @SideOnly(Side.CLIENT)
   protected abstract <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> var1);

   @SideOnly(Side.CLIENT)
   protected boolean handleCustomAnimation(SexAction sexAction, String string, boolean flag, AnimationEvent animationEvent) {
      return false;
   }

   @SideOnly(Side.CLIENT)
   protected void playAnimation(String string, boolean bl, AnimationEvent animationEvent, boolean flag) {
      // the custom animation handler may fully consume a finished animation instead of looping it
      if (!flag
         && SexAction.isAnimationFinished(this, animationEvent.getPartialTick())
         && this.handleCustomAnimation(this.getCurrentAction(), string, AnimationInputLock.sneaking, animationEvent)) {
         return;
      }

      ILoopType.EDefaultLoopTypes eDefaultLoopTypes = bl ? ILoopType.EDefaultLoopTypes.LOOP : ILoopType.EDefaultLoopTypes.HOLD_ON_LAST_FRAME;
      animationEvent.getController().setAnimation(new AnimationBuilder().addAnimation(string, eDefaultLoopTypes));
      animationEvent.getController().transitionLengthTicks = 0.0;
   }

   @SideOnly(Side.CLIENT)
   protected void playAnimation(String string, boolean flag, AnimationEvent animationEvent) {
      this.playAnimation(string, flag, animationEvent, false);
   }

   @SideOnly(Side.CLIENT)
   protected void playAnimationVariant(String string, int n, float f, AnimationEvent animationEvent, boolean bl) {
      // the custom animation handler may fully consume a finished animation instead of looping it
      if (!bl
         && SexAction.isAnimationFinished(this, animationEvent.getPartialTick())
         && this.handleCustomAnimation(this.getCurrentAction(), string, AnimationInputLock.sneaking, animationEvent)) {
         return;
      }

      AnimationController animationController2 = animationEvent.getController();
      Pair<Integer, Integer> pair = this.animationVariants.get(string);
      if (pair == null) {
         pair = Pair.of(0, 0);
      }

      int i6 = pair.first();
      int i5 = pair.second();
      if (SexAction.isAnimationFinished(this, animationEvent.getPartialTick())) {
         // animation finished: pick a new variant and remember it (first = current variant, second = last non-zero variant)
         int i7 = this.pickAnimationVariant(i6, i5, n, f);
         String string3 = i7 == 0 ? string : string + i7;
         animationController2.setAnimation(new AnimationBuilder().addAnimation(string3, ILoopType.EDefaultLoopTypes.LOOP));
         animationController2.transitionLengthTicks = 0.0;
         this.animationVariants.put(string, Pair.of(i7, i7 == 0 ? i5 : i7));
         return;
      }

      // animation still running: keep playing the current variant
      String string4 = i6 == 0 ? string : string + i6;
      animationController2.setAnimation(new AnimationBuilder().addAnimation(string4, ILoopType.EDefaultLoopTypes.LOOP));
      animationController2.transitionLengthTicks = 0.0;
   }

   @SideOnly(Side.CLIENT)
   protected void playAnimationVariant(String string, int i, float f, AnimationEvent animationEvent) {
      this.playAnimationVariant(string, i, f, animationEvent, false);
   }

   int pickAnimationVariant(int i, int i5, int i6, float f) {
      if (i != 0) {
         return 0;
      }

      Random random = this.getRNG();

      if (random.nextFloat() > f) {
         return 0;
      }

      // retry while the drawn variant repeats the last one or is the base (0) animation;
      // with only one or two variants any result is accepted to avoid an endless loop
      int i7;
      do {
         i7 = random.nextInt(i6);
      } while ((i7 == i5 || i7 == 0) && i6 > 2);

      return i7;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public abstract void registerControllers(AnimationData var1);

   protected void resetGirl() {
      if (this.world.isRemote && this.isLocalPlayerPartner()) {
         this.savedPlayerPosition = null;
         ModNetwork.network.sendToServer((IMessage)new ResetGirlPacket(this.getGirlUuid(), true));
      } else if (!this.world.isRemote) {
         ResetGirlPacket.Handler.resetPlayer((EntityPlayerMP)this.world.getPlayerEntityByUUID(this.getPartnerUuid()));
      }
   }

   public static GirlEntity getGirlForPlayer(EntityPlayer player) {
      if (player == null) {
         return null;
      }

      return getGirlByPartnerUuid(player.getPersistentID());
   }

   @SideOnly(Side.CLIENT)
   public Vec3d getCustomModelRenderPosition(Minecraft minecraft, CustomModelEntity customModelEntity, EntityLivingBase livingBase, float f) {
      return CustomModelEntityRenderer.calculateRenderOffset(minecraft, customModelEntity, livingBase, this, f);
   }

   public static GirlEntity getGirlByPartnerUuid(@Nonnull UUID uuid) {
      return getGirlByPartnerUuid(uuid, null);
   }

   public static GirlEntity getGirlByPartnerUuid(@Nonnull UUID uuid, Boolean boolean2) {
      try {
         for (GirlEntity girl : getAllGirls()) {
            if (girl.isDead) {
               continue;
            }

            if (!uuid.equals(girl.getPartnerUuid())) {
               continue;
            }

            if (boolean2 == null) {
               return girl;
            }

            // boolean2 == true selects server-side girls, boolean2 == false selects client-side girls
            boolean flag = girl.world.isRemote;
            if (flag && !boolean2) {
               return girl;
            }

            if (flag || !boolean2) {
               continue;
            }

            return girl;
         }
      } catch (ConcurrentModificationException concurrentModificationException5) {
         // BUG (suspected): CME swallowed by ZKM; partner-girl lookup silently returns null when the girl list changes mid-iteration
         return null;
      }

      return null;
   }

   @Nullable
   public static GirlEntity getGirlByPartnerCurrentSide(@Nonnull UUID uuid) {
      // no server instance running -> we are on the client and want remote girls
      boolean flag2 = FMLCommonHandler.instance().getMinecraftServerInstance() == null;

      try {
         for (GirlEntity value : getAllGirls()) {
            if (value.isDead) {
               continue;
            }

            boolean flag3 = value.world.isRemote;

            if (flag3 != flag2) {
               continue;
            }

            if (uuid.equals(value.getPartnerUuid())) {
               return value;
            }
         }
      } catch (ConcurrentModificationException concurrentModificationException4) {
         // BUG (suspected): CME swallowed by ZKM; girl lookup silently returns null when the girl list changes mid-iteration
      }

      return null;
   }

   public static GirlEntity findGirlForPlayer(@Nonnull EntityPlayer player) {
      return getGirlByPartnerCurrentSide(player.getPersistentID());
   }

   @SideOnly(Side.CLIENT)
   public void onActionMenuOpened() {
   }

   public void endInteraction() {
      this.savedPlayerPosition = null;
      this.setNoGravity(false);
      this.setCurrentAction(null);
      if (this.world.isRemote) {
         this.restoreLocalPlayer();
      }

   }

   @SideOnly(Side.CLIENT)
   protected void restoreLocalPlayer() {
      if (this.isLocalPlayerPartner()) {
         AnimationInputLock.setInputEnabled(true);
         Minecraft.getMinecraft().player.setInvisible(false);
         ModNetwork.network.sendToServer(new ResetGirlPacket(this.getGirlUuid()));
      }

   }

   @SideOnly(Side.CLIENT)
   public static void triggerAlternateAction(UUID uuid) {
      try {
         for (GirlEntity girl : getAllGirls()) {
            UUID uuid2 = girl.getPartnerUuid();
            if (uuid2 == null || !uuid2.equals(uuid)) {
               continue;
            }

            SexAction sexAction = girl.getAlternateAction(girl.getCurrentAction());
            if (sexAction != null) {
               girl.setCurrentAction(sexAction);
            }
            break;
         }
      } catch (ConcurrentModificationException concurrentModificationException3) {
         // BUG (suspected): CME swallowed by ZKM; alternate-action keypress silently dropped when the girl list changes mid-iteration
      }
   }

   @SideOnly(Side.CLIENT)
   public static void triggerOrgasmForPartner(UUID uuid) {
      try {
         for (GirlEntity var2 : getAllGirls()) {
            if (var2.isDead) {
               continue;
            }

            if (!var2.world.isRemote) {
               continue;
            }

            UUID uuid2 = var2.getPartnerUuid();

            if (uuid2 == null) {
               continue;
            }

            if (!uuid2.equals(uuid)) {
               continue;
            }

            SexAction sexAction = var2.getOrgasmAction(var2.getCurrentAction());

            if (sexAction == null) {
               continue;
            }

            var2.setCurrentAction(sexAction);
         }
      } catch (ConcurrentModificationException concurrentModificationException6) {
         // BUG (suspected): CME swallowed by ZKM; orgasm trigger silently dropped when the girl list changes mid-iteration
      }
   }

   public void resetAnimationControllers() {
      this.resetControllerTickOffset();
      ModNetwork.network.sendToServer(new ResetAnimationControllerPacket(this.getGirlUuid()));
   }

   @SideOnly(Side.CLIENT)
   public void resetControllerTickOffset() {
      this.actionController.tickOffset = 0.0;
   }

   @SideOnly(Side.CLIENT)
   @Nullable
   protected abstract SexAction getAlternateAction(SexAction var1);

   @SideOnly(Side.CLIENT)
   protected abstract SexAction getOrgasmAction(SexAction var1);

   public TargetPoint getBroadcastTargetPoint() {
      return new TargetPoint(this.dimension, this.posX, this.posY, this.posZ, 50.0);
   }

   protected void orbitCamera(double d, double d4, double d5, float f, float f3) {
      if (this.getPartnerUuid() == null) {
         System.out.println("couldnt move camera because the player isn't set");
         return;
      }

      EntityPlayer player2 = this.world.getPlayerEntityByUUID(this.getPartnerUuid());
      // BUG (suspected): player2 can still be null when the partner UUID no longer resolves to an online
      // player (e.g. partner logged out) — NPEs at getPositionVector()/getPersistentID()
      if (this.savedPlayerPosition == null) {
         this.savedPlayerPosition = player2.getPositionVector();
      }

      Vec3d vec3d = this.savedPlayerPosition;
      vec3d = vec3d.add(
         -Math.sin((double)(this.cameraYaw + 90.0F) * (Math.PI / 180.0)) * d, 0.0, Math.cos((double)(this.cameraYaw + 90.0F) * (Math.PI / 180.0)) * d
      );
      vec3d = vec3d.add(0.0, d4, 0.0);
      vec3d = vec3d.add(-Math.sin((double)this.cameraYaw * (Math.PI / 180.0)) * d5, 0.0, Math.cos((double)this.cameraYaw * (Math.PI / 180.0)) * d5);

      if (this.world.isRemote) {
         ModNetwork.network.sendToServer(new TeleportPlayerPacket(player2.getPersistentID().toString(), vec3d, this.cameraYaw + f, f3));
         return;
      }

      player2.setPositionAndRotation(vec3d.x, vec3d.y, vec3d.z, this.cameraYaw + f, f3);
      player2.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
      this.motionX = 0.0;
      this.motionY = 0.0;
      this.motionZ = 0.0;
   }

   @SideOnly(Side.CLIENT)
   public boolean isLocalPlayerPartner() {
      if (!this.world.isRemote) {
         return false;
      }

      EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
      return entityPlayerSP.getPersistentID().equals(this.getPartnerUuid()) || entityPlayerSP.getUniqueID().equals(this.getPartnerUuid());
   }

   protected void handleQueuedAction() {
   }

   public void setCustomName(String string) {
      this.syncedData.set(SYNCED_CUSTOM_NAME, string);
   }

   public String getCustomName() {
      return this.syncedData.get(SYNCED_CUSTOM_NAME);
   }

   public abstract String getCharacterName();

   public String getChatName() {
      String string = this.syncedData.get(SYNCED_CUSTOM_NAME);

      if (!"".equals(string)) {
         return string;
      }

      return this.getCharacterName();
   }

   public abstract float getNameplateOffset();

   @SideOnly(Side.CLIENT)
   public boolean shouldRenderNameTag() {
      return true;
   }

   public void sayChatMessage(String string) {
      if (!this.world.isRemote) {
         ModNetwork.network
            .sendToAllAround(
               new SendChatMessagePacket(String.format("<%s> %s", this.getChatName(), string), this.dimension, this.getGirlUuid()),
               new TargetPoint(this.dimension, this.posX, this.posY, this.posZ, 40.0)
            );
         return;
      }

      if (this.isLocalPlayerPartner()) {
         ModNetwork.network.sendToServer(new SendChatMessagePacket(String.format("<%s> %s", this.getChatName(), string), this.dimension, this.getGirlUuid()));
      }

   }

   protected void sendChatMessage(String string, boolean flag) {
      if (!flag) {
         this.sayChatMessage(string);
      }

      if (!this.world.isRemote) {
         ModNetwork.network
            .sendToAllAround(
               new SendChatMessagePacket(string, this.dimension, this.getGirlUuid()), new TargetPoint(this.dimension, this.posX, this.posY, this.posZ, 40.0)
            );
         return;
      }

      if (this.isLocalPlayerPartner()) {
         ModNetwork.network.sendToServer(new SendChatMessagePacket(string, this.dimension, this.getGirlUuid()));
      }

   }

   protected void displayChatLocally(String string) {
      if (this.world.isRemote) {
         Minecraft.getMinecraft().player.sendMessage(new TextComponentString(String.format("<%s> %s", this.getChatName(), string)));
      }

   }

   protected void displayPlayerMessageLocally(UUID uuid, String string) {
      EntityPlayer player2 = this.world.getPlayerEntityByUUID(uuid);

      if (player2 == null) {
         System.out.println("Player with UUID " + uuid.toString() + " not found");
         return;
      }

      if (this.world.isRemote) {
         Minecraft.getMinecraft().player.sendMessage(new TextComponentString("<" + player2.getName() + "> " + string));
      }

   }

   public void playSoundAt(SoundEvent soundEvent, float f, float f3) {
      this.world
         .playSound(
            (double)this.getPosition().getX(),
            (double)this.getPosition().getY(),
            (double)this.getPosition().getZ(),
            soundEvent,
            SoundCategory.NEUTRAL,
            f,
            f3,
            false
         );
   }

   public void playSoundAt(SoundEvent soundEvent) {
      this.playSoundAt(soundEvent, 1.0F, 1.0F);
   }

   public void playRandomSoundAt(SoundEvent[] soundEventArray, int... delays) {
      if (delays.length == 0) {
         this.playSoundAt(soundEventArray[this.getRNG().nextInt(soundEventArray.length)]);
         return;
      }

      this.playSoundAt(soundEventArray[delays[this.getRNG().nextInt(delays.length)]], 1.0F, 1.0F);
   }

   public void playRandomSoundAt(SoundEvent[] soundEventArray, float f) {
      this.playSoundAt(soundEventArray[this.getRNG().nextInt(soundEventArray.length)], f, 1.0F);
   }

   public void playSoundAt(SoundEvent soundEvent, float f) {
      this.playSoundAt(soundEvent, f, 1.0F);
   }

   public static boolean isGirl(Entity entity) {
      if (entity == null) {
         return false;
      }

      if (!(entity instanceof GirlEntity)) {
         return false;
      }

      if (!(entity instanceof PlayerGirlEntity)) {
         return true;
      }

      return false;
   }

   @SideOnly(Side.CLIENT)
   public GirlEntity getCustomizationGirl() {
      return this;
   }

   @SideOnly(Side.CLIENT)
   public boolean isClosestPlayerLocal() {
      EntityPlayer player2 = this.world.getClosestPlayerToEntity(this, 50.0);

      if (player2 == null) {
         return false;
      }

      return player2.getPersistentID().equals(Minecraft.getMinecraft().player.getPersistentID());
   }

   public Vec3d getPositionInFrontOfPartner() {
      return this.getPositionInFrontOfPartner(1.0);
   }

   public Vec3d getPositionInFrontOfPartner(double d) {
      // BUG (suspected): no null check on the partner lookup — NPEs when the girl has no partner
      // (getPartnerUuid() == null) or the partner player is not in this world
      EntityPlayer player = this.world.getPlayerEntityByUUID(this.getPartnerUuid());
      float f = player.rotationYaw;
      return player.getPositionVector().add(-Math.sin((double)f * (Math.PI / 180.0)) * d, 0.0, Math.cos((double)f * (Math.PI / 180.0)) * d);
   }

   public Vec3d adjustRenderPosition(Vec3d vec3d, float f) {
      return vec3d;
   }

   public static void spawnParticles(EnumParticleTypes enumParticleTypes, GirlEntity girl) {
      double d = ModConstants.RANDOM.nextGaussian() * 0.02;
      double d4 = ModConstants.RANDOM.nextGaussian() * 0.02;
      double d5 = ModConstants.RANDOM.nextGaussian() * 0.02;
      girl.world
         .spawnParticle(
            enumParticleTypes,
            girl.posX + (double)(ModConstants.RANDOM.nextFloat() * girl.width * 2.0F) - (double)girl.width,
            girl.posY + 0.5 + (double)(ModConstants.RANDOM.nextFloat() * girl.height),
            girl.posZ + (double)(ModConstants.RANDOM.nextFloat() * girl.width * 2.0F) - (double)girl.width,
            d,
            d4,
            d5
         );
   }

   public static void spawnParticles(EnumParticleTypes enumParticleTypes, GirlEntity girl, int i) {
      for (int i3 = 0; i3 < i; i3++) {
         spawnParticles(enumParticleTypes, girl);
      }
   }

   @Override
   public AnimationFactory getFactory() {
      return this.factory;
   }

   @Override
   public boolean canBePushed() {
      return false;
   }

   @SideOnly(Side.CLIENT)
   @Override
   protected SoundEvent getAmbientSound() {
      if (this.getRNG().nextInt(10000) != 0) {
         return null;
      }

      if (this.world.isRemote && Minecraft.getMinecraft().player.getPositionVector().distanceTo(this.getPositionVector()) < 10.0) {
         this.displayChatLocally("whopa");
      }

      return ModSounds.pickRandomSound(ModSounds.MISC_FART);
   }

   public float getLeftArmAngle() {
      return 0.0F;
   }

   public float getRightArmAngle() {
      return 0.0F;
   }

   @SideOnly(Side.CLIENT)
   public MatrixStack getBoneMatrix(String string, boolean bl) {
      if (this.animationProcessor == null) {
         this.animationProcessor = this.getAnimationProcessor();
      }

      IBone iBone = this.animationProcessor.getBone(string);
      if (iBone == null) {
         if (!GirlGeoModel.CAMERA_BONES.contains(string)) {
            Main.LOGGER.log(Level.WARN, String.format("The bone '%s' does not exist on %s. Bone model matrix couldn't be calculated", string, this.getCharacterName()));
            this.requestedBones.remove(string);
         }

         return new MatrixStack();
      }

      GeoBone geoBone = (GeoBone)iBone;
      ArrayList<GeoBone> arrayList = new ArrayList<>();

      // collect all ancestor bones, ordered from the root downwards
      for (GeoBone geoBone2 = geoBone.parent; geoBone2 != null; geoBone2 = geoBone2.parent) {
         arrayList.add(geoBone2);
      }

      Collections.reverse(arrayList);
      MatrixStack matrixStack = new MatrixStack();
      if (this.shouldBeAtTargetPos()) {
         matrixStack.rotateY((float)(-Math.toRadians(this.getSyncedYaw().floatValue())));
      } else if (bl) {
         matrixStack.rotateY((float)(-Math.toRadians(MathUtil.lerp(this.prevRenderYawOffset, this.renderYawOffset, Minecraft.getMinecraft().getRenderPartialTicks()))));
      }

      for (GeoBone geoBone3 : arrayList) {
         matrixStack.translate(geoBone3);
         matrixStack.moveToPivot(geoBone3);
         matrixStack.rotate(geoBone3);
         matrixStack.scale(geoBone3);
         matrixStack.moveBackFromPivot(geoBone3);
      }

      matrixStack.translate(geoBone);
      matrixStack.moveToPivot(geoBone);
      matrixStack.rotate(geoBone);
      matrixStack.scale(geoBone);
      return this.transformBoneMatrix(matrixStack);
   }

   protected MatrixStack transformBoneMatrix(MatrixStack matrixStack) {
      return matrixStack;
   }

   @SideOnly(Side.CLIENT)
   public Vec3d getBonePosition(String string) {
      Vec3d vec3d = this.bonePositions.get(string);

      if (vec3d != null) {
         return vec3d;
      }

      if (!this.requestedBones.contains(string)) {
         this.requestedBones.add(string);
      }

      return Vec3d.ZERO;
   }

   @SideOnly(Side.CLIENT)
   public Vec3d getBoneWorldPosition(String string) {
      return this.getBonePosition(string).add(this.getPositionVector());
   }

   public void setBonePosition(String string, Vec3d vec3d) {
      this.bonePositions.put(string, vec3d);
   }

   @SideOnly(Side.CLIENT)
   public float getCameraHeight() {
      AnimationProcessor animationProcessor = this.getAnimationProcessor();
      IBone iBone = animationProcessor.getBone("girlCam");

      if (iBone == null) {
         return 0.0F;
      }

      float f = iBone.getPivotY();
      f = this.adjustCameraHeight(f);
      return f / 16.0F;
   }

   @SideOnly(Side.CLIENT)
   public float getRenderScale() {
      return 1.0F;
   }

   protected float adjustCameraHeight(float f) {
      return f;
   }

   public AnimatedGeoModel<? extends GirlEntity> getGeoModel() {
      Minecraft minecraft = Minecraft.getMinecraft();
      Render render = minecraft.getRenderManager().getEntityRenderObject(this);

      if (render == null) {
         return null;
      }

      if (!(render instanceof GirlGeoRenderer)) {
         return null;
      }

      GeoEntityRenderer geoEntityRenderer = (GeoEntityRenderer)render;
      GeoModelProvider geoModelProvider = geoEntityRenderer.getGeoModelProvider();

      if (geoModelProvider == null) {
         return null;
      }

      if (!(geoModelProvider instanceof AnimatedGeoModel)) {
         return null;
      }

      return (AnimatedGeoModel<? extends GirlEntity>)geoModelProvider;
   }

   public AnimationProcessor<?> getAnimationProcessor() {
      return this.getGeoModel().getAnimationProcessor();
   }

   public boolean isCustomModelSlot(int i) {
      ArrayList<Integer> list2 = this.getAppearanceOptionCounts();

      if (list2.size() - 1 < i) {
         return false;
      }

      return list2.get(i) == 101;
   }

   public Point2I getCustomizationIconUV(int i) {
      return Point2I.ORIGIN;
   }

   public void applyAppearanceIndices(List<Integer> list) {
      if (!(this instanceof RandomizedAppearanceGirlEntity) && !(this instanceof GirlSpecificPlayerGirlEntity)) {
         return;
      }

      // BUG (suspected): indices are written to MODEL_SEED unclamped — no bounds check against
      // getAppearanceOptionCounts()/getExtraAppearanceOptionCounts(), so out-of-range values are accepted
      StringBuilder stringBuilder = new StringBuilder();
      for (int n : list) {
         RandomizedAppearanceGirlEntity.appendPaddedInt(stringBuilder, n);
      }
      this.syncedData.set(RandomizedAppearanceGirlEntity.MODEL_SEED, stringBuilder.toString());
   }

   public String getAppearanceDataString() {
      if (this instanceof RandomizedAppearanceGirlEntity || this instanceof GirlSpecificPlayerGirlEntity) {
         return this.syncedData.get(RandomizedAppearanceGirlEntity.MODEL_SEED);
      }

      return "";
   }

   public static String encodeAppearanceIndices(List<Integer> list) {
      StringBuilder stringBuilder = new StringBuilder();

      for (int var3 : list) {
         stringBuilder.append(var3);
         stringBuilder.append("-");
      }

      return stringBuilder.toString();
   }

   public static List<Integer> decodeAppearanceIndices(String string) {
      // BUG (suspected): Integer.parseInt throws NumberFormatException for an empty MODEL_SEED ("" splits to [""])
      // and for seeds containing non-integer parts — KoboldEntity.generateModelSeed appends gaussian values like "0.53".
      // Only safe for seeds written by applyAppearanceIndices/encodeAppearanceIndices.
      ArrayList<Integer> list2 = new ArrayList<>();
      String[] stringArray = string.split("-");

      for (String var6 : stringArray) {
         list2.add(Integer.parseInt(var6));
      }

      return list2;
   }

   public static List<Integer> getAppearanceIndicesFor(UUID uUID) {
      // BUG (suspected): getGirlByUuidClient/Server return null when no girl matches uUID —
      // getCurrentAppearanceIndices() on the null girl then throws an NPE.
      GirlEntity girlEntity = Main.proxy instanceof ClientProxy ? GirlEntity.getGirlByUuidClient(uUID) : GirlEntity.getGirlByUuidServer(uUID);
      ArrayList<Integer> arrayList = new ArrayList<>(girlEntity.getCurrentAppearanceIndices());
      if (girlEntity instanceof RandomizedAppearanceGirlEntity || girlEntity instanceof GirlSpecificPlayerGirlEntity) {
         arrayList.addAll(GirlEntity.decodeAppearanceIndices(girlEntity.getDataManager().get(RandomizedAppearanceGirlEntity.MODEL_SEED)));
      }

      return arrayList;
   }

   public ArrayList<Integer> getCurrentAppearanceIndices() {
      return new ArrayList<>();
   }

   public List<Entry<CustomModelBone, Entry<List<String>, Integer>>> getCustomModelEntries(UUID uuid) {
      if (this.customModelEntries != null) {
         return this.customModelEntries;
      }

      ArrayList<Integer> list2 = this.getAppearanceOptionCounts();

      if (list2.isEmpty()) {
         this.customModelEntries = new ArrayList<>();
         return this.customModelEntries;
      }

      ArrayList<Entry<CustomModelBone, Entry<List<String>, Integer>>> list22 = new ArrayList<>();
      List<Integer> list = getAppearanceIndicesFor(uuid);

      for (int i = 0; i < list2.size(); i++) {
         list22.add(new SimpleEntry<>(CustomModelBone.GIRL_SPECIFIC, new SimpleEntry<>(this.createEmptyStringList(list2.get(i)), list.get(i))));
      }

      this.customModelEntries = list22;
      return list22;
   }

   public void setCustomModelEntries(List<Entry<CustomModelBone, Entry<List<String>, Integer>>> list) {
      this.customModelEntries = list;
   }

   public void setCustomModelEntryValue(int i, int i3) {
      if (this.customModelEntries == null) {
         return;
      }

      if (this.customModelEntries.size() - 1 < i) {
         return;
      }

      Entry<CustomModelBone, Entry<List<String>, Integer>> entry = this.customModelEntries.get(i);
      entry.getValue().setValue(i3);
      this.customModelEntries.set(i, entry);
   }

   public void setAppearanceDataRaw(String string) {
      if (this instanceof RandomizedAppearanceGirlEntity || this instanceof GirlSpecificPlayerGirlEntity) {
         this.syncedData.set(RandomizedAppearanceGirlEntity.MODEL_SEED, string);
      }
   }

   private List<String> createEmptyStringList(int i) {
      ArrayList<String> list2 = new ArrayList<>();

      for (int i3 = 0; i3 < i; i3++) {
         list2.add("");
      }

      return list2;
   }

   public ArrayList<Integer> getAppearanceOptionCounts() {
      return new ArrayList<>();
   }

   public List<Integer> getExtraAppearanceOptionCounts() {
      return new ArrayList<>();
   }

   public void setCustomModel(String string) {
      this.syncedData.set(CUSTOM_MODEL, string);
   }

   public String getCustomModel() {
      return this.syncedData.get(CUSTOM_MODEL);
   }

   public static String encodeModelSet(HashSet<String> set) {
      if (set == null) {
         return "";
      }

      if (set.isEmpty()) {
         return "";
      }

      StringBuilder stringBuilder = new StringBuilder();

      for (String var3 : set) {
         stringBuilder.append(var3);
         stringBuilder.append("#");
      }

      return stringBuilder.toString();
   }

   public HashSet<String> getCustomModelNames() {
      String string = this.getCustomModel();
      String[] stringArray = string.split("#");
      HashSet<String> set = new HashSet<>();

      for (String var7 : stringArray) {
         if ("".equals(var7)) {
            continue;
         }

         if ("cross".equals(var7)) {
            continue;
         }

         set.add(var7);
      }

      return set;
   }

   @SideOnly(Side.CLIENT)
   public boolean shouldRenderCustomModels() {
      return true;
   }

   public static enum a {
      WALK,
      FAST_WALK,
      RUN;
   }
}
