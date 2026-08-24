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
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.model.BiaHandModel;
import com.trolmastercard.sexmod.model.GirlHandModel;
import com.trolmastercard.sexmod.network.SendCompanionHomePacket;
import com.trolmastercard.sexmod.util.VectorUtil;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;

public class PlayerBiaEntity
extends PlayerGirlEntity {
    int sexStartDelayTicks = -1;
    boolean flyAnimToggle = false;
    int proneDoggyVariant = 1;

    public PlayerBiaEntity(World world) {
        super(world);
    }

    public PlayerBiaEntity(World world, UUID uUID) {
        super(world, uUID);
    }

    @Override
    public float getNameplateOffset() {
        return 1.5f;
    }

    @Override
    public float getEyeHeight() {
        return 1.5f;
    }

    @Override
    public void onBedSexStart() {
    }

    @Override
    public boolean tryStartActionWithoutPrompt(String string) {
         if ("anal".equals(string)) {
             this.setCurrentAction(SexAction.ANAL_PREPARE);
             this.setCurrentModel(0);
             return true;
         }

         if ("doggy".equals(string)) {
             this.setCurrentAction(SexAction.SITDOWN);
             this.setCurrentModel(0);
             return true;
         }

        return false;
    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public void onBedRightClickClient() {
        GirlEntity.openActionMenu(Minecraft.getMinecraft().player, this, new String[]{"anal", "doggy"}, false);
    }

    @Override
    public void startPromptedAction(String string, UUID uUID) {
         if ("action.names.headpat".equals(string)) {
             this.beginSexWithPlayer(uUID);
             this.setCurrentAction(SexAction.HEAD_PAT);
             this.syncActionAndModel(this.getCurrentModel(), SexAction.HEAD_PAT);
         }

    }

    @Override
    public GirlHandModel getHandModel(int n) {
        return new BiaHandModel();
    }

    @Override
    public String getHandTexturePath(int n) {
        return "textures/entity/bia/hand.png";
    }

    @Override
    public float getLeftArmAngle() {
        return 35.0f;
    }

    @Override
    public float getRightArmAngle() {
        return 140.0f;
    }

    @Override
    public boolean isStripDisabled() {
        return false;
    }

    @Override
    public boolean onPlayerInteract(EntityPlayer entityPlayer) {
        GirlEntity.openActionMenu(entityPlayer, this, new String[]{"action.names.headpat"}, false);
        return true;
    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        SexAction currentAction = this.getCurrentAction();
        if (currentAction == SexAction.ANAL_CUM
            && (sexAction == SexAction.ANAL_FAST || sexAction == SexAction.ANAL_SLOW)) {
            return;
        }

        if (currentAction == SexAction.PRONE_DOGGY_CUM
            && (sexAction == SexAction.PRONE_DOGGY_HARD || sexAction == SexAction.PRONE_DOGGY_SOFT)) {
            return;
        }

        super.setCurrentAction(sexAction);
    }

    @Override
    protected SexAction getAlternateAction(SexAction sexAction) {
         if (sexAction == SexAction.ANAL_SLOW) {
             return SexAction.ANAL_FAST;
         }

         if (sexAction == SexAction.PRONE_DOGGY_INTRO) {
             return SexAction.PRONE_DOGGY_INSERT;
         }

        return null;
    }

    @Override
    protected SexAction getOrgasmAction(SexAction sexAction) {
        if (sexAction == SexAction.ANAL_SLOW || sexAction == SexAction.ANAL_FAST) {
            return SexAction.ANAL_CUM;
        }

        if (sexAction == SexAction.PRONE_DOGGY_SOFT || sexAction == SexAction.PRONE_DOGGY_HARD) {
            return SexAction.PRONE_DOGGY_CUM;
        }

        return null;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        this.updateSexWait();
    }

    @Override
    protected void restoreLocalPlayer() {
        super.restoreLocalPlayer();
        this.sexStartDelayTicks = -1;
    }

    @SideOnly(value=Side.CLIENT)
    public boolean isLocalPlayer(EntityPlayer entityPlayer) {
        return Minecraft.getMinecraft().player.getPersistentID().equals(entityPlayer.getPersistentID());
    }

    void updateSexWait() {
        SexAction sexAction = this.getCurrentAction();
        if (sexAction != SexAction.ANAL_WAIT && sexAction != SexAction.SITDOWNIDLE) {
            return;
        }

        EntityPlayer entityPlayer = this.findNearestOtherPlayer();
        if (entityPlayer == null) {
            return;
        }

        if (entityPlayer.getDistance(this) > 1.0f) {
            return;
        }

        if (this.world.isRemote && !this.isLocalPlayer(entityPlayer)) {
            return;
        }

        if (this.sexStartDelayTicks == -1) {
            if (this.world.isRemote) {
                ScreenWipeTransitionOverlay.start();
                AnimationInputLock.setInputEnabled(false);
            } else {
                this.setPartnerUuid(entityPlayer.getPersistentID());
            }

            this.sexStartDelayTicks = GirlEntity.BLOCK_SEARCH_RADIUS;
            return;
        }

        if (--this.sexStartDelayTicks > 0) {
            return;
        }

        this.sexStartDelayTicks = -1;
        entityPlayer.noClip = true;
        entityPlayer.setNoGravity(true);
        if (sexAction == SexAction.ANAL_WAIT) {
            if (this.world.isRemote) {
                if (this.isLocalPlayerPartner()) {
                    HornyMeterHudOverlay.show();
                }

                return;
            }

            this.setCurrentAction(SexAction.ANAL_START);
            Vec3d vec3d = this.getTargetPosition().add(VectorUtil.rotateYaw(-0.3, -1.0, -0.5, this.getSyncedYaw().floatValue()));
            entityPlayer.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
            return;
        }

        float f = this.getSyncedYaw().floatValue();
        entityPlayer.rotationYaw = f;
        entityPlayer.rotationPitch = 60.0f;
        if (!this.world.isRemote) {
            this.setCurrentModel(0);
            this.setCurrentAction(SexAction.PRONE_DOGGY_INTRO);
            Vec3d vec3d = this.getTargetPosition();
            Vec3d vec3d2 = vec3d.add(VectorUtil.rotateYaw(0.0, 0.0, 1.0, f));
            this.setTargetPosition(vec3d2);
            EntityPlayer entityPlayer2 = this.getOwnerPlayer();
             if (entityPlayer2 != null) {
                 entityPlayer2.setPositionAndUpdate(vec3d2.x, vec3d2.y, vec3d2.z);
             }

            Vec3d vec3d3 = vec3d.add(VectorUtil.rotateYaw(0.0, 1.1875 - (double)entityPlayer.getEyeHeight(), 0.5, f));
            entityPlayer.setPositionAndUpdate(vec3d3.x, vec3d3.y, vec3d3.z);
            this.setShouldBeAtTargetPos(true);
        }
    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public void resetControllerTickOffset() {
         super.resetControllerTickOffset();
         if (this.getCurrentAction() != SexAction.PRONE_DOGGY_HARD) {
             return;
         }

        int n = this.proneDoggyVariant;
         do {
             this.proneDoggyVariant = this.getRNG().nextInt(3) + 1;
         } while (n == this.proneDoggyVariant);
         return;

    }

    @Override
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        String controllerName = animationEvent.getController().getName();
        switch (controllerName) {
            case "eyes": {
                if (this.getCurrentAction() == SexAction.NULL && this.getCurrentAction().autoBlink) {
                    this.playAnimation("animation.bia.fhappy", true, animationEvent);
                } else {
                    this.playAnimation("animation.bia.null", true, animationEvent);
                }
                break;
            }
            case "movement": {
                if (this.getCurrentAction() != SexAction.NULL) {
                    this.playAnimation("animation.bia.null", true, animationEvent);
                    break;
                }
                if (this.playerRiding) {
                    this.playAnimation("animation.bia.sit", true, animationEvent);
                    break;
                }
                if (this.movementController.getCurrentAnimation() != null && this.movementController.getCurrentAnimation().animationName.contains("fly") && this.playerOnGround) {
                    this.flyAnimToggle = !this.flyAnimToggle;
                }
                if (!this.playerOnGround) {
                    this.playAnimation("animation.bia.fly" + (this.flyAnimToggle ? "2" : ""), true, animationEvent);
                    break;
                }
                if (Math.abs(this.playerMovementDirection.x) + Math.abs(this.playerMovementDirection.y) > 0.0f) {
                    if (this.playerSprinting) {
                        this.movementController.setAnimationSpeed(1.2);
                        this.playAnimation("animation.bia.run", true, animationEvent);
                        break;
                    }
                    if (this.playerMovementDirection.y >= -0.1f) {
                        this.movementController.setAnimationSpeed(1.2);
                        this.playAnimation("animation.bia.fastwalk", true, animationEvent);
                    } else {
                        this.movementController.setAnimationSpeed(1.2);
                        this.playAnimation("animation.bia.backwards_walk", true, animationEvent);
                    }
                    break;
                }
                this.playAnimation("animation.bia.idle", true, animationEvent);
                break;
            }
            case "action": {
                switch (this.getCurrentAction()) {
                    case NULL: {
                        this.playAnimation("animation.bia.null", true, animationEvent);
                        break;
                    }
                    case STRIP: {
                        this.playAnimation("animation.bia.strip", false, animationEvent);
                        break;
                    }
                    case ATTACK: {
                        this.playAnimation("animation.bia.attack" + this.attackTransformVariant, false, animationEvent);
                        break;
                    }
                    case BOW: {
                        this.playAnimation("animation.bia.bowcharge", false, animationEvent);
                        break;
                    }
                    case RIDE: {
                        this.playAnimation("animation.bia.ride", true, animationEvent);
                        break;
                    }
                    case SIT: {
                        this.playAnimation("animation.bia.sit", true, animationEvent);
                        break;
                    }
                    case THROW_PEARL: {
                        this.playAnimation("animation.bia.throwpearl", false, animationEvent);
                        break;
                    }
                    case DOWNED: {
                        this.playAnimation("animation.bia.downed", true, animationEvent);
                        break;
                    }
                    case TALK_HORNY: {
                        this.playAnimation("animation.bia.talk_horny", false, animationEvent);
                        break;
                    }
                    case TALK_IDLE: {
                        this.playAnimation("animation.bia.talk_idle", true, animationEvent);
                        break;
                    }
                    case TALK_RESPONSE: {
                        this.playAnimation("animation.bia.talk_response", true, animationEvent);
                        break;
                    }
                    case ANAL_PREPARE: {
                        this.playAnimation("animation.bia.anal_prepare", false, animationEvent);
                        break;
                    }
                    case ANAL_WAIT: {
                        this.playAnimation("animation.bia.anal_wait", true, animationEvent);
                        break;
                    }
                    case ANAL_START: {
                        this.playAnimation("animation.bia.anal_start", true, animationEvent);
                        break;
                    }
                    case ANAL_SLOW: {
                        this.playAnimation("animation.bia.anal_slow", true, animationEvent);
                        break;
                    }
                    case ANAL_FAST: {
                        this.playAnimation("animation.bia.anal_fast", true, animationEvent);
                        break;
                    }
                    case ANAL_CUM: {
                        this.playAnimation("animation.bia.anal_cum", false, animationEvent);
                        break;
                    }
                    case HEAD_PAT: {
                        this.playAnimation("animation.bia.headpat", false, animationEvent);
                        break;
                    }
                    case SITDOWN: {
                        this.playAnimation("animation.bia.sitdown", false, animationEvent);
                        break;
                    }
                    case SITDOWNIDLE: {
                        this.playAnimation("animation.bia.sitdownidle", true, animationEvent);
                        break;
                    }
                    case PRONE_DOGGY_INTRO: {
                        this.playAnimation("animation.bia.prone_doggy_intro", true, animationEvent);
                        break;
                    }
                    case PRONE_DOGGY_INSERT: {
                        this.playAnimation("animation.bia.prone_doggy_insert", true, animationEvent);
                        break;
                    }
                    case PRONE_DOGGY_SOFT: {
                        this.playAnimation("animation.bia.prone_doggy_soft", true, animationEvent);
                        break;
                    }
                    case PRONE_DOGGY_HARD: {
                        this.playAnimation("animation.bia.prone_doggy_hard" + this.proneDoggyVariant, true, animationEvent);
                        break;
                    }
                    case PRONE_DOGGY_CUM: {
                        this.playAnimation("animation.bia.prone_doggy_cum", true, animationEvent);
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
            String sound = soundEvent.sound;
            switch (sound) {
                case "attackDone": {
                    if (++this.attackTransformVariant == 3) {
                        this.attackTransformVariant = 0;
                    }
                    break;
                }
                case "stripMSG1": {
                    this.sayChatMessage("Hihi~");
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_BIA_GIGGLE));
                    break;
                }
                case "sexUiOn": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "pearl": {
                    ModNetwork.network.sendToServer(new SendCompanionHomePacket(this.getGirlUuid()));
                    break;
                }
                case "talk_hornyMSG1": {
                    this.displayChatLocally("Heyaaa~");
                    this.playSoundAt(ModSounds.GIRLS_BIA_HEY[3]);
                    break;
                }
                case "talk_hornyMSG2": {
                    this.displayChatLocally("I am Hornyyyyy~");
                    this.playSoundAt(ModSounds.GIRLS_BIA_GIGGLE[2]);
                    break;
                }
                case "talk_hornyMSG3": {
                    this.displayChatLocally("So...");
                    this.playSoundAt(ModSounds.GIRLS_BIA_BREATH[0]);
                    break;
                }
                case "talk_hornyMSG4": {
                    this.displayChatLocally("Are we gonna have some fun nyaa?");
                    this.playSoundAt(ModSounds.GIRLS_BIA_HUH[0]);
                    break;
                }
                case "talk_responseMSG1": {
                    this.displayChatLocally("Huh?!...");
                    this.playSoundAt(ModSounds.GIRLS_BIA_HUH[2]);
                    break;
                }
                case "talk_responseMSG2": {
                    this.displayChatLocally("I... uhm...");
                    this.playSoundAt(ModSounds.GIRLS_BIA_BREATH[1]);
                    break;
                }
                case "talk_responseMSG3": {
                    this.displayChatLocally("yes~");
                    this.playSoundAt(ModSounds.GIRLS_BIA_GIGGLE[0]);
                    break;
                }
                case "talk_responseDone": {
                    this.resetGirl();
                    if ((Integer)this.syncedData.get(CURRENT_MODEL) != 0) {
                        this.setCurrentAction(SexAction.STRIP);
                    } else {
                        this.handleQueuedAction();
                    }
                    break;
                }
                case "anal_prepareMSG1": {
                    this.playSoundAt(ModSounds.MISC_PLOB[0]);
                    break;
                }
                case "anal_prepareMSG2": {
                    this.playSoundAt(ModSounds.MISC_BEDRUSTLE[0]);
                    break;
                }
                case "anal_prepareDone": {
                    this.setCurrentAction(SexAction.ANAL_WAIT);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.reset();
                    }
                    break;
                }
                case "anal_startMSG1": {
                    this.playSoundAt(ModSounds.GIRLS_BIA_MMM[3]);
                    this.playSoundAt(ModSounds.MISC_POUNDING[34]);
                    break;
                }
                case "anal_fastMSG1": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.5f);
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_BIA_AHH));
                    break;
                }
                case "anal_slowMSG1":
                case "anal_startMSG2": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.5f);
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_BIA_AHH));
                    break;
                }
                case "anal_fastDone": {
                    if (this.isLocalPlayerPartner() && !AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.ANAL_SLOW);
                        if (this.isLocalPlayerPartner()) {
                            HornyMeterHudOverlay.show();
                        }
                    }
                    break;
                }
                case "anal_startDone": {
                    this.setCurrentAction(SexAction.ANAL_SLOW);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "anal_cumMSG2": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_BIA_AHH));
                    break;
                }
                case "anal_cumBlackScreen": {
                    if (this.isLocalPlayerPartner()) {
                        ScreenWipeTransitionOverlay.start();
                    }
                    break;
                }
                case "doggy_cumDone":
                case "anal_cumDone": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.reset();
                    }
                    this.endInteraction();
                    break;
                }
                case "headpatMSG1": {
                    this.displayChatLocally("Ooh headpats!");
                    this.playSoundAt(ModSounds.GIRLS_BIA_BREATH[0]);
                    break;
                }
                case "headpatMSG2": {
                    this.displayChatLocally("Hmmm.... :D");
                    this.playSoundAt(ModSounds.GIRLS_BIA_MMM[0]);
                    break;
                }
                case "headpatMSG3": {
                    this.displayChatLocally("huh...?");
                    this.playSoundAt(ModSounds.GIRLS_BIA_HUH[0]);
                    break;
                }
                case "headpatMSG4": {
                    this.displayChatLocally("Tanku hehe");
                    this.playSoundAt(ModSounds.GIRLS_BIA_GIGGLE[1]);
                    break;
                }
                case "headpatDone": {
                    if (this.isClosestPlayerLocal()) {
                        this.endInteraction();
                    }
                    break;
                }
                case "sitdownMSG1": {
                    this.displayChatLocally("come here big boy~");
                    this.playRandomSound(ModSounds.GIRLS_BIA_BREATH);
                    break;
                }
                case "sitdownDone": {
                    this.setCurrentAction(SexAction.SITDOWNIDLE);
                    break;
                }
                case "slide": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_SLIDE));
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.005);
                    }
                    break;
                }
                case "pound": {
                    this.playRandomSound(ModSounds.MISC_POUNDING);
                    break;
                }
                case "doggyMoan": {
                    this.playRandomSound(this.getRNG().nextBoolean() ? ModSounds.GIRLS_BIA_AHH : ModSounds.GIRLS_BIA_MMM);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04);
                    }
                    break;
                }
                case "doggySwitch": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.PRONE_DOGGY_HARD);
                    }
                    break;
                }
                case "doggyReset": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.resetAnimationControllers();
                    }
                    break;
                }
                case "cum": {
                    this.playRandomSoundAt(ModSounds.MISC_INSERTS, 6.0f);
                    break;
                }
                case "orgasm1": {
                    this.playSoundAt(ModSounds.GIRLS_BIA_MMM[6]);
                    break;
                }
                case "orgasm2": {
                    this.playSoundAt(ModSounds.GIRLS_BIA_MMM[7]);
                    break;
                }
                case "openSexUI": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
            }
        };
        this.actionController.registerSoundListener(iSoundListener);
        animationData.addAnimationController(this.movementController);
        animationData.addAnimationController(this.eyesController);
        animationData.addAnimationController(this.actionController);
    }

}

