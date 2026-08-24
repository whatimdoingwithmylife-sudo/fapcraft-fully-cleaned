/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nonnull
 *  javax.annotation.Nullable
 *  net.minecraftforge.client.event.RenderWorldLastEvent
 *  net.minecraftforge.event.entity.EntityMountEvent
 *  net.minecraftforge.event.entity.living.LivingDeathEvent
 *  net.minecraftforge.event.entity.living.LivingSpawnEvent$CheckSpawn
 *  net.minecraftforge.event.entity.player.PlayerWakeUpEvent
 *  net.minecraftforge.fml.common.eventhandler.Event$Result
 *  net.minecraftforge.fml.common.eventhandler.EventPriority
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 *  net.minecraftforge.fml.common.gameevent.InputEvent$KeyInputEvent
 *  net.minecraftforge.fml.common.gameevent.PlayerEvent$PlayerRespawnEvent
 *  net.minecraftforge.fml.common.network.simpleimpl.IMessage
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.Main;
import com.trolmastercard.sexmod.ModConstants;
import com.trolmastercard.sexmod.client.camera.CameraAngles;
import com.trolmastercard.sexmod.client.gui.EscapeMinigameHudOverlay;
import com.trolmastercard.sexmod.client.gui.GalathFlightHudOverlay;
import com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay;
import com.trolmastercard.sexmod.client.gui.ScreenWipeTransitionOverlay;
import com.trolmastercard.sexmod.command.FutaCommand;
import com.trolmastercard.sexmod.custommodel.StaticCustomModelData;
import com.trolmastercard.sexmod.data.CustomGirlNameData;
import com.trolmastercard.sexmod.entity.CharacterType;
import com.trolmastercard.sexmod.entity.EnergyBallEntity;
import com.trolmastercard.sexmod.entity.GalathAttackDamageSource;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.ManglelieEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.entity.SuccubusDrainDamageSource;
import com.trolmastercard.sexmod.entity.ToggleableEntityPart;
import com.trolmastercard.sexmod.entity.ai.CombatTargetValidator;
import com.trolmastercard.sexmod.entity.ai.OpenDoorAI;
import com.trolmastercard.sexmod.entity.ai.ToggleableWatchClosestAI;
import com.trolmastercard.sexmod.entity.galath.GalathAction;
import com.trolmastercard.sexmod.entity.galath.GalathOwnershipData;
import com.trolmastercard.sexmod.entity.galath.GalathSpawnListData;
import com.trolmastercard.sexmod.entity.galath.IGalath;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.item.ItemGalathCoin;
import com.trolmastercard.sexmod.network.GalathDesummonPacket;
import com.trolmastercard.sexmod.network.GalathRapePouncePacket;
import com.trolmastercard.sexmod.network.RequestRidingPacket;
import com.trolmastercard.sexmod.network.ResetGirlPacket;
import com.trolmastercard.sexmod.network.SetPlayerCamPacket;
import com.trolmastercard.sexmod.network.SetPlayerMovementPacket;
import com.trolmastercard.sexmod.network.SpawnEnergyBallParticlesPacket;
import com.trolmastercard.sexmod.network.TeleportPlayerPacket;
import com.trolmastercard.sexmod.network.UpdateVelocityPacket;
import com.trolmastercard.sexmod.render.util.CumTrail;
import com.trolmastercard.sexmod.render.util.CumTrailRenderer;
import com.trolmastercard.sexmod.render.util.MagicParticle;
import com.trolmastercard.sexmod.render.util.ModAnimationController;
import com.trolmastercard.sexmod.util.AngleUtil;
import com.trolmastercard.sexmod.util.FloatVec3;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.MiscUtil;
import com.trolmastercard.sexmod.util.PathUtils;
import com.trolmastercard.sexmod.util.ThreadSideDetector;
import com.trolmastercard.sexmod.util.VectorUtil;
import com.trolmastercard.sexmod.util.WorldUtil;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockBanner;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockCarpet;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockSign;
import net.minecraft.block.BlockTorch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.entity.MultiPartEntityPart;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityWitherSkeleton;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.play.server.SPacketEntityVelocity;
import net.minecraft.network.play.server.SPacketParticles;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MovementInput;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
public class GalathEntity
extends GirlEntity
implements IEntityMultiPart,
IGalath {
    public static final float FLYING_SPEED_BASE = 0.6f;
    public static final float MOVEMENT_SPEED_BASE = 0.6f;
    public static final int WANDER_OFFSET_RANGE = 10;
    public static final int ATTACK_COOLDOWN_TICKS = 20;
    public static final float FOLLOW_RANGE = 50.0f;
    public static final float CAMERA_SWAY_MULTIPLIER = 40.0f;
    public static final int FOLLOW_SPEED_BLOCK_DIVISOR = 5;
    public static final int TELEPORT_MIN_AIR_BLOCKS = 25;
    public static final float GROUND_ATTACK_RANGE = 30.0f;
    public static final float WATCH_PLAYER_DISTANCE = 3.0f;
    public static final int CHANGE_POSITION_DURATION_TICKS = 23;
    public static final int SUMMON_SKELETON_DURATION_TICKS = 45;
    public static final float ENERGY_BALL_PARTICLE_JITTER = 0.3f;
    public static final float ENERGY_BALL_HITBOX_START_TICK = 9.0f;
    public static final float ENERGY_BALL_HITBOX_END_TICK = 30.0f;
    public static final int SWORD_DASH_START_TICK = 24;
    public static final int SWORD_DASH_END_TICK = 32;
    public static final int LIQUID_CHECK_DEPTH = 5;
    public static final int FIRST_SWORD_DAMAGE_TICK = 36;
    public static final int SWORD_DAMAGE_TICK = 40;
    public static final int SWORD_ATTACK_DURATION_TICKS = 54;
    public static final int TELEPORT_RANDOM_OFFSET = 10;
    public static final float DRAGON_BREATH_SPREAD = 0.25f;
    public static final double MIN_SELF_DISTANCE = 3.0;
    public static final double KNOCK_OUT_LAUNCH_SPEED = 1.0;
    public static final double SWORD_ATTACK_POSITION_OFFSET = 1.5;
    public static final double BALL_AIM_JITTER = (double)0.3f;
    public static final double CAMERA_ANGLE_SCALE = 40.0;
    public static final double MIN_TARGET_DISTANCE = 5.0;
    public static final double HOMING_STRENGTH = 0.2;
    public static final double SWORD_DASH_DISTANCE = 3.0;
    public static final double HOVER_DRIFT_FACTOR = (double)0.1f;
    public static final double FLIGHT_BOOST_BASE_SPEED = 6.0;
    public static final double CAMERA_MAX_ANGLE = 50.0;
    public static final double STAND_UP_LAUNCH_TICK = 39.0;
    public static final double STAND_UP_END_TICK = 58.0;
    public static final double KNOCKBACK_STRENGTH = 2.0;
    public static final double BASE_KNOCKBACK = 1.0;
    public static final float ANIM_BLEND_FACTOR = 0.5f;
    public static final FloatVec3 STAR_RING_COLOR = new FloatVec3(0.83137256f, 0.6862745f, 0.21568628f);
    public static final Vec3d RIGHT_ENERGY_BALL_OFFSET = new Vec3d(-1.049342f, 2.0547213554382324, -0.05048239231109619);
    public static final Vec3d LEFT_ENERGY_BALL_OFFSET = new Vec3d(1.2522261142730713, 1.435773253440857, 0.23570987582206726);
    public static final int POSITION_SCAN_RADIUS = 10;
    public static final float AIM_JITTER = 0.2f;
    public static final int MAX_SUMMON_ATTEMPTS = 5;
    public static final float SKELETON_FOLLOW_RANGE = 15.0f;
    public static final int RAPE_CHARGE_DELAY_TICKS = 48;
    public static final float RAPE_ORBIT_STEP = 0.05f;
    public static final float RAPE_POUNCE_HALF_WIDTH = 0.65f;
    public static final float MOTION_SMOOTHING_FACTOR = 0.9f;
    public static final float SWORD_CHARGE_RANGE = 45.0f;
    public static final float FULL_CHARGE = 1.0f;
    public static final float RAPE_DRAIN_HEAL_AMOUNT = 1.5f;
    public static final float MAX_HEALTH = 110.0f;
    public static final int ENERGY_BALL_CHARGE_TICKS = 15;
    public static final float BOOST_LAUNCH_SPEED = 6.0f;
    public static final float BOOST_DECAY_FACTOR = 0.94f;
    public static final int ENERGY_BALL_DAMAGE = 13;
    public static final int SECOND_SWORD_DAMAGE_TICK = 40;
    public static final int COIN_FX_START_TICK = 25;
    public static final int SWORD_COMBO_WINDOW_TICK = 38;
    public static final int GIVE_COIN_TICK = 95;
    static final int POSITION_SCAN_HEIGHT = 10;
    static final int SUMMON_SKELETON_SHOOT_TICK = 30;
    static final int WANDER_TIMEOUT_TICKS = 175;
    static final float SWORD_SWING_ARC = 2.0f;
    public static final float ENERGY_BALL_PARTICLE_OFFSET = 0.25f;
    public static final float EXECUTE_DAMAGE = 1000.0f;
    public static final float SKELETON_DESPAWN_DISTANCE = 15.0f;
    public static final float SWORD_HIT_DAMAGE = 5.0f;
    public static final int MASTURBATE_REPEAT_DELAY = 8000;
    public static final float MASTURBATE_CHANCE = 0.1f;
    public static final float SWORD_DAMAGE = 5.0f;
    public static final float MORNING_CAM_PITCH = -10.0f;
    public static final IAttribute SWIM_SPEED = new RangedAttribute((IAttribute)null, "forge.swimSpeed", 1.0D, 0.0D, 1024.0D).setShouldWatch(true);
    public static final int FOLLOW_TELEPORT_DISTANCE = 16;
    public static final int FLYING_SEARCH_RANGE = 7;
    public static final int FOLLOW_STOP_DISTANCE = 4;
    public static final float IDLE_LOOK_CHANCE = 0.5f;
    public static final float FOLLOW_SPRINT_SPEED = 0.55f;
    static final Class<?>[] PASSABLE_BLOCK_CLASSES = new Class[]{BlockAir.class, BlockCarpet.class, BlockBush.class, BlockButton.class, BlockLadder.class, BlockTorch.class, BlockSign.class, BlockBanner.class};
    public static final DataParameter<Integer> ATTACK_TARGET_ID = EntityDataManager.createKey(GalathEntity.class, DataSerializers.VARINT).getSerializer().createKey(111);
    public static final DataParameter<Integer> ACTION_PHASE_TICKS = EntityDataManager.createKey(GalathEntity.class, DataSerializers.VARINT).getSerializer().createKey(112);
    public static final DataParameter<Boolean> ENERGY_BALL_RIGHT_ACTIVE = EntityDataManager.createKey(GalathEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(113);
    public static final DataParameter<Boolean> ENERGY_BALL_LEFT_ACTIVE = EntityDataManager.createKey(GalathEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(114);
    public static final DataParameter<Boolean> MIRROR_SUMMON_ANIM = EntityDataManager.createKey(GalathEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(115);
    public static final DataParameter<Integer> SWORD_ATTACK_TICKS = EntityDataManager.createKey(GalathEntity.class, DataSerializers.VARINT).getSerializer().createKey(116);
    public static final DataParameter<String> SWORD_ATTACK_START_POS = EntityDataManager.createKey(GalathEntity.class, DataSerializers.STRING).getSerializer().createKey(117);
    public static final DataParameter<Boolean> KNOCKED_OUT = EntityDataManager.createKey(GalathEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(118);
    public static final DataParameter<Float> RAPE_ORBIT_PROGRESS = EntityDataManager.createKey(GalathEntity.class, DataSerializers.FLOAT).getSerializer().createKey(119);
    public static final DataParameter<Boolean> PARALYZED = EntityDataManager.createKey(GalathEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(120);
    public static final DataParameter<String> MANG_UUID = EntityDataManager.createKey(GalathEntity.class, DataSerializers.STRING).getSerializer().createKey(121);
    public static final DataParameter<Boolean> SPRINTING = EntityDataManager.createKey(GalathEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(122);
    public static final double FOLLOW_SPEED_PER_BLOCK = 0.2;
    public static final float MORNING_CAM_YAW_OFFSET = 5.0f;
    public static final int BLOWJOB_DURATION_TICKS = 60;
    BossInfoServer bossInfo = new BossInfoServer(new TextComponentString(this.getCharacterName()), BossInfo.Color.RED, BossInfo.Overlay.PROGRESS);
    ToggleableEntityPart rightEnergyBallHitBox = new ToggleableEntityPart(this, "energyBallHitBox", 0.75f, 0.75f);
    ToggleableEntityPart energyBallHitBox = new ToggleableEntityPart(this, "energyBallHitBox", 0.75f, 0.75f);
    public GalathAction currentGalathAction = null;
    public Vec3d actionTargetPosition = null;
    public Vec3d flightStartPos = null;
    public int rapeChargeTimer = 0;
    public Vec3d rapeOrbitStartPos = null;
    public List<EntityWitherSkeleton> summonedSkeletons = new ArrayList<EntityWitherSkeleton>();
    public float headPitch = 0.0f;
    public long swordCamStartTick = -1L;
    public long swordCamEndTick = -1L;
    public float bodyRotationY = 0.0f;
    public float bodyScaleY = 0.0f;
    boolean desummonTriggered = false;
    public Vec3d cameraTargetPosition = null;
    boolean despawnRequested = false;
    Vec3d lastTickPosition;
    Vec3d predictedPosition;
    Vec3d smoothedMotion;
    float flightBoostSpeed = 0.0f;
    boolean corruptIntroActive = false;
    public int attackActionTicks = 0;
    double girlCamPitch = 0.0;
    double girlCamYaw = 0.0;
    double prevGirlCamPitch = 0.0;
    double prevGirlCamYaw = 0.0;
    boolean customModelLoaded = false;
    Path walkPath = null;
    BlockPos wanderDestination = null;
    int wanderIdleTicks = 0;
    SexAction lastSexAction = null;
    int rapeExecuteTimer = 0;
    int knockOutStandUpTimer = 0;
    int knockOutGroundTimer = 0;
    long lastHurtSoundTime = 0L;
    boolean morningBlowjobStarted = false;
    boolean despawned = false;
    int rapeAnimVariant = 0;
    boolean corruptIntroDone = false;
    public boolean masturbateSittingTriggered = false;
    public boolean pussyLickingActive = false;
    public boolean morningBlowjobFast = false;
    public boolean morningBlowjobSlowAnimQueued = false;
    public boolean swordAttackActive = false;
    public boolean swordTrailActive = false;
    public boolean wingsVisible = true;
    public boolean topless = false;
    boolean skeletonSummonActive = false;

    public GalathEntity(World world) {
        super(world);
    }

    public GalathEntity(World world, @Nonnull EntityPlayer entityPlayer, Vec3d vec3d, boolean bl) {
        this(world);
        UUID uUID = entityPlayer.getPersistentID();
        this.syncedData.set(MASTER, uUID.toString());
        this.bossInfo.setVisible(false);
        this.wanderDestination = new BlockPos(this.getPositionVector());
        String string = CustomGirlNameData.getName(uUID, CharacterType.GALATH);
         if (string != null) {
             super.setCustomName(string);
         }

         if (bl) {
             return;
         }

         if (this.getRNG().nextFloat() > MASTURBATE_CHANCE) {
             this.setCurrentAction(SexAction.GALATH_SUMMON);
             return;
         }

        this.setCurrentAction(SexAction.MASTERBATE);
        this.setSyncedYaw(180.0f - (float)AngleUtil.toDegrees(Math.atan2(vec3d.x - entityPlayer.posX, vec3d.z - entityPlayer.posZ)));
        MiscUtil.runDelayedAsync(MASTURBATE_REPEAT_DELAY, () -> {
            EntityPlayer entityPlayer2 = this.getMasterPlayer();
             if (entityPlayer2 == null) {
                 return;
             }

             if (entityPlayer2.isDead) {
                 return;
             }

            this.setTargetPosition(entityPlayer2.getPositionVector());
            this.setSyncedYaw(entityPlayer2.rotationYaw + 180.0f);
            this.setCurrentAction(SexAction.RAPE_INTRO);
            this.setPartnerUuid(entityPlayer2.getPersistentID());
            this.setShouldBeAtTargetPos(true);
        });
    }

    public GalathEntity(World world, @Nonnull EntityPlayer entityPlayer, Vec3d vec3d) {
        this(world, entityPlayer, vec3d, false);
    }

    @Override
    public void setCustomModel(String string) {
        super.setCustomModel(string);
        StaticCustomModelData.saveModelCode(this);
    }

    @Override
    public String getCharacterName() {
        return "Galath";
    }

    @Override
    public float getNameplateOffset() {
        return this.getMangUuid() == null ? 0.5f : 1.35f;
    }

    @Override
    public float getEyeHeight() {
        return 1.9f;
    }

    public boolean isOwned() {
        return this.hasMaster();
    }

    @Override
    public boolean isPushedByWater() {
        return false;
    }

    @Override
    protected void handleJumpWater() {
         if (this.isOwned()) {
             super.handleJumpWater();
         }

    }

    @Override
    protected float getWaterSlowDown() {
         if (this.isOwned()) {
             return super.getWaterSlowDown();
         }

        return 0.0f;
    }

    @Override
    public boolean isInWater() {
         if (this.isOwned()) {
             return super.isInWater();
         }

        return false;
    }

    @Override
    public boolean handleWaterMovement() {
         if (this.isOwned()) {
             return super.handleWaterMovement();
         }

        return false;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.syncedData.register(ATTACK_TARGET_ID, -1);
        this.syncedData.register(ACTION_PHASE_TICKS, 0);
        this.syncedData.register(ENERGY_BALL_RIGHT_ACTIVE, true);
        this.syncedData.register(ENERGY_BALL_LEFT_ACTIVE, true);
        this.syncedData.register(MIRROR_SUMMON_ANIM, false);
        this.syncedData.register(SWORD_ATTACK_START_POS, "null");
        this.syncedData.register(SWORD_ATTACK_TICKS, -1);
        this.syncedData.register(KNOCKED_OUT, false);
        this.syncedData.register(RAPE_ORBIT_PROGRESS, Float.valueOf(0.0f));
        this.syncedData.register(PARALYZED, false);
        this.syncedData.register(MANG_UUID, "");
        this.syncedData.register(SPRINTING, false);
    }

    @Override
    protected void applyEntityAttributes() {
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.MAX_HEALTH);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ARMOR);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ARMOR_TOUGHNESS);
        this.getAttributeMap().registerAttribute(SWIM_SPEED);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(50.0);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.FLYING_SPEED);
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(110.0);
        this.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED).setBaseValue(0.6f);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.6f);
    }

    @Override
    protected void initEntityAI() {
        this.watchClosestAI = new ToggleableWatchClosestAI(this, EntityPlayer.class, 3.0f, 1.0f);
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAITempt((EntityCreature)this, 0.4, false, new HashSet<Item>(TEMPTATION_ITEMS)));
        this.tasks.addTask(3, new OpenDoorAI(this));
        this.tasks.addTask(5, this.watchClosestAI);
    }

    @Override
    public void addTrackingPlayer(EntityPlayerMP entityPlayerMP) {
        super.addTrackingPlayer(entityPlayerMP);
        this.bossInfo.addPlayer(entityPlayerMP);
    }

    @Override
    public void removeTrackingPlayer(EntityPlayerMP entityPlayerMP) {
        super.removeTrackingPlayer(entityPlayerMP);
        this.bossInfo.removePlayer(entityPlayerMP);
    }

    @Override
    public Vec3d getTargetPosition() {
        if (this.world.isRemote && this.cameraTargetPosition != null) {
            return this.cameraTargetPosition;
        }
        return super.getTargetPosition();
    }

    @Nullable
    public UUID getMangUuid() {
        String string = this.syncedData.get(MANG_UUID);
        try {
            if ("".equals(string)) {
                return null;
            }
        }
        catch (Exception exception) {
            return null;
        }
        try {
            return UUID.fromString(string);
        }
        catch (Exception exception) {
            return null;
        }
    }

    @Nullable
    public ManglelieEntity getManglelie(boolean bl) {
        UUID uUID = this.getMangUuid();
        if (uUID == null) {
            return null;
        }
        GirlEntity girlEntity = bl ? GalathEntity.getGirlByUuidServer(uUID) : GalathEntity.getGirlByUuidClient(uUID);
        if (girlEntity instanceof ManglelieEntity) {
            return (ManglelieEntity)girlEntity;
        }
        return null;
    }

    @Nullable
    public static ManglelieEntity getManglelieFor(GirlEntity girlEntity, boolean bl) {
         if (!(girlEntity instanceof GalathEntity)) {
             return null;
         }

        return ((GalathEntity)girlEntity).getManglelie(bl);
    }

    public void setMangUuid(@Nullable UUID uUID) {
        this.syncedData.set(MANG_UUID, uUID == null ? "" : uUID.toString());
    }

    public void onDesummon() {
        this.despawnRequested = true;
        ManglelieEntity manglelieEntity = this.getManglelie(true);
         if (manglelieEntity != null) {
             manglelieEntity.markDespawned();
         }

    }

    public void backOffRape() {
        SexAction sexAction = this.getCurrentAction();
         if (sexAction != SexAction.RAPE_ON_GOING) {
             return;
         }

        this.currentGalathAction = GalathAction.CHANGE_POSITION;
        this.currentGalathAction.start(this);
        this.setShouldBeAtTargetPos(false);
        this.setCurrentAction(SexAction.FLY);
        EntityPlayer entityPlayer = this.getPartnerPlayer();
         this.setPartnerUuid(null);
         if (entityPlayer != null) {
             ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(true), (EntityPlayerMP)entityPlayer);
         }

        GirlEntity.playSoundForPlayersAround(this, ModSounds.GIRLS_GALATH_DIALOG[0]);
    }

    public Vec3d getSyncedPosition() {
        String[] stringArray = this.syncedData.get(SWORD_ATTACK_START_POS).split("\\|");
        return new Vec3d(Double.parseDouble(stringArray[0]), Double.parseDouble(stringArray[1]), Double.parseDouble(stringArray[2]));
    }

    public void setSwordAttackStartPos(@Nullable Vec3d vec3d) {
        this.syncedData.set(SWORD_ATTACK_START_POS, vec3d.x + "|" + vec3d.y + "|" + vec3d.z);
    }

    public int getSwordAttackTicks() {
        return this.syncedData.get(SWORD_ATTACK_TICKS);
    }

    public void setSwordAttackTicks(int n) {
        this.syncedData.set(SWORD_ATTACK_TICKS, n);
    }

    @Override
    public boolean isNonBoss() {
        return false;
    }

    @Override
    public boolean isWithMang() {
         switch (this.getCurrentAction()) {
             default: {
                 return false;
             }
             case HUG_MANG: 
             case MORNING_BLOWJOB_SLOW: 
             case MORNING_BLOWJOB_FAST: 
             case MORNING_BLOWJOB_CUM: {
                 return true;
             }
         }

    }

    void updateCameraTrail() {
        this.smoothedMotion = new Vec3d(this.motionX, this.motionY, this.motionZ);
        this.lastTickPosition = this.getPositionVector();
        this.predictedPosition = this.getPositionVector().add(this.smoothedMotion);
        this.smoothedMotion = this.smoothedMotion.scale(0.9);
    }

    @Override
    public void onUpdate() {
        boolean bl = this.isOwned();
        if (bl) {
            this.updateGravity();
        } else {
            this.updateWildTick();
        }
        this.updateCameraTrail();
        super.onUpdate();
        if (bl) {
            this.updateOwnedTick();
        } else {
            this.tickOwnedCompanion();
        }
        if (this.world.isRemote) {
            this.updateGiveCoinAction();
        }
    }

    @Override
    public boolean isRegularGirl() {
        return false;
    }

    @SideOnly(value=Side.CLIENT)
    void updateGiveCoinAction() {
        if (this.getCurrentAction() != SexAction.GIVE_COIN) {
            return;
        }
        int n = SexAction.GIVE_COIN.ticksPlaying[1];
        if (n == GIVE_COIN_TICK) {
            ItemGalathCoin.spawnDesummonParticles(Minecraft.getMinecraft().player, this);
        }
        if (n > COIN_FX_START_TICK && n < SWORD_COMBO_WINDOW_TICK) {
            Vec3d vec3d = this.getPositionVector();
            Vec3d vec3d2 = this.getBonePosition("weapon").add(vec3d);
            Vec3d vec3d3 = this.getBonePosition("offhand").add(vec3d);
            MagicParticle.baseScale = 0.5f;
            for (float f = 0.0f; f < 1.0f; f += 0.2f) {
                Vec3d vec3d4 = MathUtil.lerp(vec3d2, vec3d3, (double)f);
                Minecraft.getMinecraft().effectRenderer.addEffect(new MagicParticle(this.world, vec3d4.x, vec3d4.y, vec3d4.z));
            }
        }
    }

    void updateGravity() {
        boolean bl;
        GalathEntity galathEntity;
         galathEntity = this;
         bl = this.getRidingPlayer() != null;

        galathEntity.setNoGravity(bl);
    }

    void updateOwnedTick() {
        if (!this.isInWater() && !this.hasNoGravity() && this.motionY < 0.0 && this.getCurrentAction() != SexAction.MASTERBATE) {
            this.motionY *= (double)0.4f;
        }
         this.syncYawToRidingPlayer();
         this.updateCameraAngles();
         this.updateLookAtMaster();
         this.updateFlightBoost();
         this.updateToplessState();
         this.updateCorruptCumAction();
         this.finishRapeCum();
         if (this.getAttackTarget() == null) {
             this.swordAttackActive = false;
         }

    }

    void finishRapeCum() {
         if (this.world.isRemote) {
             return;
         }

         if (this.getCurrentAction() != SexAction.RAPE_CUM) {
             return;
         }

         if (SexAction.RAPE_CUM.ticksPlaying[0] < 28) {
             return;
         }

        this.setShouldBeAtTargetPos(false);
        this.setCurrentAction(SexAction.NULL);
        EntityPlayer entityPlayer = this.getPartnerPlayer();
         this.setPartnerUuid(null);
         if (entityPlayer == null) {
             return;
         }

        entityPlayer.setPositionAndUpdate(entityPlayer.posX, Math.ceil(entityPlayer.posY) + 1.0, entityPlayer.posZ);
        ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(true), (EntityPlayerMP)entityPlayer);
    }

    void updateCorruptCumAction() {
         if (this.world.isRemote) {
             return;
         }

         if (this.getCurrentAction() != SexAction.CORRUPT_CUM) {
             return;
         }

         if (SexAction.CORRUPT_CUM.ticksPlaying[0] < 30) {
             return;
         }

        this.setShouldBeAtTargetPos(false);
        this.setCurrentAction(SexAction.NULL);
        EntityPlayer entityPlayer = this.getPartnerPlayer();
         this.setPartnerUuid(null);
         if (entityPlayer == null) {
             return;
         }

        entityPlayer.setPositionAndUpdate(entityPlayer.posX, Math.ceil(entityPlayer.posY) + 1.0, entityPlayer.posZ);
        ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(true), (EntityPlayerMP)entityPlayer);
    }

    static boolean isValidGalathSpawnPos(BlockPos blockPos, World world) {
        for (BlockPos object : GalathSpawnListData.galathSpawnPositions) {
            if (Math.sqrt(blockPos.distanceSq(object)) < 1000.0) {
                return false;
            }
        }
        try {
            for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
                if (girlEntity.world.isRemote) {
                    continue;
                }
                if (!(girlEntity instanceof GalathEntity)) {
                    continue;
                }
                if (girlEntity.isDead) {
                    continue;
                }
                if (girlEntity.getDistanceSq(blockPos) < 1000000.0) {
                    return false;
                }
            }
        }
        catch (ConcurrentModificationException concurrentModificationException) {
            // BUG (suspected): CME swallowed by ZKM; GirlEntity.getAllGirls() is a shared live list, so the proximity scan can silently abort.
        }
        for (int n = blockPos.getY(); (float)n < 15.0f + (float)blockPos.getY(); ++n) {
            if (world.getBlockState(new BlockPos(blockPos.getX(), n, blockPos.getZ())).getBlock() != Blocks.AIR) {
                return false;
            }
        }
        for (int n = blockPos.getY(); (float)n > (float)blockPos.getY() - 5.0f; --n) {
            if (world.getBlockState(new BlockPos(blockPos.getX(), n, blockPos.getZ())).getBlock() instanceof BlockLiquid) {
                return false;
            }
        }
        return true;
    }

    void updateFlightBoost() {
        EntityPlayer entityPlayer = this.getRidingPlayer();
        SexAction sexAction = this.getCurrentAction();
        if (entityPlayer == null) {
            return;
        }
        if (sexAction != SexAction.BOOST) {
            return;
        }
        int i = ThreadSideDetector.isServerThread() ? 0 : 1;
        if (sexAction.ticksPlaying[i] < 13) {
            return;
        }
        if (sexAction.ticksPlaying[i] == 13) {
            this.flightBoostSpeed = BOOST_LAUNCH_SPEED;
        }
        Vec3d vec3d = entityPlayer.getLook(0.0f).normalize();
        this.motionX = vec3d.x * (double)this.flightBoostSpeed;
        this.motionY = vec3d.y * (double)this.flightBoostSpeed;
        this.motionZ = vec3d.z * (double)this.flightBoostSpeed;
        this.flightBoostSpeed *= BOOST_DECAY_FACTOR;
    }

    void updateWildTick() {
        this.updateGravityState();
        this.updateBossBarPercent();
        this.updateAttackActionTicks();
    }

    void tickOwnedCompanion() {
         GalathEntity.getSwordSlashFactor(this, 0.0f);
         this.updateEnergyBallHitBoxes();
         this.updateCameraAngles();
         this.spawnSwordTrailParticles();
         this.resetSwordAttackState();
         this.updateKnockOutStandUpMotion();
         this.updateToplessState();
         this.startGiveCoin();
         if (this.world.isRemote) {
             this.detectCorruptIntro();
         }

    }

    void startGiveCoin() {
         if (this.world.isRemote) {
             return;
         }

         if (this.getCurrentAction() != SexAction.CORRUPT_CUM) {
             return;
         }

         if (SexAction.CORRUPT_CUM.ticksPlaying[0] >= 30) {
             this.setCurrentAction(SexAction.GIVE_COIN);
         }

    }

    void updateToplessState() {
         if (this.syncedData.get(GalathEntity.PARALYZED).booleanValue()) {
             this.topless = true;
             return;
         }

        switch (this.getCurrentAction()) {
            case RAPE_INTRO:
            case RAPE_ON_GOING:
            case RAPE_CUM:
            case RAPE_CHARGE:
            case RAPE_CUM_IDLE:
            case CORRUPT_SLOW:
            case CORRUPT_FAST:
            case CORRUPT_CUM:
            case MASTERBATE: {
                this.topless = true;
                return;
            }
            case RAPE_PREPARE: {
                return;
            }
            default: {
                this.topless = false;
            }
        }
    }

    @Override
    public boolean shouldShowPlayer() {
         if (this.getCurrentAction() != SexAction.CORRUPT_INTRO) {
             return false;
         }

        return this.corruptIntroActive;
    }

    void updateKnockOutStandUpMotion() {
         if (!this.world.isRemote) {
             return;
         }

         if (this.getCurrentAction() == SexAction.KNOCK_OUT_STAND_UP) {
             return;
         }

        this.wingsVisible = true;
    }

    void updateBossBarPercent() {
        this.bossInfo.setPercent(this.getHealth() / this.getMaxHealth());
    }

    void updateGravityState() {
        if (this.syncedData.get(KNOCKED_OUT).booleanValue()) {
            return;
        }
        this.setNoGravity(this.getAttackTarget() != null);
    }

    void resetSwordAttackState() {
         if (this.getCurrentAction() != SexAction.ATTACK_SWORD) {
             this.swordAttackActive = false;
             this.swordTrailActive = false;
         }

    }

    @Override
    protected void collideWithNearbyEntities() {
    }

    @Override
    public void addPotionEffect(PotionEffect potionEffect) {
    }

    void spawnSwordTrailParticles() {
        if (!this.world.isRemote) {
            return;
        }
        if (!this.swordTrailActive) {
            return;
        }
        Vec3d vec3d = this.getPositionVector();
        Vec3d vec3d2 = this.getBonePosition("weaponStart").add(vec3d);
        Vec3d vec3d3 = this.getBonePosition("weaponEnd").add(vec3d);
        float f = 0.1f;
        Random random = this.getRNG();
        for (float f2 = 0.0f; f2 < 1.0f; f2 += f) {
            Vec3d vec3d4 = MathUtil.lerp(vec3d2, vec3d3, (double)f2);
            for (int n = 0; n < 3; ++n) {
                double d6 = vec3d4.x + random.nextDouble() * (double)ENERGY_BALL_PARTICLE_OFFSET * (double)(random.nextBoolean() ? 1 : -1);
                double d3 = vec3d4.y + random.nextDouble() * (double)ENERGY_BALL_PARTICLE_OFFSET * (double)(random.nextBoolean() ? 1 : -1);
                double d2 = vec3d4.z + random.nextDouble() * (double)ENERGY_BALL_PARTICLE_OFFSET * (double)(random.nextBoolean() ? 1 : -1);
                this.world.spawnParticle(EnumParticleTypes.DRAGON_BREATH, d6, d3, d2, 0.0, 0.0, 0.0, new int[0]);
            }
        }
        for (int n = 0; n < 3; ++n) {
            // NOTE: X jitter applies the random sign twice (two coin flips) — original behaviour kept to preserve RNG consumption.
            double d14 = vec3d3.x + random.nextDouble() * (double)ENERGY_BALL_PARTICLE_OFFSET * (double)(random.nextBoolean() ? 1 : -1) * (double)(random.nextBoolean() ? 1 : -1);
            double d11 = vec3d3.y + random.nextDouble() * (double)ENERGY_BALL_PARTICLE_OFFSET * (double)(random.nextBoolean() ? 1 : -1);
            double d10 = vec3d3.z + random.nextDouble() * (double)ENERGY_BALL_PARTICLE_OFFSET * (double)(random.nextBoolean() ? 1 : -1);
            this.world.spawnParticle(EnumParticleTypes.DRAGON_BREATH, d14, d11, d10, 0.0, 0.0, 0.0, new int[0]);
        }
    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public void resetControllerTickOffset() {
         if (this.getCurrentAction() == SexAction.GALATH_DE_SUMMON) {
             return;
         }

        this.actionController.tickOffset = 0.0;
    }

    @Override
    public String getChatName() {
        EntityPlayer entityPlayer = this.getMasterPlayer();
         if (entityPlayer == null) {
             return super.getChatName();
         }

        return String.format("%s %s[%s]", new Object[]{super.getChatName(), TextFormatting.DARK_PURPLE, entityPlayer.getName()});
    }

    void updateEnergyBallHitBoxes() {
        Vec3d vec3d;
        Vec3d vec3d2;
        Vec3d vec3d3;
        Vec3d vec3d4;
         this.rightEnergyBallHitBox.enabled = false;
         this.energyBallHitBox.enabled = false;
         if ((float)this.attackActionTicks < 9.0f) {
             return;
         }

         if ((float)this.attackActionTicks > 30.0f) {
             return;
         }

        this.rightEnergyBallHitBox.enabled = true;
        this.energyBallHitBox.enabled = true;
        boolean bl = this.syncedData.get(MIRROR_SUMMON_ANIM);
         vec3d4 = this.getPositionVector();
         vec3d3 = bl ? VectorUtil.rotate180Y(RIGHT_ENERGY_BALL_OFFSET) : RIGHT_ENERGY_BALL_OFFSET;

        Vec3d vec3d5 = vec3d4.add(VectorUtil.rotateYaw(vec3d3, 180.0f + this.renderYawOffset));
         vec3d2 = this.getPositionVector();
         vec3d = bl ? VectorUtil.rotate180Y(LEFT_ENERGY_BALL_OFFSET) : LEFT_ENERGY_BALL_OFFSET;

        Vec3d vec3d6 = vec3d2.add(VectorUtil.rotateYaw(vec3d, 180.0f + this.renderYawOffset));
        this.rightEnergyBallHitBox.setLocationAndAngles(vec3d5.x, vec3d5.y, vec3d5.z, this.renderYawOffset, 0.0f);
        this.energyBallHitBox.setLocationAndAngles(vec3d6.x, vec3d6.y, vec3d6.z, this.renderYawOffset, 0.0f);
        this.rightEnergyBallHitBox.onUpdate();
        this.energyBallHitBox.onUpdate();
    }

    void updateAttackActionTicks() {
         if (this.getCurrentAction() != SexAction.SUMMON_SKELETON) {
             this.attackActionTicks = 0;
             return;
         }

         if (this.attackActionTicks++ > 45) {
             this.attackActionTicks = 0;
         }

    }

    @Override
    public CameraAngles getCameraAngles() {
        return new CameraAngles(this.girlCamPitch, this.girlCamYaw, this.prevGirlCamPitch, this.prevGirlCamYaw);
    }

    void updateCameraAngles() {
        this.prevGirlCamPitch = this.girlCamPitch;
        this.prevGirlCamYaw = this.girlCamYaw;
        Vec3d vec3d = this.predictedPosition.subtract(this.lastTickPosition);
        Vec3d vec3d2 = VectorUtil.rotateYaw(vec3d, this.renderYawOffset + 180.0f);
        this.girlCamPitch = AngleUtil.toRadians(MiscUtil.clamp(vec3d2.z * 40.0, -50.0, 50.0));
        this.girlCamYaw = AngleUtil.toRadians(MiscUtil.clamp(vec3d2.x * 40.0, -50.0, 50.0));
    }

    public void startKnockOutFly(Vec3d vec3d) {
        if (this.syncedData.get(KNOCKED_OUT).booleanValue()) {
            return;
        }
        this.syncedData.set(KNOCKED_OUT, true);
        if (this.currentGalathAction != null) {
            this.currentGalathAction.stop(this);
        }
        this.currentGalathAction = null;
        Vec3d vec3d3 = this.getPositionVector();
        Random random = this.getRNG();
        Vec3d vec3d4 = vec3d == null ? new Vec3d(random.nextDouble(), random.nextDouble(), random.nextDouble()).normalize() : vec3d3.subtract(vec3d).normalize();
        this.setVelocity(vec3d4.x * KNOCK_OUT_LAUNCH_SPEED, KNOCK_OUT_LAUNCH_SPEED, vec3d4.z * KNOCK_OUT_LAUNCH_SPEED);
        this.setCurrentAction(SexAction.KNOCK_OUT_FLY);
        this.setNoGravity(false);
        this.noClip = false;
        this.getNavigator().clearPath();
        GalathEntity.playRandomSoundForPlayersAround(this, ModSounds.GIRLS_GALATH_AAA, true);
    }

    void paralyzeGalath(Entity entity) {
        // BUG (suspected): the killer parameter is discarded; startKnockOutFly(null) launches her in a random direction instead of away from the killer.
        GirlEntity.sendMessageToPlayersAround(this, TextFormatting.YELLOW + "Galath is paralyzed! Now it's time to corrupt her");
        GirlEntity.sendMessageToPlayersAround(this, TextFormatting.GRAY + "(Walk to her and right click her)");
        ModNetwork.network.sendToAllTracking((IMessage)new SpawnEnergyBallParticlesPacket(this.getPositionVector(), true), (Entity)this);
        this.startKnockOutFly(null);
        this.syncedData.set(PARALYZED, true);
    }

    @Override
    public void updateAITasks() {
        if (this.despawned) {
            GalathOwnershipData.despawnGalath(this);
            return;
        }
        this.applyStaticCustomModel();
        super.updateAITasks();
        this.watchClosestAI.enabled = this.isIdle();
        if (this.isOwned()) {
            this.hideBossBarAndRelease();
        } else {
            this.updateWildAI();
        }
    }

    void applyStaticCustomModel() {
         if (this.customModelLoaded) {
             return;
         }

        this.setCustomModel(StaticCustomModelData.getModelCode(this));
        this.customModelLoaded = true;
    }

    boolean isIdle() {
         if (this.getCurrentAction() != SexAction.NULL) {
             return false;
         }

         if (Math.abs(this.motionX) + Math.abs(this.motionZ) > 0.01) {
             return false;
         }

        return true;
    }

    void updateLookAtMaster() {
         if (!this.world.isRemote) {
             return;
         }

         if (this.getRidingPlayer() != null) {
             return;
         }

        EntityPlayer entityPlayer = this.getMasterPlayer();
         if (entityPlayer == null) {
             return;
         }

        this.lookAtPlayer(entityPlayer);
    }

    void lookAtPlayer(EntityPlayer entityPlayer) {
        PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(entityPlayer.getPersistentID());
        Vec3d vec3d = new Vec3d(entityPlayer.posX, entityPlayer.posY + (double)(playerGirlEntity == null ? entityPlayer.eyeHeight : playerGirlEntity.getEyeHeight()), entityPlayer.posZ);
        Vec3d vec3d2 = new Vec3d(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
        double d = vec3d2.distanceTo(vec3d);
        double d2 = vec3d.y - vec3d2.y;
        // BUG (suspected): uses sin() where asin() is expected for a pitch angle, and divides by d==0 (NaN) if the two eye positions coincide.
        this.rotationPitch = (float)(-(Math.sin(d2 / d) * 57.29577951308232));
    }

    void hideBossBarAndRelease() {
        this.bossInfo.setVisible(false);
        if (!GalathOwnershipData.isMasterNearby(this)) {
            GalathOwnershipData.despawnGalath(this);
            return;
        }
        if (this.getRidingPlayer() != null) {
            this.stopActionAndResetWander();
            return;
        }
        this.validateDaughterLink();
        if (this.getMangUuid() == null) {
            this.updateManglelieInteractions();
        } else {
            this.updateCompanionAI();
        }
    }

    void validateDaughterLink() {
         if (!GalathOwnershipData.hasManglelie(GalathOwnershipData.getMasterUuid(this))) {
             return;
         }

        boolean bl = this.trySpawnManglelie();
         if (bl) {
             Main.LOGGER.warn("mommy thinks she got no daughter but she actually does have one. Failsafe called. Hopefully its fixed");
         }

    }

    void updateCompanionAI() {
         if (this.tryFollowMaster()) {
             return;
         }

        this.syncedData.set(SPRINTING, false);
        this.updateActionSelection();
    }

    boolean tryFollowMaster() {
        UUID uUID = GalathOwnershipData.getMasterUuid(this);
        if (uUID == null) {
            return false;
        }
        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(uUID);
        if (entityPlayer == null) {
            return false;
        }
        BlockPos blockPos = entityPlayer.getPosition();
        if (!this.hasReachedActionPosition(blockPos)) {
            return false;
        }
        if (this.currentGalathAction != null) {
            this.currentGalathAction.stop(this);
            this.currentGalathAction = null;
        }
        float f = this.getDistance(entityPlayer);
        PathNavigate pathNavigate = this.getNavigator();
        if (f < FOLLOW_STOP_DISTANCE) {
            pathNavigate.clearPath();
            return false;
        }
        if (f > FOLLOW_TELEPORT_DISTANCE) {
            pathNavigate.clearPath();
            this.teleportNearPlayer(entityPlayer);
            return true;
        }
        if (PathUtils.getPathTarget(this.walkPath).distanceSq(blockPos) > 16.0) {
            if (!this.onGround) {
                return true;
            }
            this.walkPath = this.getPathToPlayer(entityPlayer, blockPos);
            if (this.walkPath != null) {
                pathNavigate.setPath(this.walkPath, 1.0);
            } else {
                this.teleportNearPlayer(entityPlayer);
            }
        }
        if (this.walkPath == null || this.walkPath.isFinished()) {
            return false;
        }
        boolean flag = entityPlayer.isSprinting() || this.getDistance(entityPlayer) > 7.0f;
        double d2 = flag ? FOLLOW_SPRINT_SPEED : 0.5;
        d2 += Math.floor(f / 5.0f) * FOLLOW_SPEED_PER_BLOCK;
        if (this.isInWater()) {
            d2 *= 60.0;
        }
        pathNavigate.setSpeed(d2);
        this.syncedData.set(SPRINTING, flag);
        this.setCurrentAction(null);
        return true;
    }

    boolean hasReachedActionPosition(BlockPos blockPos) {
        if (this.currentGalathAction == null) {
            return true;
        }
        BlockPos blockPos2 = this.getPosition();
        // BUGFIX (R-c1): Z-delta was missing (X summed twice — copy-paste typo in Manhattan-distance gate).
        int n = Math.abs(blockPos.getX() - blockPos2.getX()) + Math.abs(blockPos.getZ() - blockPos2.getZ());
        return n > 16;
    }

    protected void teleportNearPlayer(EntityPlayer entityPlayer) {
        BlockPos blockPos;
        int n = 0;
        do {
            blockPos = entityPlayer.getPosition().add(ModConstants.RANDOM.nextInt(4), 0, ModConstants.RANDOM.nextInt(4));
        } while (++n < 20 && !this.attemptTeleport(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
         if (n >= 20) {
             this.setPosition(entityPlayer.posX, entityPlayer.posY, entityPlayer.posZ);
         }

        this.motionX = 0.0;
        this.motionY = 0.0;
        this.motionZ = 0.0;
    }

    @Nullable
    Path getPathToPlayer(EntityPlayer entityPlayer, BlockPos blockPos) {
        PathNavigate pathNavigate = this.getNavigator();
        return pathNavigate.getPathToEntityLiving(entityPlayer);
    }

    void updateManglelieInteractions() {
        this.tryAdoptManglelie();
        this.tryWander();
    }

    void stopActionAndResetWander() {
         this.wanderDestination = null;
         this.wanderIdleTicks = 0;
         if (this.currentGalathAction != null) {
             this.currentGalathAction.stop(this);
             this.currentGalathAction = null;
         }

    }

    void tryAdoptManglelie() {
        if (!this.onGround) {
            return;
        }
        if (this.getMangUuid() != null) {
            return;
        }
        if (this.getCurrentAction() == SexAction.HUG_MANG) {
            return;
        }
        if (GalathOwnershipData.hasManglelie(GalathOwnershipData.getMasterUuid(this.getGirlUuid()))) {
            return;
        }
        BlockPos blockPos = this.getPosition();
        BlockPos blockPos2 = blockPos.add(-15.0, -15.0, -15.0);
        BlockPos blockPos3 = blockPos.add(15.0, 15.0, 15.0);
        AxisAlignedBB axisAlignedBB = new AxisAlignedBB(blockPos2, blockPos3);
        List<ManglelieEntity> list = this.world.getEntitiesWithinAABB(ManglelieEntity.class, axisAlignedBB);
        Entity entity = null;
        for (ManglelieEntity object2 : list) {
            if (object2.isDead) {
                continue;
            }
            if (object2.getMommy(true) != null) {
                continue;
            }
            entity = object2;
            break;
        }
        if (entity == null) {
            if (this.getCurrentAction() == SexAction.RUN) {
                this.setCurrentAction(null);
                this.getNavigator().clearPath();
            }
            return;
        }
        this.pathNavigator = this.getNavigator();
        if (entity.getDistance(this) <= 3.65f) {
            this.pathNavigator.clearPath();
            this.setCurrentAction(SexAction.HUG_MANG);
            this.motionX = 0.0;
            this.motionY = 0.0;
            this.motionZ = 0.0;
            this.setTargetPosition(this.getPositionVector());
            this.setShouldBeAtTargetPos(true);
            this.setMangUuid(((GirlEntity)entity).getGirlUuid());
            ((ManglelieEntity)entity).setMommyUuid(this.getGirlUuid());
            ((ManglelieEntity)entity).setCurrentAction(SexAction.RIDE_MOMMY_HEAD);
            GalathOwnershipData.registerManglelieOwner(this.getGirlUuid());
            return;
        }
        Vec3d vec3d = this.getPositionVector();
        Vec3d vec3d2 = entity.getPositionVector();
        Vec3d vec3d3 = vec3d2.subtract(vec3d);
        float f = (float)AngleUtil.toDegrees(Math.atan2(vec3d3.z, vec3d3.x)) - 90.0f;
        this.setSyncedYaw(f);
        this.pathNavigator.clearPath();
        this.pathNavigator.tryMoveToEntityLiving(entity, 0.65f);
        this.setCurrentAction(SexAction.RUN);
    }

    void tryWander() {
        SexAction sexAction = this.getCurrentAction();
        if (sexAction == SexAction.RUN) {
            return;
        }
        if (sexAction == SexAction.HUG_MANG) {
            return;
        }
        if (this.shouldBeAtTargetPos() || sexAction == SexAction.MASTERBATE) {
            this.getNavigator().clearPath();
            return;
        }
        EntityPlayer entityPlayer = this.world.getClosestPlayerToEntity(this, 15.0);
        if (this.hasMaster() && entityPlayer != null && entityPlayer.getDistance(this) < 2.0f && entityPlayer.getPersistentID().equals(this.getMasterUuid())) {
            this.getNavigator().clearPath();
            return;
        }
        if (this.wanderDestination == null
                || this.getDistance(this.wanderDestination.getX(), this.wanderDestination.getY(), this.wanderDestination.getZ()) > this.getWanderLeashRange()
                || this.wanderIdleTicks > WANDER_TIMEOUT_TICKS) {
            int i6 = this.getRNG().nextBoolean() ? 1 : -1;
            int i7 = i6 * this.getRNG().nextInt(POSITION_SCAN_RADIUS);
            int i = this.getRNG().nextBoolean() ? 1 : -1;
            int i8 = i * this.getRNG().nextInt(POSITION_SCAN_RADIUS);
            int n = this.world.provider.getDimensionType() == DimensionType.NETHER ? (int)Math.ceil(this.posY) : WorldUtil.findGroundHeight(this.world, this.getPosition().getX() + i7, this.getPosition().getZ() + i8);
            this.wanderDestination = new BlockPos(this.getPosition().getX() + i7, n, this.getPosition().getZ() + i8);
            this.wanderIdleTicks = 0;
        }
        if (Math.sqrt(this.wanderDestination.distanceSq(this.getPosition())) > 2.0) {
            this.getNavigator().tryMoveToXYZ(this.wanderDestination.getX(), this.wanderDestination.getY(), this.wanderDestination.getZ(), 0.35f);
            this.updatePathMotion();
            return;
        }
        ++this.wanderIdleTicks;
    }

    BlockPos getOwnerPosition() {
        UUID uUID = GalathOwnershipData.getMasterUuid(this);
         if (uUID == null) {
             return BlockPos.ORIGIN;
         }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             return BlockPos.ORIGIN;
         }

        return entityPlayer.getPosition();
    }

    double getWanderLeashRange() {
        return Math.sqrt(1800.0);
    }

    @Nullable
    public EntityPlayer getRidingPlayer() {
        List<Entity> list = this.getPassengers();
         if (list.isEmpty()) {
             return null;
         }

         if (list.get(0) instanceof EntityPlayer) {
             return (EntityPlayer)list.get(0);
         }

        return null;
    }

    @Nullable
    public UUID getRidingPlayerUuid() {
        EntityPlayer entityPlayer = this.getRidingPlayer();
         if (entityPlayer == null) {
             return null;
         }

        return entityPlayer.getPersistentID();
    }

    @Override
    public void setCustomName(String string) {
        super.setCustomName(string);
        UUID uUID = this.getMasterUuid();
         if (uUID == null) {
             return;
         }

        CustomGirlNameData.setName(uUID, CharacterType.GALATH, string);
    }

    public void applyRiderVelocity(Vec3d vec3d) {
        this.motionX += vec3d.x;
        this.motionZ += vec3d.z;
        this.motionY = vec3d.y / 2.0;
    }

    public void cancelRape() {
        this.setPartnerUuid(null);
        this.setCurrentAction(null);
    }

    void syncYawToRidingPlayer() {
        EntityPlayer entityPlayer = this.getRidingPlayer();
         if (entityPlayer == null) {
             return;
         }

        this.prevRenderYawOffset = entityPlayer.prevRotationYawHead;
        this.renderYawOffset = entityPlayer.rotationYawHead;
    }

    void updateWildAI() {
        this.bossInfo.setVisible(true);
        this.updateActionSelection();
        this.updateWanderAI();
    }

    void updateActionSelection() {
         if (SexAction.isGirlDoingAny(this, SexAction.MASTERBATE, SexAction.HUG_MANG)) {
             return;
         }

         if (this.getPartnerUuid() != null) {
             return;
         }

        this.updateOwnedAttackTargeting();
        this.updateAttackTargetScan();
        this.selectNextPhase();
        this.tickCurrentAction();
        this.updateChangePositionPhase();
        this.updateKnockOutFly();
        this.stopKnockOutMotion();
        this.updateKnockOutGround();
        this.updateKnockOutStandUpTicks();
        this.removeDeadSkeletons();
        this.updateSkeletonTargets();
        this.commandSkeletonsWhileKnockedOut();
        this.skeletonsAttackTarget();
        this.updateWildGalath();
    }

    void updateOwnedAttackTargeting() {
         if (!this.isOwned()) {
             return;
         }

         if (this.getAttackTarget() != null) {
             return;
         }

        int n = this.syncedData.get(ATTACK_TARGET_ID);
         if (n == -1) {
             return;
         }

         if (this.currentGalathAction != null) {
             this.currentGalathAction.stop(this);
         }

        this.currentGalathAction = null;
        this.setCurrentAction(SexAction.NULL);
    }

    void updateWanderAI() {
         if (this.getAttackTarget() != null) {
             this.wanderDestination = null;
             this.wanderIdleTicks = 0;
             return;
         }

         if (this.syncedData.get(PARALYZED).booleanValue()) {
             return;
         }

         if (this.syncedData.get(KNOCKED_OUT).booleanValue()) {
             return;
         }

        this.tryWander();
    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        SexAction sexAction2 = this.getCurrentAction();
        if (sexAction2 == SexAction.GALATH_DE_SUMMON) {
            return;
        }
        // Cum actions are terminal; block switching back into their slow/fast variants.
        if (sexAction2 == SexAction.CORRUPT_CUM && (sexAction == SexAction.CORRUPT_FAST || sexAction == SexAction.CORRUPT_SLOW)) {
            return;
        }
        if (sexAction2 == SexAction.RAPE_CUM && sexAction == SexAction.RAPE_ON_GOING) {
            return;
        }
        if (sexAction2 == SexAction.MORNING_BLOWJOB_CUM && (sexAction == SexAction.MORNING_BLOWJOB_SLOW || sexAction == SexAction.MORNING_BLOWJOB_FAST)) {
            return;
        }
        if (!this.world.isRemote && SexAction.isAnyOf(sexAction2, SexAction.CORRUPT_CUM, SexAction.RAPE_CUM, SexAction.MORNING_BLOWJOB_CUM)) {
            GalathOwnershipData.setLastCumDosageTime(this.getPartnerUuid(), this.world.getTotalWorldTime());
        }
        if (sexAction == SexAction.CORRUPT_SLOW) {
            this.corruptIntroDone = false;
            if (sexAction2 == SexAction.CORRUPT_INTRO) {
                this.positionPlayerBeside(false);
            }
        }
        if (this.isOwned() && sexAction2 == SexAction.NULL) {
            this.positionPlayerBeside(true);
        }
        if (sexAction2 == SexAction.GIVE_COIN && sexAction == SexAction.NULL && !this.world.isRemote) {
            this.giveCoinToPlayer();
        }
        if (sexAction2 == SexAction.HUG_MANG && sexAction == SexAction.NULL) {
            this.endManglelieHug();
        }
        if (sexAction2 == SexAction.MORNING_BLOWJOB_CUM && sexAction == SexAction.NULL) {
            this.resetInteraction();
        }
        super.setCurrentAction(sexAction);
    }

    void resetInteraction() {
        EntityPlayer entityPlayer = this.getPartnerPlayer();
         if (entityPlayer != null) {
             ResetGirlPacket.Handler.resetPlayer((EntityPlayerMP)entityPlayer);
         }

        ResetGirlPacket.Handler.resetGirl(this);
    }

    void endManglelieHug() {
        this.setShouldBeAtTargetPos(false);
        ManglelieEntity manglelieEntity = this.getManglelie(true);
         if (manglelieEntity == null) {
             return;
         }

        manglelieEntity.setRidingMommy(true);
    }

    void giveCoinToPlayer() {
        EntityPlayer entityPlayer = this.getPartnerPlayer();
         if (entityPlayer == null) {
             return;
         }

        ItemStack itemStack = entityPlayer.getHeldItemMainhand();
         entityPlayer.setHeldItem(EnumHand.MAIN_HAND, new ItemStack(ItemGalathCoin.INSTANCE));
         if (!itemStack.isEmpty()) {
             entityPlayer.inventory.addItemStackToInventory(itemStack);
         }

        ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(true), (EntityPlayerMP)entityPlayer);
        this.setPartnerUuid(null);
        this.setAttackTarget(null);
        entityPlayer.sendMessage(new TextComponentString(TextFormatting.GRAY + "Defeating a succubus makes her accept the victor as her master, granting him a coin to which her soul is bound. Using the coin summons her, offering services on demand. If her master uses the coin on her or goes too far, she returns to the coin"));
        GalathOwnershipData.despawnGalath(this);
        entityPlayer.setPositionAndUpdate(entityPlayer.posX, Math.ceil(entityPlayer.posY) + 1.0, entityPlayer.posZ);
    }

    @SideOnly(value=Side.CLIENT)
    void detectCorruptIntro() {
        SexAction sexAction = this.getCurrentAction();
        if (this.lastSexAction == SexAction.CORRUPT_INTRO || sexAction != SexAction.CORRUPT_INTRO) {
            this.lastSexAction = sexAction;
            return;
        }
        EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
        if (!entityPlayerSP.getPersistentID().equals(this.getPartnerUuid())) {
            this.lastSexAction = sexAction;
            return;
        }
        float f2 = this.isOwned() ? 0.0f : this.getSyncedYaw().floatValue() + 180.0f;
        entityPlayerSP.rotationYaw = f2;
        entityPlayerSP.prevRotationYaw = f2;
        entityPlayerSP.rotationPitch = 80.0f;
        entityPlayerSP.prevRotationPitch = 80.0f;
        this.lastSexAction = sexAction;
    }

    void positionPlayerBeside(boolean bl) {
        EntityPlayer entityPlayer = this.getPartnerPlayer();
         if (entityPlayer == null) {
             return;
         }

        Vec3d vec3d = bl ? new Vec3d(-0.5, 0.5f - entityPlayer.getEyeHeight(), 0.4f).add(this.getTargetPosition()) : VectorUtil.rotateYaw(new Vec3d(0.5, 0.5f - entityPlayer.getEyeHeight(), 0.4f), this.getSyncedYaw().floatValue()).add(this.getTargetPosition());
        entityPlayer.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public float getRenderScale() {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.gameSettings.thirdPersonView != 0) {
            return 1.0f;
        }
        switch (this.getCurrentAction()) {
            case CORRUPT_SLOW:
            case CORRUPT_FAST:
            case CORRUPT_CUM: {
                return 0.5f;
            }
            case CORRUPT_INTRO: {
                return this.corruptIntroActive ? 0.5f : 1.0f;
            }
            default: {
                return 1.0f;
            }
        }
    }

    @Override
    protected boolean shouldPersistCustomModel() {
        return false;
    }

    public boolean trySpawnManglelie() {
         if (this.getManglelie(true) != null) {
             return false;
         }

        ManglelieEntity manglelieEntity = new ManglelieEntity(this.world);
        this.setMangUuid(manglelieEntity.getGirlUuid());
        manglelieEntity.setMommyUuid(this.getGirlUuid());
        manglelieEntity.setRidingMommy(true);
        manglelieEntity.setCurrentAction(SexAction.RIDE_MOMMY_HEAD);
        manglelieEntity.setPositionAndUpdate(this.posX, this.posY, this.posZ);
        this.world.spawnEntity(manglelieEntity);
        return true;
    }

    void updateWildGalath() {
         if (this.isOwned()) {
             return;
         }

        SexAction sexAction = this.getCurrentAction();
         if (sexAction != SexAction.RAPE_CUM) {
             this.rapeExecuteTimer = 0;
             return;
         }

        EntityPlayer entityPlayer = this.getPartnerPlayer();
         if (entityPlayer == null) {
             this.rapeExecuteTimer = 0;
             return;
         }

         if (++this.rapeExecuteTimer != 15) {
             return;
         }

        // BUG (suspected): hardcoded 2.1474836E9f ("instant kill") instead of the EXECUTE_DAMAGE constant (1000.0f, currently unused); intent unclear, left as-is.
        entityPlayer.attackEntityFrom(new SuccubusDrainDamageSource(this), 2.1474836E9f);
    }

    void skeletonsAttackTarget() {
        EntityLivingBase entityLivingBase = this.getAttackTarget();
         if (entityLivingBase == null) {
             return;
         }

        for (EntityWitherSkeleton entityWitherSkeleton : this.summonedSkeletons) {
             if (entityWitherSkeleton.isDead) {
                 continue;
             }

             if (entityLivingBase.getDistance(entityWitherSkeleton) < 15.0f) {
                 continue;
             }

            ModNetwork.network.sendToAllTracking((IMessage)new SpawnEnergyBallParticlesPacket(entityWitherSkeleton.getPositionVector(), true), (Entity)this);
            entityWitherSkeleton.setDead();
            this.world.removeEntity(entityWitherSkeleton);
        }
    }

    void commandSkeletonsWhileKnockedOut() {
         if (!this.syncedData.get(KNOCKED_OUT).booleanValue()) {
             return;
         }

        for (EntityWitherSkeleton entityWitherSkeleton : this.summonedSkeletons) {
             if (entityWitherSkeleton.isDead) {
                 continue;
             }

            ModNetwork.network.sendToAllTracking((IMessage)new SpawnEnergyBallParticlesPacket(entityWitherSkeleton.getPositionVector(), true), (Entity)this);
            entityWitherSkeleton.setDead();
            this.world.removeEntity(entityWitherSkeleton);
        }
        this.summonedSkeletons.clear();
    }

    public static void resumeControlledFlight(EntityPlayer entityPlayer) {
        GirlEntity girlEntity = GirlEntity.getGirlByUuidServer(GalathOwnershipData.getGalathUuid(entityPlayer));
         if (girlEntity == null) {
             return;
         }

         if (girlEntity.equals(entityPlayer.getRidingEntity())) {
             girlEntity.setPartnerUuid(entityPlayer.getPersistentID());
             girlEntity.setCurrentAction(SexAction.CONTROLLED_FLIGHT);
         }

    }

    void updateSkeletonTargets() {
        for (EntityWitherSkeleton entityWitherSkeleton : this.summonedSkeletons) {
             if (entityWitherSkeleton.isDead) {
                 continue;
             }

             if (entityWitherSkeleton.ticksExisted % 10 != 0) {
                 continue;
             }

            ((WorldServer)this.world).getEntityTracker().sendToTracking(entityWitherSkeleton, new SPacketParticles(EnumParticleTypes.DRAGON_BREATH, false, (float)entityWitherSkeleton.posX, (float)entityWitherSkeleton.posY, (float)entityWitherSkeleton.posZ, 0.2f * (float)MiscUtil.randomSign(), entityWitherSkeleton.getEyeHeight() / 2.0f, 0.2f * (float)MiscUtil.randomSign(), 0.0f, 5, new int[0]));
        }
    }

    void removeDeadSkeletons() {
        ArrayList<EntityWitherSkeleton> arrayList = new ArrayList<EntityWitherSkeleton>();
        for (EntityWitherSkeleton entityWitherSkeleton : this.summonedSkeletons) {
             if (!entityWitherSkeleton.isDead) continue;
             arrayList.add(entityWitherSkeleton);

        }
        for (EntityWitherSkeleton entityWitherSkeleton : arrayList) {
            this.summonedSkeletons.remove(entityWitherSkeleton);
        }
    }

    void updateKnockOutStandUpTicks() {
         if (this.getCurrentAction() != SexAction.KNOCK_OUT_STAND_UP) {
             return;
         }

        ++this.knockOutStandUpTimer;
        if ((double)this.knockOutStandUpTimer == STAND_UP_LAUNCH_TICK) {
            this.setNoGravity(true);
            this.setVelocity(0.0, 0.6f, 0.0);
            Vec3d vec3d = this.getPositionVector();
            Vec3d vec3d2 = vec3d.subtract(2.0, 2.0, 2.0);
            Vec3d vec3d3 = vec3d.add(2.0, 2.0, 2.0);
            AxisAlignedBB axisAlignedBB = new AxisAlignedBB(vec3d2.x, vec3d2.y, vec3d2.z, vec3d3.x, vec3d3.y, vec3d3.z);
            List<EntityLivingBase> list = this.world.getEntitiesWithinAABB(EntityLivingBase.class, axisAlignedBB);
            for (EntityLivingBase entityLivingBase : list) {
                 if (entityLivingBase instanceof GalathEntity) {
                     continue;
                 }

                Vec3d vec3d4 = entityLivingBase.getPositionVector();
                Vec3d vec3d5 = vec3d4.subtract(vec3d).normalize();
                 entityLivingBase.motionX = vec3d5.x * 1.0;
                 entityLivingBase.motionZ = vec3d5.z * 1.0;
                 entityLivingBase.motionY = 1.0;
                 entityLivingBase.attackEntityFrom(new GalathAttackDamageSource(this), 0.5f);
                 if (!(entityLivingBase instanceof EntityPlayerMP)) {
                     continue;
                 }

                EntityPlayerMP entityPlayerMP = (EntityPlayerMP)entityLivingBase;
                entityPlayerMP.connection.sendPacket(new SPacketEntityVelocity(entityPlayerMP));
            }
        }
         if ((double)this.knockOutStandUpTimer < STAND_UP_END_TICK) {
             return;
         }

        this.setVelocityVec(Vec3d.ZERO);
        this.syncedData.set(KNOCKED_OUT, false);
        this.knockOutStandUpTimer = 0;
    }

    void updateKnockOutGround() {
         if (this.getCurrentAction() != SexAction.KNOCK_OUT_GROUND) {
             return;
         }

         if (this.syncedData.get(PARALYZED).booleanValue()) {
             return;
         }

         ++this.knockOutGroundTimer;
         if ((double)this.knockOutGroundTimer < 50.0) {
             return;
         }

        this.setCurrentAction(SexAction.KNOCK_OUT_STAND_UP);
        this.knockOutStandUpTimer = 0;
        this.knockOutGroundTimer = 0;
    }

    void stopKnockOutMotion() {
        SexAction sexAction = this.getCurrentAction();
        if (sexAction != SexAction.KNOCK_OUT_GROUND && sexAction != SexAction.KNOCK_OUT_STAND_UP) {
            return;
        }
        this.motionX = 0.0;
        this.motionZ = 0.0;
        if (this.syncedData.get(PARALYZED).booleanValue()) {
            this.motionY = 0.0;
        }
    }

    void updateKnockOutFly() {
         if (this.getCurrentAction() != SexAction.KNOCK_OUT_FLY) {
             return;
         }

        BlockPos blockPos = this.getPosition();
        if (this.world.getBlockState(blockPos).getBlock() instanceof BlockLiquid) {
            BlockPos blockPos2 = blockPos;
            while (this.world.getBlockState(blockPos2.up()).getBlock() instanceof BlockLiquid) {
                blockPos2 = blockPos2.up();
            }
            for (int i = -1; i < 2; ++i) {
                 for (int j = -1; j < 2; ++j) {
                     this.world.setBlockState(blockPos2.add(i, 0, j), Blocks.OBSIDIAN.getDefaultState());
                 }
                 continue;

            }
            blockPos2 = blockPos2.up();
            this.setPositionAndUpdate(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
            this.setTargetPosition(new Vec3d(blockPos2));
            ModNetwork.network.sendToAllTracking((IMessage)new SpawnEnergyBallParticlesPacket(new Vec3d(blockPos2), true), (Entity)this);
            ((WorldServer)this.world).getEntityTracker().sendToTracking(this, new SPacketSoundEffect(SoundEvents.BLOCK_LAVA_EXTINGUISH, SoundCategory.AMBIENT, this.posX, this.posY, this.posZ, 1.0f, 1.0f));
            this.setCurrentAction(SexAction.KNOCK_OUT_GROUND);
            return;
        }
         if (!this.onGround) {
             return;
         }

        this.setCurrentAction(SexAction.KNOCK_OUT_GROUND);
    }

    void updateChangePositionPhase() {
        if (this.currentGalathAction != GalathAction.CHANGE_POSITION) {
            return;
        }
        int n = this.getActionPhaseTicks();
        this.noClip = n == 0;
        if (!this.world.isAirBlock(this.getPosition())) {
            this.noClip = true;
        }
    }

    void tickCurrentAction() {
         if (this.currentGalathAction == null) {
             return;
         }

        this.currentGalathAction.update(this);
    }

    void selectNextPhase() {
         if (this.getAttackTarget() == null) {
             this.clearCurrentPhase();
             return;
         }

         if (this.currentGalathAction == null) {
             this.pickRandomAttackAction();
             return;
         }

         if (this.currentGalathAction.isFinished(this)) {
             this.pickRandomAttackAction();
         }

    }

    void pickRandomAttackAction() {
        if (this.syncedData.get(GalathEntity.KNOCKED_OUT).booleanValue()) {
            return;
        }
        GalathAction currentGalathAction = this.currentGalathAction;
        if (this.getPartnerUuid() != null) {
            if (currentGalathAction != null) {
                currentGalathAction.stop(this);
            }
            this.currentGalathAction = null;
            return;
        }
        if (currentGalathAction != null && currentGalathAction.applyAttackCoolDown) {
            currentGalathAction.stop(this);
            this.currentGalathAction = GalathAction.CHANGE_POSITION;
            this.currentGalathAction.start(this);
            return;
        }
        GalathAction[] values = GalathAction.values();
        GalathAction pickedAction = values[this.getRNG().nextInt(values.length)];
        // BUG (suspected): unbounded retry loop — spins forever (freezing the tick) if no GalathAction passes isCurrentPhase.
        while (!this.isCurrentPhase(pickedAction)) {
            pickedAction = values[this.getRNG().nextInt(values.length)];
        }
        this.currentGalathAction = pickedAction;
        if (currentGalathAction != null) {
            currentGalathAction.stop(this);
        }
        this.currentGalathAction.start(this);
    }

    boolean isCurrentPhase(GalathAction galathAction) {
        if (galathAction.onlyDoThisOnPlayers && !(this.getAttackTarget() instanceof EntityPlayer)) {
            return false;
        }
        return galathAction.checkCondition(this);
    }

    void clearCurrentPhase() {
        this.currentGalathAction = null;
    }

    void updateAttackTargetScan() {
        if (this.isAttackTargetValid()) {
            return;
        }
        if (this.getPartnerUuid() != null) {
            return;
        }
        boolean bl = this.isOwned();
        float f = bl ? 7.0f : 20.0f;
        Vec3d vec3d = new Vec3d(f, f, f);
        Vec3d vec3d2 = this.getPositionVector();
        Vec3d vec3d3 = vec3d2.subtract(vec3d);
        Vec3d vec3d4 = vec3d2.add(vec3d);
        AxisAlignedBB axisAlignedBB = new AxisAlignedBB(vec3d3.x, vec3d3.y, vec3d3.z, vec3d4.x, vec3d4.y, vec3d4.z);
        EntityLivingBase entityLivingBase = bl ? this.findNearestMob(axisAlignedBB) : this.findPlayerTarget(axisAlignedBB);
        if (entityLivingBase == null) {
            this.clearAttackTarget();
            return;
        }
        this.setAttackTarget(entityLivingBase);
        GirlEntity.playSoundForPlayersAround(this, ModSounds.GIRLS_GALATH_DIALOG[1], true);
        if (this.currentGalathAction != null) {
            this.currentGalathAction.stop(this);
        }
        this.currentGalathAction = GalathAction.CHANGE_POSITION;
        this.currentGalathAction.start(this);
    }

    EntityPlayer findPlayerTarget(AxisAlignedBB axisAlignedBB) {
        List<EntityPlayer> list = this.world.getEntitiesWithinAABB(EntityPlayer.class, axisAlignedBB,
                entityPlayer -> !PlayerGirlEntity.hasGirlForPlayer(entityPlayer) && !entityPlayer.isCreative() && !entityPlayer.isSpectator());
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    EntityMob findNearestMob(AxisAlignedBB axisAlignedBB) {
        List<EntityMob> list = this.world.getEntitiesWithinAABB(EntityMob.class, axisAlignedBB);
         if (list.isEmpty()) {
             return null;
         }

        ArrayList<EntityMob> arrayList = new ArrayList<EntityMob>();
        for (EntityMob object : list) {
             if (!CombatTargetValidator.isAllowedCombatTarget(object)) continue;
             arrayList.add(object);

        }
        Vec3d vec3d = this.getPositionVector().add(0.0, this.getEyeHeight(), 0.0);
        for (EntityMob entityMob : arrayList) {
             if (!CombatTargetValidator.hasLineOfSight(this.world, vec3d, entityMob)) continue;
             return entityMob;

        }
        return null;
    }

    void clearAttackTarget() {
         if (this.getAttackTarget() == null) {
             return;
         }

         this.setAttackTarget(null);
         if (this.currentGalathAction != null) {
             this.currentGalathAction.stop(this);
         }

         this.currentGalathAction = null;
         if (this.syncedData.get(KNOCKED_OUT).booleanValue()) {
             return;
         }

        this.setCurrentAction(SexAction.NULL);
    }

    boolean isAttackTargetValid() {
        EntityLivingBase entityLivingBase = this.getAttackTarget();
        if (entityLivingBase == null) {
            return false;
        }
        if (entityLivingBase.isDead) {
            return false;
        }
        if (entityLivingBase.dimension != this.dimension) {
            return false;
        }
        float f = this.getDistance(entityLivingBase);
        float f2 = this.isOwned() ? 16.0f : 30.0f;
        if (f > f2) {
            return false;
        }
        if (!(entityLivingBase instanceof EntityPlayer)) {
            return true;
        }
        EntityPlayer entityPlayer = (EntityPlayer)entityLivingBase;
        if (GirlEntity.getGirlByPartnerCurrentSide(entityPlayer.getPersistentID()) != null) {
            return false;
        }
        if (entityPlayer.isCreative()) {
            return false;
        }
        if (entityPlayer.isSpectator()) {
            return false;
        }
        return true;
    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public GirlEntity getCustomizationGirl() {
        ManglelieEntity manglelieEntity = this.getManglelie(false);
         if (manglelieEntity == null) {
             return super.getCustomizationGirl();
         }

        EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
         if (((Entity)entityPlayerSP).isSneaking()) {
             return manglelieEntity;
         }

        ((EntityPlayer)entityPlayerSP).sendStatusMessage(new TextComponentString(TextFormatting.GRAY + "[sneak] + [right click] if you want to edit Manglelie instead"), true);
        return super.getCustomizationGirl();
    }

    @Override
    protected boolean processInteract(EntityPlayer entityPlayer, EnumHand enumHand) {
         if (this.isOwned()) {
             return this.processCorruptInteract(entityPlayer, enumHand);
         }

        return this.processKnockOutInteract(entityPlayer, enumHand);
    }

    boolean processCorruptInteract(EntityPlayer entityPlayer, EnumHand enumHand) {
        if (!entityPlayer.getPersistentID().equals(this.getMasterUuid())) {
            return false;
        }
        if (SexAction.isGirlDoingAny(this, SexAction.HUG_MANG, SexAction.RUN, SexAction.GALATH_SUMMON, SexAction.GALATH_DE_SUMMON, SexAction.MASTERBATE)) {
            return false;
        }
        if (ItemGalathCoin.INSTANCE.equals(entityPlayer.getHeldItem(EnumHand.OFF_HAND).getItem())
                || ItemGalathCoin.INSTANCE.equals(entityPlayer.getHeldItem(EnumHand.MAIN_HAND).getItem())) {
            return false;
        }
        this.playRandomSoundAt(ModSounds.GIRLS_GALATH_HUH, new int[0]);
        String[] stringArray = !entityPlayer.onGround ? new String[]{"ride"} : (this.getManglelie(false) == null ? new String[]{"cowgirl", "anal", "ride"} : new String[]{"cowgirl", "anal", "threesome", "ride"});
        if (this.world.isRemote) {
            GalathEntity.openActionMenu(entityPlayer, this.getSelf(), stringArray, false);
        }
        return true;
    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public void onActionMenuClick(String string, UUID uUID) {
         if ("ride".equals(string)) {
             GalathFlightHudOverlay.show();
             ModNetwork.network.sendToServer((IMessage)new RequestRidingPacket());
             return;
         }

         if ("anal".equals(string)) {
             ScreenWipeTransitionOverlay.start();
             AnimationInputLock.setInputEnabled(false);
             MiscUtil.runDelayedAsync(1200, () -> {
                 EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                 this.setTargetPosition(entityPlayerSP.getPositionVector());
                 this.setSyncedYaw(0.0f);
                 this.setPartnerUuid(entityPlayerSP.getPersistentID());
                 this.setShouldBeAtTargetPos(true);
                 this.setCurrentAction(SexAction.CORRUPT_SLOW);
             });
             return;
         }

         if ("cowgirl".equals(string)) {
             ScreenWipeTransitionOverlay.start();
             AnimationInputLock.setInputEnabled(false);
             MiscUtil.runDelayedAsync(1200, () -> {
                 EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                 this.setTargetPosition(entityPlayerSP.getPositionVector());
                 this.setSyncedYaw(entityPlayerSP.rotationYaw + 180.0f);
                 this.setCurrentAction(SexAction.RAPE_INTRO);
                 this.setPartnerUuid(entityPlayerSP.getPersistentID());
                 this.setShouldBeAtTargetPos(true);
             });
             return;
         }

        if ("threesome".equals(string)) {
            ManglelieEntity manglelieEntity = this.getManglelie(false);
             if (manglelieEntity == null) {
                 return;
             }

            ScreenWipeTransitionOverlay.start();
            AnimationInputLock.setInputEnabled(false);
            MiscUtil.runDelayedAsync(1200, () -> {
                Minecraft minecraft = Minecraft.getMinecraft();
                EntityPlayerSP entityPlayerSP = minecraft.player;
                minecraft.gameSettings.thirdPersonView = 1;
                manglelieEntity.setTargetPosition(entityPlayerSP.getPositionVector());
                this.setTargetPosition(entityPlayerSP.getPositionVector());
                manglelieEntity.setSyncedYaw(entityPlayerSP.rotationYaw + 180.0f);
                this.setSyncedYaw(entityPlayerSP.rotationYaw);
                manglelieEntity.setCurrentAction(SexAction.THREESOME_SLOW);
                this.setCurrentAction(SexAction.PUSSY_LICKING);
                manglelieEntity.setPartnerUuid(entityPlayerSP.getPersistentID());
                this.setPartnerUuid(entityPlayerSP.getPersistentID());
                manglelieEntity.setShouldBeAtTargetPos(true);
                this.setShouldBeAtTargetPos(true);
            });
        }
    }

    boolean processKnockOutInteract(EntityPlayer entityPlayer, EnumHand enumHand) {
         if (!this.syncedData.get(KNOCKED_OUT).booleanValue()) {
             return super.processInteract(entityPlayer, enumHand);
         }

         if (this.getCurrentAction() != SexAction.KNOCK_OUT_GROUND) {
             return super.processInteract(entityPlayer, enumHand);
         }

         if (this.world.isRemote) {
             entityPlayer.rotationYaw += 128.0f;
             entityPlayer.rotationPitch = 19.0f;
             return true;
         }

        this.setCurrentAction(SexAction.CORRUPT_INTRO);
        this.setPartnerUuid(entityPlayer.getPersistentID());
        this.setShouldBeAtTargetPos(true);
        this.setTargetPosition(this.getPositionVector());
        this.setSyncedYaw(entityPlayer.rotationYaw);
        ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(false), (EntityPlayerMP)entityPlayer);
        entityPlayer.setPositionAndUpdate(this.posX, this.posY, this.posZ);
        return true;
    }

    @Override
    @Nullable
    public Entity[] getParts() {
        return new Entity[]{this.energyBallHitBox, this.rightEnergyBallHitBox};
    }

    @Override
    public void setAttackTarget(@Nullable EntityLivingBase entityLivingBase) {
         if (entityLivingBase == null) {
             this.syncedData.set(ATTACK_TARGET_ID, -1);
             return;
         }

        this.syncedData.set(ATTACK_TARGET_ID, entityLivingBase.getEntityId());
    }

    public int getActionPhaseTicks() {
        return this.syncedData.get(ACTION_PHASE_TICKS);
    }

    public void setActionPhaseTicks(int n) {
        this.syncedData.set(ACTION_PHASE_TICKS, n);
    }

    @Override
    public EntityLivingBase getAttackTarget() {
        int n = this.syncedData.get(ATTACK_TARGET_ID);
         if (-1 == n) {
             return null;
         }

        return (EntityLivingBase)this.world.getEntityByID(n);
    }

    public static Float getSwordSlashFactor(GalathEntity galathEntity, float f) {
        SexAction sexAction = galathEntity.getCurrentAction();
        if (sexAction != SexAction.FLY && sexAction != SexAction.SUMMON_SKELETON && sexAction != SexAction.RAPE_PREPARE) {
            return null;
        }
        EntityLivingBase entityLivingBase = galathEntity.getAttackTarget();
        if (entityLivingBase == null) {
            return null;
        }
        Vec3d vec3d = MathUtil.lerp(new Vec3d(entityLivingBase.lastTickPosX, entityLivingBase.lastTickPosY, entityLivingBase.lastTickPosZ), entityLivingBase.getPositionVector(), (double)f);
        Vec3d vec3d2 = MathUtil.lerp(new Vec3d(galathEntity.lastTickPosX, galathEntity.lastTickPosY, galathEntity.lastTickPosZ), galathEntity.getPositionVector(), (double)f);
        Vec3d vec3d3 = vec3d.subtract(vec3d2);
        float f2 = (float)AngleUtil.toDegrees(Math.atan2(vec3d3.z, vec3d3.x)) - 90.0f;
        galathEntity.renderYawOffset = f2;
        galathEntity.prevRenderYawOffset = f2;
        return Float.valueOf(f2);
    }

    void playHurtSound(float f) {
         if (!this.world.isRemote) {
             return;
         }

         if (this.getHealth() - f <= 0.0f) {
             return;
         }

        long l = System.currentTimeMillis();
         if (l < this.lastHurtSoundTime + 1000L) {
             return;
         }

        this.playRandomSoundAt(ModSounds.GIRLS_GALATH_UUH, new int[0]);
        this.lastHurtSoundTime = l;
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float f) {
         if (damageSource.isFireDamage()) {
             return false;
         }

         if (DamageSource.DROWN.equals(damageSource)) {
             return false;
         }

         if (DamageSource.CACTUS.equals(damageSource)) {
             return false;
         }

         if (DamageSource.FALL.equals(damageSource)) {
             return false;
         }

         if (DamageSource.FLY_INTO_WALL.equals(damageSource)) {
             return false;
         }

        this.playHurtSound(f);
        return super.attackEntityFrom(damageSource, f);
    }

    @Override
    public boolean attackEntityFromPart(MultiPartEntityPart multiPartEntityPart, DamageSource damageSource, float f) {
         if (this.world.isRemote) {
             return false;
         }

         if (!(damageSource.getTrueSource() instanceof EntityPlayer)) {
             return false;
         }

         if (multiPartEntityPart == this.energyBallHitBox) {
             this.syncedData.set(ENERGY_BALL_LEFT_ACTIVE, false);
             ModNetwork.network.sendToAllTracking((IMessage)new SpawnEnergyBallParticlesPacket(this.energyBallHitBox.getPositionVector(), false), (Entity)this);
         }

         if (multiPartEntityPart == this.rightEnergyBallHitBox) {
             this.syncedData.set(ENERGY_BALL_RIGHT_ACTIVE, false);
             ModNetwork.network.sendToAllTracking((IMessage)new SpawnEnergyBallParticlesPacket(this.rightEnergyBallHitBox.getPositionVector(), false), (Entity)this);
         }

        return true;
    }

    @Override
    public void resetAiTasks() {
        this.setAttackTarget(null);
        this.clearCurrentPhase();
    }

    @Override
    public World getWorld() {
        return this.world;
    }

    @Override
    public void setFire(int n) {
    }

    @Override
    public void fall(float f, float f2) {
    }

    @Override
    @Nullable
    protected SexAction getAlternateAction(SexAction sexAction) {
        return null;
    }

    @Override
    protected SexAction getOrgasmAction(SexAction sexAction) {
        if (sexAction == SexAction.CORRUPT_FAST || sexAction == SexAction.CORRUPT_SLOW) {
            return SexAction.CORRUPT_CUM;
        }
        if (sexAction == SexAction.RAPE_ON_GOING) {
            return SexAction.RAPE_CUM;
        }
        if (SexAction.isAnyOf(sexAction, SexAction.MORNING_BLOWJOB_SLOW, SexAction.MORNING_BLOWJOB_FAST)) {
            this.morningBlowjobStarted = true;
        }
        return null;
    }

    @Override
    public boolean isNaked() {
        return this.topless;
    }

    @Override
    public boolean isWingsVisible() {
         switch (this.getCurrentAction()) {
             case CORRUPT_SLOW: 
             case CORRUPT_FAST: 
             case CORRUPT_CUM: 
             case COWGIRLCUM: {
                 return false;
             }
             default: {
                 return true;
             }
         }

    }

    public void drainRapeTarget(boolean bl) {
        SexAction sexAction = this.getCurrentAction();
        if (sexAction != SexAction.RAPE_ON_GOING && sexAction != SexAction.RAPE_INTRO) {
            return;
        }
        EntityPlayer entityPlayer = this.getPartnerPlayer();
        if (entityPlayer == null) {
            return;
        }
        if (0.0f >= entityPlayer.getHealth() - 1.0f) {
            return;
        }
        if (entityPlayer.capabilities.isCreativeMode) {
            return;
        }
        entityPlayer.attackEntityFrom(new SuccubusDrainDamageSource(this), 1.0f);
        if (bl) {
            this.heal(RAPE_DRAIN_HEAL_AMOUNT);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
         super.writeEntityToNBT(nBTTagCompound);
         nBTTagCompound.setString("sexmod:master", this.syncedData.get(MASTER));
         if (this.despawnRequested) {
             // BUG (suspected): NBT flag asymmetry — writes despawnRequested as "sexmod:despawned", while readEntityFromNBT loads it into the despawned field (round-trips, but the flags differ).
             nBTTagCompound.setBoolean("sexmod:despawned", true);
         }

    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
         super.readEntityFromNBT(nBTTagCompound);
         this.syncedData.set(MASTER, nBTTagCompound.getString("sexmod:master"));
         if (nBTTagCompound.getBoolean("sexmod:despawned")) {
             // BUG (suspected): see writeEntityToNBT — writes from despawnRequested, reads into despawned.
             this.despawned = true;
         }

        UUID uUID = this.getMasterUuid();
        if (uUID != null) {
            String string = CustomGirlNameData.getName(uUID, CharacterType.GALATH);
             if (string != null) {
                 this.setCustomName(string);
             }

        }
    }

    public void startMasturbateSitting() {
         if (this.getCurrentAction() == SexAction.MASTERBATE_SITTING) {
             return;
         }

        this.masturbateSittingTriggered = true;
        this.setCurrentAction(SexAction.MASTERBATE_SITTING);
    }

    public void startPussyLicking() {
        this.pussyLickingActive = true;
        this.setCurrentAction(SexAction.PUSSY_LICKING);
    }

    @Override
    protected boolean handleCustomAnimation(SexAction sexAction, String string, boolean bl, AnimationEvent animationEvent) {
        if (sexAction == SexAction.MASTERBATE_SITTING && this.masturbateSittingTriggered) {
            this.masturbateSittingTriggered = false;
            this.playAnimation("animation.galath.masterbating_sitting", true, animationEvent, true);
            return true;
        }
        if (sexAction == SexAction.MORNING_BLOWJOB_FAST && this.morningBlowjobStarted) {
            this.setCurrentAction(SexAction.MORNING_BLOWJOB_CUM);
            return true;
        }
        if (sexAction == SexAction.MORNING_BLOWJOB_FAST && this.morningBlowjobFast) {
            this.playAnimation("animation.shared.bed_fast", true, animationEvent, true);
            this.morningBlowjobFast = false;
            return true;
        }
        if (sexAction == SexAction.MORNING_BLOWJOB_CUM) {
            this.setCurrentAction(null);
            return true;
        }
        if (sexAction == SexAction.PUSSY_LICKING && this.pussyLickingActive) {
            this.pussyLickingActive = false;
            this.playAnimation("animation.galath.pussy_licking", true, animationEvent, true);
            return true;
        }
        if (sexAction == SexAction.MORNING_BLOWJOB_SLOW && !this.morningBlowjobStarted && AnimationInputLock.sneaking) {
            this.morningBlowjobFast = true;
            this.setCurrentAction(SexAction.MORNING_BLOWJOB_FAST);
            this.playAnimation("animation.shared.bed_soft", true, animationEvent, true);
            return true;
        }
        if (sexAction == SexAction.MORNING_BLOWJOB_SLOW && this.morningBlowjobSlowAnimQueued) {
            this.morningBlowjobSlowAnimQueued = false;
            this.playAnimation("animation.shared.bed_slow", true, animationEvent, true);
            return true;
        }
        if (sexAction == SexAction.MORNING_BLOWJOB_FAST && !AnimationInputLock.sneaking) {
            this.setCurrentAction(SexAction.MORNING_BLOWJOB_SLOW);
            this.morningBlowjobSlowAnimQueued = true;
            this.playAnimation("animation.shared.bed_back", true, animationEvent, true);
            return true;
        }
        return false;
    }

    public float getWingFlapFactor(float f) {
        SexAction sexAction = this.getCurrentAction();
        if (sexAction == SexAction.PUSSY_LICKING && !this.pussyLickingActive) {
            return 0.0f;
        }
        if (sexAction == SexAction.MASTERBATE_SITTING && !this.masturbateSittingTriggered) {
            return 1.0f;
        }
        float f2 = SexAction.getAnimationProgress(this, f);
        if (sexAction == SexAction.MASTERBATE_SITTING) {
            return f2;
        }
        return 1.0f - f2;
    }

    @Override
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        if (this.isRegistered()) {
            this.playAnimation("animation.galath.idle", true, animationEvent);
            return PlayState.CONTINUE;
        }
        SexAction sexAction = this.getCurrentAction();
        AnimationController animationController = animationEvent.getController();
        animationController.setAnimationSpeed(1.0);
        if (animationController.equals(this.eyesController)) {
            if (sexAction.autoBlink && sexAction != SexAction.GALATH_DE_SUMMON) {
                this.playAnimation("animation.galath.blink", true, animationEvent);
                return PlayState.CONTINUE;
            }
            return PlayState.STOP;
        }
        if (animationController.equals(this.movementController)) {
            if (sexAction != SexAction.NULL) {
                return PlayState.STOP;
            }
            if (!this.onGround) {
                this.playAnimation("animation.galath.controlled_flight", true, animationEvent);
                return PlayState.CONTINUE;
            }
            Vec3d vec3d = this.getPositionVector().subtract(new Vec3d(this.lastTickPosX, this.lastTickPosY, this.lastTickPosZ));
            if (vec3d.equals(Vec3d.ZERO)) {
                this.playAnimation("animation.galath.idle", true, animationEvent);
                return PlayState.CONTINUE;
            }
            this.rotationYaw = this.rotationYawHead;
            this.playAnimation("animation.galath." + (((Boolean)this.syncedData.get(SPRINTING)).booleanValue() ? "run" : "walk"), true, animationEvent);
            return PlayState.CONTINUE;
        }
        switch (sexAction) {
            case HUG_MANG: {
                this.playAnimation("animation.galath.hug_mang", true, animationEvent);
                break;
            }
            case MORNING_BLOWJOB_SLOW: {
                this.playAnimation(this.morningBlowjobSlowAnimQueued ? "animation.shared.bed_back" : "animation.shared.bed_slow", true, animationEvent);
                break;
            }
            case MORNING_BLOWJOB_FAST: {
                if (this.morningBlowjobFast) {
                    this.playAnimation("animation.shared.bed_soft", true, animationEvent);
                } else {
                    this.playAnimationVariant("animation.shared.bed_fast", 4, 0.75f, animationEvent);
                }
                break;
            }
            case MORNING_BLOWJOB_CUM: {
                this.playAnimation("animation.shared.bed_cum", true, animationEvent);
                break;
            }
            case RAPE_INTRO: {
                this.playAnimation("animation.galath.rape_intro", true, animationEvent);
                break;
            }
            case RAPE_ON_GOING: {
                this.playAnimation("animation.galath.rape" + this.rapeAnimVariant, true, animationEvent);
                break;
            }
            case RAPE_CUM: {
                this.playAnimation("animation.galath.rape_cum", true, animationEvent);
                break;
            }
            case RAPE_CHARGE: {
                this.playAnimation("animation.galath.rape_charge", true, animationEvent);
                break;
            }
            case RAPE_CUM_IDLE: {
                this.playAnimation("animation.galath.rape_cum_idle", true, animationEvent);
                break;
            }
            case CORRUPT_SLOW: {
                this.playAnimation("animation.galath.corrupt_slow", true, animationEvent);
                break;
            }
            case CORRUPT_FAST: {
                this.playAnimation("animation.galath.corrupt_" + (this.corruptIntroDone ? "hard" : "soft"), true, animationEvent);
                break;
            }
            case CORRUPT_CUM: {
                this.playAnimation("animation.galath.corrupt_cum", true, animationEvent);
                break;
            }
            case MASTERBATE: {
                this.playAnimation("animation.galath.masterbate", true, animationEvent);
                break;
            }
            case RAPE_PREPARE: {
                this.playAnimation("animation.galath.rape_prepare", true, animationEvent);
                break;
            }
            case CORRUPT_INTRO: {
                this.playAnimation("animation.galath.corrupt_intro", true, animationEvent);
                break;
            }
            case NULL: {
                return PlayState.STOP;
            }
            case FLY: {
                this.playAnimation("animation.galath.idle_flying", true, animationEvent);
                break;
            }
            case SUMMON_SKELETON: {
                this.playAnimation("animation.galath.summon_skeleton" + (((Boolean)this.syncedData.get(MIRROR_SUMMON_ANIM)).booleanValue() ? "Mirrored" : ""), true, animationEvent);
                break;
            }
            case ATTACK_SWORD: {
                this.playAnimation("animation.galath.attack", true, animationEvent);
                break;
            }
            case KNOCK_OUT_FLY: {
                animationController.setAnimationSpeed(1.5);
                this.playAnimation("animation.galath.knockout_air", true, animationEvent);
                break;
            }
            case KNOCK_OUT_GROUND: {
                this.playAnimation("animation.galath.knocked_out", true, animationEvent);
                break;
            }
            case KNOCK_OUT_STAND_UP: {
                this.playAnimation("animation.galath.knocked_out_stand_up", true, animationEvent);
                break;
            }
            case CONTROLLED_FLIGHT: {
                this.playAnimation("animation.galath.controlled_flight", true, animationEvent);
                break;
            }
            case BOOST: {
                this.playAnimation("animation.galath.boost", true, animationEvent);
                break;
            }
            case GALATH_SUMMON: {
                this.playAnimation("animation.galath.summon", false, animationEvent);
                break;
            }
            case GALATH_DE_SUMMON: {
                this.playAnimation("animation.galath.desummon" + (this.onGround ? "_standing" : ""), true, animationEvent);
                break;
            }
            case GIVE_COIN: {
                this.playAnimation("animation.galath.give_coin", true, animationEvent);
                break;
            }
            case RUN: {
                animationController.setAnimationSpeed(0.7);
                this.playAnimation("animation.galath.running", true, animationEvent);
                break;
            }
            case PUSSY_LICKING: {
                this.playAnimation(this.pussyLickingActive ? "animation.galath.pussy_licking_forward" : "animation.galath.pussy_licking", true, animationEvent);
                break;
            }
            case MASTERBATE_SITTING: {
                this.playAnimation(this.masturbateSittingTriggered ? "animation.galath.pussy_licking_back" : "animation.galath.masterbating_sitting", true, animationEvent);
                break;
            }
            case MASTERBATE_SITTING_CUM: {
                this.playAnimation("animation.galath.masterbating_sitting_cum", true, animationEvent);
                break;
            }
        }
        return PlayState.CONTINUE;
    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public void registerControllers(AnimationData animationData) {
        this.actionController = new ModAnimationController<GalathEntity>(this, "action", 0.0f, this::animationPredicate);
        this.movementController = new AnimationController<GalathEntity>(this, "movement", 5.0f, this::animationPredicate);
        this.eyesController = new AnimationController<GalathEntity>(this, "eyes", 10.0f, this::animationPredicate);
        this.actionController.registerSoundListener(soundEvent -> {
            String keyframe = soundEvent.sound;
            switch (keyframe) {
                case "goodTiming": {
                    this.playSoundAt(ModSounds.GIRLS_GALATH_DIALOG[4]);
                    this.displayChatLocally("Good timing boy~");
                    break;
                }
                case "huh": {
                    this.playRandomSoundAt(ModSounds.GIRLS_GALATH_HUH);
                    break;
                }
                case "giggle": {
                    Vec3d vec3d = this.getPositionTowardsLocalPlayer();
                    this.world.playSound(vec3d.x, vec3d.y, vec3d.z, ModSounds.pickRandomSound(ModSounds.GIRLS_GALATH_GIGGLE), SoundCategory.HOSTILE, 1.0f, 1.0f, false);
                    break;
                }
                case "dialog1": {
                    this.playSoundAt(ModSounds.GIRLS_GALATH_DIALOG[1]);
                    break;
                }
                case "moan": {
                    this.playRandomSoundAt(ModSounds.GIRLS_GALATH_MOAN);
                    break;
                }
                case "breath": {
                    this.playRandomSoundAt(ModSounds.GIRLS_GALATH_BREATHING);
                    break;
                }
                case "dialog5": {
                    this.playSoundAt(ModSounds.GIRLS_GALATH_DIALOG[5]);
                    break;
                }
                case "switchmoan": {
                    if (this.skeletonSummonActive) {
                        this.playRandomSoundAt(ModSounds.GIRLS_GALATH_BREATHING);
                    } else {
                        this.playRandomSoundAt(this.getRNG().nextBoolean() ? ModSounds.GIRLS_GALATH_MOAN : ModSounds.GIRLS_GALATH_AHH);
                    }
                    this.skeletonSummonActive = !this.skeletonSummonActive;
                    break;
                }
                case "lightcharge": {
                    Vec3d vec3d = this.getPositionTowardsLocalPlayer();
                    this.world.playSound(vec3d.x, vec3d.y, vec3d.z, ModSounds.pickRandomSound(ModSounds.GIRLS_GALATH_LIGHTCHARGE), SoundCategory.HOSTILE, 1.0f, 1.0f, false);
                    break;
                }
                case "strongcharge": {
                    this.playRandomSoundAt(ModSounds.GIRLS_GALATH_STRONGCHARGE);
                    break;
                }
                case "hmph": {
                    this.playRandomSoundAt(ModSounds.GIRLS_GALATH_HMPH);
                    break;
                }
                case "cum": {
                    this.playRandomSoundAt(ModSounds.MISC_SMALLINSERTS, 2.0f);
                    break;
                }
                case "giggle0": {
                    this.playSoundAt(ModSounds.GIRLS_GALATH_GIGGLE[0]);
                    break;
                }
                case "orgasm": {
                    this.playRandomSoundAt(ModSounds.GIRLS_GALATH_ORGASM);
                    break;
                }
                case "pound": {
                    this.playRandomSoundAt(ModSounds.MISC_POUNDING);
                    break;
                }
                case "flap": {
                    Vec3d vec3d = this.getPositionTowardsLocalPlayer();
                    this.world.playSound(vec3d.x, vec3d.y, vec3d.z, ModSounds.pickRandomSound(ModSounds.MISC_FLAP), SoundCategory.HOSTILE, 1.0f, 1.0f, false);
                    break;
                }
                case "startRenderSword": {
                    this.swordAttackActive = true;
                    this.swordTrailActive = true;
                    break;
                }
                case "stopFadeInParticles": {
                    this.swordTrailActive = false;
                    break;
                }
                case "stopRenderSword": {
                    this.swordAttackActive = false;
                    this.swordTrailActive = false;
                    break;
                }
                case "dontDrawStars": {
                    this.wingsVisible = false;
                    break;
                }
                case "setNude": {
                    this.topless = true;
                    Vec3d vec3d = this.getPositionVector();
                    Vec3d vec3d2 = this.getBonePosition("slipR").add(vec3d);
                    Vec3d vec3d3 = this.getBonePosition("slipL").add(vec3d);
                    Vec3d vec3d4 = this.getBonePosition("turnable").add(vec3d);
                    this.world.spawnParticle(EnumParticleTypes.DRAGON_BREATH, vec3d2.x, vec3d2.y, vec3d2.z, 0.0, 0.0, 0.0, new int[0]);
                    this.world.spawnParticle(EnumParticleTypes.DRAGON_BREATH, vec3d3.x, vec3d3.y, vec3d3.z, 0.0, 0.0, 0.0, new int[0]);
                    this.world.spawnParticle(EnumParticleTypes.DRAGON_BREATH, vec3d4.x, vec3d4.y, vec3d4.z, 0.0, 0.0, 0.0, new int[0]);
                    break;
                }
                case "rapeIntroDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.setCurrentAction(SexAction.RAPE_ON_GOING);
                    }
                    break;
                }
                case "rape_switch": {
                    Random random = this.getRNG();
                    int n = this.rapeAnimVariant;
                    do {
                        this.rapeAnimVariant = random.nextInt(3);
                    } while (this.rapeAnimVariant == n);
                    if (!this.isOwned() && this.isLocalPlayerPartner()) {
                        EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                        if (entityPlayerSP.getHealth() - 1.0f <= 0.0f) {
                            this.setCurrentAction(SexAction.RAPE_CUM);
                        }
                    }
                    break;
                }
                case "poundRape": {
                    this.playRandomSoundAt(ModSounds.MISC_POUNDING);
                    if (this.isLocalPlayerPartner()) {
                        if (this.isOwned()) {
                            HornyMeterHudOverlay.addProgress(0.03f);
                        } else {
                            ModNetwork.network.sendToServer(new GalathRapePouncePacket(true));
                        }
                    }
                    break;
                }
                case "rapeHurt": {
                    if (!this.isOwned() && this.isLocalPlayerPartner()) {
                        ModNetwork.network.sendToServer(new GalathRapePouncePacket(false));
                    }
                    break;
                }
                case "enableRapeUI": {
                    if (this.isLocalPlayerPartner()) {
                        if (this.isOwned()) {
                            HornyMeterHudOverlay.show(false);
                        } else {
                            EscapeMinigameHudOverlay.start();
                        }
                    }
                    break;
                }
                case "removeUI": {
                    if (this.isLocalPlayerPartner() && !this.isOwned()) {
                        EscapeMinigameHudOverlay.beginClosing();
                    }
                    break;
                }
                case "reloadRenderer": {
                    if (!this.isLocalPlayerPartner()) {
                        return;
                    }
                    Minecraft minecraft = Minecraft.getMinecraft();
                    if (minecraft.gameSettings.thirdPersonView != 0) {
                        minecraft.renderGlobal.loadRenderers();
                    }
                    break;
                }
                case "corruptSwitch": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.CORRUPT_FAST);
                    }
                    break;
                }
                case "corrupt_hard": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.corruptIntroDone = true;
                        this.resetAnimationControllers();
                    }
                    break;
                }
                case "corrupt_hard_end": {
                    this.setCurrentAction(SexAction.CORRUPT_SLOW);
                    this.corruptIntroDone = false;
                    break;
                }
                case "addCum": {
                    HornyMeterHudOverlay.addProgress(0.03);
                    break;
                }
                case "clearcum": {
                    CumTrailRenderer.removeTrailsFor(this);
                    break;
                }
                case "setCamCorrupt": {
                    if (!this.isLocalPlayerPartner()) {
                        return;
                    }
                    this.corruptIntroActive = true;
                    EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                    float f = this.getSyncedYaw() + 220.0f;
                    Vec3d vec3d = VectorUtil.rotateYaw(new Vec3d(0.5, 0.5f - entityPlayerSP.getEyeHeight(), 0.4f), this.getSyncedYaw()).add(this.getTargetPosition());
                    ModNetwork.network.sendToServer(new TeleportPlayerPacket(entityPlayerSP.getPersistentID().toString(), vec3d, f, 15.0f));
                    HornyMeterHudOverlay.show();
                    break;
                }
                case "enableBoyCam": {
                    if (this.isLocalPlayerPartner()) {
                        this.corruptIntroActive = false;
                    }
                    break;
                }
                case "masterbateCumming": {
                    if (FutaCommand.futaEnabled) {
                        CumTrailRenderer.addTrail(new CumTrail(90, girlEntity -> {
                            Vec3d vec3d = girlEntity.getBoneWorldPosition("futaCockTip");
                            Vec3d vec3d2 = girlEntity.getBoneWorldPosition("futaCockTipDirHelp");
                            return vec3d.subtract(vec3d2).normalize();
                        }, girlEntity -> girlEntity.getBonePosition("futaCockTip").add(girlEntity.getTargetPosition()), this, 0.3f, 0.3f));
                    }
                    break;
                }
                case "creampie": {
                    CumTrailRenderer.addTrail(new CumTrail(100, girlEntity -> VectorUtil.rotateYaw(new Vec3d(0.0, 0.0, 0.6f), this.getSyncedYaw()), girlEntity -> girlEntity.getBonePosition("creampiePos").add(girlEntity.getTargetPosition()), this, 0.6f, 0.5f));
                    // fall through
                }
                case "creampieGalath": {
                    if (FutaCommand.futaEnabled) {
                        CumTrailRenderer.addTrail(new CumTrail(130, girlEntity -> {
                            Vec3d vec3d = girlEntity.getBoneWorldPosition("futaCockTip");
                            Vec3d vec3d2 = girlEntity.getBoneWorldPosition("futaCockTipDirHelp");
                            return vec3d.subtract(vec3d2).normalize();
                        }, girlEntity -> girlEntity.getBonePosition("futaCockTip").add(girlEntity.getTargetPosition()), this, 0.3f, 0.3f));
                    }
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_SMALLINSERTS), 3.0f);
                    break;
                }
                case "blackScreenTamed": {
                    if (this.isOwned() && this.isLocalPlayerPartner()) {
                        ScreenWipeTransitionOverlay.start();
                    }
                    break;
                }
                case "blackScreen": {
                    if (this.isLocalPlayerPartner()) {
                        ScreenWipeTransitionOverlay.start();
                    }
                    break;
                }
                case "blackScreenMaster": {
                    if (Minecraft.getMinecraft().player.getPersistentID().equals(this.getMasterUuid())) {
                        ScreenWipeTransitionOverlay.start();
                        AnimationInputLock.setInputEnabled(false);
                    }
                    break;
                }
                case "flapControlled": {
                    if (this.isLocalPlayerPartner()) {
                        GalathFlightHudOverlay.show();
                        this.playRandomSoundAt(ModSounds.MISC_FLAP);
                        Minecraft minecraft = Minecraft.getMinecraft();
                        EntityPlayerSP entityPlayerSP = minecraft.player;
                        MovementInput movementInput = entityPlayerSP.movementInput;
                        Vec2f vec2f = movementInput.getMoveVector();
                        if (vec2f.x != 0.0f || vec2f.y != 0.0f) {
                            Vec3d vec3d = VectorUtil.rotateYawPitch(new Vec3d(-vec2f.x, 0.0, vec2f.y), MathUtil.lerp(entityPlayerSP.prevRotationPitch, entityPlayerSP.rotationPitch, minecraft.getRenderPartialTicks()), MathUtil.lerp(entityPlayerSP.prevRotationYawHead, entityPlayerSP.rotationYawHead, minecraft.getRenderPartialTicks()));
                            ModNetwork.network.sendToServer(new UpdateVelocityPacket(vec3d, this.getGirlUuid()));
                        }
                    }
                    break;
                }
                case "clap": {
                    this.playRandomSoundAt(ModSounds.MISC_CLAP);
                    break;
                }
                case "energysound": {
                    this.playSoundAt(ModSounds.MISC_BEEW[1]);
                    break;
                }
                case "energy2": {
                    this.playSoundAt(ModSounds.MISC_BEEW[2]);
                    break;
                }
                case "tpSound": {
                    this.playSoundAt(ModSounds.MISC_WEOWEO[2]);
                    break;
                }
                case "lick": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ALLIE_LIPSOUND));
                    break;
                }
                case "setCoinLook": {
                    if (this.isLocalPlayerPartner()) {
                        EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                        float f = this.getSyncedYaw() + 180.0f;
                        entityPlayerSP.rotationYaw = f;
                        entityPlayerSP.prevRotationYaw = f;
                        entityPlayerSP.rotationPitch = 0.0f;
                        entityPlayerSP.prevRotationPitch = 0.0f;
                    }
                    break;
                }
                case "sexui": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "boostSound": {
                    Minecraft.getMinecraft().player.playSound(ModSounds.pickRandomSound(ModSounds.GIRLS_GALATH_LIGHTCHARGE), 1.0f, 1.0f);
                    Minecraft.getMinecraft().player.playSound(ModSounds.pickRandomSound(ModSounds.MISC_FLAP), 1.0f, 1.0f);
                    break;
                }
            }
        });
        animationData.addAnimationController(this.actionController);
        animationData.addAnimationController(this.eyesController);
        animationData.addAnimationController(this.movementController);
    }







    public static class a {
        boolean hasMaster(GalathEntity galathEntity) {
            return galathEntity.getRidingPlayer() != null;
        }

        @SubscribeEvent(priority=EventPriority.LOWEST)
    public void onCheckSpawn(LivingSpawnEvent.CheckSpawn checkSpawn) {
        Event.Result result = checkSpawn.getResult();
        if (result == Event.Result.DENY) {
            return;
        }
        if (checkSpawn.isSpawner()) {
            return;
        }
        Entity entity = checkSpawn.getEntity();
        if (!(entity instanceof EntityWitherSkeleton) && !(entity instanceof EntityBlaze)) {
            return;
        }
        BlockPos blockPos = entity.getPosition();
        World world = entity.world;
        if (!GalathEntity.isValidGalathSpawnPos(blockPos, world)) {
            return;
        }
        checkSpawn.setResult(Event.Result.DENY);
        GalathSpawnListData.addSpawnPosition(blockPos, GalathSpawnListData.galathSpawnPositions);
        GalathEntity galathEntity = new GalathEntity(world);
        galathEntity.setPositionAndUpdate(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        world.spawnEntity(galathEntity);
    }

        @SideOnly(value=Side.CLIENT)
        @SubscribeEvent
        public void onKeyInput(InputEvent.KeyInputEvent keyInputEvent) {
            Minecraft minecraft = Minecraft.getMinecraft();
             if (!minecraft.gameSettings.keyBindJump.isKeyDown()) {
                 return;
             }

             if (!GalathFlightHudOverlay.canBoost()) {
                 return;
             }

            try {
                for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
                     if (!girlEntity.world.isRemote) {
                         continue;
                     }

                     if (!(girlEntity instanceof GalathEntity)) {
                         continue;
                     }

                     if (!minecraft.player.getPersistentID().equals(((GalathEntity)girlEntity).getRidingPlayerUuid())) {
                         continue;
                     }

                    GalathFlightHudOverlay.consumeBoost();
                    girlEntity.setCurrentAction(SexAction.BOOST);
                    return;
                }
            }
            catch (ConcurrentModificationException concurrentModificationException) {
                // BUG (suspected): CME swallowed by ZKM; GirlEntity.getAllGirls() is a shared live list, so the boost lookup can silently abort.
            }
        }

        @SubscribeEvent
        public void onEntityMount(EntityMountEvent entityMountEvent) {
             if (entityMountEvent.isMounting()) {
                 return;
             }

            Entity entity = entityMountEvent.getEntityBeingMounted();
             if (!(entity instanceof GalathEntity)) {
                 return;
             }

             if (entity.world.isRemote) {
                 GalathFlightHudOverlay.beginHide();
                 return;
             }

            ((GalathEntity)entity).cancelRape();
        }

        @SubscribeEvent(priority=EventPriority.HIGH)
    public void onLivingDeath(LivingDeathEvent livingDeathEvent) {
        Entity entity = livingDeathEvent.getEntity();
        if (!(entity instanceof GalathEntity)) {
            return;
        }
        if (livingDeathEvent.getSource().equals(DamageSource.OUT_OF_WORLD)) {
            return;
        }
        GalathEntity galathEntity = (GalathEntity)entity;
        if (galathEntity.desummonTriggered) {
            return;
        }
        if (entity.world.isRemote) {
            return;
        }
        if (galathEntity.isOwned()) {
            ItemGalathCoin.desummonGalath(galathEntity);
            ModNetwork.network.sendToAllTracking((IMessage)new GalathDesummonPacket(galathEntity.getGirlUuid(), GalathOwnershipData.getMasterUuid(galathEntity)), (Entity)galathEntity);
            MiscUtil.runDelayedAsync(900, () -> GalathOwnershipData.despawnGalath(galathEntity));
            galathEntity.desummonTriggered = true;
        } else {
            galathEntity.paralyzeGalath(galathEntity.getCombatTracker().getFighter());
        }
        galathEntity.setHealth(1.0f);
        livingDeathEvent.setCanceled(true);
    }

        @SubscribeEvent
        public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent playerRespawnEvent) {
            EntityPlayerMP entityPlayerMP = (EntityPlayerMP)playerRespawnEvent.player;
            GirlEntity girlEntity = GirlEntity.getGirlByPartnerUuid(entityPlayerMP.getPersistentID(), true);
             if (!(girlEntity instanceof GalathEntity)) {
                 return;
             }

            GalathEntity galathEntity = (GalathEntity)girlEntity;
             galathEntity.setAttackTarget(null);
             ResetGirlPacket.Handler.resetGirl(girlEntity);
             ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(true), entityPlayerMP);
             girlEntity.setCurrentAction(null);
             if (galathEntity.currentGalathAction == null) {
                 return;
             }

            galathEntity.currentGalathAction.stop(galathEntity);
            galathEntity.currentGalathAction = null;
        }

        @SideOnly(value=Side.CLIENT)
        @SubscribeEvent
        public void onRenderWorldLast(RenderWorldLastEvent renderWorldLastEvent) {
            Minecraft minecraft = Minecraft.getMinecraft();
            RenderManager renderManager = minecraft.getRenderManager();
            float f = minecraft.getRenderPartialTicks();
            try {
                for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
                    EnergyBallEntity energyBallEntity;
                    Vec3d vec3d;
                    Vec3d vec3d2;
                     if (!(girlEntity instanceof GalathEntity)) {
                         continue;
                     }

                     if (!girlEntity.world.isRemote) {
                         continue;
                     }

                     if (girlEntity.getCurrentAction() != SexAction.SUMMON_SKELETON) {
                         continue;
                     }

                    double d = ((GalathEntity)girlEntity).attackActionTicks;
                     if (d < 9.0) {
                         continue;
                     }

                     if (d > 30.0) {
                         continue;
                     }

                    Vec3d vec3d3 = MathUtil.lerp(new Vec3d(girlEntity.lastTickPosX, girlEntity.lastTickPosY, girlEntity.lastTickPosZ), girlEntity.getPositionVector(), (double)f);
                    double d2 = (d - 9.0) / 21.0;
                    if (girlEntity.getDataManager().get(ENERGY_BALL_RIGHT_ACTIVE).booleanValue()) {
                        vec3d2 = girlEntity.getBonePosition("energyBallR");
                        vec3d = vec3d3.add(vec3d2);
                        energyBallEntity = new EnergyBallEntity(girlEntity.world, (GalathEntity)girlEntity);
                        energyBallEntity.renderScale = d2;
                        energyBallEntity.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
                        renderManager.renderEntity(energyBallEntity, 0.0, 0.0, 0.0, 0.0f, f, true);
                        energyBallEntity.setPosition(0.0, -500.0, 0.0);
                        energyBallEntity.setDead();
                    }
                    if (!girlEntity.getDataManager().get(ENERGY_BALL_LEFT_ACTIVE).booleanValue()) continue;
                    vec3d2 = girlEntity.getBonePosition("energyBallL");
                    vec3d = vec3d3.add(vec3d2);
                    energyBallEntity = new EnergyBallEntity(girlEntity.world, (GalathEntity)girlEntity);
                    energyBallEntity.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
                    energyBallEntity.renderScale = d2;
                    renderManager.renderEntity(energyBallEntity, 0.0, 0.0, 0.0, 0.0f, f, true);
                    energyBallEntity.setPosition(0.0, -500.0, 0.0);
                    energyBallEntity.setDead();
                }
            }
            catch (ConcurrentModificationException concurrentModificationException) {
                // BUG (suspected): CME swallowed by ZKM; GirlEntity.getAllGirls() is a shared live list, so the energy-ball render pass can silently abort.
            }
            GlStateManager.enableLighting();
            GlStateManager.enableDepth();
            GlStateManager.enableAlpha();
        }

        boolean hasSpaceBesideBed(World world, BlockPos blockPos, EnumFacing enumFacing) {
            if (enumFacing == EnumFacing.NORTH) {
                blockPos = blockPos.west();
                 if (this.isBlockClear(world, blockPos)) {
                     return false;
                 }

                 if (this.isBlockClear(world, blockPos.up())) {
                     return false;
                 }

                 if (this.isBlockClear(world, blockPos.south())) {
                     return false;
                 }

                 if (this.isBlockClear(world, blockPos.south().up())) {
                     return false;
                 }

                return true;
            }
            if (enumFacing == EnumFacing.WEST) {
                blockPos = blockPos.south();
                 if (this.isBlockClear(world, blockPos)) {
                     return false;
                 }

                 if (this.isBlockClear(world, blockPos.up())) {
                     return false;
                 }

                 if (this.isBlockClear(world, blockPos.east())) {
                     return false;
                 }

                 if (this.isBlockClear(world, blockPos.east().up())) {
                     return false;
                 }

                return true;
            }
            if (enumFacing == EnumFacing.SOUTH) {
                blockPos = blockPos.east();
                 if (this.isBlockClear(world, blockPos)) {
                     return false;
                 }

                 if (this.isBlockClear(world, blockPos.up())) {
                     return false;
                 }

                 if (this.isBlockClear(world, blockPos.north())) {
                     return false;
                 }

                 if (this.isBlockClear(world, blockPos.north().up())) {
                     return false;
                 }

                return true;
            }
            if (enumFacing == EnumFacing.EAST) {
                blockPos = blockPos.north();
                 if (this.isBlockClear(world, blockPos)) {
                     return false;
                 }

                 if (this.isBlockClear(world, blockPos.up())) {
                     return false;
                 }

                 if (this.isBlockClear(world, blockPos.west())) {
                     return false;
                 }

                 if (this.isBlockClear(world, blockPos.west().up())) {
                     return false;
                 }

                return true;
            }
            Main.LOGGER.error("Weird bed orientation, when checking for space next to bed, on galaths morning blowjob animation: " + enumFacing.getName());
            return false;
        }

        boolean isBlockClear(World world, BlockPos blockPos) {
            Block block = world.getBlockState(blockPos).getBlock();
            for (Class<?> clazz : PASSABLE_BLOCK_CLASSES) {
                 if (!clazz.isInstance(block)) continue;
                 return false;

            }
            return true;
        }

        @SubscribeEvent
        public void onPlayerWakeUp(PlayerWakeUpEvent playerWakeUpEvent) {
            float f;
            EntityPlayer entityPlayer = playerWakeUpEvent.getEntityPlayer();
             if (entityPlayer.world.isRemote) {
                 return;
             }

             if (!GalathOwnershipData.canDoMorningBlowjob(entityPlayer.getPersistentID(), entityPlayer.world)) {
                 return;
             }

            Vec3d vec3d = entityPlayer.getPositionVector();
            BlockPos blockPos = new BlockPos(vec3d);
            EnumFacing enumFacing = entityPlayer.world.getBlockState(blockPos).getValue(BlockHorizontal.FACING);
             if (!this.hasSpaceBesideBed(entityPlayer.world, blockPos, enumFacing)) {
                 entityPlayer.sendMessage(new TextComponentString(String.format("%sFor Galath and Manglelie to %swake you up with a blowjob%s, you have to provide enough space to the %sright side%s of your bed. This includes the %stop and bottom half%s of the bed.", new Object[]{TextFormatting.GRAY, TextFormatting.DARK_RED, TextFormatting.GRAY, TextFormatting.DARK_RED, TextFormatting.GRAY, TextFormatting.DARK_RED, TextFormatting.GRAY})));
                 return;
             }

            switch (entityPlayer.world.getBlockState(blockPos).getValue(BlockHorizontal.FACING)) {
                default: {
                    f = 0.0f;
                    break;
                }
                case NORTH: {
                    f = 180.0f;
                    break;
                }
                case EAST: {
                    f = -90.0f;
                    break;
                }
                case WEST: {
                    f = 90.0f;
                }
            }
            Vec3d vec3d2 = new Vec3d((double)blockPos.getX() + 0.5, blockPos.getY(), (double)blockPos.getZ() + 0.5);
            UUID uUID = GalathOwnershipData.getGalathUuid(entityPlayer);
             if (uUID != null) {
                 GalathOwnershipData.despawnGalath((GalathEntity)GirlEntity.getGirlByUuidServer(uUID));
             }

            GalathEntity galathEntity = new GalathEntity(entityPlayer.world, entityPlayer, vec3d, true);
            galathEntity.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
            entityPlayer.world.spawnEntity(galathEntity);
            GalathOwnershipData.registerOwnership(entityPlayer, galathEntity);
            galathEntity.trySpawnManglelie();
            galathEntity.setTargetPosition(vec3d2);
            galathEntity.setSyncedYaw(f);
            galathEntity.setShouldBeAtTargetPos(true);
            galathEntity.setPartnerUuid(entityPlayer.getPersistentID());
            galathEntity.setCurrentAction(SexAction.MORNING_BLOWJOB_SLOW);
            ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(false), (EntityPlayerMP)entityPlayer);
            MiscUtil.runDelayedAsync(500, () -> {
                entityPlayer.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
                ModNetwork.network.sendTo((IMessage)new SetPlayerCamPacket(-10.0f, f + 180.0f + 5.0f, 0), (EntityPlayerMP)entityPlayer);
            });
        }

    }
}

