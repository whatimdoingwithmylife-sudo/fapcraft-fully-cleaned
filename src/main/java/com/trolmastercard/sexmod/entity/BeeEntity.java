/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.fml.common.network.simpleimpl.IMessage
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.client.gui.BeeGirlCommandMenuScreen;
import com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay;
import com.trolmastercard.sexmod.client.gui.ScreenWipeTransitionOverlay;
import com.trolmastercard.sexmod.entity.HornyPotion;
import com.trolmastercard.sexmod.entity.InventoryGirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.entity.ai.GirlFollowAI;
import com.trolmastercard.sexmod.entity.ai.ToggleableWatchClosestAI;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.network.SendCompanionHomePacket;
import com.trolmastercard.sexmod.network.SetPlayerMovementPacket;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWanderAvoidWaterFlying;
import net.minecraft.entity.ai.EntityFlyHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.play.server.SPacketParticles;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateFlying;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;

public class BeeEntity
extends InventoryGirlEntity {
    public float timeSinceLastSex = 3200.0f;
    int postSexTicks = 0;
    static final float SEX_READY_THRESHOLD = 4800.0f;
    static final float SEDUCTION_RANGE = 10.0f;
    public static final DataParameter<Boolean> TAMED = EntityDataManager.createKey(BeeEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(112);
    public static final IAttribute SWIM_SPEED = new RangedAttribute((IAttribute)null, "forge.swimSpeed", 1.0D, 0.0D, 1024.0D).setShouldWatch(true);

    public BeeEntity(World world) {
        super(world);
        this.moveHelper = new EntityFlyHelper(this);
        this.setSize(0.3f, 1.5f);
    }

    @Override
    public String getCharacterName() {
        return "Bee";
    }

    @Override
    public float getNameplateOffset() {
        return -0.1f;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.syncedData.register(TAMED, false);
    }

    @Override
    protected PathNavigate createNavigator(World world) {
        PathNavigateFlying pathNavigateFlying = new PathNavigateFlying(this, world);
        pathNavigateFlying.setCanOpenDoors(false);
        pathNavigateFlying.setCanFloat(true);
        pathNavigateFlying.setCanEnterDoors(true);
        this.pathNavigator = pathNavigateFlying;
        return pathNavigateFlying;
    }

    @Override
    protected void applyEntityAttributes() {
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.MAX_HEALTH);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ARMOR);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ARMOR_TOUGHNESS);
        this.getAttributeMap().registerAttribute(SWIM_SPEED);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(16.0);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.FLYING_SPEED);
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(12.0);
        this.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED).setBaseValue(0.4f);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.2f);
    }

    @Override
    protected void initEntityAI() {
        this.watchClosestAI = new ToggleableWatchClosestAI(this, EntityPlayer.class, 3.0f, 1.0f);
        this.tasks.addTask(0, new GirlFollowAI(this));
        this.tasks.addTask(1, new EntityAIPanic(this, 1.25));
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, this.watchClosestAI);
        this.tasks.addTask(3, new EntityAIWanderAvoidWaterFlying(this, 1.0));
    }

    @Override
    public void updateAITasks() {
        super.updateAITasks();
        if (this.isPotionActive(HornyPotion.HORNY_POTION) && this.timeSinceLastSex < 4800.0f && this.getPartnerUuid() == null) {
            this.removePotionEffect(HornyPotion.HORNY_POTION);
            this.timeSinceLastSex = 6.9420184E7f;
        }

        this.updateSeduction();
        if (this.getCurrentAction().equals((Object)SexAction.CITIZEN_CUM)) {
            this.postSexTicks = Math.max(1, this.postSexTicks);
        }

        this.updatePostSexEffects();
        this.limitFlightAltitude();
    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        if (this.getCurrentAction() == SexAction.CITIZEN_CUM
            && (sexAction == SexAction.CITIZEN_FAST || sexAction == SexAction.COWGIRLSLOW)) {
            return;
        }

        super.setCurrentAction(sexAction);
    }

    void updateSeduction() {
         if (this.getPartnerUuid() != null) {
             return;
         }

         if (this.hasMaster()) {
             return;
         }

         this.timeSinceLastSex += 1.0f;
         if (this.timeSinceLastSex < 4800.0f) {
             return;
         }

        EntityPlayer entityPlayer = this.world.getClosestPlayerToEntity(this, 10.0);
         if (entityPlayer == null) {
             return;
         }

         if (BeeEntity.findGirlForPlayer(entityPlayer) != null) {
             return;
         }

         if (PlayerGirlEntity.hasGirlForPlayer(entityPlayer)) {
             return;
         }

        if (entityPlayer.getDistance(this) < 1.5f) {
            this.timeSinceLastSex = 0.0f;
            this.setPartnerUuid(entityPlayer.getPersistentID());
            this.syncedData.set(SHOULD_BE_AT_TARGET_POS, true);
            this.setTargetPosition(this.getPositionInFrontOfPartner());
            this.setSyncedYaw(entityPlayer.rotationYaw - 180.0f);
            this.pathNavigator.clearPath();
            ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(false), (EntityPlayerMP)entityPlayer);
            this.setCurrentAction(SexAction.CITIZEN_START);
            Vec3d vec3d = this.getPositionInFrontOfPartner(0.2);
            entityPlayer.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
        } else {
            this.pathNavigator.clearPath();
            this.pathNavigator.tryMoveToEntityLiving(entityPlayer, 1.0);
        }
    }

    void limitFlightAltitude() {
        RayTraceResult rayTraceResult = this.world.rayTraceBlocks(this.getPositionVector(), new Vec3d(this.posX, 0.0, this.posZ));
        if (rayTraceResult == null) {
            return;
        }

        BlockPos blockPos = rayTraceResult.getBlockPos();
        double d = this.posY - (double)blockPos.getY();
        if (d > 3.0 && this.motionY > 0.0) {
            this.motionY = 0.0;
        }
    }

    void updatePostSexEffects() {
        if (this.postSexTicks == 0) {
            return;
        }

        ++this.postSexTicks;
        if (this.syncedData.get(TAMED).booleanValue()) {
            if (this.postSexTicks >= 40) {
                this.postSexTicks = 0;
            } else {
                for (EntityPlayer entityPlayer : this.world.playerEntities) {
                    if (entityPlayer.getDistance(this) < 15.0f) {
                        ((EntityPlayerMP)entityPlayer).connection.sendPacket(
                            new SPacketParticles(EnumParticleTypes.HEART, true, (float)this.posX, (float)this.posY + 0.3f, (float)this.posZ, 0.2f, 0.3f, 0.2f, 0.25f, 1, new int[0])
                        );
                    }
                }
            }
        } else if (this.postSexTicks < 200) {
            for (EntityPlayer entityPlayer : this.world.playerEntities) {
                if (entityPlayer.getDistance(this) < 15.0f) {
                    ((EntityPlayerMP)entityPlayer).connection.sendPacket(
                        new SPacketParticles(EnumParticleTypes.SPELL, true, (float)this.posX, (float)this.posY + 0.3f, (float)this.posZ, 0.2f, 0.3f, 0.2f, 0.25f, 1, new int[0])
                    );
                }
            }
        } else if (this.postSexTicks == 200) {
            this.syncedData.set(TAMED, this.getRNG().nextBoolean());
        } else if (this.postSexTicks < 250) {
            for (EntityPlayer entityPlayer : this.world.playerEntities) {
                if (entityPlayer.getDistance(this) < 15.0f) {
                    ((EntityPlayerMP)entityPlayer).connection.sendPacket(
                        new SPacketParticles(
                            this.syncedData.get(TAMED).booleanValue() ? EnumParticleTypes.HEART : EnumParticleTypes.VILLAGER_ANGRY,
                            true, (float)this.posX, (float)this.posY + 0.3f, (float)this.posZ, 0.2f, 0.3f, 0.2f, 0.25f, 3, new int[0]
                        )
                    );
                }
            }
        } else {
            this.postSexTicks = 0;
        }

        for (EntityPlayer entityPlayer : this.world.playerEntities) {
            if (entityPlayer.getDistance(this) < 15.0f) {
                ((EntityPlayerMP)entityPlayer).connection.sendPacket(
                    new SPacketParticles(EnumParticleTypes.SPELL, true, (float)this.posX, (float)this.posY + 0.3f, (float)this.posZ, 0.2f, 0.3f, 0.2f, 0.25f, 10, new int[0])
                );
            }
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.timeSinceLastSex < 4800.0f && !this.onGround && this.motionY < 0.0) {
            this.motionY *= 0.4;
        }
    }

    @Override
    public void fall(float f, float f2) {
    }

    @Override
    protected boolean processInteract(EntityPlayer entityPlayer, EnumHand enumHand) {
        if (this.syncedData.get(TAMED).booleanValue()
            && !((Boolean)this.syncedData.get(HAS_CHEST)).booleanValue()
            && entityPlayer.getHeldItem(enumHand).getItem() == Item.getItemFromBlock(Blocks.CHEST)) {
            this.syncedData.set(HAS_CHEST, true);
            entityPlayer.getHeldItem(enumHand).shrink(1);
            return super.processInteract(entityPlayer, enumHand);
        }

        if (this.world.isRemote && this.syncedData.get(TAMED).booleanValue()) {
            this.openCommandMenu(entityPlayer);
        }

        return super.processInteract(entityPlayer, enumHand);
    }

    @SideOnly(value=Side.CLIENT)
    void openCommandMenu(EntityPlayer entityPlayer) {
        Minecraft.getMinecraft().displayGuiScreen(new BeeGirlCommandMenuScreen(this, entityPlayer));
    }

    @Override
    public boolean onPlayerInteract(EntityPlayer entityPlayer) {
        return false;
    }

    @Override
    public void onActionMenuClick(String string, UUID uUID) {
    }

    @Override
    protected SexAction getAlternateAction(SexAction sexAction) {
         if (sexAction == SexAction.CITIZEN_SLOW) {
             return SexAction.CITIZEN_FAST;
         }

        return null;
    }

    @Override
    protected SexAction getOrgasmAction(SexAction sexAction) {
        if (sexAction == SexAction.CITIZEN_FAST || sexAction == SexAction.CITIZEN_SLOW) {
            return SexAction.CITIZEN_CUM;
        }

        return null;
    }

    @Override
    protected void handleQueuedAction() {
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        super.writeEntityToNBT(nBTTagCompound);
        nBTTagCompound.setBoolean("isTamed", this.syncedData.get(TAMED));
        nBTTagCompound.setBoolean("hasChest", (Boolean)this.syncedData.get(HAS_CHEST));
        nBTTagCompound.setTag("inventory", this.chestInventory.serializeNBT());
    }

    @Override
    public void readFromNBT(NBTTagCompound nBTTagCompound) {
         super.readFromNBT(nBTTagCompound);
         if (nBTTagCompound.hasKey("isTamed")) {
             this.syncedData.set(TAMED, nBTTagCompound.getBoolean("isTamed"));
         }

        this.syncedData.set(HAS_CHEST, nBTTagCompound.getBoolean("hasChest"));
        this.chestInventory.deserializeNBT(nBTTagCompound.getCompoundTag("inventory"));
    }

    @Override
    @SideOnly(value=Side.CLIENT)
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        if (this.world instanceof DummyWorldClient) {
            return PlayState.STOP;
        }
        String controllerName = animationEvent.getController().getName();
        switch (controllerName) {
            case "movement": {
                if (this.getCurrentAction() == SexAction.NULL) {
                    this.playAnimation("animation.bee." + (((Boolean)this.syncedData.get(HAS_CHEST)).booleanValue() ? "idle_has_chest" : "idle"), true, animationEvent);
                    break;
                }
                this.playAnimation("animation.bee.null", true, animationEvent);
                break;
            }
            case "action": {
                switch (this.getCurrentAction()) {
                    case CITIZEN_START: {
                        this.playAnimation("animation.bee.sex_start", false, animationEvent);
                        break;
                    }
                    case CITIZEN_SLOW: {
                        this.playAnimation("animation.bee.sex_slow", true, animationEvent);
                        break;
                    }
                    case CITIZEN_FAST: {
                        this.playAnimation("animation.bee.sex_fast", true, animationEvent);
                        break;
                    }
                    case CITIZEN_CUM: {
                        this.playAnimation("animation.bee.sex_cum", false, animationEvent);
                        break;
                    }
                    case THROW_PEARL: {
                        this.playAnimation("animation.bee.throw_pearl", true, animationEvent);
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
                case "pearl": {
                    if (this.isClosestPlayerLocal() && this.getCurrentAction() == SexAction.THROW_PEARL) {
                        ModNetwork.network.sendToServer((IMessage)new SendCompanionHomePacket(this.getGirlUuid()));
                    }
                    break;
                }
                case "resetCumPercentage": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.reset();
                    }
                    break;
                }
                case "sex_fastMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING));
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04);
                    }
                    break;
                }
                case "sex_startMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING));
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "sex_fastDone": {
                    if (this.isLocalPlayerPartner() && !AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.CITIZEN_SLOW);
                        if (this.isLocalPlayerPartner()) {
                            HornyMeterHudOverlay.show();
                        }
                    }
                    break;
                }
                case "sex_startDone": {
                    this.setCurrentAction(SexAction.CITIZEN_SLOW);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "sex_cumMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_CUMINFLATION), 2.0f);
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING));
                    break;
                }
                case "blackscreen": {
                    if (this.isLocalPlayerPartner()) {
                        ScreenWipeTransitionOverlay.start();
                    }
                    break;
                }
                case "sex_cumDone": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.reset();
                        this.endInteraction();
                    }
                    break;
                }
                case "sex_fastReady": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.resetAnimationControllers();
                    }
                    break;
                }
            }
        };
        this.actionController.registerSoundListener(iSoundListener);
        animationData.addAnimationController(this.actionController);
        animationData.addAnimationController(this.movementController);
        animationData.addAnimationController(this.eyesController);
    }

}

