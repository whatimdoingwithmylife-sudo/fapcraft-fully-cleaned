# Bug notes

Every entry is also marked in the source: `// BUGFIX` for fixed bugs,
`// BUG (suspected):` for things that look wrong but were left alone on
purpose to keep behavior identical.

160 entries total — 45 fixed, 115 suspected.

## Package: `(root)`
### Fixed bugs
- **`Main.java` line 113**: default template was invalid JSON with typo'd keys

## Package: `command`
### Fixed bugs
- **`FutaCommand.java` line 79**: ZKM's manual close-on-happy-path-only emulation replaced with real try-with-resources (the writer previously leaked on IOException).

### Suspected bugs (documented, not fixed)
- **`DevDebugCommands.java` line 183**: the original code calls isDevEnvironment() but ignores the result —
- **`DevDebugCommands.java` line 242**: catches NPE instead of NumberFormatException — malformed input is not handled here.
- **`FutaCommand.java` line 31**: readLine() returns null for an empty settings file — the resulting NPE is swallowed and futaEnabled silently keeps its default.
- **`FutaCommand.java` line 108**: CME swallowed by ZKM; iterating GirlEntity.getAllGirls() while entities unload can skip the particle spawn.
- **`LocateGoblinLairCommand.java` line 55**: CME swallowed by ZKM; iterating GirlEntity.getAllGirls() while entities unload can skip the nearest-lair search.

## Package: `custommodel`
### Fixed bugs
- **`CustomModelManager.java` line 607**: the FileInputStream for the cfg file was never closed

### Suspected bugs (documented, not fixed)
- **`CustomModelManager.java` line 215**: the server IP is interpolated into a filesystem path without
- **`CustomModelManager.java` line 640**: unlike 'wear_type' and 'which_lighting' above, 'which_girls'
- **`CustomModelManager.java` line 702**: 'version' is also used without a null check — a cfg file

## Package: `data`

### Suspected bugs (documented, not fixed)
- **`CustomGirlNameData.java` line 17**: readFromNBT never clears this static map before merging the

## Package: `entity`
### Fixed bugs
- **`BiaEntity.java` line 398**: give up after 50 attempts — previously the loop had no working exit for this case,
- **`GalathEntity.java` line 1199**: Z-delta was missing (X summed twice — copy-paste typo in Manhattan-distance gate).
- **`PlayerGoblinEntity.java` line 581**: capture the owner player before clearing the owner UUID — previously setOwnerUuid(null)

