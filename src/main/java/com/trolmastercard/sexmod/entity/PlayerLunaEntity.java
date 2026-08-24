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
import com.trolmastercard.sexmod.model.GirlHandModel;
import com.trolmastercard.sexmod.model.LunaHandModel;
import com.trolmastercard.sexmod.network.SendCompanionHomePacket;
import com.trolmastercard.sexmod.util.VectorUtil;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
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

public class PlayerLunaEntity
extends PlayerGirlEntity {
    int catSitTimer = 0;
    boolean flyVariant2 = false;
    boolean touchBoobsVariant1 = false;
    boolean idleVariant2 = false;

    protected PlayerLunaEntity(World world) {
        super(world);
    }

    public PlayerLunaEntity(World world, UUID uUID) {
        super(world, uUID);
    }

    @Override
    public float getNameplateOffset() {
        return 1.6f;
    }

    @Override
    public float getEyeHeight() {
        return 1.34f;
    }

    @Override
    public GirlHandModel getHandModel(int n) {
        return new LunaHandModel();
    }

    @Override
    public String getHandTexturePath(int n) {
        return "textures/entity/cat/hand.png";
    }

    @Override
    public void startPromptedAction(String string, UUID uUID) {
         if ("action.names.touchboobs".equals(string)) {
             this.syncActionAndModel(0, SexAction.TOUCH_BOOBS_INTRO);
             this.setCurrentAction(SexAction.TOUCH_BOOBS_INTRO);
             this.syncedData.set(CURRENT_MODEL, 0);
             this.beginSexWithPlayer(uUID);
         }

         if ("action.names.headpat".equals(string)) {
             this.setCurrentAction(SexAction.HEAD_PAT);
             this.beginSexWithPlayer(uUID);
         }

    }

    @Override
    public void onBedSexStart() {
        this.setCurrentAction(SexAction.WAIT_CAT);
    }

    @Override
    public boolean canStartBedSex() {
        return true;
    }

    @Override
    public boolean onPlayerInteract(EntityPlayer entityPlayer) {
        PlayerLunaEntity.openActionMenu(entityPlayer, this, new String[]{"action.names.touchboobs", "action.names.headpat"}, false);
        return true;
    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        SexAction currentAction = this.getCurrentAction();
        if (currentAction == SexAction.COWGIRL_SITTING_CUM
            && (sexAction == SexAction.COWGIRL_SITTING_SLOW || sexAction == SexAction.COWGIRL_SITTING_FAST)) {
            return;
        }

        if (currentAction == SexAction.TOUCH_BOOBS_CUM
            && (sexAction == SexAction.TOUCH_BOOBS_FAST || sexAction == SexAction.TOUCH_BOOBS_SLOW)) {
            return;
        }

        super.setCurrentAction(sexAction);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (SexAction.WAIT_CAT.equals((Object)this.getCurrentAction())) {
            this.updateWaitCat();
        } else {
            this.catSitTimer = 0;
        }
    }

    void updateWaitCat() {
        EntityPlayer entityPlayer = this.findNearestOtherPlayer();
        if (entityPlayer == null) {
            return;
        }

        if (entityPlayer.getDistance(this.posX, this.getSoundPosition().y, this.posZ) > 1.25) {
            return;
        }

        if (this.world.isRemote) {
            this.updateWaitCatClient(entityPlayer, this.catSitTimer);
        } else if (this.catSitTimer == 25) {
            this.setPartnerUuid(entityPlayer.getPersistentID());
            entityPlayer.moveRelative(0.0f, 0.0f, 0.0f, 0.0f);
            entityPlayer.setPositionAndUpdate(this.getPositionVector().x, this.getSoundPosition().y, this.getPositionVector().z);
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
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        String controllerName = animationEvent.getController().getName();
        switch (controllerName) {
            case "eyes": {
                if (this.getCurrentAction() == SexAction.NULL && this.getCurrentAction().autoBlink) {
                    this.playAnimation("animation.cat.blink", true, animationEvent);
                } else {
                    this.playAnimation("animation.cat.null", true, animationEvent);
                }
                break;
            }
            case "movement": {
                if (this.getCurrentAction() != SexAction.NULL) {
                    this.playAnimation("animation.cat.null", true, animationEvent);
                    break;
                }
                if (this.playerRiding) {
                    this.playAnimation("animation.cat.sit", true, animationEvent);
                    break;
                }
                if (this.movementController.getCurrentAnimation() != null && this.movementController.getCurrentAnimation().animationName.contains("fly") && this.playerOnGround) {
                    this.flyVariant2 = !this.flyVariant2;
                }
                if (!this.playerOnGround) {
                    this.playAnimation("animation.cat.fly" + (this.flyVariant2 ? "2" : ""), true, animationEvent);
                    break;
                }
                if (Math.abs(this.playerMovementDirection.x) + Math.abs(this.playerMovementDirection.y) > 0.0f) {
                    if (this.playerSprinting) {
                        this.movementController.setAnimationSpeed(1.5);
                        this.playAnimation("animation.cat.run", true, animationEvent);
                        break;
                    }
                    if (this.playerMovementDirection.y >= -0.1f) {
                        this.movementController.setAnimationSpeed(2.0);
                        this.playAnimation("animation.cat.fastwalk", true, animationEvent);
                    } else {
                        this.movementController.setAnimationSpeed(2.0);
                        this.playAnimation("animation.cat.backwards_walk", true, animationEvent);
                    }
                    break;
                }
                this.playAnimation("animation.cat.idle", true, animationEvent);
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
                        this.playAnimation("animation.cat.sitting_cum", true, animationEvent);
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

        AnimationController.ISoundListener iSoundListener = soundEvent -> {
            String sound = soundEvent.sound;
            switch (sound) {
                case "attackDone": {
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
                case "paymentMSG1": {
                    this.displayPlayerMessageLocally(this.getPartnerUuid(), "Here, I know u like fish and yea.. these are for you");
                    this.playSoundAt(ModSounds.MISC_PLOB[0]);
                    break;
                }
                case "paymentMSG2": {
                    this.displayChatLocally("huh~?");
                    this.playRandomSound(ModSounds.GIRLS_LUNA_HUH);
                    break;
                }
                case "paymentMSG3": {
                    this.displayChatLocally("nyyyaaaa~ :D");
                    int[] nArray = new int[]{1, 7, 10, 11};
                    int n = nArray[this.getRNG().nextInt(nArray.length)];
                    this.playSoundAt(ModSounds.GIRLS_LUNA_CUTENYA[n]);
                    break;
                }
                case "paymentMSG4": {
                    this.displayChatLocally("tankuuuu owowowo");
                    this.playRandomSound(ModSounds.GIRLS_LUNA_OWO);
                    break;
                }
                case "paymentDone": {
                    if (this.isClosestPlayerLocal()) {
                        this.handleQueuedAction();
                    }
                    this.baseScale = 1.0f;
                    break;
                }
                case "breath":
                case "rod_breath": {
                    this.playRandomSound(ModSounds.GIRLS_LUNA_LIGHTBREATHING);
                    break;
                }
                case "happyOh": {
                    this.playRandomSound(ModSounds.GIRLS_LUNA_HAPPYOH);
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
                    this.playRandomSound(ModSounds.GIRLS_LUNA_HUH);
                    break;
                }
                case "hmph": {
                    this.playRandomSound(ModSounds.GIRLS_LUNA_HMPH);
                    break;
                }
                case "hehe":
                case "giggle": {
                    this.playRandomSound(ModSounds.GIRLS_LUNA_GIGGLE);
                    break;
                }
                case "singing": {
                    this.playRandomSound(ModSounds.GIRLS_LUNA_SINGING);
                    break;
                }
                case "touch_boobsMSG1": {
                    this.displayChatLocally("comon~ touch me hihi~");
                    this.playRandomSound(ModSounds.GIRLS_LUNA_GIGGLE);
                    break;
                }
                case "touch": {
                    this.playRandomSound(ModSounds.MISC_TOUCH);
                    break;
                }
                case "jump": {
                    this.playSoundAt(ModSounds.MISC_JUMP[0], 0.2f);
                    break;
                }
                case "horninya": {
                    this.playRandomSound(ModSounds.GIRLS_LUNA_HORNINYA);
                    break;
                }
                case "horninya2":
                case "touch_boobs_cumMSG3":
                case "sitting_cumMSG1": {
                    this.playSoundAt(ModSounds.GIRLS_LUNA_HORNINYA[1]);
                    this.playSoundAt(ModSounds.MISC_CUMINFLATION[0], 5.0f);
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
                        HornyMeterHudOverlay.addProgress(0.02f);
                    }
                    break;
                }
                case "addCumFast": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04f);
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
                    if (this.isLocalPlayerPartner()) {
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
                    this.playRandomSound(ModSounds.GIRLS_LUNA_GIGGLE);
                    this.displayChatLocally("come here - big guy hehe~");
                    break;
                }
                case "pounding": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING));
                    break;
                }
                case "sitting_introMSG1": {
                    this.playRandomSound(ModSounds.GIRLS_LUNA_GIGGLE);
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
                        } else {
                            this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_LUNA_MOAN));
                        }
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
                        Vec3d vec3d = new Vec3d(0.0, -0.075f, -0.7109375);
                        Vec3d vec3d2 = VectorUtil.rotateYaw(vec3d, this.getSyncedYaw().floatValue() + 180.0f);
                        Minecraft.getMinecraft().player.setPosition(this.getTargetPosition().x + vec3d2.x, this.getTargetPosition().y - 0.0 + vec3d2.y, this.getTargetPosition().z + vec3d2.z);
                    }
                    break;
                }
                case "sitting_fastTp": {
                    if (this.isLocalPlayerPartner()) {
                        Vec3d vec3d = new Vec3d(0.0, -0.160625, -0.9925);
                        Vec3d vec3d2 = VectorUtil.rotateYaw(vec3d, this.getSyncedYaw().floatValue() + 180.0f);
                        Minecraft.getMinecraft().player.setPosition(this.getTargetPosition().x + vec3d2.x, this.getTargetPosition().y - 0.0 + vec3d2.y, this.getTargetPosition().z + vec3d2.z);
                    }
                    break;
                }
                case "headpatMSG1": {
                    this.displayChatLocally("huh?~");
                    this.playRandomSound(ModSounds.GIRLS_LUNA_HUH);
                    break;
                }
                case "headpatMSG2": {
                    this.playRandomSound(ModSounds.GIRLS_LUNA_MMM);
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

}

