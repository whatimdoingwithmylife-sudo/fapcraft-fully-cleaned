/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.client.camera.CameraAngles;
import com.trolmastercard.sexmod.client.gui.GalathFlightHudOverlay;
import com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay;
import com.trolmastercard.sexmod.client.gui.ScreenWipeTransitionOverlay;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.entity.galath.IGalath;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.model.GalathHandModel;
import com.trolmastercard.sexmod.model.GirlHandModel;
import com.trolmastercard.sexmod.network.TeleportPlayerPacket;
import com.trolmastercard.sexmod.network.UpdateVelocityPacket;
import com.trolmastercard.sexmod.render.util.CumTrail;
import com.trolmastercard.sexmod.render.util.CumTrailRenderer;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.VectorUtil;
import java.util.Random;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MovementInput;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;

public class PlayerGalathEntity
extends PlayerGirlEntity
implements IGalath {
    boolean inSexAction = false;
    int rapeAnimVariant = 0;
    boolean hardCorruptAnim = false;
    boolean rapeEnded = false;

    public PlayerGalathEntity(World world) {
        super(world);
    }

    public PlayerGalathEntity(World world, UUID uUID) {
        super(world, uUID);
    }

    @Override
    public GirlHandModel getHandModel(int n) {
        return new GalathHandModel();
    }

    @Override
    public String getHandTexturePath(int n) {
        return "textures/entity/galath/hand.png";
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

        return null;
    }

    @Override
    public float getNameplateOffset() {
        return 2.3f;
    }

    @Override
    public void startPromptedAction(String string, UUID uUID) {
         if ("cowgirl".equals(string)) {
             this.beginSexWithPlayer(uUID);
             this.setCurrentAction(SexAction.RAPE_INTRO);
             this.syncActionAndModel(this.getCurrentModel(), SexAction.RAPE_INTRO);
             return;
         }

         if ("mating press".equals(string)) {
             this.beginSexWithPlayer(uUID);
             this.setCurrentAction(SexAction.CORRUPT_SLOW);
             this.syncActionAndModel(this.getCurrentModel(), SexAction.CORRUPT_SLOW);
             this.positionPlayerForMatingPress();
             return;
         }

    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        SexAction sexAction2 = this.getCurrentAction();
        if (sexAction2 == SexAction.CORRUPT_CUM
            && (sexAction == SexAction.CORRUPT_FAST || sexAction == SexAction.CORRUPT_SLOW)) {
            return;
        }

        if (sexAction2 == SexAction.RAPE_CUM
            && (sexAction == SexAction.RAPE_ON_GOING || sexAction == SexAction.RAPE_CUM_IDLE)) {
            return;
        }

        if (sexAction == SexAction.CORRUPT_SLOW) {
            this.hardCorruptAnim = false;
        }

        super.setCurrentAction(sexAction);
    }

    void positionPlayerForMatingPress() {
        EntityPlayer entityPlayer = this.getPartnerPlayer();
         if (entityPlayer == null) {
             return;
         }

        Vec3d vec3d = VectorUtil.rotateYaw(new Vec3d(0.5, 0.5f - entityPlayer.getEyeHeight(), 0.4f), this.getSyncedYaw().floatValue()).add(this.getTargetPosition());
        entityPlayer.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
    }

    @Override
    public boolean isWithMang() {
        return false;
    }

    @Override
    public boolean onPlayerInteract(EntityPlayer entityPlayer) {
        PlayerGalathEntity.openActionMenu(entityPlayer, this, new String[]{"cowgirl", "mating press", "ride"}, false);
        return true;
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
    public CameraAngles getCameraAngles() {
        return new CameraAngles(0.0, 0.0, 0.0, 0.0);
    }

    @Override
    public boolean isNaked() {
        return this.getCurrentModel() == 0 || this.inSexAction;
    }

    @Override
    public boolean isWingsVisible() {
         switch (this.getCurrentAction()) {
             case CORRUPT_CUM: 
             case CORRUPT_FAST: 
             case CORRUPT_SLOW: 
             case COWGIRLCUM: {
                 return false;
             }
             default: {
                 return true;
             }
         }

    }

    @Override
    public void onSpawned() {
        this.setOwnerFlyingAllowed(true);
    }

    @Override
    public void onUpdate() {
         super.onUpdate();
         this.updateSexActionState();
         if (this.world.isRemote) {
             this.hideHornyMeterDuringIntro();
         }

    }

    @SideOnly(value=Side.CLIENT)
    void hideHornyMeterDuringIntro() {
         if (!this.isLocalPlayerPartner()) {
             return;
         }

         if (this.getCurrentAction() != SexAction.RAPE_INTRO) {
             return;
         }

        HornyMeterHudOverlay.show(false);
    }

    void updateSexActionState() {
         switch (this.getCurrentAction()) {
             case CORRUPT_CUM:
             case CORRUPT_FAST:
             case CORRUPT_SLOW:
             case RAPE_INTRO:
             case RAPE_ON_GOING:
             case RAPE_CUM:
             case RAPE_CHARGE:
             case RAPE_CUM_IDLE: {
                 this.inSexAction = true;
                 return;
             }
         }

        this.inSexAction = false;
    }

    boolean hasBlockAbovePlayer() {
        EntityPlayer entityPlayer = this.getOwnerPlayer();
        if (entityPlayer == null) {
            return false;
        }

        return this.world.getBlockState(entityPlayer.getPosition().up().up()).getBlock() != Blocks.AIR;
    }

    @Override
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        String controllerName = animationEvent.getController().getName();
        switch (controllerName) {
            case "eyes": {
                if (this.getCurrentAction() == SexAction.NULL && this.getCurrentAction().autoBlink) {
                    this.playAnimation("animation.galath.blink", true, animationEvent);
                } else {
                    this.playAnimation("animation.galath.null", true, animationEvent);
                }
                break;
            }
            case "movement": {
                this.movementController.setAnimationSpeed(1.0);
                if (this.getCurrentAction() != SexAction.NULL) {
                    this.playAnimation("animation.galath.null", true, animationEvent);
                } else if (this.playerRiding) {
                    this.playAnimation("animation.galath.sit", true, animationEvent);
                } else if (!this.playerOnGround) {
                    this.playAnimation("animation.galath.controlled_flight", true, animationEvent);
                } else if (Math.abs(this.playerMovementDirection.x) + Math.abs(this.playerMovementDirection.y) == 0.0f) {
                    this.playAnimation(this.hasBlockAbovePlayer() ? "animation.galath.crouchidle" : "animation.galath.idle", true, animationEvent);
                } else if (this.playerSprinting) {
                    this.movementController.setAnimationSpeed(1.5);
                    this.playAnimation(this.hasBlockAbovePlayer() ? "animation.galath.crouchwalk" : "animation.galath.run", true, animationEvent);
                } else if (this.playerMovementDirection.y >= -0.1f) {
                    this.movementController.setAnimationSpeed(2.0);
                    this.playAnimation(this.hasBlockAbovePlayer() ? "animation.galath.crouchwalk" : "animation.galath.walk", true, animationEvent);
                } else {
                    this.movementController.setAnimationSpeed(1.5);
                    this.playAnimation(this.hasBlockAbovePlayer() ? "animation.galath.crouchwalk" : "animation.galath.backwards_walk", true, animationEvent);
                }
                break;
            }
            case "action": {
                switch (this.getCurrentAction()) {
                    case CORRUPT_CUM: {
                        this.playAnimation("animation.galath.corrupt_cum", true, animationEvent);
                        break;
                    }
                    case CORRUPT_FAST: {
                        this.playAnimation("animation.galath.corrupt_" + (this.hardCorruptAnim ? "hard" : "soft"), true, animationEvent);
                        break;
                    }
                    case CORRUPT_SLOW: {
                        this.playAnimation("animation.galath.corrupt_slow", true, animationEvent);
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
                    case RAPE_CUM_IDLE: {
                        this.playAnimation("animation.galath.rape_cum_idle", true, animationEvent);
                        break;
                    }
                    case NULL: {
                        return PlayState.STOP;
                    }
                    case STRIP: {
                        this.playAnimation("animation.galath.strip", true, animationEvent);
                        break;
                    }
                    case ATTACK: {
                        this.playAnimation("animation.galath.attack" + this.attackTransformVariant, true, animationEvent);
                        break;
                    }
                    case BOW: {
                        this.playAnimation("animation.galath.bowcharge", true, animationEvent);
                        break;
                    }
                    case RIDE:
                    case SIT: {
                        this.playAnimation("animation.galath.sit", true, animationEvent);
                        break;
                    }
                    case CORRUPT_INTRO: {
                        this.playAnimation("animation.galath.corrupt_intro", true, animationEvent);
                        break;
                    }
                    case CONTROLLED_FLIGHT: {
                        this.playAnimation("animation.galath.controlled_flight", true, animationEvent);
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
        this.createAnimationControllers();
        this.actionController.registerSoundListener(soundEvent -> {
            String sound = soundEvent.sound;
            switch (sound) {
                case "attackDone": {
                    if (++this.attackTransformVariant == 3) {
                        this.attackTransformVariant = 0;
                    }
                    break;
                }
                case "cum": {
                    this.playRandomSoundAt(ModSounds.MISC_SMALLINSERTS, 2.0f);
                    break;
                }
                case "pound": {
                    this.playRandomSound(ModSounds.MISC_POUNDING);
                    break;
                }
                case "flap": {
                    this.playRandomSound(ModSounds.MISC_FLAP);
                    break;
                }
                case "setNude": {
                    this.inSexAction = true;
                    Vec3d position = this.getPositionVector();
                    Vec3d slipR = this.getBonePosition("slipR").add(position);
                    Vec3d slipL = this.getBonePosition("slipL").add(position);
                    Vec3d turnable = this.getBonePosition("turnable").add(position);
                    this.world.spawnParticle(EnumParticleTypes.DRAGON_BREATH, slipR.x, slipR.y, slipR.z, 0.0, 0.0, 0.0, new int[0]);
                    this.world.spawnParticle(EnumParticleTypes.DRAGON_BREATH, slipL.x, slipL.y, slipL.z, 0.0, 0.0, 0.0, new int[0]);
                    this.world.spawnParticle(EnumParticleTypes.DRAGON_BREATH, turnable.x, turnable.y, turnable.z, 0.0, 0.0, 0.0, new int[0]);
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
                    int i = this.rapeAnimVariant;
                    do {
                        this.rapeAnimVariant = random.nextInt(3);
                    } while (this.rapeAnimVariant == i);
                    break;
                }
                case "poundRape": {
                    this.playRandomSound(ModSounds.MISC_POUNDING);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.03f);
                    }
                    break;
                }
                case "enableRapeUI": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show(false);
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
                        this.hardCorruptAnim = true;
                        this.resetAnimationControllers();
                    }
                    break;
                }
                case "corrupt_hard_end": {
                    this.setCurrentAction(SexAction.CORRUPT_SLOW);
                    this.hardCorruptAnim = false;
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
                case "reset": {
                    if (this.isLocalPlayerPartner()) {
                        this.endInteraction();
                    }
                    break;
                }
                case "setCamCorrupt": {
                    if (!this.isLocalPlayerPartner()) {
                        return;
                    }
                    this.rapeEnded = true;
                    EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                    float f = this.getSyncedYaw().floatValue() + 220.0f;
                    Vec3d vec3d = VectorUtil.rotateYaw(new Vec3d(0.5, 0.5f - entityPlayerSP.getEyeHeight(), 0.4f), this.getSyncedYaw().floatValue()).add(this.getTargetPosition());
                    ModNetwork.network.sendToServer(new TeleportPlayerPacket(entityPlayerSP.getPersistentID().toString(), vec3d, f, 15.0f));
                    HornyMeterHudOverlay.show();
                    break;
                }
                case "enableBoyCam": {
                    if (this.isLocalPlayerPartner()) {
                        this.rapeEnded = false;
                    }
                    break;
                }
                case "creampie": {
                    CumTrailRenderer.addTrail(new CumTrail(130, girl -> {
                        Vec3d vec3d = girl.getBoneWorldPosition("futaCockTip");
                        Vec3d vec3d2 = girl.getBoneWorldPosition("futaCockTipDirHelp");
                        return vec3d.subtract(vec3d2).normalize();
                    }, girl -> girl.getBonePosition("futaCockTip").add(girl.getTargetPosition()), this, 0.3f, 0.3f));
                    CumTrailRenderer.addTrail(new CumTrail(100, girl -> VectorUtil.rotateYaw(new Vec3d(0.0, 0.0, 0.6f), this.getSyncedYaw().floatValue()), girl -> girl.getBonePosition("creampiePos").add(girl.getTargetPosition()), this, 0.6f, 0.5f));
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_SMALLINSERTS), 3.0f);
                    break;
                }
                case "blackScreenTamed":
                case "blackScreen": {
                    if (this.isLocalPlayerPartner()) {
                        ScreenWipeTransitionOverlay.start();
                    }
                    break;
                }
                case "flapControlled": {
                    if (this.isLocalPlayerPartner()) {
                        GalathFlightHudOverlay.show();
                        this.playRandomSound(ModSounds.MISC_FLAP);
                        Minecraft minecraft = Minecraft.getMinecraft();
                        EntityPlayerSP entityPlayerSP = minecraft.player;
                        MovementInput movementInput = entityPlayerSP.movementInput;
                        Vec2f vec2f = movementInput.getMoveVector();
                        if (vec2f.x == 0.0f && vec2f.y == 0.0f) {
                            break;
                        }
                        Vec3d vec3d = VectorUtil.rotateYawPitch(new Vec3d((double)(-vec2f.x), 0.0, (double)vec2f.y), MathUtil.lerp(entityPlayerSP.prevRotationPitch, entityPlayerSP.rotationPitch, minecraft.getRenderPartialTicks()), MathUtil.lerp(entityPlayerSP.prevRotationYawHead, entityPlayerSP.rotationYawHead, minecraft.getRenderPartialTicks()));
                        ModNetwork.network.sendToServer(new UpdateVelocityPacket(vec3d, this.getGirlUuid()));
                    }
                    break;
                }
                case "clap": {
                    this.playRandomSound(ModSounds.MISC_CLAP);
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
                case "sexui": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
            }
        });
        animationData.addAnimationController(this.actionController);
        animationData.addAnimationController(this.eyesController);
        animationData.addAnimationController(this.movementController);
    }





}