### Suspected bugs (documented, not fixed)
- **`BiaEntity.java` line 134**: NPEs if the partner is null or has logged off (getPlayerByUUID returns null)
- **`BiaEntity.java` line 141**: "BiaEntity.TARGET_POSITION == null" compares the static DataParameter field (never null)
- **`EnergyBallEntity.java` line 171**: ownerGalath can be null (EnergyBallEntity(World) ctor); isValidSummonSpot()
- **`GalathEntity.java` line 750**: CME swallowed by ZKM; GirlEntity.getAllGirls() is a shared live list, so the proximity scan can silently abort.
- **`GalathEntity.java` line 1029**: the killer parameter is discarded; startKnockOutFly(null) launches her in a random direction instead of away from the killer.
- **`GalathEntity.java` line 1097**: uses sin() where asin() is expected for a pitch angle, and divides by d==0 (NaN) if the two eye positions coincide.
- **`GalathEntity.java` line 1654**: hardcoded 2.1474836E9f ("instant kill") instead of the EXECUTE_DAMAGE constant (1000.0f, currently unused); intent unclear, left as-is.
- **`GalathEntity.java` line 1897**: unbounded retry loop — spins forever (freezing the tick) if no GalathAction passes isCurrentPhase.
- **`GalathEntity.java` line 2365**: NBT flag asymmetry — writes despawnRequested as "sexmod:despawned", while readEntityFromNBT loads it into the despawned field (round-trips, but the flags differ).
- **`GalathEntity.java` line 2376**: see writeEntityToNBT — writes from despawnRequested, reads into despawned.
- **`GalathEntity.java` line 3025**: CME swallowed by ZKM; GirlEntity.getAllGirls() is a shared live list, so the boost lookup can silently abort.
- **`GalathEntity.java` line 3153**: CME swallowed by ZKM; GirlEntity.getAllGirls() is a shared live list, so the energy-ball render pass can silently abort.
- **`GirlEntity.java` line 486**: NBT save/load asymmetry — MASTER, PARTNER_UUID, CURRENT_ACTION/QUEUED_ACTION,
- **`GirlEntity.java` line 754**: no null check on the player lookup — NPEs if uuid does not resolve to an online player
- **`GirlEntity.java` line 861**: biome is checked at blockPos2.add(i12, i14, 0) instead of the actual block
- **`GirlEntity.java` line 914**: biome is checked at blockPos2.add(i9, i10, 0) instead of the actual block
- **`GirlEntity.java` line 1130**: CME swallowed by ZKM; partner-girl lookup silently returns null when the girl list changes mid-iteration
- **`GirlEntity.java` line 1159**: CME swallowed by ZKM; girl lookup silently returns null when the girl list changes mid-iteration
- **`GirlEntity.java` line 1209**: CME swallowed by ZKM; alternate-action keypress silently dropped when the girl list changes mid-iteration
- **`GirlEntity.java` line 1244**: CME swallowed by ZKM; orgasm trigger silently dropped when the girl list changes mid-iteration
- **`GirlEntity.java` line 1276**: player2 can still be null when the partner UUID no longer resolves to an online
- **`GirlEntity.java` line 1469**: no null check on the partner lookup — NPEs when the girl has no partner
- **`GirlEntity.java` line 1681**: indices are written to MODEL_SEED unclamped — no bounds check against
- **`GirlEntity.java` line 1710**: Integer.parseInt throws NumberFormatException for an empty MODEL_SEED ("" splits to [""])
- **`GirlEntity.java` line 1724**: getGirlByUuidClient/Server return null when no girl matches uUID —
- **`GoblinEntity.java` line 570**: CME swallowed by ZKM; GirlEntity.getAllGirls() is a shared live list, so the scan can silently abort mid-iteration.
- **`GoblinEntity.java` line 634**: uses sin() where asin() is expected for a pitch angle, and divides by d==0 (NaN) if the two eye positions coincide.
- **`GoblinEntity.java` line 1136**: division by zero (NaN direction weights) if the goblin shares its exact XZ position with the player.
- **`GoblinEntity.java` line 2225**: CME swallowed by ZKM; GirlEntity.getAllGirls() is a shared live list, so the transfer scan can silently abort.
- **`GoblinEntity.java` line 2284**: CME swallowed by ZKM; GirlEntity.getAllGirls() is a shared live list, so the owner lookup can silently abort.
- **`JennyEntity.java` line 125**: NPEs if the partner UUID no longer resolves to an online player (getPlayerByUUID returns null)
- **`JennyEntity.java` line 157**: the "reached target" check compares the position Vec3d against the static
- **`JennyEntity.java` line 163**: NPEs if the partner is null or has logged off (getPlayerByUUID returns null)
- **`KoboldEntity.java` line 2101**: getItem() receives the base-tree position/state but the block of blockPos5 (mixed arguments) — the dropped item may not match the destroyed block.
- **`LunaEntity.java` line 259**: NPE if the partner is no longer online (getPlayerByUUID returns null here).
- **`PlayerGirlEntity.java` line 584**: ConcurrentModificationException swallowed by ZKM; unassignedGirls is
- **`PlayerGoblinEntity.java` line 1303**: player-as-goblin rendering state leaking into the vanilla player — noClip/noGravity are
- **`PlayerGoblinEntity.java` line 1348**: player-as-goblin rendering state leaking into the vanilla player — players rendered
- **`PlayerJennyEntity.java` line 137**: owner player may be offline -> getPlayerEntityByUUID() returns null -> NPE.
- **`PlayerSlimeEntity.java` line 162**: entityPlayer2 may be null (owner offline / uuid not set) -> NPE below.

## Package: `event`

### Suspected bugs (documented, not fixed)
- **`PlayerHideHandler.java` line 68**: CME swallowed by ZKM; iterating GirlEntity.getAllGirls() during rendering can skip the hand-cancel check.
- **`PlayerLoginHandler.java` line 139**: partner may be offline — getPlayerEntityByUUID returns null and sendTo/resetPlayer would NPE.

## Package: `init`

