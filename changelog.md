# 1.6.14.0
* Lowered Sprinty sprint speed bonus (+20% -> +15%)
* Lowered Zippy movement speed bonus (+15% -> +10%)

# 1.6.13.0
* Invulnerability has been renamed to I-Framed
  * Items with Invulnerability now have I-Framed
* Wooden equipment can now have 2 curses (like leather)
* Copper equipment now has 5 sockets (was 4)

# 1.6.12.1
* Rune tooltips now also show the brush, flint and steel, carrot on a stick and warped fungus on a stick among the items they can be applied to
* Fixed Reach on the chestplate stopping working after switching away from a held item with Reach, until the chestplate lost durability
  * Reach on the held item and on the chestplate now stack

# 1.6.12.0
* Lowered Vibration Detection range (16 -> 12)
* Fire Guardian cooldown increased (45s -> 90s)
  * The cooldown is now shown as a Fire Guardian Cooldown effect, that can't be removed with milk. It's on the wearer instead of the item, so changing chestplate no longer resets it
* Explosive and Curse of Explosion now give the Primed effect, showing how long until the entity explodes. It can't be removed with milk
* Runes no longer work in spectator mode (e.g. Vibration Detection, Magnetic, Double Jump)

# 1.6.11.0
* Protection runes have been reworked: each rune now reduces damage by 1.7x (Feather Falling 4x) for each piece of equipment having it, with no cap (previously -30% each, -75% Feather Falling, up to -80% combined)
  * E.g. Melee Protection on 1/2/3/4 pieces: 59% / 35% / 20% / 12% of the damage taken
  * When more protection runes reduce the same damage (e.g. Environmental and Projectile Protection against fireballs), only the strongest one counts

# 1.6.10.0
* Fire Protection has been merged into Environmental Protection, which now also reduces fire damage by 30%
  * Items with Fire Protection now have Environmental Protection
* Mace runes (Breach, Density, Wind Burst) now show the mace among the items they can be applied to in their tooltip
* Runes that are more than once on the same item (e.g. an item that had both Fire Protection and Environmental Protection) now work only once: the other copies are shown greyed out, have no effect, don't take sockets and can always be removed in a Runic Table or with a grindstone

# 1.6.9.0
* Encased Runes now need 1 rune, 3 lapis blocks and a diamond (from 2 runes, 5 lapis blocks and 2 gold blocks), so a rune is rerolled 1:1
  * Also updated texture
* Protection has been replaced by Environmental Protection: -30% damage from drowning, suffocation, cramming, cactus and sweet berry bushes, freezing, lightning, falling blocks (anvils, stalactites, ...) and flying into walls with an elytra
  * Items with Protection now have Environmental Protection
  * Other mods' damage types can be added to the `protected_by/environmental_protection` damage type tag
* Thorns now always deals back 30% of the damage taken (before armor) to melee attackers, instead of a 35% chance to deal 1-2 damage. It can now only be applied to chestplates, elytras, horse armor and wolf armor
  * The damage types it reflects are in the new `reflected_by/thorns` damage type tag
* Magnetic can now only be applied to helmets, horse armor and wolf armor
* Enduring now gives a 60% chance to not consume durability (items last 2.5 times longer), instead of +150% +80 durability
  * Items with Enduring lose the bonus durability: those that have already used more durability than they have without it break the next time they're used
* Lapis-fueled chance to not consume durability lowered (66.7% -> 60%), items last 2.5 times longer like with Enduring
* Blood-fueled has been disabled: on items it's shown as a Disabled Rune, that can be removed, and rune items with it can be used to turn them into another rune
* Runes and curses on items they can no longer be applied to (e.g. Magnetic on boots) are now disabled on that item and shown greyed out: they have no effect, don't take sockets (curses don't grant one) and can always be removed in a Runic Table or with a grindstone
* The overloaded items tooltip now mentions the Runic Table too
* Items with runes found in loot now roll the place's runes (75%) or any rune (25%) for each rune, instead of once for the whole item, so they can mix the two
  * Items no longer get fewer runes when the place has fewer runes for them than their enchantments
* End Cities' runes now also include Hoppy, Momentum and Zippy

# 1.6.8.0
* Diamond and netherite equipment and diamond horse armor now have 3 sockets (from 4): stronger materials trade runes for stats
  * Items that already have 4 runes and no curses become overloaded (their runes stop working) until a rune is removed in the Runic Table
* Other mods' tools, weapons and armor now get 3 sockets by default (from 4)
* Shields, flint and steel, carrots and warped fungi on a stick now have 1 socket and 1 curse socket (they had none)
* Elytras now have 4 sockets and 1 curse socket, and can have the chestplate runes and the ones for any armor piece (curses included)
  * Absorbing and Curse of Corrosion can't destroy elytras: like when flying, they stop at 1 durability. Absorbing no longer triggers on broken elytras
