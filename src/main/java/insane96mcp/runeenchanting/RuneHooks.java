package insane96mcp.runeenchanting;

import insane96mcp.insanelib.core.feature.Feature;
import insane96mcp.insanelib.core.feature.LoadFeature;
import insane96mcp.insanelib.event.HurtItemStackEvent;
import insane96mcp.insanelib.util.KillCredit;
import insane96mcp.runeenchanting.compat.SupplementariesCompat;
import insane96mcp.runeenchanting.runes.DamageReductionRune;
import insane96mcp.runeenchanting.runes.Rune;
import insane96mcp.runeenchanting.runes.VibrationDetectionRune;
import insane96mcp.runeenchanting.setup.REDataComponents;
import insane96mcp.runeenchanting.setup.RERunes;
import insane96mcp.runeenchanting.util.REUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.EnchantmentTarget;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@LoadFeature(module = RuneEnchanting.MAIN_MODULE, canBeDisabled = false)
public class RuneHooks extends Feature {
    @SubscribeEvent
    public void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof LivingEntity attacked)
            forEquipmentForRunes(attacked, (stack, rune) -> rune.onLivingIncomingDamage(event, stack, EnchantmentTarget.VICTIM));

        if (event.getSource().getEntity() instanceof LivingEntity attacker)
            forEquipmentForRunes(attacker, (stack, rune) -> rune.onLivingIncomingDamage(event, stack, EnchantmentTarget.ATTACKER));
    }

    @SubscribeEvent
    public void onLivingDamagePre(LivingDamageEvent.Pre event) {
        if (event.getEntity() instanceof LivingEntity attacked)
            forEquipmentForRunes(attacked, (stack, rune) -> rune.onLivingDamagePre(event, stack, EnchantmentTarget.VICTIM));

        if (event.getSource().getEntity() instanceof LivingEntity attacker)
            forEquipmentForRunes(attacker, (stack, rune) -> rune.onLivingDamagePre(event, stack, EnchantmentTarget.ATTACKER));

        if (REUtils.isProjectileHit(event.getSource()) && event.getSource().getDirectEntity() instanceof AbstractArrow arrow) {
            ItemStack weapon = arrow.getWeaponItem();
            if (weapon != null)
                forRunes(weapon, rune -> rune.onArrowDamagePre(event, arrow, weapon));
        }
    }

    @SubscribeEvent
    public void onStackAttributeModifiers(ItemAttributeModifierEvent event) {
        forRunes(event.getItemStack(), rune -> rune.addAttributeModifiers(event));
    }

    /**
     * Updates the attribute modifiers that runes give to every loaded entity, after runes may have become active or inactive without the items changing
     * (e.g. disabled, or on items overloaded by a data pack).
     * Vanilla updates them only when an item changes, and removes the ones that the old item gives at that moment: the ones of a rune that
     * became inactive while equipped aren't among them, so they would stay even after the item is taken off.
     */
    static void refreshRuneModifiers(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels())
            for (Entity entity : level.getAllEntities())
                if (entity instanceof LivingEntity living)
                    refreshRuneModifiers(living);
    }

    private static void refreshRuneModifiers(LivingEntity entity) {
        Map<EquipmentSlot, ItemAttributeModifiers> runeModifiers = new EnumMap<>(EquipmentSlot.class);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = entity.getItemBySlot(slot);
            List<Holder<Rune>> runes = stack.get(REDataComponents.RUNES);
            if (runes == null)
                continue;
            //Every rune on the item, inactive ones included
            ItemAttributeModifierEvent event = new ItemAttributeModifierEvent(stack, ItemAttributeModifiers.EMPTY);
            for (Holder<Rune> holder : runes)
                holder.value().addAttributeModifiers(event);
            runeModifiers.put(slot, event.build());
        }
        //All removed before adding back the active ones, as the same rune can be on more than one item
        runeModifiers.forEach((slot, modifiers) -> modifiers.forEach(slot, (attribute, modifier) -> {
            AttributeInstance instance = entity.getAttribute(attribute);
            if (instance != null)
                instance.removeModifier(modifier.id());
        }));
        runeModifiers.forEach((slot, modifiers) -> entity.getItemBySlot(slot).forEachModifier(slot, (attribute, modifier) -> {
            AttributeInstance instance = entity.getAttribute(attribute);
            if (instance != null && modifiers.modifiers().stream().anyMatch(entry -> entry.matches(attribute, modifier.id())))
                instance.addOrUpdateTransientModifier(modifier);
        }));
    }

    @SubscribeEvent
    public void onGetEnchantmentLevel(GetEnchantmentLevelEvent event) {
        forRunes(event.getStack(), rune -> rune.onEnchantmentLevel(event));
    }

    @SubscribeEvent
    public void onLivingFall(LivingFallEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel))
            return;
        forEquipmentForRunes(event.getEntity(), (stack, rune) -> rune.onLivingFall(event, stack));
    }

    @SubscribeEvent
    public void onLivingTick(EntityTickEvent.Pre event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)
                || !(event.getEntity() instanceof LivingEntity living))
            return;
        for (Holder<Rune> holder : runeHolders())
            if (Rune.isEnabled(holder))
                holder.value().tickTarget(level, living);
    }

    private static List<? extends Holder<Rune>> runeHolders;

    /// Lazily cached: the registry's holder set is fixed once mod loading finishes, so it's safe to compute once.
    static List<? extends Holder<Rune>> runeHolders() {
        if (runeHolders == null)
            runeHolders = RERunes.REGISTRY.holders().toList();
        return runeHolders;
    }

    @SubscribeEvent
    public void onEquipmentChange(LivingEquipmentChangeEvent event) {
        forRunes(event.getFrom(), rune -> rune.onEquipmentChange(event, event.getFrom()));
        forRunes(event.getTo(), rune -> rune.onEquip(event, event.getTo()));
        //Like vanilla, location changed effects are run when an item is equipped
        if (event.getEntity().level() instanceof ServerLevel level)
            forRunes(event.getTo(), event.getSlot(), rune -> rune.onLocationChanged(level, event.getTo(), event.getEntity()));
    }

    /**
     * Runs before every other {@code LivingDeathEvent} listener so Soulbound items are already pulled out of the
     * inventory by the time anything else (including other mods) reacts to the death or computes drops.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingDeathStashSoulbound(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel)) return;
        if (event.getEntity() instanceof Player player)
            SoulboundItems.stashOnDeath(player);
    }

    /**
     * If another listener canceled the death (e.g. a modded totem), the player keeps living, so the stashed Soulbound
     * items are given back right away instead of waiting for a respawn that won't happen.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void onLivingDeathCanceledRestoreSoulbound(LivingDeathEvent event) {
        if (!event.isCanceled() || !(event.getEntity().level() instanceof ServerLevel)) return;
        if (event.getEntity() instanceof Player player)
            SoulboundItems.restore(player);
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        KillCredit credit = KillCredit.of(event.getEntity(), event.getSource());
        if (credit == null) return;
        forRunes(credit.weapon(), rune -> rune.onKill(level, credit.weapon(), event.getEntity(), credit.killer(), event.getSource()));
    }

    //LOWEST so that other mods can add or change drops before runes (e.g. Telekinesis) take them
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel)) return;
        KillCredit credit = KillCredit.of(event.getEntity(), event.getSource());
        if (credit == null) return;
        forRunes(credit.weapon(), rune -> rune.onLivingDrops(event, credit.weapon(), credit.killer()));
    }

    //LOWEST so that protections and claims can cancel the event before runes (e.g. Veining) break more blocks
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel)
                || RuneHelper.isBreakingExtraBlock())
            return;
        ItemStack stack = event.getPlayer().getMainHandItem();
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack);
        if (runes == null) return;
        for (Holder<Rune> holder : runes) {
            holder.value().onBlockBreak(event, stack);
            if (event.isCanceled()) break;
        }
    }

    @SubscribeEvent
    public void onBlockDrops(BlockDropsEvent event) {
        forRunes(event.getTool(), rune -> rune.onBlockDrops(event, event.getTool()));
    }

    @SubscribeEvent
    public void onHurtItemStack(HurtItemStackEvent event) {
        forRunes(event.getStack(), rune -> rune.onItemHurt(event, event.getStack()));
    }

    @SubscribeEvent
    public void onItemFished(ItemFishedEvent event) {
        ItemStack stack = event.getEntity().getItemBySlot(EquipmentSlot.MAINHAND).getItem() instanceof FishingRodItem
                ? event.getEntity().getItemBySlot(EquipmentSlot.MAINHAND)
                : event.getEntity().getItemBySlot(EquipmentSlot.OFFHAND);
        forRunes(stack, rune -> rune.onItemFished(event, stack));
    }

    public static int onGetMaxDamage(int original, ItemStack stack) {
        //Inactive conditions are not checked as they may depend on the max durability (e.g. broken items)
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack, true, false, false);
        if (runes == null)
            return original;
        int result = original;
        for (Holder<Rune> holder : runes) {
            result = holder.value().modifyDurability(result, stack);
        }
        return result;
    }

    public static float onEnchantmentDamage(float enchantmentDamage, LivingEntity attacker, Entity attacked, float originalDamage, DamageSource damageSource, ItemStack stack) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack);
        if (runes == null || REUtils.isMeleeHitWithNonWeapon(stack, damageSource))
            return enchantmentDamage;
        float damage = enchantmentDamage;
        for (Holder<Rune> holder : runes) {
            damage = holder.value().modifyEnchantmentDamage(attacker, attacked, damage, originalDamage, damageSource, stack);
        }
        return damage;
    }

    public static float onMiningSpeed(float original, Player player, ItemStack stack, BlockState state, @Nullable BlockPos pos) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack);
        if (runes == null)
            return original;
        float speed = original;
        for (Holder<Rune> holder : runes) {
            speed = holder.value().onMiningSpeed(player, stack, state, pos, original, speed);
        }
        return speed;
    }

    public static int getRequiredBrushes(int original, Player player) {
        ItemStack stack = player.getUseItem();
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack);
        if (runes == null)
            return original;
        float speed = 1f;
        for (Holder<Rune> holder : runes) {
            speed = holder.value().onBrushSpeed(player, stack, speed);
        }
        if (speed <= 0f)
            return Integer.MAX_VALUE;
        return Math.max(1, (int) Math.ceil(original / speed));
    }

    public static void onBrushDrop(Player player, ItemEntity drop) {
        ItemStack stack = player.getUseItem();
        forRunes(stack, rune -> rune.onBrushDrop(player, stack, drop));
    }

    public static float onOffGroundMiningSpeedPenalty(float originalSpeedPenalty, Player player, ItemStack stack, BlockState state, BlockPos pos) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack);
        if (runes == null)
            return originalSpeedPenalty;
        float speedPenalty = originalSpeedPenalty;
        for (Holder<Rune> holder : runes) {
            speedPenalty = holder.value().onOffGroundMiningSpeedPenalty(player, stack, state, pos, originalSpeedPenalty, speedPenalty);
        }
        return speedPenalty;
    }

    public static void onProjectileSpawned(ServerLevel level, ItemStack stack, AbstractArrow arrow, Consumer<Item> onBreak) {
        forRunes(stack, rune -> rune.onProjectileSpawned(level, stack, arrow, onBreak));
    }

    public static void onPostAttack(ServerLevel level, @Nullable ItemStack stack, EnchantmentTarget target, Entity attacked, DamageSource damageSource) {
        if (stack == null
                || (target == EnchantmentTarget.ATTACKER && REUtils.isMeleeHitWithNonWeapon(stack, damageSource)))
            return;
        forRunes(stack, rune -> rune.onPostAttack(level, stack, target, attacked, damageSource));
    }

    public static int modifyAmmoUse(ServerLevel level, ItemStack weapon, ItemStack ammo, int originalCount) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(weapon);
        if (runes == null)
            return originalCount;
        int count = originalCount;
        for (Holder<Rune> holder : runes) {
            count = holder.value().modifyAmmoUse(level, weapon, ammo, originalCount, count);
        }
        return count;
    }

    public static int getRequiredAmmo(ItemStack weapon, LivingEntity shooter) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(weapon);
        if (runes == null)
            return 1;
        int count = 1;
        for (Holder<Rune> holder : runes) {
            count = holder.value().modifyRequiredAmmo(weapon, shooter, 1, count);
        }
        return count;
    }

    /**
     * Used when starting to draw a bow or load a crossbow: returns {@link ItemStack#EMPTY} if the projectile stack
     * doesn't have enough ammo for the weapon's runes (e.g. Multishot), so the weapon can't be used at all instead
     * of playing the whole animation and then failing to shoot/load.
     */
    public static ItemStack checkRequiredAmmo(Player player, ItemStack weapon, ItemStack projectile) {
        if (projectile.isEmpty() || player.hasInfiniteMaterials())
            return projectile;
        return getAvailableAmmo(player, projectile) < getRequiredAmmo(weapon, player) ? ItemStack.EMPTY : projectile;
    }

    /**
     * Ammo the shooter actually has in the given projectile stack. Usually the stack's count, but other mods can give
     * the weapon a copy of the real ammo (e.g. Supplementaries' quiver, which gives a 1 item copy).
     */
    public static int getAvailableAmmo(LivingEntity shooter, ItemStack projectile) {
        if (shooter instanceof Player player)
            return SupplementariesCompat.getAvailableAmmo(player, projectile);
        return projectile.getCount();
    }

    public static int modifyProjectileCount(ServerLevel level, ItemStack tool, Entity entity, int originalCount) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(tool);
        if (runes == null)
            return originalCount;
        int count = originalCount;
        for (Holder<Rune> holder : runes) {
            count = holder.value().modifyProjectileCount(level, tool, entity, originalCount, count);
        }
        return count;
    }

    public static float modifyProjectileSpread(ServerLevel level, ItemStack tool, Entity entity, float originalSpread) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(tool);
        if (runes == null)
            return originalSpread;
        float spread = originalSpread;
        for (Holder<Rune> holder : runes) {
            spread = holder.value().modifyProjectileSpread(level, tool, entity, originalSpread, spread);
        }
        return spread;
    }

    public static float modifyProjectileInaccuracy(ServerLevel level, ItemStack tool, Entity entity, float originalInaccuracy) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(tool);
        if (runes == null)
            return originalInaccuracy;
        float inaccuracy = originalInaccuracy;
        for (Holder<Rune> holder : runes) {
            inaccuracy = holder.value().modifyProjectileInaccuracy(level, tool, entity, originalInaccuracy, inaccuracy);
        }
        return inaccuracy;
    }

    public static int modifyDurabilityChange(ServerLevel level, ItemStack stack, int original) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack);
        if (runes == null)
            return original;
        int damage = original;
        for (Holder<Rune> holder : runes) {
            damage = holder.value().modifyDurabilityChange(level, stack, original, damage);
        }
        return damage;
    }

    public static int modifyBlockExperience(ServerLevel level, ItemStack stack, int original) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack);
        if (runes == null)
            return original;
        int experience = original;
        for (Holder<Rune> holder : runes) {
            experience = holder.value().modifyBlockExperience(level, stack, original, experience);
        }
        return experience;
    }

    public static int modifyMobExperience(int original, ServerLevel level, @Nullable Entity killer, Entity mob) {
        if (!(killer instanceof LivingEntity livingKiller))
            return original;
        int experience = original;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = livingKiller.getItemBySlot(slot);
            EquipmentSlot naturalSlot = RuneEnchanting.getEquipmentSlotForItem(stack);
            if (naturalSlot != slot) continue;
            List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack);
            if (runes == null) continue;
            for (Holder<Rune> holder : runes) {
                experience = holder.value().modifyMobExperience(level, stack, killer, mob, original, experience);
            }
        }
        return experience;
    }

    public static boolean isImmuneToDamage(ServerLevel level, LivingEntity entity, DamageSource damageSource) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = entity.getItemBySlot(slot);
            EquipmentSlot naturalSlot = RuneEnchanting.getEquipmentSlotForItem(stack);
            if (naturalSlot != slot) continue;
            List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack);
            if (runes == null) continue;
            for (Holder<Rune> holder : runes) {
                if (holder.value().isImmuneToDamage(level, stack, entity, damageSource))
                    return true;
            }
        }
        return false;
    }

    /**
     * Returns the multiplier protection runes ({@link DamageReductionRune}) apply to the damage, after armor, resistance and vanilla protection.<br>
     * Each rune type gives <code>1 / divisor^n</code>, n being the pieces of equipment (in their natural slot) having it active. When more rune types reduce the damage source, only the strongest (lowest multiplier) is used.<br>
     * Damage in <code>minecraft:bypasses_enchantments</code> never reaches this (skipped by vanilla), <code>minecraft:bypasses_invulnerability</code> is skipped by {@link DamageReductionRune#shouldApply}
     */
    public static float getProtectionRuneMultiplier(LivingEntity entity, DamageSource damageSource) {
        Object2IntMap<DamageReductionRune> counts = new Object2IntOpenHashMap<>();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = entity.getItemBySlot(slot);
            EquipmentSlot naturalSlot = RuneEnchanting.getEquipmentSlotForItem(stack);
            if (naturalSlot != slot) continue;
            List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack);
            if (runes == null) continue;
            for (Holder<Rune> holder : runes) {
                if (holder.value() instanceof DamageReductionRune rune && rune.shouldApply(damageSource))
                    counts.mergeInt(rune, 1, Integer::sum);
            }
        }
        float multiplier = 1f;
        for (Object2IntMap.Entry<DamageReductionRune> entry : counts.object2IntEntrySet()) {
            float divisor = entry.getKey().damageDivisor();
            if (divisor <= 1f)
                continue;
            multiplier = Math.min(multiplier, (float) (1d / Math.pow(divisor, entry.getIntValue())));
        }
        return multiplier;
    }

    public static float modifyDamage(ServerLevel level, ItemStack tool, Entity entity, DamageSource damageSource, float originalDamage) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(tool);
        if (runes == null)
            return originalDamage;
        float damage = originalDamage;
        for (Holder<Rune> holder : runes) {
            damage = holder.value().modifyDamage(level, tool, entity, damageSource, originalDamage, damage);
        }
        return damage;
    }

    public static float modifyFallBasedDamage(ServerLevel level, ItemStack tool, Entity entity, DamageSource damageSource, float originalDamage) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(tool);
        if (runes == null)
            return originalDamage;
        float fallBasedDamage = originalDamage;
        for (Holder<Rune> holder : runes) {
            fallBasedDamage = holder.value().modifyFallBasedDamage(level, tool, entity, damageSource, originalDamage, fallBasedDamage);
        }
        return fallBasedDamage;
    }

    public static float modifyArmorEffectiveness(ServerLevel level, ItemStack tool, Entity entity, DamageSource damageSource, float originalArmorEffectiveness) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(tool);
        if (runes == null)
            return originalArmorEffectiveness;
        float armorEffectiveness = originalArmorEffectiveness;
        for (Holder<Rune> holder : runes) {
            armorEffectiveness = holder.value().modifyArmorEffectiveness(level, tool, entity, damageSource, originalArmorEffectiveness, armorEffectiveness);
        }
        return armorEffectiveness;
    }

    public static float modifyKnockback(ServerLevel level, ItemStack tool, Entity entity, DamageSource damageSource, float original) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(tool);
        if (runes == null)
            return original;
        float knockback = original;
        for (Holder<Rune> holder : runes) {
            knockback = holder.value().modifyKnockback(level, tool, entity, damageSource, original, knockback);
        }
        return knockback;
    }

    public static void tickEffects(ServerLevel level, LivingEntity entity) {
        //Runes don't tick in spectator, but their effects are kept as they are instead of being removed (e.g. Healthy's max health, that would lose health)
        if (entity.isSpectator())
            return;
        boolean removeInactiveEffects = (entity.tickCount + entity.getId()) % 5 == 0;
        Set<Rune> activeRunes = removeInactiveEffects ? new HashSet<>() : null;
        forEquipmentForRunes(entity, (stack, rune) -> {
            rune.tickEffects(level, stack, entity);
            if (activeRunes != null)
                activeRunes.add(rune);
        });
        if (!removeInactiveEffects)
            return;
        for (Holder<Rune> holder : runeHolders())
            if (!activeRunes.contains(holder.value()))
                holder.value().removeEffects(entity);
    }

    public static void onLocationChanged(ServerLevel level, LivingEntity entity) {
        forEquipmentForRunes(entity, (stack, rune) -> rune.onLocationChanged(level, stack, entity));
    }

    public static void onEntitySound(Entity source) {
        if (!(source.level() instanceof ServerLevel level))
            return;
        VibrationDetectionRune.onEntitySound(level, source);
    }

    public static int modifyPiercingCount(ServerLevel level, ItemStack firedFromWeapon, ItemStack pickupItemStack, int original) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(firedFromWeapon);
        if (runes == null)
            return original;
        int count = original;
        for (Holder<Rune> holder : runes) {
            count = holder.value().modifyPiercingCount(level, firedFromWeapon, pickupItemStack, original, count);
        }
        return count;
    }

    public static void onBlockDestroyed(ServerPlayer player, BlockPos pos, BlockState state) {
        ItemStack stack = player.getMainHandItem();
        forRunes(stack, rune -> rune.onBlockDestroyed(player, stack, pos, state));
    }

    public static void onHitBlock(ServerLevel level, ItemStack stack, @Nullable LivingEntity owner, Entity entity, @Nullable EquipmentSlot slot, Vec3 pos, BlockState state, Consumer<Item> onBreak) {
        forRunes(stack, rune -> rune.onHitBlock(level, stack, owner, entity, slot, pos, state, onBreak));
    }

    public static float modifyFishingTimeReduction(ServerLevel level, ItemStack stack, Entity entity, float original) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack);
        if (runes == null)
            return original;
        float reduction = original;
        for (Holder<Rune> holder : runes) {
            reduction = holder.value().modifyFishingTimeReduction(level, stack, entity, original, reduction);
        }
        return reduction;
    }

    public static float modifyFishingPullStrength(ItemStack stack, Entity owner, Entity pulled, float original) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack);
        if (runes == null)
            return original;
        float strength = original;
        for (Holder<Rune> holder : runes) {
            strength = holder.value().modifyFishingPullStrength(stack, owner, pulled, original, strength);
        }
        return strength;
    }

    public static int modifyFishingPullDurabilityCost(ItemStack stack, Entity owner, Entity pulled, int original) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack);
        if (runes == null)
            return original;
        int cost = original;
        for (Holder<Rune> holder : runes) {
            cost = holder.value().modifyFishingPullDurabilityCost(stack, owner, pulled, original, cost);
        }
        return cost;
    }

    public static int modifyTridentReturnToOwnerAcceleration(ServerLevel level, ItemStack stack, Entity entity, int original) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack);
        if (runes == null)
            return original;
        int acceleration = original;
        for (Holder<Rune> holder : runes) {
            acceleration = holder.value().modifyTridentReturnToOwnerAcceleration(level, stack, entity, original, acceleration);
        }
        return acceleration;
    }

    public static float modifyChargingTime(ItemStack stack, LivingEntity entity, float original) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack);
        if (runes == null)
            return original;
        float chargingTime = original;
        for (Holder<Rune> holder : runes) {
            chargingTime = holder.value().modifyChargingTime(stack, entity, original, chargingTime);
        }
        return chargingTime;
    }

    /**
     * Bows have no charging time hook, so the runes' charging time is applied as a multiplier of the vanilla time to fully draw the bow (1 second)
     */
    public static float getBowChargingTimeMultiplier(ItemStack stack, LivingEntity entity) {
        return Math.max(0.05f, modifyChargingTime(stack, entity, 1f));
    }

    public static float modifyTridentSpinAttackStrength(ItemStack stack, LivingEntity entity, float original) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack);
        if (runes == null)
            return original;
        float strength = original;
        for (Holder<Rune> holder : runes) {
            strength = holder.value().modifyTridentSpinAttackStrength(stack, entity, original, strength);
        }
        return strength;
    }

    static void forRunes(ItemStack stack, Consumer<Rune> action) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack);
        if (runes == null)
            return;
        for (Holder<Rune> holder : runes) {
            action.accept(holder.value());
        }
    }

    static void forRunes(ItemStack stack, EquipmentSlot currentSlot, Consumer<Rune> action) {
        List<Holder<Rune>> runes = RuneHelper.getRunesByPriority(stack);
        if (runes == null)
            return;
        EquipmentSlot naturalSlot = RuneEnchanting.getEquipmentSlotForItem(stack);
        if (naturalSlot != currentSlot)
            return;
        for (Holder<Rune> holder : runes) {
            action.accept(holder.value());
        }
    }

    static void forEquipmentForRunes(LivingEntity entity, BiConsumer<ItemStack, Rune> action) {
        //Runes don't work in spectator
        if (entity.isSpectator())
            return;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = entity.getItemBySlot(slot);
            forRunes(stack, slot, rune -> action.accept(stack, rune));
        }
    }
}
