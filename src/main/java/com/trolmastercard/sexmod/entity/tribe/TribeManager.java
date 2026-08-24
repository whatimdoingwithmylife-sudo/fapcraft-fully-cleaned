package com.trolmastercard.sexmod.entity.tribe;

import com.google.common.base.Optional;
import com.trolmastercard.sexmod.EyeAndKoboldColor;
import com.trolmastercard.sexmod.Main;
import com.trolmastercard.sexmod.ModConstants;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.KoboldEntity;
import com.trolmastercard.sexmod.entity.ai.AttackKoboldTargetAI;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.network.SendBlocksPacket;
import com.trolmastercard.sexmod.util.WorldUtil;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockChest.Type;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.AbstractSkeleton;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.EntityPlayer.SleepResult;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.event.world.BlockEvent.BreakEvent;
import net.minecraftforge.event.world.BlockEvent.PlaceEvent;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Save;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import com.trolmastercard.sexmod.entity.SexAction;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import java.util.Map;

public class TribeManager {
   static final int TRIBE_SIZE = 4;
   private static final HashMap<UUID, TribeManager.a> TRIBES_BY_ID = new HashMap<>();
   static final Vec3d[] SPAWN_OFFSETS = new Vec3d[]{
      new Vec3d(0.0, 0.0, 0.0), new Vec3d(0.5, 0.0, 0.0), new Vec3d(-0.5, 0.0, 0.0), new Vec3d(0.0, 0.0, 0.5), new Vec3d(0.0, 0.0, -0.5)
   };
   static HashMap<KoboldEntity, BlockPos[]> koboldBeds = new HashMap<>();

   public static void reset() {
      TRIBES_BY_ID.clear();
      koboldBeds.clear();
   }

   public static void spawnWildTribeAt(World world, Vec3d vec3d) {
      UUID uuid = UUID.randomUUID();
      float[] value = new float[4];
      value[0] = 0.25F;
      int i = 1;

         while (i < value.length) {
            value[i] = KoboldEntity.randomBodySize();
            i++;
         }

      ArrayList<KoboldEntity> list2 = new ArrayList<KoboldEntity>();

      for (float var8 : value) {
         KoboldEntity koboldEntity = KoboldEntity.create(world, uuid, var8);
         list2.add(koboldEntity);
      }

      EyeAndKoboldColor eyeAndKoboldColor = EyeAndKoboldColor.values()[ModConstants.RANDOM.nextInt(EyeAndKoboldColor.values().length)];
      TribeManager.a var13 = new TribeManager.a(uuid, eyeAndKoboldColor, (KoboldEntity)list2.get(0), list2);
      TRIBES_BY_ID.put(uuid, var13);
      int i3 = 0;

      for (KoboldEntity var16 : list2) {
         var16.setPosition(vec3d.x + SPAWN_OFFSETS[i3].x, vec3d.y, vec3d.z + SPAWN_OFFSETS[i3].z);
         world.spawnEntity(var16);
         i3++;
      }
   }

   public static boolean tribeExists(UUID uuid) {
         if (TRIBES_BY_ID.get(uuid) != null) {
            return true;
         }

      return false;
   }

   public static void setTribeMasterId(UUID uuid, UUID uuid2) {
      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            return;
         }

