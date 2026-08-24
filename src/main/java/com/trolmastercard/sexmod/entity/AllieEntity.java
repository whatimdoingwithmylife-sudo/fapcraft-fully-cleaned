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
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.event.AnimationInputLock;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.network.MakeRichWishPacket;
import com.trolmastercard.sexmod.network.RemoveGirlPacket;
import com.trolmastercard.sexmod.network.StartGirlInteractionPacket;
import com.trolmastercard.sexmod.util.WorldUtil;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.EnumParticleTypes;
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

public class AllieEntity
extends GirlEntity {
    public static final int SUMMON_PARTICLE_COUNT = 300;
    public static final int TAIL_BONE_COUNT = 8;
    public static final Vec3d HITBOX_SIZE = new Vec3d(0.5, 1.0, 0.0);
    public float despawnCountdown = 1.0f;
    public boolean menuReopenPending = false;
    public static final DataParameter<ItemStack> LAMP = EntityDataManager.createKey(AllieEntity.class, DataSerializers.ITEM_STACK).getSerializer().createKey(111);
    boolean spawnEffectPending = true;
    int cowgirlSlowAnimVariant = 1;
    int cowgirlFastAnimVariant = 1;
    boolean moanPlayed = false;
    boolean wishInProgress = false;

    public AllieEntity(World world) {
        super(world);
        this.setSize((float)AllieEntity.HITBOX_SIZE.x, (float)AllieEntity.HITBOX_SIZE.y);
    }

    public AllieEntity(World world, ItemStack itemStack) {
        this(world);
        this.syncedData.set(LAMP, itemStack);
    }

    @Override
    public String getCharacterName() {
        return "Allie";
    }

    @Override
    public float getNameplateOffset() {
        return 1.0f;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.syncedData.register(LAMP, ItemStack.EMPTY);
    }

    public boolean isFirstWish() {
        boolean bl;
        NBTTagCompound nBTTagCompound = this.syncedData.get(LAMP).getTagCompound();
         if (nBTTagCompound == null) {
             return true;
         }

         bl = nBTTagCompound.getInteger("sexmodUses") == 1;

        return bl;
    }

    @Override
    public void updateAITasks() {
         super.updateAITasks();
         if (this.getCurrentAction() == SexAction.NULL) {
             this.world.removeEntity(this);
         }

        UUID uUID = this.getPartnerUuid();
         if (uUID == null) {
             return;
         }

        EntityPlayer entityPlayer = this.world.getPlayerEntityByUUID(uUID);
         if (entityPlayer == null) {
             this.world.removeEntity(this);
         }

    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public void onActionMenuOpened() {
         if (!this.wishInProgress) {
             this.menuReopenPending = true;
         }

    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.despawnCountdown != 1.0f && this.despawnCountdown != -69.0f && this.despawnCountdown <= 0.0f) {
            if (this.isLocalPlayerPartner()) {
                ModNetwork.network.sendToServer((IMessage)new RemoveGirlPacket(this.getGirlUuid()));
                AnimationInputLock.setInputEnabled(true);
            }

            this.despawnCountdown = -69.0f;
        }

        if (!this.world.isRemote) {
            return;
        }

         if (this.menuReopenPending) {
             this.reopenActionMenu();
         }

         if (this.spawnEffectPending) {
             this.playSummonEffect();
         }

        this.spawnTailParticles();
    }

    void spawnTailParticles() {
         if (this.ticksExisted % 10 != 0) {
             return;
         }

        int n = this.getRNG().nextInt(8);
        Vec3d vec3d = this.getBonePosition("tail" + n).add(this.getPositionVector());
        this.world.spawnParticle(EnumParticleTypes.PORTAL, vec3d.x, vec3d.y, vec3d.z, this.getRNG().nextGaussian() * (double)0.01f, this.getRNG().nextGaussian() * (double)0.01f, this.getRNG().nextGaussian() * (double)0.01f, new int[0]);
    }

    @SideOnly(value=Side.CLIENT)
    void playSummonEffect() {
        this.spawnEffectPending = false;
        WorldUtil.spawnParticleRing(this.world, EnumParticleTypes.PORTAL, this.getPositionVector(), 300, 0.75, 1.5);
    }

    @SideOnly(value=Side.CLIENT)
    void reopenActionMenu() {
        this.onPlayerInteract(Minecraft.getMinecraft().player);
        this.menuReopenPending = false;
    }

    @Override
    public boolean onPlayerInteract(EntityPlayer entityPlayer) {
        this.wishInProgress = false;
        String[] stringArray = new String[]{"action.names.makemerichallie", "action.names.deepthroat", "Reverse cowgirl"};
        AllieEntity.openActionMenu(entityPlayer, this, stringArray, false);
        return true;
    }

    @Override
    protected SexAction getAlternateAction(SexAction sexAction) {
         if (sexAction == SexAction.DEEPTHROAT_SLOW) {
             return SexAction.DEEPTHROAT_FAST;
         }

         if (sexAction == SexAction.REVERSE_COWGIRL_SLOW) {
             return SexAction.REVERSE_COWGIRL_FAST_START;
         }

        return null;
    }

    @Override
    protected SexAction getOrgasmAction(SexAction sexAction) {
        if (sexAction == SexAction.DEEPTHROAT_FAST || sexAction == SexAction.DEEPTHROAT_SLOW) {
            return SexAction.DEEPTHROAT_CUM;
        }

        if (sexAction == SexAction.REVERSE_COWGIRL_SLOW
            || sexAction == SexAction.REVERSE_COWGIRL_FAST_START
            || sexAction == SexAction.REVERSE_COWGIRL_FAST_CONTINUES) {
            return SexAction.REVERSE_COWGIRL_CUM;
        }

        return null;
    }

    @Override
    public void setCurrentAction(SexAction sexAction) {
        SexAction currentAction = this.getCurrentAction();
        if (currentAction == SexAction.DEEPTHROAT_CUM
            && (sexAction == SexAction.DEEPTHROAT_FAST || sexAction == SexAction.DEEPTHROAT_SLOW)) {
            return;
        }

        if (currentAction == SexAction.REVERSE_COWGIRL_CUM
            && (sexAction == SexAction.REVERSE_COWGIRL_SLOW
                || sexAction == SexAction.REVERSE_COWGIRL_FAST_START
                || sexAction == SexAction.REVERSE_COWGIRL_FAST_CONTINUES)) {
            return;
        }

        if (!this.world.isRemote && sexAction == SexAction.REVERSE_COWGIRL_START) {
            this.positionSexPartner();
        }

        super.setCurrentAction(sexAction);
    }

    void positionSexPartner() {
        EntityPlayer entityPlayer = this.getPartnerPlayer();
         if (entityPlayer == null) {
             return;
         }

        Vec3d vec3d = this.getTargetPosition();
        entityPlayer.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
    }

    @Override
    protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
        if (this.world instanceof DummyWorldClient) {
            return PlayState.STOP;
        }
        String controllerName = animationEvent.getController().getName();
        switch (controllerName) {
            case "eyes": {
                if (this.getCurrentAction() == SexAction.NULL && this.getCurrentAction().autoBlink) {
                    break;
                }
                this.playAnimation("animation.allie.null", true, animationEvent);
                break;
            }
            case "movement": {
                this.playAnimation("animation.allie.tail", true, animationEvent);
                break;
            }
            case "action": {
                switch (this.getCurrentAction()) {
                    case SUMMON: {
                        this.playAnimation("animation.allie.summon", false, animationEvent);
                        break;
                    }
                    case SUMMON_NORMAL: {
                        this.playAnimation("animation.allie.summon_normal", false, animationEvent);
                        break;
                    }
                    case SUMMON_NORMAL_WAIT: {
                        this.playAnimation("animation.allie.summon_normal_wait", true, animationEvent);
                        break;
                    }
                    case SUMMON_WAIT: {
                        this.playAnimation("animation.allie.summon_wait", true, animationEvent);
                        break;
                    }
                    case ALLIE_PREPARE_FIRST_TIME: {
                        this.playAnimation("animation.allie.deepthroat_prepare", false, animationEvent);
                        break;
                    }
                    case ALLIE_PREPARE_NORMAL: {
                        this.playAnimation("animation.allie.deepthroat_normal_prepare", false, animationEvent);
                        break;
                    }
                    case DEEPTHROAT_START: {
                        this.playAnimation("animation.allie.deepthroat_start", false, animationEvent);
                        break;
                    }
                    case DEEPTHROAT_SLOW: {
                        this.playAnimation("animation.allie.deepthroat_slow", true, animationEvent);
                        break;
                    }
                    case DEEPTHROAT_FAST: {
                        this.playAnimation("animation.allie.deepthroat_fast", true, animationEvent);
                        break;
                    }
                    case DEEPTHROAT_CUM: {
                        this.playAnimation("animation.allie.deepthroat_cum", false, animationEvent);
                        break;
                    }
                    case RICH_FIRST_TIME: {
                        this.playAnimation("animation.allie.rich", false, animationEvent);
                        break;
                    }
                    case RICH_NORMAL: {
                        this.playAnimation("animation.allie.rich_normal", false, animationEvent);
                        break;
                    }
                    case SUMMON_SAND: {
                        this.playAnimation("animation.allie.summon_sand", false, animationEvent);
                        break;
                    }
                    case REVERSE_COWGIRL_START: {
                        this.playAnimation("animation.allie.reverse_cowgirl_start", true, animationEvent);
                        break;
                    }
                    case REVERSE_COWGIRL_SLOW: {
                        this.playAnimation("animation.allie.reverse_cowgirl_slow" + this.cowgirlSlowAnimVariant, true, animationEvent);
                        break;
                    }
                    case REVERSE_COWGIRL_FAST_CONTINUES: {
                        this.playAnimation("animation.allie.reverse_cowgirl_fastc" + this.cowgirlFastAnimVariant, true, animationEvent);
                        break;
                    }
                    case REVERSE_COWGIRL_FAST_START: {
                        this.playAnimation("animation.allie.reverse_cowgirl_fasts", true, animationEvent);
                        break;
                    }
                    case REVERSE_COWGIRL_CUM: {
                        this.playAnimation("animation.allie.reverse_cowgirl_cum", true, animationEvent);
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

        AnimationController.ISoundListener iSoundListener = soundKeyframeEvent -> {
            String keyframe = soundKeyframeEvent.sound;
            switch (keyframe) {
                case "summonMSG1": {
                    this.displayChatLocally(I18n.format("allie.dialogue.summon1", new Object[0]));
                    this.playSoundAt(ModSounds.GIRLS_ALLIE_SCAWY[0], 0.5F);
                    break;
                }
                case "summonMSG2": {
                    this.displayChatLocally(I18n.format("allie.dialogue.summon2", new Object[0]));
                    this.playSoundAt(ModSounds.GIRLS_ALLIE_GIGGLE[this.getRNG().nextInt(4)]);
                    break;
                }
                case "summonMSG3": {
                    this.displayChatLocally(I18n.format("allie.dialogue.summon3", new Object[0]));
                    break;
                }
                case "summonMSG4": {
                    this.displayChatLocally(I18n.format("allie.dialogue.summon4", new Object[0]));
                    this.playSoundAt(ModSounds.GIRLS_ALLIE_LIGHTBREATHING[2]);
                    break;
                }
                case "summonMSG5": {
                    this.displayChatLocally(I18n.format("allie.dialogue.summon5", new Object[0]));
                    this.playSoundAt(ModSounds.GIRLS_ALLIE_HMPH[4]);
                    break;
                }
                case "summonMSG6": {
                    this.displayChatLocally(I18n.format("allie.dialogue.summon6", new Object[0]));
                    this.playSoundAt(ModSounds.GIRLS_ALLIE_GIGGLE[3]);
                    break;
                }
                case "summonMSG7": {
                    this.displayChatLocally(I18n.format("allie.dialogue.summon7", new Object[0]));
                    break;
                }
                case "summonMSG8": {
                    this.displayChatLocally(I18n.format("allie.dialogue.summon8", new Object[0]));
                    this.playRandomSoundAt(ModSounds.GIRLS_ALLIE_HUH, new int[0]);
                    if (this.isLocalPlayerPartner()) {
                        this.onPlayerInteract(this.world.getPlayerEntityByUUID(this.getPartnerUuid()));
                    }
                    break;
                }
                case "summonDone": {
                    this.setCurrentAction(SexAction.SUMMON_WAIT);
                    break;
                }
                case "deepthroat_prepareMSG1": {
                    this.displayChatLocally(I18n.format("allie.dialogue.hihi", new Object[0]));
                    this.playRandomSoundAt(ModSounds.GIRLS_ALLIE_GIGGLE, new int[0]);
                    break;
                }
                case "deepthroat_prepareMSG2": {
                    this.displayChatLocally(I18n.format("allie.dialogue.boys", new Object[0]));
                    this.playSoundAt(ModSounds.GIRLS_ALLIE_SIGH[0]);
                    break;
                }
                case "scream": {
                    this.playRandomSoundAt(ModSounds.MISC_SCREAM, new int[0]);
                    break;
                }
                case "blackscreen": {
                    if (this.isLocalPlayerPartner()) {
                        ScreenWipeTransitionOverlay.start();
                    }
                    break;
                }
                case "deepthroat_prepareDone": {
                    if (this.isLocalPlayerPartner()) {
                        if ("reverse_cowgirl".equals(this.syncedData.get(QUEUED_ACTION))) {
                            this.rotationPitch = 30.0F;
                            this.setCurrentAction(SexAction.REVERSE_COWGIRL_START);
                        } else {
                            this.setCurrentAction(SexAction.DEEPTHROAT_START);
                            ModNetwork.network.sendToServer(new StartGirlInteractionPacket(this.getGirlUuid(), this.getPartnerUuid(), false, true));
                            this.cameraYaw = this.rotationYaw + 180.0F;
                            this.orbitCamera(0.0, 0.0, 1.35F, 0.0F, 30.0F);
                            HornyMeterHudOverlay.reset();
                        }
                    }
                    break;
                }
                case "deepthroat_fastDone": {
                    if (this.isLocalPlayerPartner() && !AnimationInputLock.sneaking) {
                        this.setCurrentAction(SexAction.DEEPTHROAT_SLOW);
                    }
                    break;
                }
                case "deepthroat_startDone": {
                    this.setCurrentAction(SexAction.DEEPTHROAT_SLOW);
                    break;
                }
                case "deepthroat_fastMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ALLIE_BJMOAN));
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                        HornyMeterHudOverlay.addProgress(0.04);
                    }
                    break;
                }
                case "deepthroat_slowMSG1": {
                    if (this.getRNG().nextFloat() > 0.33F) {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ALLIE_LIPSOUND));
                    } else {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ALLIE_BJMOAN));
                    }
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "deepthroat_cumMSG1": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ALLIE_MOAN));
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ALLIE_LIPSOUND));
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_CUMINFLATION), 1.5F);
                    break;
                }
                case "cowgirl_cumDone":
                case "deepthroat_cumDone": {
                    if (this.isLocalPlayerPartner()) {
                        this.endInteraction();
                        ModNetwork.network.sendToServer(new RemoveGirlPacket(this.getGirlUuid()));
                    }
                    break;
                }
                case "summon_normalMSG1": {
                    this.displayChatLocally(I18n.format("allie.dialogue.sup", new Object[0]));
                    this.playSoundAt(ModSounds.GIRLS_ALLIE_GIGGLE[this.getRNG().nextInt(4)]);
                    break;
                }
                case "summon_normalMSG2": {
                    this.displayChatLocally(I18n.format("allie.dialogue.youhave", new Object[0]));
                    if (this.syncedData.get(LAMP).getTagCompound().getInteger("sexmodUses") == 2) {
                        this.displayChatLocally(I18n.format("allie.dialogue.2wishes", new Object[0]));
                    } else {
                        this.displayChatLocally(I18n.format("allie.dialogue.1wish", new Object[0]));
                    }
                    this.playSoundAt(ModSounds.GIRLS_ALLIE_HMPH[4]);
                    break;
                }
                case "summon_normalMSG3": {
                    this.displayChatLocally("So...");
                    break;
                }
                case "summon_normalMSG4": {
                    this.displayChatLocally(I18n.format("allie.dialogue.tellme", new Object[0]));
                    this.playRandomSoundAt(ModSounds.GIRLS_ALLIE_HUH, new int[0]);
                    break;
                }
                case "summon_normalMSG5": {
                    this.setCurrentAction(SexAction.SUMMON_NORMAL_WAIT);
                    if (this.isLocalPlayerPartner()) {
                        this.onPlayerInteract(Minecraft.getMinecraft().player);
                    }
                    break;
                }
                case "summon_normalDone": {
                    this.displayChatLocally(I18n.format("allie.dialogue.alright", new Object[0]));
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ALLIE_GIGGLE));
                    break;
                }
                case "deepthroat_normal_prepareMSG1": {
                    this.displayChatLocally(I18n.format("allie.dialogue.wishgranted", new Object[0]));
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.MISC_PLOB));
                    if (this.isLocalPlayerPartner()) {
                        ModNetwork.network.sendToServer(new MakeRichWishPacket(this.getPositionVector()));
                    }
                    break;
                }
                case "rich_MSG1": {
                    this.despawnCountdown = 0.99F;
                    break;
                }
                case "disappear": {
                    this.displayChatLocally(I18n.format("allie.dialogue.nooo", new Object[0]));
                    this.playSoundAt(ModSounds.GIRLS_ALLIE_SCAWY[2]);
                    break;
                }
                case "summon_sandMSG1": {
                    if (this.isClosestPlayerLocal()) {
                        this.sendChatMessage(I18n.format("allie.dialogue.phobia", new Object[0]), true);
                    }
                    break;
                }
                case "summon_sandMSG2": {
                    this.playRandomSoundAt(ModSounds.GIRLS_ALLIE_GIGGLE, new int[0]);
                    break;
                }
                case "giggle": {
                    this.playRandomSoundAt(ModSounds.GIRLS_ALLIE_GIGGLE, new int[0]);
                    break;
                }
                case "pounding": {
                    this.playRandomSoundAt(ModSounds.MISC_POUNDING, new int[0]);
                    break;
                }
                case "moan": {
                    this.playRandomSoundAt(ModSounds.GIRLS_ALLIE_MOAN, new int[0]);
                    break;
                }
                case "mmm": {
                    this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ALLIE_MMM));
                    break;
                }
                case "slide": {
                    this.playRandomSoundAt(ModSounds.MISC_SLIDE, new int[]{0, 1, 4, 6});
                    break;
                }
                case "slowMoan": {
                    if (this.getRNG().nextBoolean()) {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ALLIE_AHH));
                    }
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.02);
                    }
                    break;
                }
                case "cowgirlSlowDone": {
                    int previousVariant = this.cowgirlSlowAnimVariant;
                    do {
                        this.cowgirlSlowAnimVariant = this.getRNG().nextInt(3) + 1;
                    } while (this.cowgirlSlowAnimVariant == previousVariant);
                    break;
                }
                case "fastMoan": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.addProgress(0.04);
                    }
                    if (this.moanPlayed) {
                        this.moanPlayed = false;
                    } else {
                        this.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ALLIE_MOAN));
                        this.moanPlayed = true;
                    }
                    break;
                }
                case "fastSwitch": {
                    if (this.isLocalPlayerPartner() && AnimationInputLock.sneaking) {
                        SexAction currentAction = this.getCurrentAction();
                        if (currentAction == SexAction.REVERSE_COWGIRL_FAST_START) {
                            this.setCurrentAction(SexAction.REVERSE_COWGIRL_FAST_CONTINUES);
                            break;
                        }
                        this.resetAnimationControllers();
                        int previousVariant = this.cowgirlFastAnimVariant;
                        do {
                            this.cowgirlFastAnimVariant = this.getRNG().nextInt(3) + 1;
                        } while (this.cowgirlFastAnimVariant == previousVariant);
                    }
                    break;
                }
                case "openSexUi": {
                    if (this.isLocalPlayerPartner()) {
                        HornyMeterHudOverlay.show();
                    }
                    break;
                }
                case "cum": {
                    this.playRandomSoundAt(ModSounds.MISC_INSERTS, 6.0F);
                    break;
                }
                case "aftermoan": {
                    this.playRandomSoundAt(ModSounds.GIRLS_ALLIE_AFTERSESSIONMOAN, new int[0]);
                    break;
                }
            }
        };
        this.actionController.registerSoundListener(iSoundListener);
        animationData.addAnimationController(this.actionController);
        animationData.addAnimationController(this.movementController);
        animationData.addAnimationController(this.eyesController);
    }

    @Override
    public void onActionMenuClick(String string, UUID uUID) {
        this.wishInProgress = true;
        if ("action.names.makemerichallie".equals(string)) {
            this.setCurrentAction(this.isFirstWish() ? SexAction.RICH_FIRST_TIME : SexAction.RICH_NORMAL);
            return;
        }

        String string2 = "action.names.deepthroat".equals(string) ? "deepthroat" : "reverse_cowgirl";
        this.sendDataParameterChange("animationFollowUp", string2);
        this.setCurrentAction(this.isFirstWish() ? SexAction.ALLIE_PREPARE_FIRST_TIME : SexAction.ALLIE_PREPARE_NORMAL);
    }

}