### Suspected bugs (documented, not fixed)
- **`ModGuiHandler.java` line 36**: n is hardcoded to 2, so both preload branches below are dead code — the class-preload this method promises never runs.
- **`ModGuiHandler.java` line 52**: CME swallowed by ZKM while iterating GirlEntity.getAllGirls().
- **`ModGuiHandler.java` line 68**: CME swallowed by ZKM while iterating GirlEntity.getAllGirls().
- **`ModGuiHandler.java` line 88**: CME swallowed by ZKM while iterating GirlEntity.getAllGirls().
- **`ModGuiHandler.java` line 104**: CME swallowed by ZKM while iterating GirlEntity.getAllGirls().
- **`ModGuiHandler.java` line 125**: CME swallowed by ZKM while iterating GirlEntity.getAllGirls().
- **`ModGuiHandler.java` line 140**: CME swallowed by ZKM while iterating GirlEntity.getAllGirls().

## Package: `item`
### Fixed bugs
- **`ItemAlliesLamp.java` line 94**: reflective shim replaced by the original direct call.
- **`ItemAlliesLamp.java` line 119**: reflective loot shims only resolved names in the dev
- **`ItemKoboldEgg.java` line 94**: the egg was consumed even in creative mode; every other

### Suspected bugs (documented, not fixed)
- **`ItemGalathCoin.java` line 214**: CME swallowed by ZKM; GirlEntity.getAllGirls() is mutated
- **`ItemGalathCoin.java` line 355**: CME swallowed by ZKM; GirlEntity.getAllGirls() is mutated

## Package: `network`
### Fixed bugs
- **`BeeOpenChestPacket.java` line 46**: sender-trust — the chest GUI now opens on the VERIFIED
- **`ChangeDataParameterPacket.java` line 53**: sender-trust — data-parameter rewrites are now restricted
- **`ClaimTribePacket.java` line 57**: sender-trust — tribe MASTER is now set from the VERIFIED
- **`OpenEquipmentGuiPacket.java` line 45**: sender-trust — the GUI used to open on whatever player the
- **`RemoveGirlPacket.java` line 41**: sender-trust — only the girl's master/partner (or anyone,
- **`RemoveItemsPacket.java` line 45**: sender-trust — payment items are now removed from the
- **`RemoveItemsPacket.java` line 52**: skip empty slots before comparing items (was: NPE on empty slot).
- **`ResetAnimationControllerPacket.java` line 51**: sender-trust — animation resets are now restricted to
- **`SendGirlToSexPacket.java` line 41**: sender-trust — only the girl's master/partner (or anyone,
- **`SetNewHomePacket.java` line 47**: sender-trust — only the girl's master/partner (or anyone,
- **`SetPlayerForGirlPacket.java` line 49**: sender-trust — the handler previously trusted the packet's
- **`SetPlayerForGirlPacket.java` line 57**: replaced ZKM NPE-driven control flow (calling getName() purely to trigger NPE) with an explicit null check.
- **`SexPromptPacket.java` line 62**: sender-trust — the verified sender must be one of the two
- **`StartStandingSexAnimationPacket.java` line 49**: sender-trust — a client can now only start actions on its
- **`TeleportPlayerPacket.java` line 76**: sender-trust — a client can now only teleport ITSELF
- **`UpdateEquipmentPacket.java` line 47**: sender-trust — only the girl's master/partner (or anyone,
- **`UploadInventoryToServerPacket.java` line 67**: sender-trust — the uploaded inventory is now applied to
- **`UploadInventoryToServerPacket.java` line 78**: length validation — a short array from a modified client previously threw AIOOBE.
- **`UploadModelStringPacket.java` line 69**: sender-trust — model uploads are now restricted to the
- **`UploadModelStringPacket.java` line 76**: null-check — getGirlByUuidServer may return null and validateCustomizationValues would NPE.

### Suspected bugs (documented, not fixed)
- **`CatActivateFishingPacket.java` line 56**: lunaRodStack may be null/empty — getItem() on it would NPE.
- **`ForcePlayerGirlUpdatePacket.java` line 48**: client-side handler mutates entity DataManager directly on the netty thread instead of scheduling via Minecraft.addScheduledTask.
- **`MakeRichWishPacket.java` line 44**: spawn position 'pos' comes from the packet with no ownership/distance validation; any player can spawn valuables at arbitrary coordinates.
- **`RequestRidingPacket.java` line 31**: server-side handler mutates world/entity state directly on the netty thread instead of scheduling via addScheduledTask.
- **`SendChatMessagePacket.java` line 78**: get(0) without an isEmpty() check — throws IndexOutOfBoundsException when no girl matches girlUuid.
- **`StartGirlInteractionPacket.java` line 92**: CME swallowed by ZKM; iterating GirlEntity.getGirlsByUuid while girl AI mutates the entity list can silently skip girls.
- **`StartStandingSexAnimationPacket.java` line 65**: if no girl matches, playerGirlEntity is left pointing at the last PlayerGirlEntity iterated (possibly remote/foreign) instead of keeping the looked-up girl.
- **`StartStandingSexAnimationPacket.java` line 75**: exception swallowed by ZKM while iterating GirlEntity.getAllGirls().
- **`UpdatePlayerModelPacket.java` line 66**: CME swallowed by ZKM; removing entities while iterating GirlEntity.getAllGirls() can skip removals.
- **`UploadModelStringPacket.java` line 127**: IndexOutOfBounds swallowed by ZKM; list shorter than the girl's option counts is treated as invalid.

