/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.EyeAndKoboldColor;
import com.trolmastercard.sexmod.client.gui.GirlActionMenuScreen;
import com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay;
import com.trolmastercard.sexmod.client.gui.ScreenWipeTransitionOverlay;
import com.trolmastercard.sexmod.entity.GirlSpecificPlayerGirlEntity;
import com.trolmastercard.sexmod.entity.IKoboldNest;
import com.trolmastercard.sexmod.entity.RandomizedAppearanceGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.model.GirlHandModel;
import com.trolmastercard.sexmod.model.KoboldGoblinHandModel;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.network.TeleportPlayerPacket;
import com.trolmastercard.sexmod.render.KoboldNpcRenderer;
import com.trolmastercard.sexmod.render.KoboldPlayerRenderer;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.VectorUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.resource.GeckoLibCache;
import software.bernie.geckolib3.util.MatrixStack;

public class PlayerKoboldEntity
extends GirlSpecificPlayerGirlEntity
implements IKoboldNest {
    public static final EyeAndKoboldColor DEFAULT_COLOR = EyeAndKoboldColor.PURPLE;
    public static final DataParameter<Float> SIZE = EntityDataManager.createKey(PlayerKoboldEntity.class, DataSerializers.FLOAT).getSerializer().createKey(122);
    boolean unusedFlag1 = false;
    boolean unusedFlag3 = true;
    boolean unusedFlag2 = false;
    int unusedCounter = 0;

    protected PlayerKoboldEntity(World world) {
        super(world);
    }

    public PlayerKoboldEntity(World world, UUID uUID) {
        super(world, uUID);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        EyeAndKoboldColor eyeAndKoboldColor = EyeAndKoboldColor.values()[this.getRNG().nextInt(EyeAndKoboldColor.values().length)];
        this.syncedData.register(SYNCED_COLOR_RGB, new BlockPos(eyeAndKoboldColor.getMainColor()));
        this.syncedData.register(SYNCED_COLOR_NAME, DEFAULT_COLOR.name());
        this.syncedData.register(SIZE, Float.valueOf(0.0f));
    }

    @Override
    public AxisAlignedBB getPlayerBoundingBox(EntityPlayer entityPlayer) {
        float f = 0.6f;
        float f2 = 0.9f;
        float f3 = f / 2.0f;
        return new AxisAlignedBB(entityPlayer.posX - (double)f3, entityPlayer.posY, entityPlayer.posZ - (double)f3, entityPlayer.posX + (double)f3, entityPlayer.posY + (double)f2, entityPlayer.posZ + (double)f3);
    }

    @Override
    public void applyAppearanceIndices(List<Integer> list) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < list.size(); ++i) {
            int n = list.get(i);
            switch (i) {
                case 0: {
                    this.syncedData.set(SIZE, n / 100.0f * 0.25f);
                    break;
                }
                case 1: {
                    this.syncedData.set(SYNCED_COLOR_NAME, EyeAndKoboldColor.values()[n].toString());
                    break;
                }
                case 2: {
                    this.syncedData.set(SYNCED_COLOR_RGB, new BlockPos(EyeAndKoboldColor.values()[n].getMainColor()));
                    break;
                }
                default: {
                    RandomizedAppearanceGirlEntity.appendPaddedInt(stringBuilder, n);
                }
            }
        }
        this.syncedData.set(SYNCED_APPEARANCE_DATA, stringBuilder.toString());
        if (this.world.isRemote) {
            KoboldPlayerRenderer.clearBoneColorCache();
        }
    }

    @Override
    public ArrayList<Integer> getCurrentAppearanceIndices() {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        arrayList.add(Math.round(this.syncedData.get(SIZE).floatValue() * 100.0f / 0.25f));
        arrayList.add(EyeAndKoboldColor.indexOf(EyeAndKoboldColor.safeValueOf((String)this.syncedData.get(SYNCED_COLOR_NAME))));
        arrayList.add(EyeAndKoboldColor.indexOf(EyeAndKoboldColor.safeValueOf((Vec3i)this.syncedData.get(SYNCED_COLOR_RGB))));
        return arrayList;
    }

    @Override
    protected String createRandomAppearanceData(StringBuilder stringBuilder) {
        RandomizedAppearanceGirlEntity.appendRandomIntExclusive(stringBuilder, 8);
        RandomizedAppearanceGirlEntity.appendRandomIntExclusive(stringBuilder, 3);
        RandomizedAppearanceGirlEntity.appendGaussianValue(stringBuilder);
        RandomizedAppearanceGirlEntity.appendGaussianValue(stringBuilder);
        RandomizedAppearanceGirlEntity.appendRandomIntInclusive(stringBuilder, 2);
        RandomizedAppearanceGirlEntity.appendRandomIntInclusive(stringBuilder, 2);
        RandomizedAppearanceGirlEntity.appendRandomIntInclusive(stringBuilder, 1);
        RandomizedAppearanceGirlEntity.appendRandomIntInclusive(stringBuilder, 1);
        return stringBuilder.toString();
    }

    @Override
    public ArrayList<Integer> getAppearanceOptionCounts() {
        return new ArrayList<Integer>(){
            {
                this.add(101);
                this.add(EyeAndKoboldColor.values().length);
                this.add(EyeAndKoboldColor.values().length);
                this.add(8);
                this.add(3);
                this.add(101);
                this.add(101);
                this.add(3);
                this.add(3);
                this.add(4);
                this.add(2);
            }
        };
    }

    @Override
    protected void reloadRenderers() {
        KoboldPlayerRenderer.clearBoneColorCache();
        KoboldNpcRenderer.clearBoneColorCache();
    }

    @Override
    public float getNameplateOffset() {
        float f = 0.25f - this.syncedData.get(SIZE).floatValue();
        return 1.4f - f;
    }

    @Override
    public void startPromptedAction(String string, UUID uUID) {
         if ("anal".equals(string)) {
             this.beginSexWithPlayer(uUID);
             this.setCurrentAction(SexAction.KOBOLD_ANAL_START);
             this.syncActionAndModel(this.getCurrentModel(), SexAction.KOBOLD_ANAL_START);
             this.setCurrentModel(0);
         }

         if ("oral".equals(string)) {
             this.beginSexWithPlayer(uUID);
             this.setCurrentAction(SexAction.STARTBLOWJOB);
             this.syncActionAndModel(this.getCurrentModel(), SexAction.STARTBLOWJOB);
             this.setCurrentModel(0);
         }

         if ("mating".equals(string)) {
             this.beginSexWithPlayer(uUID);
             this.setCurrentAction(SexAction.MATING_PRESS_START);
             this.syncActionAndModel(this.getCurrentModel(), SexAction.MATING_PRESS_START);
             this.setCurrentModel(0);
         }

    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public boolean onPlayerInteract(EntityPlayer entityPlayer) {
        Minecraft.getMinecraft().displayGuiScreen(new GirlActionMenuScreen(this, entityPlayer, new String[]{"anal", "oral", "mating"}, null, false));
        return true;
    }

    @Override
    public boolean hasRoofAbove() {
        boolean bl;
        Block block = this.world.getBlockState(this.getPosition().add(0, 1, 0)).getBlock();
         bl = !block.isPassable(this.world, this.getPosition().add(0, 1, 0));

        return bl;
    }

    @Override
    protected MatrixStack transformBoneMatrix(MatrixStack matrixStack) {
        float f = 0.25f - this.syncedData.get(SIZE).floatValue();
        matrixStack.scale(1.0f - f, 1.0f - f, 1.0f - f);
        return matrixStack;
    }

    @Override
    protected float adjustCameraHeight(float f) {
        float f2 = 1.0f - (0.25f - this.syncedData.get(SIZE).floatValue());
        return f * f2;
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
        try {
            return EyeAndKoboldColor.valueOf((String)this.syncedData.get(SYNCED_COLOR_NAME)).getMainColor();
        }
        catch (Exception exception) {
            exception.printStackTrace();
            return super.getHandColor(n);
        }
    }

    @Override
    @Nullable
    protected SexAction getAlternateAction(SexAction sexAction) {
         if (sexAction == SexAction.SUCKBLOWJOB_BLINK) {
             return SexAction.THRUSTBLOWJOB;
         }

         if (sexAction == SexAction.KOBOLD_ANAL_SLOW) {
             return SexAction.KOBOLD_ANAL_FAST;
         }

        return null;
    }

    @Override
    protected SexAction getOrgasmAction(SexAction sexAction) {
        if (sexAction == SexAction.THRUSTBLOWJOB || sexAction == SexAction.SUCKBLOWJOB_BLINK) {
            return SexAction.CUMBLOWJOB;
        }

        if (sexAction == SexAction.KOBOLD_ANAL_SLOW || sexAction == SexAction.KOBOLD_ANAL_FAST) {
            return SexAction.KOBOLD_ANAL_CUM;
        }

        if (sexAction == SexAction.MATING_PRESS_HARD || sexAction == SexAction.MATING_PRESS_SOFT) {
            return SexAction.MATING_PRESS_CUM;
        }

        return null;
    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        SexAction sexAction2 = this.getCurrentAction();
        if (sexAction2 == SexAction.MATING_PRESS_CUM
            && (sexAction == SexAction.MATING_PRESS_SOFT || sexAction == SexAction.MATING_PRESS_HARD)) {
            return;
        }

        if (sexAction2 == SexAction.KOBOLD_ANAL_CUM
            && (sexAction == SexAction.KOBOLD_ANAL_SLOW || sexAction == SexAction.KOBOLD_ANAL_FAST)) {
            return;
        }

        if (sexAction2 == SexAction.CUMBLOWJOB
            && (sexAction == SexAction.SUCKBLOWJOB || sexAction == SexAction.THRUSTBLOWJOB)) {
            return;
        }

        super.setCurrentAction(sexAction);
    }

    @Override
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        if (this.world instanceof DummyWorldClient) {
            return PlayState.STOP;
        }
        float f = 0.25f - this.getDataManager().get(KoboldEntity.SIZE).floatValue();
        GeckoLibCache.getInstance().parser.setValue("size", f);
        String controllerName = animationEvent.getController().getName();
        switch (controllerName) {
            case "eyes": {
                if (this.getCurrentAction() == SexAction.NULL && this.getCurrentAction().autoBlink) {
                    this.playAnimation("animation.kobold.blink", true, animationEvent);
                } else {
                    this.playAnimation("animation.kobold.null", true, animationEvent);
                }
                break;
            }
            case "movement": {
                if (this.getCurrentAction() != SexAction.NULL) {
                    this.playAnimation("animation.kobold.null", true, animationEvent);
                    break;
                }
                if (this.playerRiding) {
                    this.playAnimation("animation.kobold.sit", true, animationEvent);
                    break;
                }
                if (this.movementController.getCurrentAnimation() != null && this.movementController.getCurrentAnimation().animationName.contains("fly") && this.playerOnGround) {
                    this.unusedFlag1 = !this.unusedFlag1;
                }
                if (!this.playerOnGround) {
                    this.playAnimation("animation.kobold.fly" + (this.unusedFlag1 ? "2" : ""), true, animationEvent);
                    break;
                }
                if (Math.abs(this.playerMovementDirection.x) + Math.abs(this.playerMovementDirection.y) > 0.0f) {
                    if (this.playerSprinting) {
                        this.movementController.setAnimationSpeed(1.2f);
                        this.playAnimation("animation.kobold.run", true, animationEvent);
                        break;
                    }
                    if (this.playerMovementDirection.y >= -0.1f) {
                        this.movementController.setAnimationSpeed(2.0);
                        this.playAnimation("animation.kobold.walk", true, animationEvent);
                    } else {
                        this.movementController.setAnimationSpeed(1.75);
                        this.playAnimation("animation.kobold.backwards_walk", true, animationEvent);
                    }
                    break;
                }
                this.playAnimation("animation.kobold.idle", true, animationEvent);
                break;
            }
            case "action": {
                switch (this.getCurrentAction()) {
                    case NULL: {
                        this.playAnimation("animation.kobold.null", true, animationEvent);
                        break;
                    }
                    case STRIP: {
                        this.playAnimation("animation.kobold.strip", false, animationEvent);
                        break;
                    }
                    case ATTACK: {
                        this.playAnimation("animation.kobold.attack" + this.attackTransformVariant, false, animationEvent);
                        break;
                    }
                    case BOW: {
                        this.playAnimation("animation.kobold.bowcharge", false, animationEvent);
                        break;
                    }
                    case SIT: {
                        this.playAnimation("animation.kobold.sit", true, animationEvent);
                        break;
                    }
                    case MINE: {
                        this.playAnimation("animation.kobold.fall_tree", true, animationEvent);
                        break;
                    }
                    case PAYMENT: {
                        this.playAnimation("animation.kobold.paymentBackpack", true, animationEvent);
                        break;
                    }
                    case STARTBLOWJOB: {
                        this.playAnimation("animation.kobold.blowjobStart", false, animationEvent);
                        break;
                    }
                    case SUCKBLOWJOB_BLINK: {
                        this.playAnimation("animation.kobold.blowjobSlow" + (this.unusedFlag3 ? "R" : "L") + (this.unusedFlag2 ? "Switch" : ""), true, animationEvent);
                        break;
                    }
                    case THRUSTBLOWJOB: {
                        this.playAnimation("animation.kobold.blowjobFast", true, animationEvent);
                        break;
                    }
                    case CUMBLOWJOB: {
                        this.playAnimation("animation.kobold.blowjobCum", false, animationEvent);
                        break;
                    }
                    case KOBOLD_ANAL_START: {
                        this.playAnimation("animation.kobold.analStart", false, animationEvent);
                        break;
                    }
                    case KOBOLD_ANAL_SLOW: {
                        this.playAnimation("animation.kobold.analSoft", true, animationEvent);
                        break;
                    }
                    case KOBOLD_ANAL_FAST: {
                        this.playAnimation("animation.kobold.analHard", true, animationEvent);
                        break;
                    }
                    case KOBOLD_ANAL_CUM: {
                        this.playAnimation("animation.kobold.analCum", true, animationEvent);
                        break;
                    }
                    case SLEEP: {
                        this.playAnimation("animation.kobold.sleep", true, animationEvent);
                        break;
                    }
                    case MATING_PRESS_START: {
                        this.playAnimation("animation.kobold.mating_press_start", false, animationEvent);
                        break;
                    }
                    case MATING_PRESS_SOFT: {
                        this.playAnimation("animation.kobold.mating_press_soft", true, animationEvent);
                        break;
                    }
                    case MATING_PRESS_HARD: {
                        this.playAnimation("animation.kobold.mating_press_hard", true, animationEvent);
                        break;
                    }
                    case MATING_PRESS_CUM: {
                        this.playAnimation("animation.kobold.mating_press_cum", true, animationEvent);
                        break;
                    }
                }
                break;
            }
        }
        return PlayState.CONTINUE;
    }

    void playKoboldSound(SoundEvent soundEvent) {
        this.playKoboldSound(soundEvent, 1.0f);
    }

    void playRandomKoboldSound(SoundEvent[] soundEventArray) {
        this.playRandomKoboldSound(soundEventArray, 1.0f);
    }

    void playRandomKoboldSound(SoundEvent[] soundEventArray, float f) {
        this.playKoboldSound(soundEventArray[this.getRNG().nextInt(soundEventArray.length)], f);
    }

    void playKoboldSound(SoundEvent soundEvent, float f) {
        float f2 = 0.25f - this.syncedData.get(SIZE).floatValue();
        double d = f2 / 0.25f;
        float f3 = (float)MathUtil.lerp((double)0.9f, (double)1.1f, d);
        this.playSoundAt(soundEvent, f, f3);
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
                case "paymentMSG1": {
                    this.displayPlayerMessageLocally(this.getPartnerUuid(), "I'd like to use ur services owo");
                    this.playRandomSound(ModSounds.MISC_PLOB);
                    break;
                }
                case "plob": {
                    this.playRandomSound(ModSounds.MISC_PLOB);
                    break;
                }
                case "blackScreen": {
                    if (this.isLocalPlayerPartner()) {
                        ScreenWipeTransitionOverlay.start();
                    }
                    break;
                }
                case "paymentDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.handleQueuedAction();
                    }
                    break;
                }
                case "blowjobStartMSG1": {
                    if (this.isLocalPlayerPartner()) {
                        EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                        Vec3d vec3d = VectorUtil.rotateYaw(new Vec3d(0.0, 0.625 - (double)entityPlayerSP.getEyeHeight(), -1.0), this.getSyncedYaw().floatValue() + 180.0f);
                        ModNetwork.network.sendToServer(new TeleportPlayerPacket(this.getPartnerUuid().toString(), this.getTargetPosition().add(vec3d), this.getSyncedYaw().floatValue() + 180.0f, 0.0f));
                    }
                    break;
                }
                case "blowjobStartMSG2": {
                    if (this.isLocalPlayerPartner()) {
                        EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                        Vec3d vec3d = VectorUtil.rotateYaw(new Vec3d(0.5, 0.5 - (double)entityPlayerSP.getEyeHeight(), -0.6875), this.getSyncedYaw().floatValue() + 180.0f);
                        ModNetwork.network.sendToServer(new TeleportPlayerPacket(this.getPartnerUuid().toString(), this.getTargetPosition().add(vec3d), this.getSyncedYaw().floatValue() + 180.0f - 40.0f, 0.0f));
                    }
                    break;
                }
                case "lipsound": {
                    if (this.getRNG().nextBoolean()) {
                        this.playRandomSoundAt(ModSounds.GIRLS_ALLIE_LIPSOUND, 1.5f);
                    } else {
                        this.playRandomSoundAt(ModSounds.GIRLS_JENNY_LIPSOUND, 1.5f);
                    }
                    HornyMeterHudOverlay.addProgress(0.02f);
                    break;
                }
                case "touch": {
                    this.playRandomSound(ModSounds.MISC_TOUCH);
                    break;
                }
                case "blowjobStartDone": {
                    this.setCurrentAction(SexAction.SUCKBLOWJOB_BLINK);
                    this.unusedFlag2 = false;
                    this.unusedFlag3 = true;
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "switch": {
                    this.unusedFlag2 = this.getRNG().nextBoolean();
                    this.actionController.clearAnimationCache();
                    break;
                }
                case "endSwitch": {
                    this.unusedFlag2 = false;
                    this.unusedFlag3 = !this.unusedFlag3;
                    this.actionController.clearAnimationCache();
                    break;
                }
                case "blowjobFastDone": {
                    if (this.isLocalPlayerPartner() && !AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.SUCKBLOWJOB_BLINK);
                    }
                    break;
                }
                case "cumLoud": {
                    this.playRandomSoundAt(ModSounds.MISC_SMALLINSERTS, 3.0f);
                    break;
                }
                case "cumQuiet": {
                    this.playRandomSoundAt(ModSounds.MISC_SMALLINSERTS, 1.5f);
                    break;
                }
                case "analCumDone":
                case "blowjobCumDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.endInteraction();
                        HornyMeterHudOverlay.hide();
                    }
                    break;
                }
                case "analStartDone": {
                    this.setCurrentAction(SexAction.KOBOLD_ANAL_SLOW);
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "analStartCam": {
                    if (this.isLocalPlayerPartner()) {
                        EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                        Vec3d vec3d = VectorUtil.rotateYaw(new Vec3d(0.0, 0.5625 - (double)entityPlayerSP.getEyeHeight(), 0.5625), this.getSyncedYaw().floatValue() + 180.0f);
                        ModNetwork.network.sendToServer(new TeleportPlayerPacket(this.getPartnerUuid().toString(), this.getTargetPosition().add(vec3d), this.getSyncedYaw().floatValue(), 0.0f));
                    }
                    break;
                }
                case "pounding": {
                    this.playRandomSound(ModSounds.MISC_POUNDING);
                    break;
                }
                case "analFastRapid": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        if (this.getCurrentAction() == SexAction.KOBOLD_ANAL_FAST) {
                            this.resetAnimationControllers();
                        } else {
                            this.setCurrentAction(SexAction.KOBOLD_ANAL_FAST);
                        }
                    }
                    break;
                }
                case "analDone": {
                    if (this.getCurrentAction() == SexAction.KOBOLD_ANAL_FAST) {
                        this.setCurrentAction(SexAction.KOBOLD_ANAL_SLOW);
                    }
                    break;
                }
                case "analHard": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04f);
                    }
                    break;
                }
                case "analSoft": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02f);
                    }
                    break;
                }
                case "cum": {
                    this.playRandomSoundAt(ModSounds.MISC_SMALLINSERTS, 2.0f);
                    break;
                }
                case "giggle": {
                    this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_GIGGLE);
                    break;
                }
                case "moan": {
                    this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_MOAN);
                    break;
                }
                case "moanMating": {
                    if (--this.unusedCounter <= 0) {
                        this.unusedCounter = 3;
                        this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_MOAN);
                    }
                    break;
                }
                case "analHardMSG1": {
                    if (--this.unusedCounter <= 0) {
                        this.unusedCounter = 4;
                        this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_MOAN);
                    }
                    break;
                }
                case "orgasm": {
                    this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_ORGASM);
                    break;
                }
                case "breath": {
                    this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_LIGHTBREATHING, 0.5f);
                    break;
                }
                case "haa": {
                    this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_HAA, 0.7f);
                    break;
                }
                case "interested": {
                    this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_INTERESTED);
                    break;
                }
                case "yep": {
                    this.playRandomKoboldSound(ModSounds.GIRLS_KOBOLD_YEP);
                    break;
                }
                case "bjmoan": {
                    this.playKoboldSound(ModSounds.pickRandomSound(ModSounds.GIRLS_KOBOLD_BJMOAN));
                    break;
                }
                case "blowjobStartbreath": {
                    this.playKoboldSound(ModSounds.GIRLS_KOBOLD_LIGHTBREATHING[this.getRNG().nextInt(3)]);
                    break;
                }
                case "matingCam": {
                    if (this.isLocalPlayerPartner()) {
                        EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                        Vec3d vec3d = new Vec3d(0.0, 0.4375 - (double)entityPlayerSP.eyeHeight, -0.6875);
                        vec3d = VectorUtil.rotateYaw(vec3d, this.getSyncedYaw().floatValue() + 180.0f);
                        vec3d = this.getTargetPosition().add(vec3d);
                        ModNetwork.network.sendToServer(new TeleportPlayerPacket(entityPlayerSP.getPersistentID().toString(), vec3d, this.getSyncedYaw().floatValue() + 180.0f, 10.0f));
                    }
                    break;
                }
                case "mating_press_startDone": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    if (this.isLocalPlayerPartner()) {
                        this.setCurrentAction(SexAction.MATING_PRESS_SOFT);
                    }
                    break;
                }
                case "mating_press_hardDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.setCurrentAction(SexAction.MATING_PRESS_SOFT);
                    }
                    break;
                }
                case "mating_press_softReady": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04f);
                    }
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.MATING_PRESS_HARD);
                    }
                    break;
                }
                case "mating_press_hardReady": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04f);
                    }
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        this.resetAnimationControllers();
                    }
                    break;
                }
                case "mating_cum_cam": {
                    if (this.isLocalPlayerPartner()) {
                        EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().player;
                        Vec3d vec3d = new Vec3d(0.0, 1.1875 - (double)entityPlayerSP.eyeHeight, 0.125);
                        vec3d = VectorUtil.rotateYaw(vec3d, this.getSyncedYaw().floatValue() + 180.0f);
                        vec3d = this.getTargetPosition().add(vec3d);
                        ModNetwork.network.sendToServer(new TeleportPlayerPacket(entityPlayerSP.getPersistentID().toString(), vec3d, this.getSyncedYaw().floatValue() + 180.0f, 70.0f));
                    }
                    break;
                }
                case "cumMsg": {
                    this.displayChatLocally("I.. hope I am satisfying you sir");
                    this.playKoboldSound(ModSounds.GIRLS_KOBOLD_SAD[this.getRNG().nextInt(1)]);
                    break;
                }
                case "mating_press_cumDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.endInteraction();
                    }
                    break;
                }
            }
        };
        this.movementController.transitionLengthTicks = 3.0;
        this.actionController.registerSoundListener(iSoundListener);
        animationData.addAnimationController(this.actionController);
        animationData.addAnimationController(this.movementController);
        animationData.addAnimationController(this.eyesController);
    }

}

