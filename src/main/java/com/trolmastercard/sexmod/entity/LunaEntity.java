/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraftforge.event.entity.EntityJoinWorldEvent
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 *  net.minecraftforge.fml.common.network.simpleimpl.IMessage
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.client.gui.GirlActionMenuScreen;
import com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay;
import com.trolmastercard.sexmod.client.gui.ScreenWipeTransitionOverlay;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.ISexPreparableGirl;
import com.trolmastercard.sexmod.entity.ISexReadyGirl;
import com.trolmastercard.sexmod.entity.LunaHookEntity;
import com.trolmastercard.sexmod.entity.NpcGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.entity.ai.ToggleableWatchClosestAI;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.item.ItemLunaRod;
import com.trolmastercard.sexmod.network.CatActivateFishingPacket;
import com.trolmastercard.sexmod.network.CatEatingDonePacket;
import com.trolmastercard.sexmod.network.CatThrowAwayItemPacket;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.network.ResetGirlPacket;
import com.trolmastercard.sexmod.network.SendChatMessagePacket;
import com.trolmastercard.sexmod.network.SendCompanionHomePacket;
import com.trolmastercard.sexmod.network.SendGirlToSexPacket;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.MiscUtil;
import com.trolmastercard.sexmod.util.VectorUtil;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.resources.I18n;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Biomes;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;