## Package: `render`
### Fixed bugs
- **`ArmedGirlGeoRenderer.java` line 77**: validate itemStack before using it; getItemRotation() used to be called
- **`GalathNpcRenderer.java` line 121**: restored override wiring dropped by the decompiler merge.
- **`GalathNpcRenderer.java` line 762**: restored override dropped by the decompiler merge.
- **`GirlGeoRenderer.java` line 452**: restored GeckoLib entry-point overrides dropped by the
- **`GoblinNpcRenderer.java` line 155**: restored override dropped by the decompiler merge.

### Suspected bugs (documented, not fixed)
- **`AlliePlayerRenderer.java` line 172**: INSTANCES grows forever and renderers are never removed; old renderer
- **`CustomModelEntityRenderer.java` line 344**: girlEntity can be null here (owner girl despawned / not yet synced),
- **`CustomModelEntityRenderer.java` line 400**: IllegalStateException swallowed by ZKM; hides matrix stack push/pop
- **`GalathNpcRenderer.java` line 524**: look-at math is broken — targetPos interpolates the girl's own
- **`GalathNpcRenderer.java` line 799**: childBones.get(0) throws IndexOutOfBoundsException if the coin bone
- **`GirlGeoRenderer.java` line 208**: the third-person camera-offset block below is dead code — i is
- **`GirlGeoRenderer.java` line 872**: IllegalStateException swallowed by ZKM; hides MATRIX_STACK
- **`GoblinNpcRenderer.java` line 363**: the length guard only checks < 8, but indices 8/9 are read below;
- **`GoblinPlayerRenderer.java` line 52**: the length guard only checks < 8, but indices 8/9 are read below;
- **`ManglelieNpcRenderer.java` line 345**: getBone(cheekL/cheekR) returns null and NPEs if the current
- **`PlayerGirlGeoRenderer.java` line 154**: this mainhand/offhand swap runs for EVERY bone while a bow is used,
- **`PlayerGirlGeoRenderer.java` line 220**: IllegalStateException swallowed by ZKM; hides MATRIX_STACK push/pop
- **`TintedPlayerGirlRenderer.java` line 122**: this mainhand/offhand swap runs for EVERY bone while a bow is used,
- **`TintedPlayerGirlRenderer.java` line 188**: IllegalStateException swallowed by ZKM; hides MATRIX_STACK push/pop

## Package: `util`
### Fixed bugs
- **`PlayerSkinDownloader.java` line 24**: the BufferedReader over the session-server stream was never
- **`WorldUtil.java` line 226**: was a reflective *Compat shim (added for an old stripped dev jar).
- **`WorldUtil.java` line 233**: isBed/getPickBlock were likewise reflective shims that only worked

### Suspected bugs (documented, not fixed)
- **`PlayerSkinDownloader.java` line 51**: the skin URL is taken verbatim from the (base64-decoded)
- **`VectorUtil.java` line 81**: division by zero — when start and end are equal (d == d4) the

