/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.fml.common.network.simpleimpl.IMessage
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay;
import com.trolmastercard.sexmod.client.gui.ScreenWipeTransitionOverlay;
import com.trolmastercard.sexmod.entity.HornyPotion;
import com.trolmastercard.sexmod.entity.ISexReadyGirl;
import com.trolmastercard.sexmod.entity.NpcGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModLootTables;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.network.SendCompanionHomePacket;
import com.trolmastercard.sexmod.network.SetPlayerMovementPacket;
import com.trolmastercard.sexmod.util.VectorUtil;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;

public class EllieEntity
extends NpcGirlEntity
implements ISexReadyGirl {
    static final float PLAYER_SEARCH_RANGE = 10.0f;
    static final int DASH_DURATION_TICKS = 16;
    static final int BED_SEARCH_DELAY_TICKS = 79;
    static final int SITDOWN_IDLE_DELAY_TICKS = 109;
    static final int HUG_DURATION_TICKS = 150;
    static final int SEX_START_DELAY_TICKS = 20;
    static final int CARRY_INTRO_DURATION_TICKS = 110;
    static final int BED_SIDE_COUNT = 4;
    int carryTimer = -1;
    boolean actionSelected = false;
    boolean pendingActionMenu = false;
    boolean physicsRestored = false;
    int sexStartDelayTicks = -1;
    int hugTimer = -1;
    int sitdownIdleDelayTicks = -1;
    int bedSearchDelayTicks = -1;
    boolean walkingToBed = false;
    Object[] bedSearchResult;
    int dashTimer = -1;
    int carryAnimVariant = 1;
    boolean unusedFlag = false;

    public EllieEntity(World world) {
        super(world);
        this.heldItemRotationX = -85;
        this.attackItemRotationX = -175;
        this.bowItemRotationX = -85;
        this.attackItemOffset = new Vec3d(-0.1, 0.05, 0.0);
    }

    @Override
    public void onNewHomeSet() {
        this.displayChatLocally("Okay, I will be residing here then..");
        this.playSoundAt(ModSounds.GIRLS_ELLIE_HUH[0], 6.0f);
    }

    @Override
    public String getCharacterName() {
        return "Ellie";
    }

    @Override
    protected ResourceLocation getLootTable() {
        return ModLootTables.ELLIE;
    }

    boolean hasCeilingAbove() {
        boolean bl;
         if (this.isRegistered()) {
             return false;
         }

         bl = this.world.getBlockState(this.getPosition().add(0, 2, 0)).getBlock() != Blocks.AIR;

        return bl;
    }

    @Override
    public float getEyeHeight() {
        float f;
         f = this.hasCeilingAbove() ? 1.53f : 1.9f;

        return f;
    }

    @Override
    public float getNameplateOffset() {
        return 0.4f;
    }

    @Override
    public void getReadyForSex() {
        UUID uUID = this.getPartnerUuid();
         if (uUID == null) {
             this.abortInteraction();
             return;
         }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             this.abortInteraction();
             return;
         }

        float f = entityPlayer.rotationYaw - 180.0f;
        this.setSyncedYaw(f);
        this.setCurrentAction(SexAction.CARRY_INTRO);
        this.setShouldBeAtTargetPos(true);
    }

    @Override
    public boolean shouldRenderNameTag() {
         if (this.getCurrentAction() == SexAction.CARRY_INTRO) {
             return false;
         }

        return true;
    }

    public boolean openActionMenu(EntityPlayer entityPlayer, boolean bl) {
         if (bl) {
             EllieEntity.openActionMenu(entityPlayer, this, new String[]{"action.names.cowgirl", "action.names.missionary"}, false);
             return true;
         }

         if ((Integer)this.syncedData.get(CURRENT_MODEL) == 0) {
             EllieEntity.openActionMenu(entityPlayer, this, new String[]{"action.names.dressup"}, true);
             return true;
         }

        EllieEntity.openActionMenu(entityPlayer, this, new String[]{"Face fuck"}, true);
        return true;
    }

    @Override
    public void resetMasterState() {
        super.resetMasterState();
        this.displayChatLocally("stay safe darling~");
        this.playSoundAt(ModSounds.GIRLS_ELLIE_SIGH[1], 6.0f);
    }

    @Override
    public void onActionMenuClick(String string, UUID uUID) {
        super.onActionMenuClick(string, uUID);
        this.actionSelected = true;
        switch (string) {
            case "action.names.missionary": {
                this.setCurrentAction(SexAction.HUGSELECTED);
                this.sendDataParameterChange("animationFollowUp", "Missionary");
                break;
            }
            case "action.names.cowgirl": {
                this.setCurrentAction(SexAction.HUGSELECTED);
                this.sendDataParameterChange("animationFollowUp", "cowgirl");
                break;
            }
            case "action.names.dressup":
            case "action.names.strip": {
                this.setCurrentAction(SexAction.STRIP);
                this.sendDataParameterChange("animationFollowUp", "");
                break;
            }
            case "Face fuck": {
                this.startInteraction(true, true, uUID);
                AnimationInputLock.setInputEnabled(false);
                break;
            }
        }
    }

    @Override
    protected void stopPlayerNearGirl(EntityPlayerMP entityPlayerMP, boolean bl) {
    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        SexAction sexAction2 = this.getCurrentAction();
        if (sexAction == SexAction.HUGSELECTED && !this.world.isRemote) {
            this.bedSearchDelayTicks = 79;
        }

        if (sexAction2 == SexAction.MISSIONARY_CUM
            && (sexAction == SexAction.MISSIONARY_FAST || sexAction == SexAction.MISSIONARY_SLOW)) {
            return;
        }

        if (sexAction2 == SexAction.COWGIRLCUM
            && (sexAction == SexAction.COWGIRLSLOW || sexAction == SexAction.COWGIRLFAST)) {
            return;
        }

        if (sexAction2 == SexAction.CARRY_CUM
            && (sexAction == SexAction.CARRY_SLOW || sexAction == SexAction.CARRY_FAST)) {
            return;
        }

        if (sexAction == SexAction.CARRY_INTRO) {
            this.carryTimer = 0;
        }

        super.setCurrentAction(sexAction);
    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public void onUpdate() {
         super.onUpdate();
         if (this.pendingActionMenu) {
             this.openActionMenu(Minecraft.getMinecraft().player, true);
             this.pendingActionMenu = false;
         }

        this.updateScreenWipeOverlay();
        this.updateHornyMeterOverlay();
    }

    void updateHornyMeterOverlay() {
         if (HornyMeterHudOverlay.isVisible()) {
             return;
         }

         if (this.getCurrentAction() != SexAction.CARRY_SLOW) {
             return;
         }

        HornyMeterHudOverlay.show();
    }

    void updateCarryTimer() {
         if (this.carryTimer == -1) {
             return;
         }

         if (++this.carryTimer < 110) {
             return;
         }

         this.carryTimer = -1;
         if (this.getCurrentAction() != SexAction.CARRY_INTRO) {
             return;
         }

        UUID uUID = this.getPartnerUuid();
         if (uUID == null) {
             return;
         }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             return;
         }

        float f = this.getSyncedYaw().floatValue();
        Vec3d vec3d = this.getTargetPosition().add(VectorUtil.rotateYaw(new Vec3d(0.0, 2.5625f - entityPlayer.getEyeHeight(), -0.3125), 180.0f + f));
        entityPlayer.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
    }

    void updateScreenWipeOverlay() {
         if (this.getCurrentAction() != SexAction.SITDOWNIDLE) {
             return;
         }

        EntityPlayer entityPlayer = this.world.getClosestPlayerToEntity(this, 10.0);
         if (entityPlayer == null) {
             return;
         }

         if (this.getDistance(entityPlayer) > 1.5f) {
             return;
         }

         if (entityPlayer.getPersistentID().equals(Minecraft.getMinecraft().player.getPersistentID())) {
             ScreenWipeTransitionOverlay.start();
         }

    }

    @Override
    public void updateAITasks() {
        super.updateAITasks();
        this.restorePhysics();
        this.startHornyDash();
        this.updateDashTimer();
        this.updateGoToBed();
        this.updateSitdownTimer();
        this.updateHugTimer();
        this.tryBeginSitdownSex();
        this.updateSexStartDelay();
    }

    void restorePhysics() {
         if (this.physicsRestored) {
             return;
         }

        this.physicsRestored = true;
        this.noClip = false;
        this.setNoGravity(false);
    }

    @Override
    protected void handleQueuedAction() {
        Vec3d vec3d;
        Vec3d vec3d2;
        EntityPlayer entityPlayer;
        UUID uUID;
        String string = (String)this.syncedData.get(QUEUED_ACTION);
        if ("Missionary".equals(string)) {
            this.syncedData.set(CURRENT_MODEL, 0);
            this.setCurrentAction(SexAction.MISSIONARY_START);
            uUID = this.getPartnerUuid();
             if (uUID == null) {
                 return;
             }

            entityPlayer = this.world.getPlayerEntityByUUID(uUID);
             if (entityPlayer == null) {
                 this.endInteraction();
                 return;
             }

            entityPlayer.setNoGravity(true);
            entityPlayer.noClip = true;
            vec3d2 = this.getTargetPosition();
            entityPlayer.rotationYaw = this.getSyncedYaw().floatValue();
            vec3d = VectorUtil.rotateYaw(new Vec3d(0.0, 0.0, 0.1), entityPlayer.rotationYaw);
            vec3d2 = vec3d2.add(vec3d);
            entityPlayer.setPositionAndUpdate(vec3d2.x, vec3d2.y, vec3d2.z);
            ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(false), (EntityPlayerMP)entityPlayer);
        }
        if ("cowgirl".equals(string)) {
            this.syncedData.set(CURRENT_MODEL, 0);
            this.setCurrentAction(SexAction.COWGIRLSTART);
            uUID = this.getPartnerUuid();
             if (uUID == null) {
                 return;
             }

            entityPlayer = this.world.getPlayerEntityByUUID(uUID);
             if (entityPlayer == null) {
                 this.endInteraction();
                 return;
             }

            entityPlayer.setNoGravity(true);
            entityPlayer.noClip = true;
            vec3d2 = this.getTargetPosition();
            entityPlayer.rotationYaw = this.getSyncedYaw().floatValue() + 180.0f;
            vec3d = VectorUtil.rotateYaw(new Vec3d(0.0, 1.0 - (double)entityPlayer.eyeHeight, -1.8125), entityPlayer.rotationYaw);
            vec3d2 = vec3d2.add(vec3d);
            entityPlayer.setPositionAndUpdate(vec3d2.x, vec3d2.y, vec3d2.z);
            ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(false), (EntityPlayerMP)entityPlayer);
        }
    }

    void updateSexStartDelay() {
         if (--this.sexStartDelayTicks != 0) {
             return;
         }

        this.handleQueuedAction();
    }

    void tryBeginSitdownSex() {
        if (this.getCurrentAction() != SexAction.SITDOWNIDLE || this.sexStartDelayTicks >= 0) {
            return;
        }

        EntityPlayer entityPlayer = this.world.getClosestPlayerToEntity(this, 10.0);
         if (entityPlayer == null) {
             return;
         }

         if (this.getDistance(entityPlayer) > 1.5f) {
             return;
         }

        this.sexStartDelayTicks = 20;
        this.setPartnerUuid(entityPlayer.getPersistentID());
    }

    void updateHugTimer() {
         if (--this.hugTimer != 0) {
             return;
         }

        this.setCurrentAction(SexAction.HUGIDLE);
    }

    void updateSitdownTimer() {
         if (--this.sitdownIdleDelayTicks != 0) {
             return;
         }

        this.setCurrentAction(SexAction.SITDOWNIDLE);
    }

    void updateGoToBed() {
        if (--this.bedSearchDelayTicks != 0 && !this.walkingToBed) {
            return;
        }

        this.walkingToBed = true;
         this.syncedData.set(SHOULD_BE_AT_TARGET_POS, false);
         this.setCurrentAction(SexAction.NULL);
         this.noClip = false;
         this.setNoGravity(false);
         if (this.bedSearchResult == null) {
             this.bedSearchResult = this.findNearbyBed();
         }

         if (this.bedSearchResult == null) {
             this.sayChatMessage("no bed in sight...");
             this.world.playSound(null, this.getPosition(), ModSounds.GIRLS_ELLIE_SIGH[0], SoundCategory.NEUTRAL, 6.0f, 1.0f);
             this.resetGirl();
             this.abortInteraction();
             return;
         }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(this.getPartnerUuid());
         if (entityPlayer != null) {
             entityPlayer.setNoGravity(false);
             entityPlayer.noClip = false;
         }

        Vec3d vec3d = (Vec3d)this.bedSearchResult[0];
        int n = (Integer)this.bedSearchResult[1];
         if (vec3d.distanceTo(this.getPositionVector()) > 1.0) {
             this.getNavigator().tryMoveToXYZ(vec3d.x, vec3d.y, vec3d.z, 0.35f);
             this.updatePathMotion();
             return;
         }

        this.setTargetPosition(vec3d);
        this.setSyncedYaw(n);
        this.setCurrentAction(SexAction.SITDOWN);
        this.syncedData.set(SHOULD_BE_AT_TARGET_POS, true);
        this.sitdownIdleDelayTicks = 109;
        this.noClip = true;
        this.setNoGravity(true);
        this.walkingToBed = false;
        this.bedSearchResult = null;
    }

    @Override
    public void resetAiTasks() {
        super.resetAiTasks();
        this.hugTimer = -1;
    }

    Object[] findNearbyBed() {
        Vec3d vec3d;
        Object object;
        int n = -1;
        int i3 = 0;
        Vec3d[][] vec3dArrayArray = new Vec3d[][]{{new Vec3d(0.5, 0.0, -0.18), new Vec3d(0.0, 0.0, -1.0), new Vec3d(0.0, 0.0, 1.0)}, {new Vec3d(0.5, 0.0, 1.18), new Vec3d(0.0, 0.0, 1.0), new Vec3d(0.0, 0.0, -1.0)}, {new Vec3d(-0.18, 0.0, 0.5), new Vec3d(-1.0, 0.0, 0.0), new Vec3d(1.0, 0.0, 0.0)}, {new Vec3d(1.18, 0.0, 0.5), new Vec3d(1.0, 0.0, 0.0), new Vec3d(-1.0, 0.0, 0.0)}};
        int[] nArray = new int[]{0, 180, -90, 90};
        do {
            if ((object = this.findNearestBlock(this.getPosition(), ++i3)) == null) {
                return null;
            }
            vec3d = new Vec3d(((Vec3i)object).getX(), ((Vec3i)object).getY(), ((Vec3i)object).getZ());
            for (int i = 0; i < vec3dArrayArray.length; ++i) {
                Vec3d vec3d2 = vec3d.add(vec3dArrayArray[i][1]);
                Block block = this.world.getBlockState(new BlockPos(vec3d2.x, vec3d2.y, vec3d2.z)).getBlock();
                Vec3d vec3d3 = vec3d.add(vec3dArrayArray[i][2]);
                Block block2 = this.world.getBlockState(new BlockPos(vec3d3.x, vec3d3.y, vec3d3.z)).getBlock();
                if (block != Blocks.AIR || block2 != Blocks.BED) {
                    continue;
                }

                if (n == -1) {
                    n = i;
                    continue;
                }

                double d = this.getPosition().distanceSq(vec3d.add(vec3dArrayArray[n][0]).x, vec3d.add(vec3dArrayArray[n][0]).y, vec3d.add(vec3dArrayArray[n][0]).z);
                double d2 = this.getPosition().distanceSq(vec3d.add(vec3dArrayArray[i][0]).x, vec3d.add(vec3dArrayArray[i][0]).y, vec3d.add(vec3dArrayArray[i][0]).z);
                if (d2 < d) {
                    n = i;
                }
            }
        } while (n == -1);
        object = vec3d.add(vec3dArrayArray[n][0]);
        return new Object[]{object, nArray[n]};
    }

    void startHornyDash() {
         if (this.getActivePotionEffect(HornyPotion.HORNY_POTION) == null) {
             return;
         }

        EntityPlayer entityPlayer = this.world.getClosestPlayerToEntity(this, 10.0);
         if (entityPlayer == null) {
             return;
         }

        this.removeActivePotionEffect(HornyPotion.HORNY_POTION);
        this.setPartnerUuid(entityPlayer.getPersistentID());
        float f = (float)(Math.atan2(this.posZ - entityPlayer.posZ, this.posX - entityPlayer.posX) * 57.29577951308232);
        this.setSyncedYaw(f);
        this.setTargetPosition(this.getPositionVector());
        this.syncedData.set(SHOULD_BE_AT_TARGET_POS, true);
        this.setCurrentAction(SexAction.DASH);
        this.dashTimer = 16;
        this.setNoGravity(true);
        this.noClip = true;
        ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(false), (EntityPlayerMP)entityPlayer);
        this.tasks.removeTask(this.wanderAI);
        this.tasks.removeTask(this.watchClosestAI);
    }

    void updateDashTimer() {
         if (--this.dashTimer != 0) {
             return;
         }

        UUID uUID = this.getPartnerUuid();
         if (uUID == null) {
             this.abortInteraction();
             return;
         }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             this.abortInteraction();
             return;
         }

        entityPlayer.setNoGravity(true);
        entityPlayer.noClip = true;
        Vec3d vec3d = VectorUtil.rotateYaw(new Vec3d(0.0, 0.0, -0.5), entityPlayer.rotationYaw);
        Vec3d vec3d2 = vec3d.add(entityPlayer.getPositionVector());
        this.setTargetPosition(vec3d2);
        this.setSyncedYaw(entityPlayer.rotationYaw);
        this.setCurrentAction(SexAction.HUG);
        this.hugTimer = 150;
    }

    void abortInteraction() {
        this.syncedData.set(SHOULD_BE_AT_TARGET_POS, false);
        this.setCurrentAction(SexAction.NULL);
        this.setPartnerUuid(null);
        this.noClip = false;
        this.setNoGravity(false);
        this.walkingToBed = false;
        this.hugTimer = -1;
        this.dashTimer = -1;
        this.bedSearchDelayTicks = -1;
        this.bedSearchResult = null;
    }

    @Override
    protected boolean processInteract(EntityPlayer entityPlayer, EnumHand enumHand) {
         if (EllieEntity.findGirlForPlayer(entityPlayer) != null) {
             return false;
         }

         if (this.getPartnerUuid() != null) {
             return false;
         }

         if (this.world.isRemote) {
             this.openActionMenu(entityPlayer, false);
         }

        return true;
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
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        if (this.world instanceof DummyWorldClient) {
            return null;
        }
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
                    break;
                }
                double horizontalMovement = Math.abs(this.prevPosX - this.posX) + Math.abs(this.prevPosZ - this.posZ);
                if (horizontalMovement == 0.0) {
                    this.playAnimation(this.hasCeilingAbove() ? "animation.ellie.crouchidle" : "animation.ellie.idle", true, animationEvent);
                    break;
                }
                if (this.hasCeilingAbove()) {
                    this.playAnimation("animation.ellie.crouchwalk", true, animationEvent);
                    break;
                }
                switch (this.getMovementState()) {
                    case RUN: {
                        this.playAnimation("animation.ellie.run", true, animationEvent);
                        break;
                    }
                    case FAST_WALK: {
                        this.playAnimation("animation.ellie.fastwalk", true, animationEvent);
                        break;
                    }
                    case WALK: {
                        this.playAnimation("animation.ellie.walk", true, animationEvent);
                        break;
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
                        this.playAnimation("animation.ellie.carry_slow" + this.carryAnimVariant, true, animationEvent);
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
                case "becomeNude": {
                    if (this.isClosestPlayerLocal()) {
                        this.sendDataParameterChange("currentModel", (Integer)this.syncedData.get(CURRENT_MODEL) == 1 ? "0" : "1");
                    }
                    break;
                }
                case "stripDone": {
                    this.setCurrentAction(null);
                    this.endInteraction();
                    this.handleQueuedAction();
                    break;
                }
                case "hugMSG2": {
                    this.sayChatMessage("Hmm...");
                    this.playSoundAt(ModSounds.GIRLS_ELLIE_HMPH[3], 6.0f);
                    break;
                }
                case "hugMSG3": {
                    this.sayChatMessage("Hey!");
                    this.playSoundAt(ModSounds.GIRLS_ELLIE_HUH[1], 1.0f);
                    break;
                }
                case "hugMSG4": {
                    this.sayChatMessage(I18n.format("ellie.dialogue.mommyhorny", new Object[0]));
                    this.playRandomSoundAt(ModSounds.GIRLS_ELLIE_MOMMYHORNY, 0.5f);
                    break;
                }
                case "hugMSG5": {
                    this.sayChatMessage(I18n.format("ellie.dialogue.whattodo", new Object[0]));
                    this.playSoundAt(ModSounds.GIRLS_ELLIE_HUH[1], 6.0f);
                    break;
                }
                case "hugDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.openActionMenu(Minecraft.getMinecraft().player, true);
                    }
                    break;
                }
                case "hugselectedMSG1": {
                    this.sayChatMessage(I18n.format("ellie.dialogue.iknow", new Object[0]));
                    this.playSoundAt(ModSounds.GIRLS_ELLIE_HMPH[3], 6.0f);
                    break;
                }
                case "hugselectedMSG2": {
                    this.sayChatMessage(I18n.format("ellie.dialogue.followmedarling", new Object[0]));
                    this.playSoundAt(ModSounds.GIRLS_ELLIE_GIGGLE[3], 6.0f);
                    if (this.isLocalPlayerPartner()) {
                        AnimationInputLock.setInputEnabled(true);
                    }
                    break;
                }
                case "sitdownMSG1": {
                    this.playRandomSoundAt(ModSounds.GIRLS_ELLIE_COMETOMOMMY, 0.5f);
                    if (this.isClosestPlayerLocal()) {
                        this.sayChatMessage(I18n.format("ellie.dialogue.cometomommy", new Object[0]));
                    }
                    break;
                }
                case "cowgirlStartMSG0": {
                    this.playSoundAt(ModSounds.GIRLS_ELLIE_GIGGLE[4], 6.0f);
                    break;
                }
                case "cowgirlStartMSG1": {
                    if (this.isClosestPlayerLocal()) {
                        this.displayChatLocally(I18n.format("ellie.dialogue.like", new Object[0]));
                        HornyMeterHudOverlay.reset();
                    }
                    break;
                }
                case "cowgirlStartMSG2": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ELLIE_AHH), 6.0f);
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
                    if (this.unusedFlag) {
                        this.unusedFlag = false;
                    } else {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ELLIE_AHH), 6.0f);
                    }
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING), 0.75f);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04);
                    }
                    break;
                }
                case "cowgirlfastDone": {
                    if (this.isLocalPlayerPartner() && !AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.COWGIRLSLOW);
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
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ELLIE_AHH), 6.0f);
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
                    this.playRandomSoundAt(ModSounds.GIRLS_ELLIE_GOODBOY, 0.5f);
                    if (this.isLocalPlayerPartner()) {
                        this.displayChatLocally(I18n.format("ellie.dialogue.goodboy", new Object[0]));
                    }
                    break;
                }
                case "cowgirlcumMSG6":
                case "blackScreen": {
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
                case "attackSound": {
                    this.playSoundAt(SoundEvents.ENTITY_PLAYER_ATTACK_STRONG);
                    break;
                }
                case "attackDone": {
                    this.setCurrentAction(SexAction.NULL);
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
                    if (this.isClosestPlayerLocal()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "missionary_slowMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING));
                    if (this.getRNG().nextBoolean() && this.getRNG().nextBoolean()) {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ELLIE_MOAN), 6.0f);
                    } else {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ELLIE_AHH), 6.0f);
                    }
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "missionary_fastMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_POUNDING));
                    if (this.getRNG().nextBoolean() || this.getRNG().nextBoolean()) {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ELLIE_MOAN), 6.0f);
                    } else {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ELLIE_AHH), 6.0f);
                    }
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.05);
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
                case "missionary_fastDone": {
                    if (this.isLocalPlayerPartner() && !AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.MISSIONARY_SLOW);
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
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ELLIE_AHH), 6.0f);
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
                    this.playRandomSoundAt(ModSounds.GIRLS_ALLIE_LIPSOUND, new int[0]);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "cum": {
                    this.playRandomSoundAt(ModSounds.MISC_INSERTS, 6.0f);
                    this.playRandomSoundAt(ModSounds.MISC_POUNDING, new int[0]);
                    break;
                }
                case "pound": {
                    this.playRandomSoundAt(ModSounds.MISC_POUNDING, new int[0]);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04);
                    }
                    break;
                }
                case "carry_slowDone": {
                    int oldVariant = this.carryAnimVariant;
                    do {
                        this.carryAnimVariant = this.getRNG().nextInt(4) + 1;
                    } while (this.carryAnimVariant == oldVariant);
                    break;
                }
                case "carry_fastDone": {
                    if (this.isLocalPlayerPartner() && !AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.CARRY_SLOW);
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

