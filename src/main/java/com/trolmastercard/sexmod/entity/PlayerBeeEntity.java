/*
 * Decompiled with CFR 0.152.
 */
package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay;
import com.trolmastercard.sexmod.client.gui.ScreenWipeTransitionOverlay;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.model.BeeHandModel;
import com.trolmastercard.sexmod.model.GirlHandModel;
import com.trolmastercard.sexmod.network.SendCompanionHomePacket;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;

public class PlayerBeeEntity
extends PlayerGirlEntity {
    protected PlayerBeeEntity(World world) {
        super(world);
    }

    public PlayerBeeEntity(World world, UUID uUID) {
        super(world, uUID);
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
    public float getNameplateOffset() {
        return 1.4f;
    }

    @Override
    public float getEyeHeight() {
        return 1.3f;
    }

    @Override
    public GirlHandModel getHandModel(int n) {
        return new BeeHandModel();
    }

    @Override
    public String getHandTexturePath(int n) {
        return "textures/entity/bee/hand.png";
    }

    @Override
    public void startPromptedAction(String string, UUID uUID) {
        this.syncActionAndModel(0, SexAction.CITIZEN_START);
        this.setCurrentModel(0);
        this.setCurrentAction(SexAction.CITIZEN_START);
        this.beginSexWithPlayer(uUID);
        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             return;
         }

        Vec3d vec3d = this.getPositionInFrontOfPartner(-0.2);
        entityPlayer.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
    }

    @Override
    public boolean onPlayerInteract(EntityPlayer entityPlayer) {
        PlayerBeeEntity.openActionMenu(entityPlayer, this, new String[]{"action.names.sex"}, false);
        return true;
    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        if (this.getCurrentAction() == SexAction.CITIZEN_CUM
            && (sexAction == SexAction.CITIZEN_FAST || sexAction == SexAction.COWGIRLSLOW)) {
            return;
        }

        super.setCurrentAction(sexAction);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
    }

    @Override
    public boolean canStartBedSex() {
        return false;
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
    public void resetAiTasks() {
        super.resetAiTasks();
        this.setCurrentModel(1);
    }

    @Override
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        String controllerName = animationEvent.getController().getName();
        switch (controllerName) {
            case "movement": {
                if (this.getCurrentAction() == SexAction.NULL) {
                    this.playAnimation("animation.bee.idle", true, animationEvent);
                } else {
                    this.playAnimation("animation.bee.null", true, animationEvent);
                }
                break;
            }
            case "action": {
                switch (this.getCurrentAction()) {
                    case NULL: {
                        this.playAnimation("animation.bee.null", false, animationEvent);
                        break;
                    }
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
                    case ATTACK: {
                        this.playAnimation("animation.bee.attack" + this.attackTransformVariant, false, animationEvent);
                        break;
                    }
                    case BOW: {
                        this.playAnimation("animation.bee.bowcharge", false, animationEvent);
                        break;
                    }
                    case RIDE: {
                        this.playAnimation("animation.bee.ride", true, animationEvent);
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

        AnimationController.ISoundListener iSoundListener = soundEvent -> {
            String sound = soundEvent.sound;
            switch (sound) {
                case "attackDone": {
                    if (++this.attackTransformVariant == 3) {
                        this.attackTransformVariant = 0;
                    }
                    break;
                }
                case "pearl": {
                    if (this.isClosestPlayerLocal() && this.getCurrentAction() == SexAction.THROW_PEARL) {
                        ModNetwork.network.sendToServer(new SendCompanionHomePacket(this.getGirlUuid()));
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
                        HornyMeterHudOverlay.addProgress(0.04f);
                    }
                    break;
                }
                case "sex_startMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING));
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02f);
                    }
                    break;
                }
                case "sex_fastReady": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.resetAnimationControllers();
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
            }
        };
        this.actionController.registerSoundListener(iSoundListener);
        animationData.addAnimationController(this.actionController);
        animationData.addAnimationController(this.movementController);
    }

}

