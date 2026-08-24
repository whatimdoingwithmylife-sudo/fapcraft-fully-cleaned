/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nonnull
 *  javax.annotation.Nullable
 *  javax.vecmath.Vector2f
 *  net.minecraftforge.event.entity.living.LivingAttackEvent
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 *  net.minecraftforge.fml.common.gameevent.InputEvent$KeyInputEvent
 *  net.minecraftforge.fml.common.gameevent.PlayerEvent$PlayerChangedDimensionEvent
 *  net.minecraftforge.fml.common.gameevent.TickEvent$ClientTickEvent
 *  net.minecraftforge.fml.common.network.simpleimpl.IMessage
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 *  org.apache.logging.log4j.Level
 */
package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.ClientProxy;
import com.trolmastercard.sexmod.Main;
import com.trolmastercard.sexmod.client.gui.GoblinShoulderActionWheelScreen;
import com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay;
import com.trolmastercard.sexmod.client.gui.ScreenWipeTransitionOverlay;
import com.trolmastercard.sexmod.custommodel.CustomModelBone;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.GoblinEyeColor;
import com.trolmastercard.sexmod.entity.GoblinHairColor;
import com.trolmastercard.sexmod.entity.GoblinSkinColor;
import com.trolmastercard.sexmod.entity.IPlayerOwnedGirl;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.RandomizedAppearanceGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.entity.ai.OpenDoorAI;
import com.trolmastercard.sexmod.entity.ai.ToggleableWatchClosestAI;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.network.ResetGirlPacket;
import com.trolmastercard.sexmod.network.SetPlayerMovementPacket;
import com.trolmastercard.sexmod.render.GoblinNpcRenderer;
import com.trolmastercard.sexmod.util.Point2I;
import com.trolmastercard.sexmod.util.WorldUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.vecmath.Vector2f;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.item.EntityItem;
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
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.logging.log4j.Level;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
public class GoblinEntity
extends RandomizedAppearanceGirlEntity
implements IPlayerOwnedGirl {
    public static final GoblinSkinColor DEFAULT_SKIN_COLOR = GoblinSkinColor.DARK_GREEN;
    public static final Vec3i LAIR_SIZE = new Vec3i(11, 6, 11);
    public static final Vec3d THRONE_AREA_OFFSET_YAW_180 = new Vec3d(5.0, 1.0, 9.0);
    public static final Vec3d BREEDING_SPOT_OFFSET_YAW_0 = new Vec3d(3.0, -1.0, 6.0);
    public static final Vec3d THRONE_AREA_OFFSET_YAW_NEG90 = new Vec3d(1.0, 1.0, 5.0);
    public static final Vec3d BREEDING_SPOT_OFFSET_YAW_90 = new Vec3d(-6.0, -1.0, 3.0);
    public static final Vec3d THRONE_AREA_OFFSET_YAW_0 = new Vec3d(5.0, 1.0, 1.0);
    public static final Vec3d BREEDING_SPOT_OFFSET_YAW_180 = new Vec3d(-3.0, -1.0, -6.0);
    public static final Vec3d THRONE_AREA_OFFSET_YAW_90 = new Vec3d(9.0, 1.0, 5.0);
    public static final Vec3d PLAYER_PRESENT_OFFSET = new Vec3d(0.0, -1.0, -4.0);
    public static final Vec3d GUARD_PRESENT_OFFSET_FIRST = new Vec3d(1.0, -1.0, -3.0);
    public static final Vec3d GUARD_PRESENT_OFFSET_SECOND = new Vec3d(-1.0, -1.0, -3.0);
    public static final Vec3d BREEDING_SPOT_OFFSET_YAW_NEG90 = new Vec3d(6.0, -1.0, -3.0);
    public static final int THROW_RELEASE_TICKS = 39;
    public static final int THROW_LAUNCH_TICKS = 15;
    public static final int PREGNANCY_DURATION_TICKS = 8400;
    static final int PICKUP_DURATION_TICKS = 45;
    static final int ROB_INTERVAL_TICKS = 32000;
    static final int BREEDING_INTRO_DELAY_TICKS = 26;
    static final int THRONE_RETURN_DELAY_TICKS = 205;
    static final int WANDER_MAX_IDLE_TICKS = 100;
    static final int PREGNANT_MSG_COOLDOWN_TICKS = 1200;
    static final int THROWN_GROUND_DURATION_TICKS = 30;
    static final int STAND_UP_DURATION_TICKS = 37;
    static final float WANDER_MOVE_THRESHOLD = 2.0f;
    static final int WANDER_RANGE_BLOCKS = 5;
    static final int GUARD_PRESENT_DELAY_TICKS = 100;
    static final int FLEE_DISTANCE_BLOCKS = 20;
    static final float FLEE_SPEED = 0.825f;
    static final Vector2f HITBOX_SIZE = new Vector2f(0.5f, 0.99f);
    static final HashSet<Item> GOLDEN_ITEMS = new HashSet<Item>(Arrays.asList(Items.GOLDEN_HOE, Items.GOLDEN_HORSE_ARMOR, Items.GOLD_INGOT, Items.GOLDEN_APPLE, Items.GOLDEN_AXE, Items.GOLDEN_SHOVEL, Items.GOLDEN_PICKAXE, Items.GOLDEN_SWORD, Items.GOLDEN_CARROT, Items.GOLDEN_HELMET, Items.GOLDEN_BOOTS, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLD_INGOT, Items.GOLD_NUGGET, Item.getItemFromBlock(Blocks.GOLD_BLOCK), Item.getItemFromBlock(Blocks.GOLD_ORE)));
    public static final DataParameter<String> OWNER_UUID = EntityDataManager.createKey(GoblinEntity.class, DataSerializers.STRING).getSerializer().createKey(122);
    public static final DataParameter<String> QUEEN_UUID = EntityDataManager.createKey(GoblinEntity.class, DataSerializers.STRING).getSerializer().createKey(123);
    public static final DataParameter<ItemStack> STOLEN_ITEM = EntityDataManager.createKey(GoblinEntity.class, DataSerializers.ITEM_STACK).getSerializer().createKey(124);
    public static final DataParameter<Boolean> TAMED = EntityDataManager.createKey(GoblinEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(125);
    public static final DataParameter<Boolean> PREGNANT = EntityDataManager.createKey(GoblinEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(126);
    public boolean isQueen = false;
    public float throneRotation = 0.0f;
    public long impregnationTick = -1L;
    public Vec3d thronePosition = Vec3d.ZERO;
    List<UUID> guardUUIDs = new ArrayList<UUID>();
    int robTicks = 31520;
    int pickupTicks = -1;
    public int throwTicks = -1;
    boolean despawnCheckDone = false;
    BlockPos wanderTarget = null;
    int wanderIdleTicks = 0;
    int standUpTicks = 0;
    int ticksOnGround = 0;
    int throneReturnTicks = -1;
    int breedingIntroTicks = 0;
    long lastPregnantMsgTime = 0L;
    List<GoblinEntity> guards = new ArrayList<GoblinEntity>();
    int paizuriDelayTicks = -1;
    int nelsonDelayTicks = -1;
    SexAction lastAction = null;
    public float vanishProgress = 1.0f;
    int throneEndTimer = -1;
    boolean breedingSlowLeftVariant = true;
    boolean nelsonSlowAltVariant = true;
    boolean nelsonFastAltVariant = false;
    String paizuriAnimSuffix = "";
    boolean breedingFastAltVariant = false;

    public GoblinEntity(World world) {
        super(world);
        this.setSize(GoblinEntity.HITBOX_SIZE.x, GoblinEntity.HITBOX_SIZE.y);
    }

    public GoblinEntity(World world, @Nonnull String string, int n) {
        this(world);
        this.syncedData.set(QUEEN_UUID, string);
        this.syncedData.set(MODEL_SEED, this.buildModelStringWithSkinColor(new StringBuilder(), n));
    }

    public GoblinEntity(World world, boolean bl, float f, Vec3d vec3d) {
        this(world);
        if (!bl) {
            return;
        }
        this.syncedData.set(MODEL_SEED, this.buildQueenModelString(new StringBuilder()));
        this.throneRotation = f;
        this.thronePosition = vec3d;
        this.isQueen = true;
        this.setTargetPosition(vec3d);
        this.setSyncedYaw(f);
        this.setCurrentAction(SexAction.SIT);
        this.setShouldBeAtTargetPos(true);
        this.setPosition(vec3d.x, vec3d.y, vec3d.z);
    }

    @Override
    public void resetAiTasks() {
        super.resetAiTasks();
        this.setOwnerUuid(null);
        this.noClip = false;
        this.setNoGravity(false);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        GoblinEyeColor goblinEyeColor = GoblinEyeColor.values()[this.getRNG().nextInt(GoblinEyeColor.values().length)];
        this.syncedData.register(EYE_COLOR, new BlockPos(goblinEyeColor.getColor()));
        this.syncedData.register(BODY_COLOR, DEFAULT_SKIN_COLOR.name());
        this.syncedData.register(OWNER_UUID, "");
        this.syncedData.register(QUEEN_UUID, "");
        this.syncedData.register(STOLEN_ITEM, ItemStack.EMPTY);
        this.syncedData.register(TAMED, false);
        this.syncedData.register(PREGNANT, false);
    }

    @Override
    protected void onAppearanceChanged() {
        GoblinNpcRenderer.clearBoneColorCache();
    }

    @Override
    public void setDead() {
         super.setDead();
         this.setOwnerUuid(null);
         if (this.world.isRemote) {
             return;
         }

        ItemStack itemStack = this.syncedData.get(STOLEN_ITEM);
         if (itemStack == ItemStack.EMPTY) {
             return;
         }

        EntityItem entityItem = new EntityItem(this.world, this.posX, this.posY, this.posZ, itemStack);
        this.world.spawnEntity(entityItem);
    }

    @Override
    public void onActionMenuClick(String string, UUID uUID) {
         if ("take ur stuff back".equals(string)) {
             this.setCurrentAction(SexAction.START_THROWING);
         }

         if ("use her".equals(string)) {
             this.beginPaizuriScene(uUID);
         }

    }

    public void beginPaizuriScene(UUID uUID) {
        this.paizuriDelayTicks = 0;
        ScreenWipeTransitionOverlay.start();
        AnimationInputLock.setInputEnabled(false);
        this.setPartnerUuid(uUID);
    }

    public void beginNelsonScene(UUID uUID) {
        this.nelsonDelayTicks = 0;
        ScreenWipeTransitionOverlay.start();
        AnimationInputLock.setInputEnabled(false);
        this.setPartnerUuid(uUID);
    }

    @Override
    public String getCharacterName() {
        return "Goblin";
    }

    @Override
    public float getEyeHeight() {
        return 0.75f;
    }

    @Override
    public float getNameplateOffset() {
        return 0.1f;
    }

    @Override
    public void setOwnerUuid(UUID uUID) {
         if (uUID == null) {
             this.syncedData.set(OWNER_UUID, "");
             return;
         }

        this.syncedData.set(OWNER_UUID, uUID.toString());
    }

    @Override
    @Nullable
    public UUID getOwnerUuid() {
        String string = this.syncedData.get(OWNER_UUID);
         if ("".equals(string)) {
             return null;
         }

        try {
            return UUID.fromString(this.syncedData.get(OWNER_UUID));
        }
        catch (Exception exception) {
            exception.printStackTrace();
            return null;
        }
    }

    @Override
    public int getPickupTicks() {
        return this.pickupTicks;
    }

    @Override
    public void setPickupTicks(int n) {
        this.pickupTicks = n;
    }

    protected String buildQueenModelString(StringBuilder stringBuilder) {
        GoblinEntity.appendRandomIntInclusive(stringBuilder, 3);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, 2);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, 2);
        GoblinEntity.appendPaddedInt(stringBuilder, 7);
        GoblinEntity.appendPaddedInt(stringBuilder, 7);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, 5);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, GoblinHairColor.values().length - 1);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, GoblinSkinColor.values().length - 1);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, GoblinEyeColor.values().length - 1);
        GoblinEntity.appendPaddedInt(stringBuilder, 1);
        return stringBuilder.toString();
    }

    @Override
    protected String generateModelSeed(StringBuilder stringBuilder) {
        GoblinEntity.appendRandomIntInclusive(stringBuilder, 3);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, 2);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, 2);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, 8);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, 8);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, 5);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, GoblinHairColor.values().length - 1);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, GoblinSkinColor.values().length - 1);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, GoblinEyeColor.values().length - 1);
        GoblinEntity.appendPaddedInt(stringBuilder, 0);
        return stringBuilder.toString();
    }

    @Override
    public ArrayList<Integer> getAppearanceOptionCounts() {
        return new ArrayList<Integer>(){
            {
                this.add(4);
                this.add(3);
                this.add(3);
                this.add(16);
                this.add(16);
                this.add(6);
                this.add(GoblinHairColor.values().length);
                this.add(GoblinSkinColor.values().length);
                this.add(GoblinEyeColor.values().length);
            }
        };
    }

    @Override
    public List<Integer> getExtraAppearanceOptionCounts() {
        return Collections.singletonList(2);
    }

    @Override
    public Point2I getCustomizationIconUV(int slotIndex) {
        switch (slotIndex) {
            case 0: {
                return new Point2I(40, 130);
            }
            case 1: {
                return new Point2I(60, 130);
            }
            case 2: {
                return new Point2I(80, 130);
            }
            case 3: {
                return new Point2I(100, 130);
            }
            case 4: {
                return new Point2I(120, 130);
            }
            case 5: {
                return new Point2I(140, 130);
            }
            case 6: {
                return new Point2I(160, 130);
            }
            case 7: {
                return new Point2I(180, 130);
            }
            case 8: {
                return new Point2I(200, 0);
            }
            case 9: {
                return new Point2I(200, 130);
            }
            default: {
                return Point2I.ORIGIN;
            }
        }
    }

    @Override
    public void applyAppearanceIndices(List<Integer> list) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int n : list) {
            GoblinEntity.appendPaddedInt(stringBuilder, n);
        }
         GoblinEntity.appendPaddedInt(stringBuilder, Integer.parseInt(GoblinEntity.getModelSeedParts(this)[9]));
         this.syncedData.set(MODEL_SEED, stringBuilder.toString());
         if (Main.proxy instanceof ClientProxy) {
             GoblinNpcRenderer.clearBoneColorCache();
         }

    }

    void applyAppearanceCustomization() {
         if (this.customModelEntries == null) {
             return;
         }

        StringBuilder stringBuilder = new StringBuilder();
        for (Map.Entry<CustomModelBone, Map.Entry<List<String>, Integer>> entry : this.customModelEntries) {
            int n = entry.getValue().getValue();
            GoblinEntity.appendPaddedInt(stringBuilder, n);
        }
        GoblinEntity.appendPaddedInt(stringBuilder, Integer.parseInt(GoblinEntity.getModelSeedParts(this)[9]));
        this.syncedData.set(MODEL_SEED, stringBuilder.toString());
        GoblinNpcRenderer.clearBoneColorCache();
    }

    protected String buildModelStringWithSkinColor(StringBuilder stringBuilder, int n) {
        GoblinEntity.appendRandomIntInclusive(stringBuilder, 3);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, 2);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, 2);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, 7);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, 7);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, 5);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, GoblinHairColor.values().length - 1);
        GoblinEntity.appendPaddedInt(stringBuilder, n);
        GoblinEntity.appendRandomIntInclusive(stringBuilder, GoblinEyeColor.values().length - 1);
        GoblinEntity.appendPaddedInt(stringBuilder, 0);
        return stringBuilder.toString();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
         super.writeEntityToNBT(nBTTagCompound);
         nBTTagCompound.setString("bodyColor", this.syncedData.get(BODY_COLOR));
         nBTTagCompound.setInteger("eyeColorX", this.syncedData.get(EYE_COLOR).getX());
         nBTTagCompound.setInteger("eyeColorY", this.syncedData.get(EYE_COLOR).getY());
         nBTTagCompound.setInteger("eyeColorZ", this.syncedData.get(EYE_COLOR).getZ());
         nBTTagCompound.setString("model", this.syncedData.get(MODEL_SEED));
         nBTTagCompound.setString("girlID", this.syncedData.get(GIRL_ID));
         nBTTagCompound.setString("queen", this.syncedData.get(QUEEN_UUID));
         nBTTagCompound.setBoolean("isQueen", this.isQueen);
         nBTTagCompound.setBoolean("isTamed", this.syncedData.get(TAMED));
         nBTTagCompound.setInteger("robTicks", this.robTicks);
         if (!this.isQueen) {
             return;
         }

        nBTTagCompound.setBoolean("preggo", this.syncedData.get(PREGNANT));
        nBTTagCompound.setFloat("throneRot", this.throneRotation);
        nBTTagCompound.setDouble("thronePosX", this.thronePosition.x);
        nBTTagCompound.setDouble("thronePosY", this.thronePosition.y);
        nBTTagCompound.setDouble("thronePosZ", this.thronePosition.z);
        nBTTagCompound.setLong("impregnationTick", this.impregnationTick);
         for (int i = 0; i < this.guardUUIDs.size(); ++i) {
             nBTTagCompound.setString("guard" + i, this.guardUUIDs.get(i).toString());
         }

    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
        super.readEntityFromNBT(nBTTagCompound);
        this.isQueen = nBTTagCompound.getBoolean("isQueen");
        this.syncedData.set(MODEL_SEED, nBTTagCompound.getString("model"));
        this.syncedData.set(BODY_COLOR, nBTTagCompound.getString("bodyColor"));
        String[] stringArray = GoblinEntity.getModelSeedParts(this);
        if (Integer.parseInt(stringArray[3]) > 7 || Integer.parseInt(stringArray[4]) > 7) {
            // Old seeds stored skin-colour values > 7; rebuild the seed in the new format.
            this.syncedData.set(MODEL_SEED, this.buildModelStringWithSkinColor(new StringBuilder(), this.getSkinColorIndex()));
            Main.LOGGER.log(Level.INFO, "updated an old Goblin");
        }
         this.syncedData.set(EYE_COLOR, new BlockPos(nBTTagCompound.getInteger("eyeColorX"), nBTTagCompound.getInteger("eyeColorY"), nBTTagCompound.getInteger("eyeColorZ")));
         this.syncedData.set(GIRL_ID, nBTTagCompound.getString("girlID"));
         this.syncedData.set(QUEEN_UUID, nBTTagCompound.getString("queen"));
         this.syncedData.set(TAMED, nBTTagCompound.getBoolean("isTamed"));
         this.robTicks = nBTTagCompound.getInteger("robTicks");
         if (!this.isQueen) {
             return;
         }

        this.throneRotation = nBTTagCompound.getFloat("throneRot");
        this.thronePosition = new Vec3d(nBTTagCompound.getDouble("thronePosX"), nBTTagCompound.getDouble("thronePosY"), nBTTagCompound.getDouble("thronePosZ"));
        int n = 0;
         while (!"".equals(nBTTagCompound.getString("guard" + n))) {
             this.guardUUIDs.add(UUID.fromString(nBTTagCompound.getString("guard" + n)));
             ++n;
         }

        this.syncedData.set(PREGNANT, nBTTagCompound.getBoolean("preggo"));
        this.impregnationTick = nBTTagCompound.getLong("impregnationTick");
    }

    @Override
    protected boolean processInteract(EntityPlayer entityPlayer, EnumHand enumHand) {
        if (this.world.isRemote) {
            return true;
        }
        if (this.isQueen) {
            return true;
        }
        if (this.getCurrentAction() == SexAction.RUN) {
            if ((double)this.getDistance(entityPlayer) > 3.5) {
                entityPlayer.sendStatusMessage(new TextComponentString("get a bit closer..."), true);
            } else {
                this.setTargetPosition(entityPlayer.getPositionVector());
                this.setSyncedYaw(entityPlayer.rotationYaw);
                this.setCurrentAction(SexAction.CATCH);
                this.syncedData.set(QUEUED_ACTION, "bj");
                this.setOwnerUuid(entityPlayer.getPersistentID());
                this.setPartnerUuid(entityPlayer.getPersistentID());
                this.getNavigator().clearPath();
                this.motionX = 0.0;
                this.motionY = 0.0;
                this.motionZ = 0.0;
            }
            return true;
        }
        if (GoblinEntity.isPlayerCarryingGirl(entityPlayer.getPersistentID())) {
            entityPlayer.sendStatusMessage(new TextComponentString("you are already carrying a Goblin"), true);
            return true;
        }
        this.setOwnerUuid(entityPlayer.getPersistentID());
        this.setCurrentAction(SexAction.PICK_UP);
        this.pickupTicks = PICKUP_DURATION_TICKS;
        this.setShouldBeAtTargetPos(false);
        this.syncedData.set(TAMED, true);
        this.getNavigator().clearPath();
        return true;
    }

    public static boolean isPlayerCarryingGirl(UUID uUID) {
         if (uUID == null) {
             return false;
         }

        try {
            for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
                 if (!(girlEntity instanceof IPlayerOwnedGirl)) {
                     continue;
                 }

                 if (girlEntity.world.isRemote) {
                     continue;
                 }

                 if (girlEntity.isDead) {
                     continue;
                 }

                UUID uUID2 = ((IPlayerOwnedGirl)((Object)girlEntity)).getOwnerUuid();
                if (!uUID.equals(uUID2)) continue;
                return true;
            }
        }
        catch (ConcurrentModificationException concurrentModificationException) {
            // BUG (suspected): CME swallowed by ZKM; GirlEntity.getAllGirls() is a shared live list, so the scan can silently abort mid-iteration.
        }
        return false;
    }

    @Override
    protected void initEntityAI() {
        this.watchClosestAI = new ToggleableWatchClosestAI(this, EntityPlayer.class, 2.0f, 1.0f);
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(3, new OpenDoorAI(this));
        this.tasks.addTask(5, this.watchClosestAI);
    }

    @Override
    public void updateAITasks() {
        super.updateAITasks();
        this.despawnUnclaimedGuard();
        GoblinEntity.updatePickupProgress(this);
        this.sitOnThrone();
        this.robNearestPlayerOfGold();
        this.fleeFromNearestPlayer();
        this.checkThroneAreaForPlayer();
        this.startThroneBreeding();
        this.returnPlayerToThrone();
        this.presentGuardsToPlayer();
        this.dismissUnchosenGuards();
        this.updatePregnancyExpiry();
        this.updateThrownOnGround();
        this.updateStandUp();
        this.updateWandering();
    }

    @Override
    public boolean canBeCollidedWith() {
        SexAction sexAction = this.getCurrentAction();
         if (sexAction == SexAction.THROWN) {
             return false;
         }

         if (sexAction == SexAction.RUN) {
             return super.canBeCollidedWith();
         }

         if (sexAction == SexAction.AWAIT_PICK_UP) {
             return super.canBeCollidedWith();
         }

         if (this.getOwnerUuid() != null) {
             return false;
         }

         if (sexAction != SexAction.NULL) {
             return false;
         }

        return super.canBeCollidedWith();
    }

    void facePlayer(EntityPlayer entityPlayer) {
        PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(entityPlayer.getPersistentID());
        Vec3d vec3d = new Vec3d(entityPlayer.posX, entityPlayer.posY + (double)(playerGirlEntity == null ? entityPlayer.eyeHeight : playerGirlEntity.getEyeHeight()), entityPlayer.posZ);
        Vec3d vec3d2 = new Vec3d(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
        double d = vec3d2.distanceTo(vec3d);
        double d2 = vec3d.y - vec3d2.y;
        // BUG (suspected): uses sin() where asin() is expected for a pitch angle, and divides by d==0 (NaN) if the two eye positions coincide.
        this.rotationPitch = (float)(-(Math.sin(d2 / d) * 57.29577951308232));
    }

    void updateWandering() {
        if (!this.syncedData.get(TAMED).booleanValue()) {
            return;
        }
        if (this.getPartnerUuid() != null) {
            return;
        }
        if (this.getCurrentAction() != SexAction.NULL) {
            return;
        }
        EntityPlayer entityPlayer = this.world.getClosestPlayerToEntity(this, 15.0);
        if (entityPlayer != null && entityPlayer.getDistance(this) < 2.0f) {
            this.facePlayer(entityPlayer);
            this.getNavigator().clearPath();
            return;
        }
        if (this.wanderTarget == null
                || this.getDistance(this.wanderTarget.getX(), this.wanderTarget.getY(), this.wanderTarget.getZ()) > this.getMaxWanderDistance()
                || this.wanderIdleTicks > WANDER_MAX_IDLE_TICKS) {
            int i = this.getRNG().nextBoolean() ? 1 : -1;
            int i5 = i * this.getRNG().nextInt(WANDER_RANGE_BLOCKS);
            int n = this.getRNG().nextBoolean() ? 1 : -1;
            int i6 = n * this.getRNG().nextInt(WANDER_RANGE_BLOCKS);
            int i7 = WorldUtil.findGroundHeight(this.world, this.getPosition().getX() + i5, this.getPosition().getZ() + i6);
            this.wanderTarget = new BlockPos(this.getPosition().getX() + i5, i7, this.getPosition().getZ() + i6);
            this.wanderIdleTicks = 0;
        }
        if (Math.sqrt(this.wanderTarget.distanceSq(this.getPosition())) > WANDER_MOVE_THRESHOLD) {
            this.getNavigator().tryMoveToXYZ(this.wanderTarget.getX(), this.wanderTarget.getY(), this.wanderTarget.getZ(), 0.3f);
            this.updatePathMotion();
            return;
        }
        ++this.wanderIdleTicks;
    }

    double getMaxWanderDistance() {
        return Math.sqrt(800.0);
    }

    void updateStandUp() {
         if (this.getCurrentAction() != SexAction.STAND_UP) {
             return;
         }

         if (++this.standUpTicks < STAND_UP_DURATION_TICKS) {
             return;
         }

        this.standUpTicks = 0;
        this.setCurrentAction(SexAction.NULL);
    }

    @Override
    public void setTicksOnGround(int n) {
        this.ticksOnGround = n;
    }

    @Override
    public int getTicksOnGround() {
        return this.ticksOnGround;
    }

    void updateThrownOnGround() {
         if (this.getCurrentAction() != SexAction.THROWN) {
             return;
         }

         if (!this.onGround) {
             return;
         }

        int n = this.getTicksOnGround() + 1;
         this.setTicksOnGround(n);
         if (n < THROWN_GROUND_DURATION_TICKS) {
             return;
         }

        this.setTicksOnGround(0);
        this.setCurrentAction(SexAction.STAND_UP);
    }

    void updatePregnancyExpiry() {
         if (!this.isQueen) {
             return;
         }

         if (!this.syncedData.get(PREGNANT).booleanValue()) {
             return;
         }

         if (this.impregnationTick + (long)PREGNANCY_DURATION_TICKS < this.world.getTotalWorldTime()) {
             this.syncedData.set(PREGNANT, false);
         }

    }

    void dismissUnchosenGuards() {
         if (!this.isQueen) {
             return;
         }

         if (this.guards.isEmpty()) {
             return;
         }

        boolean bl = false;
        for (GoblinEntity goblinEntity : this.guards) {
            if (!goblinEntity.getDataManager().get(TAMED).booleanValue()) continue;
            bl = true;
        }
         if (!bl) {
             return;
         }

        this.sayChatMessage("Farewell my knight. You are welcome once I am breedable again.");
        for (GoblinEntity goblinEntity : this.guards) {
             if (goblinEntity.getDataManager().get(TAMED).booleanValue()) continue;
             goblinEntity.setCurrentAction(SexAction.VANISH);

        }
        this.guards.clear();
        this.setPartnerUuid(null);
    }

    void presentGuardsToPlayer() {
         if (!this.isQueen) {
             return;
         }

         if (this.throneEndTimer == -1) {
             return;
         }

         if (++this.throneEndTimer < GUARD_PRESENT_DELAY_TICKS) {
             return;
         }

        this.throneEndTimer = -1;
        UUID uUID = this.getPartnerUuid();
         if (uUID == null) {
             this.endInteraction();
             return;
         }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             this.endInteraction();
             return;
         }

        this.setPartnerUuid(null);
        for (GoblinEntity goblinEntity : this.guards) {
            goblinEntity.setPartnerUuid(null);
        }
        List<GoblinEntity> list = this.getGuards();
        float f = this.throneRotation + 180.0f;
        Vec3d vec3d = this.thronePosition.add(GoblinEntity.rotateAroundY(GUARD_PRESENT_OFFSET_FIRST, f));
        Vec3d vec3d2 = this.thronePosition.add(GoblinEntity.rotateAroundY(GUARD_PRESENT_OFFSET_SECOND, f));
        Vec3d vec3d3 = this.thronePosition.add(GoblinEntity.rotateAroundY(PLAYER_PRESENT_OFFSET, f));
        GoblinEntity goblinEntity = list.get(0);
        GoblinEntity goblinEntity2 = list.get(1);
        goblinEntity.setTargetPosition(vec3d);
        goblinEntity2.setTargetPosition(vec3d2);
        goblinEntity.setSyncedYaw(0.0f);
        goblinEntity2.setSyncedYaw(0.0f);
        goblinEntity.setShouldBeAtTargetPos(true);
        goblinEntity2.setShouldBeAtTargetPos(true);
        goblinEntity.setCurrentAction(SexAction.AWAIT_PICK_UP);
        goblinEntity2.setCurrentAction(SexAction.AWAIT_PICK_UP);
        goblinEntity.setNoGravity(false);
        goblinEntity2.setNoGravity(false);
        entityPlayer.setNoGravity(false);
        goblinEntity.noClip = false;
        goblinEntity2.noClip = false;
        entityPlayer.noClip = false;
        entityPlayer.rotationYaw = f;
        entityPlayer.rotationPitch = 30.0f;
        entityPlayer.setPositionAndUpdate(vec3d3.x, vec3d3.y, vec3d3.z);
        ModNetwork.network.sendTo(new SetPlayerMovementPacket(true), (EntityPlayerMP)entityPlayer);
        this.sayChatMessage("Thanks to you, my clan is soon going to get a few new members! In return I will bear of one of my guards to serve as your personal Onahole. Choose wisely~");
    }

    void returnPlayerToThrone() {
         if (!this.isQueen) {
             return;
         }

         if (this.throneReturnTicks == -1) {
             return;
         }

         if (++this.throneReturnTicks < THRONE_RETURN_DELAY_TICKS) {
             return;
         }

        this.throneReturnTicks = -1;
        UUID uUID = this.getPartnerUuid();
         if (uUID == null) {
             return;
         }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             return;
         }

        Vec3d vec3d = GoblinEntity.rotateAroundY(new Vec3d(0.0, 0.15625 - (double)entityPlayer.getEyeHeight(), -0.8859375), this.throneRotation - 180.0f);
        vec3d = vec3d.add(this.getTargetPosition());
        entityPlayer.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
    }

    public static Vec3d rotateAroundY(Vec3d vec3d, float f) {
        return GoblinEntity.rotateVector(vec3d, 0.0f, f);
    }

    public static Vec3d rotateVector(Vec3d vec3d, float f, float f2) {
        Vec3d vec3d2 = new Vec3d(vec3d.x, vec3d.y * Math.cos((double)f * (Math.PI / 180)) - vec3d.z * Math.sin((double)f * (Math.PI / 180)), vec3d.y * Math.sin((double)f * (Math.PI / 180)) + vec3d.z * Math.cos((double)f * (Math.PI / 180)));
        Vec3d vec3d3 = new Vec3d(-Math.sin((double)(f2 + 90.0f) * (Math.PI / 180)) * vec3d2.x - Math.sin((double)f2 * (Math.PI / 180)) * vec3d2.z, vec3d2.y, Math.cos((double)(f2 + 90.0f) * (Math.PI / 180)) * vec3d2.x + Math.cos((double)f2 * (Math.PI / 180)) * vec3d2.z);
        return vec3d3;
    }

    void startThroneBreeding() {
        GoblinEntity goblinEntity;
        Vec3d vec3d;
         if (!this.isQueen) {
             return;
         }

         if (this.getCurrentAction() != SexAction.JUMP_0) {
             return;
         }

         if (++this.breedingIntroTicks < BREEDING_INTRO_DELAY_TICKS) {
             return;
         }

        this.breedingIntroTicks = 0;
        switch ((int)this.throneRotation) {
            case 90: {
                vec3d = this.thronePosition.add(BREEDING_SPOT_OFFSET_YAW_90);
                break;
            }
            case 180: {
                vec3d = this.thronePosition.add(BREEDING_SPOT_OFFSET_YAW_180);
                break;
            }
            case -90: {
                vec3d = this.thronePosition.add(BREEDING_SPOT_OFFSET_YAW_NEG90);
                break;
            }
            default: {
                vec3d = this.thronePosition.add(BREEDING_SPOT_OFFSET_YAW_0);
            }
        }
        UUID uUID = this.getPartnerUuid();
         if (uUID == null) {
             return;
         }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             return;
         }

        this.setTargetPosition(vec3d);
        this.setSyncedYaw(this.throneRotation);
        this.setCurrentAction(SexAction.BREEDING_INTRO_0);
        this.noClip = true;
        this.setNoGravity(true);
        Vec3d vec3d2 = GoblinEntity.rotateAroundY(new Vec3d(0.0, 0.44375 - (double)entityPlayer.eyeHeight, -0.7875), this.throneRotation - 180.0f);
        entityPlayer.noClip = true;
        entityPlayer.setNoGravity(true);
        entityPlayer.setPositionAndUpdate(vec3d2.x + vec3d.x, vec3d2.y + vec3d.y, vec3d2.z + vec3d.z);
        List<GoblinEntity> list = this.getGuards();
        if (list.size() >= 1) {
            goblinEntity = list.get(0);
            goblinEntity.setTargetPosition(vec3d);
            goblinEntity.setSyncedYaw(this.throneRotation);
            goblinEntity.setCurrentAction(SexAction.BREEDING_INTRO_1);
            goblinEntity.noClip = true;
            goblinEntity.setNoGravity(true);
        }
        if (list.size() >= 2) {
            goblinEntity = list.get(1);
            goblinEntity.setTargetPosition(vec3d);
            goblinEntity.setSyncedYaw(this.throneRotation);
            goblinEntity.setCurrentAction(SexAction.BREEDING_INTRO_2);
            goblinEntity.noClip = true;
            goblinEntity.setNoGravity(true);
        }
        this.throneReturnTicks = 0;
    }

    AxisAlignedBB createAABB(Vec3d vec3d, Vec3d vec3d2) {
        return new AxisAlignedBB(vec3d.x, vec3d.y, vec3d.z, vec3d2.x, vec3d2.y, vec3d2.z);
    }

    void checkThroneAreaForPlayer() {
        if (!this.isQueen) {
            return;
        }
        if (this.getPartnerUuid() != null) {
            return;
        }
        Vec3d vec3d = null;
        switch ((int)this.throneRotation) {
            case 0: {
                vec3d = THRONE_AREA_OFFSET_YAW_0;
                break;
            }
            case 90: {
                vec3d = THRONE_AREA_OFFSET_YAW_90;
                break;
            }
            case 180: {
                vec3d = THRONE_AREA_OFFSET_YAW_180;
                break;
            }
            case -90: {
                vec3d = THRONE_AREA_OFFSET_YAW_NEG90;
            }
        }
        if (vec3d == null) {
            return;
        }
        Vec3d vec3d2 = this.thronePosition.subtract(0.5, 0.0, 0.5).subtract(vec3d);
        AxisAlignedBB axisAlignedBB = this.createAABB(vec3d2, vec3d2.add(LAIR_SIZE.getX(), LAIR_SIZE.getY(), LAIR_SIZE.getZ()));
        List<EntityPlayer> list = this.world.getEntitiesWithinAABB(EntityPlayer.class, axisAlignedBB);
        if (list.isEmpty()) {
            return;
        }
        EntityPlayer entityPlayer = list.get(0);
        if (!entityPlayer.onGround) {
            return;
        }
        if (this.syncedData.get(PREGNANT).booleanValue()) {
            if (this.lastPregnantMsgTime + (long)PREGNANT_MSG_COOLDOWN_TICKS < this.world.getTotalWorldTime()) {
                entityPlayer.sendStatusMessage(new TextComponentString("The Queen is still pregnant - so no breeding for you uwu"), true);
                this.lastPregnantMsgTime = this.world.getTotalWorldTime();
            }
            return;
        }
        UUID uUID = entityPlayer.getPersistentID();
        Vec3d vec3d3 = entityPlayer.getPositionVector();
        float f = entityPlayer.rotationYaw + 180.0f;
        ModNetwork.network.sendTo(new SetPlayerMovementPacket(false), (EntityPlayerMP)entityPlayer);
        this.setPartnerUuid(uUID);
        this.setCurrentAction(SexAction.JUMP_0);
        this.setTargetPosition(vec3d3);
        this.setSyncedYaw(f);
        this.setShouldBeAtTargetPos(true);
        List<GoblinEntity> list2 = this.getGuards();
        if (list2.size() > 0) {
            GoblinEntity goblinEntity = list2.get(0);
            goblinEntity.setPartnerUuid(uUID);
            goblinEntity.setCurrentAction(SexAction.JUMP_1);
            goblinEntity.setTargetPosition(vec3d3);
            goblinEntity.setSyncedYaw(f);
            goblinEntity.setShouldBeAtTargetPos(true);
            if (list2.size() > 1) {
                GoblinEntity goblinEntity2 = list2.get(1);
                goblinEntity2.setPartnerUuid(uUID);
                goblinEntity2.setCurrentAction(SexAction.JUMP_2);
                goblinEntity2.setTargetPosition(vec3d3);
                goblinEntity2.setSyncedYaw(f);
                goblinEntity2.setShouldBeAtTargetPos(true);
            }
        }
    }

    List<GoblinEntity> getGuards() {
        GoblinEntity goblinEntity2;
         if (this.guards.size() > 1) {
             return this.guards;
         }

        for (GoblinEntity goblinEntity : this.guards) {
            this.world.removeEntity(goblinEntity);
        }
        this.guards.clear();
        GoblinEntity goblinEntity3 = new GoblinEntity(this.world, this.getGirlUuid().toString(), this.getSkinColorIndex());
        goblinEntity3.setPosition(this.posX, this.posY, this.posZ);
        this.world.spawnEntity(goblinEntity3);
        this.guards.add(goblinEntity3);
        goblinEntity2 = new GoblinEntity(this.world, this.getGirlUuid().toString(), this.getSkinColorIndex());
        goblinEntity2.setPosition(this.posX, this.posY, this.posZ);
        this.world.spawnEntity(goblinEntity2);
        this.guards.add(goblinEntity2);
        return this.guards;
    }

    void despawnUnclaimedGuard() {
        if (this.despawnCheckDone) {
            return;
        }
        this.noClip = false;
        this.setNoGravity(false);
        if (!this.isQueen && !this.syncedData.get(TAMED).booleanValue()
                && !this.syncedData.get(QUEEN_UUID).equals("")
                && this.getCurrentAction() == SexAction.NULL) {
            this.world.removeEntity(this);
        }
        this.despawnCheckDone = true;
    }

    void updateThrowWindup() {
        GoblinEntity goblinEntity = this;
        int n = goblinEntity.getThrowTicks();
         if (n == -1) {
             return;
         }

        goblinEntity.setThrowTicks(++n);
        if (n == 15) {
            Vec3d vec3d = GoblinEntity.getThrowStartPosition(this);
            float f = GoblinEntity.getOwnerPitch(this);
            float f2 = GoblinEntity.getOwnerYawHead(this);
            this.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
            Vec3d vec3d2 = GoblinEntity.rotateVector(new Vec3d(0.0, 0.0, 1.5), f, f2);
             this.motionX = vec3d2.x;
             this.motionY = vec3d2.y;
             this.motionZ = vec3d2.z;
             if (!this.world.isRemote) {
                 this.setSyncedYaw(f2);
             }

        }
         this.noClip = false;
         this.setNoGravity(false);
         if (n == 39) {
             this.setThrowTicks(-1);
             this.setCurrentAction(SexAction.THROWN);
             this.setPartnerUuid(null);
             this.setOwnerUuid(null);
         }

    }

    public static Vec3d getThrowStartPosition(GirlEntity girlEntity) {
        IPlayerOwnedGirl iPlayerOwnedGirl = (IPlayerOwnedGirl)((Object)girlEntity);
        UUID uUID = iPlayerOwnedGirl.getOwnerUuid();
         if (uUID == null) {
             return girlEntity.getPositionVector();
         }

        EntityPlayer entityPlayer = girlEntity.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             return girlEntity.getPositionVector();
         }

        return entityPlayer.getPositionVector().add(0.0, entityPlayer.getEyeHeight(), 0.0).add(GoblinEntity.rotateVector(new Vec3d(0.4f, 0.0, 0.0), GoblinEntity.getOwnerPitch(girlEntity), GoblinEntity.getOwnerYawHead(girlEntity)));
    }

    public static float getOwnerYawHead(GirlEntity girlEntity) {
        IPlayerOwnedGirl iPlayerOwnedGirl = (IPlayerOwnedGirl)((Object)girlEntity);
        UUID uUID = iPlayerOwnedGirl.getOwnerUuid();
         if (uUID == null) {
             return 0.0f;
         }

        EntityPlayer entityPlayer = girlEntity.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             return 0.0f;
         }

        return entityPlayer.rotationYawHead;
    }

    public static float getOwnerPitch(GirlEntity girlEntity) {
        IPlayerOwnedGirl iPlayerOwnedGirl = (IPlayerOwnedGirl)((Object)girlEntity);
        UUID uUID = iPlayerOwnedGirl.getOwnerUuid();
         if (uUID == null) {
             return 0.0f;
         }

        EntityPlayer entityPlayer = girlEntity.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             return 0.0f;
         }

        return entityPlayer.rotationPitch;
    }

    void fleeFromNearestPlayer() {
        boolean bl;
         if (!this.onGround) {
             return;
         }

         if (this.getCurrentAction() != SexAction.RUN) {
             return;
         }

        EntityPlayer entityPlayer = this.world.getClosestPlayerToEntity(this, 100.0);
         if (entityPlayer == null) {
             return;
         }

        // BUG (suspected): division by zero (NaN direction weights) if the goblin shares its exact XZ position with the player.
        double d = FLEE_DISTANCE_BLOCKS;
        do {
            if (d <= 0.0) {
                return;
            }
            Vec3d vec3d4 = this.getPositionVector().subtract(entityPlayer.getPositionVector());
            Vec3d vec3d5 = new Vec3d(Math.abs(vec3d4.x), Math.abs(vec3d4.y), Math.abs(vec3d4.z));
            double d2 = vec3d5.x / (vec3d5.x + vec3d5.z);
            double d3 = vec3d5.z / (vec3d5.x + vec3d5.z);
            Vec3d vec3d7 = this.getPositionVector().add(new Vec3d((double)(vec3d4.x > 0.0 ? 1 : -1) * d2 * d, 0.0, (double)(vec3d4.z > 0.0 ? 1 : -1) * d3 * d));
            PathNavigate pathNavigate = this.getNavigator();
            pathNavigate.clearPath();
            bl = pathNavigate.tryMoveToXYZ(vec3d7.x, vec3d7.y, vec3d7.z, FLEE_SPEED);
            d -= 1.0;
        } while (!bl);
    }

    @Override
    protected void jump() {
        if (this.getCurrentAction() == SexAction.RUN && !this.isNextPathStepUp()) {
            return;
        }
        super.jump();
    }

    boolean isNextPathStepUp() {
        Path path = this.getNavigator().getPath();
        if (path == null) {
            return true;
        }
        int n = path.getCurrentPathIndex();
        int i = path.getCurrentPathLength();
        if (i == n || i - 1 == n) {
            return true;
        }
        PathPoint pathPoint = path.getPathPointFromIndex(n);
        PathPoint pathPoint2 = path.getPathPointFromIndex(n + 1);
        return pathPoint2.y - pathPoint.y == 1;
    }

    void robNearestPlayerOfGold() {
         if (!this.isQueen) {
             return;
         }

         if (this.syncedData.get(TAMED).booleanValue()) {
             return;
         }

         if (this.syncedData.get(PREGNANT).booleanValue()) {
             return;
         }

         if (this.getCurrentAction() != SexAction.SIT) {
             return;
         }

         if (++this.robTicks < ROB_INTERVAL_TICKS) {
             return;
         }

        EntityPlayer entityPlayer = this.world.getClosestPlayerToEntity(this, 3000.0);
         if (entityPlayer == null) {
             return;
         }

         if (!entityPlayer.onGround) {
             return;
         }

         if (entityPlayer.isAirBorne) {
             return;
         }

        Integer n = this.findGoldItemSlot(entityPlayer);
         if (n == null) {
             return;
         }

        Vec3d vec3d = entityPlayer.getPositionVector();
        Vec3d vec3d2 = this.getPositionVector();
        Vec3d vec3d3 = vec3d.subtract(vec3d2);
        double d = Math.sqrt(vec3d3.x * vec3d3.x + vec3d3.z * vec3d3.z);
         if (d > 100.0) {
             return;
         }

        ItemStack itemStack = entityPlayer.inventory.getStackInSlot(n).copy();
        GoblinEntity goblinEntity = new GoblinEntity(this.world, this.getGirlUuid().toString(), this.getSkinColorIndex());
        Vec3d vec3d4 = GoblinEntity.rotateAroundY(new Vec3d(0.0, 0.0, -0.2f), entityPlayer.rotationYawHead);
        goblinEntity.setPosition(entityPlayer.posX + vec3d4.x, entityPlayer.posY, entityPlayer.posZ + vec3d4.z);
        goblinEntity.setCurrentAction(SexAction.RUN);
        this.world.spawnEntity(goblinEntity);
        goblinEntity.syncedData.set(STOLEN_ITEM, itemStack);
        entityPlayer.sendMessage(new TextComponentString(String.format("<%s> I got your %s hehe~", goblinEntity.getCharacterName(), itemStack.getDisplayName())));
        entityPlayer.inventory.removeStackFromSlot(n);
        this.robTicks = 0;
    }

    int getSkinColorIndex() {
        return Integer.parseInt(GoblinEntity.getModelSeedParts(this)[7]);
    }

    @Nullable
    Integer findGoldItemSlot(EntityPlayer entityPlayer) {
        NonNullList<ItemStack> nonNullList = entityPlayer.inventory.mainInventory;
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (int i = 0; i < nonNullList.size(); ++i) {
            ItemStack itemStack = nonNullList.get(i);
             if (itemStack == ItemStack.EMPTY) {
                 continue;
             }

             if (!GOLDEN_ITEMS.contains(itemStack.getItem())) continue;
             arrayList.add(i);
             continue;

        }
         if (arrayList.isEmpty()) {
             return null;
         }

        return arrayList.get(this.getRNG().nextInt(arrayList.size()));
    }

    void sitOnThrone() {
         if (!this.isQueen) {
             return;
         }

         if (this.getPartnerUuid() != null) {
             return;
         }

        this.setTargetPosition(this.thronePosition);
        this.setSyncedYaw(this.throneRotation);
        this.setShouldBeAtTargetPos(true);
        this.setNoGravity(true);
        this.setCurrentAction(SexAction.SIT);
    }

    @Override
    public void onUpdate() {
        this.applyAppearanceCustomization();
        GoblinEntity.updateLastAction(this);
        this.updateThrowWindup();
        if (this.getOwnerUuid() != null) {
            this.inPortal = false;
        }
        super.onUpdate();
        this.updateShoulderRide();
        this.vanishUntamedAfterThrow();
        this.updateVanishFade();
        if (this.world.isRemote) {
            this.updatePaizuriDelay();
            this.updateNelsonDelay();
            if (this.getOwnerUuid() != null) {
                this.noClip = true;
            }
        }
    }

    @Override
    public SexAction getLastAction() {
        return this.lastAction;
    }

    @Override
    public void setLastAction(SexAction sexAction) {
        this.lastAction = sexAction;
    }

    @Override
    public void setThrowTicks(int n) {
        this.throwTicks = n;
    }

    @Override
    public int getThrowTicks() {
        return this.throwTicks;
    }

    public static void updateLastAction(GirlEntity girlEntity) {
        SexAction sexAction = girlEntity.getCurrentAction();
        IPlayerOwnedGirl iPlayerOwnedGirl = (IPlayerOwnedGirl)((Object)girlEntity);
        if (iPlayerOwnedGirl.getLastAction() != SexAction.START_THROWING && sexAction == SexAction.START_THROWING) {
            iPlayerOwnedGirl.setThrowTicks(0);
        }
        iPlayerOwnedGirl.setLastAction(sexAction);
    }

    @Override
    public void setFire(int n) {
         if (this.getOwnerUuid() == null) {
             super.setFire(n);
         }

    }

    void updateVanishFade() {
         if (this.getCurrentAction() != SexAction.VANISH) {
             return;
         }

         this.vanishProgress -= 0.05f;
         if (this.vanishProgress > 0.0f) {
             return;
         }

        this.world.removeEntity(this);
    }

    void vanishUntamedAfterThrow() {
        if (this.syncedData.get(TAMED).booleanValue()) {
            return;
        }
        if (this.getCurrentAction() != SexAction.THROWN) {
            return;
        }
        if (!this.onGround && !this.isInWater()) {
            return;
        }
        this.vanishProgress = (float)((double)this.vanishProgress - 0.05);
        if (this.vanishProgress > 0.0f) {
            return;
        }
        if (this.world.isRemote) {
            return;
        }
        this.setCurrentAction(SexAction.NULL);
        this.setPartnerUuid(null);
        this.setOwnerUuid(null);
        this.world.removeEntity(this);
    }

    @SideOnly(value=Side.CLIENT)
    void updatePaizuriDelay() {
         if (this.paizuriDelayTicks == -1) {
             return;
         }

         if (++this.paizuriDelayTicks != 15) {
             return;
         }

        this.paizuriDelayTicks = -1;
        this.setCurrentAction(SexAction.PAIZURI_START);
        Minecraft.getMinecraft().player.closeScreen();
    }

    @SideOnly(value=Side.CLIENT)
    void updateNelsonDelay() {
         if (this.nelsonDelayTicks == -1) {
             return;
         }

         if (++this.nelsonDelayTicks != 15) {
             return;
         }

        this.nelsonDelayTicks = -1;
        this.setCurrentAction(SexAction.NELSON_INTRO);
        Minecraft minecraft = Minecraft.getMinecraft();
        minecraft.player.closeScreen();
        minecraft.gameSettings.thirdPersonView = 2;
    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        SexAction sexAction2 = this.getCurrentAction();
        // Cum actions are terminal; block switching back into their slow/fast variants.
        if (sexAction2 == SexAction.PAIZURI_CUM && (sexAction == SexAction.PAIZURI_SLOW || sexAction == SexAction.PAIZURI_FAST)) {
            return;
        }
        if (sexAction2 == SexAction.NELSON_CUM && (sexAction == SexAction.NELSON_SLOW || sexAction == SexAction.NELSON_FAST)) {
            return;
        }
        if (sexAction2 == SexAction.BREEDING_CUM_0 && (sexAction == SexAction.BREEDING_SLOW_0 || sexAction == SexAction.BREEDING_FAST_0)) {
            return;
        }
        if (sexAction == SexAction.START_THROWING && !this.world.isRemote) {
            this.setPartnerUuid(this.getOwnerUuid());
            this.returnStolenItem();
        }
        if (sexAction == SexAction.PAIZURI_START && !this.world.isRemote) {
            this.setupPaizuriScene();
        }
        if (sexAction == SexAction.NELSON_INTRO && !this.world.isRemote) {
            this.setupNelsonScene();
        }
        if (this.getCurrentAction() == SexAction.PAIZURI_CUM && sexAction == SexAction.NULL && !this.world.isRemote) {
            this.endPaizuriScene();
        }
        if (sexAction == SexAction.BREEDING_CUM_0) {
            this.syncedData.set(PREGNANT, true);
            this.impregnationTick = this.world.getTotalWorldTime();
            this.lastPregnantMsgTime = this.world.getTotalWorldTime();
        }
        if (sexAction == SexAction.BREEDING_CUM_0) {
            this.throneEndTimer = 0;
        }
        if (sexAction == SexAction.NELSON_CUM) {
            this.syncedData.set(PREGNANT, true);
        }
        if (sexAction2 == SexAction.NELSON_CUM && sexAction != SexAction.NELSON_CUM) {
            this.syncedData.set(PREGNANT, false);
        }
        super.setCurrentAction(sexAction);
    }

    void endPaizuriScene() {
        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(this.getPartnerUuid());
         if (entityPlayer != null) {
             ResetGirlPacket.Handler.resetPlayer((EntityPlayerMP)entityPlayer);
         }

         this.setPartnerUuid(null);
         this.setShouldBeAtTargetPos(false);
         this.noClip = false;
         this.setNoGravity(false);
         this.syncedData.set(STOLEN_ITEM, ItemStack.EMPTY);
         if (!this.syncedData.get(TAMED).booleanValue()) {
             this.setPositionAndUpdate(this.homePos.x, this.homePos.y, this.homePos.z);
             this.world.removeEntity(this);
         }

    }

    void setupNelsonScene() {
        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(this.getPartnerUuid());
         if (entityPlayer == null) {
             return;
         }

        this.setOwnerUuid(null);
        this.setTargetPosition(entityPlayer.getPositionVector());
        this.setSyncedYaw(entityPlayer.rotationYaw);
        this.setShouldBeAtTargetPos(true);
        this.noClip = true;
        this.setNoGravity(true);
        entityPlayer.setNoGravity(true);
        entityPlayer.noClip = true;
        this.setPartnerUuid(entityPlayer.getPersistentID());
    }

    void setupPaizuriScene() {
        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(this.getPartnerUuid());
         if (entityPlayer == null) {
             return;
         }

        this.setOwnerUuid(null);
        this.setTargetPosition(entityPlayer.getPositionVector());
        this.setSyncedYaw(entityPlayer.rotationYaw + 180.0f);
        this.setShouldBeAtTargetPos(true);
        this.noClip = true;
        this.setNoGravity(true);
        entityPlayer.setNoGravity(true);
        entityPlayer.noClip = true;
        this.setPartnerUuid(entityPlayer.getPersistentID());
        entityPlayer.setPositionAndUpdate(entityPlayer.posX, entityPlayer.posY - 0.5, entityPlayer.posZ);
        entityPlayer.rotationPitch = 70.0f;
        entityPlayer.prevRotationPitch = 70.0f;
    }

    void returnStolenItem() {
        ItemStack itemStack = this.syncedData.get(STOLEN_ITEM);
         if (itemStack == ItemStack.EMPTY) {
             return;
         }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(this.getPartnerUuid());
         if (entityPlayer == null) {
             return;
         }

        entityPlayer.inventory.addItemStackToInventory(itemStack.copy());
        this.syncedData.set(STOLEN_ITEM, ItemStack.EMPTY);
    }

    public static void updatePickupProgress(GirlEntity girlEntity) {
         if (girlEntity.getCurrentAction() != SexAction.PICK_UP) {
             return;
         }

        IPlayerOwnedGirl iPlayerOwnedGirl = (IPlayerOwnedGirl)((Object)girlEntity);
        UUID uUID = iPlayerOwnedGirl.getOwnerUuid();
         if (uUID == null) {
             iPlayerOwnedGirl.setPickupTicks(-1);
             girlEntity.setCurrentAction(SexAction.NULL);
             iPlayerOwnedGirl.setOwnerUuid(null);
             return;
         }

        EntityPlayer entityPlayer = girlEntity.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             iPlayerOwnedGirl.setPickupTicks(-1);
             girlEntity.setCurrentAction(SexAction.NULL);
             iPlayerOwnedGirl.setOwnerUuid(null);
             return;
         }

         girlEntity.setPosition(entityPlayer.posX, entityPlayer.posY, entityPlayer.posZ);
         if (girlEntity.getPositionVector().distanceTo(entityPlayer.getPositionVector()) > 10.0) {
             iPlayerOwnedGirl.setPickupTicks(-1);
             girlEntity.setCurrentAction(SexAction.NULL);
             iPlayerOwnedGirl.setOwnerUuid(null);
             return;
         }

        int n = iPlayerOwnedGirl.getPickupTicks() - 1;
         iPlayerOwnedGirl.setPickupTicks(n);
         if (n != 0) {
             return;
         }

        girlEntity.setCurrentAction(SexAction.SHOULDER_IDLE);
        girlEntity.noClip = true;
    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public boolean shouldRenderNameTag() {
        if (this.getCurrentAction() != SexAction.NULL) {
            return false;
        }
        if (this.getOwnerUuid() != null) {
            return false;
        }
        if (!this.syncedData.get(TAMED).booleanValue() && !Minecraft.getMinecraft().player.canEntityBeSeen(this)) {
            return false;
        }
        return this.getOwnerUuid() == null;
    }

    void updateShoulderRide() {
         if (this.getCurrentAction() != SexAction.SHOULDER_IDLE) {
             return;
         }

        UUID uUID = this.getOwnerUuid();
         if (uUID == null) {
             return;
         }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             return;
         }

        this.setPosition(entityPlayer.posX, entityPlayer.posY, entityPlayer.posZ);
        this.noClip = true;
        this.setNoGravity(true);
    }

    @Override
    protected SexAction getAlternateAction(SexAction sexAction) {
        switch (sexAction) {
            case PAIZURI_IDLE:
            case PAIZURI_SLOW: {
                return SexAction.PAIZURI_FAST;
            }
            case BREEDING_SLOW_0: {
                return SexAction.BREEDING_FAST_0;
            }
            case BREEDING_SLOW_2: {
                return SexAction.BREEDING_FAST_2;
            }
            case NELSON_SLOW: {
                return SexAction.NELSON_FAST;
            }
        }
        return null;
    }

    @Override
    protected SexAction getOrgasmAction(SexAction sexAction) {
        switch (sexAction) {
            case PAIZURI_SLOW:
            case PAIZURI_FAST:
            case PAIZURI_FAST_CONTINUES: {
                return SexAction.PAIZURI_CUM;
            }
            case BREEDING_SLOW_0:
            case BREEDING_FAST_0: {
                for (GoblinEntity goblinEntity : this.guards) {
                    goblinEntity.getOrgasmAction(sexAction);
                }
                return SexAction.BREEDING_CUM_0;
            }
            case BREEDING_SLOW_2:
            case BREEDING_FAST_2: {
                return SexAction.BREEDING_CUM_2;
            }
            case NELSON_SLOW:
            case NELSON_FAST: {
                return SexAction.NELSON_CUM;
            }
            case BREEDING_1: {
                return SexAction.BREEDING_CUM_1;
            }
        }
        return null;
    }

    public boolean hasSolidBlockAbove() {
        boolean bl;
        Block block = this.world.getBlockState(this.getPosition().add(0, 1, 0)).getBlock();
         bl = !block.isPassable(this.world, this.getPosition().add(0, 1, 0));

        return bl;
    }

    @Override
    public void fall(float f, float f2) {
        SexAction sexAction = this.getCurrentAction();
        if (sexAction == SexAction.THROWN || sexAction == SexAction.START_THROWING) {
            return;
        }
        super.fall(f, f2);
    }

    @Override
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        if (this.world instanceof DummyWorldClient) {
            return PlayState.STOP;
        }
        if (this.actionController == null) {
            this.createAnimationControllers();
        }
        switch (animationEvent.getController().getName()) {
            case "eyes": {
                if (this.getCurrentAction() == SexAction.NULL) {
                    this.playAnimation("animation.goblin.blink", true, animationEvent);
                } else {
                    this.playAnimation("animation.goblin.null", true, animationEvent);
                }
                break;
            }
            case "movement": {
                if (this.getCurrentAction() != SexAction.NULL) {
                    this.playAnimation("animation.goblin.null", true, animationEvent);
                    break;
                }
                double d = Math.abs(this.prevPosX - this.posX) + Math.abs(this.prevPosZ - this.posZ);
                if (!((Boolean)this.syncedData.get(SHOULD_BE_AT_TARGET_POS)).booleanValue() && d > 0.0) {
                    if (this.onGround && Math.abs(Math.abs(this.prevPosY) - Math.abs(this.posY)) < 0.1f) {
                        if (d > 0.2f) {
                            this.playAnimation("animation.goblin.walk", true, animationEvent);
                        } else {
                            this.playAnimation("animation.goblin.walk", true, animationEvent);
                        }
                        this.rotationYaw = this.rotationYawHead;
                    } else {
                        this.playAnimation("animation.goblin.fly", true, animationEvent);
                    }
                } else {
                    this.playAnimation("animation.goblin.idle", true, animationEvent);
                }
                break;
            }
            case "action": {
                Minecraft minecraft = Minecraft.getMinecraft();
                String string = minecraft.player.getPersistentID().equals(this.getOwnerUuid()) && minecraft.gameSettings.thirdPersonView == 0 ? "1" : "3";
                switch (this.getCurrentAction()) {
                    case NULL: {
                        this.playAnimation("animation.goblin.null", true, animationEvent);
                        break;
                    }
                    case SHOULDER_IDLE: {
                        this.playAnimation("animation.goblin.shoulder_idle", true, animationEvent);
                        break;
                    }
                    case PICK_UP: {
                        this.playAnimation(String.format("animation.goblin.pick_up_%sperson", string), true, animationEvent);
                        break;
                    }
                    case SIT: {
                        this.playAnimation("animation.goblin.sit", true, animationEvent);
                        break;
                    }
                    case RUN: {
                        if (this.onGround) {
                            this.playAnimation("animation.goblin.running", true, animationEvent);
                        } else {
                            this.playAnimation("animation.goblin.fly", true, animationEvent);
                        }
                        break;
                    }
                    case CATCH: {
                        this.playAnimation(String.format("animation.goblin.catch_%sperson", string), true, animationEvent);
                        break;
                    }
                    case CATCH_BJ: {
                        this.playAnimation(String.format("animation.goblin.catch_%spersonBj", string), true, animationEvent);
                        break;
                    }
                    case CATCH_BJ_IDLE: {
                        this.playAnimation(String.format("animation.goblin.catch_%spersonBj_idle", string), true, animationEvent);
                        break;
                    }
                    case START_THROWING: {
                        this.playAnimation(String.format("animation.goblin.throw_%sperson", string), true, animationEvent);
                        break;
                    }
                    case THROWN: {
                        this.playAnimation("animation.goblin.thrown", true, animationEvent);
                        break;
                    }
                    case PAIZURI_START: {
                        this.playAnimation("animation.goblin.paizuri_start", true, animationEvent);
                        break;
                    }
                    case PAIZURI_SLOW: {
                        this.playAnimation("animation.goblin.paizuri_slow" + this.paizuriAnimSuffix, true, animationEvent);
                        break;
                    }
                    case PAIZURI_FAST: {
                        this.playAnimation("animation.goblin.paizuri_fast", true, animationEvent);
                        break;
                    }
                    case PAIZURI_FAST_CONTINUES: {
                        this.playAnimation("animation.goblin.paizuri_fast_countinues", true, animationEvent);
                        break;
                    }
                    case PAIZURI_IDLE: {
                        this.playAnimation("animation.goblin.paizuri_idle", true, animationEvent);
                        break;
                    }
                    case PAIZURI_CUM: {
                        this.playAnimation("animation.goblin.paizuri_cum", true, animationEvent);
                        break;
                    }
                    case JUMP_0: {
                        this.playAnimation("animation.goblin.jump_1", true, animationEvent);
                        break;
                    }
                    case JUMP_1: {
                        this.playAnimation("animation.goblin.jump_2", true, animationEvent);
                        break;
                    }
                    case JUMP_2: {
                        this.playAnimation("animation.goblin.jump_3", true, animationEvent);
                        break;
                    }
                    case BREEDING_INTRO_0: {
                        this.playAnimation("animation.goblin.breeding_intro_1", true, animationEvent);
                        break;
                    }
                    case BREEDING_INTRO_1: {
                        this.playAnimation("animation.goblin.breeding_intro_2", true, animationEvent);
                        break;
                    }
                    case BREEDING_INTRO_2: {
                        this.playAnimation("animation.goblin.breeding_intro_3", true, animationEvent);
                        break;
                    }
                    case BREEDING_SLOW_0: {
                        this.playAnimation("animation.goblin.breeding_slow_1" + (this.breedingSlowLeftVariant ? "l" : "r"), true, animationEvent);
                        break;
                    }
                    case BREEDING_SLOW_2: {
                        this.playAnimation("animation.goblin.breeding_slow_3", true, animationEvent);
                        break;
                    }
                    case BREEDING_FAST_0: {
                        this.playAnimation("animation.goblin.breeding_fast_1" + (this.breedingFastAltVariant ? "c" : "s"), true, animationEvent);
                        break;
                    }
                    case BREEDING_FAST_2: {
                        this.playAnimation("animation.goblin.breeding_fast_3", true, animationEvent);
                        break;
                    }
                    case BREEDING_CUM_0: {
                        this.playAnimation("animation.goblin.breeding_cum_1", true, animationEvent);
                        break;
                    }
                    case BREEDING_CUM_1: {
                        this.playAnimation("animation.goblin.breeding_cum_2", true, animationEvent);
                        break;
                    }
                    case BREEDING_CUM_2: {
                        this.playAnimation("animation.goblin.breeding_cum_3", true, animationEvent);
                        break;
                    }
                    case BREEDING_1: {
                        this.playAnimation("animation.goblin.breeding_2", true, animationEvent);
                        break;
                    }
                    case VANISH:
                    case AWAIT_PICK_UP: {
                        this.playAnimation("animation.goblin.await_pick_up", true, animationEvent);
                        break;
                    }
                    case STAND_UP: {
                        this.playAnimation("animation.goblin.stand_up", false, animationEvent);
                        break;
                    }
                    case NELSON_INTRO: {
                        this.playAnimation("animation.goblin.nelson_intro", true, animationEvent);
                        break;
                    }
                    case NELSON_SLOW: {
                        this.playAnimation("animation.goblin.nelson_slow" + (this.nelsonSlowAltVariant ? "" : "2"), true, animationEvent);
                        break;
                    }
                    case NELSON_FAST: {
                        this.playAnimation("animation.goblin.nelson_fast" + (this.nelsonFastAltVariant ? "c" : "s"), true, animationEvent);
                        break;
                    }
                    case NELSON_CUM: {
                        this.playAnimation("animation.goblin.nelson_cum", true, animationEvent);
                        break;
                    }
                }
                break;
            }
        }
        return PlayState.CONTINUE;
    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public void registerControllers(AnimationData animationData) {
         if (this.actionController == null) {
             this.createAnimationControllers();
         }

        AnimationController.ISoundListener iSoundListener = soundEvent -> {
            String keyframe = soundEvent.sound;
            switch (keyframe) {
                case "catchEh": {
                    this.displayChatLocally("ehh..");
                    this.playRandomSoundAt(ModSounds.MISC_PLOB);
                    break;
                }
                case "catchAkward": {
                    this.displayChatLocally("awkward..");
                    this.playRandomSoundAt(ModSounds.MISC_PLOB);
                    break;
                }
                case "catchWell": {
                    this.displayChatLocally("well...");
                    this.playRandomSoundAt(ModSounds.MISC_PLOB);
                    break;
                }
                case "catchRather": {
                    this.displayChatLocally("would you rather have this stupid... thing?");
                    this.playRandomSoundAt(ModSounds.MISC_PLOB);
                    break;
                }
                case "catchMe": {
                    this.displayChatLocally("...or use me?~");
                    this.playRandomSoundAt(ModSounds.MISC_PLOB);
                    break;
                }
                case "catchDone": {
                    if ("bj".equals(this.syncedData.get(QUEUED_ACTION))) {
                        this.setCurrentAction(SexAction.CATCH_BJ);
                    }
                    break;
                }
                case "catchBjDone": {
                    this.setCurrentAction(SexAction.CATCH_BJ_IDLE);
                    if (this.isLocalPlayerPartner()) {
                        EntityPlayer entityPlayer = Minecraft.getMinecraft().player;
                        GoblinEntity.openActionMenu(entityPlayer, this, new String[]{"use her", "take ur stuff back"}, null, false);
                    }
                    break;
                }
                case "paizuriChoice": {
                    this.displayChatLocally("good choice!~");
                    this.playRandomSoundAt(ModSounds.MISC_PLOB);
                    break;
                }
                case "paizuriBoth": {
                    this.displayChatLocally("...for both of us!");
                    this.playRandomSoundAt(ModSounds.MISC_PLOB);
                    break;
                }
                case "paizruiUse": {
                    this.displayChatLocally("now use me like a fuck toy!~");
                    this.playRandomSoundAt(ModSounds.MISC_PLOB);
                    break;
                }
                case "paizuriSwitch": {
                    if (!this.getRNG().nextBoolean()) {
                        this.paizuriAnimSuffix = "".equals(this.paizuriAnimSuffix) ? "2" : "";
                    }
                    break;
                }
                case "touch": {
                    this.playRandomSoundAt(ModSounds.MISC_TOUCH, 3.0f);
                    break;
                }
                case "pound": {
                    this.playRandomSoundAt(ModSounds.MISC_POUNDING);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04f);
                    }
                    break;
                }
                case "paizuri_startDone": {
                    this.setCurrentAction(SexAction.PAIZURI_IDLE);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "paizuriFastDone": {
                    this.setCurrentAction(SexAction.PAIZURI_SLOW);
                    break;
                }
                case "paizuriFastReady": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.PAIZURI_FAST_CONTINUES);
                    }
                    break;
                }
                case "paizuriFastContinuesReady": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.resetAnimationControllers();
                    }
                    break;
                }
                case "smallPound": {
                    this.playRandomSoundAt(ModSounds.MISC_POUNDING, 0.25f);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02f);
                    }
                    break;
                }
                case "paizruiCam": {
                    if (this.isLocalPlayerPartner()) {
                        EntityPlayer entityPlayer = Minecraft.getMinecraft().player;
                        entityPlayer.rotationPitch = 70.0f;
                        entityPlayer.prevRotationPitch = 70.0f;
                    }
                    break;
                }
                case "blackScreen": {
                    if (this.isLocalPlayerPartner()) {
                        ScreenWipeTransitionOverlay.start();
                    }
                    break;
                }
                case "paizuriCumDone": {
                    this.setCurrentAction(SexAction.NULL);
                    break;
                }
                case "cumSound": {
                    this.playRandomSoundAt(ModSounds.MISC_SMALLINSERTS, 3.0f);
                    break;
                }
                case "jumpCam": {
                    if (this.isLocalPlayerPartner()) {
                        Minecraft minecraft = Minecraft.getMinecraft();
                        minecraft.player.rotationYaw = this.getSyncedYaw() + 170.0f;
                        minecraft.player.rotationPitch = -20.0f;
                        minecraft.player.rotationYawHead = minecraft.player.rotationYaw;
                        minecraft.gameSettings.thirdPersonView = 2;
                    }
                    break;
                }
                case "breedingHmm": {
                    if (this.isLocalPlayerPartner()) {
                        Minecraft minecraft = Minecraft.getMinecraft();
                        minecraft.player.rotationYaw = this.getSyncedYaw() + 180.0f;
                        minecraft.player.rotationPitch = -15.0f;
                        minecraft.player.rotationYawHead = minecraft.player.rotationYaw;
                        minecraft.gameSettings.thirdPersonView = 0;
                    }
                    this.displayChatLocally("hmm...");
                    this.playRandomSoundAt(ModSounds.MISC_PLOB);
                    break;
                }
                case "breedingFound": {
                    this.displayChatLocally("guess we found a worthy breeding partner!");
                    this.playRandomSoundAt(ModSounds.MISC_PLOB);
                    break;
                }
                case "breedingEnough": {
                    this.displayChatLocally("Eh.. go pin him down, before he runs off!");
                    this.playRandomSoundAt(ModSounds.MISC_PLOB);
                    break;
                }
                case "breedingCam2": {
                    if (this.isLocalPlayerPartner()) {
                        Minecraft minecraft = Minecraft.getMinecraft();
                        minecraft.gameSettings.thirdPersonView = 2;
                        minecraft.player.rotationYaw = this.getSyncedYaw() - 120.0f;
                        minecraft.player.rotationPitch = -30.0f;
                    }
                    this.setCurrentAction(SexAction.BREEDING_SLOW_0);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "breedingIntroDone": {
                    this.setCurrentAction(SexAction.BREEDING_SLOW_0);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "breeding_slow1Done": {
                    if (this.getRNG().nextBoolean()) {
                        this.breedingSlowLeftVariant = !this.breedingSlowLeftVariant;
                    }
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.BREEDING_FAST_0);
                        this.breedingFastAltVariant = false;
                    }
                    break;
                }
                case "breeding_fast1Done": {
                    this.setCurrentAction(SexAction.BREEDING_SLOW_0);
                    if (this.isLocalPlayerPartner()) {
                        this.breedingFastAltVariant = false;
                    }
                    break;
                }
                case "breeding_fast1Ready": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.breedingFastAltVariant = true;
                        this.resetAnimationControllers();
                        this.actionController.tickOffset = 0.0;
                    }
                    break;
                }
                case "cum": {
                    this.playRandomSoundAt(ModSounds.MISC_SMALLINSERTS, 2.0f);
                    break;
                }
                case "breeding_intro_3Done": {
                    this.setCurrentAction(SexAction.BREEDING_SLOW_2);
                    break;
                }
                case "breeding_3_wiggle": {
                    if (this.getRNG().nextBoolean()) {
                        this.actionController.tickOffset = 0.0;
                    }
                    break;
                }
                case "breeding_fast_3Done": {
                    if (this.isLocalPlayerPartner() && !AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.BREEDING_SLOW_2);
                    }
                    break;
                }
                case "breeding_intro_2Done": {
                    this.setCurrentAction(SexAction.BREEDING_1);
                    break;
                }
                case "breeding_cumCam": {
                    if (this.isLocalPlayerPartner()) {
                        Minecraft minecraft = Minecraft.getMinecraft();
                        minecraft.gameSettings.thirdPersonView = 0;
                        minecraft.player.rotationYaw = this.getSyncedYaw() + 180.0f;
                        minecraft.player.rotationPitch = -15.0f;
                        minecraft.player.rotationYawHead = minecraft.player.rotationYaw;
                        minecraft.gameSettings.thirdPersonView = 0;
                    }
                    break;
                }
                case "neslon_introDone": {
                    this.setCurrentAction(SexAction.NELSON_SLOW);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "nelson_slowDone": {
                    if (this.getRNG().nextBoolean()) {
                        this.nelsonSlowAltVariant = !this.nelsonSlowAltVariant;
                    }
                    break;
                }
                case "neslon_fastSwitch": {
                    if (!this.isLocalPlayerPartner()) {
                        this.nelsonFastAltVariant = true;
                        return;
                    }
                    if (AnimationInputLock.sneaking) {
                        this.nelsonFastAltVariant = true;
                    }
                    break;
                }
                case "neslon_fastBackSwitch": {
                    if (!this.isLocalPlayerPartner()) {
                        this.actionController.tickOffset = 0.0;
                    } else if (AnimationInputLock.sneaking) {
                        this.actionController.tickOffset = 0.0;
                    }
                    break;
                }
                case "nelsonFastDone": {
                    this.nelsonFastAltVariant = false;
                    if (this.isLocalPlayerPartner()) {
                        this.setCurrentAction(SexAction.NELSON_SLOW);
                    }
                    break;
                }
                case "nelson_cumDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.endInteraction();
                        this.setCurrentAction(SexAction.NULL);
                    }
                    break;
                }
            }
        };
        this.actionController.registerSoundListener(iSoundListener);
        this.movementController.transitionLengthTicks = 10.0;
        animationData.addAnimationController(this.actionController);
        animationData.addAnimationController(this.movementController);
        animationData.addAnimationController(this.eyesController);
    }

    public static class c {
        static Minecraft mc = null;

        @SideOnly(value=Side.CLIENT)
        @SubscribeEvent
        public void onClientTick(TickEvent.ClientTickEvent clientTickEvent) {
            if (clientTickEvent.phase == TickEvent.Phase.START) {
                return;
            }
            ArrayList<GoblinEntity> arrayList = new ArrayList<GoblinEntity>();
            for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
                if (!girlEntity.world.isRemote || !(girlEntity instanceof GoblinEntity)) continue;
                GoblinEntity goblinEntity = (GoblinEntity)girlEntity;
                UUID uUID = goblinEntity.getOwnerUuid();
                if (uUID == null) continue;
                EntityPlayer entityPlayer = goblinEntity.world.getPlayerEntityByUUID(uUID);
                if (entityPlayer == null || entityPlayer.dimension == goblinEntity.dimension) continue;
                arrayList.add(goblinEntity);
            }
            for (GoblinEntity goblinEntity : arrayList) {
                goblinEntity.setOwnerUuid(null);
                goblinEntity.setPartnerUuid(null);
                goblinEntity.setDead();
            }
        }

        @SubscribeEvent
        public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent playerChangedDimensionEvent) {
            EntityPlayer entityPlayer = playerChangedDimensionEvent.player;
            UUID uUID = entityPlayer.getPersistentID();
            int n = playerChangedDimensionEvent.toDim;
            World world = entityPlayer.world;
            GoblinEntity goblinEntity = null;
            try {
                for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
                     if (girlEntity.world.isRemote) {
                         continue;
                     }

                     if (!(girlEntity instanceof GoblinEntity)) {
                         continue;
                     }

                    GoblinEntity goblinEntity2 = (GoblinEntity)girlEntity;
                     if (!uUID.equals(goblinEntity2.getOwnerUuid())) {
                         continue;
                     }

                    String string = goblinEntity2.getCustomModel();
                    String string2 = goblinEntity2.getAppearanceDataString();
                    goblinEntity = goblinEntity2;
                    goblinEntity.setOwnerUuid(null);
                    goblinEntity.setPartnerUuid(null);
                    goblinEntity.setCurrentAction(SexAction.NULL);
                    GoblinEntity goblinEntity3 = new GoblinEntity(world);
                    goblinEntity3.dimension = n;
                    goblinEntity3.forceSpawn = true;
                    goblinEntity3.setCustomModel(string);
                    goblinEntity3.setAppearanceDataRaw(string2);
                    goblinEntity3.syncedData.set(TAMED, true);
                    world.spawnEntity(goblinEntity3);
                    goblinEntity3.setPositionAndUpdate(entityPlayer.posX, entityPlayer.posY, entityPlayer.posZ);
                    goblinEntity3.setOwnerUuid(uUID);
                    goblinEntity3.setCurrentAction(SexAction.SHOULDER_IDLE);
                    break;
                }
            }
            catch (ConcurrentModificationException concurrentModificationException) {
                // BUG (suspected): CME swallowed by ZKM; GirlEntity.getAllGirls() is a shared live list, so the transfer scan can silently abort.
            }
             if (goblinEntity == null) {
                 return;
             }

            world.removeEntity(goblinEntity);
            GirlEntity.getAllGirls().remove(goblinEntity);
        }

        @SubscribeEvent
        public void onLivingAttack(LivingAttackEvent livingAttackEvent) {
             if (livingAttackEvent.getSource() == DamageSource.OUT_OF_WORLD) {
                 return;
             }

            EntityLivingBase entityLivingBase = livingAttackEvent.getEntityLiving();
             if (!(entityLivingBase instanceof GoblinEntity)) {
                 return;
             }

            GoblinEntity goblinEntity = (GoblinEntity)entityLivingBase;
             if (goblinEntity.getOwnerUuid() != null) {
                 livingAttackEvent.setCanceled(true);
             }

        }

        @SubscribeEvent
        @SideOnly(value=Side.CLIENT)
        public void onKeyInput(InputEvent.KeyInputEvent keyInputEvent) {
             if (mc == null) {
                 mc = Minecraft.getMinecraft();
             }

             if (c.mc.currentScreen instanceof GoblinShoulderActionWheelScreen) {
                 return;
             }

             if (!ClientProxy.keyBindings[0].isPressed()) {
                 return;
             }

            GirlEntity girlEntity = null;
            UUID uUID = Minecraft.getMinecraft().player.getPersistentID();
            try {
                for (GirlEntity girlEntity2 : GirlEntity.getAllGirls()) {
                    if (!girlEntity2.world.isRemote) continue;
                     if (!(girlEntity2 instanceof IPlayerOwnedGirl)) {
                         continue;
                     }

                    IPlayerOwnedGirl iPlayerOwnedGirl = (IPlayerOwnedGirl)((Object)girlEntity2);
                    if (!uUID.equals(iPlayerOwnedGirl.getOwnerUuid())) continue;
                    girlEntity = girlEntity2;
                    break;
                }
            }
            catch (ConcurrentModificationException concurrentModificationException) {
                // BUG (suspected): CME swallowed by ZKM; GirlEntity.getAllGirls() is a shared live list, so the owner lookup can silently abort.
            }
             if (girlEntity == null) {
                 return;
             }

             if (girlEntity.getCurrentAction() != SexAction.SHOULDER_IDLE) {
                 return;
             }

            Minecraft.getMinecraft().displayGuiScreen(new GoblinShoulderActionWheelScreen(girlEntity));
        }

    }
}

