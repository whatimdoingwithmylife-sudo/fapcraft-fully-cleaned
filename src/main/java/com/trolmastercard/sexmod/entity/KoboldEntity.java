/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Optional
 *  javax.annotation.Nullable
 *  javax.vecmath.Vector4d
 *  net.minecraftforge.event.entity.living.LivingDeathEvent
 *  net.minecraftforge.event.entity.living.LivingHurtEvent
 *  net.minecraftforge.event.world.WorldEvent$Unload
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 *  net.minecraftforge.fml.common.gameevent.TickEvent$ClientTickEvent
 *  net.minecraftforge.fml.common.network.NetworkRegistry$TargetPoint
 *  net.minecraftforge.fml.common.network.simpleimpl.IMessage
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 *  net.minecraftforge.items.ItemStackHandler
 */
package com.trolmastercard.sexmod.entity;

import com.google.common.base.Optional;
import com.trolmastercard.sexmod.EyeAndKoboldColor;
import com.trolmastercard.sexmod.Main;
import com.trolmastercard.sexmod.ModConstants;
import com.trolmastercard.sexmod.client.gui.GirlActionMenuScreen;
import com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay;
import com.trolmastercard.sexmod.client.gui.KoboldTribeNamingScreen;
import com.trolmastercard.sexmod.client.gui.ScreenWipeTransitionOverlay;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.HornyPotion;
import com.trolmastercard.sexmod.entity.IKoboldNest;
import com.trolmastercard.sexmod.entity.ISexReadyGirl;
import com.trolmastercard.sexmod.entity.KoboldName;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.RandomizedAppearanceGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.entity.ai.OpenDoorAI;
import com.trolmastercard.sexmod.entity.ai.ToggleableWatchClosestAI;
import com.trolmastercard.sexmod.entity.tribe.TribeManager;
import com.trolmastercard.sexmod.entity.tribe.TribeState;
import com.trolmastercard.sexmod.entity.tribe.TribeTask;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.item.CampfireFireBlock;
import com.trolmastercard.sexmod.item.ItemDragonStaff;
import com.trolmastercard.sexmod.item.ItemKoboldEgg;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.network.GetTribeUIValuesPacket;
import com.trolmastercard.sexmod.network.ResetAnimationControllerPacket;
import com.trolmastercard.sexmod.network.SendBlocksPacket;
import com.trolmastercard.sexmod.network.SpawnParticlePacket;
import com.trolmastercard.sexmod.network.TeleportPlayerPacket;
import com.trolmastercard.sexmod.render.KoboldNpcRenderer;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.Point2I;
import com.trolmastercard.sexmod.util.WorldUtil;
import com.trolmastercard.sexmod.util.VectorUtil;
import com.google.common.base.Optional;
import java.util.ArrayList;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import javax.vecmath.Vector4d;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.BlockLog;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.resource.GeckoLibCache;

