/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay;
import com.trolmastercard.sexmod.client.gui.ScreenWipeTransitionOverlay;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.model.AllieHandModel;
import com.trolmastercard.sexmod.model.GirlHandModel;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.network.StartGirlInteractionPacket;
import java.util.UUID;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;

public class PlayerAllieEntity
extends PlayerGirlEntity {
    static final double ANIMATION_SPEED_FACTOR = 4.0;
    static final double MAX_ANIMATION_SPEED = 4.0;
    public float hoverOffset = 0.0f;
    EntityPlayer ownerPlayer = null;
    boolean moanToggle = false;
    int cowgirlSlowAnimVariant = 1;
    int cowgirlFastAnimVariant = 1;

    protected PlayerAllieEntity(World world) {
        super(world);
    }

    public PlayerAllieEntity(World world, UUID uUID) {
        super(world, uUID);
    }

    @Override
    public float getNameplateOffset() {
        return 1.9f + this.hoverOffset;
    }

    @Override
    public float getEyeHeight() {
        return 1.63f;
    }

    @Override
    public boolean canStartBedSex() {
        return false;
    }

    @Override
    public GirlHandModel getHandModel(int n) {
        return new AllieHandModel();
    }

    @Override
    public String getHandTexturePath(int n) {
        return "textures/entity/allie/hand.png";
    }

    @Override
    public void startPromptedAction(String string, UUID uUID) {
         if ("action.names.deepthroat".equals(string)) {
             this.setCurrentAction(SexAction.DEEPTHROAT_START);
             this.syncActionAndModel(this.getCurrentModel(), SexAction.DEEPTHROAT_START);
             this.beginSexWithPlayer(uUID);
         }

         if ("Reverse cowgirl".equals(string)) {
             this.setCurrentAction(SexAction.REVERSE_COWGIRL_START);
             this.syncActionAndModel(0, SexAction.REVERSE_COWGIRL_START);
             this.beginSexWithPlayer(uUID);
         }

    }

    @Override
    public boolean onPlayerInteract(EntityPlayer entityPlayer) {
        PlayerAllieEntity.openActionMenu(entityPlayer, this, new String[]{"action.names.deepthroat", "Reverse cowgirl"}, false);
        return true;
    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        SexAction currentAction = this.getCurrentAction();
        if (currentAction == SexAction.DEEPTHROAT_CUM
            && (sexAction == SexAction.DEEPTHROAT_FAST || sexAction == SexAction.DEEPTHROAT_SLOW)) {
            return;
        }

        if (currentAction == SexAction.REVERSE_COWGIRL_CUM
            && (sexAction == SexAction.REVERSE_COWGIRL_SLOW
                || sexAction == SexAction.REVERSE_COWGIRL_FAST_START
                || sexAction == SexAction.REVERSE_COWGIRL_FAST_CONTINUES)) {
            return;
        }

        super.setCurrentAction(sexAction);
    }

    @Override
    public boolean shouldFlipCamera() {
         switch (this.getCurrentAction()) {
             case ALLIE_PREPARE_NORMAL: 
             case DEEPTHROAT_START: 
             case DEEPTHROAT_CUM: 
             case DEEPTHROAT_FAST: 
             case ALLIE_PREPARE_FIRST_TIME: 
             case DEEPTHROAT_SLOW: {
                 return true;
             }
             default: {
                 return false;
             }
         }

    }

    @Override
    public void updateAITasks() {
        super.updateAITasks();
        if (this.getOwnerUuid() == null) {
            return;
        }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(this.getOwnerUuid());
        if (entityPlayer != null && this.ownerPlayer == null) {
            this.setOwnerFlyingAllowed(true);
        }

        this.ownerPlayer = entityPlayer;
    }

    @Override
    public void onUpdate() {
         super.onUpdate();
         if (this.world.isRemote) {
             this.spawnTailParticles();
         }

    }

    @SideOnly(value=Side.CLIENT)
    void spawnTailParticles() {
         if (this.ticksExisted % 10 != 0) {
             return;
         }

        int n = this.getRNG().nextInt(8);
        Vec3d vec3d = this.getBonePosition("tail" + n).add(this.getPositionVector());
        this.world.spawnParticle(EnumParticleTypes.PORTAL, vec3d.x, vec3d.y, vec3d.z, this.getRNG().nextGaussian() * (double)0.01f, this.getRNG().nextGaussian() * (double)0.01f, this.getRNG().nextGaussian() * (double)0.01f, new int[0]);
    }

    @Override
    public void onSpawned() {
        this.setOwnerFlyingAllowed(true);
    }

    @Override
    public void onRemoved() {
        this.setOwnerFlyingAllowed(false);
    }

    @Override
    protected SexAction getAlternateAction(SexAction sexAction) {
         if (sexAction == SexAction.DEEPTHROAT_SLOW) {
             return SexAction.DEEPTHROAT_FAST;
         }

         if (sexAction == SexAction.REVERSE_COWGIRL_SLOW) {
             return SexAction.REVERSE_COWGIRL_FAST_START;
         }

        return null;
    }

    @Override
    protected SexAction getOrgasmAction(SexAction sexAction) {
        if (sexAction == SexAction.DEEPTHROAT_FAST || sexAction == SexAction.DEEPTHROAT_SLOW) {
            return SexAction.DEEPTHROAT_CUM;
        }

        if (sexAction == SexAction.REVERSE_COWGIRL_SLOW
            || sexAction == SexAction.REVERSE_COWGIRL_FAST_START
            || sexAction == SexAction.REVERSE_COWGIRL_FAST_CONTINUES) {
            return SexAction.REVERSE_COWGIRL_CUM;
        }

        return null;
    }

    @Override
    public void registerControllers(AnimationData animationData) {
         if (this.actionController == null) {
             this.createAnimationControllers();
         }

        AnimationController.ISoundListener iSoundListener = soundEvent -> {
            String sound = soundEvent.sound;
            switch (sound) {
                case "attackDone": {
                    if (++this.attackTransformVariant == 3) {
                        this.attackTransformVariant = 0;
                    }
                    break;
                }
                case "deepthroat_prepareMSG1": {
                    this.displayChatLocally(I18n.format("allie.dialogue.hihi"));
                    this.playSoundAt(ModSounds.MISC_PLOB[0]);
                    break;
                }
                case "deepthroat_prepareMSG2": {
                    this.displayChatLocally(I18n.format("allie.dialogue.boys"));
                    this.playSoundAt(ModSounds.MISC_PLOB[0]);
                    break;
                }
                case "blackscreen": {
                    if (this.isLocalPlayerPartner()) {
                        ScreenWipeTransitionOverlay.start();
                    }
                    break;
                }
                case "deepthroat_prepareDone": {
                    this.setCurrentAction(SexAction.DEEPTHROAT_START);
                    if (this.isLocalPlayerPartner()) {
                        ModNetwork.network.sendToServer(new StartGirlInteractionPacket(this.getGirlUuid(), this.getPartnerUuid(), false, true));
                        this.cameraYaw = this.rotationYaw + 180.0f;
                        this.orbitCamera(0.0, 0.0, 1.35f, 0.0f, 30.0f);
                        HornyMeterHudOverlay.reset();
                    }
                    break;
                }
                case "deepthroat_fastMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ALLIE_BJMOAN));
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                        HornyMeterHudOverlay.addProgress(0.04f);
                    }
                    break;
                }
                case "deepthroat_fastDone": {
                    if (this.isLocalPlayerPartner() && !AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.DEEPTHROAT_SLOW);
                    }
                    break;
                }
                case "deepthroat_startDone": {
                    this.setCurrentAction(SexAction.DEEPTHROAT_SLOW);
                    break;
                }
                case "deepthroat_slowMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ALLIE_LIPSOUND));
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                        HornyMeterHudOverlay.addProgress(0.02f);
                    }
                    break;
                }
                case "deepthroat_cumMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ALLIE_LIPSOUND));
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_CUMINFLATION), 1.5f);
                    break;
                }
                case "cowgirl_cumDone":
                case "deepthroat_cumDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.endInteraction();
                    }
                    break;
                }
                case "deepthroat_normal_prepareMSG1": {
                    this.displayChatLocally(I18n.format("allie.dialogue.alright"));
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_PLOB));
                    break;
                }
                case "giggle": {
                    this.playRandomSound(ModSounds.GIRLS_ALLIE_GIGGLE);
                    break;
                }
                case "pounding": {
                    this.playRandomSound(ModSounds.MISC_POUNDING);
                    break;
                }
                case "moan": {
                    this.playRandomSound(ModSounds.GIRLS_ALLIE_MOAN);
                    break;
                }
                case "mmm": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ALLIE_MMM));
                    break;
                }
                case "slide": {
                    this.playRandomSoundAt(ModSounds.MISC_SLIDE, new int[]{0, 1, 4, 6});
                    break;
                }
                case "slowMoan": {
                    if (this.getRNG().nextBoolean()) {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ALLIE_AHH));
                    }
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02f);
                    }
                    break;
                }
                case "cowgirlSlowDone": {
                    int i = this.cowgirlSlowAnimVariant;
                    do {
                        this.cowgirlSlowAnimVariant = this.getRNG().nextInt(3) + 1;
                    } while (this.cowgirlSlowAnimVariant == i);
                    break;
                }
                case "fastMoan": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04f);
                    }
                    if (this.moanToggle) {
                        this.moanToggle = false;
                    } else {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ALLIE_MOAN));
                        this.moanToggle = true;
                    }
                    break;
                }
                case "fastSwitch": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        SexAction sexAction = this.getCurrentAction();
                        if (sexAction == SexAction.REVERSE_COWGIRL_FAST_START) {
                            this.setCurrentAction(SexAction.REVERSE_COWGIRL_FAST_CONTINUES);
                        } else {
                            this.resetAnimationControllers();
                            int i = this.cowgirlFastAnimVariant;
                            do {
                                this.cowgirlFastAnimVariant = this.getRNG().nextInt(3) + 1;
                            } while (this.cowgirlFastAnimVariant == i);
                        }
                    }
                    break;
                }
                case "openSexUi": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "cum": {
                    this.playRandomSoundAt(ModSounds.MISC_INSERTS, 6.0f);
                    break;
                }
                case "aftermoan": {
                    this.playRandomSound(ModSounds.GIRLS_ALLIE_AFTERSESSIONMOAN);
                    break;
                }
            }
        };
        this.actionController.registerSoundListener(iSoundListener);
        animationData.addAnimationController(this.actionController);
        animationData.addAnimationController(this.movementController);
    }

    @Override
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        if (this.world instanceof DummyWorldClient) {
            return PlayState.STOP;
        }
        String controllerName = animationEvent.getController().getName();
        switch (controllerName) {
            case "eyes": {
                if (this.getCurrentAction() == SexAction.NULL && this.getCurrentAction().autoBlink) {
                    this.playAnimation("animation.bia.blink", true, animationEvent);
                } else {
                    this.playAnimation("animation.allie.null", true, animationEvent);
                }
                break;
            }
            case "movement": {
                double speed = ANIMATION_SPEED_FACTOR * (Math.abs(this.posX - this.lastTickPosX) + Math.abs(this.posY - this.lastTickPosY) + Math.abs(this.posZ - this.lastTickPosZ));
                speed = Math.min(1.0 + speed, MAX_ANIMATION_SPEED);
                this.movementController.setAnimationSpeed(speed);
                this.playAnimation("animation.allie.tail", true, animationEvent);
                break;
            }
            case "action": {
                switch (this.getCurrentAction()) {
                    case ALLIE_PREPARE_NORMAL: {
                        this.playAnimation("animation.allie.deepthroat_normal_prepare", false, animationEvent);
                        break;
                    }
                    case DEEPTHROAT_START: {
                        this.playAnimation("animation.allie.deepthroat_start", false, animationEvent);
                        break;
                    }
                    case DEEPTHROAT_CUM: {
                        this.playAnimation("animation.allie.deepthroat_cum", false, animationEvent);
                        break;
                    }
                    case DEEPTHROAT_FAST: {
                        this.playAnimation("animation.allie.deepthroat_fast", true, animationEvent);
                        break;
                    }
                    case ALLIE_PREPARE_FIRST_TIME: {
                        this.playAnimation("animation.allie.deepthroat_prepare", false, animationEvent);
                        break;
                    }
                    case DEEPTHROAT_SLOW: {
                        this.playAnimation("animation.allie.deepthroat_slow", true, animationEvent);
                        break;
                    }
                    case NULL: {
                        this.playAnimation("animation.allie.null", true, animationEvent);
                        break;
                    }
                    case SUMMON: {
                        this.playAnimation("animation.allie.summon", false, animationEvent);
                        break;
                    }
                    case SUMMON_NORMAL: {
                        this.playAnimation("animation.allie.summon_normal", false, animationEvent);
                        break;
                    }
                    case SUMMON_NORMAL_WAIT: {
                        this.playAnimation("animation.allie.summon_normal_wait", true, animationEvent);
                        break;
                    }
                    case SUMMON_WAIT: {
                        this.playAnimation("animation.allie.summon_wait", true, animationEvent);
                        break;
                    }
                    case RICH_FIRST_TIME: {
                        this.playAnimation("animation.allie.rich", false, animationEvent);
                        break;
                    }
                    case RICH_NORMAL: {
                        this.playAnimation("animation.allie.rich_normal", false, animationEvent);
                        break;
                    }
                    case SUMMON_SAND: {
                        this.playAnimation("animation.allie.summon_sand", false, animationEvent);
                        break;
                    }
                    case ATTACK: {
                        this.playAnimation("animation.allie.attack" + this.attackTransformVariant, false, animationEvent);
                        break;
                    }
                    case BOW: {
                        this.playAnimation("animation.allie.bowcharge", false, animationEvent);
                        break;
                    }
                    case REVERSE_COWGIRL_START: {
                        this.playAnimation("animation.allie.reverse_cowgirl_start", true, animationEvent);
                        break;
                    }
                    case REVERSE_COWGIRL_SLOW: {
                        this.playAnimation("animation.allie.reverse_cowgirl_slow" + this.cowgirlSlowAnimVariant, true, animationEvent);
                        break;
                    }
                    case REVERSE_COWGIRL_FAST_CONTINUES: {
                        this.playAnimation("animation.allie.reverse_cowgirl_fastc" + this.cowgirlFastAnimVariant, true, animationEvent);
                        break;
                    }
                    case REVERSE_COWGIRL_FAST_START: {
                        this.playAnimation("animation.allie.reverse_cowgirl_fasts", true, animationEvent);
                        break;
                    }
                    case REVERSE_COWGIRL_CUM: {
                        this.playAnimation("animation.allie.reverse_cowgirl_cum", true, animationEvent);
                        break;
                    }
                }
                break;
            }
        }
        return PlayState.CONTINUE;
    }

}