* Added the `chest_armor` and `armor` item tags, used by the chestplate runes and the ones for any armor piece instead of the vanilla tags
* Runes found in some places are now picked 75% of the times from the place's runes, and from any rune the other 25%
  * Mineshafts: mining runes (before always)
  * Ancient Cities: Swift Sneak and leggings runes (before always)
  * Bastions: boots runes, instead of mostly Soul Speed
  * Piglin Bartering: boots runes (before any rune)
  * Ominous Trial Chambers vaults: Wind Burst, Breach and Density (before any rune)
  * Pillager Outposts: Multishot, Piercing and Quick Charge
  * End Cities: Double Jump, Feather Falling and Gravity Defying
  * Shipwrecks, Underwater Ruins and fishing: water and fishing runes (Respiration, Aqua Affinity, Depth Strider, Impaling, Channeling, Loyalty, Riptide, Lure, Juicy Bait)
  * Experience Bottles found in these places now turn into the place's runes too, instead of any rune
* Experience Bottles found in loot now always turn into runes (40% -> 100%)
* Removed the Igloo's Frost Walker rune loot, as Igloo chests have no enchanted books or items
* The `loot/bastion_other_specific` rune tag was renamed to `loot/bastion_other`, and `loot/igloo_chest` was removed. Added `loot/piglin_bartering`, `loot/pillager_outpost`, `loot/end_city_treasure`, `loot/shipwreck_supply`, `loot/shipwreck_treasure`, `loot/underwater_ruin_big`, `loot/underwater_ruin_small` and `loot/fishing`, and the `aquatic` rune tag they use for water places

# 1.6.7.0
* Added mace runes, like the vanilla enchantments
  * Density: smash attacks deal +1 damage per block fallen
  * Breach: the target's armor is 40% less effective
  * Wind Burst: smash attacks release a burst of wind that launches you upwards
