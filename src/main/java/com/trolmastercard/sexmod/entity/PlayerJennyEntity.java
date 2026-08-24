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
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.model.GirlHandModel;
import com.trolmastercard.sexmod.model.JennyHandModel;
import com.trolmastercard.sexmod.network.SendCompanionHomePacket;
import com.trolmastercard.sexmod.network.SetPlayerForGirlPacket;
import com.trolmastercard.sexmod.network.SetPlayerMovementPacket;
import java.util.UUID;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;

public class PlayerJennyEntity
extends PlayerGirlEntity {
    boolean flyAnimToggle = false;
    boolean usingSoftDoggyFast = false;
    int unusedCounter = 0;
    boolean paizuriCameraSet = false;

    protected PlayerJennyEntity(World world) {
        super(world);
    }

    public PlayerJennyEntity(World world, UUID uUID) {
        super(world, uUID);
    }

    @Override
    public float getNameplateOffset() {
        return 1.75f;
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
    public float getEyeHeight() {
        return 1.64f;
    }

    @Override
    public void onBedSexStart() {
        this.setCurrentAction(SexAction.STARTDOGGY);
        this.syncedData.set(GirlEntity.CURRENT_MODEL, 0);
        this.cameraYaw = this.syncedData.get(GirlEntity.SYNCED_YAW).floatValue();
    }

    @Override
    public boolean isStripDisabled() {
        return false;
    }

    @Override
    public GirlHandModel getHandModel(int n) {
        return new JennyHandModel();
    }

    @Override
    public String getHandTexturePath(int n) {
         if (n == 0) {
             return "textures/entity/jenny/hand_nude.png";
         }

        return "textures/entity/jenny/hand.png";
    }

    @Override
    public void startPromptedAction(String string, UUID uUID) {
         if ("action.names.boobjob".equals(string)) {
             this.syncedData.set(GirlEntity.CURRENT_MODEL, 0);
             this.setCurrentAction(SexAction.PAIZURI_START);
             this.syncActionAndModel(0, SexAction.PAIZURI_START);
             this.beginSexWithPlayer(uUID);
         }

         if ("action.names.blowjob".equals(string)) {
             this.setCurrentAction(SexAction.STARTBLOWJOB);
             this.syncActionAndModel(this.getCurrentModel(), SexAction.PAIZURI_START);
             this.beginSexWithPlayer(uUID);
         }

    }

    @Override
    public void updateAITasks() {
        super.updateAITasks();
        if (this.getCurrentAction() == SexAction.WAITDOGGY) {
            EntityPlayer entityPlayer = this.findNearestOtherPlayer();
            if (entityPlayer == null
                || !(entityPlayer.getDistance(this.getSoundPosition().x, this.getSoundPosition().y, this.getSoundPosition().z) < 1.0)) {
                return;
            }

            if (this.hasGirlFor(entityPlayer.getPersistentID())) {
                entityPlayer.sendMessage(new TextComponentString((Object)((Object)TextFormatting.DARK_PURPLE) + "sowy no lesbo action yet uwu"));
                return;
            }

            this.setPartnerUuid(entityPlayer.getPersistentID());
            entityPlayer.setPositionAndUpdate(this.getPositionVector().x, this.getSoundPosition().y, this.getPositionVector().z);
            this.stopPlayerNearGirl((EntityPlayerMP)entityPlayer, false);
            entityPlayer.moveRelative(0.0f, 0.0f, 0.0f, 0.0f);
            entityPlayer.capabilities.isFlying = true;
            // BUG (suspected): owner player may be offline -> getPlayerEntityByUUID() returns null -> NPE.
            this.world.getPlayerEntityByUUID((UUID)this.getOwnerUuid()).capabilities.isFlying = true;
            this.orbitCamera(0.0, 0.0, 0.4, 0.0f, 60.0f);
            this.savedPlayerPosition = null;
            this.setCurrentAction(SexAction.DOGGYSTART);
            ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(false), (EntityPlayerMP)entityPlayer);
        }
    }

    @Override
    public boolean onPlayerInteract(EntityPlayer entityPlayer) {
        GirlEntity.openActionMenu(entityPlayer, this, new String[]{"action.names.blowjob", "action.names.boobjob"}, false);
        return true;
    }

    @Override
    protected SexAction getAlternateAction(SexAction sexAction) {
        switch (sexAction) {
            case SUCKBLOWJOB: {
                return SexAction.THRUSTBLOWJOB;
            }
            case DOGGYSLOW: {
                return SexAction.DOGGYFAST;
            }
            case PAIZURI_SLOW: {
                if (this.paizuriCameraSet) {
                    this.paizuriCameraSet = false;
                    this.orbitCamera(0.0, 0.0, 0.0, 0.0f, 70.0f);
                }
                return SexAction.PAIZURI_FAST;
            }
        }
        return null;
    }

    @Override
    protected SexAction getOrgasmAction(SexAction sexAction) {
        if (sexAction == SexAction.SUCKBLOWJOB || sexAction == SexAction.THRUSTBLOWJOB) {
            this.orbitCamera(0.0, 0.0, 0.0, 0.0f, 70.0f);
            return SexAction.CUMBLOWJOB;
        }

        if (sexAction == SexAction.DOGGYSLOW || sexAction == SexAction.DOGGYFAST) {
            return SexAction.DOGGYCUM;
        }

        if (sexAction == SexAction.PAIZURI_FAST || sexAction == SexAction.PAIZURI_SLOW) {
            return SexAction.PAIZURI_CUM;
        }

        return null;
    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        SexAction sexAction2 = this.getCurrentAction();
        if (sexAction2 == SexAction.DOGGYCUM
            && (sexAction == SexAction.DOGGYSLOW || sexAction == SexAction.DOGGYFAST)) {
            return;
        }

        if (sexAction2 == SexAction.CUMBLOWJOB
            && (sexAction == SexAction.THRUSTBLOWJOB || sexAction == SexAction.SUCKBLOWJOB)) {
            return;
        }

        if (sexAction2 == SexAction.PAIZURI_CUM
            && (sexAction == SexAction.PAIZURI_SLOW || sexAction == SexAction.PAIZURI_FAST)) {
            return;
        }

        super.setCurrentAction(sexAction);
    }

    @Override
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        String controllerName = animationEvent.getController().getName();
        switch (controllerName) {
            case "eyes": {
                if (this.getCurrentAction() == SexAction.NULL && this.getCurrentAction().autoBlink) {
                    this.playAnimation("animation.jenny.fhappy", true, animationEvent);
                    break;
                }
                this.playAnimation("animation.jenny.null", true, animationEvent);
                break;
            }
            case "movement": {
                if (this.getCurrentAction() != SexAction.NULL) {
                    this.playAnimation("animation.jenny.null", true, animationEvent);
                    break;
                }
                if (this.playerRiding) {
                    this.playAnimation("animation.jenny.sit", true, animationEvent);
                    break;
                }
                if (this.movementController.getCurrentAnimation() != null && this.movementController.getCurrentAnimation().animationName.contains("fly") && this.playerOnGround) {
                    this.flyAnimToggle = !this.flyAnimToggle;
                }
                if (this.playerOnGround) {
                    if (Math.abs(this.playerMovementDirection.x) + Math.abs(this.playerMovementDirection.y) > 0.0F) {
                        if (this.playerSprinting) {
                            this.movementController.setAnimationSpeed(1.2F);
                            this.playAnimation("animation.jenny.run", true, animationEvent);
                            break;
                        }
                        if (this.playerMovementDirection.y >= -0.1F) {
                            this.movementController.setAnimationSpeed(1.5F);
                            this.playAnimation("animation.jenny.fastwalk", true, animationEvent);
                            break;
                        }
                        this.movementController.setAnimationSpeed(1.2F);
                        this.playAnimation("animation.jenny.backwards_walk", true, animationEvent);
                        break;
                    }
                    this.playAnimation("animation.jenny.idle", true, animationEvent);
                    break;
                }
                this.playAnimation("animation.jenny.fly" + (this.flyAnimToggle ? "2" : ""), true, animationEvent);
                break;
            }
            case "action": {
                switch (this.getCurrentAction()) {
                    case NULL: {
                        this.playAnimation("animation.jenny.null", true, animationEvent);
                        break;
                    }
                    case STRIP: {
                        this.playAnimation("animation.jenny.strip", false, animationEvent);
                        break;
                    }
                    case PAYMENT: {
                        this.playAnimation("animation.jenny.payment", false, animationEvent);
                        break;
                    }
                    case STARTBLOWJOB: {
                        this.playAnimation("animation.jenny.blowjobintro", false, animationEvent);
                        break;
                    }
                    case SUCKBLOWJOB: {
                        this.playAnimation("animation.jenny.blowjobsuck", true, animationEvent);
                        break;
                    }
                    case THRUSTBLOWJOB: {
                        this.playAnimation("animation.jenny.blowjobthrust", true, animationEvent);
                        break;
                    }
                    case CUMBLOWJOB: {
                        this.playAnimation("animation.jenny.blowjobcum", false, animationEvent);
                        break;
                    }
                    case STARTDOGGY: {
                        this.playAnimation("animation.jenny.doggygoonbed", false, animationEvent);
                        break;
                    }
                    case WAITDOGGY: {
                        this.playAnimation("animation.jenny.doggywait", true, animationEvent);
                        break;
                    }
                    case DOGGYSTART: {
                        this.playAnimation("animation.jenny.doggystart", false, animationEvent);
                        break;
                    }
                    case DOGGYSLOW: {
                        this.playAnimation("animation.jenny.doggyslow", true, animationEvent);
                        break;
                    }
                    case DOGGYFAST: {
                        this.playAnimation("animation.jenny.doggyfast_" + (this.usingSoftDoggyFast ? "hard" : "soft"), true, animationEvent);
                        break;
                    }
                    case DOGGYCUM: {
                        this.playAnimation("animation.jenny.doggycum", false, animationEvent);
                        break;
                    }
                    case ATTACK: {
                        this.playAnimation("animation.jenny.attack" + this.attackTransformVariant, false, animationEvent);
                        break;
                    }
                    case BOW: {
                        this.playAnimation("animation.jenny.bowcharge", false, animationEvent);
                        break;
                    }
                    case RIDE: {
                        this.playAnimation("animation.jenny.ride", true, animationEvent);
                        break;
                    }
                    case SIT: {
                        this.playAnimation("animation.jenny.sit", true, animationEvent);
                        break;
                    }
                    case THROW_PEARL: {
                        this.playAnimation("animation.jenny.throwpearl", false, animationEvent);
                        break;
                    }
                    case DOWNED: {
                        this.playAnimation("animation.jenny.downed", true, animationEvent);
                        break;
                    }
                    case PAIZURI_START: {
                        this.playAnimation("animation.jenny.paizuri_start", false, animationEvent);
                        break;
                    }
                    case PAIZURI_SLOW: {
                        this.playAnimation("animation.jenny.paizuri_slow", true, animationEvent);
                        break;
                    }
                    case PAIZURI_FAST: {
                        this.playAnimation("animation.jenny.paizuri_fast", true, animationEvent);
                        break;
                    }
                    case PAIZURI_CUM: {
                        this.playAnimation("animation.jenny.paizuri_cum", false, animationEvent);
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
                case "attackDone": {
                    if (++this.attackTransformVariant == 3) {
                        this.attackTransformVariant = 0;
                    }
                    break;
                }
                case "stripMSG1": {
                    this.sayChatMessage("Hihi~");
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_GIGGLE));
                    break;
                }
                case "paymentMSG1": {
                    this.playSoundAt(ModSounds.MISC_PLOB[0], 0.5F);
                    String prefix = "<" + Minecraft.getMinecraft().player.getName() + "> ";
                    String queuedAction = (String)this.syncedData.get(GirlEntity.QUEUED_ACTION);
                    switch (queuedAction) {
                        case "strip": {
                            this.sendChatMessage(prefix + "show Bobs and vegana pls", true);
                            break;
                        }
                        case "blowjob": {
                            this.sendChatMessage(prefix + "Give me the sucky sucky and these are yours", true);
                            break;
                        }
                        case "doggy": {
                            this.sendChatMessage(prefix + "Give me the sex pls :)", true);
                            break;
                        }
                        case "boobjob": {
                            this.sendChatMessage(prefix + "gib boba OwO", true);
                            break;
                        }
                        default: {
                            this.sendChatMessage(prefix + "sex pls", true);
                        }
                    }
                    break;
                }
                case "paymentMSG2": {
                    this.sayChatMessage("Huh?");
                    this.playSoundAt(ModSounds.GIRLS_JENNY_HUH[1]);
                    break;
                }
                case "paymentMSG3": {
                    this.sayChatMessage("Hehe~");
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_GIGGLE));
                    break;
                }
                case "sexUiOn": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "paymentMSG4": {
                    this.playSoundAt(ModSounds.MISC_PLOB[0], 0.25F);
                    break;
                }
                case "paymentDone": {
                    this.handleQueuedAction();
                    break;
                }
                case "bjiMSG1": {
                    this.sayChatMessage("What are you...");
                    this.playSoundAt(ModSounds.GIRLS_JENNY_MMM[8]);
                    this.cameraYaw = 180.0F;
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.reset();
                    }
                    break;
                }
                case "bjiMSG2": {
                    this.sayChatMessage("eh... boys...");
                    this.playSoundAt(ModSounds.GIRLS_JENNY_LIGHTBREATHING[8]);
                    break;
                }
                case "bjiMSG3": {
                    this.sayChatMessage("OHOhh...!");
                    this.playSoundAt(ModSounds.GIRLS_JENNY_AFTERSESSIONMOAN[0]);
                    break;
                }
                case "bjiMSG4": {
                    this.playSoundAt(ModSounds.MISC_BELLJINGLE[0]);
                    break;
                }
                case "bjiMSG5": {
                    this.sayChatMessage("Was this really necessary?!");
                    this.playSoundAt(ModSounds.GIRLS_JENNY_HMPH[1], 0.5F);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.reset();
                    }
                    break;
                }
                case "bjiMSG6": {
                    this.sayChatMessage("Oh~");
                    this.playSoundAt(ModSounds.GIRLS_JENNY_LIGHTBREATHING[8]);
                    break;
                }
                case "bjiMSG7": {
                    this.sayChatMessage("You like it?~");
                    this.playSoundAt(ModSounds.GIRLS_JENNY_GIGGLE[4]);
                    break;
                }
                case "bjiMSG8": {
                    this.sendChatMessage("<" + Minecraft.getMinecraft().player.getName() + "> Yee", true);
                    this.playSoundAt(ModSounds.MISC_PLOB[0], 0.5F);
                    break;
                }
                case "bjiMSG9": {
                    this.sayChatMessage("Hihihi~");
                    this.playSoundAt(ModSounds.GIRLS_JENNY_GIGGLE[2]);
                    break;
                }
                case "bjiMSG10": {
                    if (this.isLocalPlayerPartner()) {
                        this.orbitCamera(-0.4, -0.8, -0.2, 60.0F, -3.0F);
                    }
                    break;
                }
                case "bjiMSG11": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_LIPSOUND));
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "bjiMSG12": {
                    if (ModConstants.RANDOM.nextInt(5) == 0) {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_BJMOAN));
                    }
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_LIPSOUND));
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "bjtMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_MMM));
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_LIPSOUND));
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
                        this.usingSoftDoggyFast = true;
                    }
                    break;
                }
                case "bjtReady":
                case "paizuriReady": {
                    if (this.isLocalPlayerPartner() && !AnimationInputLock.sneaking) {
                        this.resetAnimationControllers();
                    }
                    break;
                }
                case "bjcMSG1": {
                    this.playSoundAt(ModSounds.GIRLS_JENNY_BJMOAN[1]);
                    break;
                }
                case "bjcMSG2": {
                    this.playSoundAt(ModSounds.GIRLS_JENNY_BJMOAN[7]);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.hide();
                    }
                    break;
                }
                case "bjcMSG3": {
                    this.playSoundAt(ModSounds.GIRLS_JENNY_AFTERSESSIONMOAN[1]);
                    break;
                }
                case "bjcMSG4": {
                    this.playSoundAt(ModSounds.GIRLS_JENNY_LIGHTBREATHING[0]);
                    break;
                }
                case "bjcMSG5": {
                    this.playSoundAt(ModSounds.GIRLS_JENNY_LIGHTBREATHING[1]);
                    break;
                }
                case "bjcMSG6": {
                    this.playSoundAt(ModSounds.GIRLS_JENNY_LIGHTBREATHING[2]);
                    break;
                }
                case "bjcMSG7": {
                    this.playSoundAt(ModSounds.GIRLS_JENNY_LIGHTBREATHING[3]);
                    break;
                }
                case "bjcBlackScreen": {
                    if (this.isLocalPlayerPartner()) {
                        ScreenWipeTransitionOverlay.start();
                    }
                    break;
                }
                case "bjcDone":
                case "paizuri_cumDone":
                case "doggyCumDone": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.reset();
                        this.endInteraction();
                    }
                    break;
                }
                case "doggyGoOnBedMSG1": {
                    this.playSoundAt(ModSounds.MISC_BEDRUSTLE[0]);
                    this.cameraYaw = this.rotationYaw;
                    break;
                }
                case "doggyGoOnBedMSG2": {
                    this.displayChatLocally("what are you waiting for?~");
                    this.playSoundAt(ModSounds.GIRLS_JENNY_LIGHTBREATHING[9]);
                    break;
                }
                case "doggyGoOnBedMSG3": {
                    this.displayChatLocally("this ass ain't gonna fuck itself...");
                    this.playSoundAt(ModSounds.GIRLS_JENNY_GIGGLE[0]);
                    break;
                }
                case "doggyGoOnBedMSG4": {
                    this.playSoundAt(ModSounds.MISC_SLAP[0], 0.75F);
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
                    this.playSoundAt(ModSounds.MISC_BEDRUSTLE[1], 0.5F);
                    break;
                }
                case "doggystartMSG4": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_SMALLINSERTS));
                    this.playSoundAt(ModSounds.GIRLS_JENNY_MMM[1]);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.reset();
                    }
                    break;
                }
                case "doggystartMSG5": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.33F);
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_MOAN));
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
                    this.usingSoftDoggyFast = false;
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.33F);
                    int random = ModConstants.RANDOM.nextInt(4);
                    if (random == 0) {
                        int random2 = ModConstants.RANDOM.nextInt(2);
                        if (random2 == 0) {
                            this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_MMM));
                        } else {
                            this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_MOAN));
                        }
                    } else {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_HEAVYBREATHING));
                    }
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.00666);
                    }
                    break;
                }
                case "doggyslowMSG2": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_LIGHTBREATHING), 0.5F);
                    break;
                }
                case "doggyfastMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.75F);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    ++this.unusedCounter;
                    if (this.unusedCounter % 2 == 0) {
                        int random = ModConstants.RANDOM.nextInt(2);
                        if (random == 0) {
                            this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_MOAN));
                        } else {
                            this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_HEAVYBREATHING));
                        }
                        break;
                    }
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_AHH));
                    break;
                }
                case "doggyfastDone": {
                    this.usingSoftDoggyFast = false;
                    this.setCurrentAction(SexAction.DOGGYSLOW);
                    break;
                }
                case "doggycumMSG1": {
                    this.playSoundAt(ModSounds.MISC_CUMINFLATION[0], 2.0F);
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 2.0F);
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_MOAN));
                    break;
                }
                case "doggycumMSG2": {
                    this.playSoundAt(ModSounds.GIRLS_JENNY_HEAVYBREATHING[4]);
                    break;
                }
                case "doggycumMSG3": {
                    this.playSoundAt(ModSounds.GIRLS_JENNY_HEAVYBREATHING[5]);
                    break;
                }
                case "doggycumMSG4": {
                    this.playSoundAt(ModSounds.GIRLS_JENNY_HEAVYBREATHING[6]);
                    break;
                }
                case "doggycumMSG5": {
                    this.playSoundAt(ModSounds.GIRLS_JENNY_HEAVYBREATHING[7]);
                    break;
                }
                case "pearl": {
                    ModNetwork.network.sendToServer(new SendCompanionHomePacket(this.getGirlUuid()));
                    break;
                }
                case "boobjob_camera": {
                    if (this.isLocalPlayerPartner() && !this.paizuriCameraSet) {
                        this.paizuriCameraSet = true;
                        this.cameraYaw = 180.0F;
                        this.orbitCamera(-0.7, -0.6, -0.2, 60.0F, -3.0F);
                    }
                    break;
                }
                case "paizuri_startDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.setCurrentAction(SexAction.PAIZURI_SLOW);
                        HornyMeterHudOverlay.reset();
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "paizuriFastMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING));
                    if (this.getRNG().nextBoolean()) {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_MMM));
                    } else {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_AHH));
                    }
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04);
                    }
                    break;
                }
                case "paizuriSlowMSG1":
                case "paizuriStartMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING));
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "paizuri_fastDone": {
                    this.setCurrentAction(SexAction.PAIZURI_SLOW);
                    if (this.isLocalPlayerPartner() && !this.paizuriCameraSet) {
                        this.paizuriCameraSet = true;
                        this.orbitCamera(-0.7, -0.6, -0.2, 60.0F, -3.0F);
                    }
                    break;
                }
                case "paizuri_startStep": {
                    IBlockState blockState = this.world.getBlockState(this.getPosition().subtract(new Vec3i(0, 1, 0)));
                    this.playSoundAt(blockState.getBlock().getSoundType().getStepSound());
                    break;
                }
                case "paizuri_cumStart": {
                    if (this.isLocalPlayerPartner() && !this.paizuriCameraSet) {
                        this.orbitCamera(-0.7, -0.6, -0.2, 60.0F, -3.0F);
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

