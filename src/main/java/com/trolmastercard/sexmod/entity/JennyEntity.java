/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.fml.common.network.simpleimpl.IMessage
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.HornyPotion;
import com.trolmastercard.sexmod.entity.ISexPreparableGirl;
import com.trolmastercard.sexmod.entity.ISexReadyGirl;
import com.trolmastercard.sexmod.entity.NpcGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.entity.ai.ToggleableWatchClosestAI;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.network.SetPlayerMovementPacket;
import com.trolmastercard.sexmod.network.SendGirlToSexPacket;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.VectorUtil;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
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
public class JennyEntity
extends NpcGirlEntity
implements ISexReadyGirl,
ISexPreparableGirl {
    public boolean walkingToBed = false;
    public boolean walkingToPlayer = false;
    public boolean waitingForPlayerArrival = false;
    public static final DataParameter<Boolean> HORNY = EntityDataManager.createKey(GirlEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(118);
    int walkToPlayerTicks = 0;
    int walkToBedTicks = 0;
    boolean usingSoftDoggyFast = false;
    int poundCounter = 0;
    boolean paizuriCameraSet = false;

    public JennyEntity(World world) {
        super(world);
        this.setSize(0.49f, 1.95f);
        this.heldItemRotationX = 140;
        this.attackItemRotationX = 50;
        this.bowItemRotationX = 140;
        this.attackItemOffset = new Vec3d(0.0, -0.029999997854232782, -0.2);
    }

    public static JennyEntity createSummonedJenny(World world) {
        JennyEntity jennyEntity = new JennyEntity(world);
        jennyEntity.legacyFlag = true;
        return jennyEntity;
    }

    @Override
    public String getCharacterName() {
        return "Jenny";
    }

    @Override
    public float getNameplateOffset() {
        return -0.2f;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.syncedData.register(HORNY, false);
    }

    @Override
    public void onNewHomeSet() {
        this.displayChatLocally("Alright, this is my new Home~");
        this.playSoundAt(ModSounds.GIRLS_JENNY_HAPPYOH[1]);
    }

    @Override
    public float getEyeHeight() {
        return 1.64f;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_SIGH);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return null;
    }

    @Override
    public void updateAITasks() {
        super.updateAITasks();
        EntityPlayer entityPlayer = this.world.getClosestPlayerToEntity(this, 15.0);
        if (this.waitingForPlayerArrival && entityPlayer != null && entityPlayer.getPositionVector().distanceTo(this.getPositionVector()) < 0.5) {
            // the partner arrived: start the doggy scene
            this.waitingForPlayerArrival = false;
            this.syncedData.set(GirlEntity.PARTNER_UUID, this.world.getClosestPlayerToEntity(this, 15.0).getPersistentID().toString());
            // BUG (suspected): NPEs if the partner UUID no longer resolves to an online player (getPlayerByUUID returns null)
            EntityPlayerMP entityPlayerMP = (EntityPlayerMP)this.getServer().getPlayerList().getPlayerByUUID(this.getPartnerUuid());
            this.syncedData.set(GirlEntity.PARTNER_UUID, entityPlayerMP.getPersistentID().toString());
            entityPlayerMP.setPositionAndUpdate(this.getPositionVector().x, this.getPositionVector().y, this.getPositionVector().z);
            this.stopPlayerNearGirl(entityPlayerMP, false);
            entityPlayerMP.moveRelative(0.0f, 0.0f, 0.0f, 0.0f);
            this.orbitCamera(0.0, 0.0, 0.4, 0.0f, 60.0f);
            this.savedPlayerPosition = null;
            this.setCurrentAction(SexAction.DOGGYSTART);
            ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(false), entityPlayerMP);
        }

        if (this.walkingToBed && (this.getPositionVector().distanceTo(this.getTargetPosition()) < 0.6 || this.walkToBedTicks > 200)) {
            this.walkingToBed = false;
            this.syncedData.set(GirlEntity.SHOULD_BE_AT_TARGET_POS, true);
            this.walkToBedTicks = 0;
            this.noClip = true;
            this.setNoGravity(true);
            this.motionX = 0.0;
            this.motionY = 0.0;
            this.motionZ = 0.0;
            this.setCurrentAction(SexAction.STARTDOGGY);
        } else if (this.walkingToBed) {
            ++this.walkToBedTicks;
            if (this.walkToBedTicks == 60 || this.walkToBedTicks == 120) {
                this.getNavigator().clearPath();
                this.getNavigator().tryMoveToXYZ(this.getTargetPosition().x, this.getTargetPosition().y, this.getTargetPosition().z, 0.35);
            }
        }

        if (this.walkingToPlayer) {
            ++this.walkToPlayerTicks;
            // BUG (suspected): the "reached target" check compares the position Vec3d against the static
            // DataParameter field GirlEntity.TARGET_POSITION, which is never equal — dead check, so Jenny
            // always walks the full 40 ticks instead of stopping early at the target position.
            if (this.getPositionVector().equals(GirlEntity.TARGET_POSITION) || this.walkToPlayerTicks > 40) {
                this.walkingToPlayer = false;
                this.walkToPlayerTicks = 0;
                // BUG (suspected): NPEs if the partner is null or has logged off (getPlayerByUUID returns null)
                this.setSyncedYaw(this.world.getMinecraftServer().getPlayerList().getPlayerByUUID(this.getPartnerUuid()).rotationYaw + 180.0f);
                this.syncedData.set(GirlEntity.SHOULD_BE_AT_TARGET_POS, true);
                this.getNavigator().clearPath();
                if (!this.syncedData.get(HORNY).booleanValue()) {
                    this.setCurrentAction(SexAction.PAYMENT);
                } else {
                    this.handleQueuedAction();
                    return;
                }
            } else {
                this.rotationYaw = this.getSyncedYaw().floatValue();
                this.setTargetPosition(this.getPositionInFrontOfPartner());
                this.setNoGravity(false);
                Vec3d stepPos = MathUtil.stepTowards(this.getPositionVector(), this.getTargetPosition(), 40 - this.walkToPlayerTicks);
                this.setPosition(stepPos.x, stepPos.y, stepPos.z);
            }
        }
    }

    @Override
    public boolean processInteract(EntityPlayer entityPlayer, EnumHand enumHand) {
        if (super.processInteract(entityPlayer, enumHand)) {
            return true;
        }

        if (this.world.isRemote && !this.onPlayerInteract(entityPlayer)) {
            this.displayChatLocally(I18n.format("jenny.dialogue.busy", new Object[0]));
        }

        return true;
    }

    @Override
    public void onUpdate() {
         super.onUpdate();
         if (!this.world.isRemote) {
             this.syncedData.set(HORNY, this.isPotionActive(HornyPotion.HORNY_POTION));
         }

    }

    @Override
    public boolean onPlayerInteract(EntityPlayer entityPlayer) {
         if (this.getPartnerUuid() != null) {
             return false;
         }
         if (this.hasMaster() && !this.syncedData.get(GirlEntity.MASTER).equals(Minecraft.getMinecraft().player.getPersistentID().toString())) {
             return false;
         }

        String[] stringArray = new String[]{
            "action.names.blowjob",
            "action.names.boobjob",
            "action.names.doggy",
            this.syncedData.get(GirlEntity.CURRENT_MODEL) == 1 ? "action.names.strip" : "action.names.dressup"
        };
         if (this.syncedData.get(HORNY).booleanValue()) {
             GirlEntity.openActionMenu(entityPlayer, this, stringArray, true);
             return true;
         }

        GirlEntity.openActionMenu(entityPlayer, this, stringArray, new ItemStack[]{
            new ItemStack(Items.EMERALD, 3),
            new ItemStack(Items.ENDER_PEARL, 2),
            new ItemStack(Items.DIAMOND, 2),
            this.syncedData.get(GirlEntity.CURRENT_MODEL) == 1 ? new ItemStack(Items.GOLD_INGOT, 1) : new ItemStack(Items.AIR, 0)
        }, true);
        return true;
    }

    @Override
    public void onActionMenuClick(String action, UUID uuid) {
        super.onActionMenuClick(action, uuid);
        if ("action.names.blowjob".equals(action)) {
            this.sendDataParameterChange("animationFollowUp", "blowjob");
            this.startInteraction(true, uuid);
        } else if ("action.names.boobjob".equals(action)) {
            this.sendDataParameterChange("animationFollowUp", "boobjob");
            this.startInteraction(true, uuid);
        } else if ("action.names.doggy".equals(action)) {
            this.sendDataParameterChange("animationFollowUp", "doggy");
            this.startInteraction(true, uuid);
        } else if ("action.names.strip".equals(action)) {
            this.sendDataParameterChange("animationFollowUp", "strip");
            this.startInteraction(true, uuid);
        } else if ("action.names.dressup".equals(action)) {
            this.setCurrentAction(SexAction.STRIP);
        }
    }

    protected void startInteraction(boolean bl, UUID uUID) {
        super.startInteraction(bl, true, uUID);
        AnimationInputLock.setInputEnabled(false);
    }

    @Override
    public void prepareForSex() {
        BlockPos blockPos = this.findNearestBlock(this.getPosition());
        if (blockPos == null) {
            this.playSoundAt(ModSounds.GIRLS_JENNY_HMPH[2]);
            this.displayChatLocally(I18n.format("jenny.dialogue.nobedinsight", new Object[0]));
            return;
        }

        this.tasks.removeTask(this.wanderAI);
        this.tasks.removeTask(this.watchClosestAI);
        Vec3d vec3d = new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        int[] nArray = new int[]{0, 180, -90, 90};
        Vec3d[][] vec3dArrayArray = new Vec3d[][]{{new Vec3d(0.5, 0.0, -0.5), new Vec3d(0.0, 0.0, -1.0)}, {new Vec3d(0.5, 0.0, 1.5), new Vec3d(0.0, 0.0, 1.0)}, {new Vec3d(-0.5, 0.0, 0.5), new Vec3d(-1.0, 0.0, 0.0)}, {new Vec3d(1.5, 0.0, 0.5), new Vec3d(1.0, 0.0, 0.0)}};
        int n = -1;
        for (int i = 0; i < vec3dArrayArray.length; ++i) {
            Vec3d vec3d2 = vec3d.add(vec3dArrayArray[i][1]);
            if (this.world.getBlockState(new BlockPos(vec3d2.x, vec3d2.y, vec3d2.z)).getBlock() != Blocks.AIR) {
                continue;
            }

            if (n == -1) {
                n = i;
                continue;
            }

            // keep the side that is closer to the girl
            double d = this.getPosition().distanceSq(vec3d.add(vec3dArrayArray[n][0]).x, vec3d.add(vec3dArrayArray[n][0]).y, vec3d.add(vec3dArrayArray[n][0]).z);
            double d2 = this.getPosition().distanceSq(vec3d.add(vec3dArrayArray[i][0]).x, vec3d.add(vec3dArrayArray[i][0]).y, vec3d.add(vec3dArrayArray[i][0]).z);
            if (d2 < d) {
                n = i;
            }
        }

        if (n == -1) {
            this.playSoundAt(ModSounds.GIRLS_JENNY_HMPH[2]);
            this.displayChatLocally(I18n.format("jenny.dialogue.bedobscured", new Object[0]));
            return;
        }

        Vec3d vec3d3 = vec3d.add(vec3dArrayArray[n][0]);
        this.setShouldBeAtTargetPos(false);
        this.setSyncedYaw(nArray[n]);
        this.setTargetPosition(new Vec3d(vec3d3.x, vec3d3.y, vec3d3.z));
        this.cameraYaw = this.getSyncedYaw().floatValue();
        this.getNavigator().clearPath();
        this.getNavigator().tryMoveToXYZ(vec3d3.x, vec3d3.y, vec3d3.z, 0.35);
        this.walkingToBed = true;
        this.walkToBedTicks = 0;
    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        SexAction sexAction2 = this.getCurrentAction();
        // while (or right after) a cum animation, don't allow switching back to the slow/fast variants
        if (sexAction2 == SexAction.DOGGYCUM && (sexAction == SexAction.DOGGYSLOW || sexAction == SexAction.DOGGYFAST)) {
            return;
        }

        if (sexAction2 == SexAction.CUMBLOWJOB && (sexAction == SexAction.THRUSTBLOWJOB || sexAction == SexAction.SUCKBLOWJOB)) {
            return;
        }

        if (sexAction2 == SexAction.PAIZURI_CUM && (sexAction == SexAction.PAIZURI_SLOW || sexAction == SexAction.PAIZURI_FAST)) {
            return;
        }

        super.setCurrentAction(sexAction);
        if (sexAction2 != SexAction.STARTBLOWJOB && sexAction2 != SexAction.PAIZURI_START) {
            return;
        }

        // nudge the partner into position when the interaction starts
        UUID uUID = this.getPartnerUuid();
         if (uUID == null) {
             return;
         }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             return;
         }

        Vec3d vec3d = VectorUtil.rotateYaw(new Vec3d(0.0, 0.0, 0.2), this.getSyncedYaw().floatValue() + 180.0f);
        entityPlayer.setPositionAndUpdate(entityPlayer.posX + vec3d.x, entityPlayer.posY, entityPlayer.posZ + vec3d.z);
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
                    this.orbitCamera(0.0, 0.0, 0.2f, 0.0f, 70.0f);
                }
                return SexAction.PAIZURI_FAST;
            }
        }
        return null;
    }

    @Override
    public void getReadyForSex() {
        this.walkingToPlayer = true;
    }

    @Override
    public void resetAiTasks() {
        this.wanderAI = new EntityAIWanderAvoidWater(this, 0.35);
        this.watchClosestAI = new ToggleableWatchClosestAI(this, EntityPlayer.class, 3.0f, 1.0f);
        this.tasks.addTask(5, this.watchClosestAI);
        this.tasks.addTask(5, this.wanderAI);
    }

    @Override
    protected void handleQueuedAction() {
        String s = (String)this.syncedData.get(GirlEntity.QUEUED_ACTION);
        switch (s) {
            case "strip": {
                this.resetGirl();
                this.setCurrentAction(SexAction.STRIP);
                break;
            }
            case "blowjob": {
                this.setCurrentAction(SexAction.STARTBLOWJOB);
                break;
            }
            case "boobjob": {
                this.setCurrentAction(SexAction.PAIZURI_START);
                break;
            }
            case "doggy": {
                this.endInteraction();
                if (this.world.isRemote) {
                    ModNetwork.network.sendToServer((IMessage)new SendGirlToSexPacket(this.getGirlUuid()));
                } else {
                    this.resetGirl();
                    this.prepareForSex();
                }
                break;
            }
        }

        this.syncedData.set(GirlEntity.QUEUED_ACTION, "");
    }

    @Override
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        if (this.world instanceof com.trolmastercard.sexmod.network.DummyWorldClient) {
            return null;
        }
        String controllerName = animationEvent.getController().getName();
        switch (controllerName) {
            case "eyes": {
                if (this.getCurrentAction() == SexAction.NULL && this.getCurrentAction().autoBlink) {
                    this.playAnimation("animation.jenny.fhappy", true, animationEvent);
                } else {
                    this.playAnimation("animation.jenny.null", true, animationEvent);
                }
                break;
            }
            case "movement": {
                if (this.getCurrentAction() != SexAction.NULL && this.getCurrentAction() != null) {
                    this.playAnimation("animation.jenny.null", true, animationEvent);
                    break;
                }
                if (this.isRiding()) {
                    this.playAnimation("animation.jenny.sit", true, animationEvent);
                    break;
                }
                if (Math.abs(this.prevPosX - this.posX) + Math.abs(this.prevPosZ - this.posZ) > 0.0) {
                    switch (this.getMovementState()) {
                        case RUN: {
                            this.playAnimation("animation.jenny.run", true, animationEvent);
                            break;
                        }
                        case FAST_WALK: {
                            this.playAnimation("animation.jenny.fastwalk", true, animationEvent);
                            break;
                        }
                        case WALK: {
                            this.playAnimation("animation.jenny.walk", true, animationEvent);
                            break;
                        }
                    }
                    this.rotationYaw = this.rotationYawHead;
                } else {
                    this.playAnimation("animation.jenny.idle", true, animationEvent);
                }
                break;
            }
            case "action": {
                switch (this.getCurrentAction()) {
                    case SUCKBLOWJOB: {
                        this.playAnimation("animation.jenny.blowjobsuck", true, animationEvent);
                        break;
                    }
                    case DOGGYSLOW: {
                        this.playAnimation("animation.jenny.doggyslow", true, animationEvent);
                        break;
                    }
                    case PAIZURI_SLOW: {
                        this.playAnimation("animation.jenny.paizuri_slow", true, animationEvent);
                        break;
                    }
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
                    case PAIZURI_FAST: {
                        this.playAnimation("animation.jenny.paizuri_fast", true, animationEvent);
                        break;
                    }
                    case PAIZURI_CUM: {
                        this.playAnimation("animation.jenny.paizuri_cum", false, animationEvent);
                        break;
                    }
                    case WAVE: {
                        this.playAnimation("animation.jenny.wave", true, animationEvent);
                        break;
                    }
                    case WAVE_IDLE: {
                        this.playAnimation("animation.jenny.wave_idle", true, animationEvent);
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
                case "attackSound": {
                    this.playSoundAt(net.minecraft.init.SoundEvents.ENTITY_PLAYER_ATTACK_STRONG);
                    break;
                }
                case "attackDone": {
                    this.setCurrentAction(SexAction.NULL);
                    if (++this.attackTransformVariant == 3) {
                        this.attackTransformVariant = 0;
                    }
                    break;
                }
                case "becomeNude": {
                    if (this.isClosestPlayerLocal()) {
                        this.sendDataParameterChange("currentModel", (int)this.syncedData.get(GirlEntity.CURRENT_MODEL) == 1 ? "0" : "1");
                    }
                    break;
                }
                case "stripDone": {
                    if (!((String)this.syncedData.get(GirlEntity.QUEUED_ACTION)).equals("boobjob")) {
                        this.endInteraction();
                    }
                    this.handleQueuedAction();
                    break;
                }
                case "stripMSG1": {
                    this.sayChatMessage(I18n.format("jenny.dialogue.hihi"));
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_GIGGLE));
                    break;
                }
                case "paymentMSG1": {
                    this.sayChatMessage(I18n.format("jenny.dialogue.huh"));
                    this.playSoundAt(ModSounds.GIRLS_JENNY_HUH[1]);
                    break;
                }
                case "paymentMSG2": {
                    this.playSoundAt(ModSounds.MISC_PLOB[0], 0.5f);
                    String chatPrefix = "<" + Minecraft.getMinecraft().player.getName() + "> ";
                    String queuedAction = (String)this.syncedData.get(GirlEntity.QUEUED_ACTION);
                    switch (queuedAction) {
                        case "strip": {
                            this.sendChatMessage(chatPrefix + I18n.format("jenny.dialogue.showBobsandveganapls"), true);
                            break;
                        }
                        case "blowjob": {
                            this.sendChatMessage(chatPrefix + I18n.format("jenny.dialogue.giveblowjob"), true);
                            break;
                        }
                        case "doggy": {
                            this.sendChatMessage(chatPrefix + I18n.format("jenny.dialogue.givesex"), true);
                            break;
                        }
                        case "boobjob": {
                            this.sendChatMessage(chatPrefix + I18n.format("jenny.dialogue.givebooba"), true);
                            break;
                        }
                        default: {
                            this.sendChatMessage(chatPrefix + "sex pls", true);
                        }
                    }
                    break;
                }
                case "paymentMSG3": {
                    this.sayChatMessage(I18n.format("jenny.dialogue.hehe"));
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_GIGGLE));
                    break;
                }
                case "sexUiOn": {
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "paymentMSG4": {
                    this.playSoundAt(ModSounds.MISC_PLOB[0], 0.25f);
                    break;
                }
                case "paymentDone": {
                    this.handleQueuedAction();
                    break;
                }
                case "bjiMSG1": {
                    this.sayChatMessage(I18n.format("jenny.dialogue.blowjobtext1"));
                    this.playSoundAt(ModSounds.GIRLS_JENNY_MMM[8]);
                    this.cameraYaw = this.rotationYaw + 180.0f;
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.reset();
                    }
                    break;
                }
                case "bjiMSG2": {
                    this.sayChatMessage(I18n.format("jenny.dialogue.blowjobtext2"));
                    this.playSoundAt(ModSounds.GIRLS_JENNY_LIGHTBREATHING[8]);
                    break;
                }
                case "bjiMSG3": {
                    this.sayChatMessage(I18n.format("jenny.dialogue.blowjobtext3"));
                    this.playSoundAt(ModSounds.GIRLS_JENNY_AFTERSESSIONMOAN[0]);
                    break;
                }
                case "bjiMSG4": {
                    this.playSoundAt(ModSounds.MISC_BELLJINGLE[0]);
                    break;
                }
                case "bjiMSG5": {
                    this.sayChatMessage(I18n.format("jenny.dialogue.blowjobtext4"));
                    this.playSoundAt(ModSounds.GIRLS_JENNY_HMPH[1], 0.5f);
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.reset();
                    }
                    break;
                }
                case "bjiMSG6": {
                    this.sayChatMessage(I18n.format("jenny.dialogue.blowjobtext5"));
                    this.playSoundAt(ModSounds.GIRLS_JENNY_LIGHTBREATHING[8]);
                    break;
                }
                case "bjiMSG7": {
                    this.sayChatMessage(I18n.format("jenny.dialogue.blowjobtext6"));
                    this.playSoundAt(ModSounds.GIRLS_JENNY_GIGGLE[4]);
                    break;
                }
                case "bjiMSG8": {
                    this.sendChatMessage("<" + Minecraft.getMinecraft().player.getName() + "> " + I18n.format("jenny.dialogue.blowjobtext7"), true);
                    this.playSoundAt(ModSounds.MISC_PLOB[0], 0.5f);
                    break;
                }
                case "bjiMSG9": {
                    this.sayChatMessage(I18n.format("jenny.dialogue.blowjobtext8"));
                    this.playSoundAt(ModSounds.GIRLS_JENNY_GIGGLE[2]);
                    break;
                }
                case "bjiMSG10": {
                    if (this.isLocalPlayerPartner()) {
                        this.orbitCamera(-0.65, -0.8, -0.25, 60.0f, -3.0f);
                    }
                    break;
                }
                case "bjiMSG11": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.resetAnimationControllers();
                    }
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_LIPSOUND));
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "bjiMSG12": {
                    if (com.trolmastercard.sexmod.ModConstants.RANDOM.nextInt(5) == 0) {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_BJMOAN));
                    }
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_LIPSOUND));
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "bjtMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_MMM));
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_LIPSOUND));
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.addProgress(0.04);
                    }
                    break;
                }
                case "bjiDone": {
                    this.setCurrentAction(SexAction.SUCKBLOWJOB);
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.show();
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
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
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
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.hide();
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
                        com.trolmastercard.sexmod.client.gui.ScreenWipeTransitionOverlay.start();
                    }
                    break;
                }
                case "bjcDone":
                case "paizuri_cumDone":
                case "doggyCumDone": {
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.reset();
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
                    this.displayChatLocally(I18n.format("jenny.dialogue.doggytext1"));
                    this.playSoundAt(ModSounds.GIRLS_JENNY_LIGHTBREATHING[9]);
                    break;
                }
                case "doggyGoOnBedMSG3": {
                    this.displayChatLocally(I18n.format("jenny.dialogue.doggytext2"));
                    this.playSoundAt(ModSounds.GIRLS_JENNY_GIGGLE[0]);
                    break;
                }
                case "doggyGoOnBedMSG4": {
                    this.playSoundAt(ModSounds.MISC_SLAP[0], 0.75f);
                    break;
                }
                case "doggyGoOnBedDone": {
                    ModNetwork.network.sendToServer(new com.trolmastercard.sexmod.network.SetPlayerForGirlPacket(this.getGirlUuid(), Minecraft.getMinecraft().player.getPersistentID()));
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
                    this.playSoundAt(ModSounds.MISC_BEDRUSTLE[1], 0.5f);
                    break;
                }
                case "doggystartMSG4": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_SMALLINSERTS));
                    this.playSoundAt(ModSounds.GIRLS_JENNY_MMM[1]);
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.reset();
                    }
                    break;
                }
                case "doggystartMSG5": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.33f);
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_MOAN));
                    break;
                }
                case "doggystartDone": {
                    this.setCurrentAction(SexAction.DOGGYSLOW);
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "doggyslowMSG1": {
                    this.usingSoftDoggyFast = false;
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.33f);
                    if (com.trolmastercard.sexmod.ModConstants.RANDOM.nextInt(4) == 0) {
                        if (com.trolmastercard.sexmod.ModConstants.RANDOM.nextInt(2) == 0) {
                            this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_MMM));
                        } else {
                            this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_MOAN));
                        }
                    } else {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_HEAVYBREATHING));
                    }
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.addProgress(0.00666);
                    }
                    break;
                }
                case "doggyslowMSG2": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_LIGHTBREATHING), 0.5f);
                    break;
                }
                case "doggyfastMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.75f);
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.addProgress(0.02);
                    }
                    ++this.poundCounter;
                    if (this.poundCounter % 2 == 0) {
                        if (com.trolmastercard.sexmod.ModConstants.RANDOM.nextInt(2) == 0) {
                            this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_MOAN));
                        } else {
                            this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_HEAVYBREATHING));
                        }
                    } else {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_JENNY_AHH));
                    }
                    break;
                }
                case "doggyfastDone": {
                    this.usingSoftDoggyFast = false;
                    this.setCurrentAction(SexAction.DOGGYSLOW);
                    break;
                }
                case "doggycumMSG1": {
                    this.playSoundAt(ModSounds.MISC_CUMINFLATION[0], 2.0f);
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 2.0f);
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
                    ModNetwork.network.sendToServer(new com.trolmastercard.sexmod.network.SendCompanionHomePacket(this.getGirlUuid()));
                    break;
                }
                case "boobjob_camera": {
                    UUID uUID = Minecraft.getMinecraft().player.getPersistentID();
                    if (uUID.equals(this.world.getClosestPlayerToEntity(this.getSelf(), 2.0).getPersistentID())) {
                        this.cameraYaw = this.world.getPlayerEntityByUUID(uUID).rotationYaw;
                        this.setPartnerUuid(uUID);
                        if (!this.paizuriCameraSet) {
                            this.paizuriCameraSet = true;
                            this.orbitCamera(-0.7, -0.6, 0.2, 60.0f, -3.0f);
                        }
                    }
                    break;
                }
                case "paizuri_startDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.setCurrentAction(SexAction.PAIZURI_SLOW);
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.reset();
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.show();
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
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.addProgress(0.04);
                    }
                    break;
                }
                case "paizuriSlowMSG1":
                case "paizuriStartMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING));
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "paizuri_fastDone": {
                    this.setCurrentAction(SexAction.PAIZURI_SLOW);
                    if (this.isLocalPlayerPartner() && !this.paizuriCameraSet) {
                        this.paizuriCameraSet = true;
                        this.orbitCamera(-0.7, -0.6, 0.2, 60.0f, -3.0f);
                    }
                    break;
                }
                case "paizuri_startStep": {
                    net.minecraft.block.state.IBlockState blockState = this.world.getBlockState(this.getPosition().subtract(new net.minecraft.util.math.Vec3i(0, 1, 0)));
                    this.playSoundAt(blockState.getBlock().getSoundType().getStepSound());
                    break;
                }
                case "paizuri_cumStart": {
                    if (this.isLocalPlayerPartner() && !this.paizuriCameraSet) {
                        this.orbitCamera(-0.7, -0.6, 0.2, 60.0f, -3.0f);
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

