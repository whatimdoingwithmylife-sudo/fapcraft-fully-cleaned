/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.fml.common.network.simpleimpl.IMessage
 */
package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.ModConstants;
import com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay;
import com.trolmastercard.sexmod.client.gui.ScreenWipeTransitionOverlay;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.model.GirlHandModel;
import com.trolmastercard.sexmod.model.SlimeHandModel;
import com.trolmastercard.sexmod.network.SetPlayerForGirlPacket;
import com.trolmastercard.sexmod.network.SetPlayerMovementPacket;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;

public class PlayerSlimeEntity
extends PlayerGirlEntity {
    boolean flyAnimToggle = false;
    int squishSoundCounter = 0;

    protected PlayerSlimeEntity(World world) {
        super(world);
    }

    public PlayerSlimeEntity(World world, UUID uUID) {
        super(world, uUID);
    }

    @Override
    public float getNameplateOffset() {
        return 1.6f;
    }

    @Override
    public float getEyeHeight() {
        return 1.64f;
    }

    @Override
    public boolean canStartBedSex() {
        return false;
    }

    @Override
    public boolean isStripDisabled() {
        return false;
    }

    @Override
    public GirlHandModel getHandModel(int n) {
        return new SlimeHandModel();
    }

    @Override
    public String getHandTexturePath(int n) {
        return "textures/entity/slime/hand.png";
    }

    @Override
    public void startPromptedAction(String string, UUID uUID) {
         if ("action.names.blowjob".equals(string)) {
             this.syncActionAndModel(0, SexAction.SUCKBLOWJOB);
             this.setCurrentAction(SexAction.SUCKBLOWJOB);
             this.beginSexWithPlayer(uUID);
         }

    }

    @Override
    public boolean onPlayerInteract(EntityPlayer entityPlayer) {
        PlayerSlimeEntity.openActionMenu(entityPlayer, this, new String[]{"action.names.blowjob"}, false);
        return true;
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
    public void updateAITasks() {
         super.updateAITasks();
         if (this.getCurrentAction() != SexAction.WAITDOGGY) {
             return;
         }

        EntityPlayer entityPlayer = this.findNearestOtherPlayer();
         if (entityPlayer == null) {
             return;
         }

         if (entityPlayer.getPositionVector().distanceTo(this.getSoundPosition()) > 1.0) {
             return;
         }

        ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(false), (EntityPlayerMP)entityPlayer);
        this.setPartnerUuid(entityPlayer.getPersistentID());
        entityPlayer.rotationYaw = this.getSyncedYaw().floatValue();
        this.cameraYaw = this.getSyncedYaw().floatValue();
        entityPlayer.setPosition(this.getSoundPosition().x, this.getSoundPosition().y, this.getSoundPosition().z);
        entityPlayer.moveRelative(0.0f, 0.0f, 0.0f, 0.0f);
        this.orbitCamera(0.0, 0.0, 0.4, 0.0f, 60.0f);
        this.setCurrentAction(SexAction.DOGGYSTART);
        entityPlayer.setNoGravity(true);
        entityPlayer.noClip = true;
        EntityPlayer entityPlayer2 = this.world.getPlayerEntityByUUID(this.getOwnerUuid());
        // BUG (suspected): entityPlayer2 may be null (owner offline / uuid not set) -> NPE below.
        entityPlayer2.setNoGravity(true);
        entityPlayer.noClip = true;
        entityPlayer.capabilities.isFlying = true;
        entityPlayer2.capabilities.isFlying = true;
    }

    @Override
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        String controllerName = animationEvent.getController().getName();
        switch (controllerName) {
            case "eyes": {
                if (this.getCurrentAction() != SexAction.NULL && this.getCurrentAction().autoBlink) {
                    this.playAnimation("animation.slime.fhappy", true, animationEvent);
                } else {
                    this.playAnimation("animation.slime.null", true, animationEvent);
                }
                break;
            }
            case "movement": {
                if (this.getCurrentAction() != SexAction.NULL) {
                    this.playAnimation("animation.slime.null", true, animationEvent);
                } else if (this.playerRiding) {
                    this.playAnimation("animation.slime.sit", true, animationEvent);
                } else {
                    if (this.movementController.getCurrentAnimation() != null && this.movementController.getCurrentAnimation().animationName.contains("fly") && this.playerOnGround) {
                        this.flyAnimToggle = !this.flyAnimToggle;
                    }
                    if (!this.playerOnGround) {
                        this.playAnimation("animation.slime.fly" + (this.flyAnimToggle ? "2" : ""), true, animationEvent);
                    } else if (Math.abs(this.playerMovementDirection.x) + Math.abs(this.playerMovementDirection.y) > 0.0f) {
                        if (this.playerSprinting) {
                            this.playAnimation("animation.slime.run", true, animationEvent);
                        } else if (this.playerMovementDirection.y >= -0.1f) {
                            this.playAnimation("animation.slime.walk", true, animationEvent);
                        } else {
                            this.playAnimation("animation.slime.backwards_walk", true, animationEvent);
                        }
                    } else {
                        this.playAnimation("animation.slime.idle", true, animationEvent);
                    }
                }
                break;
            }
            case "action": {
                if (this.getCurrentAction() == SexAction.NULL) {
                    this.playAnimation("animation.slime.null", true, animationEvent);
                } else {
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
                        case ATTACK: {
                            this.playAnimation("animation.slime.attack" + this.attackTransformVariant, false, animationEvent);
                            break;
                        }
                        case BOW: {
                            this.playAnimation("animation.slime.bowcharge", false, animationEvent);
                            break;
                        }
                        case RIDE: {
                            this.playAnimation("animation.slime.ride", true, animationEvent);
                            break;
                        }
                        case SIT: {
                            this.playAnimation("animation.slime.sit", true, animationEvent);
                            break;
                        }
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

        AnimationController.ISoundListener iSoundListener = soundEvent -> {
            String sound = soundEvent.sound;
            switch (sound) {
                case "attackDone": {
                    if (++this.attackTransformVariant == 3) {
                        this.attackTransformVariant = 0;
                    }
                    break;
                }
                case "undress": {
                    if (this.isClosestPlayerLocal()) {
                        this.syncedData.set(CURRENT_MODEL, 0);
                        this.endInteraction();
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
                case "sexUiOn": {
                    if (this.isLocalPlayerPartner()) {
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
                case "doggyfastReady": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.resetAnimationControllers();
                    }
                    break;
                }
                case "bjtReady": {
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
                    }
                    break;
                }
                case "doggyGoOnBedMSG1": {
                    this.playSoundAt(SoundEvents.ENTITY_SLIME_SQUISH);
                    this.cameraYaw = this.rotationYaw;
                    break;
                }
                case "doggyGoOnBedDone": {
                    ModNetwork.network.sendToServer(new SetPlayerForGirlPacket(this.getGirlUuid(), Minecraft.getMinecraft().player.getPersistentID()));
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
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.reset();
                    }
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
                    int i = ModConstants.RANDOM.nextInt(4);
                    if (i == 0) {
                        i = ModConstants.RANDOM.nextInt(2);
                        if (i == 0) {
                            this.playSoundAt(SoundEvents.ENTITY_SLIME_JUMP);
                        } else {
                            this.playSoundAt(SoundEvents.ENTITY_SLIME_SQUISH);
                        }
                    } else {
                        this.playSoundAt(SoundEvents.BLOCK_SLIME_HIT);
                    }
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.00666);
                    }
                    break;
                }
                case "doggyfastMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.75f);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    ++this.squishSoundCounter;
                    if (this.squishSoundCounter % 2 == 0) {
                        int i = ModConstants.RANDOM.nextInt(2);
                        if (i == 0) {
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
            }
        };
        this.actionController.registerSoundListener(iSoundListener);
        animationData.addAnimationController(this.actionController);
        animationData.addAnimationController(this.eyesController);
        animationData.addAnimationController(this.movementController);
    }

}

