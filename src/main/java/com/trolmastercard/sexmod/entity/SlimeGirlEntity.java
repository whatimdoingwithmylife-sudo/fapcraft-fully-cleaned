/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.fml.common.network.simpleimpl.IMessage
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.ModConstants;
import com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay;
import com.trolmastercard.sexmod.client.gui.ScreenWipeTransitionOverlay;
import com.trolmastercard.sexmod.entity.FriendlySlimeEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.HornyPotion;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModLootTables;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.network.SetPlayerMovementPacket;
import com.trolmastercard.sexmod.util.VectorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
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

public class SlimeGirlEntity
extends GirlEntity {
    static final double JUMP_HORIZONTAL_MOTION = (double)0.7f;
    static final float JUMP_UPWARDS_MOTION = 0.9f;
    static final double JUMP_TRIGGER_TICKS = 100.0;
    static final float AROUSAL_CHANCE = 0.1f;
    static final int PREGNANCY_DURATION = 2400;
    a animationState = a.IDLE;
    public static DataParameter<Integer> TICKS_UNTIL_BIRTH = EntityDataManager.createKey(SlimeGirlEntity.class, DataSerializers.VARINT).getSerializer().createKey(113);
    public static DataParameter<Float> JUMP_YAW = EntityDataManager.createKey(SlimeGirlEntity.class, DataSerializers.FLOAT).getSerializer().createKey(112);
    public static DataParameter<Integer> HORNY_LEVEL = EntityDataManager.createKey(SlimeGirlEntity.class, DataSerializers.VARINT).getSerializer().createKey(111);
    int jumpCycleTicks = 0;
    boolean wasOnGround = true;
    boolean pendingArousal = false;
    int squishSoundCounter = 0;

    public SlimeGirlEntity(World world) {
        super(world);
    }

    @Override
    public String getCharacterName() {
        return "Slime";
    }

    @Override
    public float getNameplateOffset() {
        return 1.6f;
    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        SexAction currentAction = this.getCurrentAction();
        if (currentAction == SexAction.CUMBLOWJOB
            && (sexAction == SexAction.THRUSTBLOWJOB || sexAction == SexAction.SUCKBLOWJOB)) {
            return;
        }

        if (currentAction == SexAction.DOGGYCUM
            && (sexAction == SexAction.DOGGYFAST || sexAction == SexAction.DOGGYSLOW)) {
            return;
        }

        super.setCurrentAction(sexAction);
    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public boolean shouldRenderNameTag() {
        return false;
    }

    @Override
    protected void initEntityAI() {
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.getDataManager().register(HORNY_LEVEL, 0);
        this.getDataManager().register(JUMP_YAW, Float.valueOf(0.0f));
        this.getDataManager().register(TICKS_UNTIL_BIRTH, -1);
    }

    @Override
    protected SexAction getOrgasmAction(SexAction sexAction) {
        if (sexAction == SexAction.SUCKBLOWJOB || sexAction == SexAction.THRUSTBLOWJOB) {
            return SexAction.CUMBLOWJOB;
        }

        if (sexAction == SexAction.DOGGYSLOW || sexAction == SexAction.DOGGYFAST) {
            return SexAction.DOGGYCUM;
        }

        return null;
    }

    @Override
    protected SexAction getAlternateAction(SexAction sexAction) {
         if (sexAction == SexAction.SUCKBLOWJOB) {
             return SexAction.THRUSTBLOWJOB;
         }

         if (sexAction == SexAction.DOGGYSLOW) {
             return SexAction.DOGGYFAST;
         }

        return null;
    }

    @Override
    protected float getJumpUpwardsMotion() {
        return 0.9f;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        super.writeEntityToNBT(nBTTagCompound);
        nBTTagCompound.setInteger("hornyLevel", this.syncedData.get(HORNY_LEVEL));
        nBTTagCompound.setInteger("ticksUntilBirth", this.syncedData.get(TICKS_UNTIL_BIRTH));
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
         super.readEntityFromNBT(nBTTagCompound);
         this.syncedData.set(HORNY_LEVEL, nBTTagCompound.getInteger("hornyLevel"));
         this.syncedData.set(TICKS_UNTIL_BIRTH, nBTTagCompound.getInteger("ticksUntilBirth"));
         if (this.syncedData.get(HORNY_LEVEL) != 0) {
             this.syncedData.set(CURRENT_MODEL, 0);
         }

        this.noClip = false;
        this.setNoGravity(false);
    }

    @Override
    protected ResourceLocation getLootTable() {
        return ModLootTables.SLIME;
    }

    @Override
    public void resetAiTasks() {
        this.syncedData.set(HORNY_LEVEL, 0);
        this.syncedData.set(CURRENT_MODEL, 1);
    }

    @Override
    public void updateAITasks() {
        super.updateAITasks();
        this.tryStartSex();
        this.updatePregnancy();
        if (this.isPotionActive(HornyPotion.HORNY_POTION) && this.animationState == a.IDLE && this.syncedData.get(TICKS_UNTIL_BIRTH) == -1) {
            this.syncedData.set(HORNY_LEVEL, 2);
            if ((Integer)this.syncedData.get(CURRENT_MODEL) == 1) {
                this.setCurrentAction(SexAction.UNDRESS);
            }

            this.removePotionEffect(HornyPotion.HORNY_POTION);
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.getCurrentAction() == SexAction.NULL) {
            this.updateJumpCycle();
        }

        if (this.syncedData.get(HORNY_LEVEL) >= 2 && this.ticksExisted % 10 == 0) {
            SlimeGirlEntity.spawnParticles(EnumParticleTypes.HEART, this);
        }

        if (this.world.isRemote) {
            this.spawnPregnancyParticles();
            this.updateSexPartnerPosition();
        }

    }

    @SideOnly(value=Side.CLIENT)
    void updateSexPartnerPosition() {
         if (this.getPartnerUuid() == null) {
             return;
         }

        EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
         if (!this.getPartnerUuid().equals(entityPlayerSP.getPersistentID())) {
             return;
         }

        Vec3d vec3d = this.getPositionVector();
        Vec3d vec3d2 = VectorUtil.rotateYaw(new Vec3d(0.0, 0.0, 0.65f), this.getSyncedYaw().floatValue());
        vec3d = vec3d.add(vec3d2);
        entityPlayerSP.setPosition(vec3d.x, vec3d.y, vec3d.z);
        entityPlayerSP.setVelocity(0.0, 0.0, 0.0);
    }

    void spawnPregnancyParticles() {
        int n = this.syncedData.get(TICKS_UNTIL_BIRTH);
         if (n == -1) {
             return;
         }

         SlimeGirlEntity.spawnParticles(EnumParticleTypes.SPELL_WITCH, this);
         if (n == 0) {
             this.playSoundAt(ModSounds.MISC_PLOB[0]);
         }

    }

    void updatePregnancy() {
        int n = this.syncedData.get(TICKS_UNTIL_BIRTH);
         if (n == -1) {
             return;
         }

         this.syncedData.set(TICKS_UNTIL_BIRTH, n - 1);
         if (--n >= 0) {
             return;
         }

        FriendlySlimeEntity friendlySlimeEntity = new FriendlySlimeEntity(this.world);
        friendlySlimeEntity.setPosition(this.posX, this.posY, this.posZ);
        this.world.spawnEntity(friendlySlimeEntity);
        this.syncedData.set(TICKS_UNTIL_BIRTH, -1);
    }

    void tryStartSex() {
        int n = this.syncedData.get(HORNY_LEVEL);
        if (n < 2) {
            return;
        }

        if (n >= 4 && this.onGround && this.getCurrentAction() == SexAction.NULL) {
            this.setTargetPosition(this.getPositionVector());
            this.setSyncedYaw(this.rotationYaw);
            this.syncedData.set(SHOULD_BE_AT_TARGET_POS, true);
            this.setNoGravity(true);
            this.noClip = true;
            this.setCurrentAction(SexAction.STARTDOGGY);
            return;
        }

        EntityPlayer entityPlayer = this.world.getClosestPlayerToEntity(this, 1.0);
        if (entityPlayer == null || !entityPlayer.onGround) {
            return;
        }

        if (SlimeGirlEntity.findGirlForPlayer(entityPlayer) != null) {
            return;
        }

        this.setTargetPosition(this.getPositionVector());
        this.setSyncedYaw(this.rotationYaw);
        this.syncedData.set(SHOULD_BE_AT_TARGET_POS, true);
        this.setNoGravity(true);
        this.noClip = true;
        entityPlayer.setNoGravity(true);
        entityPlayer.noClip = true;
        ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(false), (EntityPlayerMP)entityPlayer);
        this.setPartnerUuid(entityPlayer.getPersistentID());
        entityPlayer.rotationYaw = this.getSyncedYaw().floatValue();
        Vec3d vec3d = VectorUtil.rotateYaw(new Vec3d(0.0, 0.0, 0.65f), this.getSyncedYaw().floatValue());
        entityPlayer.setPosition(this.posX + vec3d.x, this.posY, this.posZ + vec3d.z);
        if (this.getCurrentAction() == SexAction.WAITDOGGY) {
            this.setCurrentAction(SexAction.DOGGYSTART);
        } else {
            this.setCurrentAction(SexAction.SUCKBLOWJOB);
        }
    }

    void updateJumpCycle() {
        if (this.world.isRemote) {
            if ((double)this.jumpCycleTicks == 90.0) {
                this.animationState = a.JUMP_START;
            }

            if (!this.wasOnGround && this.onGround) {
                this.animationState = a.JUMP_END;
                this.jumpCycleTicks = 0;
            }

            float f = this.syncedData.get(JUMP_YAW).floatValue();
            this.rotationYaw = f;
            this.rotationYawHead = f;
            this.renderYawOffset = f;
        } else {
            if ((double)this.jumpCycleTicks == 85.0) {
                this.syncedData.set(JUMP_YAW, Float.valueOf(this.calculateJumpYaw()));
            }

            if ((double)this.jumpCycleTicks == 100.0) {
                this.performJump();
            }

            if (!this.wasOnGround && this.onGround) {
                // Just landed: 10% chance of becoming aroused (unless pregnant).
                this.pendingArousal = this.syncedData.get(TICKS_UNTIL_BIRTH) == -1 && this.getRNG().nextFloat() < 0.1f;
            }
        }

        if (this.pendingArousal && this.jumpCycleTicks == 50) {
            int n = this.syncedData.get(HORNY_LEVEL);
            int i = n + 1;
            this.syncedData.set(HORNY_LEVEL, i);
            if (i == 1) {
                this.setCurrentAction(SexAction.UNDRESS);
            }
        }

        if (this.onGround) {
            ++this.jumpCycleTicks;
        }

        this.wasOnGround = this.onGround;
    }

    void performJump() {
        float f;
        this.motionX = 0.0;
        this.motionY = 0.0;
        this.motionZ = 0.0;
        this.jump();
        this.rotationYaw = f = this.syncedData.get(JUMP_YAW).floatValue();
        this.prevRotationYaw = f;
        Vec3d vec3d = new Vec3d(0.0, 0.0, 0.7f);
        vec3d = VectorUtil.rotateYaw(vec3d, f);
        this.motionX = vec3d.x;
        this.motionZ = vec3d.z;
        this.jumpCycleTicks = 0;
    }

    float calculateJumpYaw() {
        int n = this.syncedData.get(HORNY_LEVEL);
         if (this.syncedData.get(TICKS_UNTIL_BIRTH) != -1) {
             return this.randomYaw();
         }

         if (n < 2) {
             return this.randomYaw();
         }

        EntityPlayer entityPlayer = this.world.getClosestPlayerToEntity(this, 30.0);
         if (entityPlayer == null) {
             return this.randomYaw();
         }

         if (SlimeGirlEntity.findGirlForPlayer(entityPlayer) != null) {
             return this.randomYaw();
         }

        return (float)Math.atan2(this.posZ - entityPlayer.posZ, this.posX - entityPlayer.posX) * 57.29578f + 90.0f;
    }

    float randomYaw() {
        return ModConstants.RANDOM.nextFloat() * 360.0f;
    }

    @Override
    public void fall(float f, float f2) {
    }

    @Override
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        if (this.world instanceof DummyWorldClient) {
            return null;
        }
        switch (animationEvent.getController().getName()) {
            case "eyes": {
                if (this.getCurrentAction() != SexAction.NULL && this.getCurrentAction().autoBlink) {
                    this.playAnimation("animation.slime.fhappy", true, animationEvent);
                } else {
                    this.playAnimation("animation.slime.null", true, animationEvent);
                }
                break;
            }
            case "action": {
                if (this.getCurrentAction() == SexAction.NULL) {
                    this.playAnimation(this.animationState.animationName, true, animationEvent);
                    break;
                }
                switch (this.getCurrentAction()) {
                    case UNDRESS: {
                        this.playAnimation("animation.slime.undress", false, animationEvent);
                        break;
                    }
                    case DRESS: {
                        this.playAnimation("animation.slime.dress", false, animationEvent);
                        break;
                    }
                    case STRIP: {
                        this.playAnimation("animation.slime.strip", false, animationEvent);
                        break;
                    }
                    case STARTBLOWJOB: {
                        this.playAnimation("animation.slime.blowjobintro", false, animationEvent);
                        break;
                    }
                    case SUCKBLOWJOB: {
                        this.playAnimation("animation.slime.blowjobsuck", true, animationEvent);
                        break;
                    }
                    case THRUSTBLOWJOB: {
                        this.playAnimation("animation.slime.blowjobthrust", true, animationEvent);
                        break;
                    }
                    case CUMBLOWJOB: {
                        this.playAnimation("animation.slime.blowjobcum", false, animationEvent);
                        break;
                    }
                    case STARTDOGGY: {
                        this.playAnimation("animation.slime.doggygoonbed", false, animationEvent);
                        break;
                    }
                    case WAITDOGGY: {
                        this.playAnimation("animation.slime.doggywait", true, animationEvent);
                        break;
                    }
                    case DOGGYSTART: {
                        this.playAnimation("animation.slime.doggystart", false, animationEvent);
                        break;
                    }
                    case DOGGYSLOW: {
                        this.playAnimation("animation.slime.doggyslow", true, animationEvent);
                        break;
                    }
                    case DOGGYFAST: {
                        this.playAnimation("animation.slime.doggyfast", true, animationEvent);
                        break;
                    }
                    case DOGGYCUM: {
                        this.playAnimation("animation.slime.doggycum", false, animationEvent);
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
        AnimationController.ISoundListener iSoundListener = soundEvent -> {
            String keyframe = soundEvent.sound;
            switch (keyframe) {
                case "undress": {
                    if (this.isClosestPlayerLocal()) {
                        this.sendDataParameterChange("currentModel", "0");
                        this.setCurrentAction(SexAction.NULL);
                    }
                    break;
                }
                case "dress": {
                    if (this.isClosestPlayerLocal()) {
                        this.syncedData.set(CURRENT_MODEL, 1);
                        this.setCurrentAction(null);
                        this.endInteraction();
                    }
                    break;
                }
                case "becomeNude": {
                    this.syncedData.set(CURRENT_MODEL, 0);
                    break;
                }
                case "sexUiOn": {
                    if (this.isLocalPlayerPartner() && !HornyMeterHudOverlay.isVisible) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "bjiMSG10": {
                    if (this.isLocalPlayerPartner()) {
                        this.orbitCamera(-0.4, -0.8, -0.2, 60.0f, -3.0f);
                    }
                    break;
                }
                case "bjiMSG11": {
                    this.playSoundAt(SoundEvents.ENTITY_SLIME_SQUISH, 0.5f);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "bjiMSG12": {
                    if (ModConstants.RANDOM.nextInt(5) == 0) {
                        this.playSoundAt(SoundEvents.ENTITY_SLIME_JUMP, 0.5f);
                    }
                    this.playSoundAt(SoundEvents.ENTITY_SLIME_SQUISH, 0.5f);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "bjtMSG1": {
                    this.playSoundAt(SoundEvents.BLOCK_SLIME_HIT);
                    this.playSoundAt(SoundEvents.ENTITY_SLIME_DEATH);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04);
                    }
                    break;
                }
                case "bjiDone": {
                    this.setCurrentAction(SexAction.SUCKBLOWJOB);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "bjtDone": {
                    this.setCurrentAction(SexAction.SUCKBLOWJOB);
                    break;
                }
                case "bjtReady":
                case "doggyfastReady": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.resetAnimationControllers();
                    }
                    break;
                }
                case "bjcMSG1": {
                    this.playSoundAt(SoundEvents.ENTITY_SLIME_JUMP);
                    break;
                }
                case "bjcMSG2": {
                    this.playSoundAt(SoundEvents.ENTITY_SLIME_JUMP);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.hide();
                    }
                    break;
                }
                case "doggyslowMSG2": {
                    this.playSoundAt(SoundEvents.BLOCK_SLIME_HIT);
                    break;
                }
                case "bjcBlackScreen": {
                    if (this.isLocalPlayerPartner()) {
                        ScreenWipeTransitionOverlay.start();
                    }
                    break;
                }
                case "bjcDone":
                case "doggyCumDone": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.reset();
                        this.endInteraction();
                        this.sendDataParameterChange("pregnant", String.valueOf(2400));
                    }
                    break;
                }
                case "doggyGoOnBedMSG1": {
                    this.playSoundAt(SoundEvents.ENTITY_SLIME_SQUISH);
                    this.cameraYaw = this.rotationYaw;
                    break;
                }
                case "doggyGoOnBedDone": {
                    this.setCurrentAction(SexAction.WAITDOGGY);
                    break;
                }
                case "doggystartMSG1": {
                    this.playSoundAt(ModSounds.MISC_TOUCH[0]);
                    break;
                }
                case "doggystartMSG2": {
                    this.playSoundAt(ModSounds.MISC_TOUCH[1]);
                    break;
                }
                case "doggystartMSG3": {
                    this.playSoundAt(SoundEvents.ENTITY_SLIME_SQUISH, 0.25f);
                    break;
                }
                case "doggystartMSG4": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_SMALLINSERTS), 1.5f);
                    break;
                }
                case "doggystartMSG5": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.33f);
                    this.playSoundAt(SoundEvents.BLOCK_SLIME_HIT);
                    break;
                }
                case "doggystartDone": {
                    this.setCurrentAction(SexAction.DOGGYSLOW);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "doggyslowMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.33f);
                    int n = ModConstants.RANDOM.nextInt(4);
                    if (n == 0) {
                        n = ModConstants.RANDOM.nextInt(2);
                        if (n == 0) {
                            this.playSoundAt(SoundEvents.ENTITY_SLIME_JUMP);
                        } else {
                            this.playSoundAt(SoundEvents.ENTITY_SLIME_SQUISH);
                        }
                    } else {
                        this.playSoundAt(SoundEvents.BLOCK_SLIME_HIT);
                    }
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "doggyfastMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.75f);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04);
                    }
                    this.squishSoundCounter++;
                    if (this.squishSoundCounter % 2 == 0) {
                        int n = ModConstants.RANDOM.nextInt(2);
                        if (n == 0) {
                            this.playSoundAt(SoundEvents.ENTITY_SLIME_JUMP);
                        } else {
                            this.playSoundAt(SoundEvents.ENTITY_SLIME_SQUISH);
                        }
                    } else {
                        this.playSoundAt(SoundEvents.BLOCK_SLIME_HIT);
                    }
                    break;
                }
                case "doggyfastDone": {
                    this.setCurrentAction(SexAction.DOGGYSLOW);
                    break;
                }
                case "doggycumMSG1": {
                    this.playSoundAt(ModSounds.MISC_CUMINFLATION[0], 4.0f);
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 2.0f);
                    this.playSoundAt(SoundEvents.ENTITY_SLIME_DEATH);
                    break;
                }
                case "jumpStart": {
                    this.playSoundAt(SoundEvents.ENTITY_SLIME_JUMP);
                    break;
                }
                case "jumpStartDone": {
                    this.animationState = a.JUMP_AIR;
                    break;
                }
                case "jumpEndSound": {
                    this.playSoundAt(SoundEvents.ENTITY_SLIME_SQUISH);
                    break;
                }
                case "jumpEndDone": {
                    this.animationState = a.IDLE;
                    break;
                }
            }
        };
        this.actionController.registerSoundListener(iSoundListener);
        animationData.addAnimationController(this.actionController);
        animationData.addAnimationController(this.eyesController);
    }

    static enum a {
        IDLE("animation.slime.idle"),
        JUMP_START("animation.slime.jumpstart"),
        JUMP_AIR("animation.slime.jumpair"),
        JUMP_END("animation.slime.jumpend");

        String animationName;

        public String getAnimationName() {
            return this.animationName;
        }

        private a(String string2) {
            this.animationName = string2;
        }
    }
}

