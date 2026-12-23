# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**RuneEnchanting** (mod ID: `runeenchanting`) is a NeoForge mod for Minecraft 1.21.1 that implements a rune-based enchanting system. Runes modify items through mining speed, damage, and per-tick effects, similar to vanilla enchantments.

## Build Commands

```bash
./gradlew build          # Build JAR (output: build/libs/)
./gradlew runClient      # Launch Minecraft client with mod loaded
./gradlew runServer      # Launch dedicated server (--nogui)
./gradlew runData        # Run data generators (output: src/generated/resources/)
./gradlew clean          # Clean build outputs
```

No dedicated test task exists yet — use `runGameTestServer` for game tests.

## Key Dependencies

- **NeoForge 21.1.265** — mod loader
- **InsaneLib 2.5.6.0** — custom base library providing `Feature`, `ILModConfig`, and `ComponentTranslation` utilities. Source can be found at C:\Users\delvi\source\repos\Insane96\InsaneLib (branch `1.21.1`; `26.1.2` is a different Minecraft version). Since 2.4.34.0 `ILModConfig` supports `ModConfig.Type.SERVER` configs (synced to clients on login and re-synced via `ServerConfigSyncMessage` when the file changes) and automatically registers the config screen for every mod that creates an `ILModConfig`. Since 2.5.0.0 the config type is per feature (`@ConfigType`, defaulting to the module's type), so one module can have features in several config files; modules must be created before the `ILModConfig`s loading their features. Feature names generated from the class name (no `name` in `@LoadFeature`) strip the words "Feature", "Server", "Client" and "Common". InsaneLib's `Fixes` fixes MC-17876 (health above the base max health, e.g. from Healthy, lost on relog because the equipment's modifiers aren't applied yet when loading), so the Max Health Fix mod is no longer required.
- **Parchment mappings** (2024.11.17) — human-readable field/method names in decompiled code
- **Stamina 2.1.0.1** (optional, `compileOnly` from `mavenLocal`) — source in `C:\Users\delvi\source\repos\Insane96\Stamina`. `compat/StaminaCompat` checks `ModList` without touching Stamina classes and, only if installed, registers `compat/StaminaEvents` (listens to `StaminaEvent.Consumed`, used by Sprinty). Stamina itself also has a `compileOnly` on RuneEnchanting (its Vigour / Curse of Weariness runes).
- **Supplementaries** (optional, `compileOnly` from Modrinth, `supplementaries_version` is the Modrinth version id) — `compat/SupplementariesCompat` (safe bridge) / `compat/SupplementariesQuiver`. The quiver gives weapons a 1 item copy of the selected arrows and consumes them from the quiver, so `RuneHooks.getAvailableAmmo` (used by `checkRequiredAmmo` and in `useAmmo` by `ProjectileWeaponItemMixin`) counts the arrows in the quiver for runes that use more than 1 arrow (Multishot).

## Architecture

### Entry Point

`RuneEnchanting.java` — the `@Mod` class. Creates a single InsaneLib module (`MAIN_MODULE`, `runeenchanting:main`, default config type SERVER, `canBeDisabled(false)` so the TOML files have no module section) and then three `ILModConfig`s, one per config type:
- `CONFIG` — SERVER, `config/runeenchanting/main.toml`: gameplay options, `RuneFeature` and `RuneHooks`. Synced to clients, can be overridden per world in `saves/<world>/serverconfig/`.
- `COMMON_CONFIG` — COMMON, `config/runeenchanting/common.toml`: `RuneFeatureCommon` (`@ConfigType(COMMON)`, `integratedDataPack`). Must stay COMMON because the world's data packs are picked before SERVER configs are loaded.
- `CLIENT_CONFIG` — CLIENT, `config/runeenchanting/client.toml`: `RuneFeatureClient` (`@ConfigType(CLIENT)`, visual-only options: tooltips, creative tab).

Before joining a world (and on clients before the server sends them) SERVER config values are the field defaults. Provides static utilities: `location(String)` → `ResourceLocation`, `lang(String)` → translation key, `translatableLang(String)` → `Component`.

### Feature System

`RuneFeature.java` extends InsaneLib's `Feature` class (`@LoadFeature(module = RuneEnchanting.MAIN_MODULE, canBeDisabled = false)`). Handles NeoForge events: `ItemAttributeModifierEvent`, `GetEnchantmentLevelEvent`, `ItemTooltipEvent`, `RegisterCommandsEvent`, and a `disableExperience` GameRule that cancels XP orbs, XP bottles, the experience bar, and vanilla enchanting. Also exposes static dispatcher methods (e.g. `onGetMaxDamage`, `onEnchantmentDamage`, `tickEffects`, …) called from mixins. `getRunesByPriority` is the central helper that reads `REDataComponents.RUNES`, filters disabled runes, and sorts by priority.

### Rune System

`runes/Rune.java` — abstract base class for all runes. Each rune has a `ResourceLocation` ID and a priority. Provides many override points covering mining, damage, projectiles, durability, protection, experience, fishing, and per-tick effects. Supports `@Config`-annotated static fields processed via `loadConfig`/`readConfig`. Static helpers `Rune.isCurse(holder)` (curses are identified by the `runeenchanting:curse` rune tag) and `Rune.isEnabled(holder)` (`disabled` rune tag, `enableCurses` for curses, and `setEnabled(false)` in the constructor, used by Curse of Binding and Blood-fueled; there is no per-rune config toggle). There is no flag to exclude a rune from random generation: random pools (`addRandomRunes`, `createRandomRuneItem`, loot modifiers) can include curses. `removeEffects(LivingEntity)` is called periodically for runes no longer active on the entity, to clean up attribute modifiers. The attribute modifiers given by items (`addAttributeModifiers`) must use `Rune.modifierId(name, slotGroup)` as id (`runeenchanting:<name>/<slot>`, with the group of a single slot): vanilla removes an unequipped item's modifiers by id, so a fixed id shared by items in different slots (e.g. Reach on a weapon and on the chestplate) made them replace each other, and switching away from one removed the other's too.

Curse knowledge (`CurseKnowledge`, `LEARNED_CURSES` / `CURSE_LEARN_PROGRESS` attachments, shared with online teammates): unlearned curses show as "Unknown Curse". A curse is learned when the durability damage of items having it reaches `curseLearnThreshold` (multiplied by `Rune.getCurseLearnMultiplier()`, 2 for curses with no visible effect), or instantly via `CurseKnowledge.reveal(entity, curse)`, called by each curse when its effect shows up (Exposure in `RuneFeature.onChangeTargetExposure`, Vanishing in `PlayerMixin`, Binding in `ArmorSlotMixin`, Explosion through the `NBT_FROM_CURSE` flag of the scheduled explosion). `CurseKnowledge.getLearner` resolves who learns: the player, or the owner of a tamed entity (horse/wolf armor).

Kills are credited to the weapon that did them through InsaneLib's `KillCredit` (enabled in the mod's constructor), not to what the killer is holding: it also makes Looting (so Luck) work that way, and credits deaths without an attacker (fire, fall, Electrocution's shock, ...) to the last hit of the previous 5 seconds. `Rune.onKill` and `Rune.onLivingDrops` are called for that weapon and receive the `killer`, to be used instead of the damage source's entity (null in those deaths). Damage dealt by a rune in other ways must declare its weapon, or it's credited to none: `KillCredit.setWeapon` for entities (Shatterburst's shards), `WeaponDamageSource` for damage (Explosive, which keeps the weapon in the `EXPLOSIVE_WEAPON` attachment until the explosion).

