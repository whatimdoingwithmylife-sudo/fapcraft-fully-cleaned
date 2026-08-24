/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Optional
 *  net.minecraftforge.fml.common.network.simpleimpl.IMessage
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package com.trolmastercard.sexmod.entity;

import com.google.common.base.Optional;
import com.trolmastercard.sexmod.ModConstants;
import com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay;
import com.trolmastercard.sexmod.client.gui.ScreenWipeTransitionOverlay;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.model.EllieHandModel;
import com.trolmastercard.sexmod.model.GirlHandModel;
import com.trolmastercard.sexmod.network.ChangeDataParameterPacket;
import com.trolmastercard.sexmod.network.SendCompanionHomePacket;
import com.trolmastercard.sexmod.network.SendGirlToSexPacket;
import com.trolmastercard.sexmod.network.SetPlayerMovementPacket;
import com.trolmastercard.sexmod.network.SexPromptPacket;
import com.trolmastercard.sexmod.network.TeleportPlayerPacket;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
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

public class PlayerEllieEntity
extends PlayerGirlEntity {
    boolean unusedFlag = false;
    boolean moanToggle = false;
    int randomVariantIndex = 1;

    protected PlayerEllieEntity(World world) {
        super(world);
    }

    public PlayerEllieEntity(World world, UUID uUID) {
        super(world, uUID);
    }

    @Override
    public float getNameplateOffset() {
        return 2.05f;
    }

    @Override
    public float getEyeHeight() {
        float f;
         f = this.hasClearHeadroom() ? 1.53f : 1.9f;

        return f;
    }

    @Override
    public void onBedSexStart() {
        this.setCurrentAction(SexAction.SITDOWN);
    }

    @Override
    public void startPromptedAction(String string, UUID uUID) {
         if ("Face fuck".equals(string)) {
             this.beginSexWithPlayer(uUID);
             this.setCurrentAction(SexAction.CARRY_INTRO);
             this.syncActionAndModel(this.getCurrentModel(), SexAction.CARRY_INTRO);
         }

    }

    @Override
    public GirlHandModel getHandModel(int n) {
        return new EllieHandModel();
    }

    @Override
    public String getHandTexturePath(int n) {
         if (n == 0) {
             return "textures/entity/ellie/hand_nude.png";
         }

        return "textures/entity/ellie/hand.png";
    }

    @Override
    public boolean canInteractWithPlayers() {
        return true;
    }

    @Override
    public void onActionMenuClick(String string, UUID uUID) {
         if ("action.names.cowgirl".equals(string)) {
             this.sendDataParameterChange("animationFollowUp", "Cowgirl");
             return;
         }

         if ("action.names.missionary".equals(string)) {
             this.sendDataParameterChange("animationFollowUp", "Missionary");
             return;
         }

         if (!((Optional)this.syncedData.get(OWNER_UUID)).isPresent()) {
             return;
         }

        ModNetwork.network.sendToServer((IMessage)new SexPromptPacket(string, uUID, (UUID)((Optional)this.syncedData.get(OWNER_UUID)).get(), this.sendPromptToOwner));
        this.sendPromptToOwner = true;
    }

    @Override
    public boolean onPlayerInteract(EntityPlayer entityPlayer) {
        PlayerEllieEntity.openActionMenu(entityPlayer, this, new String[]{"Face fuck"}, false);
        return true;
    }

    void openSexActionMenu(EntityPlayer entityPlayer) {
        PlayerEllieEntity.openActionMenu(entityPlayer, this, new String[]{"action.names.cowgirl", "action.names.missionary"}, false);
    }

    @Override
    public boolean isStripDisabled() {
        return false;
    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        SexAction sexAction2 = this.getCurrentAction();
        if (sexAction2 == SexAction.MISSIONARY_CUM
            && (sexAction == SexAction.MISSIONARY_FAST || sexAction == SexAction.MISSIONARY_SLOW)) {
            return;
        }

        if (sexAction2 == SexAction.COWGIRLCUM
            && (sexAction == SexAction.COWGIRLSLOW || sexAction == SexAction.COWGIRLFAST)) {
            return;
        }

        super.setCurrentAction(sexAction);
    }

    @Override
    protected SexAction getAlternateAction(SexAction sexAction) {
         if (sexAction == SexAction.COWGIRLSLOW) {
             return SexAction.COWGIRLFAST;
         }

         if (sexAction == SexAction.MISSIONARY_SLOW) {
             return SexAction.MISSIONARY_FAST;
         }

         if (sexAction == SexAction.CARRY_SLOW) {
             return SexAction.CARRY_FAST;
         }

        return null;
    }

    @Override
    protected SexAction getOrgasmAction(SexAction sexAction) {
        if (sexAction == SexAction.COWGIRLFAST || sexAction == SexAction.COWGIRLSLOW) {
            return SexAction.COWGIRLCUM;
        }

        if (sexAction == SexAction.MISSIONARY_FAST || sexAction == SexAction.MISSIONARY_SLOW) {
            return SexAction.MISSIONARY_CUM;
        }

        if (sexAction == SexAction.CARRY_SLOW || sexAction == SexAction.CARRY_FAST) {
            return SexAction.CARRY_CUM;
        }

        return null;
    }

    @Override
    public void updateAITasks() {
        super.updateAITasks();
        if (this.getCurrentAction() == SexAction.SITDOWNIDLE) {
            String string = this.syncedData.get(GirlEntity.QUEUED_ACTION);
            if (!"Missionary".equals(string) && !"Cowgirl".equals(string)) {
                return;
            }

            EntityPlayer entityPlayer = this.findNearestOtherPlayer();
            if (entityPlayer == null
                || entityPlayer.getDistance(this.getSoundPosition().x, this.getSoundPosition().y, this.getSoundPosition().z) > 1.0) {
                return;
            }

            this.syncedData.set(GirlEntity.QUEUED_ACTION, "");
            this.syncedData.set(GirlEntity.CURRENT_MODEL, 0);
            this.setPartnerUuid(entityPlayer.getPersistentID());
            EntityPlayerMP entityPlayerMP = (EntityPlayerMP)this.world.getPlayerEntityByUUID((UUID)((Optional)this.syncedData.get(OWNER_UUID)).get());
            ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(false), (EntityPlayerMP)entityPlayer);
            ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(false), entityPlayerMP);
            entityPlayer.moveRelative(0.0f, 0.0f, 0.0f, 0.0f);
            entityPlayerMP.capabilities.isFlying = true;
            entityPlayer.capabilities.isFlying = true;
            entityPlayerMP.noClip = true;
            entityPlayer.noClip = true;
            entityPlayerMP.setNoGravity(true);
            entityPlayer.setNoGravity(true);
            if ("Missionary".equals(string)) {
                this.setCurrentAction(SexAction.MISSIONARY_START);
                Vec3d vec3d = this.getSoundPosition().subtract(0.0, 0.1, 0.0);
                entityPlayer.setPositionAndRotation(vec3d.x, vec3d.y, vec3d.z, this.getSyncedYaw().floatValue(), 60.0f);
                entityPlayer.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
            } else {
                this.setCurrentAction(SexAction.COWGIRLSTART);
                Vec3d vec3d = this.getSoundPosition().add(new Vec3d(-Math.sin((double)this.getSyncedYaw().floatValue() * (Math.PI / 180)) * 1.8, -0.65, Math.cos((double)this.getSyncedYaw().floatValue() * (Math.PI / 180)) * 1.8));
                entityPlayer.setPositionAndRotation(vec3d.x, vec3d.y, vec3d.z, 180.0f + this.getSyncedYaw().floatValue(), -30.0f);
                entityPlayer.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
            }
        }
    }

    boolean hasClearHeadroom() {
        boolean bl;
        EntityPlayer entityPlayer = this.getOwnerPlayer();
         if (entityPlayer == null) {
             return false;
         }

         bl = this.world.getBlockState(entityPlayer.getPosition().up().up()).getBlock() != Blocks.AIR;

        return bl;
    }

    @Override
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        String controllerName = animationEvent.getController().getName();
        switch (controllerName) {
            case "eyes": {
                if (this.getCurrentAction() == SexAction.NULL && this.getCurrentAction().autoBlink) {
                    this.playAnimation("animation.ellie.eyes", true, animationEvent);
                } else {
                    this.playAnimation("animation.ellie.null", true, animationEvent);
                }
                break;
            }
            case "movement": {
                if (this.getCurrentAction() != SexAction.NULL) {
                    this.playAnimation("animation.ellie.null", true, animationEvent);
                } else if (this.playerRiding) {
                    this.playAnimation("animation.ellie.ride", true, animationEvent);
                } else {
                    if (this.movementController.getCurrentAnimation() != null && this.movementController.getCurrentAnimation().animationName.contains("fly") && this.playerOnGround) {
                        this.unusedFlag = !this.unusedFlag;
                    }
                    if (!this.playerOnGround) {
                        this.playAnimation("animation.ellie.fly" + (this.unusedFlag ? "2" : ""), true, animationEvent);
                    } else if (Math.abs(this.playerMovementDirection.x) + Math.abs(this.playerMovementDirection.y) > 0.0f) {
                        if (this.playerSprinting) {
                            this.movementController.setAnimationSpeed(1.5);
                            this.playAnimation(this.hasClearHeadroom() ? "animation.ellie.crouchwalk" : "animation.ellie.run", true, animationEvent);
                        } else if (this.playerMovementDirection.y >= -0.1f) {
                            this.movementController.setAnimationSpeed(2.0);
                            this.playAnimation(this.hasClearHeadroom() ? "animation.ellie.crouchwalk" : "animation.ellie.fastwalk", true, animationEvent);
                        } else {
                            this.movementController.setAnimationSpeed(1.5);
                            this.playAnimation(this.hasClearHeadroom() ? "animation.ellie.crouchwalk" : "animation.ellie.backwards_walk", true, animationEvent);
                        }
                    } else {
                        this.playAnimation(this.hasClearHeadroom() ? "animation.ellie.crouchidle" : "animation.ellie.idle", true, animationEvent);
                    }
                }
                break;
            }
            case "action": {
                switch (this.getCurrentAction()) {
                    case NULL: {
                        this.playAnimation("animation.ellie.null", true, animationEvent);
                        break;
                    }
                    case STRIP: {
                        this.playAnimation("animation.ellie.strip", false, animationEvent);
                        break;
                    }
                    case DASH: {
                        this.playAnimation("animation.ellie.dash", false, animationEvent);
                        break;
                    }
                    case HUG: {
                        this.playAnimation("animation.ellie.hug", false, animationEvent);
                        break;
                    }
                    case HUGIDLE: {
                        this.playAnimation("animation.ellie.hugidle", true, animationEvent);
                        break;
                    }
                    case HUGSELECTED: {
                        this.playAnimation("animation.ellie.hugselected", false, animationEvent);
                        break;
                    }
                    case SITDOWN: {
                        this.playAnimation("animation.ellie.sitdown", false, animationEvent);
                        break;
                    }
                    case SITDOWNIDLE: {
                        this.playAnimation("animation.ellie.sitdownidle", true, animationEvent);
                        break;
                    }
                    case COWGIRLSTART: {
                        this.playAnimation("animation.ellie.cowgirlstart", false, animationEvent);
                        break;
                    }
                    case COWGIRLSLOW: {
                        this.playAnimation("animation.ellie.cowgirlslow2", true, animationEvent);
                        break;
                    }
                    case COWGIRLFAST: {
                        this.playAnimation("animation.ellie.cowgirlfast", true, animationEvent);
                        break;
                    }
                    case COWGIRLCUM: {
                        this.playAnimation("animation.ellie.cowgirlcum", true, animationEvent);
                        break;
                    }
                    case ATTACK: {
                        this.playAnimation("animation.ellie.attack" + this.attackTransformVariant, false, animationEvent);
                        break;
                    }
                    case BOW: {
                        this.playAnimation("animation.ellie.bowcharge", false, animationEvent);
                        break;
                    }
                    case RIDE: {
                        this.playAnimation("animation.ellie.ride", true, animationEvent);
                        break;
                    }
                    case SIT: {
                        this.playAnimation("animation.ellie.sit", true, animationEvent);
                        break;
                    }
                    case THROW_PEARL: {
                        this.playAnimation("animation.ellie.throwpearl", false, animationEvent);
                        break;
                    }
                    case DOWNED: {
                        this.playAnimation("animation.ellie.downed", true, animationEvent);
                        break;
                    }
                    case MISSIONARY_START: {
                        this.playAnimation("animation.ellie.missionary_start", false, animationEvent);
                        break;
                    }
                    case MISSIONARY_SLOW: {
                        this.playAnimation("animation.ellie.missionary_slow", true, animationEvent);
                        break;
                    }
                    case MISSIONARY_FAST: {
                        this.playAnimation("animation.ellie.missionary_fast", true, animationEvent);
                        break;
                    }
                    case MISSIONARY_CUM: {
                        this.playAnimation("animation.ellie.missionary_cum", false, animationEvent);
                        break;
                    }
                    case CARRY_INTRO: {
                        this.playAnimation("animation.ellie.carry_intro", false, animationEvent);
                        break;
                    }
                    case CARRY_SLOW: {
                        this.playAnimation("animation.ellie.carry_slow" + this.randomVariantIndex, true, animationEvent);
                        break;
                    }
                    case CARRY_FAST: {
                        this.playAnimation("animation.ellie.carry_fast", true, animationEvent);
                        break;
                    }
                    case CARRY_CUM: {
                        this.playAnimation("animation.ellie.carry_cum", true, animationEvent);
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
                case "dashMSG1": {
                    EntityPlayer entityPlayer = this.world.getClosestPlayerToEntity(this, 15.0);
                    if (entityPlayer != null) {
                        Vec3d vec3d = this.getPositionVector().subtract(entityPlayer.getPositionVector());
                        float f = (float)Math.atan2(vec3d.z, vec3d.x) * 57.29578f;
                        this.rotationYaw = f;
                        this.rotationYawHead = f;
                        this.renderYawOffset = f;
                    }
                    break;
                }
                case "dashReady": {
                    if (this.isClosestPlayerLocal()) {
                        break;
                    }
                    break;
                }
                case "dashDone": {
                    this.setCurrentAction(SexAction.HUG);
                    EntityPlayer entityPlayer = this.world.getClosestPlayerToEntity(this, 15.0);
                    if (entityPlayer != null) {
                        float f = entityPlayer.rotationYaw;
                        this.rotationYaw = f;
                        this.rotationYawHead = f;
                        this.renderYawOffset = f;
                    }
                    break;
                }
                case "hugMSG1": {
                    EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                    if (entityPlayerSP.getPersistentID().equals(this.getPartnerUuid()) || entityPlayerSP.getUniqueID().equals(this.getPartnerUuid())) {
                        ModNetwork.network.sendToServer(new TeleportPlayerPacket(entityPlayerSP.getUniqueID().toString(), entityPlayerSP.getPositionVector(), entityPlayerSP.rotationYaw - 80.0f, entityPlayerSP.rotationPitch));
                    }
                    break;
                }
                case "hugMSG2": {
                    this.sayChatMessage("Hmm...");
                    this.playSoundAt(ModSounds.GIRLS_ELLIE_HMPH[3], 3.0f);
                    break;
                }
                case "hugMSG3": {
                    this.sayChatMessage("Hey!");
                    this.playSoundAt(ModSounds.GIRLS_ELLIE_AHH[2], 3.0f);
                    break;
                }
                case "hugMSG4": {
                    this.sayChatMessage(I18n.format("ellie.dialogue.mommyhorny"));
                    this.playSoundAt(ModSounds.GIRLS_ELLIE_GIGGLE[0], 3.0f);
                    break;
                }
                case "hugMSG5": {
                    this.sayChatMessage(I18n.format("ellie.dialogue.whattodo"));
                    this.playSoundAt(ModSounds.GIRLS_ELLIE_HUH[1], 3.0f);
                    break;
                }
                case "hugDone": {
                    EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                    if (entityPlayerSP.getPersistentID().equals(this.getPartnerUuid())) {
                        this.setCurrentAction(SexAction.HUGIDLE);
                        this.openSexActionMenu(entityPlayerSP);
                    }
                    break;
                }
                case "hugselectedMSG1": {
                    this.sayChatMessage(I18n.format("ellie.dialogue.iknow"));
                    this.playSoundAt(ModSounds.GIRLS_ELLIE_MMM[0], 3.0f);
                    break;
                }
                case "hugselectedMSG2": {
                    this.sayChatMessage(I18n.format("ellie.dialogue.followmedarling"));
                    this.playSoundAt(ModSounds.GIRLS_ELLIE_GIGGLE[3], 3.0f);
                    break;
                }
                case "hugselectedDone": {
                    if (this.isClosestPlayerLocal()) {
                        Vec3d vec3d = this.getPositionVector();
                        vec3d = vec3d.add(-Math.sin((double)(this.rotationYaw + 90.0f) * (Math.PI / 180.0)) * -0.7803125f, 0.0, Math.cos((double)(this.rotationYaw + 90.0f) * (Math.PI / 180.0)) * -0.7803125f);
                        vec3d = vec3d.add(-Math.sin((double)this.rotationYaw * (Math.PI / 180.0)) * 0.5296875f, 0.0, Math.cos((double)this.rotationYaw * (Math.PI / 180.0)) * 0.5296875f);
                        String string = vec3d.x + "f" + vec3d.y + "f" + vec3d.z + "f";
                        ModNetwork.network.sendToServer(new ChangeDataParameterPacket(this.getGirlUuid(), "targetPos", string));
                        this.endInteraction();
                        ModNetwork.network.sendToServer(new SendGirlToSexPacket(this.getGirlUuid()));
                        this.setCurrentAction(SexAction.NULL);
                    }
                    break;
                }
                case "sitdownMSG1": {
                    this.playSoundAt(ModSounds.GIRLS_ELLIE_GIGGLE[3], 3.0f);
                    if (this.isClosestPlayerLocal()) {
                        this.sayChatMessage(I18n.format("ellie.dialogue.cometomommy"));
                    }
                    break;
                }
                case "sitdownDone": {
                    if (this.isOwnedByLocalPlayer()) {
                        this.setCurrentAction(SexAction.SITDOWNIDLE);
                        this.openSexActionMenu(this.world.getPlayerEntityByUUID(this.getOwnerUuid()));
                    }
                    break;
                }
                case "missionary_startDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.setCurrentAction(SexAction.MISSIONARY_SLOW);
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "cowgirlStartMSG0": {
                    this.playSoundAt(ModSounds.GIRLS_ELLIE_GIGGLE[4], 3.0f);
                    break;
                }
                case "cowgirlStartMSG1": {
                    if (this.isClosestPlayerLocal()) {
                        this.displayChatLocally(I18n.format("ellie.dialogue.like"));
                        HornyMeterHudOverlay.reset();
                    }
                    break;
                }
                case "cowgirlStartMSG2": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ELLIE_AHH), 3.0f);
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.75f);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "cowgirlStartDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.setCurrentAction(SexAction.COWGIRLSLOW);
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "cowgirlfastMSG1": {
                    if (this.moanToggle) {
                        this.moanToggle = false;
                    } else {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ELLIE_AHH), 3.0f);
                    }
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.75f);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04);
                    }
                    break;
                }
                case "cowgirlfastReady": {
                    if (this.isLocalPlayerPartner()) {
                        if (!AnimationInputLock.sneaking) {
                            this.setCurrentAction(SexAction.COWGIRLSLOW);
                        } else if (ModConstants.RANDOM.nextInt(4) != 1) {
                            this.actionController.clearAnimationCache();
                        }
                    }
                    break;
                }
                case "cowgirlfastdomMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.75f);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.2);
                    }
                    break;
                }
                case "cowgirlcumMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ELLIE_AHH), 3.0f);
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.75f);
                    break;
                }
                case "cowgirlcumMSG2": {
                    this.playSoundAt(ModSounds.GIRLS_ELLIE_MOAN[5], 3.0f);
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.75f);
                    break;
                }
                case "cowgirlcumMSG3": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.75f);
                    break;
                }
                case "cowgirlcumMSG4": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.hide();
                    }
                    break;
                }
                case "cowgirlcumMSG5":
                case "missionary_cumMSG2": {
                    this.playSoundAt(ModSounds.GIRLS_ELLIE_GIGGLE[4], 3.0f);
                    if (this.isLocalPlayerPartner()) {
                        this.displayChatLocally(I18n.format("ellie.dialogue.goodboy"));
                    }
                    break;
                }
                case "cowgirlcumMSG6": {
                    if (this.isLocalPlayerPartner()) {
                        ScreenWipeTransitionOverlay.start();
                    }
                    break;
                }
                case "missionary_cumDone":
                case "cowgirlcumDone":
                case "carry_cumDone": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.reset();
                        this.endInteraction();
                    }
                    break;
                }
                case "attackDone": {
                    if (++this.attackTransformVariant == 3) {
                        this.attackTransformVariant = 0;
                    }
                    break;
                }
                case "pearl": {
                    ModNetwork.network.sendToServer(new SendCompanionHomePacket(this.getGirlUuid()));
                    break;
                }
                case "openSexUi": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "missionary_slowMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING));
                    if (this.getRNG().nextBoolean() && this.getRNG().nextBoolean()) {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ELLIE_MOAN), 3.0f);
                    } else {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ELLIE_AHH), 3.0f);
                    }
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "missionary_fastMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING));
                    if (this.getRNG().nextBoolean() || this.getRNG().nextBoolean()) {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ELLIE_MOAN), 3.0f);
                    } else {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ELLIE_AHH), 3.0f);
                    }
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.05);
                    }
                    break;
                }
                case "missionary_fastDone": {
                    if (this.isLocalPlayerPartner()) {
                        if (AnimationInputLock.sneaking) {
                            this.setCurrentAction(SexAction.MISSIONARY_FAST);
                        } else {
                            this.setCurrentAction(SexAction.MISSIONARY_SLOW);
                        }
                    }
                    break;
                }
                case "bedRustle": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING));
                    this.playSoundAt(ModSounds.MISC_BEDRUSTLE[0]);
                    break;
                }
                case "bedRustle1": {
                    this.playSoundAt(ModSounds.MISC_BEDRUSTLE[1]);
                    break;
                }
                case "missionary_cumMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ELLIE_AHH), 3.0f);
                    break;
                }
                case "carry_introMSG1": {
                    this.displayChatLocally("I'm hungry..");
                    this.playRandomSoundAt(ModSounds.GIRLS_ELLIE_HMPH, 6.0f);
                    break;
                }
                case "carry_introMSG2": {
                    this.displayChatLocally("heh~");
                    this.playSoundAt(ModSounds.GIRLS_ELLIE_GIGGLE[3], 6.0f);
                    break;
                }
                case "lipsound": {
                    this.playRandomSound(ModSounds.GIRLS_ALLIE_LIPSOUND);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "cum": {
                    this.playRandomSoundAt(ModSounds.MISC_INSERTS, 6.0f);
                    this.playRandomSound(ModSounds.MISC_POUNDING);
                    break;
                }
                case "pound": {
                    this.playRandomSound(ModSounds.MISC_POUNDING);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04);
                    }
                    break;
                }
                case "carry_slowDone": {
                    int i = this.randomVariantIndex;
                    do {
                        this.randomVariantIndex = this.getRNG().nextInt(4) + 1;
                    } while (this.randomVariantIndex == i);
                    break;
                }
                case "carry_fastDone": {
                    if (this.isLocalPlayerPartner() && !AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.CARRY_SLOW);
                    }
                    break;
                }
                case "sexUI": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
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