## Package: `worldgen`
### Fixed bugs
- **`GirlHouseGenerator.java` line 190**: was a reflective getBiomeForCoordsCompat shim (old stripped dev jar
- **`GirlHouseGenerator.java` line 354**: the result of Vec3d#add was discarded (Vec3d is immutable), so the

### Suspected bugs (documented, not fixed)
- **`GirlHouseGenerator.java` line 70**: the "ellie" template is registered twice (see the identical entry

## Package: `client/gui`
### Fixed bugs
- **`GirlStorageChestScreen.java` line 63**: was iterating GirlEquipmentContainer.OPEN_CONTAINERS (copy-paste from GirlEquipmentScreen); on close, chest contents packet was never sent / sent with wrong slot layout.

### Suspected bugs (documented, not fixed)
- **`GirlEquipmentContainer.java` line 22**: entries are never removed from OPEN_CONTAINERS (memory leak; multiple containers may share a sessionId).
- **`GirlStorageChestContainer.java` line 15**: entries are never removed from OPEN_CONTAINERS (memory leak; multiple containers may share a sessionId).
- **`GoblinShoulderActionWheelScreen.java` line 99**: NPE swallowed by ZKM; most likely this.mc is null when the screen renders before initGui/transition frames.
- **`HornyMeterHudOverlay.java` line 110**: slideProgress, displayedLevel and climaxAnimProgress are not reset here,
- **`KoboldTribeTaskWheelScreen.java` line 166**: NPE swallowed by ZKM; most likely this.mc is null when the screen renders before initGui/transition frames.
- **`LunaEquipmentContainer.java` line 21**: entries are never removed from OPEN_CONTAINERS (memory leak; multiple containers may share a sessionId).

## Package: `entity/tribe`
### Fixed bugs
- **`TribeTask.java` line 118**: was `blockPos.down()`, re-assigning the same offset every iteration

### Suspected bugs (documented, not fixed)
- **`TribeManager.java` line 685**: subtract(new Vec3i(-3,-3,-3)) ADDS 3 to the position, so min == max == blockPos+(3,3,3)
- **`TribeManager.java` line 703**: list2 (members whose kobold is no longer in the world) is computed but never

## Package: `item/renderer`
### Fixed bugs
- **`AlliesLampItemRenderer.java` line 38**: the BufferedReader over the session-server stream was never

### Suspected bugs (documented, not fixed)
- **`DragonStaffItemRenderer.java` line 173**: if the holder stands exactly on a waypoint, d is 0.0 and all

## Package: `model/geo`
### Fixed bugs
- **`GirlGeoModel.java` line 75**: off-by-one bounds check; AIOOBE when CURRENT_MODEL == outfitModelLocations.length.
- **`GoblinGeoModel.java` line 169**: return value was discarded; fallback-to-partner branch was dead.
- **`SlimeGeoModel.java` line 35**: off-by-one bounds check (same bug as GirlGeoModel.getModelLocation);

### Suspected bugs (documented, not fixed)
- **`BeeGeoModel.java` line 91**: "armorPantsLowR" is listed twice; the duplicate slot was
- **`EllieGeoModel.java` line 76**: sitDownHeadYawLimits only contains the keys 0/-90/90; any other
- **`EllieGeoModel.java` line 114**: "armorPantsLowR" is listed twice; the duplicate slot was
- **`GalathGeoModel.java` line 58**: no bounds check on CURRENT_MODEL before indexing
- **`GirlGeoModel.java` line 51**: static flag is never reset when the world unloads, so the
- **`GirlGeoModel.java` line 137**: if the entity did not move between the two points, the shared
- **`GoblinGeoModel.java` line 186**: bone names use CamelCase ("LeftLeg"/"RightLeg") while every other
- **`KoboldGeoModel.java` line 248**: "< 0.0" is applied to a sum of Math.abs() values, which can never
- **`KoboldGeoModel.java` line 283**: "armorPantsLowR" is listed twice; one of the two entries was
- **`ManglelieGeoModel.java` line 54**: no bounds check on CURRENT_MODEL before indexing
- **`SlimeGeoModel.java` line 129**: "armorPantsLowR" is listed twice; the duplicate slot was

## Package: `render/util`

### Suspected bugs (documented, not fixed)
- **`BlockMarkerRenderer.java` line 67**: CME swallowed by ZKM; markedBlocks is mutated from another thread/path
- **`FirstPersonGirlRenderer.java` line 31**: minecraft.player is used without a null check here (renderThrownGirl
- **`FirstPersonGirlRenderer.java` line 61**: CME swallowed by ZKM; the girl list is mutated while being iterated.
- **`FirstPersonGirlRenderer.java` line 127**: CME swallowed by ZKM; the girl list is mutated while being iterated.
- **`FirstPersonGirlRenderer.java` line 155**: CME swallowed by ZKM; the girl list is mutated while being iterated.
- **`FirstPersonGirlRenderer.java` line 184**: CME swallowed by ZKM; the girl list is mutated while being iterated.
- **`FirstPersonHandRenderer.java` line 69**: sendChatMessage() forwards the stack trace to the SERVER chat,
- **`JigglePhysicsHelper.java` line 21**: boneTintCache is static and never cleared; renderer instances are
