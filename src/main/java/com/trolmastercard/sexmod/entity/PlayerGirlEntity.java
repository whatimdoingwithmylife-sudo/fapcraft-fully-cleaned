package com.trolmastercard.sexmod.entity;

import com.google.common.base.Optional;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.model.GirlHandModel;
import com.trolmastercard.sexmod.network.ForcePlayerGirlUpdatePacket;
import com.trolmastercard.sexmod.network.GenderSwapPromptManager;
import com.trolmastercard.sexmod.network.ResetGirlPacket;
import com.trolmastercard.sexmod.network.SetPlayerMovementPacket;
import com.trolmastercard.sexmod.network.SexPromptPacket;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Hashtable;
import java.util.List;
import java.util.UUID;
import java.util.Map.Entry;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.vecmath.Vector2f;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemElytra;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
public abstract class PlayerGirlEntity extends NpcGirlEntity {
   public static final String CUSTOM_MODEL_NBT_PREFIX = "sexmod:CustomModel";
   public static final String GIRL_SPECIFIC_NBT_PREFIX = "sexmod:GirlSpecific";
   public static final float VERTICAL_OFFSET = 0.0F;
   public static final int STRIP_END_TICK = 100;
   public static final int STRIP_TOGGLE_TICK = 65;
   public static boolean allowFlying = true;
   public Vector2f playerMovementDirection = new Vector2f(0.0F, 0.0F);
   public boolean playerSneaking = false;
   public boolean playerSprinting = false;
   public boolean playerRiding = false;
   public boolean playerOnGround = true;
   public boolean playerUsingItem = false;
   protected static final DataParameter<Optional<UUID>> OWNER_UUID = EntityDataManager.createKey(GirlEntity.class, DataSerializers.OPTIONAL_UNIQUE_ID)
      .getSerializer()
      .createKey(118);
   public static Hashtable<UUID, PlayerGirlEntity> girlsByOwnerUuid = new Hashtable<>();
   public static List<PlayerGirlEntity> unassignedGirls = new ArrayList<>();
   int stripTimer = -1;
   public boolean sendPromptToOwner = true;

   protected PlayerGirlEntity(World world) {
      super(world);
      this.setSize(0.01F, 0.01F);
      unassignedGirls.add(this);
   }

   protected PlayerGirlEntity(World world, UUID uuid) {
      this(world);
      this.syncedData.set(OWNER_UUID, Optional.of(uuid));
   }

   @Nullable
   public static PlayerGirlEntity getGirlByOwnerUuid(UUID uuid) {
      return girlsByOwnerUuid.get(uuid);
   }

   @Nullable
   public static PlayerGirlEntity getGirlByOwner(@Nonnull EntityPlayer player) {
      return girlsByOwnerUuid.get(player.getPersistentID());
   }

   @Nullable
   public static PlayerGirlEntity getGirlByOwnerUuidServer(UUID uuid) {
      try {
         for (GirlEntity var2 : getAllGirls()) {
            if (var2.world.isRemote) {
               continue;
            }

            if (!(var2 instanceof PlayerGirlEntity)) {
               continue;
            }

            PlayerGirlEntity playerGirlEntity = (PlayerGirlEntity)var2;
            if (uuid.equals(playerGirlEntity.getOwnerUuid())) {
               return playerGirlEntity;
            }
         }
      } catch (ConcurrentModificationException concurrentModificationException3) {
      }

      return null;
   }

   @Override
   public TargetPoint getBroadcastTargetPoint() {
      return new TargetPoint(this.dimension, this.posX, this.posY - 0.0, this.posZ, 50.0);
   }

   public void syncActionAndModel(int i, SexAction sexAction) {
      ModNetwork.network.sendToAllTracking(new ForcePlayerGirlUpdatePacket(this.getOwnerUuid(), i, sexAction), this.getBroadcastTargetPoint());
   }

   public EntityPlayer resolveRenderedPlayer(EntityPlayer player) {
      return player;
   }

   public boolean shouldMirrorPlayerActions() {
      return true;
   }

