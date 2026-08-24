# Changelog

## 1.1.0-r5

Against the original v1.1 release:

Fixed:
- tribes never woke up at dawn. `getTimeBasedTribeState()` compared the raw
  world time against 12000 without `% 24000`, so from the second in-game day
  the check was always false and kobolds slept forever. `/time set day` woke
  them because it resets the counter — now they wake on their own.
- girls froze facing one direction while walking. The yaw sync in
  `GirlGeoRenderer.computeRenderOffset` ran for every girl instead of only
  for girls in target-position mode (an early return got lost during
  deobfuscation).
- Galath's coin model rendered next to her at all times instead of only
  during the give-coin interaction (dropped override in
  `GalathNpcRenderer.renderTopLevelBones`).
- goblins didn't fade out on vanish (dropped override in
  `GoblinNpcRenderer.renderGeoModel`).
- Galath didn't rotate during run/masturbate actions.
- `PatternSyntaxException` crash on world creation (bad `split("\\.")`
  constant in `RandomizedAppearanceGirlEntity`).
- chest GUI synced against the wrong container on close.
- `ArrayIndexOutOfBoundsException` in `GirlGeoModel`/`SlimeGeoModel`
  outfit selection.
- goblin throne placement ignored its rotation offset (dropped `Vec3d.add`
  result).
- kobold eggs got consumed in creative mode.
- tribe task wheel could fire two tasks at once when two quadrants tied.
- several unclosed readers/writers.
- `mcmod.info` shipped with a literal `${mcversion}` placeholder.

Security:
- packet handlers no longer trust UUIDs from the packet payload; the acting
  player is taken from the server handler, and girl-affecting packets check
  master/partner ownership. These holes existed in the original and only
  matter on multiplayer servers.

Also:
- ZKM control-flow artifacts (labeled blocks, trap helpers) rewritten to
  normal Java across the whole source.
- `Main.setConfigs` writes valid JSON.

Known issues left in on purpose: NBT save/load asymmetries in a few
entities, static fields leaking across worlds, ~396 GeckoLib MolangParser
log errors while loading animations (cosmetic, present in the original).
See BUGFIXES.md for the full list.
