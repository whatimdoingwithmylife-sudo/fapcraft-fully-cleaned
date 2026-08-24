/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.vecmath.Vector4d
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay;
import com.trolmastercard.sexmod.client.gui.ScreenWipeTransitionOverlay;
import com.trolmastercard.sexmod.entity.ISexPreparableGirl;
import com.trolmastercard.sexmod.entity.ISexReadyGirl;
import com.trolmastercard.sexmod.entity.NpcGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.entity.ai.ToggleableWatchClosestAI;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModLootTables;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.network.SendGirlToSexPacket;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.VectorUtil;
import com.trolmastercard.sexmod.util.WorldUtil;
import java.util.UUID;
import javax.vecmath.Vector4d;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;

public class BiaEntity
extends NpcGirlEntity
implements ISexReadyGirl,
ISexPreparableGirl {
    static final int PRONE_DOGGY_VARIANT_COUNT = 3;
    public boolean walkingToPlayer = false;
    int walkToPlayerTicks = 0;
    boolean walkingToBed = false;
    int walkToBedTicks = 0;
    boolean pendingPhysicsReset = true;
    int sexStartDelayTicks = -1;
    boolean actionSelected = false;
    final int[] BED_ROTATION_OPTIONS = new int[]{0, 180, -90, 90};
    final Vec3d[][] BED_SIDE_OFFSETS = new Vec3d[][]{{new Vec3d(0.5, 0.0, -0.5), new Vec3d(0.0, 0.0, -1.0)}, {new Vec3d(0.5, 0.0, 1.5), new Vec3d(0.0, 0.0, 1.0)}, {new Vec3d(-0.5, 0.0, 0.5), new Vec3d(-1.0, 0.0, 0.0)}, {new Vec3d(1.5, 0.0, 0.5), new Vec3d(1.0, 0.0, 0.0)}};
    int proneDoggyVariant = 1;

    public BiaEntity(World world) {
        super(world);
        this.setSize(0.49f, 1.65f);
        this.heldItemRotationX = 140;
        this.attackItemRotationX = 50;
        this.bowItemRotationX = 140;
        this.attackItemOffset = new Vec3d(0.0, -0.029999997854232782, -0.2);
    }

    @Override
    public String getCharacterName() {
        return "Bia";
    }

    @Override
    public float getNameplateOffset() {
        return -0.2f;
    }

    @Override
    public void onNewHomeSet() {
        this.displayChatLocally("I am living here now nya~");
        this.playRandomSoundAt(ModSounds.GIRLS_BIA_BREATH, new int[0]);
    }

    @Override
    public void getReadyForSex() {
        this.walkingToPlayer = true;
    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        SexAction sexAction2 = this.getCurrentAction();
        if (sexAction2 == SexAction.ANAL_CUM || sexAction2 == SexAction.PRONE_DOGGY_CUM) {
            this.syncedData.set(QUEUED_ACTION, "");
        }

        // while (or right after) a cum animation, don't allow switching back to the slow/fast variants
        if (sexAction2 == SexAction.ANAL_CUM && (sexAction == SexAction.ANAL_FAST || sexAction == SexAction.ANAL_SLOW)) {
            return;
        }

        if (sexAction2 == SexAction.PRONE_DOGGY_CUM && (sexAction == SexAction.PRONE_DOGGY_HARD || sexAction == SexAction.PRONE_DOGGY_SOFT)) {
            return;
        }

        super.setCurrentAction(sexAction);
    }

    @Override
    protected ResourceLocation getLootTable() {
        return ModLootTables.BIA;
    }

   @Override
   public void updateAITasks() {
      super.updateAITasks();
      if (this.pendingPhysicsReset) {
         this.setNoGravity(false);
         this.noClip = false;
         this.pendingPhysicsReset = false;
      }
      if (this.walkingToPlayer) {
         ++this.walkToPlayerTicks;
         if (this.getPositionVector().equals(this.getTargetPosition()) || this.walkToPlayerTicks > 40) {
            this.walkingToPlayer = false;
            this.walkToPlayerTicks = 0;
            // BUG (suspected): NPEs if the partner is null or has logged off (getPlayerByUUID returns null)
            this.setSyncedYaw(this.world.getMinecraftServer().getPlayerList().getPlayerByUUID(this.getPartnerUuid()).rotationYaw + 180.0f);
            this.syncedData.set(BiaEntity.SHOULD_BE_AT_TARGET_POS, true);
            this.getNavigator().clearPath();
            this.handleQueuedAction();
         } else {
            this.rotationYaw = this.getSyncedYaw().floatValue();
            // BUG (suspected): "BiaEntity.TARGET_POSITION == null" compares the static DataParameter field (never null)
            // instead of the synced target position, so the guard is dead code and setTargetPosition(
            // getPositionInFrontOfPartner()) never runs here — the girl walks to whatever target position the
            // interaction-start packet set instead.
            if (BiaEntity.TARGET_POSITION == null) {
               this.setTargetPosition(this.getPositionInFrontOfPartner());
            }
            this.setNoGravity(false);
            Vec3d stepPos = MathUtil.stepTowards(this.getPositionVector(), this.getTargetPosition(), 40 - this.walkToPlayerTicks);
            this.setPosition(stepPos.x, stepPos.y, stepPos.z);
         }
      }
      if (this.walkingToBed) {
         if (this.getPositionVector().distanceTo(this.getTargetPosition()) < 0.6 || this.walkToBedTicks > 200) {
            this.walkingToBed = false;
            this.syncedData.set(BiaEntity.SHOULD_BE_AT_TARGET_POS, true);
            this.walkToBedTicks = 0;
            this.noClip = true;
            this.setNoGravity(true);
            this.motionX = 0.0;
            this.motionY = 0.0;
            this.motionZ = 0.0;
            if ("anal".equals(this.syncedData.get(BiaEntity.QUEUED_ACTION))) {
               this.setCurrentAction(SexAction.ANAL_PREPARE);
               this.setCurrentModel(0);
            } else {
               this.setCurrentAction(SexAction.SITDOWN);
            }
         } else {
            ++this.walkToBedTicks;
            if (this.walkToBedTicks == 60 || this.walkToBedTicks == 120) {
               this.getNavigator().clearPath();
               this.getNavigator().tryMoveToXYZ(this.getTargetPosition().x, this.getTargetPosition().y, this.getTargetPosition().z, 0.35);
            }
         }
      }
   }

    @Override
    public boolean processInteract(EntityPlayer entityPlayer, EnumHand enumHand) {
        if (super.processInteract(entityPlayer, enumHand)) {
            return true;
        }

        if (this.getCurrentAction() == SexAction.SITDOWNIDLE) {
            return true;
        }

        ItemStack itemStack = entityPlayer.getHeldItem(enumHand);
        if (itemStack.getItem() == Items.NAME_TAG) {
            itemStack.interactWithEntity(entityPlayer, this, enumHand);
            return true;
        }

        if (this.world.isRemote && !this.onPlayerInteract(entityPlayer)) {
            this.displayChatLocally(I18n.format("bia.dialogue.busy", new Object[0]));
        }

        return true;
    }

   @Override
   public boolean onPlayerInteract(EntityPlayer entityPlayer) {
      if (this.getPartnerUuid() != null) {
         return false;
      }
      if (this.hasMaster() && !((String)this.syncedData.get(MASTER)).equals(Minecraft.getMinecraft().player.getPersistentID().toString())) {
         return false;
      }
      String[] actionNames = new String[]{
         (Integer)this.syncedData.get(CURRENT_MODEL) == 1 ? "action.names.strip" : "action.names.dressup",
         "action.names.talk",
         "action.names.headpat"
      };
      BiaEntity.openActionMenu(entityPlayer, this, actionNames, true);
      return true;
   }

    void openSexActionMenu(EntityPlayer entityPlayer) {
        BiaEntity.openActionMenu(entityPlayer, this, new String[]{"action.names.anal", "doggy"}, false);
    }

    @Override
    public void onActionMenuOpened() {
        if (this.shouldBeAtTargetPos() && !this.actionSelected) {
            this.endInteraction();
        }

        this.actionSelected = false;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.world.isRemote
            && this.isLocalPlayerPartner()
            && this.getCurrentAction() == SexAction.PRONE_DOGGY_INTRO
            && !ScreenWipeTransitionOverlay.isActive()) {
            HornyMeterHudOverlay.show();
        }

        this.updateSexWait();
    }

    @Override
    protected void restoreLocalPlayer() {
        super.restoreLocalPlayer();
        this.sexStartDelayTicks = -1;
    }

    void updateSexWait() {
        SexAction sexAction = this.getCurrentAction();
        if (sexAction != SexAction.ANAL_WAIT && sexAction != SexAction.SITDOWNIDLE) {
            return;
        }

        EntityPlayer entityPlayer = this.world.getClosestPlayerToEntity(this, 10.0);
        if (entityPlayer == null) {
            return;
        }

        if (entityPlayer.getDistance(this) > 1.0f) {
            return;
        }

        if (this.sexStartDelayTicks == -1) {
            if (this.world.isRemote) {
                ScreenWipeTransitionOverlay.start();
                AnimationInputLock.setInputEnabled(false);
            } else {
                this.setPartnerUuid(entityPlayer.getPersistentID());
            }

            this.sexStartDelayTicks = BLOCK_SEARCH_RADIUS;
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
            } else {
                this.setCurrentAction(SexAction.ANAL_START);
                Vec3d vec3d = this.getTargetPosition().add(VectorUtil.rotateYaw(-0.3, -1.0, -0.5, this.getSyncedYaw().floatValue()));
                entityPlayer.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
            }

            return;
        }

        // SITDOWNIDLE: prone doggy setup
        float f = this.getSyncedYaw().floatValue();
        entityPlayer.rotationYaw = f;
        entityPlayer.rotationPitch = 60.0f;
        if (!this.world.isRemote) {
            this.setCurrentModel(0);
            this.setCurrentAction(SexAction.PRONE_DOGGY_INTRO);
            Vec3d vec3d = this.getTargetPosition();
            Vec3d vec3d2 = vec3d.add(VectorUtil.rotateYaw(0.0, 0.0, 1.0, f));
            this.setTargetPosition(vec3d2);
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
    public void resetAiTasks() {
        this.wanderAI = new EntityAIWanderAvoidWater(this, 0.35);
        this.watchClosestAI = new ToggleableWatchClosestAI(this, EntityPlayer.class, 3.0f, 1.0f);
        this.tasks.addTask(5, this.watchClosestAI);
        this.tasks.addTask(5, this.wanderAI);
    }

    @Override
    public void onActionMenuClick(String actionKey, UUID uUID) {
        super.onActionMenuClick(actionKey, uUID);
        switch (actionKey) {
            case "action.names.talk": {
                this.setPartnerUuid(Minecraft.getMinecraft().player.getPersistentID());
                this.sendDataParameterChange("playerSheHasSexWith", Minecraft.getMinecraft().player.getPersistentID().toString());
                this.sendDataParameterChange("animationFollowUp", "talkHorny");
                this.startInteraction(uUID);
                break;
            }
            case "action.names.headpat": {
                this.setPartnerUuid(Minecraft.getMinecraft().player.getPersistentID());
                this.sendDataParameterChange("playerSheHasSexWith", Minecraft.getMinecraft().player.getPersistentID().toString());
                this.sendDataParameterChange("animationFollowUp", "Headpat");
                this.startInteraction(uUID);
                break;
            }
            case "action.names.anal": {
                this.sendDataParameterChange("animationFollowUp", "anal");
                this.setCurrentAction(SexAction.TALK_RESPONSE);
                this.actionSelected = true;
                break;
            }
            case "doggy": {
                this.sendDataParameterChange("animationFollowUp", "doggy");
                this.setCurrentAction(SexAction.TALK_RESPONSE);
                this.actionSelected = true;
                break;
            }
            case "action.names.dressup":
            case "action.names.strip": {
                this.setCurrentAction(SexAction.STRIP);
                break;
            }
        }
    }

    @Override
    public void onDeath(DamageSource damageSource) {
         super.onDeath(damageSource);
         if (this.world.isRemote) {
             return;
         }

        EntityItem entityItem = new EntityItem(this.world, this.posX, this.posY, this.posZ, new ItemStack(Blocks.WOOL, this.getRNG().nextInt(4), 12));
        this.world.spawnEntity(entityItem);
    }

    void startInteraction(UUID uUID) {
        this.startInteraction(true, true, uUID);
        AnimationInputLock.setInputEnabled(false);
    }

    Vector4d findBedForDoggy() {
        BlockPos blockPos = null;
        int n = 0;
        while (!this.isAccessibleBedPos(blockPos)) {
            blockPos = this.findNearestBlock(this.getPosition(), n);
            // BUGFIX (R-c2): give up after 50 attempts — previously the loop had no working exit for this case,
            // so with no accessible bed nearby findNearestBlock kept returning null and the loop (and the server
            // thread running it) hung forever; the "n != 50" failure branch below was unreachable in practice.
            if (++n == 50) {
                break;
            }
        }

        if (blockPos == null || n == 50) {
            this.playSoundAt(ModSounds.GIRLS_BIA_BREATH[2]);
            this.displayChatLocally(I18n.format("jenny.dialogue.nobedinsight", new Object[0]));
            return null;
        }

        this.tasks.removeTask(this.wanderAI);
        this.tasks.removeTask(this.watchClosestAI);
        Vec3d vec3d = new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        int n2 = -1;
        for (int i = 0; i < this.BED_SIDE_OFFSETS.length; ++i) {
            Vec3d vec3d2 = vec3d.add(this.BED_SIDE_OFFSETS[i][1]);
            Vec3d vec3d3 = vec3d.subtract(this.BED_SIDE_OFFSETS[i][1]);
            if (this.world.getBlockState(new BlockPos(vec3d2.x, vec3d2.y, vec3d2.z)).getBlock() != Blocks.AIR
                || !WorldUtil.isBed(this.world, new BlockPos(vec3d3))) {
                continue;
            }

            if (n2 == -1) {
                n2 = i;
                continue;
            }

            // keep the side that is closer to the girl
            double d = this.getPosition().distanceSq(vec3d.add(this.BED_SIDE_OFFSETS[n2][0]).x, vec3d.add(this.BED_SIDE_OFFSETS[n2][0]).y, vec3d.add(this.BED_SIDE_OFFSETS[n2][0]).z);
            double d2 = this.getPosition().distanceSq(vec3d.add(this.BED_SIDE_OFFSETS[i][0]).x, vec3d.add(this.BED_SIDE_OFFSETS[i][0]).y, vec3d.add(this.BED_SIDE_OFFSETS[i][0]).z);
            if (d2 < d) {
                n2 = i;
            }
        }

        if (n2 == -1) {
            this.playSoundAt(ModSounds.GIRLS_BIA_BREATH[2]);
            this.displayChatLocally(I18n.format("jenny.dialogue.nobedinsight", new Object[0]));
            return null;
        }

        Vec3d vec3d4 = vec3d.add(this.BED_SIDE_OFFSETS[n2][0]);
        return new Vector4d(vec3d4.x, vec3d4.y, vec3d4.z, (double)this.BED_ROTATION_OPTIONS[n2]);
    }

    boolean isAccessibleBedPos(BlockPos blockPos) {
        if (blockPos == null) {
            return false;
        }

        // the bed position must have a free (air) spot on the opposite side
        if (WorldUtil.isBed(this.world, blockPos.north()) && this.world.isAirBlock(blockPos.south())) {
            return true;
        }

        if (WorldUtil.isBed(this.world, blockPos.east()) && this.world.isAirBlock(blockPos.west())) {
            return true;
        }

        if (WorldUtil.isBed(this.world, blockPos.south()) && this.world.isAirBlock(blockPos.north())) {
            return true;
        }

        return WorldUtil.isBed(this.world, blockPos.west()) && this.world.isAirBlock(blockPos.east());
    }

    Vector4d findBedForAnal() {
        BlockPos blockPos = this.findNearestBlock(this.getPosition());
         if (blockPos == null) {
             this.playSoundAt(ModSounds.GIRLS_BIA_BREATH[2]);
             this.displayChatLocally(I18n.format("jenny.dialogue.nobedinsight", new Object[0]));
             return null;
         }

        this.tasks.removeTask(this.wanderAI);
        this.tasks.removeTask(this.watchClosestAI);
        Vec3d vec3d = new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        int n = -1;
        for (int i = 0; i < this.BED_SIDE_OFFSETS.length; ++i) {
            Vec3d vec3d2 = vec3d.add(this.BED_SIDE_OFFSETS[i][1]);
            if (this.world.getBlockState(new BlockPos(vec3d2.x, vec3d2.y, vec3d2.z)).getBlock() != Blocks.AIR) {
                continue;
            }

            if (n == -1) {
                n = i;
                continue;
            }

            // keep the side that is closer to the girl
            double d = this.getPosition().distanceSq(vec3d.add(this.BED_SIDE_OFFSETS[n][0]).x, vec3d.add(this.BED_SIDE_OFFSETS[n][0]).y, vec3d.add(this.BED_SIDE_OFFSETS[n][0]).z);
            double d2 = this.getPosition().distanceSq(vec3d.add(this.BED_SIDE_OFFSETS[i][0]).x, vec3d.add(this.BED_SIDE_OFFSETS[i][0]).y, vec3d.add(this.BED_SIDE_OFFSETS[i][0]).z);
            if (d2 < d) {
                n = i;
            }
        }

        if (n == -1) {
            this.playSoundAt(ModSounds.GIRLS_BIA_BREATH[2]);
            this.displayChatLocally(I18n.format("jenny.dialogue.bedobscured", new Object[0]));
            return null;
        }

        Vec3d vec3d3 = vec3d.add(this.BED_SIDE_OFFSETS[n][0]);
        return new Vector4d(vec3d3.x, vec3d3.y, vec3d3.z, (double)this.BED_ROTATION_OPTIONS[n]);
    }

    @Override
    public void prepareForSex() {
        String string = (String)this.syncedData.get(QUEUED_ACTION);
        Vector4d vector4d = string.equals("anal") ? this.findBedForAnal() : this.findBedForDoggy();
         if (vector4d == null) {
             return;
         }

        Vec3d vec3d = new Vec3d(vector4d.getX(), vector4d.getY(), vector4d.getZ());
        this.setSyncedYaw((float)vector4d.getW());
        this.setTargetPosition(vec3d);
        this.cameraYaw = this.getSyncedYaw().floatValue();
        this.getNavigator().clearPath();
        this.getNavigator().tryMoveToXYZ(vec3d.x, vec3d.y, vec3d.z, 0.35);
        this.walkingToBed = true;
        this.walkToBedTicks = 0;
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
    protected void handleQueuedAction() {
        String s = (String)this.syncedData.get(QUEUED_ACTION);
        switch (s) {
            case "talkHorny": {
                this.setCurrentAction(SexAction.TALK_HORNY);
                break;
            }
            case "Headpat": {
                this.setCurrentAction(SexAction.HEAD_PAT);
                break;
            }
            case "doggy":
            case "anal": {
                this.endInteraction();
                ModNetwork.network.sendToServer((IMessage)new SendGirlToSexPacket(this.getGirlUuid()));
                return;
            }
        }

        this.syncedData.set(QUEUED_ACTION, "");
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
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        if (this.world instanceof com.trolmastercard.sexmod.network.DummyWorldClient) {
            return null;
        }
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
                if (this.isRiding()) {
                    this.playAnimation("animation.bia.sit", true, animationEvent);
                    break;
                }
                if (Math.abs(this.prevPosX - this.posX) + Math.abs(this.prevPosZ - this.posZ) > 0.0) {
                    switch (this.getMovementState()) {
                        case RUN: {
                            this.playAnimation("animation.bia.run", true, animationEvent);
                            break;
                        }
                        case FAST_WALK: {
                            this.playAnimation("animation.bia.fastwalk", true, animationEvent);
                            break;
                        }
                        case WALK: {
                            this.playAnimation("animation.bia.walk", true, animationEvent);
                            break;
                        }
                    }
                    this.rotationYaw = this.rotationYawHead;
                } else {
                    this.playAnimation("animation.bia.idle", true, animationEvent);
                }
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
                        this.playAnimation("animation.bia.talk_horny2", true, animationEvent);
                        break;
                    }
                    case TALK_IDLE: {
                        this.playAnimation("animation.bia.talk_idle2", true, animationEvent);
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
                        this.playAnimation("animation.bia.anal_wait", false, animationEvent);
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
                    case WAVE_IDLE: {
                        this.playAnimation("animation.bia.wave_idle", true, animationEvent);
                        break;
                    }
                    case WAVE: {
                        this.playAnimation("animation.bia.wave", true, animationEvent);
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
                    this.setCurrentAction(SexAction.NULL);
                    if (++this.attackTransformVariant == 3) {
                        this.attackTransformVariant = 0;
                    }
                    break;
                }
                case "becomeNude": {
                    if (this.isClosestPlayerLocal()) {
                        this.sendDataParameterChange("currentModel", (int)this.syncedData.get(CURRENT_MODEL) == 1 ? "0" : "1");
                    }
                    break;
                }
                case "stripDone": {
                    this.endInteraction();
                    this.handleQueuedAction();
                    break;
                }
                case "stripMSG1": {
                    this.displayChatLocally(I18n.format("bia.dialogue.hihi"));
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
                    com.trolmastercard.sexmod.init.ModNetwork.network.sendToServer(new com.trolmastercard.sexmod.network.SendCompanionHomePacket(this.getGirlUuid()));
                    break;
                }
                case "talk_hornyMSG1": {
                    this.displayChatLocally(I18n.format("bia.dialogue.heya"));
                    this.playRandomSoundAt(ModSounds.GIRLS_BIA_HEY);
                    break;
                }
                case "talk_hornyMSG2": {
                    this.displayChatLocally(I18n.format("bia.dialogue.horny"));
                    this.playSoundAt(ModSounds.GIRLS_BIA_GIGGLE[2]);
                    break;
                }
                case "talk_hornyMSG3": {
                    this.displayChatLocally(I18n.format("bia.dialogue.so"));
                    this.playSoundAt(ModSounds.GIRLS_BIA_BREATH[0]);
                    break;
                }
                case "talk_hornyMSG4": {
                    this.displayChatLocally(I18n.format("bia.dialogue.fun"));
                    this.playSoundAt(ModSounds.GIRLS_BIA_HUH[0]);
                    break;
                }
                case "talk_hornyDone": {
                    this.setCurrentAction(SexAction.TALK_IDLE);
                    if (this.isLocalPlayerPartner()) {
                        this.openSexActionMenu(Minecraft.getMinecraft().player);
                    }
                    break;
                }
                case "talk_responseMSG1": {
                    this.displayChatLocally(I18n.format("bia.dialogue.huh"));
                    this.playSoundAt(ModSounds.GIRLS_BIA_HUH[2]);
                    break;
                }
                case "talk_responseMSG2": {
                    this.displayChatLocally(I18n.format("bia.dialogue.iuhm"));
                    this.playSoundAt(ModSounds.GIRLS_BIA_BREATH[1]);
                    break;
                }
                case "talk_responseMSG3": {
                    this.displayChatLocally(I18n.format("bia.dialogue.yes"));
                    this.playSoundAt(ModSounds.GIRLS_BIA_GIGGLE[0]);
                    break;
                }
                case "talk_responseDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.resetGirl();
                    }
                    this.handleQueuedAction();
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
                case "blackScreen":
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
                        this.endInteraction();
                    }
                    break;
                }
                case "headpatMSG1": {
                    this.displayChatLocally(I18n.format("bia.dialogue.headpats"));
                    this.playSoundAt(ModSounds.GIRLS_BIA_BREATH[0]);
                    break;
                }
                case "headpatMSG2": {
                    this.displayChatLocally(I18n.format("bia.dialogue.hmm"));
                    this.playSoundAt(ModSounds.GIRLS_BIA_MMM[0]);
                    break;
                }
                case "headpatMSG3": {
                    this.displayChatLocally(I18n.format("bia.dialogue.huh2"));
                    this.playSoundAt(ModSounds.GIRLS_BIA_HUH[0]);
                    break;
                }
                case "headpatMSG4": {
                    this.displayChatLocally(I18n.format("bia.dialogue.thankyou"));
                    this.playSoundAt(ModSounds.GIRLS_BIA_GIGGLE[1]);
                    break;
                }
                case "headpatDone": {
                    this.endInteraction();
                    break;
                }
                case "sitdownMSG1": {
                    this.displayChatLocally("come here big boy~");
                    this.playRandomSoundAt(ModSounds.GIRLS_BIA_BREATH);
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
                    this.playRandomSoundAt(ModSounds.MISC_POUNDING);
                    break;
                }
                case "doggyMoan": {
                    this.playRandomSoundAt(this.getRNG().nextBoolean() ? ModSounds.GIRLS_BIA_AHH : ModSounds.GIRLS_BIA_MMM);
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
            }
        };
        this.actionController.registerSoundListener(iSoundListener);
        animationData.addAnimationController(this.actionController);
        animationData.addAnimationController(this.movementController);
        animationData.addAnimationController(this.eyesController);
    }

}