   public Vec3d getRenderAnchorPosition(Vec3d vec3d, float f) {
      return vec3d;
   }

   @Override
   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean canStartBedSex() {
      return true;
   }

   public boolean legacyHook() {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public void onBedRightClickClient() {
   }

   public boolean canInteractWithPlayers() {
      return true;
   }

   public boolean tryStartActionWithoutPrompt(String string) {
      return false;
   }

   public boolean isStripDisabled() {
      return true;
   }

   @Override
   public String getCharacterName() {
      if (this.syncedData.get(OWNER_UUID).isPresent()) {
         EntityPlayer player = this.world.getPlayerEntityByUUID((UUID)this.syncedData.get(OWNER_UUID).get());

         if (player != null) {
            return player.getName();
         }

      }

      return "anonymous horny girl";
   }

   public void onBedSexStart() {
   }

   public abstract void startPromptedAction(String var1, UUID var2);

   public abstract GirlHandModel getHandModel(int var1);

   public abstract String getHandTexturePath(int var1);

   public Vec3i getHandColor(int i) {
      return new Vec3i(255, 255, 255);
   }

   @Override
   public boolean canBePushed() {
      return false;
   }

   @Override
   public boolean isNotColliding() {
      return true;
   }

   public boolean shouldFlipCamera() {
      return false;
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.syncedData.register(OWNER_UUID, Optional.absent());
   }

   @SideOnly(Side.CLIENT)
   public static void endInteractionForLocalPlayer() {
      PlayerGirlEntity playerGirlEntity = getGirlByOwnerUuid(Minecraft.getMinecraft().player.getPersistentID());

      if (playerGirlEntity == null) {
         return;
      }

      playerGirlEntity.endInteraction();
   }

   @Override
   public void endInteraction() {
      this.savedPlayerPosition = null;
      this.setNoGravity(false);
      if (this.world.isRemote) {
         this.restoreLocalPlayer();
      }

   }

   @SideOnly(Side.CLIENT)
   @Override
   protected void restoreLocalPlayer() {
      if (!this.isLocalPlayerPartner() && !this.isOwnedByLocalPlayer()) {
         return;
      }

      AnimationInputLock.setInputEnabled(true);
      EntityPlayerSP playerSp = Minecraft.getMinecraft().player;
      playerSp.setInvisible(false);
      playerSp.setNoGravity(false);
      playerSp.noClip = false;
      this.syncedData.set(SHOULD_BE_AT_TARGET_POS, false);
      ModNetwork.network.sendToServer(new ResetGirlPacket(this.getGirlUuid()));
   }

   @SideOnly(Side.CLIENT)
   @Override
   public boolean shouldRenderCustomModels() {
      Minecraft minecraft = Minecraft.getMinecraft();
      return !(this.isOwnedByLocalPlayer() && minecraft.gameSettings.thirdPersonView == 0);
   }

   protected void setOwnerFlyingAllowed(boolean flag) {
      if (!allowFlying) {
         return;
      }

      if (this.getOwnerUuid() == null) {
         return;
      }

      EntityPlayer player = this.world.getPlayerEntityByUUID(this.getOwnerUuid());

      if (player == null) {
         return;
      }

      player.capabilities.allowFlying = flag;
      if (!flag) {
         player.capabilities.isFlying = false;
      }

      player.sendPlayerAbilities();
   }

   public static boolean hasGirlForUuid(UUID uuid) {
      registerOwnedGirls();

      for (Entry<UUID, PlayerGirlEntity> var2 : girlsByOwnerUuid.entrySet()) {
         UUID uuid2 = var2.getKey();

         if (uuid.equals(uuid2)) {
            return true;
         }

      }

      return false;
   }

   public static boolean hasGirlForPlayer(EntityPlayer player) {
      if (player == null) {
         return false;
      }

      return hasGirlForUuid(player.getPersistentID());
   }

   @Override
   public AxisAlignedBB getEntityBoundingBox() {
      return super.getEntityBoundingBox().offset(0.0, 0.5, 0.0);
   }

   protected EntityPlayer findNearestOtherPlayer() {
      List<EntityPlayer> list = this.world.playerEntities;
      EntityPlayer player = null;

      for (EntityPlayer var4 : list) {
         if (var4.getPersistentID().equals(this.syncedData.get(OWNER_UUID).get())) {
            continue;
         }

         if (player == null) {
            player = var4;
         } else {
            double d = player.getDistanceSq(this.getSoundPosition().x, this.getSoundPosition().y, this.getSoundPosition().z);
            double d3 = var4.getDistanceSq(this.getSoundPosition().x, this.getSoundPosition().y, this.getSoundPosition().z);
            if (d3 < d) {
               player = var4;
            }
         }
      }

      return player;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public boolean isClosestPlayerLocal() {
      EntityPlayer player2 = this.findNearestOtherPlayer();

      if (player2 == null) {
         return false;
      }

      return player2.getPersistentID().equals(Minecraft.getMinecraft().player.getPersistentID());
   }

   public Vec3d getSoundPosition() {
      return new Vec3d(this.posX, this.posY - 0.0, this.posZ);
   }

   protected void beginSexWithPlayer(UUID uuid) {
      EntityPlayerMP playerMp = (EntityPlayerMP)this.world.getPlayerEntityByUUID(uuid);
      EntityPlayerMP playerMp2 = (EntityPlayerMP)this.world.getPlayerEntityByUUID((UUID)this.syncedData.get(OWNER_UUID).get());
      ModNetwork.network.sendTo(new SetPlayerMovementPacket(false), playerMp);
      ModNetwork.network.sendTo(new SetPlayerMovementPacket(false), playerMp2);
      this.setPartnerUuid(uuid);
      this.rotationYaw = 0.0F;
      this.rotationYawHead = 0.0F;
      playerMp.rotationYaw = 180.0F;
      playerMp.rotationYawHead = 180.0F;
      playerMp.setNoGravity(true);
      playerMp.noClip = true;
      Vec3d vec3d = this.getPositionVector();
      playerMp.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z + 1.0);
      playerMp.capabilities.isFlying = true;
      playerMp2.capabilities.isFlying = true;
      this.alignPlayerForSex(uuid);
      this.syncedData.set(SHOULD_BE_AT_TARGET_POS, true);
      this.setTargetPosition(vec3d);
      this.setSyncedYaw(0.0F);
   }

   @Override
   protected void playStepSound(BlockPos blockPos, Block block) {
      super.playStepSound(blockPos, block);
   }

   public AxisAlignedBB getPlayerBoundingBox(EntityPlayer player) {
      return player.getEntityBoundingBox();
   }

   @Override
   public void onUpdate() {
      this.noClip = true;
      this.setNoGravity(true);
      super.onUpdate();
      this.updateStripTimer();
      if (!this.world.isRemote) {
         return;
      }

      if (this.isOwnedByLocalPlayer()) {
         GenderSwapPromptManager.INSTANCE.tick();
      }

   }

   @SideOnly(Side.CLIENT)
   void syncEyeHeightToClientPlayer() {
      Minecraft.getMinecraft().player.eyeHeight = this.getEyeHeight();
   }

   @SideOnly(Side.CLIENT)
   public boolean isOwnedByLocalPlayer() {
      if (!this.syncedData.get(OWNER_UUID).isPresent()) {
         return false;
      }

      return ((UUID)this.syncedData.get(OWNER_UUID).get()).equals(Minecraft.getMinecraft().player.getPersistentID());
   }

   public boolean shouldRenderInvisiblePlayer() {
      return false;
   }

   void applyCustomModelFromPlayer(EntityPlayer player) {
      NBTTagCompound nbt = player.getEntityData();
      String string = nbt.getString("sexmod:CustomModel" + CharacterType.ofEntity(this));
      this.setCustomModel(string);
   }

   @Override
   public void updateAITasks() {
      PlayerGirlEntity.registerOwnedGirls();
      this.updateSexActionTicks();
      this.updateCustomModels();
      UUID uUID = this.getOwnerUuid();
      if (uUID == null) {
         return;
      }

      EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(uUID);
      if (entityPlayer == null) {
         this.setPositionAndUpdate(this.posX, 0.0, this.posZ);
         return;
      }

      this.applyCustomModelFromPlayer(entityPlayer);
      if (this.shouldBeAtTargetPos()) {
         Vec3d vec3d = this.getTargetPosition();
         this.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
      } else {
         this.setPositionAndUpdate(entityPlayer.posX, entityPlayer.posY + 0.0, entityPlayer.posZ);
      }

      SexAction sexAction = this.getCurrentAction();
      if (sexAction == SexAction.NULL && entityPlayer.isSwingInProgress) {
         this.setCurrentAction(SexAction.ATTACK);
      } else if (sexAction == SexAction.ATTACK && !entityPlayer.isSwingInProgress) {
         this.setCurrentAction(SexAction.NULL);
      }
   }

   void updateStripTimer() {
      if (this.stripTimer == -1) {
         return;
      }

      ++this.stripTimer;
      if (!this.world.isRemote && this.stripTimer == 65) {
         this.setCurrentModel(this.getCurrentModel() == 0 ? 1 : 0);
      }

      if (this.stripTimer < 100) {
         return;
      }

      if (this.getCurrentAction() != SexAction.STRIP) {
         return;
      }

      if (this.world.isRemote) {
         this.enterFirstPersonView();
         return;
      }

      this.setCurrentAction(SexAction.NULL);
   }

   @SideOnly(Side.CLIENT)
   void enterFirstPersonView() {
      if (this.isOwnedByLocalPlayer()) {
         Minecraft minecraft = Minecraft.getMinecraft();
         minecraft.gameSettings.thirdPersonView = 0;
         minecraft.entityRenderer.loadEntityShader(minecraft.getRenderViewEntity());
         AnimationInputLock.setInputEnabled(true);
      }
   }

   public boolean shouldOverrideCamera() {
      return this.shouldBeAtTargetPos();
   }

   public Vec3d adjustCameraPosition(Vec3d vec3d, float f) {
      return vec3d;
   }

   public boolean handleCameraRotation(SexAction sexAction, EntityPlayer player) {
      return false;
   }

   public boolean canBeInteractedWith() {
      return true;
   }

   public void onPlayerLoggedOut(EntityPlayer player) {
   }

   @Override
   public void setCurrentAction(SexAction sexAction) {
      if (!this.world.isRemote && sexAction == SexAction.NULL && this.shouldBeAtTargetPos()) {
         System.out.println("prevented a potential animation break");
         return;
      }

      if (sexAction == SexAction.STRIP) {
         this.stripTimer = this.world.isRemote ? 5 : 0;
      }

      super.setCurrentAction(sexAction);
   }

   public void syncArmorFromPlayer(EntityPlayer player) {
      this.syncedData.set(HELMET_ITEM, ItemStack.EMPTY);
      this.syncedData.set(CHEST_ITEM, ItemStack.EMPTY);
      this.syncedData.set(LEGS_ITEM, ItemStack.EMPTY);
      this.syncedData.set(BOOTS_ITEM, ItemStack.EMPTY);

      for (ItemStack var3 : player.getArmorInventoryList()) {
         if (var3.getItem() instanceof ItemElytra) {
            this.syncedData.set(CHEST_ITEM, var3);
            continue;
         }

         if (!(var3.getItem() instanceof ItemArmor)) {
            continue;
         }

         ItemArmor itemArmor = (ItemArmor)var3.getItem();

         switch (itemArmor.getEquipmentSlot()) {
            case HEAD:
               this.syncedData.set(HELMET_ITEM, var3);
               break;
            case CHEST:
               this.syncedData.set(CHEST_ITEM, var3);
               break;
            case LEGS:
               this.syncedData.set(LEGS_ITEM, var3);
               break;
            case FEET:
               this.syncedData.set(BOOTS_ITEM, var3);
               break;
         }
      }
   }

   public UUID getOwnerUuid() {
      return this.syncedData.get(OWNER_UUID).isPresent() ? (UUID)this.syncedData.get(OWNER_UUID).get() : null;

   }

   @Nullable
   public EntityPlayer getOwnerPlayer() {
      UUID uuid = this.getOwnerUuid();

      if (uuid == null) {
         return null;
      }

      return this.world.getPlayerEntityByUUID(uuid);
   }

   public void setOwnerUuid(Optional<UUID> optional) {
      this.syncedData.set(OWNER_UUID, optional);
   }

   public void onRemoved() {
   }

   public void onSpawned() {
   }

   public static void registerOwnedGirls() {
      ArrayList<PlayerGirlEntity> list2 = new ArrayList<>();

      try {
         for (PlayerGirlEntity var2 : unassignedGirls) {
            if (var2.getOwnerUuid() != null) {
               girlsByOwnerUuid.put(var2.getOwnerUuid(), var2);
               list2.add(var2);
            }

         }
      } catch (ConcurrentModificationException concurrentModificationException2) {
         // BUG (suspected): ConcurrentModificationException swallowed by ZKM; unassignedGirls is
         // mutated concurrently (girl spawn/remove), so some girls may be skipped this tick.
      }

      for (PlayerGirlEntity var6 : list2) {
         unassignedGirls.remove(var6);
      }

      removeDeadGirlsFromRegistry();
   }

   static void removeDeadGirlsFromRegistry() {
      ArrayList<UUID> list2 = new ArrayList<>();

      for (Entry<UUID, PlayerGirlEntity> var2 : girlsByOwnerUuid.entrySet()) {
         if (((PlayerGirlEntity)var2.getValue()).isDead) {
            list2.add(var2.getKey());
         }

      }

      for (UUID var5 : list2) {
         girlsByOwnerUuid.remove(var5);
      }
   }

   protected boolean hasGirlFor(UUID uuid) {
      if (uuid == null) {
         return false;
      }

      PlayerGirlEntity playerGirlEntity = getGirlByOwnerUuid(uuid);

      if (playerGirlEntity != null) {
         return true;
      }

      return false;
   }

   @Override
   public void onActionMenuClick(String string, UUID uuid) {
      if (this.tryStartActionWithoutPrompt(string)) {
         return;
      }

      if (!this.syncedData.get(OWNER_UUID).isPresent()) {
         return;
      }

      ModNetwork.network.sendToServer(new SexPromptPacket(string, uuid, (UUID)this.syncedData.get(OWNER_UUID).get(), this.sendPromptToOwner));
      this.sendPromptToOwner = true;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setString("owner", ((UUID)this.syncedData.get(OWNER_UUID).get()).toString());
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.syncedData.set(OWNER_UUID, Optional.of(UUID.fromString(nbt.getString("owner"))));
      unassignedGirls.add(this);
   }

   @Override
   public void playSoundAt(SoundEvent soundEvent, float f, float f3) {
      Vec3d vec3d = this.getSoundPosition();

      if (this.world.isRemote) {
         this.world.playSound(vec3d.x, vec3d.y, vec3d.z, soundEvent, SoundCategory.NEUTRAL, f, f3, false);
         return;
      }

      this.world.playSound(null, new BlockPos(vec3d.x, vec3d.y, vec3d.z), soundEvent, SoundCategory.PLAYERS, f, f3);
   }

   @Override
   public void playSoundAt(SoundEvent soundEvent) {
      this.playSoundAt(soundEvent, 1.0F, 1.0F);
   }

   public void playRandomSound(SoundEvent[] soundEventArray) {
      this.playSoundAt(soundEventArray[this.getRNG().nextInt(soundEventArray.length)], 1.0F, 1.0F);
   }

   @Override
   public void playSoundAt(SoundEvent soundEvent, float f) {
      this.playSoundAt(soundEvent, f, 1.0F);
   }

   @Override
   protected void handleQueuedAction() {
   }

}