Protection runes extend `DamageReductionRune`: which damage types they reduce is data driven by the damage type tag `runeenchanting:protected_by/<rune>` (whitelist), or `runeenchanting:not_protected_by/<rune>` when `isBlacklist()` is true (no rune uses it anymore: the old Protection, the only one, was replaced by Environmental Protection, a whitelist; `protection` is an alias of `environmental_protection` in `RERunes`). Fire Protection has been merged into Environmental Protection (which now includes `minecraft:is_fire`), `fire_protection` is an alias of it too. Damage types in `minecraft:bypasses_invulnerability` are never reduced. The tags are generated in `REDamageTypeTagProvider`. Damage is multiplied by `1 / damageDivisor()^n` (`damageDivisor` config per rune, 1.7, Feather Falling 4), `n` being the equipped items (in their natural slot, horse/wolf armor included) with the rune active, with no cap. When a damage source is in the tags of more protection runes (e.g. fireballs: Environmental + Projectile) only the strongest multiplier is used, they don't stack (`RuneHooks.getProtectionRuneMultiplier`). It doesn't go through vanilla's protection points (`EnchantmentHelper.getDamageProtection`, capped at 20): `LivingEntityMixin` applies it in `LivingEntity.getDamageAfterMagicAbsorb`, multiplied on top of the vanilla enchantments' protection, so it comes after armor and resistance, is skipped for `minecraft:bypasses_enchantments` / `bypasses_effects` like vanilla protection, and ends up in the `DamageContainer`'s `ENCHANTMENTS` reduction (NeoForge ignores that method's return value, only `setReduction` counts; the mixin also forces vanilla's `f3 > 0.0F` check so the reduction is applied without vanilla protection).