public class KoboldEntity
extends RandomizedAppearanceGirlEntity
implements ISexReadyGirl,
IInventory,
IKoboldNest {
    public static final EyeAndKoboldColor DEFAULT_COLOR = EyeAndKoboldColor.PURPLE;
    public static final float BASE_BODY_SIZE = 0.25f;
    static final int MAX_PATHFIND_RANGE = 20;
    static final int TREE_SPACING = 2;
    static final int TRIBE_DEFENSE_RANGE = 30;
    static final int ATTACK_DURATION = 84;
    static final int ATTACK_HIT_TICK = 32;
    static final int ATTACK_DAMAGE = 5;
    static final float ATTACK_REACH = 1.5f;
    static final float LEADER_MAX_DISTANCE = 20.0f;
    static final double PLAYER_SENSE_RANGE = 10.0;
    static final double INTERACT_RANGE = 2.0;
    static final double MAX_HEIGHT_DIFF = 3.0;
    static final int INVENTORY_FULL_MSG_COOLDOWN = 300;
    static final int WANDER_RADIUS = 5;
    static final int IDLE_WANDER_TIMEOUT_TICKS = 100;
    static final int MINE_TASK_DURATION = 100;
    static final int CAMPFIRE_WANDER_OFFSET = 2;
    static final float REGEN_AMOUNT = 2.0f;
    static final int GREETING_COOLDOWN_TICKS = 300;
    static final float BASE_MOVE_SPEED = 0.2f;
    static final double SPRINT_FOLLOW_SPEED = 0.7;
    static final int MATING_CUM_DURATION = 142;
    public static final DataParameter<Float> SIZE = EntityDataManager.createKey(KoboldEntity.class, DataSerializers.FLOAT).getSerializer().createKey(122);
    public static final DataParameter<String> NAME = EntityDataManager.createKey(KoboldEntity.class, DataSerializers.STRING).getSerializer().createKey(123);
    public static final DataParameter<Boolean> TRIBE_IN_DANGER = EntityDataManager.createKey(KoboldEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(124);
    public static final DataParameter<Boolean> IS_LEADER = EntityDataManager.createKey(KoboldEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(125);
    public static final DataParameter<String> TRIBE_NAME = EntityDataManager.createKey(KoboldEntity.class, DataSerializers.STRING).getSerializer().createKey(126);
    public static final DataParameter<Boolean> TRIBE_FOLLOW_MODE = EntityDataManager.createKey(KoboldEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(127);
    public static final DataParameter<Boolean> CHOPPING_TREE = EntityDataManager.createKey(KoboldEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(128);
    public static final DataParameter<Optional<UUID>> TRIBE_ID = EntityDataManager.createKey(KoboldEntity.class, DataSerializers.OPTIONAL_UNIQUE_ID).getSerializer().createKey(129);
    public static final int BLOCK_BREAK_DELAY_TICKS = 24;
    public static double baseMaxHealth = 69.0;
    public static List<Vector4d> tribeWaypoints = new ArrayList<Vector4d>();
    ItemStackHandler inventory = new ItemStackHandler(27);
    public String cachedBodyColor = null;
    boolean skipNextMenuCloseReset = false;
    int attackCooldownTicks = 0;
    int attackTicks = 0;
    boolean sexApproachRequested = false;
    int sexApproachTicks = 0;
    int regenTicks = 0;
    float lastMasterDistance = Float.MAX_VALUE;
    static long lastGreetingTime = Long.MIN_VALUE;
    String[] insults = new String[]{"What the fuck did you just fucking say about me, you little bitch? I'll have you know I graduated top of my class in the Navy Seals, and I've been involved in numerous secret raids on Al-Quaeda, and I have over 300 confirmed kills. I am trained in gorilla warfare and I'm the top sniper in the entire US armed forces. You are nothing to me but just another target. I will wipe you the fuck out with precision the likes of which has never been seen before on this Earth, mark my fucking words. You think you can get away with saying that shit to me over the Internet? Think again, fucker. As we speak I am contacting my secret network of spies across the USA and your IP is being traced right now so you better prepare for the storm, maggot. The storm that wipes out the pathetic little thing you call your life. You're fucking dead, kid. I can be anywhere, anytime, and I can kill you in over seven hundred ways, and that's just with my bare hands. Not only am I extensively trained in unarmed combat, but I have access to the entire arsenal of the United States Marine Corps and I will use it to its full extent to wipe your miserable ass off the face of the continent, you little shit. If only you could have known what unholy retribution your little \"lever\"comment was about to bring down upon you, maybe you would have held your fucking tongue. But you couldn't, you didn't, and now you're paying the price, you goddamn idiot. I will shit fury all over you and you will drown in it. You're fucking dead, kiddo.", "suck my iron cock you worthless piece of shit!", "you'll die a fucking virgin!", "not even Johnny sins would wanna stick his cock up ur ass", "fuck you with ur borderline illegal fetishes!", "ur cum tastes terrible!", "I've always faked my orgasms when having sex with you!", "Not even Jenny would fuck you for 6 diamonds!", "U look like u'd use a shovel to mine diamonds, fucking idiot!", "Why tf does ur cock smell like my asshole???", "do all of us a favor and hit [ALT]+[F4]!", "I'm about to say the N word!", "you are under attack retard", "Eat my ass!", "my tongue is longer than ur fucking dick bitch!", "Ligma titties!", "touch some grass bitch!"};
    IBlockState originalCampfireGroundState = null;
    IBlockState originalCampfireBlockState = null;
    BlockPos campfireWanderPos = null;
    boolean workingMode = true;
    Vec3d lastStuckCheckPos = Vec3d.ZERO;
    BlockPos wanderTargetPos = null;
    BlockPos mineTargetPos = null;
    int digTicks = 0;
    int mineDurationTicks = 0;
    int mineApproachTicks = 0;
    int inventoryFullMsgCooldown = 0;
    boolean blockedByFullInventory = false;
    BlockPos randomWanderPos = null;
    int wanderIdleTicks = 0;
    int chopWindupTicks = 24;
    int treeChopTicks = 0;
    ItemStack saplingStack = null;
    public boolean editedColorManually = false;
    int eggLayTimer = -1;
    boolean blowjobLeftSide = true;
    boolean blowjobSwitchActive = false;
    public boolean renderEgg = false;
    int moanSoundCounter = 0;

    public KoboldEntity(World world) {
        super(world);
        this.setSize(0.5f, 0.99f);
    }

    KoboldEntity(World world, UUID uUID, float f) {
        this(world);
        this.syncedData.set(TRIBE_ID, Optional.of(uUID));
        this.syncedData.set(SIZE, Float.valueOf(f));
    }

    public static KoboldEntity create(World world, UUID uUID) {
        float f = KoboldEntity.randomBodySize();
        return KoboldEntity.create(world, uUID, f);
    }

    public static KoboldEntity create(World world, UUID uUID, float f) {
        baseMaxHealth = 10.0 - (double)f * 25.0;
        return new KoboldEntity(world, uUID, f);
    }

    @Override
    protected String generateModelSeed(StringBuilder stringBuilder) {
        KoboldEntity.appendRandomIntExclusive(stringBuilder, 8);
        KoboldEntity.appendRandomIntExclusive(stringBuilder, 3);
        KoboldEntity.appendGaussianValue(stringBuilder);
        KoboldEntity.appendGaussianValue(stringBuilder);
        KoboldEntity.appendRandomIntInclusive(stringBuilder, 2);
        KoboldEntity.appendRandomIntInclusive(stringBuilder, 2);
        KoboldEntity.appendRandomIntInclusive(stringBuilder, 1);
        KoboldEntity.appendRandomIntInclusive(stringBuilder, 1);
        return stringBuilder.toString();
    }

    @Override
    public ArrayList<Integer> getAppearanceOptionCounts() {
        return new ArrayList<Integer>(){
            {
                this.add(101);
                this.add(EyeAndKoboldColor.values().length);
                this.add(EyeAndKoboldColor.values().length);
                this.add(8);
                this.add(3);
                this.add(101);
                this.add(101);
                this.add(3);
                this.add(3);
                this.add(4);
                this.add(2);
            }
        };
    }

    @Override
    public ArrayList<Integer> getCurrentAppearanceIndices() {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        arrayList.add(Math.round(this.syncedData.get(SIZE).floatValue() * 100.0f / 0.25f));
        arrayList.add(EyeAndKoboldColor.indexOf(EyeAndKoboldColor.safeValueOf((String)this.syncedData.get(BODY_COLOR))));
        arrayList.add(EyeAndKoboldColor.indexOf(EyeAndKoboldColor.safeValueOf((Vec3i)this.syncedData.get(EYE_COLOR))));
        return arrayList;
    }

    @Override
    public void applyAppearanceIndices(List<Integer> list) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < list.size(); ++i) {
            int intValue = list.get(i);
            switch (i) {
                case 0: {
                    this.syncedData.set(SIZE, Float.valueOf(intValue / 100.0f * 0.25f));
                    break;
                }
                case 1: {
                    String currentColor = this.syncedData.get(BODY_COLOR);
                    String newColor = EyeAndKoboldColor.values()[intValue].toString();
                    if (!newColor.equals(currentColor)) {
                        this.editedColorManually = true;
                    }
                    this.syncedData.set(BODY_COLOR, newColor);
                    break;
                }
                case 2: {
                    this.syncedData.set(EYE_COLOR, new BlockPos(EyeAndKoboldColor.values()[intValue].getMainColor()));
                    break;
                }
                default: {
                    RandomizedAppearanceGirlEntity.appendPaddedInt(stringBuilder, intValue);
                }
            }
        }
        this.syncedData.set(MODEL_SEED, stringBuilder.toString());
        KoboldNpcRenderer.clearBoneColorCache();
    }

    void applyQueuedAppearance() {
        if (this.customModelEntries == null) {
            return;
        }
        final StringBuilder sb = new StringBuilder();
        for (int i = 0; i < this.customModelEntries.size(); ++i) {
            final int intValue = this.customModelEntries.get(i).getValue().getValue();
            switch (i) {
                case 0: {
                    this.syncedData.set(SIZE, intValue / 100.0f * 0.25f);
                    continue;
                }
                case 1: {
                    this.syncedData.set(BODY_COLOR, EyeAndKoboldColor.values()[intValue].toString());
                    continue;
                }
                case 2: {
                    this.syncedData.set(EYE_COLOR, new BlockPos(EyeAndKoboldColor.values()[intValue].getMainColor()));
                    continue;
                }
            }
            RandomizedAppearanceGirlEntity.appendPaddedInt(sb, intValue);
        }
        this.syncedData.set(MODEL_SEED, sb.toString());
        KoboldNpcRenderer.clearBoneColorCache();
    }

    @Override
    public Point2I getCustomizationIconUV(int index) {
        switch (index) {
            case 0: {
                return new Point2I(160, 0);
            }
            case 1: {
                return new Point2I(180, 0);
            }
            case 2: {
                return new Point2I(200, 0);
            }
            case 3: {
                return new Point2I(220, 0);
            }
            case 4: {
                return new Point2I(227, 20);
            }
            case 5: {
                return new Point2I(140, 40);
            }
            case 6: {
                return new Point2I(160, 40);
            }
            case 7: {
                return new Point2I(180, 40);
            }
            case 8: {
                return new Point2I(227, 40);
            }
            case 9: {
                return new Point2I(0, 130);
            }
            case 10: {
                return new Point2I(20, 130);
            }
        }
        return Point2I.ORIGIN;
    }

    @Override
    public String getCharacterName() {
        return this.syncedData.get(NAME);
    }

    @Override
    public float getNameplateOffset() {
        return 0.2f - (0.25f - this.syncedData.get(SIZE).floatValue());
    }

    @Override
    public float getEyeHeight() {
        return 0.94f;
    }

    public static float randomBodySize() {
        return (float)(Math.random() * 0.25);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        EyeAndKoboldColor eyeAndKoboldColor = EyeAndKoboldColor.values()[this.getRNG().nextInt(EyeAndKoboldColor.values().length)];
        this.syncedData.register(EYE_COLOR, new BlockPos(eyeAndKoboldColor.getMainColor()));
        this.syncedData.register(BODY_COLOR, DEFAULT_COLOR.name());
        this.syncedData.register(TRIBE_ID, Optional.absent());
        this.syncedData.register(SIZE, Float.valueOf(0.0f));
        this.syncedData.register(NAME, KoboldName.values()[this.getRNG().nextInt(KoboldName.values().length)].toString());
        this.syncedData.register(TRIBE_IN_DANGER, false);
        this.syncedData.register(IS_LEADER, false);
        this.syncedData.register(TRIBE_NAME, "null");
        this.syncedData.register(TRIBE_FOLLOW_MODE, false);
        this.syncedData.register(CHOPPING_TREE, false);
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
    protected float getJumpUpwardsMotion() {
        return 0.45f;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(baseMaxHealth);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.5);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(30.0);
    }

    @Override
    public boolean canBePushed() {
        return true;
    }

    @Override
    protected boolean processInteract(EntityPlayer entityPlayer, EnumHand enumHand) {
        if (this.getPartnerUuid() != null) {
            return false;
        }
        ItemStack itemStack2 = entityPlayer.getHeldItem(EnumHand.MAIN_HAND);
        if (!itemStack2.getItem().equals(Items.NAME_TAG)) {
            itemStack2 = entityPlayer.getHeldItem(EnumHand.OFF_HAND);
        }
        if (itemStack2.getItem().equals(Items.NAME_TAG) && entityPlayer.getPersistentID().toString().equals(this.syncedData.get(MASTER))) {
            this.syncedData.set(NAME, itemStack2.getDisplayName());
            itemStack2.shrink(1);
            return true;
        }
        if (this.syncedData.get(TRIBE_IN_DANGER).booleanValue()) {
            return false;
        }
        if (this.getCurrentAction() == SexAction.SLEEP) {
            return false;
        }
        ItemStack itemStack = entityPlayer.getHeldItem(EnumHand.MAIN_HAND);
        if (itemStack.getItem() != ItemDragonStaff.INSTANCE) {
            itemStack = entityPlayer.getHeldItem(EnumHand.OFF_HAND);
        }
        if (!this.hasMaster() && itemStack.getItem() == ItemDragonStaff.INSTANCE) {
            // Masterless kobold: bind her to a tribe with the dragon staff (client opens the naming screen).
            if (this.world.isRemote) {
                Optional<UUID> optional = this.syncedData.get(TRIBE_ID);
                if (optional.isPresent() && tribeWaypoints.isEmpty()) {
                    this.openTribeNamingScreen((UUID)optional.get());
                }
            }
            return true;
        }
        if (this.hasMaster() && itemStack.getItem() == ItemDragonStaff.INSTANCE && this.syncedData.get(MASTER).equals(entityPlayer.getPersistentID().toString())) {
            entityPlayer.openGui(Main.instance, 1, this.world, this.getPosition().getX(), this.getPosition().getY(), this.getPosition().getZ());
            return true;
        }
        if (!this.world.isRemote) {
            this.setPartnerUuid(entityPlayer.getPersistentID());
            this.getNavigator().clearPath();
            this.setSyncedYaw((float)(Math.atan2(this.posZ - entityPlayer.posZ, this.posX - entityPlayer.posX) * 57.29577951308232 + 90.0));
            this.setTargetPosition(new Vec3d(this.posX, Math.floor(this.posY), this.posZ));
            this.syncedData.set(SHOULD_BE_AT_TARGET_POS, true);
            this.setCurrentAction(SexAction.NULL);
            return true;
        }
        if (this.hasMaster() && this.syncedData.get(MASTER).equals(entityPlayer.getPersistentID().toString())) {
            this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_MASTER);
        }
        this.onPlayerInteract(entityPlayer);
        return true;
    }

    @SideOnly(value=Side.CLIENT)
    void openTribeNamingScreen(UUID uUID) {
        Minecraft.getMinecraft().displayGuiScreen(new KoboldTribeNamingScreen(uUID));
    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public boolean onPlayerInteract(EntityPlayer entityPlayer) {
        if (this.hasMaster() && entityPlayer.getPersistentID().toString().equals(this.syncedData.get(MASTER))) {
            Minecraft.getMinecraft().displayGuiScreen(new GirlActionMenuScreen(this, entityPlayer, new String[]{"anal", "oral", "mating"}, null, false));
            return true;
        }
        if (this.getActivePotionEffect(HornyPotion.HORNY_POTION) != null) {
            Minecraft.getMinecraft().displayGuiScreen(new GirlActionMenuScreen(this, entityPlayer, new String[]{"anal", "oral"}, null, false));
            return true;
        }
        Minecraft.getMinecraft().displayGuiScreen(new GirlActionMenuScreen(this, entityPlayer, new String[]{"anal", "oral"}, new ItemStack[]{new ItemStack(Items.GOLD_INGOT, 3), new ItemStack(Items.IRON_PICKAXE)}, false));
        return true;
    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public void onActionMenuOpened() {
         if (this.skipNextMenuCloseReset) {
             this.skipNextMenuCloseReset = false;
             return;
         }

        this.setPartnerUuid(null);
        this.sendDataParameterChange("shouldbeattargetpos", "false");
    }

    @Override
    public void endInteraction() {
        this.renderEgg = false;
        super.endInteraction();
    }

    protected void startSexInteraction(boolean bl, UUID uUID) {
        super.startInteraction(bl, true, uUID);
        AnimationInputLock.setInputEnabled(false);
    }

    @Override
    public void onActionMenuClick(String string, UUID uUID) {
         this.skipNextMenuCloseReset = true;
         if ("oral".equals(string)) {
             this.sendDataParameterChange("animationFollowUp", SexAction.STARTBLOWJOB.toString());
             this.startSexInteraction(true, uUID);
         }

         if ("anal".equals(string)) {
             this.sendDataParameterChange("animationFollowUp", SexAction.KOBOLD_ANAL_START.toString());
             this.startSexInteraction(true, uUID);
         }

         if ("mating".equals(string)) {
             this.sendDataParameterChange("animationFollowUp", SexAction.MATING_PRESS_START.toString());
             this.startSexInteraction(true, uUID);
         }

    }

    @Override
    public void getReadyForSex() {
        this.sexApproachRequested = true;
        this.syncedData.set(SHOULD_BE_AT_TARGET_POS, false);
    }

    @Override
    protected void onAppearanceChanged() {
        KoboldNpcRenderer.clearBoneColorCache();
    }

    boolean updateSexApproach() {
         if (!this.sexApproachRequested) {
             return false;
         }

        ++this.sexApproachTicks;
        this.noClip = false;
        this.setNoGravity(false);
        if (this.sexApproachTicks > 40) {
            this.sexApproachRequested = false;
            this.sexApproachTicks = 0;
            EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(this.getPartnerUuid());
            this.setSyncedYaw(entityPlayer.rotationYaw + 180.0f);
            this.syncedData.set(SHOULD_BE_AT_TARGET_POS, true);
            entityPlayer.noClip = true;
            entityPlayer.setNoGravity(true);
            this.noClip = true;
            this.setNoGravity(true);
            this.getNavigator().clearPath();
            this.handleQueuedAction();
            return true;
        }
        this.rotationYaw = this.getSyncedYaw().floatValue();
        this.setNoGravity(false);
        Vec3d vec3d = MathUtil.stepTowards(this.getPositionVector(), this.getTargetPosition(), 40 - this.sexApproachTicks);
        this.setPosition(vec3d.x, vec3d.y, vec3d.z);
        this.setCurrentAction(SexAction.NULL);
        Optional<UUID> optional = this.syncedData.get(TRIBE_ID);
         if (!optional.isPresent()) {
             return true;
         }

        Collection<TribeTask> collection = TribeManager.getTasks((UUID)optional.get());
         if (collection == null) {
             return true;
         }

        for (TribeTask tribeTask : collection) {
            tribeTask.removeWorker(this);
        }
        return true;
    }

    void updateEggLaying(UUID uUID) {
         if (this.eggLayTimer == -1) {
             return;
         }

         if (++this.eggLayTimer < 132) {
             return;
         }

         this.eggLayTimer = -1;
         if (this.getCurrentAction() != SexAction.MATING_PRESS_CUM) {
             return;
         }

        UUID uUID2 = this.getPartnerUuid();
         if (uUID2 == null) {
             return;
         }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(uUID2);
         if (entityPlayer == null) {
             return;
         }

        EyeAndKoboldColor eyeAndKoboldColor = TribeManager.getTribeColor(uUID);
        ItemStack itemStack = new ItemStack(ItemKoboldEgg.INSTANCE, 1, eyeAndKoboldColor.getWoolMeta());
        NBTTagCompound nBTTagCompound = itemStack.getTagCompound();
        if (nBTTagCompound == null) {
            nBTTagCompound = new NBTTagCompound();
        }
        nBTTagCompound.setString("tribeID", uUID.toString());
        nBTTagCompound.setString("tribeColor", eyeAndKoboldColor.toString());
        itemStack.setTagCompound(nBTTagCompound);
        entityPlayer.inventory.addItemStackToInventory(itemStack);
    }

    @Override
    public void updateAITasks() {
        super.updateAITasks();
        this.blockedByFullInventory = false;
        Optional<UUID> optional = this.syncedData.get(TRIBE_ID);
        if (optional.isPresent()) {
            this.updateEggLaying((UUID)optional.get());
            TribeManager.refreshLeader((UUID)optional.get());
            EntityPlayer entityPlayer = this.getMasterPlayer();
            if (entityPlayer != null) {
                TribeManager.setTribeMasterId((UUID)optional.get(), entityPlayer.getPersistentID());
            }
        }
        if (this.updateSexApproach()) {
            return;
        }
        if (this.getPartnerUuid() != null) {
            return;
        }
        if (this.syncedData.get(TRIBE_IN_DANGER).booleanValue()) {
            this.regenTicks = 0;
        } else if (this.getHealth() != this.getMaxHealth()) {
            if (++this.regenTicks >= 100) {
                this.setHealth(this.getHealth() + REGEN_AMOUNT);
                this.regenTicks = 0;
                ModNetwork.network.sendToAllTracking((IMessage)new SpawnParticlePacket(this.getGirlUuid(), EnumParticleTypes.HEART.getParticleName()), (Entity)this);
            }
        }
        if (!this.syncedData.get(SHOULD_BE_AT_TARGET_POS).booleanValue()) {
            this.setNoGravity(false);
        }
        if (!optional.isPresent()) {
            return;
        }
        --this.attackCooldownTicks;
        if (this.getCurrentAction() != SexAction.ATTACK) {
            this.syncedData.set(TRIBE_IN_DANGER, this.defendTribeFromEnemies((UUID)optional.get(), false));
            this.syncedData.set(IS_LEADER, TribeManager.isLeader((UUID)optional.get(), this));
            this.syncedData.set(TRIBE_FOLLOW_MODE, TribeManager.isFollowing((UUID)optional.get()));
            this.updateTribeBehavior();
            this.syncBodyColorWithTribe();
            this.watchClosestAI.enabled = this.shouldWatchClosest();
            return;
        }
        this.getNavigator().clearPath();
        this.rotationYaw = this.getSyncedYaw().floatValue();
        this.rotationYawHead = this.getSyncedYaw().floatValue();
        ++this.attackTicks;
        if (22 == this.attackTicks) {
            this.onAttackSwing();
        }
        if (ATTACK_HIT_TICK == this.attackTicks) {
            HashSet<EntityLivingBase> attackTargets = TribeManager.getAttackTargets((UUID)optional.get());
            HashSet<EntityLivingBase> deadTargets = new HashSet<EntityLivingBase>();
            for (EntityLivingBase entityLivingBase : attackTargets) {
                if (entityLivingBase.getDistance(this) > 2.0f) {
                    continue;
                }
                entityLivingBase.attackEntityFrom(DamageSource.causeMobDamage(this), ATTACK_DAMAGE);
                if (!entityLivingBase.isDead) {
                    continue;
                }
                deadTargets.add(entityLivingBase);
            }
            for (EntityLivingBase entityLivingBase : deadTargets) {
                TribeManager.removeAttackTarget((UUID)optional.get(), entityLivingBase);
            }
        }
        if (ATTACK_DURATION <= this.attackTicks) {
            this.setCurrentAction(SexAction.NULL);
            this.syncedData.set(SHOULD_BE_AT_TARGET_POS, false);
            this.attackTicks = 0;
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        this.approachStaffHolder();
        this.lookAtPartner();
        this.lookAtMasterWhileFollowing();
        this.greetMasterOnApproach();
        this.applyQueuedAppearance();
    }

    void greetMasterOnApproach() {
        if (!this.world.isRemote) {
            return;
        }
        if (this.world.getTotalWorldTime() - (long)GREETING_COOLDOWN_TICKS < lastGreetingTime) {
            return;
        }
        if (!this.hasMaster()) {
            return;
        }
        if (this.getCurrentAction() != SexAction.NULL) {
            return;
        }
        if (!"".equals(this.syncedData.get(QUEUED_ACTION))) {
            return;
        }
        if (this.syncedData.get(TRIBE_FOLLOW_MODE).booleanValue()) {
            return;
        }
        String string = (String)this.syncedData.get(MASTER);
        EntityPlayer entityPlayer = this.world.getClosestPlayerToEntity(this, 10.0);
        if (entityPlayer == null) {
            this.lastMasterDistance = Float.MAX_VALUE;
            return;
        }
        if (!entityPlayer.getPersistentID().toString().equals(string)) {
            return;
        }
        float f = this.getDistance(entityPlayer);
        if (f < 2.0f && this.lastMasterDistance > 2.0f) {
            this.playKoboldSound(ModSounds.pickRandomSound(ModSounds.GIRLS_KOBOLD_HEYMASTER));
            this.displayChatLocally("Hey master!");
            lastGreetingTime = this.world.getTotalWorldTime();
        }
        this.lastMasterDistance = f;
    }

    void lookAtMasterWhileFollowing() {
         if (!this.world.isRemote) {
             return;
         }

         if (this.getCurrentAction() == SexAction.SLEEP) {
             return;
         }

         if (!this.syncedData.get(TRIBE_FOLLOW_MODE).booleanValue()) {
             return;
         }

         if (!this.hasMaster()) {
             return;
         }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(UUID.fromString((String)this.syncedData.get(MASTER)));
         if (entityPlayer == null) {
             return;
         }

        this.lookAtPlayer(entityPlayer);
    }

    void approachStaffHolder() {
        if (this.syncedData.get(TRIBE_IN_DANGER).booleanValue()) {
            return;
        }
        if (this.hasMaster()) {
            return;
        }
        Optional<UUID> optional = this.syncedData.get(TRIBE_ID);
        if (!optional.isPresent()) {
            return;
        }
        for (EntityPlayer entityPlayer : this.world.playerEntities) {
            double d = entityPlayer.getPositionVector().distanceTo(this.getPositionVector());
            double d2 = d;
            if (!this.world.isRemote) {
                for (KoboldEntity object : TribeManager.getMembers((UUID)optional.get())) {
                    double d3 = entityPlayer.getPositionVector().distanceTo(object.getPositionVector());
                    if (d3 < d2) {
                        d2 = d3;
                    }
                }
            }
            if (d2 > PLAYER_SENSE_RANGE) {
                continue;
            }
            if (entityPlayer.getHeldItem(EnumHand.MAIN_HAND).getItem() != ItemDragonStaff.INSTANCE && entityPlayer.getHeldItem(EnumHand.OFF_HAND).getItem() != ItemDragonStaff.INSTANCE) {
                return;
            }
            PathNavigate pathNavigate = this.getNavigator();
            pathNavigate.clearPath();
            if (this.world.isRemote) {
                this.lookAtPlayer(entityPlayer);
                return;
            }
            if (d > 2.0) {
                BlockPos blockPos = this.shortenTargetPos(entityPlayer.getPosition());
                pathNavigate.tryMoveToXYZ(blockPos.getX(), blockPos.getY(), blockPos.getZ(), 0.35f);
            }
            return;
        }
    }

    @Override
    protected void handleQueuedAction() {
        String string = this.syncedData.get(GirlEntity.QUEUED_ACTION);
        boolean bl = this.getActivePotionEffect(HornyPotion.HORNY_POTION) == null;
        if (this.hasMaster() && this.syncedData.get(MASTER).equals(this.getPartnerUuid().toString())) {
            bl = false;
        }
        if (string.equals(SexAction.STARTBLOWJOB.toString())) {
            if (!bl || this.getCurrentAction() == SexAction.PAYMENT) {
                this.setCurrentAction(SexAction.STARTBLOWJOB);
            } else {
                this.setCurrentAction(SexAction.PAYMENT);
            }
        } else if (string.equals(SexAction.KOBOLD_ANAL_START.toString())) {
            if (!bl || this.getCurrentAction() == SexAction.PAYMENT) {
                this.setCurrentAction(SexAction.KOBOLD_ANAL_START);
            } else {
                this.setCurrentAction(SexAction.PAYMENT);
            }
        } else {
            this.setCurrentAction(SexAction.PAYMENT);
        }
        if (string.equals(SexAction.MATING_PRESS_START.toString())) {
            this.setCurrentAction(SexAction.MATING_PRESS_START);
        }
    }

    void lookAtPartner() {
         if (!this.world.isRemote) {
             return;
         }

        UUID uUID = this.getPartnerUuid();
         if (uUID == null) {
             return;
         }

         if (!((Boolean)this.syncedData.get(SHOULD_BE_AT_TARGET_POS)).booleanValue()) {
             return;
         }

         if (this.getCurrentAction() != SexAction.NULL) {
             return;
         }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             return;
         }

        this.lookAtPlayer(entityPlayer);
    }

    void lookAtPlayer(EntityPlayer entityPlayer) {
        PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(entityPlayer.getPersistentID());
        Vec3d vec3d4 = new Vec3d(entityPlayer.posX, entityPlayer.posY + (double)(playerGirlEntity == null ? entityPlayer.eyeHeight : playerGirlEntity.getEyeHeight()), entityPlayer.posZ);
        Vec3d vec3d5 = new Vec3d(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
        double d3 = vec3d5.distanceTo(vec3d4);
        double d4 = vec3d4.y - vec3d5.y;
        this.rotationPitch = (float)(-(Math.sin(d4 / d3) * 57.29577951308232));
    }

    void onAttackSwing() {
    }

    boolean shouldWatchClosest() {
         if (this.getCurrentAction() != SexAction.NULL) {
             return false;
         }

         if (Math.abs(this.motionX) + Math.abs(this.motionZ) > 0.01) {
             return false;
         }

         if (this.hasRoofAbove()) {
             return false;
         }

        return true;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    void updateTribeBehavior() {
        Optional<UUID> optional = this.syncedData.get(TRIBE_ID);
        if (!optional.isPresent()) {
            return;
        }
        UUID uUID = (UUID)optional.get();
        if (!this.syncedData.get(TRIBE_IN_DANGER).booleanValue() && TribeManager.isFollowing(uUID)) {
            if (!this.hasMaster()) {
                return;
            }
            EntityPlayer entityPlayer = this.getMasterPlayer();
            if (entityPlayer == null) {
                return;
            }
            for (TribeTask tribeTask : TribeManager.getTasks(uUID)) {
                if (!tribeTask.hasWorker(this)) {
                    continue;
                }
                tribeTask.removeWorker(this);
                this.setCurrentAction(SexAction.NULL);
                this.syncedData.set(SHOULD_BE_AT_TARGET_POS, false);
            }
            this.noClip = false;
            this.setNoGravity(false);
            PathNavigate pathNavigate = this.getNavigator();
            double d = this.getPositionVector().distanceTo(entityPlayer.getPositionVector());
            if (d > 2.0) {
                pathNavigate.tryMoveToEntityLiving(entityPlayer, this.getFollowSpeed(entityPlayer, d));
                this.updatePathMotion();
                if (d > 15.0) {
                    this.teleportNearPlayer(entityPlayer);
                }
            }
            return;
        }
        if (TribeManager.isLeader(uUID, this)) {
            this.updateTribeStateAsLeader(uUID);
            return;
        }
        this.updateMemberBehavior(uUID);
    }

    protected double getFollowSpeed(EntityPlayer entityPlayer, double d) {
        double d2 = entityPlayer.isSprinting() ? 0.7 : 0.35;
        double d3 = Math.floor(d / 5.0) * 0.3;
        d2 += d3;
        if (this.isInWater()) {
            d2 *= 60.0;
        }
        return d2;
    }

    void removeCampfire(UUID uUID) {
        BlockPos blockPos = TribeManager.getHomePosition(uUID);
         if (blockPos == null) {
             return;
         }

         if (this.originalCampfireBlockState != null) {
             this.world.setBlockState(blockPos, this.originalCampfireBlockState);
         }

         if (this.originalCampfireGroundState != null) {
             this.world.setBlockState(blockPos.add(0, -1, 0), this.originalCampfireGroundState);
         }

    }

    void updateTribeStateAsLeader(UUID uUID) {
        if (this.attackNearbyEnemies(uUID)) {
            return;
        }
        if (!this.hasMaster() && TribeManager.isInCombat(uUID)) {
            this.getNavigator().clearPath();
            this.wanderTargetPos = null;
            return;
        }
        TribeState tribeState = TribeManager.getState(uUID);
        TribeState timeBasedTribeState = this.getTimeBasedTribeState();
        if (tribeState != timeBasedTribeState) {
            TribeManager.setState(uUID, timeBasedTribeState);
            switch (timeBasedTribeState) {
                case REST: {
                    this.cancelAllTribeTasks(uUID);
                    TribeManager.setHomePosition(uUID, null);
                    this.sayChatMessage("okay resting time owo");
                    break;
                }
                case ACTIVE: {
                    this.removeCampfire(uUID);
                    this.resetAllKobolds(uUID);
                }
            }
        }
        switch (timeBasedTribeState) {
            case ACTIVE: {
                this.campfireWanderPos = null;
                this.updateLeaderBehavior(uUID);
                break;
            }
            case REST: {
                this.updateRestBehavior(uUID);
            }
        }
    }

    void cancelAllTribeTasks(UUID uUID) {
        Collection<TribeTask> collection = TribeManager.getTasks(uUID);
         if (collection == null) {
             return;
         }

        for (TribeTask tribeTask : collection) {
            tribeTask.clearWorkers();
        }
    }

    void resetAllKobolds(UUID uUID) {
         if (!this.hasMaster()) {
             return;
         }

        List<KoboldEntity> list = TribeManager.getMembers(uUID);
        for (KoboldEntity koboldEntity : list) {
             TribeManager.unregisterKoboldBed(koboldEntity);
             if (koboldEntity.getPartnerUuid() != null) {
                 continue;
             }

            koboldEntity.noClip = false;
            koboldEntity.setNoGravity(false);
            koboldEntity.getDataManager().set(SHOULD_BE_AT_TARGET_POS, false);
            koboldEntity.setCurrentAction(SexAction.NULL);
        }
    }

    void updateRestBehavior(UUID uUID) {
        Collection<TribeTask> collection = TribeManager.getTasks(uUID);
        if (collection != null) {
            for (TribeTask tribeTask : collection) {
                tribeTask.removeWorker(this);
            }
        }
        if (this.hasMaster()) {
            this.sleepInNest(uUID);
        } else {
            this.buildCampfireAndRest(uUID);
        }
    }

    void sleepInNest(UUID uUID) {
        BlockPos[] blockPosArray = TribeManager.getKoboldBeds(this);
        if (blockPosArray != null) {
            Vec3d vec3d = new Vec3d((float)blockPosArray[0].getX() + 0.5f, (double)blockPosArray[0].getY() + 0.5625, (float)blockPosArray[0].getZ() + 0.5f);
            Vec3d vec3d2 = new Vec3d((float)blockPosArray[1].getX() + 0.5f, (double)blockPosArray[1].getY() + 0.5625, (float)blockPosArray[1].getZ() + 0.5f);
            boolean flag = vec3d.subtract(vec3d2).x == 0.0;
            Vec3d vec3d3 = MathUtil.lerp(vec3d, vec3d2, 0.5);
            this.syncedData.set(SHOULD_BE_AT_TARGET_POS, true);
            this.setTargetPosition(vec3d3);
            this.setSyncedYaw(flag ? 0.0f : 90.0f);
            this.noClip = true;
            this.setNoGravity(true);
            return;
        }
        HashSet<BlockPos> hashSet = TribeManager.getBeds(uUID);
        Vec3i vec3i = null;
        if (hashSet == null) {
            return;
        }
        for (BlockPos blockPos : hashSet) {
            IBlockState iBlockState = this.world.getBlockState(blockPos);
            boolean bl = false;
            for (Map.Entry entry : iBlockState.getProperties().entrySet()) {
                if (!(entry.getKey() instanceof PropertyBool)) continue;
                bl = (Boolean)entry.getValue();
                break;
            }
            if (bl) {
                continue;
            }
            if (TribeManager.isKoboldBed(blockPos)) {
                continue;
            }
            if (vec3i == null) {
                vec3i = blockPos;
                continue;
            }
            if (this.getDistanceSq((BlockPos)vec3i) > this.getDistanceSq(blockPos)) {
                vec3i = blockPos;
            }
        }
        if (vec3i == null) {
            return;
        }
        if (vec3i.getDistance((int)this.posX, (int)this.posY, (int)this.posZ) <= 2.0) {
            TribeManager.registerKoboldBed(this, (BlockPos)vec3i);
            this.setCurrentAction(SexAction.SLEEP);
            return;
        }
        if (Math.abs(((BlockPos)vec3i).subtract(this.getPosition()).getY()) > 4) {
            this.teleportWithParticles(((BlockPos)vec3i).add(0, 1, 0));
            return;
        }
        BlockPos blockPos = this.shortenTargetPos((BlockPos)vec3i);
        this.getNavigator().tryMoveToXYZ(blockPos.getX(), blockPos.getY(), blockPos.getZ(), 0.35f);
        if (this.getNavigator().getPath() == null) {
            this.teleportWithParticles(((BlockPos)vec3i).add(0, 1, 0));
        }
    }

    void buildCampfireAndRest(UUID uUID) {
        BlockPos blockPos2 = TribeManager.getHomePosition(uUID);
        if (blockPos2 == null && TribeManager.isLeader(uUID, this)) {
            BlockPos blockPos3 = this.getPosition().add(1, 0, 0);
            this.originalCampfireGroundState = this.world.getBlockState(blockPos3.add(0, -1, 0));
            this.originalCampfireBlockState = this.world.getBlockState(blockPos3);
            this.world.setBlockState(blockPos3.add(0, -1, 0), Blocks.NETHERRACK.getDefaultState());
            this.world.setBlockState(blockPos3, CampfireFireBlock.INSTANCE.getDefaultState());
            TribeManager.setHomePosition(uUID, blockPos3);
        }
        if (blockPos2 == null) {
            return;
        }
        if (this.campfireWanderPos == null) {
            int i5 = this.getRNG().nextBoolean() ? 1 : -1;
            int i4 = i5 * (this.getRNG().nextInt(CAMPFIRE_WANDER_OFFSET) + 1);
            int n = this.getRNG().nextBoolean() ? 1 : -1;
            this.campfireWanderPos = blockPos2.add(i4, 0, n * (this.getRNG().nextInt(CAMPFIRE_WANDER_OFFSET) + 1));
        }
        this.getNavigator().tryMoveToXYZ(this.campfireWanderPos.getX(), this.campfireWanderPos.getY(), this.campfireWanderPos.getZ(), 0.35f);
        this.updatePathMotion();
    }

    void updateLeaderBehavior(UUID uUID) {
        if (this.hasMaster()) {
            TribeManager.setHomePosition(uUID, null);
            this.pickAndStartTask(uUID);
            return;
        }
        Collection<TribeTask> collection = TribeManager.getTasks(uUID);
        if (collection == null) {
            return;
        }
        if (this.workingMode) {
            this.wanderTargetPos = null;
            this.handleEmptyTaskQueue(uUID, collection);
        } else {
            this.gatherTribeAndAssignTasks(uUID, collection);
        }
    }

    void handleEmptyTaskQueue(UUID uUID, Collection<TribeTask> collection) {
         if (collection.isEmpty()) {
             this.workingMode = false;
             this.relocateCampfire(uUID);
             this.sayChatMessage("Lets go somewhere else");
         }

    }

    void gatherTribeAndAssignTasks(UUID uUID, Collection<TribeTask> collection) {
        BlockPos blockPos = TribeManager.getHomePosition(uUID);
        if (blockPos == null) {
            this.relocateCampfire(uUID);
            return;
        }
        if (this.ticksExisted % 40 == 0) {
            if (this.lastStuckCheckPos.equals(this.getPositionVector())) {
                this.relocateCampfire(uUID);
                this.wanderTargetPos = null;
            }
            this.lastStuckCheckPos = this.getPositionVector();
        }
        if (this.wanderTargetPos == null || this.wanderTargetPos.getDistance((int)this.posX, (int)this.posY, (int)this.posZ) < 4.0) {
            this.wanderTargetPos = this.getCampfireWanderPos(uUID);
        }
        this.getNavigator().tryMoveToXYZ(this.wanderTargetPos.getX(), this.wanderTargetPos.getY(), this.wanderTargetPos.getZ(), 0.35f);
        this.updatePathMotion();
        if (Math.sqrt(this.getPosition().distanceSq(blockPos)) > 5.0) {
            return;
        }
        this.workingMode = true;
        this.sayChatMessage("Time to work bitches!");
        int n = TribeManager.getMemberCount(uUID);
        for (int i = 1; i < n; ++i) {
            this.createFallTreeTask(uUID, collection);
        }
        TribeManager.setHomePosition(uUID, null);
    }

    protected void teleportNearPlayer(EntityPlayer entityPlayer) {
        BlockPos blockPos;
        int n = 0;
        do {
            blockPos = entityPlayer.getPosition().add(ModConstants.RANDOM.nextInt(10), 0, ModConstants.RANDOM.nextInt(10));
        } while (++n < 20 && !this.attemptTeleport(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
         if (n == 20) {
             this.setPosition(entityPlayer.posX, entityPlayer.posY, entityPlayer.posZ);
         }

        this.motionX = 0.0;
        this.motionY = 0.0;
        this.motionZ = 0.0;
    }

    BlockPos getCampfireWanderPos(UUID uUID) {
        BlockPos blockPos = TribeManager.getHomePosition(uUID);
         if (blockPos == null) {
             return BlockPos.ORIGIN;
         }

        return this.shortenTargetPos(blockPos);
    }

    BlockPos shortenTargetPos(BlockPos blockPos) {
        double d;
        double d2;
        int n;
        double d3;
        double d4;
        int i;
        BlockPos blockPos2 = this.getPosition();
        BlockPos blockPos3 = blockPos.subtract(blockPos2);
         if (Math.abs(blockPos3.getX()) + Math.abs(blockPos3.getZ()) < 20) {
             return blockPos;
         }

        double d5 = Math.min(Math.abs(blockPos3.getX()), Math.abs(blockPos3.getZ()));
        double d6 = Math.max(Math.abs(blockPos3.getX()), Math.abs(blockPos3.getZ()));
        double d7 = d5 / (d6 + d5);
         i = blockPos3.getX() > 0 ? 1 : -1;

         d4 = i * 20;
         d3 = d5 == (double)Math.abs(blockPos3.getX()) ? d7 : 1.0 - d7;

        int i4 = (int)(d4 * d3);
         n = blockPos3.getZ() > 0 ? 1 : -1;

         d2 = n * 20;
         d = d5 == (double)Math.abs(blockPos3.getZ()) ? d7 : 1.0 - d7;

        int i5 = (int)(d2 * d);
        BlockPos blockPos4 = this.getPosition().add(i4, 0, i5);
        blockPos4 = new BlockPos(blockPos4.getX(), WorldUtil.findGroundHeight(this.world, blockPos4.getX(), blockPos4.getZ()) + 1, blockPos4.getZ());
        return blockPos4;
    }

    void relocateCampfire(UUID uUID) {
        BlockPos blockPos;
        int n = 0;
        do {
            ++n;
            blockPos = this.getPosition();
            blockPos = blockPos.add((50 + this.getRNG().nextInt(50)) * (this.getRNG().nextBoolean() ? 1 : -1), 0, (50 + this.getRNG().nextInt(50)) * (this.getRNG().nextBoolean() ? 1 : -1));
            blockPos = new BlockPos(blockPos.getX(), WorldUtil.findGroundHeight(this.world, blockPos.getX(), blockPos.getZ()), blockPos.getZ());
            if (blockPos.getY() > 0 && this.getNavigator().canEntityStandOnPos(blockPos)) break;
        } while (n < 100);
        TribeManager.setHomePosition(uUID, blockPos);
    }

    void createFallTreeTask(UUID uUID, Collection<TribeTask> collection) {
        List<BlockPos> list = this.findAllBlocks(this.getPosition(), BlockLog.class, 30, 4, null);
        BlockPos blockPos = null;
        for (BlockPos blockPos2 : list) {
            Block block = this.world.getBlockState(blockPos2.down()).getBlock();
            if (block instanceof BlockLog) continue;
             if (block == Blocks.AIR) {
                 continue;
             }

            boolean bl = false;
            for (TribeTask tribeTask : collection) {
                if (!tribeTask.containsBlock(blockPos2)) continue;
                bl = true;
                break;
            }
            if (bl) continue;
            blockPos = blockPos2;
            break;
        }
         if (blockPos == null) {
             return;
         }

        TribeTask.createFallTreeTask(this.world, blockPos, uUID);
        this.sayChatMessage("Someone, go fall this tree!");
    }

    TribeState getTimeBasedTribeState() {
        // BUGFIX (original mod): getWorldTime() is a raw ever-increasing counter
        // (day 2 starts at 24000, day 3 at 48000, ...). The original compared it
        // directly against 12000 without the modulo, so from the second in-game
        // day onward "time < 12000" was permanently false and tribes stayed in
        // REST (sleeping) forever — they only woke if a player ran "/time set
        // day", which resets the raw counter to 1000. Vanilla
        // (WorldProvider.isDaytime) uses modulo 24000; this now matches it.
        long l = this.world.getWorldTime() % 24000L;
         if (l < 12000L) {
             return TribeState.ACTIVE;
         }

        return TribeState.REST;
    }

    boolean attackNearbyEnemies(UUID uUID) {
        return this.defendTribeFromEnemies(uUID, true);
    }

    boolean defendTribeFromEnemies(UUID uUID, boolean bl) {
        HashSet<EntityLivingBase> hashSet = TribeManager.getAttackTargets(uUID);
        KoboldEntity koboldEntity = TribeManager.getLeader(uUID);
        if (koboldEntity == null) {
            return false;
        }
        for (KoboldEntity koboldEntity2 : this.world.getEntitiesWithinAABB(KoboldEntity.class, new AxisAlignedBB(koboldEntity.posX - 30.0, koboldEntity.posY - 30.0, koboldEntity.posZ - 30.0, koboldEntity.posX + 30.0, koboldEntity.posY + 30.0, koboldEntity.posZ + 30.0))) {
            if (!this.canEntityBeSeen(koboldEntity2)) {
                continue;
            }
            if (koboldEntity2.hasMaster() && this.hasMaster()) {
                continue;
            }
            Optional<UUID> optional = koboldEntity2.getDataManager().get(TRIBE_ID);
            if (!optional.isPresent()) {
                hashSet.add(koboldEntity2);
                continue;
            }
            if (((UUID)optional.get()).equals(uUID)) {
                continue;
            }
            hashSet.add(koboldEntity2);
        }
        EntityLivingBase nearest = null;
        ArrayList<EntityLivingBase> arrayList = new ArrayList<EntityLivingBase>();
        for (EntityLivingBase entityLivingBase : hashSet) {
            if (entityLivingBase.isDead) {
                arrayList.add(entityLivingBase);
                continue;
            }
            if (koboldEntity.getDistance(entityLivingBase) > TRIBE_DEFENSE_RANGE) {
                continue;
            }
            if (nearest != null && !(this.getDistance((Entity)nearest) > this.getDistance(entityLivingBase))) {
                continue;
            }
            nearest = entityLivingBase;
        }
        for (EntityLivingBase entityLivingBase : arrayList) {
            TribeManager.removeAttackTarget(uUID, entityLivingBase);
        }
        if (nearest == null) {
            return false;
        }
        if (!bl) {
            return true;
        }
        if (this.getCurrentAction() != SexAction.ATTACK) {
            this.syncedData.set(SHOULD_BE_AT_TARGET_POS, false);
            this.setCurrentAction(SexAction.NULL);
        }
        BlockPos blockPos = this.shortenTargetPos(nearest.getPosition());
        this.getNavigator().tryMoveToXYZ(blockPos.getX(), blockPos.getY(), blockPos.getZ(), 0.7);
        this.updatePathMotion();
        if (this.getDistance((Entity)nearest) > ATTACK_REACH) {
            return true;
        }
        if (this.attackCooldownTicks > 0) {
            return true;
        }
        float f = (float)(Math.atan2(this.posZ - nearest.posZ, this.posX - nearest.posX) * 57.29577951308232 + 90.0);
        this.setSyncedYaw(f);
        this.setCurrentAction(SexAction.ATTACK);
        this.attackCooldownTicks = ATTACK_DURATION;
        return true;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    void updateMemberBehavior(UUID uUID) {
         if (this.attackNearbyEnemies(uUID)) {
             return;
         }

        TribeState tribeState = TribeManager.getState(uUID);
         switch (tribeState) {
             case REST: {
                 this.updateRestBehavior(uUID);
                 return;
             }
             case ACTIVE: {
                 this.campfireWanderPos = null;
                 this.updateActiveBehavior(uUID);
                 return;
             }
             default: {
                 return;
             }
         }

    }

    void updateActiveBehavior(UUID uUID) {
        BlockPos blockPos = TribeManager.getHomePosition(uUID);
        if (blockPos == null) {
            this.wanderTargetPos = null;
            this.pickAndStartTask(uUID);
            return;
        }
        KoboldEntity koboldEntity = TribeManager.getLeader(uUID);
        if (TribeManager.isInCombat(uUID)) {
            this.getNavigator().clearPath();
            this.wanderTargetPos = null;
            return;
        }
        if (koboldEntity == null) {
            System.out.println("leader of tribe " + uUID + " is null");
            return;
        }
        if (koboldEntity.getDistance(this) > LEADER_MAX_DISTANCE) {
            this.setPosition(koboldEntity.posX, koboldEntity.posY, koboldEntity.posZ);
            this.wanderTargetPos = null;
        }
        if (this.ticksExisted % 40 == 0) {
            if (this.lastStuckCheckPos.equals(this.getPositionVector())) {
                this.wanderTargetPos = this.getCampfireWanderPos(uUID);
            }
            this.lastStuckCheckPos = this.getPositionVector();
        }
        if (this.wanderTargetPos == null || this.wanderTargetPos.getDistance((int)this.posX, (int)this.posY, (int)this.posZ) < 4.0) {
            this.wanderTargetPos = this.getCampfireWanderPos(uUID);
        }
        this.getNavigator().tryMoveToXYZ(this.wanderTargetPos.getX(), this.wanderTargetPos.getY(), this.wanderTargetPos.getZ(), 0.35f);
        this.updatePathMotion();
    }

    void pickAndStartTask(UUID uUID) {
         if (this.getPartnerUuid() != null) {
             return;
         }

        Collection<TribeTask> collection = TribeManager.getTasks(uUID);
         if (collection == null) {
             return;
         }

        TribeTask tribeTask = null;
        for (TribeTask tribeTask2 : collection) {
            if (!tribeTask2.hasWorker(this)) continue;
            tribeTask = tribeTask2;
            break;
        }
        if (tribeTask == null) {
            for (TribeTask tribeTask2 : collection) {
                  if (this.hasMaster() && !this.isClosestIdleKoboldToTask(uUID, tribeTask2)) {
                      continue;
                  }

                 if (!this.canFitTaskDrops(tribeTask2)) {
                     this.blockedByFullInventory = true;
                     continue;
                 }

                if (!tribeTask2.tryAddWorker(this)) continue;
                tribeTask = tribeTask2;
                 this.mineTargetPos = null;
                 if (tribeTask2.getKind() == TribeTask.a.FALL_TREE) {
                     this.sayChatMessage("Ima fall this tree owo");
                     break;
                 }

                this.sayChatMessage("Ima go mine uwu");
                this.teleportWithParticles(tribeTask2.getPosition());
                this.world.setBlockState(tribeTask2.getPosition(), Blocks.AIR.getDefaultState());
                break;
            }
        }
         if (tribeTask == null) {
             this.depositItemsOrWander(uUID);
             return;
         }

         if (tribeTask.getKind() == TribeTask.a.FALL_TREE) {
             this.workOnFallTreeTask(uUID, tribeTask.getPosition(), tribeTask);
         }

         if (tribeTask.getKind() == TribeTask.a.MINE) {
             this.workOnMineTask(uUID, tribeTask);
         }

    }

    void teleportWithParticles(BlockPos blockPos) {
        ModNetwork.network.sendToAllTracking((IMessage)new SpawnParticlePacket(this.getGirlUuid(), EnumParticleTypes.PORTAL.getParticleName(), 30), new NetworkRegistry.TargetPoint(this.dimension, this.posX, this.posY, this.posZ, 30.0));
        this.setPosition(0.5f + (float)blockPos.getX(), blockPos.getY(), 0.5f + (float)blockPos.getZ());
        ModNetwork.network.sendToAllTracking((IMessage)new SpawnParticlePacket(this.getGirlUuid(), EnumParticleTypes.PORTAL.getParticleName(), 30), new NetworkRegistry.TargetPoint(this.dimension, this.posX, this.posY, this.posZ, 30.0));
    }

    void workOnMineTask(UUID uUID, TribeTask tribeTask) {
         if (this.getCurrentAction() != SexAction.MINE) {
             this.approachMineTarget(uUID, tribeTask);
             return;
         }

        --this.mineDurationTicks;
        --this.digTicks;
        if (this.digTicks == 0) {
            Object object;
            IBlockState iBlockState = this.world.getBlockState(this.mineTargetPos.up());
            if (!(iBlockState.getBlock() instanceof BlockFalling)) {
                tribeTask.removeBlock(this.mineTargetPos);
                object = this.getMasterPlayer();
                 if (object != null) {
                     ModNetwork.network.sendTo((IMessage)new SendBlocksPacket(this.mineTargetPos, false), (EntityPlayerMP)object);
                 }

            }
            object = this.world.getBlockState(this.mineTargetPos);
            this.addItemStack(new ItemStack(((IBlockState)object).getBlock().getItemDropped((IBlockState)object, this.getRNG(), 0), 1, ((IBlockState)object).getBlock().damageDropped((IBlockState)object)));
            this.world.destroyBlock(this.mineTargetPos, false);
        }
         if (this.mineDurationTicks <= 0) {
             this.mineDurationTicks = 100;
             this.digTicks = 24;
             this.setCurrentAction(SexAction.NULL);
         }

    }

    void approachMineTarget(UUID uUID, TribeTask tribeTask) {
        PathNavigate pathNavigate = this.getNavigator();
        if (this.mineTargetPos == null || !tribeTask.getBlocks().contains(this.mineTargetPos)) {
            this.mineTargetPos = this.findNextMinePos(tribeTask, uUID);
            if (this.mineTargetPos == null) {
                // No mineable blocks left — cancel the task and tell the owning player.
                boolean taskWasEmpty = tribeTask.getBlocks().isEmpty();
                HashSet<BlockPos> hashSet = TribeManager.cancelTask(uUID, tribeTask);
                UUID owningPlayerId = TribeManager.getOwningPlayerId(uUID);
                if (owningPlayerId == null) {
                    return;
                }
                EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(owningPlayerId);
                if (entityPlayer == null) {
                    return;
                }
                if (!taskWasEmpty) {
                    entityPlayer.sendMessage(new TextComponentString(String.format("<%s> It's impossible to mine here...", this.getCharacterName())));
                }
                ModNetwork.network.sendTo((IMessage)new SendBlocksPacket(hashSet, false), (EntityPlayerMP)entityPlayer);
                return;
            }
            // Freshly picked target — teleport down to it if it sits far below, then walk up to it.
            if (Math.abs(this.getPosition().getY() - tribeTask.getPosition().getY()) > 3) {
                BlockPos teleportPos = tribeTask.getPosition().add(tribeTask.getFacing().getOpposite().getDirectionVec());
                this.world.setBlockState(teleportPos, Blocks.AIR.getDefaultState());
                this.teleportWithParticles(teleportPos);
            }
            BlockPos approachPos = this.mineTargetPos.add(tribeTask.getFacing().getOpposite().getDirectionVec());
            pathNavigate.tryMoveToXYZ(approachPos.getX(), approachPos.getY(), approachPos.getZ(), 0.35f);
            return;
        }
        // Existing target — stash inventory if full, otherwise wait until we stand still on the ground next to it.
        IBlockState iBlockState = this.world.getBlockState(this.mineTargetPos);
        if (!this.canFitItemStack(new ItemStack(iBlockState.getBlock().getItemDropped(iBlockState, ModConstants.RANDOM, 0)))) {
            this.blockedByFullInventory = true;
            this.tryStashInventory(uUID, true);
            return;
        }
        if (this.motionX == 0.0 && this.motionZ == 0.0 && this.onGround
                && this.getDistance(this.mineTargetPos.getX(), this.mineTargetPos.getY(), this.mineTargetPos.getZ()) <= 3.0
                && ++this.mineApproachTicks >= 10) {
            pathNavigate.clearPath();
            this.mineApproachTicks = 0;
            this.setCurrentAction(SexAction.MINE);
            this.rotationYaw = this.rotationYawHead = (float)(Math.atan2(this.posZ - (double)this.mineTargetPos.getZ(), this.posX - (double)this.mineTargetPos.getX()) * 57.29577951308232 + 90.0);
            this.syncedData.set(CHOPPING_TREE, false);
            return;
        }
        BlockPos approachPos = this.mineTargetPos.add(tribeTask.getFacing().getOpposite().getDirectionVec());
        pathNavigate.tryMoveToXYZ(approachPos.getX(), approachPos.getY(), approachPos.getZ(), 0.35f);
    }

    BlockPos findNextMinePos(TribeTask tribeTask, UUID uUID) {
        HashSet<BlockPos> hashSet = tribeTask.getBlocks();
        EnumFacing enumFacing = tribeTask.getFacing();
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>();
        Integer n = null;
        if (hashSet.isEmpty()) {
            return null;
        }
        for (BlockPos blockPos : hashSet) {
            switch (enumFacing) {
                case NORTH: {
                    if (n == null || blockPos.getZ() >= n.intValue()) {
                        n = blockPos.getZ();
                        arrayList.add(blockPos);
                    }
                    break;
                }
                case SOUTH: {
                    if (n == null || blockPos.getZ() <= n.intValue()) {
                        n = blockPos.getZ();
                        arrayList.add(blockPos);
                    }
                    break;
                }
                case EAST: {
                    if (n == null || blockPos.getX() <= n.intValue()) {
                        n = blockPos.getX();
                        arrayList.add(blockPos);
                    }
                    break;
                }
                case WEST: {
                    if (n == null || blockPos.getX() >= n.intValue()) {
                        n = blockPos.getX();
                        arrayList.add(blockPos);
                    }
                }
            }
        }
        ArrayList<BlockPos> arrayList2 = new ArrayList<BlockPos>();
        for (BlockPos blockPos : arrayList) {
            if ((enumFacing == EnumFacing.NORTH || enumFacing == EnumFacing.SOUTH) && blockPos.getZ() == n.intValue()) {
                arrayList2.add(blockPos);
            }
            if ((enumFacing == EnumFacing.EAST || enumFacing == EnumFacing.WEST) && blockPos.getX() == n.intValue()) {
                arrayList2.add(blockPos);
            }
        }
        if (arrayList2.isEmpty()) {
            return null;
        }
        ArrayList<BlockPos> arrayList3 = new ArrayList<BlockPos>();
        EnumFacing enumFacing2 = tribeTask.getFacing();
        BlockPos blockPos2 = tribeTask.getPosition();
        BlockPos blockPos3;
        if (enumFacing2.getAxis() == EnumFacing.Axis.Z) {
            blockPos3 = new BlockPos(blockPos2.getX(), blockPos2.getY(), arrayList2.get(0).getZ());
            blockPos3 = enumFacing2 == EnumFacing.NORTH ? blockPos3.north() : blockPos3.south();
            arrayList3.add(blockPos3.down());
            arrayList3.add(blockPos3.down().west());
            arrayList3.add(blockPos3.down().east());
            arrayList3.add(blockPos3);
            arrayList3.add(blockPos3.up());
            arrayList3.add(blockPos3.up().up());
            arrayList3.add(blockPos3.up().up().up());
            arrayList3.add(blockPos3.west());
            arrayList3.add(blockPos3.west().up());
            arrayList3.add(blockPos3.west().up().up());
            arrayList3.add(blockPos3.west().up().up().up());
            arrayList3.add(blockPos3.west().west());
            arrayList3.add(blockPos3.west().west().up());
            arrayList3.add(blockPos3.west().west().up().up());
            arrayList3.add(blockPos3.east());
            arrayList3.add(blockPos3.east().up());
            arrayList3.add(blockPos3.east().up().up());
            arrayList3.add(blockPos3.east().up().up().up());
            arrayList3.add(blockPos3.east().east());
            arrayList3.add(blockPos3.east().east().up());
            arrayList3.add(blockPos3.east().east().up().up());
        } else {
            blockPos3 = new BlockPos(arrayList2.get(0).getX(), blockPos2.getY(), blockPos2.getZ());
            blockPos3 = enumFacing2 == EnumFacing.EAST ? blockPos3.east() : blockPos3.west();
            arrayList3.add(blockPos3.down());
            arrayList3.add(blockPos3.down().north());
            arrayList3.add(blockPos3.down().south());
            arrayList3.add(blockPos3);
            arrayList3.add(blockPos3.up());
            arrayList3.add(blockPos3.up().up());
            arrayList3.add(blockPos3.up().up().up());
            arrayList3.add(blockPos3.south());
            arrayList3.add(blockPos3.south().up());
            arrayList3.add(blockPos3.south().up().up());
            arrayList3.add(blockPos3.south().up().up().up());
            arrayList3.add(blockPos3.south().south());
            arrayList3.add(blockPos3.south().south().up());
            arrayList3.add(blockPos3.south().south().up().up());
            arrayList3.add(blockPos3.north());
            arrayList3.add(blockPos3.north().up());
            arrayList3.add(blockPos3.north().up().up());
            arrayList3.add(blockPos3.north().up().up().up());
            arrayList3.add(blockPos3.north().north());
            arrayList3.add(blockPos3.north().north().up());
            arrayList3.add(blockPos3.north().north().up().up());
        }
        HashSet<BlockPos> hashSet2 = new HashSet<BlockPos>();
        for (BlockPos blockPos4 : arrayList3) {
            if (!this.world.getBlockState(blockPos4).getMaterial().isLiquid()) continue;
            this.world.setBlockState(blockPos4, Blocks.COBBLESTONE.getDefaultState(), 2);
            if (arrayList2.contains(blockPos4)) {
                hashSet2.add(blockPos4);
            }
        }
        if (!hashSet2.isEmpty()) {
            tribeTask.addBlocks(hashSet2);
            EntityPlayer entityPlayer = this.getMasterPlayer();
            if (entityPlayer != null) {
                ModNetwork.network.sendTo(new SendBlocksPacket(hashSet2, true), (EntityPlayerMP)entityPlayer);
            }
        }
        arrayList3.clear();
        arrayList3.add(blockPos3.down());
        if (enumFacing2.getAxis() == EnumFacing.Axis.Z) {
            arrayList3.add(blockPos3.down().west());
            arrayList3.add(blockPos3.down().east());
        } else {
            arrayList3.add(blockPos3.down().north());
            arrayList3.add(blockPos3.down().south());
        }
        for (BlockPos blockPos4 : arrayList3) {
            if (!this.world.getBlockState(blockPos4).getBlock().isPassable(this.world, blockPos4)) continue;
            this.world.setBlockState(blockPos4, Blocks.COBBLESTONE.getDefaultState());
        }
        HashSet<BlockPos> hashSet3 = new HashSet<BlockPos>();
        for (BlockPos blockPos5 : arrayList2) {
            Block block = this.world.getBlockState(blockPos5).getBlock();
            if (block != Blocks.AIR) continue;
            hashSet3.add(blockPos5);
        }
        if (!hashSet3.isEmpty()) {
            arrayList2.removeAll(hashSet3);
            tribeTask.removeBlocks(hashSet3);
            UUID uUID2 = TribeManager.getOwningPlayerId(uUID);
            if (uUID2 != null) {
                EntityPlayer entityPlayer2 = this.world.getPlayerEntityByUUID(uUID2);
                if (entityPlayer2 != null) {
                    ModNetwork.network.sendTo(new SendBlocksPacket(hashSet3, false), (EntityPlayerMP)entityPlayer2);
                }
            }
        }
        if (arrayList2.isEmpty()) {
            return this.findNextMinePos(tribeTask, uUID);
        }
        BlockPos blockPos6 = null;
        List<KoboldEntity> list = tribeTask.getWorkers();
        for (int i = 0; i < list.size(); ++i) {
            if (((KoboldEntity)list.get(i)).getEntityId() != this.getEntityId()) continue;
            if (i == 0) {
                blockPos6 = this.pickMinePosFromList(arrayList2, -1, tribeTask.getFacing(), tribeTask.getPosition());
                if (blockPos6 != null) break;
                blockPos6 = this.pickMinePosFromList(arrayList2, 0, tribeTask.getFacing(), tribeTask.getPosition());
                if (blockPos6 != null) break;
                blockPos6 = this.pickMinePosFromList(arrayList2, 1, tribeTask.getFacing(), tribeTask.getPosition());
                break;
            }
            if (i == 1) {
                blockPos6 = this.pickMinePosFromList(arrayList2, 1, tribeTask.getFacing(), tribeTask.getPosition());
                if (blockPos6 != null) break;
                blockPos6 = this.pickMinePosFromList(arrayList2, 0, tribeTask.getFacing(), tribeTask.getPosition());
                if (blockPos6 != null) break;
                blockPos6 = this.pickMinePosFromList(arrayList2, -1, tribeTask.getFacing(), tribeTask.getPosition());
                break;
            }
            if (i != 2) continue;
            blockPos6 = this.pickMinePosFromList(arrayList2, 0, tribeTask.getFacing(), tribeTask.getPosition());
            if (blockPos6 != null) break;
            blockPos6 = this.pickMinePosFromList(arrayList2, 1, tribeTask.getFacing(), tribeTask.getPosition());
            if (blockPos6 != null) break;
            blockPos6 = this.pickMinePosFromList(arrayList2, -1, tribeTask.getFacing(), tribeTask.getPosition());
            break;
        }
        return blockPos6;
    }

    @Nullable
    BlockPos pickMinePosFromList(List<BlockPos> list, int n, EnumFacing enumFacing, BlockPos blockPos) {
        BlockPos blockPos2;
        ArrayList<BlockPos> arrayList;
        ArrayList<BlockPos> arrayList2;
        ArrayList<BlockPos> arrayList3;
        if (list.isEmpty()) {
            return null;
        }
        arrayList3 = new ArrayList<BlockPos>();
        arrayList2 = new ArrayList<BlockPos>();
        arrayList = new ArrayList<BlockPos>();
        // SOUTH/WEST-facing tasks mine "backwards" (offset -1), everything else forwards (+1).
        int i = enumFacing == EnumFacing.SOUTH || enumFacing == EnumFacing.WEST ? -1 : 1;
        if (enumFacing.getAxis() == EnumFacing.Axis.Z) {
            blockPos2 = new BlockPos(blockPos.getX(), blockPos.getY(), list.get(0).getZ());
            arrayList.add(blockPos2);
            arrayList.add(blockPos2.up());
            arrayList.add(blockPos2.up().up());
            arrayList.add(blockPos2.west());
            arrayList.add(blockPos2.west().up());
            arrayList.add(blockPos2.west().up().up());
            arrayList.add(blockPos2.east());
            arrayList.add(blockPos2.east().up());
            arrayList.add(blockPos2.east().up().up());
            if (n == 0) {
                for (BlockPos blockPos3 : arrayList) {
                    arrayList2.add(blockPos3.east(2));
                    arrayList2.add(blockPos3.east(-2));
                }
                for (BlockPos blockPos3 : list) {
                     if (arrayList2.contains(blockPos3)) continue;
                     arrayList3.add(blockPos3);

                }
            } else {
                for (BlockPos blockPos3 : arrayList) {
                    arrayList2.add(blockPos3.east(i * 2 * n));
                }
                for (BlockPos blockPos3 : arrayList2) {
                     if (!list.contains(blockPos3)) continue;
                     arrayList3.add(blockPos3);

                }
            }
        }
        if (enumFacing.getAxis() == EnumFacing.Axis.X) {
            blockPos2 = new BlockPos(list.get(0).getX(), blockPos.getY(), blockPos.getZ());
            arrayList.add(blockPos2);
            arrayList.add(blockPos2.up());
            arrayList.add(blockPos2.up().up());
            arrayList.add(blockPos2.north());
            arrayList.add(blockPos2.north().up());
            arrayList.add(blockPos2.north().up().up());
            arrayList.add(blockPos2.south());
            arrayList.add(blockPos2.south().up());
            arrayList.add(blockPos2.south().up().up());
            if (n == 0) {
                for (BlockPos blockPos3 : arrayList) {
                    arrayList2.add(blockPos3.south(2));
                    arrayList2.add(blockPos3.south(-2));
                }
                for (BlockPos blockPos3 : list) {
                     if (arrayList2.contains(blockPos3)) continue;
                     arrayList3.add(blockPos3);

                }
            } else {
                for (BlockPos blockPos3 : arrayList) {
                    arrayList2.add(blockPos3.south(i * 2 * n));
                }
                for (BlockPos blockPos3 : arrayList2) {
                     if (!list.contains(blockPos3)) continue;
                     arrayList3.add(blockPos3);

                }
            }
        }
         if (arrayList3.isEmpty()) {
             return null;
         }

        return (BlockPos)arrayList3.get(this.getRNG().nextInt(arrayList3.size()));
    }

    void depositItemsOrWander(UUID uUID) {
         if (this.tryStashInventory(uUID, false)) {
             return;
         }

        this.wanderRandomly();
    }

    void wanderRandomly() {
        EntityPlayer entityPlayer = this.world.getClosestPlayerToEntity(this, 15.0);
        if (this.hasMaster() && entityPlayer != null && entityPlayer.getDistance(this) < 2.0f && this.syncedData.get(MASTER).equals(entityPlayer.getPersistentID().toString())) {
            this.getNavigator().clearPath();
            return;
        }
        if (this.randomWanderPos == null
                || this.getDistance(this.randomWanderPos.getX(), this.randomWanderPos.getY(), this.randomWanderPos.getZ()) > this.getMaxWanderDistance()
                || this.wanderIdleTicks > IDLE_WANDER_TIMEOUT_TICKS) {
            int i = this.getRNG().nextBoolean() ? 1 : -1;
            int i5 = i * this.getRNG().nextInt(WANDER_RADIUS);
            int n = this.getRNG().nextBoolean() ? 1 : -1;
            int i6 = n * this.getRNG().nextInt(WANDER_RADIUS);
            int i7 = WorldUtil.findGroundHeight(this.world, this.getPosition().getX() + i5, this.getPosition().getZ() + i6);
            this.randomWanderPos = new BlockPos(this.getPosition().getX() + i5, i7, this.getPosition().getZ() + i6);
            this.wanderIdleTicks = 0;
        }
        if (Math.sqrt(this.randomWanderPos.distanceSq(this.getPosition())) > 2.0) {
            this.getNavigator().tryMoveToXYZ(this.randomWanderPos.getX(), this.randomWanderPos.getY(), this.randomWanderPos.getZ(), 0.35f);
            this.updatePathMotion();
            return;
        }
        ++this.wanderIdleTicks;
    }

    double getMaxWanderDistance() {
        return Math.sqrt(800.0);
    }

    boolean tryStashInventory(UUID uUID, boolean bl) {
        if (this.isInventoryEmpty()) {
            return false;
        }
        if (this.depositItemsIntoChest(uUID, bl)) {
            this.inventoryFullMsgCooldown = 0;
            return true;
        }
        if (--this.inventoryFullMsgCooldown >= 0 || !this.blockedByFullInventory) {
            return false;
        }
        this.inventoryFullMsgCooldown = INVENTORY_FULL_MSG_COOLDOWN;
        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(UUID.fromString((String)this.syncedData.get(MASTER)));
        EyeAndKoboldColor eyeAndKoboldColor = EyeAndKoboldColor.valueOf((String)this.syncedData.get(BODY_COLOR));
        if (entityPlayer != null) {
            entityPlayer.sendStatusMessage(new TextComponentString(eyeAndKoboldColor.getTextColor() + this.getCharacterName() + "s " + TextFormatting.WHITE + "inventory is full and there are either no chests to put her items in or said chests are full as well"), false);
        }
        return false;
    }

    boolean depositItemsIntoChest(UUID uUID, boolean bl) {
        HashSet<BlockPos> hashSet = TribeManager.getChests(uUID);
        if (hashSet == null) {
            return false;
        }
        Vec3i vec3i = null;
        for (BlockPos blockPos3 : hashSet) {
            TileEntityChest tileEntityChest = (TileEntityChest)this.world.getTileEntity(blockPos3);
            IItemHandler iItemHandler = new InvWrapper(tileEntityChest);
            boolean canFit = false;
            for (int i = 0; i < this.inventory.getSlots(); ++i) {
                ItemStack itemStack = this.inventory.getStackInSlot(i);
                if (itemStack.isEmpty()) {
                    continue;
                }
                for (int j = 0; j < iItemHandler.getSlots(); ++j) {
                    ItemStack itemStack2 = iItemHandler.insertItem(j, itemStack, true);
                    if (itemStack2.getCount() == itemStack.getCount()) {
                        continue;
                    }
                    canFit = true;
                    break;
                }
                if (canFit) {
                    break;
                }
            }
            if (!canFit) {
                continue;
            }
            if (vec3i == null) {
                vec3i = blockPos3;
                continue;
            }
            if (this.getDistanceSq((BlockPos)vec3i) > this.getDistanceSq(blockPos3)) {
                vec3i = blockPos3;
            }
        }
        if (vec3i == null) {
            return false;
        }
        if (this.getDistance(vec3i.getX(), vec3i.getY(), vec3i.getZ()) < 2.0) {
            TileEntityChest tileEntityChest = (TileEntityChest)this.world.getTileEntity((BlockPos)vec3i);
            IItemHandler iItemHandler2 = new InvWrapper(tileEntityChest);
            for (int i = 0; i < this.inventory.getSlots(); ++i) {
                ItemStack itemStack = this.inventory.getStackInSlot(i);
                if (itemStack.isEmpty()) {
                    continue;
                }
                for (int n = 0; n < iItemHandler2.getSlots(); ++n) {
                    ItemStack remainder = iItemHandler2.insertItem(n, itemStack, false);
                    if (remainder.getCount() <= 0) {
                        this.inventory.setStackInSlot(i, ItemStack.EMPTY);
                        break;
                    }
                    this.inventory.setStackInSlot(i, remainder);
                    itemStack = remainder;
                }
            }
            this.world.playSound(null, (BlockPos)vec3i, SoundEvents.BLOCK_CHEST_LOCKED, SoundCategory.BLOCKS, 1.0f, 1.0f);
            return true;
        }
        if (Math.abs(vec3i.getY() - this.getPosition().getY()) <= 4) {
            PathNavigate pathNavigate = this.getNavigator();
            BlockPos blockPos2 = this.shortenTargetPos((BlockPos)vec3i);
            pathNavigate.tryMoveToXYZ(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), 0.35f);
            if (pathNavigate.getPath() != null) {
                return true;
            }
            if (!bl) {
                return false;
            }
            this.teleportWithParticles((BlockPos)vec3i);
            return true;
        }
        if (!bl) {
            return false;
        }
        this.teleportWithParticles((BlockPos)vec3i);
        return true;
    }

    boolean isClosestIdleKoboldToTask(UUID uUID, TribeTask tribeTask) {
        List<KoboldEntity> list = TribeManager.getMembers(uUID);
        Collection<TribeTask> collection = TribeManager.getTasks(uUID);
        KoboldEntity koboldEntity = null;
        Vec3d vec3d = new Vec3d(tribeTask.getPosition().getX(), tribeTask.getPosition().getY(), tribeTask.getPosition().getZ());
        for (KoboldEntity koboldEntity2 : list) {
            boolean bl = false;
            for (TribeTask tribeTask2 : collection) {
                if (!tribeTask2.hasWorker(koboldEntity2)) continue;
                bl = true;
                break;
            }
             if (bl) {
                 continue;
             }

             if (koboldEntity2.getPartnerUuid() != null) {
                 continue;
             }

            if (koboldEntity == null) {
                koboldEntity = koboldEntity2;
                continue;
            }
            if (!(koboldEntity.getPositionVector().distanceTo(vec3d) > koboldEntity2.getPositionVector().distanceTo(vec3d))) continue;
            koboldEntity = koboldEntity2;
        }
        return this.equals(koboldEntity);
    }

    void finishFallTreeTask(UUID uUID, TribeTask tribeTask, BlockPos blockPos) {
        if (this.saplingStack == null) {
            this.chopWindupTicks = 24;
            this.treeChopTicks = 0;
            this.setCurrentAction(SexAction.NULL);
            this.syncedData.set(SHOULD_BE_AT_TARGET_POS, false);
            EntityPlayer entityPlayer = this.getMasterPlayer();
            HashSet<BlockPos> hashSet = tribeTask.getBlocks();
            if (entityPlayer != null && !hashSet.isEmpty()) {
                ModNetwork.network.sendTo(new SendBlocksPacket(hashSet, false), (EntityPlayerMP)entityPlayer);
            }
            TribeManager.cancelTaskOfWorker(uUID, this);
            return;
        }
        switch (this.saplingStack.getMetadata()) {
            case 3:
            case 5: {
                this.world.setBlockState(blockPos, Blocks.SAPLING.getStateForPlacement(this.world, blockPos, EnumFacing.NORTH, blockPos.getX(), blockPos.getY(), blockPos.getZ(), this.saplingStack.getMetadata(), this));
                this.world.setBlockState(blockPos.north(), Blocks.SAPLING.getStateForPlacement(this.world, blockPos.north(), EnumFacing.NORTH, blockPos.getX(), blockPos.getY(), blockPos.getZ() + 1, this.saplingStack.getMetadata(), this));
                this.world.setBlockState(blockPos.west(), Blocks.SAPLING.getStateForPlacement(this.world, blockPos.west(), EnumFacing.NORTH, blockPos.getX() + 1, blockPos.getY(), blockPos.getZ(), this.saplingStack.getMetadata(), this));
                this.world.setBlockState(blockPos.north().west(), Blocks.SAPLING.getStateForPlacement(this.world, blockPos.north().west(), EnumFacing.NORTH, blockPos.getX() + 1, blockPos.getY(), blockPos.getZ() + 1, this.saplingStack.getMetadata(), this));
                break;
            }
            default: {
                this.world.setBlockState(blockPos, Blocks.SAPLING.getStateForPlacement(this.world, blockPos, EnumFacing.NORTH, blockPos.getX(), blockPos.getY(), blockPos.getZ(), this.saplingStack.getMetadata(), this));
            }
        }
        this.chopWindupTicks = 24;
        this.treeChopTicks = 0;
        this.saplingStack = null;
        this.setCurrentAction(SexAction.NULL);
        this.setShouldBeAtTargetPos(false);
        EntityPlayer entityPlayer = this.getMasterPlayer();
        HashSet<BlockPos> hashSet = tribeTask.getBlocks();
        if (entityPlayer != null && !hashSet.isEmpty()) {
            ModNetwork.network.sendTo(new SendBlocksPacket(hashSet, false), (EntityPlayerMP)entityPlayer);
        }
        TribeManager.cancelTaskOfWorker(uUID, this);
    }

    /*
     * Could not resolve type clashes
     * Loose catch block
     */
    void workOnFallTreeTask(UUID uUID, BlockPos blockPos, TribeTask tribeTask) {
        if (this.getCurrentAction() != SexAction.MINE) {
            this.approachTreeToChop(blockPos, uUID);
            return;
        }
        --this.treeChopTicks;
        if (this.treeChopTicks > 0) {
            return;
        }
        if (this.treeChopTicks == 0) {
            ModNetwork.network.sendToAllAround((IMessage)new ResetAnimationControllerPacket(this.getGirlUuid()), this.getBroadcastTargetPoint());
        }
        if (this.world.getBlockState(blockPos).getBlock() == Blocks.AIR) {
            this.finishFallTreeTask(uUID, tribeTask, blockPos);
            return;
        }
        --this.chopWindupTicks;
        if (this.chopWindupTicks >= 0) {
            return;
        }
        this.chopWindupTicks = BLOCK_BREAK_DELAY_TICKS;
        this.treeChopTicks = 78;
        HashSet<BlockPos> hashSet2 = new HashSet<BlockPos>();
        EntityPlayer entityPlayer = this.getMasterPlayer();
        for (BlockPos blockPos5 : tribeTask.getBlocks()) {
            if (this.world.getBlockState(blockPos5).getBlock() == Blocks.AIR) {
                hashSet2.add(blockPos5);
                continue;
            }
            if (blockPos5.getX() == blockPos.getX() && blockPos5.getZ() == blockPos.getZ()) {
                continue;
            }
            try {
                // BUG (suspected): getItem() receives the base-tree position/state but the block of blockPos5 (mixed arguments) — the dropped item may not match the destroyed block.
                ItemStack itemStack = this.world.getBlockState(blockPos5).getBlock().getItem(this.world, blockPos, this.world.getBlockState(blockPos));
                if (itemStack.getItem() != Items.AIR) {
                    this.addItemStack(itemStack);
                }
            }
            catch (IllegalArgumentException illegalArgumentException) {
                Main.LOGGER.error("Couldn't get an item out of the block that a kobold just destroyed when falling a tree. As a result, the block wasn't added into the kobolds inventory. If you see this message, pls tell trol about it and send her the following stacktrace. Do you maybe remember what block the kobold just removed? Stacktrace follwing:");
                Main.LOGGER.warn("block in question: " + this.world.getBlockState(blockPos5).getBlock().getTranslationKey());
                Main.LOGGER.error(illegalArgumentException.getMessage());
            }
            this.saplingStack = this.createSaplingFromLog(blockPos5);
            this.world.destroyBlock(blockPos5, false);
            tribeTask.removeBlock(blockPos5);
            tribeTask.removeBlocks(hashSet2);
            hashSet2.add(blockPos5);
            if (entityPlayer != null) {
                ModNetwork.network.sendTo((IMessage)new SendBlocksPacket(hashSet2, false), (EntityPlayerMP)entityPlayer);
            }
            return;
        }
        try {
            ItemStack itemStack = this.world.getBlockState(blockPos).getBlock().getItem(this.world, blockPos, this.world.getBlockState(blockPos));
            if (itemStack.getItem() != Items.AIR) {
                this.addItemStack(itemStack);
            }
        }
        catch (IllegalArgumentException illegalArgumentException) {
            Main.LOGGER.error("Couldn't get an item out of the block that a kobold just destroyed when falling a tree. As a result, the block wasn't added into the kobolds inventory. If you see this message, pls tell trol about it and send her the following stacktrace. Do you maybe remember what block the kobold just removed? Stacktrace follwing:");
            Main.LOGGER.warn("block in question: " + this.world.getBlockState(blockPos).getBlock().getTranslationKey());
            Main.LOGGER.error(illegalArgumentException.getMessage());
        }
        this.saplingStack = this.createSaplingFromLog(blockPos);
        this.world.destroyBlock(blockPos, false);
        int n = 0;
        for (BlockPos blockPos2 : tribeTask.getBlocks()) {
            if (this.world.getBlockState(blockPos2).getBlock() instanceof BlockLog) {
                ++n;
            }
        }
        HashSet<BlockPos> hashSet3 = new HashSet<BlockPos>();
        for (int i = 0; i < n; ++i) {
            hashSet3.add(blockPos.add(0, i, 0));
        }
        HashSet<BlockPos> hashSet4 = new HashSet<BlockPos>();
        for (BlockPos blockPos3 : tribeTask.getBlocks()) {
            if (hashSet3.contains(blockPos3)) {
                continue;
            }
            hashSet4.add(blockPos3);
        }
        if (!hashSet4.isEmpty() && entityPlayer != null) {
            ModNetwork.network.sendTo((IMessage)new SendBlocksPacket(hashSet4, false), (EntityPlayerMP)entityPlayer);
        }
        int n2 = 1;
        while (true) {
            BlockPos blockPos4 = blockPos.add(0, n2, 0);
            IBlockState iBlockState = this.world.getBlockState(blockPos4);
            if (iBlockState.getBlock() instanceof BlockLog) {
                this.world.destroyBlock(blockPos4, false);
                EntityFallingBlock entityFallingBlock = new EntityFallingBlock(this.world, (double)blockPos4.getX() + 0.5, blockPos4.getY(), (double)blockPos4.getZ() + 0.5, iBlockState);
                entityFallingBlock.fallTime = 1;
                this.world.spawnEntity(entityFallingBlock);
            }
            if (!tribeTask.getBlocks().contains(blockPos4)) {
                break;
            }
            ++n2;
        }
    }

    ItemStack createSaplingFromLog(BlockPos blockPos) {
        ItemStack itemStack;
        try {
            itemStack = this.world.getBlockState(blockPos).getBlock().getItem(this.world, blockPos, this.world.getBlockState(blockPos));
        }
        catch (IllegalArgumentException illegalArgumentException) {
            Main.LOGGER.error("Couldn't turn a wooden block into an item to get its meta data. As a result the kobold is just gonna plant a oak saplinig instead. If you see this message, pls tell trol about it and send her the following stacktrace. Do you maybe remember what block the kobold just removed? Stacktrace follwing:");
            Main.LOGGER.warn("block in question: " + this.world.getBlockState(blockPos).getBlock().getTranslationKey());
            Main.LOGGER.error(illegalArgumentException.getMessage());
            return new ItemStack(Blocks.SAPLING, 1, 0);
        }
        int i = ItemBlock.getIdFromItem(itemStack.getItem());
        int n = itemStack.getMetadata();
        if (i == 17 && n == 1) {
            return new ItemStack(Blocks.SAPLING, 1, 1);
        }
        if (i == 17 && n == 2) {
            return new ItemStack(Blocks.SAPLING, 1, 2);
        }
        if (i == 17 && n == 3) {
            return new ItemStack(Blocks.SAPLING, 1, 3);
        }
        if (i == 162 && n == 0) {
            return new ItemStack(Blocks.SAPLING, 1, 4);
        }
        if (i == 162 && n == 1) {
            return new ItemStack(Blocks.SAPLING, 1, 5);
        }
        return new ItemStack(Blocks.SAPLING, 1, 0);
    }

    void approachTreeToChop(BlockPos blockPos, UUID uUID) {
        BlockPos blockPos2 = null;
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>();
        if (this.world.getBlockState(blockPos.north().down()).isFullCube() && !this.world.getBlockState(blockPos.north()).isFullBlock()) {
            arrayList.add(blockPos.north());
        }
        if (this.world.getBlockState(blockPos.east().down()).isFullCube() && !this.world.getBlockState(blockPos.east()).isFullBlock()) {
            arrayList.add(blockPos.east());
        }
        if (this.world.getBlockState(blockPos.south().down()).isFullCube() && !this.world.getBlockState(blockPos.south()).isFullBlock()) {
            arrayList.add(blockPos.south());
        }
        if (this.world.getBlockState(blockPos.west().down()).isFullCube() && !this.world.getBlockState(blockPos.west()).isFullBlock()) {
            arrayList.add(blockPos.west());
        }
        for (BlockPos blockPos3 : arrayList) {
            if (blockPos2 == null) {
                blockPos2 = blockPos3;
                continue;
            }
            double d = new Vec3d((float)blockPos2.getX() + 0.5f, blockPos2.getY(), (float)blockPos2.getZ() + 0.5f).distanceTo(this.getPositionVector());
            double d2 = new Vec3d((float)blockPos3.getX() + 0.5f, blockPos3.getY(), (float)blockPos3.getZ() + 0.5f).distanceTo(this.getPositionVector());
            if (d2 < d) {
                blockPos2 = blockPos3;
            }
        }
        if (blockPos2 == null) {
            TribeManager.cancelTaskOfWorker(uUID, this);
            EntityPlayer entityPlayer = this.getMasterPlayer();
            if (entityPlayer == null) {
                return;
            }
            entityPlayer.sendStatusMessage(new TextComponentString("Your kobolds cannot fall this tree because it starts underground"), true);
            return;
        }
        if (this.getPosition().getDistance(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ()) <= 1.0) {
            float f = 0.0f;
            if (blockPos2.subtract(blockPos).equals(new BlockPos(1, 0, 0))) {
                f = 90.0f;
            }
            if (blockPos2.subtract(blockPos).equals(new BlockPos(0, 0, 1))) {
                f = 180.0f;
            }
            if (blockPos2.subtract(blockPos).equals(new BlockPos(-1, 0, 0))) {
                f = -90.0f;
            }
            this.setTargetPosition(new Vec3d((double)blockPos2.getX() + 0.5, blockPos2.getY(), (double)blockPos2.getZ() + 0.5));
            this.setSyncedYaw(f);
            this.syncedData.set(SHOULD_BE_AT_TARGET_POS, true);
            this.syncedData.set(CHOPPING_TREE, true);
            this.setCurrentAction(SexAction.MINE);
            this.world.destroyBlock(blockPos2.up(), false);
            return;
        }
        if (Math.abs(this.getPosition().getY() - blockPos2.getY()) > 4) {
            this.teleportWithParticles(blockPos2);
            return;
        }
        BlockPos blockPos4 = this.shortenTargetPos(blockPos2);
        this.getNavigator().tryMoveToXYZ((double)blockPos4.getX() + 0.5, blockPos4.getY(), (double)blockPos4.getZ() + 0.5, 0.35);
        this.updatePathMotion();
    }

    void syncBodyColorWithTribe() {
         if (this.editedColorManually) {
             return;
         }

        Optional<UUID> optional = this.syncedData.get(TRIBE_ID);
         if (!optional.isPresent()) {
             return;
         }

        this.syncedData.set(BODY_COLOR, TribeManager.getTribeColor((UUID)optional.get()).toString());
    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        // Cum actions are terminal; block switching back into their slow/fast variants.
        if (this.getCurrentAction() == SexAction.MATING_PRESS_CUM && (sexAction == SexAction.MATING_PRESS_SOFT || sexAction == SexAction.MATING_PRESS_HARD)) {
            return;
        }
        if (this.getCurrentAction() == SexAction.KOBOLD_ANAL_CUM && (sexAction == SexAction.KOBOLD_ANAL_SLOW || sexAction == SexAction.KOBOLD_ANAL_FAST)) {
            return;
        }
        if (this.getCurrentAction() == SexAction.CUMBLOWJOB && (sexAction == SexAction.SUCKBLOWJOB || sexAction == SexAction.THRUSTBLOWJOB)) {
            return;
        }
        if (sexAction == SexAction.MATING_PRESS_CUM) {
            this.eggLayTimer = 0;
        }
        super.setCurrentAction(sexAction);
    }

    @Override
    public void onDeath(DamageSource damageSource) {
         super.onDeath(damageSource);
         if (this.world.isRemote) {
             return;
         }

        Optional<UUID> optional = this.syncedData.get(TRIBE_ID);
         if (!optional.isPresent()) {
             return;
         }

        UUID uUID = (UUID)optional.get();
        TribeManager.removeMember(uUID, this);
        if (this.hasMaster()) {
            EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(UUID.fromString((String)this.getDataManager().get(MASTER)));
             if (entityPlayer != null) {
                 entityPlayer.sendMessage(new TextComponentString(String.format("%s%s%s has perished %suwu", new Object[]{TextFormatting.RED, this.getCharacterName(), TextFormatting.WHITE, TextFormatting.RED})));
             }

        }
    }

    @Override
    protected SexAction getAlternateAction(SexAction sexAction) {
         if (sexAction == SexAction.SUCKBLOWJOB_BLINK) {
             return SexAction.THRUSTBLOWJOB;
         }

         if (sexAction == SexAction.KOBOLD_ANAL_SLOW) {
             return SexAction.KOBOLD_ANAL_FAST;
         }

        return null;
    }

    @Override
    protected SexAction getOrgasmAction(SexAction sexAction) {
        if (sexAction == SexAction.THRUSTBLOWJOB || sexAction == SexAction.SUCKBLOWJOB_BLINK) {
            return SexAction.CUMBLOWJOB;
        }
        if (sexAction == SexAction.KOBOLD_ANAL_SLOW || sexAction == SexAction.KOBOLD_ANAL_FAST) {
            return SexAction.KOBOLD_ANAL_CUM;
        }
        if (sexAction == SexAction.MATING_PRESS_HARD || sexAction == SexAction.MATING_PRESS_SOFT) {
            return SexAction.MATING_PRESS_CUM;
        }
        return null;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        super.writeEntityToNBT(nBTTagCompound);
        nBTTagCompound.setFloat("body_size", this.syncedData.get(SIZE).floatValue());
        nBTTagCompound.setInteger("eyeColorX", ((BlockPos)this.syncedData.get(EYE_COLOR)).getX());
        nBTTagCompound.setInteger("eyeColorY", ((BlockPos)this.syncedData.get(EYE_COLOR)).getY());
        nBTTagCompound.setInteger("eyeColorZ", ((BlockPos)this.syncedData.get(EYE_COLOR)).getZ());
        nBTTagCompound.setString("model", (String)this.syncedData.get(MODEL_SEED));
        nBTTagCompound.setString("name", this.syncedData.get(NAME));
        nBTTagCompound.setString("master", (String)this.syncedData.get(MASTER));
        nBTTagCompound.setTag("inventory", this.inventory.serializeNBT());
        nBTTagCompound.setString("bodyColor", (String)this.syncedData.get(BODY_COLOR));
        nBTTagCompound.setBoolean("editedColorManually", this.editedColorManually);
        Optional<UUID> optional = this.syncedData.get(TRIBE_ID);
         if (optional.isPresent()) {
             nBTTagCompound.setUniqueId("tribeId", (UUID)optional.get());
             nBTTagCompound.setBoolean("isLeader", TribeManager.isLeader((UUID)optional.get(), this));
             nBTTagCompound.setString("tribeName", this.syncedData.get(TRIBE_NAME));
         }

    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
        super.readEntityFromNBT(nBTTagCompound);
        String string = nBTTagCompound.getString("model");
        if (!"".equals(string)) {
            this.syncedData.set(MODEL_SEED, string);
        }
        BlockPos blockPos = new BlockPos(nBTTagCompound.getInteger("eyeColorX"), nBTTagCompound.getInteger("eyeColorY"), nBTTagCompound.getInteger("eyeColorZ"));
        if (!BlockPos.ORIGIN.equals(blockPos)) {
            this.syncedData.set(EYE_COLOR, blockPos);
        }
        this.syncedData.set(SIZE, Float.valueOf(nBTTagCompound.getFloat("body_size")));
        this.syncedData.set(NAME, nBTTagCompound.getString("name"));
        this.syncedData.set(MASTER, nBTTagCompound.getString("master"));
        this.inventory.deserializeNBT(nBTTagCompound.getCompoundTag("inventory"));
        String string2 = nBTTagCompound.getString("bodyColor");
        if (!"".equals(string2)) {
            this.syncedData.set(BODY_COLOR, nBTTagCompound.getString("bodyColor"));
        }
        this.editedColorManually = nBTTagCompound.getBoolean("editedColorManually");
        UUID uUID = nBTTagCompound.getUniqueId("tribeId");
        if (uUID == null || this.isDead) {
            return;
        }
        this.syncedData.set(TRIBE_ID, Optional.of(uUID));
        if (!TribeManager.tribeExists(uUID)) {
            TribeManager.createTribe(uUID, EyeAndKoboldColor.valueOf((String)this.syncedData.get(BODY_COLOR)));
        }
        TribeManager.addMember(uUID, this);
        if (nBTTagCompound.getBoolean("isLeader")) {
            TribeManager.setLeader(uUID, this);
        }
        this.syncedData.set(TRIBE_NAME, nBTTagCompound.getString("tribeName"));
    }

    @Override
    public boolean hasRoofAbove() {
        if (this.isRegistered()) {
            return false;
        }
        Block block = this.world.getBlockState(this.getPosition().add(0, 1, 0)).getBlock();
        return !block.isPassable(this.world, this.getPosition().add(0, 1, 0));
    }

    boolean isInventoryEmpty() {
        for (int n = 0; n < this.inventory.getSlots(); ++n) {
            if (!this.inventory.getStackInSlot(n).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    boolean canFitTaskDrops(TribeTask tribeTask) {
        ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
        for (BlockPos blockPos : tribeTask.getBlocks()) {
            try {
                IBlockState iBlockState = this.world.getBlockState(blockPos);
                ItemStack itemStack = iBlockState.getBlock().getItem(this.world, blockPos, iBlockState);
                arrayList.add(itemStack);
            }
            catch (IllegalArgumentException illegalArgumentException) {}
        }
        return this.canFitItemStacks(arrayList);
    }

    boolean canFitItemStack(ItemStack itemStack) {
        return this.insertItemStack(this.inventory, itemStack, true, false);
    }

    boolean canFitItemStacks(List<ItemStack> list) {
        ItemStackHandler itemStackHandler = new ItemStackHandler(this.inventory.getSlots());
         for (int i = 0; i < itemStackHandler.getSlots(); ++i) {
             itemStackHandler.setStackInSlot(i, this.inventory.getStackInSlot(i));
         }

        for (ItemStack itemStack : list) {
             if (this.insertItemStack(itemStackHandler, itemStack, true, false)) continue;
             return false;

        }
        return true;
    }

    boolean addItemStack(ItemStack itemStack) {
        return this.insertItemStack(this.inventory, itemStack, false, true);
    }

    boolean insertItemStack(ItemStackHandler itemStackHandler, ItemStack itemStack, boolean bl, boolean flag) {
        for (int n = 0; n < itemStackHandler.getSlots(); ++n) {
            ItemStack itemStack2 = itemStackHandler.getStackInSlot(n);
            if (itemStack2.getItem() != itemStack.getItem()) {
                continue;
            }
            if (itemStack2.getMetadata() != itemStack.getMetadata()) {
                continue;
            }
            int i = itemStack2.getMaxStackSize();
            if (i <= itemStack.getCount() + itemStack2.getCount()) {
                int i3 = i - itemStack2.getCount();
                itemStack2.setCount(i);
                itemStack.setCount(itemStack.getCount() - i3);
                continue;
            }
            if (bl) {
                return true;
            }
            itemStack2.setCount(itemStack2.getCount() + itemStack.getCount());
            return true;
        }
        for (int n = 0; n < itemStackHandler.getSlots(); ++n) {
            ItemStack itemStack2 = itemStackHandler.getStackInSlot(n);
            if (itemStack2.getItem() != Items.AIR) {
                continue;
            }
            if (!bl) {
                itemStackHandler.setStackInSlot(n, itemStack);
            }
            return true;
        }
        if (bl) {
            return false;
        }
        if (!flag) {
            return false;
        }
        EntityItem entityItem = new EntityItem(this.world);
        entityItem.setItem(itemStack);
        entityItem.setPosition(this.posX, this.posY, this.posZ);
        this.world.spawnEntity(entityItem);
        return false;
    }

    void playKoboldSound(SoundEvent soundEvent, float f) {
        float f2 = 0.25f - this.syncedData.get(SIZE).floatValue();
        double d = f2 / 0.25f;
        float f3 = (float)MathUtil.lerp((double)0.9f, (double)1.1f, d);
        this.playSoundAt(soundEvent, f, f3);
    }

    void playKoboldSound(SoundEvent soundEvent) {
        this.playKoboldSound(soundEvent, 1.0f);
    }

    void playRandomKoboldSound(SoundEvent[] soundEventArray) {
        this.playRandomKoboldSound(soundEventArray, 1.0f);
    }

    void playRandomKoboldSound(SoundEvent[] soundEventArray, float f) {
        this.playKoboldSound(soundEventArray[this.getRNG().nextInt(soundEventArray.length)], f);
    }

    @Override
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        if (this.world instanceof DummyWorldClient) {
            return PlayState.STOP;
        }
        if (this.actionController == null) {
            this.createAnimationControllers();
        }
        float f = 0.25f - this.getDataManager().get(SIZE).floatValue();
        GeckoLibCache.getInstance().parser.setValue("size", f);
        String controllerName = animationEvent.getController().getName();
        switch (controllerName) {
            case "eyes": {
                if (this.getCurrentAction() == SexAction.NULL) {
                    this.playAnimation("animation.kobold.blink", true, animationEvent);
                } else {
                    this.playAnimation("animation.kobold.null", true, animationEvent);
                }
                break;
            }
            case "movement": {
                if (this.getCurrentAction() != SexAction.NULL) {
                    this.playAnimation("animation.kobold.null", true, animationEvent);
                    break;
                }
                if (this.isRiding()) {
                    this.playAnimation("animation.kobold.sit", true, animationEvent);
                    break;
                }
                double d = Math.abs(this.prevPosX - this.posX) + Math.abs(this.prevPosZ - this.posZ);
                if (!this.syncedData.get(SHOULD_BE_AT_TARGET_POS).booleanValue() && d > 0.0) {
                    if (this.onGround && Math.abs(Math.abs(this.prevPosY) - Math.abs(this.posY)) < 0.1) {
                        this.rotationYaw = this.rotationYawHead;
                        double d2 = 1.0 + f * 2.0f;
                        this.movementController.setAnimationSpeed(d2);
                        if (this.hasRoofAbove()) {
                            this.playAnimation("animation.kobold.crouch_walk", true, animationEvent);
                            break;
                        }
                        if (this.syncedData.get(TRIBE_IN_DANGER).booleanValue()) {
                            this.playAnimation("animation.kobold.run_armed", true, animationEvent);
                            break;
                        }
                        if (d > 0.2) {
                            this.playAnimation("animation.kobold.run", true, animationEvent);
                        } else {
                            this.playAnimation("animation.kobold.walk", true, animationEvent);
                        }
                        break;
                    }
                    this.playAnimation("animation.kobold.fly", true, animationEvent);
                    break;
                }
                if (this.hasRoofAbove()) {
                    this.playAnimation("animation.kobold.crouch_idle", true, animationEvent);
                    break;
                }
                this.playAnimation(this.syncedData.get(TRIBE_IN_DANGER).booleanValue() ? "animation.kobold.idle_armed" : "animation.kobold.idle", true, animationEvent);
                break;
            }
            case "action": {
                switch (this.getCurrentAction()) {
                    case NULL: {
                        this.playAnimation("animation.kobold.null", true, animationEvent);
                        break;
                    }
                    case ATTACK: {
                        this.playAnimation("animation.kobold.attack", false, animationEvent);
                        break;
                    }
                    case RIDE:
                    case SIT: {
                        this.playAnimation("animation.kobold.sit", true, animationEvent);
                        break;
                    }
                    case MINE: {
                        this.playAnimation("animation.kobold.fall_tree", true, animationEvent);
                        break;
                    }
                    case PAYMENT: {
                        this.playAnimation("animation.kobold.paymentBackpack", true, animationEvent);
                        break;
                    }
                    case STARTBLOWJOB: {
                        this.playAnimation("animation.kobold.blowjobStart", false, animationEvent);
                        break;
                    }
                    case SUCKBLOWJOB_BLINK: {
                        String string = this.blowjobLeftSide ? "R" : "L";
                        String string2 = this.blowjobSwitchActive ? "Switch" : "";
                        this.playAnimation("animation.kobold.blowjobSlow" + string + string2, true, animationEvent);
                        break;
                    }
                    case THRUSTBLOWJOB: {
                        this.playAnimation("animation.kobold.blowjobFast", true, animationEvent);
                        break;
                    }
                    case CUMBLOWJOB: {
                        this.playAnimation("animation.kobold.blowjobCum", false, animationEvent);
                        break;
                    }
                    case KOBOLD_ANAL_START: {
                        this.playAnimation("animation.kobold.analStart", false, animationEvent);
                        break;
                    }
                    case KOBOLD_ANAL_SLOW: {
                        this.playAnimation("animation.kobold.analSoft", true, animationEvent);
                        break;
                    }
                    case KOBOLD_ANAL_FAST: {
                        this.playAnimation("animation.kobold.analHard", true, animationEvent);
                        break;
                    }
                    case KOBOLD_ANAL_CUM: {
                        this.playAnimation("animation.kobold.analCum", true, animationEvent);
                        break;
                    }
                    case SLEEP: {
                        this.playAnimation("animation.kobold.sleep", true, animationEvent);
                        break;
                    }
                    case MATING_PRESS_START: {
                        this.playAnimation("animation.kobold.mating_press_start", false, animationEvent);
                        break;
                    }
                    case MATING_PRESS_SOFT: {
                        this.playAnimation("animation.kobold.mating_press_soft", true, animationEvent);
                        break;
                    }
                    case MATING_PRESS_HARD: {
                        this.playAnimation("animation.kobold.mating_press_hard", true, animationEvent);
                        break;
                    }
                    case MATING_PRESS_CUM: {
                        this.playAnimation("animation.kobold.mating_press_cum", true, animationEvent);
                        break;
                    }
                }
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

        AnimationController.ISoundListener iSoundListener = soundKeyframeEvent -> {
            String string = soundKeyframeEvent.sound;
            switch (string) {
                case "attackSound": {
                    this.playSoundAt(SoundEvents.ENTITY_PLAYER_ATTACK_STRONG);
                    break;
                }
                case "paymentMSG1": {
                    this.displayPlayerMessageLocally(this.getPartnerUuid(), "I'd like to use ur services owo");
                    this.playRandomSoundAt(ModSounds.MISC_PLOB);
                    break;
                }
                case "plob": {
                    this.playRandomSoundAt(ModSounds.MISC_PLOB);
                    break;
                }
                case "blackScreen": {
                    if (this.isLocalPlayerPartner()) {
                        ScreenWipeTransitionOverlay.start();
                    }
                    break;
                }
                case "paymentDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.handleQueuedAction();
                    }
                    break;
                }
                case "blowjobStartMSG1": {
                    if (this.isLocalPlayerPartner()) {
                        EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                        Vec3d vec3d = VectorUtil.rotateYaw(new Vec3d(0.0, 0.625 - entityPlayerSP.getEyeHeight(), -1.0), this.getSyncedYaw().floatValue() + 180.0f);
                        ModNetwork.network.sendToServer(new TeleportPlayerPacket(this.getPartnerUuid().toString(), this.getTargetPosition().add(vec3d), this.getSyncedYaw().floatValue() + 180.0f, 0.0f));
                    }
                    break;
                }
                case "blowjobStartMSG2": {
                    if (this.isLocalPlayerPartner()) {
                        EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                        Vec3d vec3d = VectorUtil.rotateYaw(new Vec3d(0.5, 0.5 - entityPlayerSP.getEyeHeight(), -0.6875), this.getSyncedYaw().floatValue() + 180.0f);
                        ModNetwork.network.sendToServer(new TeleportPlayerPacket(this.getPartnerUuid().toString(), this.getTargetPosition().add(vec3d), this.getSyncedYaw().floatValue() + 180.0f - 40.0f, 0.0f));
                    }
                    break;
                }
                case "lipsound": {
                    if (this.getRNG().nextBoolean()) {
                        this.playRandomSoundAt(ModSounds.GIRLS_ALLIE_LIPSOUND, 1.5f);
                    } else {
                        this.playRandomSoundAt(ModSounds.GIRLS_JENNY_LIPSOUND, 1.5f);
                    }
                    HornyMeterHudOverlay.addProgress(0.02);
                    break;
                }
                case "touch": {
                    this.playRandomSoundAt(ModSounds.MISC_TOUCH);
                    break;
                }
                case "blowjobStartDone": {
                    this.setCurrentAction(SexAction.SUCKBLOWJOB_BLINK);
                    this.blowjobSwitchActive = false;
                    this.blowjobLeftSide = true;
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "switch": {
                    this.blowjobSwitchActive = this.getRNG().nextBoolean();
                    this.actionController.clearAnimationCache();
                    break;
                }
                case "endSwitch": {
                    this.blowjobSwitchActive = false;
                    this.blowjobLeftSide = !this.blowjobLeftSide;
                    this.actionController.clearAnimationCache();
                    break;
                }
                case "blowjobFastDone": {
                    if (this.isLocalPlayerPartner() && !AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.SUCKBLOWJOB_BLINK);
                    }
                    break;
                }
                case "cumLoud": {
                    this.playRandomSoundAt(ModSounds.MISC_SMALLINSERTS, 3.0f);
                    break;
                }
                case "cumQuiet": {
                    this.playRandomSoundAt(ModSounds.MISC_SMALLINSERTS, 1.5f);
                    break;
                }
                case "analCumDone":
                case "blowjobCumDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.endInteraction();
                        HornyMeterHudOverlay.hide();
                    }
                    break;
                }
                case "analStartDone": {
                    this.setCurrentAction(SexAction.KOBOLD_ANAL_SLOW);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "analStartCam": {
                    if (this.isLocalPlayerPartner()) {
                        EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                        Vec3d vec3d = VectorUtil.rotateYaw(new Vec3d(0.0, 0.5625 - entityPlayerSP.getEyeHeight(), 0.5625), this.getSyncedYaw().floatValue() + 180.0f);
                        ModNetwork.network.sendToServer(new TeleportPlayerPacket(this.getPartnerUuid().toString(), this.getTargetPosition().add(vec3d), this.getSyncedYaw().floatValue(), 0.0f));
                    }
                    break;
                }
                case "pounding": {
                    this.playRandomSoundAt(ModSounds.MISC_POUNDING);
                    break;
                }
                case "analFastRapid": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        if (this.getCurrentAction() == SexAction.KOBOLD_ANAL_FAST) {
                            this.actionController.tickOffset = 0.0;
                        }
                        this.setCurrentAction(SexAction.KOBOLD_ANAL_FAST);
                    }
                    break;
                }
                case "analDone": {
                    if (this.getCurrentAction() == SexAction.KOBOLD_ANAL_FAST) {
                        this.setCurrentAction(SexAction.KOBOLD_ANAL_SLOW);
                    }
                    break;
                }
                case "analHard": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04);
                    }
                    break;
                }
                case "analSoft": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "cum": {
                    this.playRandomSoundAt(ModSounds.MISC_SMALLINSERTS, 2.0f);
                    break;
                }
                case "giggle": {
                    this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_GIGGLE);
                    break;
                }
                case "moan": {
                    this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_MOAN);
                    break;
                }
                case "moanMating": {
                    --this.moanSoundCounter;
                    if (this.moanSoundCounter <= 0) {
                        this.moanSoundCounter = 3;
                        this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_MOAN);
                    }
                    break;
                }
                case "analHardMSG1": {
                    --this.moanSoundCounter;
                    if (this.moanSoundCounter <= 0) {
                        this.moanSoundCounter = 4;
                        this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_MOAN);
                    }
                    break;
                }
                case "orgasm": {
                    this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_ORGASM);
                    break;
                }
                case "breath": {
                    this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_LIGHTBREATHING, 0.5f);
                    break;
                }
                case "haa": {
                    this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_HAA, 0.7f);
                    break;
                }
                case "interested": {
                    this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_INTERESTED);
                    break;
                }
                case "yep": {
                    this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_YEP);
                    break;
                }
                case "bjmoan": {
                    this.playKoboldSound(ModSounds.pickRandomSound(ModSounds.GIRLS_KOBOLD_BJMOAN));
                    break;
                }
                case "blowjobStartbreath": {
                    int n = this.getRNG().nextInt(3);
                    this.playKoboldSound(ModSounds.GIRLS_KOBOLD_LIGHTBREATHING[n]);
                    break;
                }
                case "matingCam": {
                    if (this.isLocalPlayerPartner()) {
                        EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                        Vec3d vec3d = VectorUtil.rotateYaw(new Vec3d(0.0, 0.4375 - entityPlayerSP.eyeHeight, -0.6875), this.getSyncedYaw().floatValue() + 180.0f);
                        vec3d = vec3d.add(this.getTargetPosition());
                        ModNetwork.network.sendToServer(new TeleportPlayerPacket(entityPlayerSP.getPersistentID().toString(), vec3d, this.getSyncedYaw().floatValue() + 180.0f, 10.0f));
                    }
                    break;
                }
                case "mating_press_startDone": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    if (this.isLocalPlayerPartner()) {
                        this.setCurrentAction(SexAction.MATING_PRESS_SOFT);
                    }
                    break;
                }
                case "mating_press_hardDone": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04);
                    }
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.MATING_PRESS_HARD);
                    }
                    break;
                }
                case "mating_press_softReady": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04);
                    }
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.resetAnimationControllers();
                    }
                    break;
                }
                case "mating_press_hardReady": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04);
                    }
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.resetAnimationControllers();
                    }
                    break;
                }
                case "mating_cum_cam": {
                    if (this.isLocalPlayerPartner()) {
                        EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                        Vec3d vec3d = VectorUtil.rotateYaw(new Vec3d(0.0, 1.1875 - entityPlayerSP.eyeHeight, 0.125), this.getSyncedYaw().floatValue() + 180.0f);
                        vec3d = vec3d.add(this.getTargetPosition());
                        ModNetwork.network.sendToServer(new TeleportPlayerPacket(entityPlayerSP.getPersistentID().toString(), vec3d, this.getSyncedYaw().floatValue() + 180.0f, 70.0f));
                    }
                    break;
                }
                case "cumMsg": {
                    this.displayChatLocally("I.. hope I am satisfying you sir");
                    this.playKoboldSound(ModSounds.GIRLS_KOBOLD_SAD[this.getRNG().nextInt(1)]);
                    break;
                }
                case "renderEgg": {
                    this.renderEgg = true;
                    this.playRandomSoundAt(ModSounds.MISC_PLOB, 0.5f);
                    break;
                }
                case "mating_press_cumDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.endInteraction();
                    }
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
    public int getSizeInventory() {
        return 27;
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    public ItemStack getStackInSlot(int n) {
         if (n >= this.inventory.getSlots()) {
             return ItemStack.EMPTY;
         }

        return this.inventory.getStackInSlot(n);
    }

    @Override
    public ItemStack decrStackSize(int n, int i) {
        return this.inventory.extractItem(n, i, false);
    }

    @Override
    public ItemStack removeStackFromSlot(int n) {
        return this.inventory.extractItem(n, this.inventory.getStackInSlot(n).getCount(), false);
    }

    @Override
    public void setInventorySlotContents(int n, ItemStack itemStack) {
        this.inventory.setStackInSlot(n, itemStack);
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public void markDirty() {
    }

    @Override
    public boolean isUsableByPlayer(EntityPlayer entityPlayer) {
        return true;
    }

    @Override
    public void openInventory(EntityPlayer entityPlayer) {
    }

    @Override
    public void closeInventory(EntityPlayer entityPlayer) {
    }

    @Override
    public boolean isItemValidForSlot(int n, ItemStack itemStack) {
        return true;
    }

    @Override
    public int getField(int n) {
        return n;
    }

    @Override
    public void setField(int n, int i) {
    }

    @Override
    public int getFieldCount() {
        return 0;
    }

    @Override
    public void clear() {
    }

    public static class c {
        int clientTickCounter = 0;

        @SubscribeEvent
        public void onLivingDeath(LivingDeathEvent livingDeathEvent) {
            if (livingDeathEvent.getEntityLiving() instanceof KoboldEntity) {
                KoboldEntity koboldEntity = (KoboldEntity)livingDeathEvent.getEntityLiving();
                 if (koboldEntity.world.isRemote) {
                     return;
                 }

                for (int i = 0; i < koboldEntity.inventory.getSlots(); ++i) {
                    ItemStack itemStack = koboldEntity.inventory.getStackInSlot(i);
                     if (itemStack.getItem() == Items.AIR) continue;
                     koboldEntity.dropItem(itemStack.getItem(), itemStack.getCount());
                     continue;

                }
            }
        }

        @SubscribeEvent
        public void onLivingHurtAttacked(LivingHurtEvent livingHurtEvent) {
            EntityPlayer entityPlayer;
            Entity entity = livingHurtEvent.getEntity();
            World world = entity.getEntityWorld();
             if (world.isRemote) {
                 return;
             }

             if (!(entity instanceof KoboldEntity)) {
                 return;
             }

            KoboldEntity koboldEntity = (KoboldEntity)entity;
            Optional<UUID> optional = koboldEntity.getDataManager().get(TRIBE_ID);
             if (!optional.isPresent()) {
                 return;
             }

            Entity entity2 = livingHurtEvent.getSource().getTrueSource();
             if (entity2 == null) {
                 return;
             }

             if (!(entity2 instanceof EntityLivingBase)) {
                 return;
             }

            if (entity2 instanceof EntityPlayer) {
                entityPlayer = (EntityPlayer)entity2;
                 if (entityPlayer.capabilities.isCreativeMode) {
                     return;
                 }

                 if (entityPlayer.equals(koboldEntity.getMasterPlayer())) {
                     return;
                 }

            }
            entityPlayer = koboldEntity.getMasterPlayer();
             if (entityPlayer != null) {
                 entityPlayer.sendStatusMessage(new TextComponentString((Object)((Object)TextFormatting.RED) + "Your Tribe is under Attack!"), true);
             }

            TribeManager.addAttackTarget((UUID)optional.get(), (EntityLivingBase)entity2);
        }

        @SubscribeEvent
        public void onWorldUnload(WorldEvent.Unload unload) {
            try {
                for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
                     if (!(girlEntity instanceof KoboldEntity)) {
                         continue;
                     }

                    KoboldEntity koboldEntity = (KoboldEntity)girlEntity;
                    Optional<UUID> optional = koboldEntity.getDataManager().get(TRIBE_ID);
                     if (!optional.isPresent()) {
                         continue;
                     }

                     if (!TribeManager.isLeader((UUID)optional.get(), koboldEntity)) {
                         continue;
                     }

                    koboldEntity.removeCampfire((UUID)optional.get());
                }
            }
            catch (ConcurrentModificationException concurrentModificationException) {
                // empty catch block
            }
        }

        @SubscribeEvent
        public void onLivingHurtInWall(LivingHurtEvent livingHurtEvent) {
             if (livingHurtEvent.getSource() != DamageSource.IN_WALL) {
                 return;
             }

            Entity entity = livingHurtEvent.getEntity();
             if (entity instanceof KoboldEntity) {
                 entity.setPosition(entity.posX, entity.posY + 1.0, entity.posZ);
                 livingHurtEvent.setCanceled(true);
             }

        }

        @SideOnly(value=Side.CLIENT)
        @SubscribeEvent
        public void onClientTick(TickEvent.ClientTickEvent clientTickEvent) {
            WorldClient worldClient = Minecraft.getMinecraft().world;
             if (worldClient == null) {
                 return;
             }

             if (++this.clientTickCounter % 20 == 0) {
                 ModNetwork.network.sendToServer((IMessage)new GetTribeUIValuesPacket());
             }

        }

    }
}