* Maces now have 4 sockets and 1 curse socket (they had none, so runes couldn't be applied to them)
* Earthbend
  * The tool now mines the blocks that don't require a tool at 60% of its speed, instead of as fast as if it was the right one
  * Mining speed penalty lowered from 65% to 60%
* Double Jump now works with controllers (Controlify) and no longer triggers when pressing jump in a screen or while flying

# 1.6.6.0
* Max Health Fix is no longer required: the fix is now in InsaneLib
* Increased Earthbend mining speed penalty
* Sprinty
  * Increased stamina consumption
  * Now also consumes more hunger when Stamina is installed
  * The tooltip now shows the extra hunger and stamina consumption (hunger isn't shown when No Hunger is installed)
* Other mods can now treat players as climbing for Double Jump: like on ladders, they can't double jump and their jumps are reset (used by ISO's ledge climbing)

# 1.6.5.0
* Reworked Earthbend
  * The tool now mines all the blocks that don't require a tool as fast as if it was the right one (Efficiency included), instead of only getting 25% bonus mining speed
  * Mining speed is reduced by 50% on every block
  * Veining, Tunneling, Sunlit and Momentum now work on those blocks too
  * No longer applicable to shears, as it had no effect
* Lowered Magnetic strength and range
* Vibration detection no longer glows the wearer

# 1.6.4.2
* Fixed charged jump charging twice as fast

# 1.6.4.1
* Charged Jump
  * Now charges 2 levels of jump boost per tick (same speed)
  * Fixed charging from II instead of I
  * Sound pitch and volume lowered

# 1.6.4.0
* Entities are now considered wet for a while (5 seconds by default, see InsaneLib's config) after touching water, rain, or being hit by a Splash or Lingering Water Bottle
  * Impaling deals its bonus damage to wet creatures, not only to the ones touching water or rain
  * Curse of Corrosion keeps dealing damage until dry
  * Curse of Undead doesn't set wet entities on fire
* Now requires InsaneLib 2.5.6.0 or above

# 1.6.3.0
* Runes that affect mob drops (Luck, Telekinesis, Part Breaker and Curse of the Void), and vanilla Looting, now depend on the weapon that killed the mob instead of what the killer is holding when the mob dies (e.g. shooting an arrow and then swapping to an item with Luck no longer works)
  * Mobs that die without an attacker (e.g. fire, fall) use the weapon that hit them, if it happened in the last 5 seconds
  * Shatterburst's shards and Explosive's explosions use the weapon with the rune
  * Kills not caused by a weapon (e.g. snowballs, TNT, Thorns) are no longer affected by the item in hand
* Curse of the Void no longer destroys the items dropped by killed players

# 1.6.2.0
* Decreased Enduring Rune bonus durability (+200% -> +150%)
* Runes in the Runic Table now have the same tooltip in both lists, and their description is always shown without holding shift
* Unknown Curses now have a description that tells how to discover them
* Disabled runes are now shown as "Disabled Rune" in tooltips and in the Runic Table, instead of being hidden or looking like any other rune
  * Right click with a disabled rune in hand to turn it into a random one
  * Disabled curses can always be removed from items, even if curses can't
  * Disabled runes can no longer be stored in the Runic Table: when removed from an item they go in the inventory. The ones already stored can be taken out
  * Disabled runes are no longer in the creative tab and can no longer be added to items with `/rune add`
* Fixed the attribute bonuses of runes (e.g. Healthy's max health) staying until relogging if the rune was disabled, or the item became overloaded, with `/reload` while the item was equipped
* Telekinesis now picks up items like when walking over them, so they can go into other mods' containers (e.g. arrows in Supplementaries' Quiver, items in Insane's Survival Overhaul's Shulker Boxes with auto pickup)
  * Items that don't fit in the inventory are now dropped at the player's feet
* Fixed Telekinesis deleting the drops of mobs killed by the arrows of a player that died in the meantime
* Fixed Telekinesis and other runes possibly missing drops added or changed by other mods
* Fixed Charged Jump playing the sound only for the first charge
* Fixed Momentum not playing the sound when reaching the maximum level

# 1.6.1.0
* Max Health Fix is now required
* Taking off armor with Healthy no longer makes you regenerate the lost health when putting it back on: the health lost is given back when you equip armor with Healthy again (it's lost on death)
* Curses can now be removed in the Runic Table even if the item is left with more runes than sockets
* Double Jump now consumes 4 durability per double jump instead of 2% of the boots' durability
* Charged Jump now plays a sound each time the jump charges, higher pitched at each level
* Fixed the player not hearing the Momentum sound when reaching the maximum level
* Fixed Double Jump pushing you far forward when used while sprinting, now it only makes you jump higher and keeps your current speed
* Blast, Fire, Melee, Magic and Projectile Protection no longer have extra effects, they only reduce damage taken from their damage type
  * Blast Protection no longer reduces explosion knockback
  * Fire Protection no longer reduces burning time
  * Melee Protection no longer increases attack speed
  * Magic Protection no longer reduces the duration of negative effects
  * Projectile Protection no longer reduces how far mobs can see you

# 1.6.0.0-beta
* Rebalanced sockets, so that stronger materials no longer get fewer sockets
  * Tools, weapons, armor, bows, crossbows and tridents now have 4 sockets, no matter the material
  * Golden tools, weapons and armor have 5 sockets
  * Fishing rods, shears and brushes have 3 sockets
  * Horse and wolf armor follow the same rules as player armor
  * Other mods' equipment now gets 4 sockets by default instead of 2
  * Items that had more runes than their new sockets (e.g. wooden, stone, copper, leather and golden ones) become overloaded until some runes are removed
* Leather and golden equipment can now have 2 curses instead of 1 (and so, with both curses, 2 extra sockets)
  * Items that can have curses show them in the tooltip and in the Runic Table, next to the sockets (e.g. "Sockets: 4/6 (Curses: 2/2)")
* Curses are now discovered faster
  * Using a cursed item for half as long is enough to discover its curse
  * Most curses are also discovered as soon as they show their effect (e.g. Curse of Vanishing when the item vanishes on death, Curse of Ender when you get teleported, Curse of Hop when you jump, Curse of Exposure when a mob notices you from farther than it could without the curse)
  * Curses with no visible effect (Fragility, Inaccuracy, Short Arm, Slow Charge, Slow Swing and Unhurried) are discovered twice as fast by using the item
  * Curses on horse and wolf armor are discovered by the animal's owner
* Added EMI info to items
* The Runic Table now lists the runes already on the item grayed out instead of hiding them
* Fixed the first person bow drawing animation not following the charging time changed by Quick Charge and Curse of Slow Charge
* Fixed Veining and Tunneling not working with shears on anything but cobwebs
  * They now work on blocks the tool mines faster than by hand without needing the correct tool (e.g. leaves, wool and vines with shears)
  * Shears can also break the blocks in the `runeenchanting:extra_breakable_with_shears` block tag (grass, ferns, dead bushes, seagrass, hanging roots, nether sprouts, weeping and twisting vines)
* Fixed bows and crossbows with Multishot not being usable with arrows in a Supplementaries quiver
  * Arrows are counted from the selected slot and the following ones, until a slot with a different arrow type

# 1.5.5.1
* Fixed True Damage, Life Steal, Executioner and Electrocution applying to any damage dealt directly by the wielder (e.g. other mods' magic wands, Thorns) instead of only melee attacks
  * They now also apply only with the weapon held in the main hand
  * Sweep attacks still count as melee attacks
* Fixed Vindication releasing the stacked damage on any damage dealt directly by the wearer instead of the next melee attack

# 1.5.5.0
* Tools, weapons and armor without sockets set by data packs (e.g. other mods' equipment) now get 2 sockets by default
  * Applies to the items in the `runeenchanting:default_sockets` item tag (the vanilla `enchantable/*` tags, `c:tools` and `c:armors`), excluding the ones in `runeenchanting:no_default_sockets` (vanilla items that have no sockets: shield, elytra, mace, flint and steel, carrot/warped fungus on a stick)
  * Sockets set by data packs (`item_components`) always take priority
* The damage types reduced by protection runes are now data driven by damage type tags, so data packs can change them (e.g. turning Fire Protection into an elemental protection)
  * `runeenchanting:protected_by/<rune>` for Fire, Blast, Projectile, Magic, Melee Protection and Feather Falling
  * `runeenchanting:not_protected_by/protection` for Protection, which instead lists the damage types it doesn't reduce (poison and wither)
  * Melee Protection now only reduces player and mob attacks and stings, no longer any damage dealt directly by a living entity (e.g. Thorns)
* Curse of Static Charge now attracts lightning strikes while raining, no longer only during thunderstorms (where the odds are doubled), as they could be skipped by sleeping
  * 1 in 1000 each second while raining, 1 in 500 during thunderstorms
  * Only strikes when the sky light at the entity's position is at least 5 (configurable), so it doesn't strike under a roof
* Curse of Ender now also makes the entity look in a random direction when it teleports
* All the sounds played by the mod now have their own subtitles (e.g. "Player double jumps" instead of "Firework launches"), while still playing the vanilla sounds
  * Curse of Ender now plays the teleport sound only once, where the entity arrives (like vanilla chorus fruits), so the teleported player hears it too
* Fixed some runes not showing the bonus applied

# 1.5.4.2-beta
* The runic table now lists the runes applicable to the item even when it has no free sockets (or too many curses), grayed out, instead of hiding them
* Fixed Earthbend (and other runes raising mining speed on blocks the tool isn't effective on) also applying the Efficiency bonus, making the tool almost as fast as the right one
* Fixed the runic table's row highlight being opaque white and hiding the hovered rune's name (same for the highlight shown when inserting runes)

# 1.5.4.1-beta
* Fixed a crash (stack overflow) with Insane's Survival Overhaul's unvanishable items
  * Conditions registered with `RuneHelper.registerInactiveCondition` no longer affect the max durability runes, so they can safely check the item's durability

# 1.5.4.0-beta
* Other mods can now make the runes of an item inactive (`RuneHelper.registerInactiveCondition`), like overloaded items: runes stop working while curses still apply, and the tooltip shows why
  * Used by Insane's Survival Overhaul: broken (unvanishable) items' runes are inactive until the item is repaired

# 1.5.3.0-beta
* Added Momentum rune (tools, weapons, trident, leggings, horse armor and wolf armor)
  * Breaking blocks grants Momentum (mining), increasing mining speed by 5% per level, up to level 32
  * Walking with leggings, horse armor or wolf armor grants Momentum (moving), increasing movement speed by 4% per level, up to level 8
  * Fully charged attacks grant Momentum (attacking), increasing attack speed by 4% per level, up to level 8
  * Each action raises the effect level by one and refreshes its duration
* Horse armor and wolf armor can now have runes
  * Horse armor has the same sockets as the player armor of the same material, wolf armor has the sockets of iron armor
  * Horse armor: Protection runes, Feather Falling, Healthy, Thorns, Magnetic, Respiration, Invulnerability, Fire Guardian, Zippy, Step Up, Retreat, Hoppy, Depth Strider, Momentum, Frost Walker, Soul Speed and Curses of Undead, Corrosion, Ender, Static Charge, Unhurried, Unstable Motion, Hop, Steel Fall and Vanishing
  * Wolf armor: Magic Protection, Enduring, Healthy, Thorns, Magnetic, Respiration, Invulnerability, Zippy, Step Up, Retreat, Hoppy, Depth Strider, Momentum, Frost Walker, Soul Speed and Curses of Undead, Corrosion, Ender, Static Charge, Unhurried, Unstable Motion, Hop, Fragility, Vanishing and Binding
* Protection no longer reduces poison and wither damage
* Slightly enhanced runic table textures

# 1.5.2.0-beta
* Shatterburst reworked
  * Now only triggers when hitting an entity, no longer on blocks
  * Arrows now shatter into flint shards instead of arrows. Shards deal a fixed 3 damage (`Shard Damage` config option, replacing `Shard Damage Multiplier`) and break on whatever they hit
  * Shards now fly in a horizontal ring around the entity hit, instead of random directions, with a bit of inaccuracy (new `Shard Inaccuracy` config option)
  * Shards now fly at 50% of the original arrow's speed on impact, instead of a fixed speed
    * The `Shard Speed` config option is replaced by `Shard Speed Multiplier`, relative to the arrow's speed
* Fixed a crash when Shatterburst shards (or other arrows not shot from a weapon) killed a mob

# 1.5.1.0-beta
* Added Runic Table advancement
* Step up step height bonus is now configurable

# 1.5.0.0-beta
* Added the Runic Table, a block that stores runes and applies or removes them from items
  * Crafted with 2 diamonds and 4 obsidian (totally original recipe)
  * Stores an unlimited amount of runes, shared by every player using it. Stored runes are dropped when the table is broken
  * Store runes by clicking the rune list while holding them (left click: whole stack, right click: one), by shift clicking them in the inventory, or by right-clicking the table with them
  * Take runes out by right-clicking them in the list (shift + right click for a whole stack)
  * Put an item in the slot to see only the runes that can be applied to it, left click one to apply it. The item's runes are listed below, with a button to remove them, putting them back in the storage
  * The table never overloads items. Curses can be removed only if "Extract curses" is enabled and the item doesn't become overloaded
  * The rune list can be searched and tooltips explain why a rune can't be applied or removed
* Added Sprinty, a leggings rune: +20% sprint speed, but sprinting consumes 50% more hunger
  * With [Stamina](https://www.curseforge.com/minecraft/mc-mods/insane-stamina) installed, sprinting consumes 30% more stamina instead of more hunger
* Added Life Steal, a weapon, bow and crossbow rune: heals 5% of the damage dealt (after armor and resistances, capped to the target's remaining health)
* Added True Damage, a weapon, bow and crossbow rune: deals 15% extra damage (of the damage before armor, protection and resistance) that ignores armor, protection and resistance
* Added Executioner, a weapon, bow and crossbow rune: chance to execute enemies, higher the lower their health (after the hit) and the higher the damage dealt
  * 4% chance at 0% health every 10 damage dealt (before armor, protection and resistance), capped at 15%. Halved for ranged attacks
  * 0.4% against bosses, Wardens and Elder Guardians (`runeenchanting:executioner/resistant` entity type tag)
  * Executions terrify enemies within 6 blocks, giving them Weakness I and Slowness I for 3 seconds
  * Doesn't work on players
* Added Weak Spot, a weapon, bow and crossbow rune: increases damage dealt the higher the target's health, up to +70% (+100% with arrows) at full health (current health percentage before the hit, absorption excluded)
* Added Sniper, a bow and crossbow rune: removes arrow inaccuracy (Curse of Inaccuracy still applies)
* Added Puller, a fishing rod rune: hooked mobs and items are pulled 1.5x harder and pulling them consumes only 1 durability (instead of 5 for mobs and 3 for items)
* Added Shatterburst, a bow and crossbow rune: arrows shatter on impact into 5 arrows flying in random directions, with 50% base damage. The original arrow breaks
* Added Exchange, a pickaxe, axe, shovel and hoe rune: broken blocks are replaced with the block in the off-hand (taken from the inventory first, the off-hand stack is used last)
  * Works also on blocks broken by Veining and Tunneling
  * With piercing, arrows shatter only on the last entity pierced
* Thrown tridents are now consistently treated as ranged attacks for on-hit effects
  * Smite, Bane of Hissing and Water Coolant: `arrowEffects` config option renamed to `rangedEffects`, now applies to thrown tridents too. Water Coolant no longer freezes with thrown tridents by default, Smite and Bane of Hissing now apply their effect with thrown tridents if the option is enabled
  * Thrown tridents now charge Electrocution
  * Bonus damage is unchanged: thrown tridents still use the melee values
* Curse of Inefficiency and Curse of Slow Strike have been merged into Curse of Slow Swing, so curses can't be put for free on tools used only as weapons (or vice versa). Existing Curse of Inefficiency and Curse of Slow Strike runes become Curse of Slow Swing
  * Curse of Slow Swing: -50% mining and brushing speed, -20% attack speed. Can be applied to weapons, mining tools, shears and brushes
* Curse of Short Arm can now be applied to mining tools and shears too
* Curse of Explosion
  * Now also triggers when breaking blocks (except instantly broken ones). Attacking or breaking blocks again resets the delay
  * Can now be applied to mining tools and shears too
* Vibration Detection 
  * Now has only a chance to apply glowing
  * Fixed not applying glowing to players
* Explosive and Curse of Explosion
  * Entities about to explode now emit fuse particles at their feet, more frequently as the explosion approaches, and a primed TNT sound plays when they're marked
  * Fixed blowing up dying entities
  * Fixed Curse of Explosion never exploding if Explosive is disabled
  * Both explosion power changed to 0.6

# 1.4.5.0
* Atmospheric has been split into two runes. Existing Atmospheric runes become Sunlit
  * Sunlit: gain mining and brushing speed under the sun. Can be applied to mining tools, shears and brushes
  * Moonlit: gain attack speed under the moon light. Can be applied to weapons
  * Removed the reduced durability consumption in the rain
* Increased Thorns damage chance
* Increased Charged Jump max Jump Boost amplifier and reduced time to jump
* Dwarfing now applies max bonus mining speed in the Nether
* Fixed bows and crossbows with Multishot starting to draw/load with fewer arrows than required, then not shooting/loading anything. They now can't be used at all without enough arrows

# 1.4.4.0
* Brushes now have 2 sockets and can get durability runes, Reach and Telekinesis (sends the uncovered item directly to your inventory)
* Efficiency (+100%), Atmospheric (up to +150% under the sun) and Curse of Inefficiency (-50%) now affect brushing speed by changing the number of brushes required
* Sculk Catalysts (50%) and Sculk (0.1%) now have a chance to drop a random rune, curses included, when broken without Silk Touch
* Runes in item tooltips are now sorted by name, with curses first
* The off ground mining speed attribute has been moved to InsaneLib (`insanelib:off_ground_mining_speed`)
* Air Affinity now always removes the off ground mining speed penalty entirely, even when another mod changes it
* Fixed Curse of Inefficiency ignoring the `miningSpeedReduction` config option

# 1.4.3.0
* Decreased Blast, Fire, Magic, Melee and Projectile Protection damage reduction per piece (40% -> 30%)
* Fixed Melee Protection also reducing damage not caused by melee attacks, such as fall, lava, falling blocks and explosions from Creepers
* Protection runes and Feather Falling tooltips now state that their damage reduction is capped at 80% combined

# 1.4.2.0
* Enchanted books in Chiseled Bookshelves are now replaced with random runes when experience is disabled, e.g. the ones generated in structures
* Runes can now be placed in Chiseled Bookshelves

# 1.4.1.0
* Halved the bonus damage of damage runes on arrows
  * Sharpness: 100% -> 50%
  * Smite, Bane of Hissing, Bane of Noses, Impaling and Water Coolant: 200% -> 100%
  * Fire Surge and Rage: max 300% -> max 150%
* Fixed weapon runes working when hitting in melee with items without attack damage, such as bows and crossbows. Their bonus damage, on-hit effects (e.g. Bane of Hissing's Slowness, Flame, Explosive), melee knockback, Electrocution's charge and Part Breaker's drops now only work with arrows
* Fixed Bastions and Ancient Cities sharing the same rune loot tag, which made Bastions favor Swift Sneak as well as Soul Speed, and Ancient Cities favor Soul Speed as well as Swift Sneak. Bastions now use the new `runeenchanting:loot/bastion_other_specific` tag

# 1.4.0.1
* Runes for Shears now apply to anything in the `c:tools/shear` item tag, which also gets 2 sockets and is added to `minecraft:enchantable/durability` and `minecraft:enchantable/mining`

# 1.4.0.0
Requires InsaneLib 2.5.0.4
* Configs have been split by side. **Options moved to the new files must be set again**
  * `main.toml` and `runes.toml` are now server configs: values are decided by the server and synced to clients, and can be overridden per world in `saves/<world>/serverconfig/`
  * The new `common.toml` contains "Integrated data pack"
  * The new `client.toml` contains "Hide enchanting related items", "Always show extra infos" and "Glitch curse names"
* Bows and crossbows now share all their runes: Infinity, Gravity Defying, Knockback and Flame can be applied to crossbows, Piercing, Multishot, Quick Charge and Curse of Slow Charge to bows
  * Quick Charge and Curse of Slow Charge are now a percentage of the charge time (-60% and +40%) instead of flat seconds, and also change how fast bows are drawn
* Melee weapon runes can now be applied to bows and crossbows too, and work on the arrows shot
  * Sharpness, Smite, Bane of Hissing, Bane of Noses, Impaling, Water Coolant, Fire Surge and Rage deal more bonus damage with arrows, configurable separately
  * Smite's Weakness, Bane of Hissing's Slowness and Water Coolant's freeze aren't applied by arrows, unless enabled in the config
  * Electrocution charges the bow or crossbow that shot the arrow, as long as it's still in the shooter's inventory
  * Explosive, Curse of Explosion and Part Breaker work like in melee
* Removed Power, merged into Sharpness. Items with Power now have Sharpness
* Sharpness now also applies to thrown tridents
* Reworked Electrocution
  * Instead of charging the target on every hit and discharging after a delay, damage dealt now charges the weapon. Once 20 damage has been accumulated, the hit discharges
  * The accumulated damage slowly decreases over time (2 per second)
  * The discharge damage is now dealt separately and ignores invulnerability frames
  * The discharge now hits the target and the nearest 4 entities (up from 2), but no longer chains further
  * The discharge no longer hits the attacker, its teammates, its pets and armor stands
* Items with more runes than sockets (e.g. after sockets were decreased) now have their runes inactive until removed with a grindstone. Curses still apply
* Decreased Leather armor sockets
* Increased Enduring Rune bonus durability (+100% -> +200%)
* Decreased Explosive Rune delay (5s -> 3s)
* Decreased Sprint Pact Rune bonus speed (20% -> 15%)
* Curse of Blood Pact and Blood-fueled damage now bypasses armor and no longer consumes its durability
* Fixed the bonus damage from vanilla enchantments (e.g. Sharpness) and from runes such as Power and Hunter being ignored for players, mobs and thrown tridents
* Fixed runes on weapons and tools working while held in the offhand (e.g. Atmospheric giving attack speed). Like vanilla enchantments, they now only work in the main hand
* Fixed arrows being duplicated when shooting with vanilla Multishot, in creative mode or with infinite arrows, as the extra arrows could be picked up. Now only the arrows actually consumed can be picked up
* Fixed Magic Protection reducing the duration of beneficial effects too, instead of only negative ones
* Fixed Curse of Blood Pact almost never hurting when triggered by armor, and Blood-fueled/Blood Pact damage being ignored right after taking damage
* Fixed Magic Protection, Projectile Protection, Soulbound, Double Jump and Curse of the Void still working when disabled via config or the `disabled` rune tag
* Fixed Veining and Tunneling breaking blocks in protected areas (spawn protection, claims, Adventure mode). Additional blocks are now broken like normal player mining, so other mods can prevent it
* Fixed Explosive destroying blocks even when `mobGriefing` is false or `destroyBlocks` is disabled in the config. The explosion is now attributed to the attacker, so kills count as theirs and mods can prevent the griefing
* Fixed Soulbound items being lost if the death was canceled by another mod (e.g. a modded totem)
* Fixed Telekinesis sending the whole inventory of killed players into the killer's inventory, bypassing grave mods
* Fixed Double Jump not working when walking off a ledge if, since the last double jump, you landed without jumping
* Fixed Veining and Tunneling continuing to mine blocks after the tool broke
* Fixed the bonus speed from Retreat, Atmospheric and Curse of Unstable Motion staying forever if the rune stopped working without unequipping the item (e.g. rune disabled, removed with a command or item with more runes than sockets)
* Fixed Recovery causing an equipment change every second while healing, which made the speed from Retreat, Atmospheric and Unstable Motion flicker. The damage to recover is now stored on the entity instead of the chestplate
* Swapping an item for another one with the same rune (e.g. Retreat) no longer resets its bonus for a moment
* Fixed disabled runes being applicable with an anvil, and items with only disabled runes losing them when merged in an anvil
* Fixed disabled curses still granting a bonus socket and counting towards the max curses
* Fixed items losing their runes with a grindstone no longer stacking with identical items
* Fixed `/rune get_random_rune` losing the rune when the inventory is full. It's now dropped instead
* Fixed loot generation breaking when every eligible rune tag in a rune loot modifier has a weight of 0
* Fixed Atmospheric tooltip showing the wrong durability bonus under rain (0.25% instead of 300%)
* Curse names in tooltips now randomly glitch, with characters getting obfuscated every now and then (can be disabled in the config)
* Translation keys for sockets, overloaded runes, unknown curses, cursed info and learned curses are now prefixed with `runeenchanting.` to avoid conflicts with other mods
* Fixed players losing all their experience levels on every login when `disable_experience` is false. Only the fake levels given while experience is disabled are now removed
* Fixed enchanted books in loot generating two runes instead of one in some loot tables (e.g. mineshafts and ancient cities) when `disable_experience` is false
* Fixed mobs with enchanted equipment rolling for runes again every time they were loaded (e.g. chunk reloads), when `disable_experience` is false or no rune was applicable. The roll now happens only once per mob
* Fixed experience orbs saved in the spawn chunks being deleted when loading a world with `disable_experience` set to false
* Fixed the client using the `disable_experience` value of the previously joined server until the new one was received
* Fixed items with vanilla enchantments losing their glint when all their runes were removed

# 1.3.3.0
* Items with runes can no longer be used as the right item in an anvil, preventing their runes from being lost when merging
* Items with only curses now have the enchantment glint
* Lapis-fueled can now use lapis lazuli inside shulker boxes and bundles in the inventory (disabled by default)

# 1.3.2.3
* Sprint Pact speed is now configurable
* Increased crossbow sockets
* Projectile Protection rune now uses InsaneLib's attribute modifier

# 1.3.2.2
* Removed 'C' icon on cursed items
* Fixed Tunneling not accounting for the mining direction correctly

# 1.3.2.1
* Fixed runes removed with a Grindstone always popping out from the top of the block instead of the side it's actually attached to (floor, ceiling, or the wall it's facing)

# 1.3.2.0
* Encased Rune got an actual texture
* Fixed Curse of Blood Pact damage not bypassing armor and enchantments
* Fixed atmospheric's bonus mining speed desynced client-server during night time

# 1.3.1.0-beta
* Added advancements for obtaining your first rune, removing a rune with a grindstone and learning a curse
* Veining and Tunneling are now applicable to shears

# 1.3.0.0-beta
* Added Electrocution (weapons)
  * Attacks charge the target; after a delay it discharges, damaging the target and chaining to nearby charged entities
* Added Blood-fueled (all durability items)
  * Chance to not consume durability, at the cost of a chance to hurt yourself with enchantment-bypassing damage
* Added Soulbound (all durability items)
  * The item is kept in your inventory when you die, instead of dropping
* Learned curses are now shared between players on the same scoreboard team
* Vibration Detection's glow is now only visible to the entity wearing the rune, instead of everyone
* Lowered Golden Items sockets (8 -> 6)
* Changed enchased rune recipe (7 lapis block -> 5 lapis block + 2 golden blocks)
* Fixed EMI integration breaking EMI
* Fixed sockets not correctly reset when removing curses
* Fixed curse of blood pact dealing knockback on damage
* Sockets granted by curses are now calculated on the fly instead of being stored on the item
* Added `rune fix_sockets` sub command to fix items with an incorrect stored sockets value, optionally targeting one or more players

# 1.2.0.1-alpha
* Startup crash fix

# 1.2.0.0-alpha
* Added rune reforging
  * Craft an Encased Rune with 2 runes and 7 lapis lazuli blocks, then smelt it in a furnace for 10 minutes to get a random rune
* Added Lapis-fueled (all durability items)
  * Chance to not consume durability, at the cost of consuming lapis lazuli from the inventory
* Added Padding (weapons)
  * Reduces knockback dealt by weapons
* Added Smokescreen (helmet)
  * Reduces the range at which mobs can detect you
* Added Curse of Exposure (helmet)
  * Increases the range at which mobs can detect you
* Added Vibration Detection (helmet)
  * Makes nearby living entities glow through walls for a moment when they emit a sound, including yourself
* Added Telekinesis (tools, weapons, trident, bow, crossbow and shears)
  * Sends drops from mined blocks and killed mobs directly to your inventory
* Added Hunter (bows and crossbows)
  * Increases arrow damage the farther it travels, with a starting penalty at point-blank range
* Added Curse of Undead (armor)
  * Set on fire the wearer under the sun
* Added Curse of Inaccuracy (bows and crossbows)
  * Increases the spread of arrows shot from bows and crossbows
* Added Curse of Slipperiness (tools and weapons)
  * Chance for the item to slip off your hand and fall to the ground when it loses durability
* Luck can now be applied to bows and crossbows
  * And having a bow or crossbow equipped is no longer needed for luck to apply
* Maces now count as weapons for runes
* Curses' attribute modifiers are now hidden if the curse is unknown
* Added tooltip infos to all the missing runes, even if them added attribute modifiers
* Fixed Atmospheric rune info not working
* Fixed Curse of Ender teleporting even when the damage was fully blocked with a shield
* Fixed Tunneling's client-side block outline not matching the blocks actually mined on the server

# 1.1.1.0
* Reduced Healthy bonus health
* Curses can now be extracted from items by default

# 1.1.0.0
* Curses can now be learned by using the tool they are applied to
* Runes now work on thrown tridents

# 1.0.2.1
* Added "Damage reduction: " infos to all damage reduction runes
* Fixed healthy not stacking on multiple pieces
* Fixed jump meter not raising the GUI elements when rendering

# 1.0.2.0
* Extra infos 
  * Now always report best values and not current or stacked ones
    * E.g. Vindication no longer shows accumulated damage
* Veining and Tunneling Runes' mining speed penalty is now configurable
* Slightly increased Thorns chance to trigger
* Increased Atmospheric under rain durability consumption reduction
* Fixed Feather Falling applicable to any armor piece

# 1.0.1.3-beta
* Rune items now show which items they're compatible with in their tooltip, based on the `runeenchanting:display_on_rune` item tag

# 1.0.1.2-beta
BREAKING CHANGE:
* Fixed rune registry being plural
  * This changes the rune tags folder from `data/runeenchanting/tags/runeenchanting/runes` to `data/runeenchanting/tags/runeenchanting/rune`

# 1.0.1.1-beta
* Fixed juicy bait not applicable to fishing rods
* Removed the C icon on rune items

# 1.0.1.0-beta
* Rune items now show the first letter of the stored rune
* Curse of corrosion now damages the armor
* Runes can now be disabled by adding them to the `runeenchanting:runeenchanting/runes/disabled` tag

# 1.0.0.2-beta
* Added a `runeenchanting:weapons` item tag

# 1.0.0.1-beta
* Added `get_random_rune` sub command
* Fixed enchantment replacement removing the enchantment component breaking anvil repair
  * Added `fix_enchantments_component` sub command to restore the enchantments component on items in main hand broken by the above bug

# 1.0.0-beta
* First Release