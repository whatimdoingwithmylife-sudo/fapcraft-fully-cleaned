/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraftforge.client.event.RenderHandEvent
 *  net.minecraftforge.client.event.RenderWorldLastEvent
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$EntityInteract
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 *  net.minecraftforge.fml.common.gameevent.TickEvent$Phase
 *  net.minecraftforge.fml.common.gameevent.TickEvent$PlayerTickEvent
 *  net.minecraftforge.fml.common.gameevent.TickEvent$RenderTickEvent
 *  net.minecraftforge.fml.common.network.simpleimpl.IMessage
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.client.gui.GirlActionMenuScreen;
import com.trolmastercard.sexmod.entity.GirlSpecificPlayerGirlEntity;
import com.trolmastercard.sexmod.entity.GoblinEntity;
import com.trolmastercard.sexmod.entity.GoblinEyeColor;
import com.trolmastercard.sexmod.entity.GoblinHairColor;
import com.trolmastercard.sexmod.entity.GoblinSkinColor;
import com.trolmastercard.sexmod.entity.IPlayerOwnedGirl;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.RandomizedAppearanceGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.model.GirlHandModel;
import com.trolmastercard.sexmod.model.KoboldGoblinHandModel;
import com.trolmastercard.sexmod.network.ResetGirlPacket;
import com.trolmastercard.sexmod.network.SetPlayerMovementPacket;
import com.trolmastercard.sexmod.render.GoblinNpcRenderer;
import com.trolmastercard.sexmod.render.GoblinPlayerRenderer;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.VectorUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
public class PlayerGoblinEntity
extends GirlSpecificPlayerGirlEntity
implements IPlayerOwnedGirl {
    public static final float CARRY_HEIGHT = 2.0f;
    public static final DataParameter<String> OWNER_UUID = EntityDataManager.createKey(PlayerGoblinEntity.class, DataSerializers.STRING).getSerializer().createKey(122);
    public static final DataParameter<Boolean> PREGNANT = EntityDataManager.createKey(PlayerGoblinEntity.class, DataSerializers.BOOLEAN).getSerializer().createKey(126);
    int standUpTicks = 0;
    int throwTicks = -1;
    int ticksOnGround = 0;
    SexAction lastAction = SexAction.NULL;
    int pickupTicks = -1;
    boolean flyAnimAltVariant = false;
    boolean breedingSlowLeftVariant = true;
    boolean nelsonSlowAltVariant = true;
    boolean nelsonFastAltVariant = false;
    boolean breedingFastAltVariant = false;
    String paizuriAnimSuffix = "";

    public PlayerGoblinEntity(World world) {
        super(world);
    }

    public PlayerGoblinEntity(World world, UUID uUID) {
        super(world, uUID);
    }

    @Override
    public float getNameplateOffset() {
        return 0.9f;
    }

    @Override
    public GirlHandModel getHandModel(int n) {
        return new KoboldGoblinHandModel();
    }

    @Override
    public String getHandTexturePath(int n) {
        return "textures/entity/kobold/hand.png";
    }

    @Override
    public Vec3i getHandColor(int n) {
        String[] stringArray = PlayerGoblinEntity.getAppearanceDataParts(this);
         if (stringArray.length < 8) {
             return super.getHandColor(n);
         }

        return GoblinSkinColor.values()[Integer.parseInt(stringArray[7])].getColor();
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        GoblinEyeColor goblinEyeColor = GoblinEyeColor.values()[this.getRNG().nextInt(GoblinEyeColor.values().length)];
        this.syncedData.register(SYNCED_COLOR_RGB, new BlockPos(goblinEyeColor.getColor()));
        this.syncedData.register(SYNCED_COLOR_NAME, GoblinEntity.DEFAULT_SKIN_COLOR.name());
        this.syncedData.register(PREGNANT, false);
        this.syncedData.register(OWNER_UUID, "");
    }

    @Override
    public void startPromptedAction(String string, UUID uUID) {
         if ("anal".equals(string)) {
             this.beginSexWithPlayer(uUID);
             this.setCurrentAction(SexAction.NELSON_INTRO);
             this.syncActionAndModel(this.getCurrentModel(), SexAction.NELSON_INTRO);
             this.setCurrentModel(0);
         }

         if ("paizuri".equals(string)) {
             this.beginSexWithPlayer(uUID);
             this.setCurrentAction(SexAction.PAIZURI_START);
             this.syncActionAndModel(this.getCurrentModel(), SexAction.PAIZURI_START);
             this.setCurrentModel(0);
         }

    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public boolean onPlayerInteract(EntityPlayer entityPlayer) {
        Minecraft.getMinecraft().displayGuiScreen(new GirlActionMenuScreen(this, entityPlayer, new String[]{"anal", "paizuri"}, null, false));
        return true;
    }

    @Override
    public EntityPlayer resolveRenderedPlayer(EntityPlayer entityPlayer) {
        UUID uUID = this.getOwnerUuid();
         if (uUID == null) {
             return entityPlayer;
         }

        EntityPlayer entityPlayer2 = this.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer2 == null) {
             return entityPlayer;
         }

        return entityPlayer2;
    }

    @Override
    public boolean shouldCullWhenOccluded() {
        return this.getOwnerUuid() == null || !Minecraft.getMinecraft().player.getPersistentID().equals(this.getOwnerUuid());
    }

    @Override
    public boolean shouldMirrorPlayerActions() {
        return this.getOwnerUuid() == null;
    }

    @Override
    public Vec3d getRenderAnchorPosition(Vec3d vec3d, float f) {
        UUID uUID = this.getOwnerUuid();
         if (uUID == null) {
             return vec3d;
         }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             return vec3d;
         }

        Vec3d vec3d2 = entityPlayer.getPositionVector();
        Vec3d vec3d3 = new Vec3d(entityPlayer.lastTickPosX, entityPlayer.lastTickPosY, entityPlayer.lastTickPosZ);
        return MathUtil.lerp(vec3d3, vec3d2, (double)f);
    }

    void pickupPlayer(EntityPlayer entityPlayer) {
         if (this.getCurrentAction() != SexAction.NULL) {
             return;
         }

         if (this.getOwnerUuid() != null) {
             return;
         }

         if (GoblinEntity.isPlayerCarryingGirl(entityPlayer.getPersistentID())) {
             entityPlayer.sendStatusMessage(new TextComponentString("you are already carrying a Goblin"), true);
             return;
         }

        this.setOwnerUuid(entityPlayer.getPersistentID());
        this.setCurrentAction(SexAction.PICK_UP);
        this.setPickupTicks(45);
        EntityPlayer entityPlayer2 = this.getOwnerPlayer();
         if (entityPlayer2 == null) {
             return;
         }

         entityPlayer2.setNoGravity(true);
         entityPlayer2.noClip = true;
         if (this.world.isRemote) {
             return;
         }

        ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(false), (EntityPlayerMP)entityPlayer2);
    }

    @Override
    protected String createRandomAppearanceData(StringBuilder stringBuilder) {
        RandomizedAppearanceGirlEntity.appendRandomIntInclusive(stringBuilder, 3);
        RandomizedAppearanceGirlEntity.appendRandomIntInclusive(stringBuilder, 2);
        RandomizedAppearanceGirlEntity.appendRandomIntInclusive(stringBuilder, 2);
        RandomizedAppearanceGirlEntity.appendRandomIntInclusive(stringBuilder, 7);
        RandomizedAppearanceGirlEntity.appendRandomIntInclusive(stringBuilder, 7);
        RandomizedAppearanceGirlEntity.appendRandomIntInclusive(stringBuilder, 5);
        RandomizedAppearanceGirlEntity.appendRandomIntInclusive(stringBuilder, GoblinHairColor.values().length - 1);
        RandomizedAppearanceGirlEntity.appendRandomIntInclusive(stringBuilder, GoblinSkinColor.values().length - 1);
        RandomizedAppearanceGirlEntity.appendRandomIntInclusive(stringBuilder, GoblinEyeColor.values().length - 1);
        RandomizedAppearanceGirlEntity.appendPaddedInt(stringBuilder, 0);
        return stringBuilder.toString();
    }

    @Override
    public ArrayList<Integer> getAppearanceOptionCounts() {
        return new ArrayList<Integer>(){
            {
                this.add(4);
                this.add(3);
                this.add(3);
                this.add(16);
                this.add(16);
                this.add(6);
                this.add(GoblinHairColor.values().length);
                this.add(GoblinSkinColor.values().length);
                this.add(GoblinEyeColor.values().length);
            }
        };
    }

    @Override
    public List<Integer> getExtraAppearanceOptionCounts() {
        return Collections.singletonList(2);
    }

    @Override
    protected void reloadRenderers() {
        GoblinPlayerRenderer.clearBoneColorCache();
        GoblinNpcRenderer.clearBoneColorCache();
    }

    @Override
    public float getEyeHeight() {
        return 0.75f;
    }

    @Override
    public boolean shouldOverrideCamera() {
        return this.shouldBeAtTargetPos() || this.getOwnerUuid() != null;
    }

    @Override
    public boolean handleCameraRotation(SexAction sexAction, EntityPlayer entityPlayer) {
        UUID uUID = this.getOwnerUuid();
         if (uUID == null) {
             return false;
         }

        EntityPlayer entityPlayer2 = this.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer2 == null) {
             return false;
         }

        float f3 = entityPlayer.rotationYaw;
        float f2 = sexAction == SexAction.PICK_UP ? 180.0f : 0.0f;

        float f5 = entityPlayer2.rotationYaw - 90.0f + f2;
        float f6 = entityPlayer2.rotationYaw + 90.0f + f2;
         if (f3 < f5) {
             entityPlayer.rotationYaw = f5;
         }

         if (f3 > f6) {
             entityPlayer.rotationYaw = f6;
         }

        float f7 = entityPlayer.rotationPitch;
        float f = sexAction == SexAction.PICK_UP ? 0.0f : 37.5f;

        if (f7 > f) {
             entityPlayer.rotationPitch = f;
         }

        return true;
    }

    @Override
    public Vec3d adjustCameraPosition(Vec3d vec3d, float f) {
        UUID uUID = this.getOwnerUuid();
         if (uUID == null) {
             return vec3d;
         }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             return vec3d;
         }

        float f2 = MathUtil.lerp(entityPlayer.prevRenderYawOffset, entityPlayer.renderYawOffset, f);
        Vec3d vec3d2 = vec3d;
        float f3 = 135.0f;
        SexAction sexAction = this.getCurrentAction();
        if (sexAction == SexAction.PICK_UP) {
            vec3d2 = new Vec3d(vec3d.x, vec3d.y, -vec3d.z);
            f3 += 40.0f;
        } else if (sexAction != SexAction.START_THROWING) {
            vec3d2 = vec3d2.subtract(0.0, 2.0, 0.0);
        }
        vec3d2 = VectorUtil.rotateYaw(vec3d2, f2 + f3);
        return vec3d2;
    }

    @SideOnly(value=Side.CLIENT)
    void ensureCarriedPlayerSpawned() {
        EntityPlayer entityPlayer = this.getOwnerPlayer();
         if (entityPlayer == null) {
             return;
         }

        if (this.getCurrentAction() == SexAction.START_THROWING) {
            entityPlayer.isDead = false;
            if (!this.world.loadedEntityList.contains(entityPlayer)) {
                this.world.spawnEntity(entityPlayer);
            }
        }
    }

    @Override
    public void onUpdate() {
         GoblinEntity.updateLastAction(this);
         this.updateThrowWindup();
         this.updateOverheadCarry();
         super.onUpdate();
         if (!this.world.isRemote) {
             return;
         }

        this.ensureCarriedPlayerSpawned();
        SexAction sexAction = this.getCurrentAction();
        this.forceThirdPersonForNelson(sexAction);
        this.resetNelsonFastVariant(sexAction);
        this.lastAction = sexAction;
    }

    @Override
    public boolean shouldRenderInvisiblePlayer() {
        return this.getOwnerUuid() != null;
    }

    void updateOverheadCarry() {
        SexAction sexAction = this.getCurrentAction();
        if (sexAction == SexAction.THROWN) {
            return;
        }

        if (sexAction == SexAction.START_THROWING && this.getThrowTicks() > 15) {
            return;
        }

        UUID uUID = this.getOwnerUuid();
         if (uUID == null) {
             return;
         }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             return;
         }

        EntityPlayer entityPlayer2 = this.getOwnerPlayer();
         if (entityPlayer2 == null) {
             return;
         }

        entityPlayer2.noClip = true;
        entityPlayer2.setNoGravity(true);
        entityPlayer2.setPosition(entityPlayer.posX, entityPlayer.posY + 2.0, entityPlayer.posZ);
    }

    void updateThrowWindup() {
        int n = this.getThrowTicks();
         if (n == -1) {
             return;
         }

        this.setThrowTicks(++n);
        EntityPlayer entityPlayer = this.getOwnerPlayer();
         if (entityPlayer == null) {
             return;
         }

        if (n == 15) {
            float f2 = GoblinEntity.getOwnerPitch(this);
            float f = GoblinEntity.getOwnerYawHead(this);
            if (this.world.isRemote && this.isOwnedByLocalPlayer()) {
                AnimationInputLock.setInputEnabled(true);
            }

            Vec3d vec3d = GoblinEntity.rotateVector(new Vec3d(0.0, 0.0, 1.5), f2, f);
             entityPlayer.motionX = vec3d.x;
             entityPlayer.motionY = vec3d.y;
             entityPlayer.motionZ = vec3d.z;
             if (!this.world.isRemote) {
                 this.setSyncedYaw(f);
             }

        }
         entityPlayer.noClip = false;
         entityPlayer.setNoGravity(false);
         if (n == 39) {
             this.setThrowTicks(-1);
             this.setCurrentAction(SexAction.THROWN);
             this.setPartnerUuid(null);
             this.setOwnerUuid((UUID)null);
         }

    }

    @Override
    public void updateAITasks() {
        super.updateAITasks();
        GoblinEntity.updatePickupProgress(this);
        this.updateThrownOnGround();
        this.updateStandUp();
    }

    void updateStandUp() {
         if (this.getCurrentAction() != SexAction.STAND_UP) {
             return;
         }

         if (++this.standUpTicks < 37) {
             return;
         }

        this.standUpTicks = 0;
        this.setCurrentAction(SexAction.NULL);
    }

    void updateThrownOnGround() {
         if (this.getCurrentAction() != SexAction.THROWN) {
             return;
         }

        EntityPlayer entityPlayer = this.getOwnerPlayer();
         if (entityPlayer == null) {
             return;
         }

         if (!entityPlayer.onGround) {
             return;
         }

        int n = this.getTicksOnGround() + 1;
         this.setTicksOnGround(n);
         if (n < 30) {
             return;
         }

        this.setTicksOnGround(0);
        this.setCurrentAction(SexAction.STAND_UP);
    }

    @Override
    @Nullable
    public UUID getOwnerUuid() {
        String string = this.syncedData.get(OWNER_UUID);
         if ("".equals(string)) {
             return null;
         }

        try {
            return UUID.fromString(this.syncedData.get(OWNER_UUID));
        }
        catch (Exception exception) {
            exception.printStackTrace();
            return null;
        }
    }

    @Override
    public void setOwnerUuid(UUID uUID) {
         if (uUID == null) {
             this.syncedData.set(OWNER_UUID, "");
             return;
         }

        this.syncedData.set(OWNER_UUID, uUID.toString());
    }

    @Override
    public EntityPlayer getOwnerPlayer() {
        UUID uUID = this.getOwnerUuid();
         if (uUID == null) {
             return null;
         }

        return this.world.getPlayerEntityByUUID(uUID);
    }

    @Override
    public void setThrowTicks(int n) {
        this.throwTicks = n;
    }

    @Override
    public int getThrowTicks() {
        return this.throwTicks;
    }

    @Override
    public void setTicksOnGround(int n) {
        this.ticksOnGround = n;
    }

    @Override
    public int getTicksOnGround() {
        return this.ticksOnGround;
    }

    @Override
    public void setLastAction(SexAction sexAction) {
        this.lastAction = sexAction;
    }

    @Override
    public SexAction getLastAction() {
        return this.lastAction;
    }

    @Override
    public void setPickupTicks(int n) {
        this.pickupTicks = n;
    }

    @Override
    public int getPickupTicks() {
        return this.pickupTicks;
    }

    @Override
    public void resetAiTasks() {
         super.resetAiTasks();
         this.syncedData.set(PREGNANT, false);
         if (this.getOwnerUuid() == null) {
             return;
         }

        // BUGFIX (R-c2): capture the owner player before clearing the owner UUID — previously setOwnerUuid(null)
        // ran first, so getOwnerPlayer() always returned null and the owner's movement was never re-enabled.
        EntityPlayer entityPlayer = this.getOwnerPlayer();
        this.setOwnerUuid((UUID)null);
         if (entityPlayer == null) {
             return;
         }

        ModNetwork.network.sendTo((IMessage)new SetPlayerMovementPacket(true), (EntityPlayerMP)entityPlayer);
    }

    @SideOnly(value=Side.CLIENT)
    void resetNelsonFastVariant(SexAction sexAction) {
        if (sexAction == SexAction.NELSON_FAST && this.lastAction != SexAction.NELSON_FAST) {
            this.nelsonFastAltVariant = false;
        }
    }

    @SideOnly(value=Side.CLIENT)
    void forceThirdPersonForNelson(SexAction sexAction) {
        Minecraft minecraft = Minecraft.getMinecraft();
         if (!minecraft.player.getPersistentID().equals(this.getPartnerUuid())) {
             return;
         }

         if (minecraft.gameSettings.thirdPersonView != 0) {
             return;
         }

         switch (sexAction) {
             case NELSON_CUM: 
             case NELSON_FAST: 
             case NELSON_INTRO: 
             case NELSON_SLOW: {
                 minecraft.gameSettings.thirdPersonView = 2;
                 break;
             }
             default: {
                 return;
             }
         }

    }

    @Override
    public void applyAppearanceIndices(List<Integer> list) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int n : list) {
            RandomizedAppearanceGirlEntity.appendPaddedInt(stringBuilder, n);
        }
        RandomizedAppearanceGirlEntity.appendPaddedInt(stringBuilder, 1);
        this.syncedData.set(SYNCED_APPEARANCE_DATA, stringBuilder.toString());
    }

    @Override
    @Nullable
    protected SexAction getAlternateAction(SexAction sexAction) {
        switch (sexAction) {
            case NELSON_SLOW: {
                return SexAction.NELSON_FAST;
            }
            case PAIZURI_IDLE:
            case PAIZURI_SLOW: {
                return SexAction.PAIZURI_FAST;
            }
            case BREEDING_SLOW_0: {
                return SexAction.BREEDING_FAST_0;
            }
            case BREEDING_SLOW_2: {
                return SexAction.BREEDING_FAST_2;
            }
        }
        return null;
    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        SexAction sexAction2 = this.getCurrentAction();
        // while (or right after) a cum animation, don't allow switching back to the slow/fast variants
        if (sexAction2 == SexAction.PAIZURI_CUM && (sexAction == SexAction.PAIZURI_SLOW || sexAction == SexAction.PAIZURI_FAST)) {
            return;
        }

        if (sexAction2 == SexAction.NELSON_CUM && (sexAction == SexAction.NELSON_SLOW || sexAction == SexAction.NELSON_FAST)) {
            return;
        }

        if (sexAction2 == SexAction.BREEDING_CUM_0 && (sexAction == SexAction.BREEDING_SLOW_0 || sexAction == SexAction.BREEDING_FAST_0)) {
            return;
        }

        if (sexAction == SexAction.PAIZURI_START && !this.world.isRemote) {
            this.setupPaizuriScene();
        }

        if (sexAction == SexAction.NELSON_INTRO && !this.world.isRemote) {
            this.setupNelsonScene();
        }

        if (sexAction == SexAction.NELSON_CUM) {
            this.syncedData.set(PREGNANT, true);
        } else if (sexAction2 == SexAction.NELSON_CUM) {
            this.syncedData.set(PREGNANT, false);
        }

        super.setCurrentAction(sexAction);
    }

    void setupNelsonScene() {
        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(this.getPartnerUuid());
         if (entityPlayer == null) {
             return;
         }

        this.setSyncedYaw(entityPlayer.rotationYaw);
        this.noClip = true;
        this.setNoGravity(true);
        entityPlayer.setNoGravity(true);
        entityPlayer.noClip = true;
        entityPlayer.setPositionAndUpdate(entityPlayer.posX, entityPlayer.posY, entityPlayer.posZ - 1.0);
    }

    void setupPaizuriScene() {
        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(this.getPartnerUuid());
         if (entityPlayer == null) {
             return;
         }

        this.setSyncedYaw(entityPlayer.rotationYaw + 180.0f);
        this.noClip = true;
        this.setNoGravity(true);
        entityPlayer.setNoGravity(true);
        entityPlayer.noClip = true;
        entityPlayer.setPositionAndUpdate(entityPlayer.posX, entityPlayer.posY - 0.5, entityPlayer.posZ - (double)0.6f);
        entityPlayer.rotationPitch = 70.0f;
        entityPlayer.prevRotationPitch = 70.0f;
    }

    @Override
    public boolean canBeInteractedWith() {
        return this.getOwnerUuid() == null;
    }

    @Override
    public void onPlayerLoggedOut(EntityPlayer entityPlayer) {
         if (!entityPlayer.getPersistentID().equals(this.getOwnerUuid())) {
             return;
         }

        ResetGirlPacket.Handler.resetGirl(this);
        this.setShouldBeAtTargetPos(false);
        this.setCurrentAction(SexAction.NULL);
        this.setOwnerUuid((UUID)null);
    }

    @Override
    protected SexAction getOrgasmAction(SexAction sexAction) {
        switch (sexAction) {
            case NELSON_FAST:
            case NELSON_SLOW: {
                return SexAction.NELSON_CUM;
            }
            case PAIZURI_SLOW:
            case PAIZURI_FAST:
            case PAIZURI_FAST_CONTINUES: {
                return SexAction.PAIZURI_CUM;
            }
            case BREEDING_1: {
                return SexAction.BREEDING_CUM_1;
            }
            case BREEDING_SLOW_2:
            case BREEDING_FAST_2: {
                return SexAction.BREEDING_CUM_2;
            }
        }
        return null;
    }

    @Override
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        if (this.world instanceof com.trolmastercard.sexmod.network.DummyWorldClient) {
            return PlayState.STOP;
        }
        String controllerName = animationEvent.getController().getName();
        switch (controllerName) {
            case "eyes": {
                if (this.getCurrentAction() == SexAction.NULL && this.getCurrentAction().autoBlink) {
                    this.playAnimation("animation.goblin.blink", true, animationEvent);
                } else {
                    this.playAnimation("animation.goblin.null", true, animationEvent);
                }
                break;
            }
            case "movement": {
                if (this.getCurrentAction() != SexAction.NULL) {
                    this.playAnimation("animation.goblin.null", true, animationEvent);
                    break;
                }
                if (this.playerRiding) {
                    this.playAnimation("animation.goblin.sit", true, animationEvent);
                    break;
                }
                if (this.movementController.getCurrentAnimation() != null && this.movementController.getCurrentAnimation().animationName.contains("fly") && this.playerOnGround) {
                    this.flyAnimAltVariant = !this.flyAnimAltVariant;
                }
                if (!this.playerOnGround) {
                    this.playAnimation("animation.goblin.fly" + (this.flyAnimAltVariant ? "2" : ""), true, animationEvent);
                    break;
                }
                if (Math.abs(this.playerMovementDirection.x) + Math.abs(this.playerMovementDirection.y) > 0.0f) {
                    if (this.playerSprinting) {
                        this.movementController.setAnimationSpeed(1.2f);
                        this.playAnimation("animation.goblin.running", true, animationEvent);
                    } else if (this.playerMovementDirection.y >= -0.1f) {
                        this.movementController.setAnimationSpeed(2.0);
                        this.playAnimation("animation.goblin.walk", true, animationEvent);
                    } else {
                        this.movementController.setAnimationSpeed(1.5);
                        this.playAnimation("animation.goblin.backwards_walk", true, animationEvent);
                    }
                } else {
                    this.playAnimation("animation.goblin.idle", true, animationEvent);
                }
                break;
            }
            case "action": {
                Minecraft minecraft = Minecraft.getMinecraft();
                String personView = minecraft.player.getPersistentID().equals(this.getOwnerUuid()) && minecraft.gameSettings.thirdPersonView == 0 ? "1" : "3";
                switch (this.getCurrentAction()) {
                    case NELSON_CUM: {
                        this.playAnimation("animation.goblin.nelson_cum", true, animationEvent);
                        break;
                    }
                    case NELSON_FAST: {
                        this.playAnimation("animation.goblin.nelson_fast" + (this.nelsonFastAltVariant ? "c" : "s"), true, animationEvent);
                        break;
                    }
                    case NELSON_INTRO: {
                        this.playAnimation("animation.goblin.nelson_intro", true, animationEvent);
                        break;
                    }
                    case NELSON_SLOW: {
                        this.playAnimation("animation.goblin.nelson_slow" + (this.nelsonSlowAltVariant ? "" : "2"), true, animationEvent);
                        break;
                    }
                    case PAIZURI_IDLE: {
                        this.playAnimation("animation.goblin.paizuri_idle", true, animationEvent);
                        break;
                    }
                    case PAIZURI_SLOW: {
                        this.playAnimation("animation.goblin.paizuri_slow" + this.paizuriAnimSuffix, true, animationEvent);
                        break;
                    }
                    case BREEDING_SLOW_0: {
                        this.playAnimation("animation.goblin.breeding_slow_1" + (this.breedingSlowLeftVariant ? "l" : "r"), true, animationEvent);
                        break;
                    }
                    case BREEDING_SLOW_2: {
                        this.playAnimation("animation.goblin.breeding_slow_3", true, animationEvent);
                        break;
                    }
                    case PAIZURI_FAST: {
                        this.playAnimation("animation.goblin.paizuri_fast", true, animationEvent);
                        break;
                    }
                    case PAIZURI_FAST_CONTINUES: {
                        this.playAnimation("animation.goblin.paizuri_fast_countinues", true, animationEvent);
                        break;
                    }
                    case BREEDING_1: {
                        this.playAnimation("animation.goblin.breeding_2", true, animationEvent);
                        break;
                    }
                    case BREEDING_FAST_2: {
                        this.playAnimation("animation.goblin.breeding_fast_3", true, animationEvent);
                        break;
                    }
                    case SHOULDER_IDLE: {
                        this.playAnimation("animation.goblin.shoulder_idle", true, animationEvent);
                        break;
                    }
                    case PICK_UP: {
                        this.playAnimation(String.format("animation.goblin.pick_up_%sperson", personView), true, animationEvent);
                        break;
                    }
                    case START_THROWING: {
                        this.playAnimation(String.format("animation.goblin.throw_%sperson", personView), true, animationEvent);
                        break;
                    }
                    case THROWN: {
                        this.playAnimation("animation.goblin.thrown", true, animationEvent);
                        break;
                    }
                    case NULL: {
                        this.playAnimation("animation.goblin.null", true, animationEvent);
                        break;
                    }
                    case STAND_UP: {
                        this.playAnimation("animation.goblin.stand_up", false, animationEvent);
                        break;
                    }
                    case STRIP: {
                        this.playAnimation("animation.goblin.strip", false, animationEvent);
                        break;
                    }
                    case ATTACK: {
                        this.playAnimation("animation.goblin.attack" + this.attackTransformVariant, false, animationEvent);
                        break;
                    }
                    case BOW: {
                        this.playAnimation("animation.goblin.bowcharge", false, animationEvent);
                        break;
                    }
                    case SIT: {
                        this.playAnimation("animation.goblin.sit", true, animationEvent);
                        break;
                    }
                    case BREEDING_INTRO_0: {
                        this.playAnimation("animation.goblin.breeding_intro_1", true, animationEvent);
                        break;
                    }
                    case BREEDING_INTRO_1: {
                        this.playAnimation("animation.goblin.breeding_intro_2", true, animationEvent);
                        break;
                    }
                    case BREEDING_INTRO_2: {
                        this.playAnimation("animation.goblin.breeding_intro_3", true, animationEvent);
                        break;
                    }
                    case BREEDING_FAST_0: {
                        this.playAnimation("animation.goblin.breeding_fast_1" + (this.breedingFastAltVariant ? "c" : "s"), true, animationEvent);
                        break;
                    }
                    case BREEDING_CUM_0: {
                        this.playAnimation("animation.goblin.breeding_cum_1", true, animationEvent);
                        break;
                    }
                    case BREEDING_CUM_1: {
                        this.playAnimation("animation.goblin.breeding_cum_2", true, animationEvent);
                        break;
                    }
                    case BREEDING_CUM_2: {
                        this.playAnimation("animation.goblin.breeding_cum_3", true, animationEvent);
                        break;
                    }
                    case PAIZURI_START: {
                        this.playAnimation("animation.goblin.paizuri_start", true, animationEvent);
                        break;
                    }
                    case PAIZURI_CUM: {
                        this.playAnimation("animation.goblin.paizuri_cum", true, animationEvent);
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
                case "catchEh": {
                    this.displayChatLocally("ehh..");
                    this.playRandomSound(com.trolmastercard.sexmod.init.ModSounds.MISC_PLOB);
                    break;
                }
                case "catchAkward": {
                    this.displayChatLocally("awkward..");
                    this.playRandomSound(com.trolmastercard.sexmod.init.ModSounds.MISC_PLOB);
                    break;
                }
                case "catchWell": {
                    this.displayChatLocally("well...");
                    this.playRandomSound(com.trolmastercard.sexmod.init.ModSounds.MISC_PLOB);
                    break;
                }
                case "catchRather": {
                    this.displayChatLocally("would you rather have this stupid... thing?");
                    this.playRandomSound(com.trolmastercard.sexmod.init.ModSounds.MISC_PLOB);
                    break;
                }
                case "catchMe": {
                    this.displayChatLocally("...or use me?~");
                    this.playRandomSound(com.trolmastercard.sexmod.init.ModSounds.MISC_PLOB);
                    break;
                }
                case "catchDone": {
                    if ("bj".equals(this.syncedData.get(QUEUED_ACTION))) {
                        this.setCurrentAction(SexAction.CATCH_BJ);
                    }
                    break;
                }
                case "catchBjDone": {
                    this.setCurrentAction(SexAction.CATCH_BJ_IDLE);
                    if (this.isLocalPlayerPartner()) {
                        openActionMenu(Minecraft.getMinecraft().player, this, new String[]{"use her", "take ur stuff back"}, null, false);
                    }
                    break;
                }
                case "paizuriChoice": {
                    this.displayChatLocally("good choice!~");
                    this.playRandomSound(com.trolmastercard.sexmod.init.ModSounds.MISC_PLOB);
                    break;
                }
                case "paizuriBoth": {
                    this.displayChatLocally("...for both of us!");
                    this.playRandomSound(com.trolmastercard.sexmod.init.ModSounds.MISC_PLOB);
                    break;
                }
                case "paizruiUse": {
                    this.displayChatLocally("now use me like a fuck toy!~");
                    this.playRandomSound(com.trolmastercard.sexmod.init.ModSounds.MISC_PLOB);
                    break;
                }
                case "paizuriSwitch": {
                    if (!this.getRNG().nextBoolean()) {
                        this.paizuriAnimSuffix = "".equals(this.paizuriAnimSuffix) ? "2" : "";
                    }
                    break;
                }
                case "touch": {
                    this.playRandomSoundAt(com.trolmastercard.sexmod.init.ModSounds.MISC_TOUCH, 3.0f);
                    break;
                }
                case "pound": {
                    this.playRandomSound(com.trolmastercard.sexmod.init.ModSounds.MISC_POUNDING);
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.addProgress(0.04f);
                    }
                    break;
                }
                case "paizuri_startDone": {
                    this.setCurrentAction(SexAction.PAIZURI_IDLE);
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "paizuriFastDone": {
                    this.setCurrentAction(SexAction.PAIZURI_SLOW);
                    break;
                }
                case "paizuriFastReady": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.PAIZURI_FAST_CONTINUES);
                    }
                    break;
                }
                case "paizuriFastContinuesReady":
                case "neslon_fastBackSwitch": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.resetAnimationControllers();
                    }
                    break;
                }
                case "smallPound": {
                    this.playRandomSoundAt(com.trolmastercard.sexmod.init.ModSounds.MISC_POUNDING, 0.25f);
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.addProgress(0.02f);
                    }
                    break;
                }
                case "paizruiCam": {
                    if (this.isLocalPlayerPartner()) {
                        EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                        entityPlayerSP.rotationPitch = 70.0f;
                        entityPlayerSP.prevRotationPitch = 70.0f;
                    }
                    break;
                }
                case "blackScreen": {
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.ScreenWipeTransitionOverlay.start();
                    }
                    break;
                }
                case "cumSound": {
                    this.playRandomSoundAt(com.trolmastercard.sexmod.init.ModSounds.MISC_SMALLINSERTS, 3.0f);
                    break;
                }
                case "jumpCam": {
                    if (this.isLocalPlayerPartner()) {
                        Minecraft minecraft = Minecraft.getMinecraft();
                        minecraft.player.rotationYaw = this.getSyncedYaw() + 170.0f;
                        minecraft.player.rotationPitch = -20.0f;
                        minecraft.player.rotationYawHead = minecraft.player.rotationYaw;
                        minecraft.gameSettings.thirdPersonView = 2;
                    }
                    break;
                }
                case "breedingHmm": {
                    if (this.isLocalPlayerPartner()) {
                        Minecraft minecraft = Minecraft.getMinecraft();
                        minecraft.player.rotationYaw = this.getSyncedYaw() + 180.0f;
                        minecraft.player.rotationPitch = -15.0f;
                        minecraft.player.rotationYawHead = minecraft.player.rotationYaw;
                        minecraft.gameSettings.thirdPersonView = 0;
                    }
                    this.displayChatLocally("hmm...");
                    this.playRandomSound(com.trolmastercard.sexmod.init.ModSounds.MISC_PLOB);
                    break;
                }
                case "breedingFound": {
                    this.displayChatLocally("guess we found a worthy breeding partner!");
                    this.playRandomSound(com.trolmastercard.sexmod.init.ModSounds.MISC_PLOB);
                    break;
                }
                case "breedingEnough": {
                    this.displayChatLocally("Eh.. go pin him down, before he runs off!");
                    this.playRandomSound(com.trolmastercard.sexmod.init.ModSounds.MISC_PLOB);
                    break;
                }
                case "breedingCam2": {
                    if (this.isLocalPlayerPartner()) {
                        Minecraft minecraft = Minecraft.getMinecraft();
                        minecraft.gameSettings.thirdPersonView = 2;
                        minecraft.player.rotationYaw = this.getSyncedYaw() - 120.0f;
                        minecraft.player.rotationPitch = -30.0f;
                    }
                }
                case "breedingIntroDone": {
                    this.setCurrentAction(SexAction.BREEDING_SLOW_0);
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "breeding_slow1Done": {
                    if (this.getRNG().nextBoolean()) {
                        this.breedingSlowLeftVariant = !this.breedingSlowLeftVariant;
                    }
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.BREEDING_FAST_0);
                        this.breedingFastAltVariant = false;
                    }
                    break;
                }
                case "breeding_fast1Done": {
                    this.setCurrentAction(SexAction.BREEDING_SLOW_0);
                    if (this.isLocalPlayerPartner()) {
                        this.breedingFastAltVariant = false;
                    }
                    break;
                }
                case "breeding_fast1Ready": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.breedingFastAltVariant = true;
                        this.resetAnimationControllers();
                        this.actionController.tickOffset = 0.0;
                    }
                    break;
                }
                case "cum": {
                    this.playRandomSoundAt(com.trolmastercard.sexmod.init.ModSounds.MISC_SMALLINSERTS, 2.0f);
                    break;
                }
                case "breeding_intro_3Done": {
                    this.setCurrentAction(SexAction.BREEDING_SLOW_2);
                    break;
                }
                case "breeding_3_wiggle": {
                    if (this.getRNG().nextBoolean()) {
                        this.actionController.tickOffset = 0.0;
                    }
                    break;
                }
                case "breeding_fast_3Done": {
                    if (this.isLocalPlayerPartner() && !AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.BREEDING_SLOW_2);
                    }
                    break;
                }
                case "breeding_intro_2Done": {
                    this.setCurrentAction(SexAction.BREEDING_1);
                    break;
                }
                case "breeding_cumCam": {
                    if (this.isLocalPlayerPartner()) {
                        Minecraft minecraft = Minecraft.getMinecraft();
                        minecraft.gameSettings.thirdPersonView = 0;
                        minecraft.player.rotationYaw = this.getSyncedYaw() + 180.0f;
                        minecraft.player.rotationPitch = -15.0f;
                        minecraft.player.rotationYawHead = minecraft.player.rotationYaw;
                        minecraft.gameSettings.thirdPersonView = 0;
                    }
                    break;
                }
                case "neslon_introDone": {
                    this.setCurrentAction(SexAction.NELSON_SLOW);
                    if (this.isLocalPlayerPartner()) {
                        com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "nelson_slowDone": {
                    if (this.getRNG().nextBoolean()) {
                        this.nelsonSlowAltVariant = !this.nelsonSlowAltVariant;
                    }
                    break;
                }
                case "neslon_fastSwitch": {
                    if (this.isLocalPlayerPartner()) {
                        if (AnimationInputLock.sneaking) {
                            this.nelsonFastAltVariant = true;
                        }
                    } else {
                        this.nelsonFastAltVariant = true;
                    }
                    break;
                }
                case "nelsonFastDone": {
                    this.nelsonFastAltVariant = false;
                    if (this.isLocalPlayerPartner()) {
                        this.setCurrentAction(SexAction.NELSON_SLOW);
                    }
                    break;
                }
                case "paizuriCumDone":
                case "nelson_cumDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.endInteraction();
                        this.setCurrentAction(SexAction.NULL);
                    }
                    break;
                }
            }
        };
        this.actionController.registerSoundListener(iSoundListener);
        this.movementController.transitionLengthTicks = 2.0;
        animationData.addAnimationController(this.actionController);
        animationData.addAnimationController(this.movementController);
        animationData.addAnimationController(this.eyesController);
    }

    public static class a {
        HashSet<EntityPlayer> manualRenderedPlayers = new HashSet<>();

        @SideOnly(value=Side.CLIENT)
        @SubscribeEvent
        public void onRenderHand(RenderHandEvent renderHandEvent) {
            PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwner(Minecraft.getMinecraft().player);
             if (playerGirlEntity == null) {
                 return;
             }

             if (!(playerGirlEntity instanceof IPlayerOwnedGirl)) {
                 return;
             }

             if (((IPlayerOwnedGirl)playerGirlEntity).getOwnerUuid() != null) {
                 renderHandEvent.setCanceled(true);
             }

        }

        @SubscribeEvent
        public void onPlayerTick(TickEvent.PlayerTickEvent playerTickEvent) {
            EntityPlayer entityPlayer = playerTickEvent.player;
             if (entityPlayer == null) {
                 return;
             }

            this.updateCarriedPlayerPosition(entityPlayer);
        }

        @SideOnly(value=Side.CLIENT)
        @SubscribeEvent
        public void onRenderTick(TickEvent.RenderTickEvent renderTickEvent) {
             if (renderTickEvent.phase == TickEvent.Phase.END) {
                 return;
             }

            EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
             if (entityPlayerSP == null) {
                 return;
             }

            this.updateCarriedPlayerPosition(entityPlayerSP);
        }

        void updateCarriedPlayerPosition(EntityPlayer entityPlayer) {
            PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwner(entityPlayer);
             if (!(playerGirlEntity instanceof PlayerGoblinEntity)) {
                 return;
             }

            SexAction sexAction = playerGirlEntity.getCurrentAction();
             if (sexAction == SexAction.THROWN) {
                 return;
             }

            if (sexAction == SexAction.START_THROWING && ((IPlayerOwnedGirl)playerGirlEntity).getThrowTicks() > 15) {
                return;
            }

            UUID uUID = ((PlayerGoblinEntity)playerGirlEntity).getOwnerUuid();
             if (uUID == null) {
                 return;
             }

            EntityPlayer entityPlayer2 = entityPlayer.world.getPlayerEntityByUUID(uUID);
             if (entityPlayer2 == null) {
                 return;
             }

            entityPlayer.noClip = true;
            entityPlayer.setNoGravity(true);
            // BUG (suspected): player-as-goblin rendering state leaking into the vanilla player — noClip/noGravity are
            // re-applied every tick here and in updateOverheadCarry, but only updateThrowWindup (throw path) or
            // ResetGirlPacket.Handler.resetPlayer reset them; if the goblin entity vanishes mid-carry (unload/despawn)
            // without a reset, the carried player keeps noClip+noGravity forever.
            playerGirlEntity.noClip = true;
            playerGirlEntity.setNoGravity(true);
            entityPlayer.setPosition(entityPlayer2.posX, entityPlayer2.posY + 2.0, entityPlayer2.posZ);
            entityPlayer.lastTickPosX = entityPlayer2.lastTickPosX;
            entityPlayer.lastTickPosY = entityPlayer2.lastTickPosY + 2.0;
            entityPlayer.lastTickPosZ = entityPlayer2.lastTickPosZ;
        }

        @SideOnly(value=Side.CLIENT)
        @SubscribeEvent
        public void onRenderWorldLast(RenderWorldLastEvent renderWorldLastEvent) {
            Minecraft minecraft = Minecraft.getMinecraft();
            RenderManager renderManager = minecraft.getRenderManager();
            EntityPlayerSP entityPlayerSP = minecraft.player;
             if (minecraft.player == null) {
                 return;
             }

            Vec3d vec3d = entityPlayerSP.getPositionVector();
            for (EntityPlayer entityPlayer : this.manualRenderedPlayers) {
                Vec3d vec3d2 = entityPlayer.getPositionVector();
                Vec3d vec3d3 = vec3d2.subtract(vec3d);
                renderManager.renderEntity(entityPlayer, vec3d3.x, vec3d3.y, vec3d3.z, 69.0f, renderWorldLastEvent.getPartialTicks(), true);
            }
            GlStateManager.enableLighting();
            GlStateManager.enableDepth();
            GlStateManager.enableAlpha();
        }

        @SideOnly(value=Side.CLIENT)
        @SubscribeEvent
        public void onRenderTickVisibility(TickEvent.RenderTickEvent renderTickEvent) {
            if (renderTickEvent.phase == TickEvent.Phase.START) {
                this.collectGoblinPlayers();
            } else {
                this.markPlayersDead();
            }
        }

        @SideOnly(value=Side.CLIENT)
        void markPlayersDead() {
            // BUG (suspected): player-as-goblin rendering state leaking into the vanilla player — players rendered
            // manually via onRenderWorldLast are marked isDead so the vanilla renderer skips them; if the goblin
            // entity disappears between markPlayersDead and the next collectGoblinPlayers pass (which re-sets
            // isDead=false), the player stays isDead and is removed from the client world with nothing re-spawning it
            // (ensureCarriedPlayerSpawned only runs while the goblin exists with action START_THROWING).
            for (EntityPlayer entityPlayer : this.manualRenderedPlayers) {
                entityPlayer.isDead = true;
            }
        }

        @SideOnly(value=Side.CLIENT)
        void collectGoblinPlayers() {
            this.manualRenderedPlayers.clear();
            Minecraft minecraft = Minecraft.getMinecraft();
            EntityPlayerSP entityPlayerSP = minecraft.player;
             if (minecraft.world == null) {
                 return;
             }

            for (EntityPlayer entityPlayer : minecraft.world.playerEntities) {
                 if (entityPlayer == entityPlayerSP) {
                     continue;
                 }

                PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwner(entityPlayer);
                 if (!(playerGirlEntity instanceof PlayerGoblinEntity)) {
                     continue;
                 }

                PlayerGoblinEntity playerGoblinEntity = (PlayerGoblinEntity)playerGirlEntity;
                 if (playerGoblinEntity.getOwnerUuid() == null) {
                     continue;
                 }

                SexAction sexAction = playerGoblinEntity.getCurrentAction();
                if (sexAction == SexAction.THROWN || sexAction == SexAction.START_THROWING) {
                    // the thrown player is rendered manually in onRenderWorldLast instead
                    return;
                }

                this.manualRenderedPlayers.add(entityPlayer);
                entityPlayer.isDead = false;
            }
        }

        @SubscribeEvent
        public void onEntityInteract(PlayerInteractEvent.EntityInteract entityInteract) {
            EntityPlayer entityPlayer = entityInteract.getEntityPlayer();
             if (!entityPlayer.isSneaking()) {
                 return;
             }

             if (!(entityInteract.getTarget() instanceof EntityPlayer)) {
                 return;
             }

            PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(entityInteract.getTarget().getPersistentID());
             if (!(playerGirlEntity instanceof PlayerGoblinEntity)) {
                 return;
             }

            PlayerGirlEntity playerGirlEntity2 = PlayerGirlEntity.getGirlByOwnerUuid(entityPlayer.getPersistentID());
             if (playerGirlEntity2 != null) {
                 return;
             }

            ((PlayerGoblinEntity)playerGirlEntity).pickupPlayer(entityInteract.getEntityPlayer());
        }

    }
}

