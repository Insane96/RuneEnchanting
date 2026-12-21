# Prompt: Protection runes rework (multiplicative, no cap)

## Goal

Replace how protection runes (every subclass of `DamageReductionRune`) reduce damage.

Today each rune adds `damageReduction × 25` points to vanilla's protection value (`EnchantmentHelper.getDamageProtection`, through `EnchantmentHelperMixin` → `RuneHooks.modifyDamageProtection` → `Rune.modifyDamageProtection`). The points add up linearly, and vanilla limits them to 20 points (80%). With the default 30% per rune that gives 0 / 30 / 60 / 80%, and a 4th rune does nothing.

The new system divides the damage by a per-rune multiplier for each active rune of the same type, with no cap. It is done by the mod itself, not through vanilla's protection points.

## New rules

1. **Formula.** For a protection rune type with multiplier `m` and `n` active copies on the entity's equipment, damage is multiplied by `1 / m^n`. It never reaches 0, so there is no cap.
   - `n` counts the pieces of equipment worn in their natural slot that have that rune active. Use the same filtering as `RuneHooks.modifyDamageProtection` does today: `getEquipmentSlotForItem(stack) == slot` and `RuneHelper.getRunesByPriority`, which already skips disabled, inactive, not-applicable and duplicate runes.
2. **Overlaps: the highest reduction wins, the reductions don't stack.** When a damage source is in the tags of more than one protection rune, compute `1 / m^n` for each applicable rune type and use only the strongest one, the smallest factor. Today the only real overlap is the direct hit of `minecraft:fireball` / `minecraft:unattributed_fireball` (ghast and blaze fireballs, fire charges), which are in both `is_fire` (Environmental Protection) and `is_projectile` (Projectile Protection). Example: 2 Environmental and 1 Projectile against a fireball give `1 / 1.7²`, not `1 / 1.7³`.
3. **Multipliers (config, per rune, in `runes.toml`).** Replace the `damageReduction` config field with a multiplier per rune, for example `damageMultiplierPerRune`. Pick a clearer name if there is one, but avoid "reduction", because the value isn't a percentage anymore.
   - Melee, Projectile, Blast, Magic and Environmental Protection: **1.7**
   - Feather Falling: **4.0**. It will later become 3.0, when more copies of the same rune can go on the same piece; nothing to do for that now.
4. **Exclusions (same as vanilla).** Never reduce damage in `minecraft:bypasses_invulnerability` (already checked in `DamageReductionRune.shouldApply`) or `minecraft:bypasses_enchantments`. Vanilla skips the protection step for the latter in `LivingEntity.getDamageAfterMagicAbsorb`, and the new hook won't go through that check by itself.
5. **Vanilla protection enchantments** stay vanilla: they keep using `getDamageProtection` and its 20-point cap. The rune reduction is applied separately, multiplied on top.
6. **Tooltip.** The rune info line becomes exactly `Damage reduced by %sx per rune`, for example "Damage reduced by 1.7x per rune". It replaces `Damage reduction: %s%% (max 80%% combined)` in `DamageReductionRune.getInfo` / `getInfoComponent`. Format the multiplier without useless decimals: `1.7`, `4`.

## Expected values (for checking)

Damage taken as a percentage of the damage after armor:

| Active runes | 0 | 1 | 2 | 3 | 4 |
|---|---|---|---|---|---|
| ×1.7 | 100% | 58.8% | 34.6% | 20.4% | 12.0% |
| ×4 (Feather Falling) | 100% | 25% | 6.25% | 1.56% | 0.39% |

## Implementation notes

- **Where to hook.** Stop using `EnchantmentHelper.getDamageProtection` for runes: remove the rune part of `EnchantmentHelperMixin.getDamageProtection` / `RuneHooks.modifyDamageProtection`, and `Rune.modifyDamageProtection` if nothing else uses it (today only `DamageReductionRune` overrides it). Apply the reduction at the same point of the damage pipeline, after armor, where vanilla applies enchantment protection.
  - Option A: NeoForge's `DamageContainer` in `LivingIncomingDamageEvent` (`addModifier(DamageContainer.Reduction.ENCHANTMENTS, ...)`).
  - Option B: a MixinExtras `@ModifyReturnValue` on `LivingEntity.getDamageAfterMagicAbsorb`.
  - Check both in the 1.21.1 NeoForge sources (`C:\Users\delvi\.gradle\mc-sources\1.21.1-neoforge\`) and choose the one that runs after armor and that other mods see correctly. Explain the choice before writing code. Use MixinExtras, not plain Mixin injectors, as CLAUDE.md requires.
- **Horse and wolf armor** must keep working: they're worn in the body slot, which is their natural slot.
- **Check `c:is_magic`.** Read the NeoForge-generated `c:is_magic`, `c:is_poison` and `c:is_wither` tags, and confirm that Magic Protection (`is_magic` minus `is_poison` and `is_wither`) has no other overlap with Projectile Protection, for example `wither_skull`. If there are overlaps, list them: rule 2 covers them, but I want to know.
- **Interface.** Remove or replace `DamageReductionRune.damageReduction()` with something like `damageMultiplierPerRune()`, and update the six subclasses: `MeleeProtectionRune`, `ProjectileProtectionRune`, `BlastProtectionRune`, `MagicProtectionRune`, `EnvironmentalProtectionRune`, `FeatherFallingRune`.
- **Data generation.** The info strings come from `getInfo()` through `RELanguageProvider`: run `./gradlew runData` and check the generated `en_us.json`.
- **Docs.** Update the protection paragraph in `CLAUDE.md` (formula, no cap, highest-wins overlaps, separate from vanilla protection).
- **Changelog** (`changelog.md`), in gameplay terms only, without config option names. For example: "Protection runes now reduce damage by 1.7x for each rune of the same type (Feather Falling 4x), with no cap. When more of them apply to the same damage, only the strongest one counts."
- **Wiki.** If the wiki (`../RuneEnchanting.wiki`) lists protection percentages, update it too.

## Process

1. Read the code involved and the NeoForge sources, then propose the plan (hook chosen, files touched, config changes). Wait for confirmation before writing code.
2. Implement, run `./gradlew build` and `./gradlew runData`.
3. Check in game, or with a game test, a few cases from the table: 1/2/3/4 Melee Protection runes against a zombie hit; a ghast fireball with Environmental + Projectile on different pieces (only the strongest counts); Feather Falling.