Concrete runes are in `runes/` and registered in `setup/RERunes.java`. Curses are in the `runes/curse/` sub-package. Rune configs are written to `runeenchanting/runes.toml`.

### Registry (`setup/RERunes.java`)

Custom NeoForge registry with key `runeenchanting:runes`. All rune `DeferredHolder`s are registered here. `registerConfigs()` processes `@Config`-annotated fields on each rune and writes to `runeenchanting/runes.toml`, a SERVER config registered manually (not through `ILModConfig`): its listener skips `ModConfigEvent.Unloading` (values can't be read once unloaded) and on `Reloading` re-syncs the file to clients with `ServerConfigSyncMessage.syncToAll`.

### Item Components (`setup/REDataComponents.java`)

Registers `RUNES` (`List<Holder<Rune>>`), `SOCKETS` (`Integer`, set per item by the InsaneLib `item_components` data files in `data/runeenchanting/item_components/sockets/`; items in the `runeenchanting:default_sockets` tag and not in `no_default_sockets` get `RuneFeature.defaultSockets` from the programmatic provider `RuneFeature.addDefaultSockets`, which data files override; sockets granted by curses are added on the fly by `RuneHelper.getSockets`), `CURSE_SOCKETS` (`Integer`, max curses on the item, set in the same data files; items without it use `RuneFeature.defaultCurseSockets`; read through `RuneHelper.getCurseSockets`, which returns 0 when `RuneFeature.enableCurses` is false — that config also makes `Rune.isEnabled` false for every curse), `STORED_RUNE` (the rune held by a rune item) and per-rune state components (`STACKED_DAMAGE`, `ELECTROCUTION_CHARGE`, `ELECTROCUTION_LAST_CHARGED_AT`, `CHARGED_JUMP`). Components that are no longer used can just be removed from the registry: items saved with an unregistered component still load (DFU's partial result, `ItemStack.parse` uses `resultOrPartial`), the component is dropped with a `Tried to load invalid item` error in the log and the item is saved without it (`stored_damage` and `fire_guardian_last_used` were removed this way). Items with more runes than sockets are "overloaded": their runes are inactive (curses still apply). Runes on an item no longer in their `rune_applicable_to` tag (e.g. after a rune's applicable items changed) are disabled on that item like disabled runes (`RuneHelper.isNotApplicable`, curses included): no effect, they don't count in `countRunes` / `countCurses` (so they take no socket and curses grant no socket), they can always be removed (`canRemoveRune`) and the grindstone takes them off (`clearRunes`). Unlike disabled runes they keep their name, shown greyed out in the tooltip and the Runic Table. Copies of a rune already on the item (e.g. after two runes were merged into one through a registry alias) are disabled the same way (`RuneHelper.isDuplicate`, index based: only the first copy works): `getRunesByPriority` / `countRunes` / `countCurses` use `distinct()`, they're greyed out with the `duplicate_rune` line in the tooltip and the Runic Table, and can always be removed (curses included). Other mods can make runes inactive the same way with `RuneHelper.registerInactiveCondition(Predicate<ItemStack>, Component tooltip)` (used by ISO for broken unvanishable items); `RuneHelper.areRunesInactive` covers both cases and is what `getRunesByPriority` / `hasRune` / `hasRuneOnArmor` check.

### Items (`setup/REItems.java`)

Registers `RUNE` (`RuneItem`, holds a rune in `STORED_RUNE`), `ENCASED_RUNE` (`EncasedRuneItem`, smelted into a random rune) and the `RUNIC_TABLE` block item.

Disabled runes are kept on items but have no effect: they're shown as "Disabled Rune" (`RuneHelper.getDisabledRunes`), can always be removed (even curses without `extractCurses`), can't be stored in the Runic Table, and are rerolled into a random enabled rune by using the rune item (`RuneItem.use`). Since vanilla updates attribute modifiers only when an item changes, `RuneHooks.refreshRuneModifiers` recalculates the runes' ones on loaded entities after `/reload` or a change to the config.

### Entities (`setup/REEntityTypes.java`)

Registers `SHARD` (`entity/ShardProjectile`, a snowball-like `ThrowableItemProjectile` rendered as flint with `ThrownItemRenderer`), shot by Shatterburst. It isn't an `AbstractArrow`, so weapon runes don't apply to it.

### Sounds (`setup/RESoundEvents.java`)

Every sound played by the mod is registered here with `register(name, vanillaSound, subtitle)`: the sound event plays the vanilla one (`"type": "event"` in `sounds.json`) but has its own subtitle (`subtitles.runeenchanting.<name>`). `sounds.json` and the subtitle translations are generated from `RESoundEvents.SOUNDS` by `RESoundDefinitionsProvider` and `RELanguageProvider`. New sounds should be added here instead of playing `SoundEvents.*` directly (UI sounds like button clicks excluded, they have no subtitle).

### Mob Effects (`setup/REMobEffects.java`)

Registers the three Momentum effects (`mining_momentum`, `movement_momentum`, `attack_momentum`, named "Momentum (mining/moving/attacking)"), applied by `MomentumRune`: each action re-applies the effect one level higher (capped by the rune's config). The per-level bonuses are attribute modifiers fixed at registration (`BLOCK_BREAK_SPEED`, `MOVEMENT_SPEED`, `ATTACK_SPEED`), so they aren't configurable. Not curable with milk. Also registers `fire_guardian_cooldown` (non-curable, applied without particles by Fire Guardian when it activates: the rune can't activate while the entity has it; its icon is a placeholder copy of vanilla Fire Resistance) and `primed` (non-curable, no particles, placeholder icon copied from vanilla Instant Damage): applied by Explosive / Curse of Explosion (`ExplosiveRune.applyPrimed`, re-applied with the full delay on each trigger), its duration is the explosion delay. `ExplosiveRune.tickScheduledExplosion` (from `tickTarget`) spawns the fuse particles and explodes on the effect's last tick; the explosion's data (power, destroy blocks, attacker UUID, from curse) stays in `ModNBTData` and the weapon in the `EXPLOSIVE_WEAPON` attachment, cleared (defused) if the effect is gone. It doesn't explode in `MobEffectEvent.Expired`, fired while vanilla iterates the effects: changing them there (e.g. a totem) throws a swallowed CME, the effect isn't removed and would explode again. Icons in `textures/mob_effect/`.

### Runic Table

A block (`setup/REBlocks`, `REBlockEntities`, `REMenus`; classes in `block/`, `menu/`, `client/`) that stores runes and applies/removes them from items through a GUI. Crafted like the enchanting table without the book (2 diamonds, 4 obsidian).
- `RunicTableBlockEntity` — unlimited storage (`Object2IntMap<Holder<Rune>>`, saved to NBT). Stored runes drop as rune items when the block is broken. Right-clicking the block with a rune stack inserts the whole stack. No hopper interaction.
- `RunicTableMenu` — a tool slot and the player inventory (no insert slot: runes are stored by clicking the storage list while holding them, or by shift clicking them in the inventory, which `quickMoveStack` puts straight into the storage). Tool slot is per player, the storage is shared and re-synced to every player viewing the table on change. Server side it validates and runs the actions requested by the screen (`APPLY`, `REMOVE`, `EXTRACT`, `EXTRACT_STACK`, `INSERT`, `INSERT_ONE`) via `ServerboundRunicTableActionMessage`; the storage is synced to the client with `ClientboundRunicTableStorageMessage`.
- `RunicTableScreen` — scrollable storage list (alphabetical, search box; with a tool in the slot only the runes applicable to it are listed, those already on it or that don't fit because of no free sockets / too many curses are listed grayed out) and the tool's rune list with a remove button. Unlearned curses are shown as "Unknown Curse", disabled runes as "Disabled Rune" (at the end of the lists). Both lists share the same tooltip (`getRuneTooltip`: name, description and infos, always shown without shift) followed by the list's own hints; the storage one also has the applicable items icons. Unavailable entries are greyed out and the tooltips explain why. Background (slots, list panels, scrollbar track) is `textures/gui/container/runic_table.png` (256×256, 240×222 used); moving parts are GUI sprites drawn with `blitSprite` from `textures/gui/sprites/container/runic_table/` (`scroller`, `scroller_disabled`, `row_highlighted`, `remove`, `remove_highlighted`, `remove_disabled`, `insert_highlight`; scaling set in the `.png.mcmeta` files); texts are drawn in code.
- Apply/remove rules live in `RuneHelper.canApplyRune` / `canRemoveRune` (returning `ApplyCheck` / `RemoveCheck` reasons), shared by the screen, the menu and the anvil: the table never overloads an item, curses can be removed only with `extractCurses` (even if the item becomes overloaded, since curses can grant sockets), disabled runes can always be removed, and go in the player's inventory instead of the storage.

### Data Generation

- `REItemTagProvider.java` — generates `rune_applicable_to/<rune>` item tags per rune. Chestplate and any-armor runes use the mod's `chest_armor` / `armor` tags (vanilla ones + elytra) instead of `ItemTags.CHEST_ARMOR_ENCHANTABLE` / `ARMOR_ENCHANTABLE`; runes damaging worn items use `RuneHelper.hurtEquipment`, which stops elytras at 1 durability instead of destroying them.
- `REEntityTypeTagProvider.java` — generates entity type tags used by runes.
- `RELanguageProvider.java` — generates language entries for rune names/descriptions.
- `REEnchantmentTagProvider.java` — generates enchantment tags used by the loot/conversion system.
- `RERuneTagProvider.java` — generates rune tags.
- `REGlobalLootModifierProvider.java` — generates global loot modifier JSON files.
- `RERecipeProvider.java` — generates recipes (encased rune, rune reforging, runic table).
- `REBlockTagProvider.java` / `REBlockLootProvider.java` — block tags (mineable, `extra_breakable_with_shears`) and the runic table loot table.

### Spectator

Runes don't work in spectator: `RuneHooks.forEquipmentForRunes` (all equipment hooks, `tickEffects`, `onLocationChanged`, sprint check, ...) and `RuneHelper.hasRuneOnArmor` skip spectators, `RuneHooks.tickEffects` returns before `removeEffects` (effects are kept as they are, e.g. Healthy's max health), Vibration Detection ignores sounds of spectators and Double Jump checks it on both sides. Runes' attribute modifiers stay applied, like vanilla enchantments'.

### Mixins

All declared in `runeenchanting.mixins.json`. Server-side:
- `PlayerMixin` — `@Mixin(Player.class)` wraps `getEnchantedDamage` in `Player.attack` to call `RuneFeature.onEnchantmentDamage`.
- `IItemExtensionMixin` — `@Mixin(IItemExtension.class)` hooks `getMaxDamage` → `RuneFeature.onGetMaxDamage`.
- `EnchantmentHelperMixin` — `@Mixin(EnchantmentHelper.class)` hooks virtually all `EnchantmentHelper` static methods (damage, protection, projectiles, durability, experience, fishing, etc.) to dispatch to `RuneFeature` static methods. Also cancels `enchantItem`/`enchantItemFromProvider` when `disableExperience` is active.
- `LivingEntityMixin` — hooks into `LivingEntity` for rune-driven living entity effects, including the protection runes' damage reduction in `getDamageAfterMagicAbsorb`.
- `MobMixin` — hooks `Mob` for mob-specific rune interactions.
- `AbstractArrowMixin` — hooks arrows for projectile rune effects (Gravity Defying) and calls `RuneHooks.onEnchantmentDamage` on arrow hits, so melee damage runes work with bows/crossbows.
- `BowItemMixin` — scales the bow draw time by the runes' charging time (Quick Charge, Curse of Slow Charge).
- `ServerPlayerMixin` — wraps the sprinting on ground `causeFoodExhaustion` (ordinal 3) in `checkMovementStatistics` for Sprinty's extra hunger (applied together with the extra stamina when Stamina is installed; with No Hunger, mod id `nohunger`, checked by `compat/NoHungerCompat`, it's still applied but hidden from the tooltip).
- `ProjectileWeaponItemMixin` — hooks crossbow/bow firing for projectile rune effects.
- `EnchantWithLevelsFunctionMixin` / `EnchantRandomlyFunctionMixin` — cancels loot-table enchant functions when `disableExperience` is active (replaced by rune loot modifiers).
- `FishingHookAccessor` — accessor mixin exposing private fields.

Client-side (in `mixin/client/`):
- `GuiGraphicsMixin` — suppresses the XP bar rendering when `disableExperience` is active.
- `AbstractClientPlayerMixin` — makes the bow FOV zoom follow the bow's charging time (the bow `pull` item property is re-registered in `ClientSetup.onClientSetup`).
- `ItemInHandRendererMixin` — makes the first person bow drawing animation (bow moving towards the camera) follow the bow's charging time.
- `LightTextureMixin` — client light texture hook (used by a rune effect).
- `LocalPlayerMixin` — triggers Double Jump (`DoubleJumpRune.tryDoubleJump`) when `input.jumping` starts being true in `aiStep`, right after the movement input update. Reads the movement input instead of key events so it works with controllers (Controlify) too.
- `LevelRendererAccessor` — accessor for level renderer internals.

Use MixinExtras injectors (`@ModifyExpressionValue`, `@WrapOperation`, `@WrapWithCondition`, `@ModifyReturnValue`, `@Local`, ...) wherever possible instead of plain Mixin ones (`@Redirect`, `@ModifyVariable`, `@Inject` with `cancellable`, `@Overwrite`), as they're compatible with other mods' mixins on the same target. `@Expression` is available (`runeenchanting.mixins.json` declares `mixinextras.minVersion`, required by expressions).

### Utilities

- `RuneHelper.java` — `hasRune`, `addRune`, `removeRune`, `clearRunes`, `addRandomRunes`, `createRandomRuneItem` helpers that read/write `REDataComponents.RUNES` and manage `ENCHANTMENT_GLINT_OVERRIDE` (set to `true` with runes, removed — not set to `false` — without, so vanilla enchantments keep their glint). Also `breakExtraBlock`, used by Veining/Tunneling to break blocks like normal player mining, and `canBreakExtraBlock`, which decides which blocks they can break (correct tool, or a block not requiring one that the tool mines faster than by hand, or with shears the `runeenchanting:extra_breakable_with_shears` block tag).
- `RECommands.java` — command registration (registered via `RuneFeature.onRegisterCommands`). In root package.
- `RuneHooksClient.java` — client-side event hooks (sprint, rendering, input) in root package.

### Network

`network/NetworkHandler.java` + `network/message/ClientboundDisableExperienceMessage.java` — syncs the `disableExperience` GameRule value to clients on login and on change. The server reads the GameRule in `ServerAboutToStartEvent` (from `getWorldData()`, levels aren't loaded yet); the client resets it to `true` on logout. `network/message/ServerboundDoubleJumpMessage.java` — client→server message for the DoubleJump rune. `ClientboundRunicTableStorageMessage` / `ServerboundRunicTableActionMessage` — Runic Table storage sync and actions.

### Loot System

Global loot modifiers in `data/loot/`:
- `RuneLootModifier` — converts enchanted items/books in loot into rune-socketed items. Supports weighted rune tag pools (the mod's location pools are 3 for the location's tags, 1 for any rune, i.e. 75% / 25%). It also stores its pool for the `LootContext` being generated (`CONTEXT_POOLS`, weak and identity based: every modifier of the same loot generation receives the same context), and `resolveContextPool` lets the modifiers that run after it use the same pool.
- `RuneCatchAllLootModifier` — fallback modifier ensuring loot tables always have a chance to drop runes. Uses the location pool if a `rune_loot` modifier ran before it.
- `ItemToRuneLootModifier` — replaces a given item in loot (e.g. experience bottles) with rune items, from the location pool if a `rune_loot` modifier ran before it, otherwise random. Modifiers run in the order of the `global_loot_modifiers.json` lists (InsaneLib fixes NeoForge losing that order), so data packs adding `rune_loot` modifiers must list `runeenchanting:experience_bottle_to_rune` and `runeenchanting:catch_all` again after theirs, which moves them last.
- `VoidCurseLootModifier` — handles `CurseOfTheVoid` item deletion on death.
- `SetRandomRuneLootFunction` — loot function that applies a random rune to an item (used in data-driven loot tables, e.g. spawner drops).

### Enchantment-to-Rune Mapping

`data/EnchantmentToRuneReloadListener` — a `SimplePreparableReloadListener` that reads JSON files mapping vanilla enchantment `ResourceLocation`s to rune `ResourceLocation`s. Currently unused: `ENCHANTMENT_TO_RUNE` / `getRuneForEnchantment` are never read, the loot modifiers pick random runes instead.

### Attributes

`setup/REAttributes.java` — registers the `runeenchanting:off_ground_mining_speed` attribute (syncable, range 0–1, default 0.2) used by mining-related runes.

### Current Development State

The system is largely wired in. Curses are fully implemented. Spawners drop runes when broken (via `integrated_packs/enchantment_changes` loot table + `SetRandomRuneLootFunction`).

Don't write code unless prompted or confirmed to do.
Other mod's source, is in C:\Users\delvi\source\repos\Insane96\

## Minecraft/NeoForge Sources

The decompiled Java sources for Minecraft/NeoForge (1.21.1, `net.neoforged.moddev` plugin) are already extracted to `C:\Users\delvi\.gradle\mc-sources\1.21.1-neoforge\` (normal package layout, e.g. `net/minecraft/world/entity/LivingEntity.java`) — read directly from there with Read/Grep/Glob instead of asking the user.

If missing or needing regeneration, the source jar is in the NeoForm cache at `~/.gradle/caches/neoformruntime/intermediate_results/mergeWithSources_*_output.jar` (pick the most recent by date) — extract it with `unzip` into the folder above, discarding the `.class` files.

## Website & Wiki

The website source (if any) is in `D:\Programming\Web Creations\Website\insane96.eu` (git repository, remote `Insane96/Website`). This mod's page is in `projects\mods\<modid>\`, with one folder per Minecraft version.  
The wiki source (if any) is in this repo's parent folder under `<mod_name>.wiki`.

## Changelog

Don't mention config option names in `changelog.md`: describe the change in gameplay terms only (e.g. "now get 2 sockets by default", not "`defaultSockets` config option").