      var2.setMasterId(uuid2);
   }

   public static void createTribe(UUID uuid, EyeAndKoboldColor eyeAndKoboldColor) {
      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 != null) {
            System.out.println("tribe of UUID " + uuid.toString() + " does already exist lol");
            return;
         }

      TRIBES_BY_ID.put(uuid, new TribeManager.a(uuid, eyeAndKoboldColor));
   }

   public static boolean isKoboldBed(BlockPos blockPos) {
      for (Entry var2 : koboldBeds.entrySet()) {
         BlockPos[] blockPosArray = (BlockPos[])var2.getValue();

            if (blockPosArray[0].equals(blockPos)) {
               return true;
            }

            if (blockPosArray[1].equals(blockPos)) {
               return true;
            }
      }

      return false;
   }

   public static BlockPos[] getKoboldBeds(KoboldEntity koboldEntity) {
      return koboldBeds.get(koboldEntity);
   }

   public static void registerKoboldBed(KoboldEntity koboldEntity, BlockPos blockPos) {
      World world2 = koboldEntity.world;
      BlockPos blockPos2 = null;
      if (world2.getBlockState(blockPos.north()).getBlock() instanceof BlockBed) {
         blockPos2 = blockPos.north();
      }

      if (world2.getBlockState(blockPos.east()).getBlock() instanceof BlockBed) {
         blockPos2 = blockPos.east();
      }

      if (world2.getBlockState(blockPos.south()).getBlock() instanceof BlockBed) {
         blockPos2 = blockPos.south();
      }

      if (world2.getBlockState(blockPos.west()).getBlock() instanceof BlockBed) {
         blockPos2 = blockPos.west();
      }

         if (blockPos2 == null) {
            System.out.println("bed @" + blockPos.toString() + " apparently doesn't have another half.. wtf");
            return;
         }

      koboldBeds.put(koboldEntity, new BlockPos[]{blockPos, blockPos2});
   }

   public static void unregisterKoboldBed(KoboldEntity koboldEntity) {
      koboldBeds.remove(koboldEntity);
   }

   public static void setLeader(UUID uuid, KoboldEntity koboldEntity) {
      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return;
         }

      var2.leader = koboldEntity;
   }

   public static void addMember(UUID uuid, KoboldEntity koboldEntity) {
      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return;
         }

         var2.addMember(koboldEntity);
         TRIBES_BY_ID.replace(uuid, var2);
         koboldEntity.getDataManager().set(KoboldEntity.TRIBE_ID, Optional.of(uuid));
         if (!koboldEntity.editedColorManually) {
            koboldEntity.getDataManager().set(KoboldEntity.BODY_COLOR, var2.color.toString());
         }
   }

   public static void refreshLeader(UUID uUID) {
      a value = TRIBES_BY_ID.get(uUID);
      if (value == null) {
         System.out.println("tribe of UUID " + uUID.toString() + " not found uwu");
         return;
      }

      KoboldEntity koboldEntity = value.leader;
      if (koboldEntity == null || koboldEntity.isDead) {
         value.leader = value.pickReplacementLeader();
      }
   }

   public static void removeMember(UUID uuid, KoboldEntity koboldEntity) {
      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return;
         }

      var2.removeMember(koboldEntity);
      var2.removeMemberPosition(koboldEntity.getGirlUuid());
      if (var2.leader != null && var2.leader.getEntityId() == koboldEntity.getEntityId()) {
         KoboldEntity koboldEntity2 = var2.pickReplacementLeader();
         if (koboldEntity2 != null) {
            var2.leader = koboldEntity2;
         }
      }

      for (TribeTask var4 : var2.tasks) {
         var4.removeWorker(koboldEntity);
      }

         if (!var2.members.isEmpty()) {
            TRIBES_BY_ID.replace(uuid, var2);
            return;
         }

         if (!koboldEntity.hasMaster()) {
            return;
         }

      EntityPlayer player = koboldEntity.getMasterPlayer();
      if (player != null) {
         HashSet set = new HashSet();
         set.addAll(var2.chests);
         set.addAll(var2.beds);

         for (TribeTask var6 : var2.tasks) {
            set.addAll(var6.blocks);
         }

         ModNetwork.network.sendTo(new SendBlocksPacket(set, false), (EntityPlayerMP)player);
         player.sendMessage(
            new TextComponentString(
               String.format("ur %stribe %shas been %seradicated %suwu", TextFormatting.RED, TextFormatting.WHITE, TextFormatting.RED, TextFormatting.WHITE)
            )
         );
      }
   }

   @Nullable
   public static KoboldEntity getLeader(UUID uuid) {
      TribeManager.a var1 = TRIBES_BY_ID.get(uuid);

         if (var1 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return null;
         }

      return var1.leader;
   }

   public static boolean isLeader(UUID uuid, KoboldEntity koboldEntity) {
      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return false;
         }

         if (var2.leader == null) {
            return false;
         }

         if (var2.leader.getEntityId() == koboldEntity.getEntityId()) {
            return true;
         }

      return false;
   }

   public static EyeAndKoboldColor getTribeColor(UUID uuid) {
      TribeManager.a var1 = TRIBES_BY_ID.get(uuid);

         if (var1 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return KoboldEntity.DEFAULT_COLOR;
         }

      return var1.color;
   }

   public static HashSet<BlockPos> getBeds(UUID uuid) {
      TribeManager.a var1 = TRIBES_BY_ID.get(uuid);

         if (var1 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return new HashSet<>();
         }

      return var1.beds;
   }

   public static void addBed(UUID uuid, BlockPos blockPos) {
         if (blockPos == null) {
            return;
         }

      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return;
         }

      var2.beds.add(blockPos);
   }

   public static void removeBed(UUID uuid, BlockPos blockPos) {
      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return;
         }

      var2.beds.remove(blockPos);
   }

   public static HashSet<BlockPos> getChests(UUID uuid) {
      TribeManager.a var1 = TRIBES_BY_ID.get(uuid);

         if (var1 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return null;
         }

      return var1.chests;
   }

   public static void addChest(UUID uuid, BlockPos blockPos) {
         if (blockPos == null) {
            return;
         }

      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return;
         }

      var2.chests.add(blockPos);
   }

   public static void removeChest(UUID uuid, BlockPos blockPos) {
      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return;
         }

      var2.chests.remove(blockPos);
   }

   public static HashSet<BlockPos> cancelTask(UUID uuid, TribeTask tribeTask) {
      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return new HashSet<>();
         }

         if (tribeTask != null) {
            var2.cancelTask(tribeTask);
            return tribeTask.blocks;
         }

      return new HashSet<>();
   }

   public static HashSet<BlockPos> cancelTaskAt(UUID uuid, BlockPos blockPos) {
      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return new HashSet<>();
         }

      TribeTask tribeTask = null;

      for (TribeTask var5 : var2.tasks) {
         if (var5.blocks.contains(blockPos)) {
            tribeTask = var5;
            break;
         }
      }

      return cancelTask(uuid, tribeTask);
   }

   public static void addTask(UUID uuid, TribeTask tribeTask) {
      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return;
         }

      var2.addTask(tribeTask);
   }

   public static void cancelTaskOfWorker(UUID uuid, KoboldEntity koboldEntity) {
      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return;
         }

      TribeTask tribeTask = null;

      for (TribeTask var5 : var2.tasks) {
         if (var5.hasWorker(koboldEntity)) {
            tribeTask = var5;
         }
      }

         if (tribeTask == null) {
            System.out.println("task of worker " + koboldEntity.getGirlUuid() + " not found uwu");
            return;
         }

      var2.cancelTask(tribeTask);
   }

   @Nullable
   public static Collection<TribeTask> getTasks(UUID uuid) {
      TribeManager.a var1 = TRIBES_BY_ID.get(uuid);

         if (var1 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return null;
         }

      return var1.tasks;
   }

   public static TribeState getState(UUID uuid) {
      TribeManager.a var1 = TRIBES_BY_ID.get(uuid);

         if (var1 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return TribeState.REST;
         }

      return var1.getState();
   }

   public static void setState(UUID uuid, TribeState tribeState) {
      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return;
         }

      var2.setState(tribeState);
   }

   public static int getMemberCount(UUID uuid) {
      TribeManager.a var1 = TRIBES_BY_ID.get(uuid);

         if (var1 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return 0;
         }

      return var1.getMemberCount();
   }

   public static List<KoboldEntity> getMembers(UUID uuid) {
      TribeManager.a var1 = TRIBES_BY_ID.get(uuid);

         if (var1 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return new ArrayList<>();
         }

      return var1.members;
   }

   public static void setHomePosition(UUID uuid, BlockPos blockPos) {
      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return;
         }

      var2.setHomePosition(blockPos);
   }

   @Nullable
   public static BlockPos getHomePosition(UUID uuid) {
      TribeManager.a var1 = TRIBES_BY_ID.get(uuid);

         if (var1 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return null;
         }

      return var1.getHomePosition();
   }

   public static HashSet<EntityLivingBase> getAttackTargets(UUID uuid) {
      TribeManager.a var1 = TRIBES_BY_ID.get(uuid);

         if (var1 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return new HashSet<>();
         }

      return var1.getAttackTargets();
   }

   public static void addAttackTarget(UUID uuid, EntityLivingBase livingBase) {
      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return;
         }

      var2.addAttackTarget(livingBase);
   }

   public static void removeAttackTarget(UUID uuid, EntityLivingBase livingBase) {
      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return;
         }

      var2.removeAttackTarget(livingBase);
   }

   public static boolean isInCombat(UUID uuid) {
      TribeManager.a var1 = TRIBES_BY_ID.get(uuid);

         if (var1 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return false;
         }

      for (KoboldEntity var3 : var1.members) {
            if (var3.getPartnerUuid() != null) {
               return true;
            }
      }

      return false;
   }

   public static boolean isFollowing(UUID uuid) {
      TribeManager.a var1 = TRIBES_BY_ID.get(uuid);

         if (var1 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return false;
         }

      return var1.followMode;
   }

   public static void setFollowMode(UUID uuid, boolean flag) {
      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return;
         }

      var2.followMode = flag;
   }

   @Nullable
   public static UUID getTribeIdForPlayer(UUID uUID) {
           if (uUID == null) {
               return null;
           }
       for (Map.Entry<UUID, a> entry : TRIBES_BY_ID.entrySet()) {
           a value = entry.getValue();
                   if (value.getMemberPositions().size() == 0 && value.getMemberCount() == 0) {
                       continue;
                   }
               if (!uUID.equals(entry.getValue().getMasterId())) continue;
               return entry.getKey();
       }
       return null;
   }

   @Nullable
   public static UUID getOwningPlayerId(UUID uuid) {
      TribeManager.a var1 = TRIBES_BY_ID.get(uuid);

         if (var1 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return null;
         }

      List list = var1.members;

         if (list.isEmpty()) {
            return null;
         }

      KoboldEntity koboldEntity = (KoboldEntity)list.get(0);

         if (!koboldEntity.hasMaster()) {
            return null;
         }

      String string = ((KoboldEntity)list.get(0)).getDataManager().get(GirlEntity.MASTER);
      return UUID.fromString(string);
   }

   public static HashSet<BlockPos> getReservedBlocks(UUID uuid) {
      TribeManager.a var1 = TRIBES_BY_ID.get(uuid);
      HashSet set = new HashSet();

         if (var1 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return set;
         }

      for (TribeTask var4 : var1.tasks) {
         set.addAll(var4.blocks);
      }

      set.addAll(var1.chests);
      set.addAll(var1.beds);
      return set;
   }

   public static HashMap<UUID, BlockPos> getMemberPositions(UUID uuid, World world) {
      TribeManager.a var2 = TRIBES_BY_ID.get(uuid);

         if (var2 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return new HashMap<>();
         }

      HashMap<UUID, BlockPos> map = var2.memberPositions;
      ArrayList list2 = new ArrayList();

      for (Entry var6 : map.entrySet()) {
         BlockPos blockPos = (BlockPos)var6.getValue();
         UUID uuid2 = (UUID)var6.getKey();

            if (!world.isAreaLoaded(blockPos, 5)) {
               continue;
            }

         // BUG (suspected): subtract(new Vec3i(-3,-3,-3)) ADDS 3 to the position, so min == max == blockPos+(3,3,3)
         // and the box is degenerate. Probably meant new Vec3i(3,3,3) for a 7x7x7 search volume.
         AxisAlignedBB boundingBox = new AxisAlignedBB(blockPos.subtract(new Vec3i(-3, -3, -3)), blockPos.add(3, 3, 3));
         List<KoboldEntity> list = world.getEntitiesWithinAABB(KoboldEntity.class, boundingBox);
         boolean flag = false;

         for (KoboldEntity koboldEntity : list) {
            if (uuid2.equals(koboldEntity.getGirlUuid())) {
               flag = true;
               break;
            }
         }

         if (!flag) {
            list2.add(uuid2);
         }
      }

      // BUG (suspected): list2 (members whose kobold is no longer in the world) is computed but never
      // applied — memberPositions is never pruned, and `var2.memberPositions = map` is a no-op.
      var2.memberPositions = map;
      return map;
   }

   public static void setMemberPosition(UUID uuid, UUID uuid2, BlockPos blockPos) {
      TribeManager.a var3 = TRIBES_BY_ID.get(uuid);

         if (var3 == null) {
            System.out.println("tribe of UUID " + uuid.toString() + " not found uwu");
            return;
         }

      var3.setMemberPosition(uuid2, blockPos);
   }

   public static class a {
      UUID tribeId;
      UUID masterId;
      KoboldEntity leader;
      List<KoboldEntity> members;
      EyeAndKoboldColor color;
      TribeState state = TribeState.REST;
      BlockPos homePosition = null;
      Collection<TribeTask> tasks = new ArrayList<>();
      HashSet<EntityLivingBase> attackTargets = new HashSet<>();
      HashSet<BlockPos> chests = new HashSet<>();
      HashSet<BlockPos> beds = new HashSet<>();
      HashMap<UUID, BlockPos> memberPositions = new HashMap<>();
      boolean followMode = false;

      public a(UUID uuid, EyeAndKoboldColor eyeAndKoboldColor, KoboldEntity koboldEntity, List<KoboldEntity> list) {
         this.tribeId = uuid;
         this.color = eyeAndKoboldColor;
         this.leader = koboldEntity;
         this.members = list;
      }

      public a(UUID uuid, EyeAndKoboldColor eyeAndKoboldColor) {
         this.tribeId = uuid;
         this.color = eyeAndKoboldColor;
         this.members = new ArrayList<>();
      }

      public void setMasterId(UUID uuid) {
         this.masterId = uuid;
      }

      public UUID getMasterId() {
         return this.masterId;
      }

      public void cancelTask(TribeTask tribeTask) {
         if (!this.tasks.contains(tribeTask)) {
            return;
         }

         for (KoboldEntity koboldEntity : tribeTask.workers) {
            koboldEntity.setCurrentAction(SexAction.NULL);
            koboldEntity.setNoGravity(false);
            koboldEntity.noClip = false;
            koboldEntity.getDataManager().set(GirlEntity.SHOULD_BE_AT_TARGET_POS, false);
         }

         this.tasks.remove(tribeTask);
         if (tribeTask.blocks.isEmpty() || this.masterId == null) {
            return;
         }

         EntityPlayerMP entityPlayerMP = FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayerByUUID(this.masterId);
         if (entityPlayerMP == null) {
            return;
         }

         ModNetwork.network.sendTo((IMessage)new SendBlocksPacket(tribeTask.blocks, false), entityPlayerMP);
      }

      public HashMap<UUID, BlockPos> getMemberPositions() {
         return this.memberPositions;
      }

      public void setMemberPosition(UUID uuid, BlockPos blockPos) {
         this.memberPositions.put(uuid, blockPos);
      }

      public void removeMemberPosition(UUID uuid) {
         this.memberPositions.remove(uuid);
      }

      public void removeAttackTarget(EntityLivingBase livingBase) {
         this.attackTargets.remove(livingBase);
      }

      public void addAttackTarget(EntityLivingBase livingBase) {
         this.attackTargets.add(livingBase);
      }

      public HashSet<EntityLivingBase> getAttackTargets() {
         return this.attackTargets;
      }

      public int getMemberCount() {
         HashSet set = new HashSet();

         for (KoboldEntity var3 : this.members) {
            set.add(var3.getGirlUuid());
         }

         for (Entry var5 : this.memberPositions.entrySet()) {
            set.add(var5.getKey());
         }

         return set.size();
      }

      public BlockPos getHomePosition() {
         return this.homePosition;
      }

      public void setHomePosition(BlockPos blockPos) {
         this.homePosition = blockPos;
      }

      public void addTask(TribeTask tribeTask) {
         this.tasks.add(tribeTask);
      }

      public TribeState getState() {
         return this.state;
      }

      public void setState(TribeState tribeState) {
         this.state = tribeState;
      }

      public void addMember(KoboldEntity koboldEntity) {
            if (this.members.contains(koboldEntity)) {
               return;
            }

         UUID uuid = koboldEntity.getGirlUuid();
         ArrayList<KoboldEntity> list2 = new ArrayList<KoboldEntity>();

         for (KoboldEntity var5 : this.members) {
               if (var5.getGirlUuid().equals(uuid)) {
                  list2.add(var5);
               }
         }

         for (KoboldEntity var9 : list2) {
            Main.LOGGER
               .warn(
                  String.format("Removed old entry of kobold called %s with UUID %s owned by %s", var9.getCharacterName(), var9.getGirlUuid(), this.masterId)
               );
            this.removeMember(var9);
         }

         this.members.add(koboldEntity);
      }

      public void removeMember(KoboldEntity koboldEntity) {
         this.members.remove(koboldEntity);
      }

      KoboldEntity pickReplacementLeader() {
         KoboldEntity koboldEntity = null;

         for (KoboldEntity var3 : this.members) {
               if (var3.isDead) {
                  continue;
               }

            if (koboldEntity == null) {
               koboldEntity = var3;
            } else {
               float f = koboldEntity.getDataManager().get(KoboldEntity.SIZE);
               float f3 = var3.getDataManager().get(KoboldEntity.SIZE);
               if (f3 < f) {
                  koboldEntity = var3;
               }
            }
         }

         return koboldEntity;
      }
   }

   public static class b extends WorldSavedData {
      public b(String string) {
         super(string);
      }

      @SubscribeEvent
      public void onWorldSave(Save save) {
         World world = save.getWorld();
         world.getMapStorage().setData("tribes", this);
         this.markDirty();
      }

      @SubscribeEvent
      public void onWorldLoad(Load load) {
         World world = load.getWorld();
         world.getMapStorage().getOrLoadData(TribeManager.b.class, "tribes");
      }

      @SubscribeEvent
      public void onPlayerSleepInBed(PlayerSleepInBedEvent playerSleepInBedEvent) {
            if (TribeManager.isKoboldBed(playerSleepInBedEvent.getPos())) {
               playerSleepInBedEvent.setResult(SleepResult.OTHER_PROBLEM);
            }
      }

      @SubscribeEvent
      public void onBlockPlace(PlaceEvent placeEvent) {
         BlockPos blockPos = placeEvent.getPos();
         IBlockState blockState = placeEvent.getState();
         World world = placeEvent.getWorld();

            if (world.isRemote) {
               return;
            }

            if (!(blockState.getBlock() instanceof BlockChest)) {
               return;
            }

         Type type = ((BlockChest)world.getBlockState(blockPos).getBlock()).chestType;
         BlockPos blockPos2 = null;

         if (world.getBlockState(blockPos.north()).getBlock() instanceof BlockChest
            && type.equals(((BlockChest)world.getBlockState(blockPos.north()).getBlock()).chestType)) {
            blockPos2 = blockPos.north();
         }

         if (world.getBlockState(blockPos.east()).getBlock() instanceof BlockChest
            && type.equals(((BlockChest)world.getBlockState(blockPos.east()).getBlock()).chestType)) {
            blockPos2 = blockPos.east();
         }

         if (world.getBlockState(blockPos.south()).getBlock() instanceof BlockChest
            && type.equals(((BlockChest)world.getBlockState(blockPos.south()).getBlock()).chestType)) {
            blockPos2 = blockPos.south();
         }

         if (world.getBlockState(blockPos.west()).getBlock() instanceof BlockChest
            && type.equals(((BlockChest)world.getBlockState(blockPos.west()).getBlock()).chestType)) {
            blockPos2 = blockPos.west();
         }

         if (blockPos2 == null) {
            return;
         }

         for (Entry var8 : TribeManager.TRIBES_BY_ID.entrySet()) {
            TribeManager.a var9 = (TribeManager.a)var8.getValue();

               if (!var9.chests.contains(blockPos2)) {
                  continue;
               }

            var9.chests.add(blockPos);
            UUID uuid = TribeManager.getOwningPlayerId((UUID)var8.getKey());

               if (uuid == null) {
                  continue;
               }

            EntityPlayerMP playerMp = (EntityPlayerMP)world.getPlayerEntityByUUID(uuid);

               if (playerMp == null) {
                  continue;
               }

            ModNetwork.network.sendTo(new SendBlocksPacket(blockPos, true), playerMp);
         }
      }

      @SubscribeEvent
      public void onEntityJoinWorld(EntityJoinWorldEvent entityJoinWorldEvent) {
         Entity entity = entityJoinWorldEvent.getEntity();
         if (entity instanceof EntityZombie) {
            EntityZombie entityZombie = (EntityZombie)entity;
            entityZombie.targetTasks.addTask(3, new AttackKoboldTargetAI(entityZombie, true, false));
         }

         if (entity instanceof AbstractSkeleton) {
            AbstractSkeleton abstractSkeleton = (AbstractSkeleton)entity;
            abstractSkeleton.targetTasks.addTask(3, new AttackKoboldTargetAI(abstractSkeleton, true, false));
         }

         if (entity instanceof EntitySpider) {
            EntitySpider entitySpider = (EntitySpider)entity;
            entitySpider.targetTasks.addTask(3, new AttackKoboldTargetAI(entitySpider, true, true));
         }
      }

      @SubscribeEvent
      public void onBlockBreak(BreakEvent breakEvent) {
         BlockPos blockPos = breakEvent.getPos();
         World world = breakEvent.getWorld();

            if (world.isRemote) {
               return;
            }

         IBlockState blockState = world.getBlockState(blockPos);
         Block block = blockState.getBlock();
         if (block instanceof BlockChest) {
            for (Entry var7 : TribeManager.TRIBES_BY_ID.entrySet()) {
               TribeManager.a var8 = (TribeManager.a)var7.getValue();

                  if (!var8.chests.contains(blockPos)) {
                     continue;
                  }

               var8.chests.remove(blockPos);
               UUID uuid = TribeManager.getOwningPlayerId((UUID)var7.getKey());

                  if (uuid == null) {
                     continue;
                  }

               EntityPlayerMP playerMp = (EntityPlayerMP)world.getPlayerEntityByUUID(uuid);

                  if (playerMp == null) {
                     continue;
                  }

               ModNetwork.network.sendTo(new SendBlocksPacket(blockPos, false), playerMp);
            }
         }

         if (block instanceof BlockBed) {
            for (Entry var21 : TribeManager.TRIBES_BY_ID.entrySet()) {
               TribeManager.a var22 = (TribeManager.a)var21.getValue();

                  if (!var22.beds.contains(blockPos)) {
                     continue;
                  }

               BlockPos blockPos2 = WorldUtil.getBedHeadPos(blockPos, blockState);
               var22.beds.remove(blockPos);
               var22.beds.remove(blockPos2);
               UUID uuid2 = TribeManager.getOwningPlayerId((UUID)var21.getKey());

                  if (uuid2 == null) {
                     continue;
                  }

               EntityPlayerMP playerMp2 = (EntityPlayerMP)world.getPlayerEntityByUUID(uuid2);

                  if (playerMp2 == null) {
                     continue;
                  }

               HashSet set = new HashSet();
               set.add(blockPos);
               set.add(blockPos2);
               ModNetwork.network.sendTo(new SendBlocksPacket(set, false), playerMp2);
            }
         }
      }

      String consumeStringTag(String string, NBTTagCompound nbt) {
         String string2 = nbt.getString(string);
         nbt.setString(string, "");
         return string2;
      }

      @Override
      public void readFromNBT(NBTTagCompound nbt) {
         int i = 0;

         while (true) {
            String string = this.consumeStringTag("tribeId" + i, nbt);

               if ("".equals(string)) {
                  return;
               }

            UUID uuid = UUID.fromString(string);
            EyeAndKoboldColor eyeAndKoboldColor = EyeAndKoboldColor.valueOf(this.consumeStringTag("tribeColor" + i, nbt));
            TribeManager.createTribe(uuid, eyeAndKoboldColor);
            String string2 = this.consumeStringTag("tribeMaster" + i, nbt);

               if (!"".equals(string2)) {
                  TribeManager.setTribeMasterId(uuid, UUID.fromString(string2));
               }

            int i7 = 0;

            while (true) {
               String string3 = this.consumeStringTag(uuid.toString() + "member" + i7 + "pos", nbt);

                  if ("".equals(string3)) {
                     break;
                  }

               String string4 = this.consumeStringTag(uuid.toString() + "member" + i7 + "id", nbt);

                  if ("".equals(string4)) {
                     break;
                  }

               String[] stringArray = string3.split("\\|");
               BlockPos blockPos = new BlockPos(Integer.parseInt(stringArray[0]), Integer.parseInt(stringArray[1]), Integer.parseInt(stringArray[2]));
               UUID uuid2 = UUID.fromString(string4);
               TribeManager.setMemberPosition(uuid, uuid2, blockPos);
               i7++;
            }

            int i8 = 0;

            while (true) {
               String string5 = this.consumeStringTag(uuid.toString() + "bed" + i8, nbt);

                  if ("".equals(string5)) {
                     break;
                  }

               String[] stringArray2 = string5.split("\\|");
               BlockPos blockPos2 = new BlockPos(Integer.parseInt(stringArray2[0]), Integer.parseInt(stringArray2[1]), Integer.parseInt(stringArray2[2]));
               TribeManager.addBed(uuid, blockPos2);
               i8++;
            }

            int i9 = 0;

            while (true) {
               String string6 = this.consumeStringTag(uuid.toString() + "chest" + i9, nbt);

                  if ("".equals(string6)) {
                     break;
                  }

               String[] stringArray3 = string6.split("\\|");
               BlockPos blockPos3 = new BlockPos(Integer.parseInt(stringArray3[0]), Integer.parseInt(stringArray3[1]), Integer.parseInt(stringArray3[2]));
               TribeManager.addChest(uuid, blockPos3);
               i9++;
            }

            int i10 = 0;

            while (true) {
               String string7 = this.consumeStringTag(uuid.toString() + i10 + "taskKind", nbt);
               if ("".equals(string7)) {
                  break;
               }

               String string8 = this.consumeStringTag(uuid.toString() + i10 + "facing", nbt);
               EnumFacing facing2 = EnumFacing.NORTH;
               if (!"".equals(string8)) {
                  facing2 = EnumFacing.byName(string8);
               }

               String string9 = this.consumeStringTag(uuid.toString() + i10 + "pos", nbt);
               String[] stringArray4 = string9.split("\\|");
               BlockPos blockPos4 = new BlockPos(Integer.parseInt(stringArray4[0]), Integer.parseInt(stringArray4[1]), Integer.parseInt(stringArray4[2]));
               HashSet set = new HashSet();
               int i11 = 0;

               while (true) {
                  String string10 = this.consumeStringTag(uuid.toString() + i10 + "block" + i11, nbt);
                  if ("".equals(string10)) {
                     break;
                  }

                  String[] stringArray5 = string10.split("\\|");
                  BlockPos blockPos5 = new BlockPos(Integer.parseInt(stringArray5[0]), Integer.parseInt(stringArray5[1]), Integer.parseInt(stringArray5[2]));
                  set.add(blockPos5);
                  i11++;
               }

               TribeManager.addTask(uuid, new TribeTask(blockPos4, TribeTask.a.valueOf(string7), set, facing2));
               i10++;
            }

            i++;
         }
      }

      @Override
      public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
         int i = 0;

         for (Entry var4 : TribeManager.TRIBES_BY_ID.entrySet()) {
            TribeManager.a var5 = (TribeManager.a)var4.getValue();
            UUID uuid = (UUID)var4.getKey();
            UUID uuid2 = var5.getMasterId();

               nbt.setString("tribeId" + i, uuid.toString());
               nbt.setString("tribeColor" + i, var5.color.toString());
               if (uuid2 != null) {
                  nbt.setString("tribeMaster" + i, uuid2.toString());
               }

            int i7 = 0;
            HashSet set = new HashSet();

            for (KoboldEntity var11 : var5.members) {
                  if (var11.isDead) {
                     continue;
                  }

               BlockPos blockPos = var11.getPosition();
               UUID uuid3 = var11.getGirlUuid();
               nbt.setString(uuid.toString() + "member" + i7 + "pos", blockPos.getX() + "|" + blockPos.getY() + "|" + blockPos.getZ());
               nbt.setString(uuid.toString() + "member" + i7 + "id", uuid3.toString());
               set.add(uuid3);
               i7++;
            }

            for (Entry var23 : var5.memberPositions.entrySet()) {
               UUID uuid4 = (UUID)var23.getKey();
               BlockPos blockPos2 = (BlockPos)var23.getValue();

                  if (set.contains(uuid4)) {
                     continue;
                  }

               nbt.setString(uuid.toString() + "member" + i7 + "pos", blockPos2.getX() + "|" + blockPos2.getY() + "|" + blockPos2.getZ());
               nbt.setString(uuid.toString() + "member" + i7 + "id", uuid4.toString());
               set.add(uuid4);
               i7++;
            }

            int i8 = 0;

            for (BlockPos var27 : var5.beds) {
               nbt.setString(uuid.toString() + "bed" + i8, var27.getX() + "|" + var27.getY() + "|" + var27.getZ());
               i8++;
            }

            int i9 = 0;

            for (BlockPos var31 : var5.chests) {
               nbt.setString(uuid.toString() + "chest" + i9, var31.getX() + "|" + var31.getY() + "|" + var31.getZ());
               i9++;
            }

            int i10 = 0;

            for (TribeTask var14 : var5.tasks) {
               nbt.setString(uuid.toString() + i10 + "taskKind", var14.kind.toString());
               nbt.setString(uuid.toString() + i10 + "pos", var14.position.getX() + "|" + var14.position.getY() + "|" + var14.position.getZ());
               nbt.setString(uuid.toString() + i10 + "facing", var14.facing.getName());
               int i11 = 0;

               for (BlockPos var17 : var14.blocks) {
                  nbt.setString(uuid.toString() + i10 + "block" + i11, var17.getX() + "|" + var17.getY() + "|" + var17.getZ());
                  i11++;
               }

               i10++;
            }

            i++;
         }

         return nbt;
      }
   }
}