public class LunaEntity
extends NpcGirlEntity
implements ISexReadyGirl,
ISexPreparableGirl {
    public static double HOOK_CAST_POWER = 0.01;
    public ItemStack lunaRodStack = new ItemStack(ItemLunaRod.INSTANCE);
    public static final DataParameter<Float> PATH_END_DISTANCE = EntityDataManager.createKey(LunaEntity.class, DataSerializers.FLOAT).getSerializer().createKey(121);
    public static final DataParameter<ItemStack> EQUIPPED_ROD = EntityDataManager.createKey(LunaEntity.class, DataSerializers.ITEM_STACK).getSerializer().createKey(120);
    public static final DataParameter<Boolean> FISHING = EntityDataManager.createKey(LunaEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(119);
    public static final DataParameter<ItemStack> CAUGHT_ITEM = EntityDataManager.createKey(LunaEntity.class, DataSerializers.ITEM_STACK).getSerializer().createKey(118);
    static final float RUN_DISTANCE_THRESHOLD = 3.0f;
    static final float FISHING_COOLDOWN_TICKS = 1200.0f;
    @Nullable
    public LunaHookEntity fishHook;
    public float eatingProgress = 1.0f;
    public float caughtItemFlyProgress = 0.0f;
    int fishingCooldownTimer = 8000;
    public boolean sexReady = false;
    int sexReadyTimer = 0;
    boolean walkingToBed = false;
    int bedWalkTimer = 0;
    int catSitTimer = 0;
    public BlockPos fishingSpotPos;
    int fishingSpotDepth = 0;
    int spotSwitchTimer = 0;
    boolean fishingActive;
    long hookRemovalTime = 0L;
    boolean sexPrepared = false;
    Path fishingSpotPath = null;
    int fishingAttemptCount = 0;
    HashSet<BlockPos> usedFishingSpots = new HashSet<>();
    boolean touchBoobsVariant1 = false;
    boolean idleVariant2 = false;

    public LunaEntity(World world) {
        super(world);
        this.heldItemRotationX = 230;
        this.attackItemRotationX = 150;
        this.bowItemRotationX = 320;
        this.attackItemOffset = new Vec3d(0.0, -0.05999999718368053, 0.10000001192092894);
        if (this.equipmentInventory.getStackInSlot(0) == ItemStack.EMPTY) {
            this.equipmentInventory.setStackInSlot(0, new ItemStack(Items.IRON_AXE));
        }
         if (this.equipmentInventory.getStackInSlot(6) == ItemStack.EMPTY) {
             this.equipmentInventory.setStackInSlot(6, new ItemStack(Items.FISHING_ROD));
         }

    }

    @Override
    public String getCharacterName() {
        return "Luna";
    }

    @Override
    public float getNameplateOffset() {
        return -0.2f;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.syncedData.register(PATH_END_DISTANCE, Float.valueOf(0.0f));
        this.syncedData.register(EQUIPPED_ROD, ItemStack.EMPTY);
        this.syncedData.register(FISHING, false);
        this.syncedData.register(CAUGHT_ITEM, ItemStack.EMPTY);
    }

    @Override
    public void onNewHomeSet() {
        this.displayChatLocally("Love it here owo");
        this.playRandomSoundAt(ModSounds.GIRLS_LUNA_OWO, new int[0]);
    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        // Cum actions are terminal; block switching back into their slow/fast variants.
        if (this.getCurrentAction() == SexAction.COWGIRL_SITTING_CUM
                && (sexAction == SexAction.COWGIRL_SITTING_SLOW || sexAction == SexAction.COWGIRL_SITTING_FAST)) {
            return;
        }
        if (this.getCurrentAction() == SexAction.TOUCH_BOOBS_CUM
                && (sexAction == SexAction.TOUCH_BOOBS_FAST || sexAction == SexAction.TOUCH_BOOBS_SLOW)) {
            return;
        }
        super.setCurrentAction(sexAction);
    }

    @Override
    public void getReadyForSex() {
        this.sexReady = true;
    }

    @Override
    public float getEyeHeight() {
        return 1.34f;
    }

    @Override
    public boolean processInteract(EntityPlayer entityPlayer, EnumHand enumHand) {
        if (super.processInteract(entityPlayer, enumHand)) {
            return true;
        }
        ItemStack itemStack = entityPlayer.getHeldItem(enumHand);
        if (itemStack.getItem() == Items.NAME_TAG) {
            itemStack.interactWithEntity(entityPlayer, this, enumHand);
            return true;
        }
        if (this.world.isRemote && !this.onPlayerInteract(entityPlayer)) {
            this.displayChatLocally(I18n.format("bia.dialogue.busy", new Object[0]));
        }
        return true;
    }

    @Override
    public boolean onPlayerInteract(EntityPlayer entityPlayer) {
        String[] stringArray = new String[]{"action.names.sex", "action.names.touchboobs", "action.names.headpat"};
        ItemStack[] itemStackArray = new ItemStack[]{new ItemStack(Items.FISH, 3, 0), new ItemStack(Items.FISH, 2, 1), null};
        LunaEntity.openActionMenu(entityPlayer, (GirlEntity)this, stringArray, itemStackArray);
        return true;
    }

    @SideOnly(value=Side.CLIENT)
    protected static void openActionMenu(EntityPlayer entityPlayer, GirlEntity girlEntity, String[] stringArray, ItemStack[] itemStackArray) {
        Minecraft.getMinecraft().displayGuiScreen(new GirlActionMenuScreen(girlEntity, entityPlayer, stringArray, itemStackArray, true));
    }

    public void setCaughtItem(ItemStack itemStack) {
        this.syncedData.set(CAUGHT_ITEM, itemStack);
    }

    @Override
    public void resetAiTasks() {
        this.wanderAI = new EntityAIWanderAvoidWater(this, 0.35);
        this.watchClosestAI = new ToggleableWatchClosestAI(this, EntityPlayer.class, 3.0f, 1.0f);
        this.tasks.addTask(5, this.watchClosestAI);
        this.tasks.addTask(5, this.wanderAI);
    }

    @Override
    public void updateAITasks() {
        super.updateAITasks();
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(this.hasMaster() ? 0.5 : 1.0);
        this.updatePathEndDistance();
        this.updateFishing();
        this.syncedData.set(FISHING, this.fishHook != null && this.syncedData.get(CAUGHT_ITEM) == ItemStack.EMPTY);
        if (this.hookRemovalTime == this.world.getTotalWorldTime() && this.fishHook != null) {
            this.world.removeEntity(this.fishHook);
            this.fishHook = null;
        }
        if (this.walkingToBed) {
            double d = this.getTargetPosition().distanceTo(this.getPositionVector());
            if (d < 0.5 || this.bedWalkTimer > 200) {
                this.walkingToBed = false;
                this.bedWalkTimer = 0;
                this.syncedData.set(SHOULD_BE_AT_TARGET_POS, true);
                this.noClip = true;
                this.setNoGravity(true);
                this.motionX = 0.0;
                this.motionY = 0.0;
                this.motionZ = 0.0;
                this.setCurrentAction(SexAction.WAIT_CAT);
            } else if (++this.bedWalkTimer == 60 || this.bedWalkTimer == 120) {
                this.getNavigator().clearPath();
                this.getNavigator().tryMoveToXYZ(this.getTargetPosition().x, this.getTargetPosition().y, this.getTargetPosition().z, 0.2);
            }
        }
        if (this.sexReady) {
            ++this.sexReadyTimer;
            if (this.getPositionVector().equals(this.getTargetPosition()) || this.sexReadyTimer > 40) {
                this.sexReady = false;
                this.sexReadyTimer = 0;
                // BUG (suspected): NPE if the partner is no longer online (getPlayerByUUID returns null here).
                this.setSyncedYaw(this.world.getMinecraftServer().getPlayerList().getPlayerByUUID(this.getPartnerUuid()).rotationYaw + 180.0f);
                this.syncedData.set(SHOULD_BE_AT_TARGET_POS, true);
                this.getNavigator().clearPath();
                this.handleQueuedAction();
            } else {
                this.rotationYaw = this.getSyncedYaw().floatValue();
                this.setNoGravity(false);
                Vec3d vec3d = MathUtil.stepTowards(this.getPositionVector(), this.getTargetPosition(), 40 - this.sexReadyTimer);
                this.setPosition(vec3d.x, vec3d.y, vec3d.z);
            }
        }
        this.syncRodEnchantments();
        this.syncedData.set(EQUIPPED_ROD, this.equipmentInventory.getStackInSlot(6));
    }

    void syncRodEnchantments() {
        ItemStack itemStack = this.lunaRodStack;
        ItemStack itemStack2 = this.syncedData.get(EQUIPPED_ROD);
         if (itemStack2.equals(ItemStack.EMPTY)) {
             return;
         }

        Map<Enchantment, Integer> map = EnchantmentHelper.getEnchantments(itemStack2);
        EnchantmentHelper.setEnchantments(map, itemStack);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (SexAction.WAIT_CAT.equals(this.getCurrentAction())) {
            this.updateWaitCat();
        } else {
            this.catSitTimer = 0;
        }
    }

    void updateWaitCat() {
        EntityPlayer entityPlayer = this.world.getClosestPlayerToEntity(this, 10.0);
        if (entityPlayer == null) {
            return;
        }
        if (entityPlayer.getDistance(this) > 1.25f) {
            return;
        }
        if (this.world.isRemote) {
            this.updateWaitCatClient(entityPlayer, this.catSitTimer);
        } else if (this.catSitTimer == 25) {
            this.setPartnerUuid(entityPlayer.getPersistentID());
            entityPlayer.moveRelative(0.0f, 0.0f, 0.0f, 0.0f);
            entityPlayer.setPositionAndUpdate(this.getPositionVector().x, this.getPositionVector().y, this.getPositionVector().z);
            this.setCurrentAction(SexAction.COWGIRL_SITTING_INTRO);
            entityPlayer.setRotationYawHead(this.getSyncedYaw().floatValue() + 180.0f);
            entityPlayer.rotationYaw = this.getSyncedYaw().floatValue() + 180.0f;
            entityPlayer.prevRotationYaw = this.getSyncedYaw().floatValue() + 180.0f;
            this.cameraYaw = this.getSyncedYaw().floatValue() + 180.0f;
            this.orbitCamera(0.0, -0.075f, -0.7109375, 0.0f, 0.0f);
            this.syncedData.set(CURRENT_MODEL, 0);
        }
        ++this.catSitTimer;
    }

    @SideOnly(value=Side.CLIENT)
    void updateWaitCatClient(EntityPlayer entityPlayer, int n) {
        EntityPlayerSP entityPlayerSP;
        if (n == 0) {
            entityPlayerSP = Minecraft.getMinecraft().player;
             if (entityPlayerSP.getPersistentID().equals(entityPlayer.getPersistentID())) {
                 ScreenWipeTransitionOverlay.start();
                 entityPlayerSP.setVelocity(0.0, 0.0, 0.0);
                 AnimationInputLock.setInputEnabled(false);
             }

        }
        if (n == 25) {
            entityPlayerSP = Minecraft.getMinecraft().player;
             if (entityPlayerSP.getPersistentID().equals(entityPlayer.getPersistentID())) {
                 Minecraft.getMinecraft().gameSettings.thirdPersonView = 2;
             }

        }
    }

    @Override
    public void prepareForSex() {
        this.syncedData.set(SHOULD_BE_AT_TARGET_POS, false);
        this.setCurrentAction(SexAction.NULL);
        this.sexPrepared = true;
        BlockPos blockPos = this.findNearestBlock(this.getPosition());
        if (blockPos == null) {
            this.playRandomSoundAt(ModSounds.GIRLS_LUNA_GIGGLE, new int[0]);
            ModNetwork.network.sendToAllAround(new SendChatMessagePacket("<" + this.getCharacterName() + "> Heh.. there is no bed nearby.. but I already ate the fish so nya~ hehe", this.dimension, this.getGirlUuid()), this.getBroadcastTargetPoint());
            return;
        }
        Vec3d vec3d = new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        int[] nArray = new int[]{0, 180, -90, 90};
        Vec3d[][] vec3dArrayArray = new Vec3d[][]{{new Vec3d(0.5, 0.0, -0.5), new Vec3d(0.0, 0.0, -1.0)}, {new Vec3d(0.5, 0.0, 1.5), new Vec3d(0.0, 0.0, 1.0)}, {new Vec3d(-0.5, 0.0, 0.5), new Vec3d(-1.0, 0.0, 0.0)}, {new Vec3d(1.5, 0.0, 0.5), new Vec3d(1.0, 0.0, 0.0)}};
        int n = -1;
        for (int i = 0; i < vec3dArrayArray.length; ++i) {
            Vec3d vec3d2 = vec3d.add(vec3dArrayArray[i][1]);
            if (this.world.getBlockState(new BlockPos(vec3d2.x, vec3d2.y, vec3d2.z)).getBlock() != Blocks.AIR) {
                continue;
            }
            if (n == -1) {
                n = i;
                continue;
            }
            Vec3d current = vec3d.add(vec3dArrayArray[n][0]);
            Vec3d candidate = vec3d.add(vec3dArrayArray[i][0]);
            double d = this.getPosition().distanceSq(current.x, current.y, current.z);
            double d2 = this.getPosition().distanceSq(candidate.x, candidate.y, candidate.z);
            if (d2 < d) {
                n = i;
            }
        }
        if (n == -1) {
            this.playRandomSoundAt(ModSounds.GIRLS_LUNA_GIGGLE, new int[0]);
            this.displayChatLocally("Heh.. the bed is obscured.. but I already ate the fish so nya~ hehe");
            return;
        }
        Vec3d vec3d3 = vec3d.add(vec3dArrayArray[n][0]);
        this.setSyncedYaw(nArray[n]);
        this.setTargetPosition(new Vec3d(vec3d3.x, vec3d3.y, vec3d3.z));
        this.cameraYaw = this.getSyncedYaw().floatValue();
        this.getNavigator().clearPath();
        this.getNavigator().tryMoveToXYZ(vec3d3.x, vec3d3.y, vec3d3.z, 0.2);
        this.walkingToBed = true;
        this.bedWalkTimer = 0;
    }

    public void throwAwayItem() {
        EntityItem entityItem = new EntityItem(this.world, this.posX, this.posY, this.posZ, this.syncedData.get(CAUGHT_ITEM));
        Vec3d vec3d = VectorUtil.rotateYaw(new Vec3d(0.0, (double)0.2f + Math.random() * (double)0.1f, (double)-0.2f + Math.random() * (double)-0.1f), this.rotationYaw);
        entityItem.motionX = vec3d.x;
        entityItem.motionY = vec3d.y;
        entityItem.motionZ = vec3d.z;
        this.world.spawnEntity(entityItem);
        this.syncedData.set(CAUGHT_ITEM, ItemStack.EMPTY);
    }

    public void stopFishing() {
         this.fishingSpotPos = null;
         this.fishingSpotDepth = 0;
         this.spotSwitchTimer = 0;
         this.fishingActive = false;
         this.syncedData.set(SHOULD_BE_AT_TARGET_POS, false);
         this.syncedData.set(CAUGHT_ITEM, ItemStack.EMPTY);
         this.setSilent(false);
         this.setCurrentAction(SexAction.NULL);
         if (this.fishHook != null) {
             this.world.removeEntity(this.fishHook);
             this.fishHook = null;
         }

         if (this.getPartnerUuid() != null) {
             return;
         }

         this.watchClosestAI = new ToggleableWatchClosestAI(this, EntityPlayer.class, 3.0f, 1.0f);
         this.tasks.addTask(5, this.watchClosestAI);
         if (this.hasMaster()) {
             return;
         }

        this.wanderAI = new EntityAIWanderAvoidWater(this, 0.35);
        this.tasks.addTask(5, this.wanderAI);
    }

    public void onEatingDone() {
         this.stopFishing();
         if (++this.fishingAttemptCount >= 3) {
             this.fishingAttemptCount = 0;
             this.fishingCooldownTimer = 0;
         }

    }

    void updateFishing() {
        if (this.hasMaster() || this.getPartnerUuid() != null || this.sexPrepared) {
            if (!this.syncedData.get(FISHING).booleanValue()) {
                return;
            }
            this.stopFishing();
            return;
        }
        ++this.fishingCooldownTimer;
        if ((float)this.fishingCooldownTimer < FISHING_COOLDOWN_TICKS) {
            return;
        }
        if (this.fishHook != null && this.fishHook.ticksCatchable == 15) {
            ((ItemLunaRod)this.lunaRodStack.getItem()).castOrRetrieveHook(this.world, this, EnumHand.MAIN_HAND);
            this.hookRemovalTime = this.world.getTotalWorldTime() + 20L;
            ItemStack caughtItem = this.syncedData.get(CAUGHT_ITEM);
            if (caughtItem != ItemStack.EMPTY) {
                if (caughtItem.getItem() instanceof ItemFood) {
                    this.setCurrentAction(SexAction.FISHING_EAT);
                } else {
                    this.setCurrentAction(SexAction.FISHING_THROW_AWAY);
                }
            }
        }
        if (!this.getCurrentAction().toString().toLowerCase().contains("fishing")) {
            this.findFishingSpot();
            this.navigateToFishingSpot();
        }
        if (this.fishingSpotPos != null && this.fishingSpotPath == null
                && this.getNavigator().getPath() == null
                && !this.inWater
                && this.onGround) {
            // Ray-trace result is discarded (kept for its potential chunk-loading side effect).
            this.world.rayTraceBlocks(this.getPositionVector().add(0.0, this.getEyeHeight(), 0.0), new Vec3d(this.fishingSpotPos.getX(), this.fishingSpotPos.getY(), this.fishingSpotPos.getZ()), true);
            this.setSilent(true);
            if (this.wanderAI != null) {
                this.tasks.removeTask(this.wanderAI);
                this.wanderAI = null;
            }
            if (this.watchClosestAI != null) {
                this.tasks.removeTask(this.watchClosestAI);
                this.watchClosestAI = null;
            }
            if (this.getCurrentAction() == SexAction.NULL) {
                this.setCurrentAction(SexAction.FISHING_START);
                this.setTargetPosition(this.getPositionVector());
                this.syncedData.set(SHOULD_BE_AT_TARGET_POS, true);
                this.setSyncedYaw((float)Math.atan2(this.posZ - (double)this.fishingSpotPos.getZ(), this.posX - (double)this.fishingSpotPos.getX()) * 57.29578f + 90.0f);
            }
            return;
        }
        this.fishingSpotPath = this.getNavigator().getPath();
    }

    public void abandonFishingSpot() {
        this.usedFishingSpots.add(this.fishingSpotPos);
        this.stopFishing();
    }

    void navigateToFishingSpot() {
         if (this.fishingSpotPos == null) {
             return;
         }

        PathNavigate pathNavigate = this.getNavigator();
        pathNavigate.tryMoveToXYZ(this.fishingSpotPos.getX(), this.fishingSpotPos.getY(), this.fishingSpotPos.getZ(), 0.35f);
        Path path = pathNavigate.getPath();
         if (path == null) {
             return;
         }

        if (path.getCurrentPathLength() > path.getCurrentPathIndex() + 1) {
            PathPoint pathPoint = path.getPathPointFromIndex(path.getCurrentPathIndex() + 1);
            PathPoint pathPoint2 = path.getPathPointFromIndex(path.getCurrentPathLength() - 1);
            Vec3d vec3d = new Vec3d(pathPoint2.x, pathPoint2.y, pathPoint2.z);
            BlockPos blockPos = new BlockPos(pathPoint.x, pathPoint.y, pathPoint.z);
             if (this.getPositionVector().distanceTo(vec3d) < 0.75) {
                 pathNavigate.clearPath();
                 this.setPosition(vec3d.x, vec3d.y, vec3d.z);
             }

             if (this.world.getBlockState(blockPos.add(0, 1, 0)).getBlock() == Blocks.WATER) {
                 pathNavigate.clearPath();
             }

             if (this.world.getBlockState(blockPos).getBlock() == Blocks.WATER) {
                 pathNavigate.clearPath();
             }

             if (this.world.getBlockState(blockPos.add(0, -1, 0)).getBlock() == Blocks.WATER) {
                 pathNavigate.clearPath();
             }

        }
    }

    void findFishingSpot() {
        BlockPos blockPos = null;
        int n = 0;
        int i = 0;
        while (++i < 50) {
            BlockPos blockPos2 = this.findNearestBlock(this.getPosition(), i + 1, Blocks.WATER, 60, 10, new HashSet<Biome>(Arrays.asList(Biomes.RIVER, Biomes.OCEAN, Biomes.DEEP_OCEAN, Biomes.BEACH, Biomes.STONE_BEACH, Biomes.SWAMPLAND, Biomes.MUTATED_SWAMPLAND)));
            if (blockPos2 == null) {
                break;
            }
            while (this.world.getBlockState(blockPos2.add(0, 1, 0)).getBlock() == Blocks.WATER) {
                blockPos2 = blockPos2.add(0, 1, 0);
            }
            int i3 = 1;
            BlockPos blockPos3 = blockPos2;
            while (this.world.getBlockState(blockPos3.add(0, -1, 0)).getBlock() == Blocks.WATER) {
                blockPos3 = blockPos3.add(0, -1, 0);
                ++i3;
            }
            if (this.usedFishingSpots.contains(blockPos2)) {
                continue;
            }
            if (blockPos == null) {
                blockPos = blockPos2;
                n = i3;
                continue;
            }
            if (i3 <= n) {
                continue;
            }
            blockPos = blockPos2;
            n = i3;
            if (n < 6) {
                continue;
            }
            break;
        }
        if (blockPos == null) {
            return;
        }
        if (this.fishingSpotPos == null || this.fishingSpotDepth < n) {
            this.fishingSpotPos = blockPos;
            this.fishingSpotDepth = n;
        }
        if (!this.fishingSpotPos.equals(blockPos)) {
            if (++this.spotSwitchTimer > 20) {
                this.fishingSpotPos = blockPos;
                this.fishingSpotDepth = n;
            }
        } else {
            this.spotSwitchTimer = 0;
        }
    }

    void updatePathEndDistance() {
        Path path = this.getNavigator().getPath();
         if (path == null) {
             return;
         }

        PathPoint pathPoint = path.getFinalPathPoint();
        PathPoint pathPoint2 = new PathPoint(MiscUtil.roundToInt(this.posX), MiscUtil.roundToInt(this.posY), MiscUtil.roundToInt(this.posZ));
         if (pathPoint == null) {
             return;
         }

        this.syncedData.set(PATH_END_DISTANCE, Float.valueOf(pathPoint.distanceTo(pathPoint2)));
    }

    @Override
    public void onActionMenuClick(String string, UUID uUID) {
         super.onActionMenuClick(string, uUID);
         if ("action.names.touchboobs".equals(string)) {
             this.setPartnerUuid(uUID);
             this.startInteraction(true, true, uUID);
             this.sendDataParameterChange("animationFollowUp", "touch_boobs");
             this.sendDataParameterChange("currentModel", "0");
             AnimationInputLock.setInputEnabled(false);
         }

         if ("action.names.sex".equals(string)) {
             this.setPartnerUuid(uUID);
             this.startInteraction(true, true, uUID);
             this.sendDataParameterChange("animationFollowUp", "sex");
             AnimationInputLock.setInputEnabled(false);
         }

         if ("action.names.headpat".equals(string)) {
             this.setPartnerUuid(uUID);
             this.startInteraction(true, true, uUID);
             AnimationInputLock.setInputEnabled(false);
             this.sendDataParameterChange("animationFollowUp", "headpat");
         }

    }

    @Override
    protected SexAction getAlternateAction(SexAction sexAction) {
         if (sexAction == SexAction.TOUCH_BOOBS_SLOW) {
             return SexAction.TOUCH_BOOBS_FAST;
         }

         if (sexAction == SexAction.COWGIRL_SITTING_SLOW) {
             return SexAction.COWGIRL_SITTING_FAST;
         }

        return null;
    }

    @Override
    protected SexAction getOrgasmAction(SexAction sexAction) {
        if (sexAction == SexAction.TOUCH_BOOBS_SLOW || sexAction == SexAction.TOUCH_BOOBS_FAST) {
            return SexAction.TOUCH_BOOBS_CUM;
        }
        if (sexAction == SexAction.COWGIRL_SITTING_FAST || sexAction == SexAction.COWGIRL_SITTING_SLOW) {
            return SexAction.COWGIRL_SITTING_CUM;
        }
        return null;
    }

    @Override
    protected void handleQueuedAction() {
        String queuedAction = (String)this.syncedData.get(QUEUED_ACTION);
        switch (queuedAction) {
            case "touch_boobs": {
                if (this.getCurrentAction() == SexAction.PAYMENT) {
                    this.setCurrentAction(SexAction.TOUCH_BOOBS_INTRO);
                    break;
                }
                this.setCurrentAction(SexAction.PAYMENT);
                return;
            }
            case "sex": {
                if (this.getCurrentAction() == SexAction.PAYMENT) {
                    ModNetwork.network.sendToServer(new SendGirlToSexPacket(this.getGirlUuid()));
                    ModNetwork.network.sendToServer(new ResetGirlPacket(this.getGirlUuid()));
                } else {
                    this.setCurrentAction(SexAction.PAYMENT);
                }
                return;
            }
            case "headpat": {
                this.setCurrentAction(SexAction.HEAD_PAT);
                break;
            }
        }
        if (this.world.isRemote) {
            this.sendDataParameterChange("animationFollowUp", "");
            return;
        }
        this.syncedData.set(QUEUED_ACTION, "");
    }

    @Override
    protected void playHurtSound(DamageSource damageSource) {
        this.playRandomSoundAt(ModSounds.GIRLS_LUNA_OUU, new int[0]);
    }

    @Override
    @Nullable
    protected SoundEvent getDeathSound() {
         if (this.getRNG().nextFloat() * 100.0f > 95.0f) {
             return ModSounds.GIRLS_ALLIE_SCAWY[2];
         }

        return ModSounds.GIRLS_LUNA_OUU[12];
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(1.0);
    }

    @Override
    protected float getJumpUpwardsMotion() {
        return this.isInWater() ? 1.0f : 0.5f;
    }

    @Override
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        if (this.world instanceof DummyWorldClient) {
            return PlayState.STOP;
        }
        String controllerName = animationEvent.getController().getName();
        switch (controllerName) {
            case "eyes": {
                if (this.getCurrentAction() == SexAction.NULL) {
                    this.playAnimation("animation.cat.blink", true, animationEvent);
                    break;
                }
                this.playAnimation("animation.cat.null", true, animationEvent);
                break;
            }
            case "movement": {
                if (this.getCurrentAction() != SexAction.NULL) {
                    this.playAnimation("animation.cat.null", true, animationEvent);
                    break;
                }
                if (this.isRiding()) {
                    this.playAnimation("animation.cat.sit", true, animationEvent);
                    break;
                }
                if (Math.abs(this.prevPosX - this.posX) + Math.abs(this.prevPosZ - this.posZ) > 0.0) {
                    if (this.onGround && Math.abs(Math.abs(this.prevPosY) - Math.abs(this.posY)) < 0.1F) {
                        this.playAnimation(this.syncedData.get(PATH_END_DISTANCE) < RUN_DISTANCE_THRESHOLD ? "animation.cat.walk" : "animation.cat.run", true, animationEvent);
                    } else {
                        this.playAnimation("animation.cat.fly", true, animationEvent);
                    }
                    this.rotationYaw = this.rotationYawHead;
                    break;
                }
                this.playAnimation("animation.cat.idle" + (this.idleVariant2 ? "2" : ""), true, animationEvent);
                break;
            }
            case "action": {
                switch (this.getCurrentAction()) {
                    case NULL: {
                        this.playAnimation("animation.cat.null", true, animationEvent);
                        break;
                    }
                    case ATTACK: {
                        this.playAnimation("animation.cat.attack" + this.attackTransformVariant, false, animationEvent);
                        break;
                    }
                    case RIDE:
                    case SIT: {
                        this.playAnimation("animation.cat.sit", true, animationEvent);
                        break;
                    }
                    case BOW: {
                        this.playAnimation("animation.cat.bowcharge", false, animationEvent);
                        break;
                    }
                    case THROW_PEARL: {
                        this.playAnimation("animation.cat.throwpearl", true, animationEvent);
                        break;
                    }
                    case DOWNED: {
                        this.playAnimation("animation.cat.downed", true, animationEvent);
                        break;
                    }
                    case FISHING_START: {
                        this.playAnimation("animation.cat.start_fishing", false, animationEvent);
                        break;
                    }
                    case FISHING_IDLE: {
                        this.playAnimation("animation.cat.idle_fishing", true, animationEvent);
                        break;
                    }
                    case FISHING_EAT: {
                        this.playAnimation("animation.cat.eat_fishing", false, animationEvent);
                        break;
                    }
                    case FISHING_THROW_AWAY: {
                        this.playAnimation("animation.cat.throw_away", false, animationEvent);
                        break;
                    }
                    case PAYMENT: {
                        this.playAnimation("animation.cat.payment", false, animationEvent);
                        break;
                    }
                    case TOUCH_BOOBS_INTRO: {
                        this.playAnimation("animation.cat.touch_boobs_intro", false, animationEvent);
                        break;
                    }
                    case TOUCH_BOOBS_SLOW: {
                        this.playAnimation("animation.cat.touch_boobs_slow" + (this.touchBoobsVariant1 ? "1" : ""), true, animationEvent);
                        break;
                    }
                    case TOUCH_BOOBS_FAST: {
                        this.playAnimation("animation.cat.touch_boobs_fast", true, animationEvent);
                        break;
                    }
                    case TOUCH_BOOBS_CUM: {
                        this.playAnimation("animation.cat.touch_boobs_cum", false, animationEvent);
                        break;
                    }
                    case WAIT_CAT: {
                        this.playAnimation("animation.cat.wait", false, animationEvent);
                        break;
                    }
                    case COWGIRL_SITTING_INTRO: {
                        this.playAnimation("animation.cat.sitting_intro", false, animationEvent);
                        break;
                    }
                    case COWGIRL_SITTING_SLOW: {
                        this.playAnimation("animation.cat.sitting_slow", true, animationEvent);
                        break;
                    }
                    case COWGIRL_SITTING_FAST: {
                        this.playAnimation("animation.cat.sitting_fast", true, animationEvent);
                        break;
                    }
                    case COWGIRL_SITTING_CUM: {
                        this.playAnimation("animation.cat.sitting_cum", false, animationEvent);
                        break;
                    }
                    case HEAD_PAT: {
                        this.playAnimation("animation.cat.head_pat", true, animationEvent);
                        break;
                    }
                }
                break;
            }
        }
        return PlayState.CONTINUE;
    }

    @Override
    public void registerControllers(AnimationData animationData) {
         if (this.actionController == null) {
             this.createAnimationControllers();
         }

        AnimationController.ISoundListener iSoundListener = soundKeyframeEvent -> {
            String keyframe = soundKeyframeEvent.sound;
            switch (keyframe) {
                case "attackSound": {
                    this.playSoundAt(SoundEvents.ENTITY_PLAYER_ATTACK_STRONG);
                    break;
                }
                case "attackDone": {
                    this.setCurrentAction(SexAction.NULL);
                    if (++this.attackTransformVariant == 3) {
                        this.attackTransformVariant = 0;
                    }
                    break;
                }
                case "idleDone": {
                    this.idleVariant2 = this.getRNG().nextInt(10) == 0;
                    break;
                }
                case "idle2Done": {
                    this.idleVariant2 = false;
                    break;
                }
                case "pearl": {
                    ModNetwork.network.sendToServer(new SendCompanionHomePacket(this.getGirlUuid()));
                    break;
                }
                case "start_fishingDone": {
                    if (this.isClosestPlayerLocal()) {
                        this.setCurrentAction(SexAction.FISHING_IDLE);
                    }
                    break;
                }
                case "rod_shoot": {
                    if (this.isClosestPlayerLocal()) {
                        ModNetwork.network.sendToServer(new CatActivateFishingPacket(this.getGirlUuid()));
                    }
                    break;
                }
                case "eat": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_EAT), 0.5F + 0.5F * (float)this.rand.nextInt(2), 1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F);
                    this.eatingProgress -= 0.33333334F;
                    break;
                }
                case "eatPay": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_EAT), 0.5F + 0.5F * (float)this.rand.nextInt(2), 1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F);
                    this.baseScale -= 0.33333334F;
                    break;
                }
                case "burp": {
                    this.playSoundAt(SoundEvents.ENTITY_PLAYER_BURP, 0.5F, this.rand.nextFloat() * 0.1F + 0.9F);
                    break;
                }
                case "eatingDone": {
                    if (this.isClosestPlayerLocal()) {
                        ModNetwork.network.sendToServer(new CatEatingDonePacket(this.getGirlUuid()));
                        this.setCurrentAction(SexAction.NULL);
                    }
                    this.eatingProgress = 1.0F;
                    this.caughtItemFlyProgress = 0.0F;
                    break;
                }
                case "throw_away": {
                    if (this.isClosestPlayerLocal()) {
                        ModNetwork.network.sendToServer(new CatThrowAwayItemPacket(this.getGirlUuid()));
                    }
                    this.eatingProgress = 1.0F;
                    this.caughtItemFlyProgress = 0.0F;
                    break;
                }
                case "renderItem": {
                    this.caughtItemFlyProgress = 1.0F;
                    break;
                }
                case "paymentMSG1": {
                    this.displayPlayerMessageLocally(this.getPartnerUuid(), "Here, I know u like fish and yea.. these are for you");
                    this.playSoundAt(ModSounds.MISC_PLOB[0]);
                    break;
                }
                case "paymentMSG2": {
                    this.displayChatLocally("huh~?");
                    this.playRandomSoundAt(ModSounds.GIRLS_LUNA_HUH, new int[0]);
                    break;
                }
                case "paymentMSG3": {
                    this.displayChatLocally("nyyyaaaa~ :D");
                    int[] indices = new int[]{1, 7, 10, 11};
                    int index = indices[this.getRNG().nextInt(indices.length)];
                    this.playSoundAt(ModSounds.GIRLS_LUNA_CUTENYA[index]);
                    break;
                }
                case "paymentMSG4": {
                    this.displayChatLocally("tankuuuu owowowo");
                    this.playRandomSoundAt(ModSounds.GIRLS_LUNA_OWO, new int[0]);
                    break;
                }
                case "paymentDone": {
                    if (this.isClosestPlayerLocal()) {
                        this.handleQueuedAction();
                    }
                    this.baseScale = 1.0F;
                    break;
                }
                case "breath":
                case "rod_breath": {
                    this.playRandomSoundAt(ModSounds.GIRLS_LUNA_LIGHTBREATHING, new int[0]);
                    break;
                }
                case "happyOh": {
                    this.playRandomSoundAt(ModSounds.GIRLS_LUNA_HAPPYOH, new int[0]);
                    break;
                }
                case "cutenya3": {
                    this.playSoundAt(ModSounds.GIRLS_LUNA_CUTENYA[3]);
                    break;
                }
                case "cutenya2": {
                    this.playSoundAt(ModSounds.GIRLS_LUNA_CUTENYA[2]);
                    break;
                }
                case "huh": {
                    this.playRandomSoundAt(ModSounds.GIRLS_LUNA_HUH, new int[0]);
                    break;
                }
                case "hmph": {
                    this.playRandomSoundAt(ModSounds.GIRLS_LUNA_HMPH, new int[0]);
                    break;
                }
                case "hehe":
                case "giggle": {
                    this.playRandomSoundAt(ModSounds.GIRLS_LUNA_GIGGLE, new int[0]);
                    break;
                }
                case "singing": {
                    this.playRandomSoundAt(ModSounds.GIRLS_LUNA_SINGING, new int[0]);
                    break;
                }
                case "touch_boobsMSG1": {
                    this.displayChatLocally("comon~ touch me hihi~");
                    this.playRandomSoundAt(ModSounds.GIRLS_LUNA_GIGGLE, new int[0]);
                    break;
                }
                case "touch": {
                    this.playRandomSoundAt(ModSounds.MISC_TOUCH, new int[0]);
                    break;
                }
                case "jump": {
                    this.playSoundAt(ModSounds.MISC_JUMP[0], 0.2F);
                    break;
                }
                case "horninya": {
                    this.playRandomSoundAt(ModSounds.GIRLS_LUNA_HORNINYA, new int[0]);
                    break;
                }
                case "horninya2":
                case "touch_boobs_cumMSG3":
                case "sitting_cumMSG1": {
                    this.playSoundAt(ModSounds.GIRLS_LUNA_HORNINYA[1]);
                    this.playSoundAt(ModSounds.MISC_CUMINFLATION[0], 5.0F);
                    break;
                }
                case "moan": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_LUNA_MOAN));
                    break;
                }
                case "touch_boobs_introDone": {
                    this.setCurrentAction(SexAction.TOUCH_BOOBS_SLOW);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.reset();
                        HornyMeterHudOverlay.show();
                        AnimationInputLock.setInputEnabled(false);
                    }
                    break;
                }
                case "touch_boobs_slowDone": {
                    if (this.touchBoobsVariant1) {
                        this.touchBoobsVariant1 = false;
                    } else {
                        this.touchBoobsVariant1 = Math.random() < 0.5;
                    }
                    break;
                }
                case "addCumSlow": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "addCumFast": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04);
                    }
                    break;
                }
                case "fastDone": {
                    if (this.isLocalPlayerPartner() && !AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.TOUCH_BOOBS_SLOW);
                    }
                    break;
                }
                case "moanOrNya": {
                    if (Math.random() > 0.5) {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_LUNA_MOAN));
                    } else {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_LUNA_HORNINYA));
                    }
                    break;
                }
                case "blackScreen": {
                    if (this.isLocalPlayerPartner()) {
                        ScreenWipeTransitionOverlay.start();
                    }
                    break;
                }
                case "touch_boobs_cumDone": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.reset();
                        this.endInteraction();
                    }
                    break;
                }
                case "resetGirl": {
                    if (this.isClosestPlayerLocal()) {
                        this.endInteraction();
                    }
                    break;
                }
                case "touch_boobs_cumMSG1": {
                    this.playSoundAt(ModSounds.GIRLS_LUNA_HORNINYA[3]);
                    break;
                }
                case "touch_boobs_cumMSG2": {
                    this.playSoundAt(ModSounds.GIRLS_LUNA_HORNINYA[9]);
                    break;
                }
                case "call_playerMSG1": {
                    this.playRandomSoundAt(ModSounds.GIRLS_LUNA_GIGGLE, new int[0]);
                    this.displayChatLocally("come here - big guy hehe~");
                    break;
                }
                case "pounding": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING));
                    break;
                }
                case "sitting_introMSG1": {
                    this.playRandomSoundAt(ModSounds.GIRLS_LUNA_GIGGLE, new int[0]);
                    this.displayChatLocally("hehe~");
                    break;
                }
                case "sitting_introDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.setCurrentAction(SexAction.COWGIRL_SITTING_SLOW);
                        HornyMeterHudOverlay.reset();
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "sitting_slowMSG1": {
                    if (this.getRNG().nextBoolean()) {
                        if (this.getRNG().nextBoolean()) {
                            this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_LUNA_HORNINYA));
                            break;
                        }
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_LUNA_MOAN));
                    } else {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_LUNA_LIGHTBREATHING));
                    }
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "sitting_fastMSG1": {
                    if (this.getRNG().nextBoolean()) {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_LUNA_HORNINYA));
                    } else {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_LUNA_MOAN));
                    }
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04);
                    }
                    break;
                }
                case "sitting_fastDone": {
                    if (this.isLocalPlayerPartner() && !AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.COWGIRL_SITTING_SLOW);
                        Vec3d offset = new Vec3d(0.0, -0.075F, -0.7109375F);
                        Vec3d rotatedOffset = VectorUtil.rotateYaw(offset, this.getSyncedYaw() + 180.0F);
                        Minecraft.getMinecraft().player.setPosition(this.getTargetPosition().x + rotatedOffset.x, this.getTargetPosition().y + rotatedOffset.y, this.getTargetPosition().z + rotatedOffset.z);
                    }
                    break;
                }
                case "sitting_fastTp": {
                    if (this.isLocalPlayerPartner()) {
                        Vec3d offset = new Vec3d(0.0, -0.160625, -0.9925);
                        Vec3d rotatedOffset = VectorUtil.rotateYaw(offset, this.getSyncedYaw() + 180.0F);
                        Minecraft.getMinecraft().player.setPosition(this.getTargetPosition().x + rotatedOffset.x, this.getTargetPosition().y + rotatedOffset.y, this.getTargetPosition().z + rotatedOffset.z);
                    }
                    break;
                }
                case "headpatMSG1": {
                    this.displayChatLocally("huh?~");
                    this.playRandomSoundAt(ModSounds.GIRLS_LUNA_HUH, new int[0]);
                    break;
                }
                case "headpatMSG2": {
                    this.playRandomSoundAt(ModSounds.GIRLS_LUNA_MMM, new int[0]);
                    break;
                }
                case "headpatMSG3": {
                    this.displayChatLocally("nya~");
                    this.playSoundAt(ModSounds.GIRLS_LUNA_HORNINYA[0]);
                    break;
                }
            }
        };
        this.movementController.transitionLengthTicks = 10.0;
        this.actionController.registerSoundListener(iSoundListener);
        animationData.addAnimationController(this.actionController);
        animationData.addAnimationController(this.movementController);
        animationData.addAnimationController(this.eyesController);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
        super.readEntityFromNBT(nBTTagCompound);
        this.setNoGravity(false);
    }

    public static class a {
        @SubscribeEvent
        public void onEntityJoinWorld(EntityJoinWorldEvent entityJoinWorldEvent) {
            Entity entity = entityJoinWorldEvent.getEntity();
            if (entity instanceof EntityCreeper) {
                EntityCreeper entityCreeper = (EntityCreeper)entity;
                entityCreeper.tasks.addTask(3, new EntityAIAvoidEntity<LunaEntity>(entityCreeper, LunaEntity.class, 6.0f, 1.0, 1.2));
            }
        }
    }
}

