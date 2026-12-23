package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;
import insane96mcp.insanelib.event.HurtItemStackEvent;
import insane96mcp.insanelib.event.PlayerSprintEvent;
import insane96mcp.runeenchanting.RuneEnchanting;
import insane96mcp.runeenchanting.RuneFeature;
import insane96mcp.runeenchanting.data.provider.RERuneTagProvider;
import insane96mcp.runeenchanting.setup.RERunes;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.EnchantmentTarget;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public abstract class Rune {
    private final int priority;
    @Nullable
    private String descriptionId;
    @Nullable
    private TagKey<Item> applicableToItemTag;
    private final Map<Field, ModConfigSpec.ConfigValue<?>> configValues = new LinkedHashMap<>();

    private boolean enabled = true;

    public Rune() { this(0); }

    public Rune(int priority) {
        this.priority = priority;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public static boolean isCurse(Holder<Rune> rune) {
        return rune.is(RERuneTagProvider.CURSE);
    }

    public static boolean isEnabled(Holder<Rune> rune) {
        return rune.value().enabled && !rune.is(RERuneTagProvider.DISABLED) && (RuneFeature.enableCurses || !isCurse(rune));
    }

    public MutableComponent getNameComponent() {
        return Component.translatable(this.getNameTranslationKey());
    }

    public MutableComponent getDescriptionComponent() {
        return Component.translatable(this.getDescriptionTranslationKey());
    }

    ///Used for data gen
    public abstract String getName();
    ///Used for data gen
    public abstract String getDescription();

    protected String getOrCreateNameTranslationKey() {
        if (this.descriptionId == null) {
            this.descriptionId = Util.makeDescriptionId("rune", RERunes.REGISTRY.getKey(this));
        }

        return this.descriptionId;
    }

    public String getNameTranslationKey() {
        return this.getOrCreateNameTranslationKey();
    }

    public String getDescriptionTranslationKey() {
        return this.getOrCreateNameTranslationKey() + ".description";
    }

    public ResourceLocation getApplicableToItemTag() {
        ResourceLocation id = RERunes.REGISTRY.getKey(this);
        return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "rune_applicable_to/" + id.getPath());
    }

    public boolean canBeAppliedTo(ItemStack stack) {
        //Cached, as it's checked every time the item's active runes are read
        if (this.applicableToItemTag == null)
            this.applicableToItemTag = TagKey.create(Registries.ITEM, getApplicableToItemTag());
        return stack.is(this.applicableToItemTag);
    }

    public abstract void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender);

    public float onMiningSpeed(Player player, ItemStack stack, BlockState state, @Nullable BlockPos pos, float original, float speed) {
        return speed;
    }

    ///Modifies how fast a brush uncovers brushable blocks. A speed of 1 is vanilla, 2 requires half the brushes
    public float onBrushSpeed(Player player, ItemStack stack, float speed) {
        return speed;
    }

    ///Called before the item uncovered by brushing a block is spawned. If the item entity's stack is emptied it's not spawned
    public void onBrushDrop(Player player, ItemStack stack, ItemEntity drop) {}

    public void onBlockBreak(BlockEvent.BreakEvent event, ItemStack stack) {}

    public void onBlockDrops(BlockDropsEvent event, ItemStack stack) {}

    ///Called after a player has broken a block (both normally and through {@link insane96mcp.runeenchanting.RuneHelper#breakExtraBlock}), once the block has been removed. {@code state} is the state of the broken block
    public void onBlockDestroyed(ServerPlayer player, ItemStack stack, BlockPos pos, BlockState state) {}

    public List<BlockPos> getClientAffectedBlocks(Level level, Player player, BlockPos targetPos, BlockState targetState, Direction face, Vec3 clickLocation) {
        return List.of();
    }

    /**
     * Fires when an item with this rune leaves an equipment slot ({@code stack} is {@link LivingEquipmentChangeEvent#getFrom()},
     * a copy of the item). The item's attribute modifiers are still applied and the entity's health hasn't been capped to the
     * new max health yet.
     */
    public void onEquipmentChange(LivingEquipmentChangeEvent event, ItemStack stack) {}

    /**
     * Fires when an item with this rune is put in an equipment slot ({@code stack} is {@link LivingEquipmentChangeEvent#getTo()}).
     * The item's attribute modifiers are applied only after this event.
     */
    public void onEquip(LivingEquipmentChangeEvent event, ItemStack stack) {}

    public void onLivingIncomingDamage(LivingIncomingDamageEvent event, ItemStack stack, EnchantmentTarget target) {}

    public void onLivingDamagePre(LivingDamageEvent.Pre event, ItemStack stack, EnchantmentTarget target) {

    }

    /**
     * Called when an arrow shot from a weapon with this rune, or a thrown trident with this rune, is about to damage an entity.
     * For arrows {@code weapon} is the copy of the weapon carried by the arrow, not the actual weapon. For thrown tridents it's the trident itself (the stack given back when picked up)
     */
    public void onArrowDamagePre(LivingDamageEvent.Pre event, AbstractArrow arrow, ItemStack weapon) {}

    public void tickEffects(ServerLevel level, ItemStack stack, LivingEntity entity) {}

    /**
     * Fires when the entity moves to a different block and when the item is equipped, for items in their slot. Same as vanilla's
     * {@code location_changed} enchantment effects.
     */
    public void onLocationChanged(ServerLevel level, ItemStack stack, LivingEntity entity) {}

    /**
     * Fires every 5 ticks for every {@code LivingEntity} that doesn't have this rune active on its equipment (removed,
     * disabled, or on an item with more runes than sockets). Used to remove the effects applied by {@link #tickEffects}
     * (e.g. attribute modifiers).
     */
    public void removeEffects(LivingEntity entity) {}

    /**
     * Fires for every {@code LivingEntity} every tick, regardless of whether it carries this rune, unlike
     * {@link #tickEffects}, which only fires for entities that have this rune on their own equipment. Used for
     * effects staged on a target rather than the item holder (e.g. a delayed explosion or shock).
     */
    public void tickTarget(ServerLevel level, LivingEntity entity) {}

    public int modifyDurability(int original, ItemStack stack) {
        return original;
    }

    public void onEnchantmentLevel(GetEnchantmentLevelEvent event) {}

    public void onLivingFall(LivingFallEvent event, ItemStack stack) {}

    public void addAttributeModifiers(ItemAttributeModifierEvent event) {}

    /**
     * The id of an attribute modifier given by an item with a rune: {@code runeenchanting:<name>/<slot>}, like vanilla's enchantments.
     * Vanilla removes the modifiers of an unequipped item by id, so modifiers with the same id given by items in different slots
     * (e.g. Reach on a weapon and on the chestplate) would replace each other, and unequipping one item would remove the other's too.
     * {@code slot} must be the group of a single slot (e.g. {@link EquipmentSlotGroup#MAINHAND} or {@link EquipmentSlotGroup#bySlot}),
     * not one covering more slots (e.g. {@link EquipmentSlotGroup#ARMOR}), or items in different slots would share the id again.
     */
    public static ResourceLocation modifierId(String name, EquipmentSlotGroup slot) {
        return RuneEnchanting.id(name).withSuffix("/" + slot.getSerializedName());
    }

    public float modifyEnchantmentDamage(LivingEntity attacker, Entity attacked, float damage, float originalDamage, DamageSource damageSource, ItemStack stack) {
        return damage;
    }

    public void onPostAttack(ServerLevel level, @Nullable ItemStack stack, EnchantmentTarget target, Entity attacked, DamageSource damageSource) {}

    /**
     * Called for the weapon that killed the entity, which may not be what the killer is holding (see {@link insane96mcp.insanelib.util.KillCredit}).
     * {@code killer} must be used instead of the damage source's entity, as there's none if the entity died on its own (e.g. burning) shortly after
     * being hit with the weapon.
     */
    public void onKill(ServerLevel level, ItemStack stack, LivingEntity killed, LivingEntity killer, DamageSource damageSource) {}

    ///Called for the weapon that killed the entity, {@code killer} must be used instead of the damage source's entity, see {@link #onKill}
    public void onLivingDrops(LivingDropsEvent event, ItemStack stack, LivingEntity killer) {}

    public void onProjectileSpawned(ServerLevel level, ItemStack stack, AbstractArrow arrow, Consumer<Item> onBreak) {

    }

    public int modifyAmmoUse(ServerLevel level, ItemStack weapon, ItemStack ammo, int originalCount, int count) {
        return count;
    }

    /**
     * Ammo the shooter must have (in the projectile stack) to start drawing a bow or loading a crossbow.
     * Called on both sides, so it must be deterministic (no randomness, unlike {@link #modifyAmmoUse}).
     */
    public int modifyRequiredAmmo(ItemStack weapon, LivingEntity shooter, int originalCount, int count) {
        return count;
    }

    public int modifyProjectileCount(ServerLevel level, ItemStack tool, Entity entity, int originalCount, int count) {
        return count;
    }

    public float modifyProjectileSpread(ServerLevel level, ItemStack tool, Entity entity, float originalSpread, float spread) {
        return spread;
    }

    public float modifyProjectileInaccuracy(ServerLevel level, ItemStack tool, Entity entity, float originalInaccuracy, float inaccuracy) {
        return inaccuracy;
    }

    public int modifyDurabilityChange(ServerLevel level, ItemStack stack, int original, int damage) {
        return damage;
    }

    public int modifyBlockExperience(ServerLevel level, ItemStack stack, int original, int experience) {
        return experience;
    }

    public int modifyMobExperience(ServerLevel level, ItemStack stack, @Nullable Entity killer, Entity mob, int original, int experience) {
        return experience;
    }

    public boolean isImmuneToDamage(ServerLevel level, ItemStack stack, LivingEntity entity, DamageSource damageSource) {
        return false;
    }

    public float modifyDamage(ServerLevel level, ItemStack tool, Entity entity, DamageSource damageSource, float original, float damage) {
        return damage;
    }

    public float modifyFallBasedDamage(ServerLevel level, ItemStack tool, Entity entity, DamageSource damageSource, float original, float fallBasedDamage) {
        return fallBasedDamage;
    }

    public float modifyArmorEffectiveness(ServerLevel level, ItemStack tool, Entity entity, DamageSource damageSource, float original, float armorEffectiveness) {
        return armorEffectiveness;
    }

    public float modifyKnockback(ServerLevel level, ItemStack tool, Entity entity, DamageSource damageSource, float original, float knockback) {
        return knockback;
    }

    /**
     * Fired from {@code LivingKnockBackEvent}, after vanilla has already computed the final knockback strength
     * (including e.g. the sprint-attack bonus), unlike {@link #modifyKnockback}, whose value is set before that
     * bonus is added and so can't affect what the player actually feels for melee hits.
     */
    public float modifyMeleeKnockback(ServerLevel level, ItemStack tool, LivingEntity attacker, LivingEntity target, float knockback) {
        return knockback;
    }

    public int modifyPiercingCount(ServerLevel level, ItemStack firedFromWeapon, ItemStack pickupItemStack, int original, int count) {
        return count;
    }

    public void onHitBlock(ServerLevel level, ItemStack stack, @Nullable LivingEntity owner, Entity entity, @Nullable EquipmentSlot slot, Vec3 pos, BlockState state, Consumer<Item> onBreak) {}

    public float modifyFishingTimeReduction(ServerLevel level, ItemStack stack, Entity entity, float original, float reduction) {
        return reduction;
    }

    /**
     * Called both server and client side (players hooked are pulled on their client), so no level is passed
     */
    public float modifyFishingPullStrength(ItemStack stack, Entity owner, Entity pulled, float original, float strength) {
        return strength;
    }

    public int modifyFishingPullDurabilityCost(ItemStack stack, Entity owner, Entity pulled, int original, int cost) {
        return cost;
    }

    public void onItemFished(ItemFishedEvent event, ItemStack stack) {}

    public void onItemHurt(HurtItemStackEvent event, ItemStack stack) {}

    public int modifyTridentReturnToOwnerAcceleration(ServerLevel level, ItemStack stack, Entity entity, int original, int acceleration) {
        return acceleration;
    }

    public float modifyChargingTime(ItemStack stack, LivingEntity entity, float original, float chargingTime) {
        return chargingTime;
    }

    public float modifyTridentSpinAttackStrength(ItemStack stack, LivingEntity entity, float original, float strength) {
        return strength;
    }

    public int getPriority() {
        return this.priority;
    }

    ///Multiplier to the durability damage counted towards learning this curse. Higher for curses that have no moment in which they reveal themselves
    public int getCurseLearnMultiplier() {
        return 1;
    }

    public void loadConfig(ModConfigSpec.Builder builder) {
        for (Field field : getClass().getDeclaredFields()) {
            Config annotation = field.getAnnotation(Config.class);
            if (annotation == null) continue;
            if (!Modifier.isStatic(field.getModifiers())) {
                RuneEnchanting.LOGGER.warn("@Config field {} in {} must be static, skipping", field.getName(), getClass().getName());
                continue;
            }
            field.setAccessible(true);
            String name = annotation.name().isEmpty() ? toConfigName(field.getName()) : annotation.name();
            if (!annotation.description().isEmpty())
                builder.comment(annotation.description());
            try {
                configValues.put(field, buildConfigValue(builder, name, annotation, field.get(null), field.getType()));
            } catch (IllegalAccessException e) {
                RuneEnchanting.LOGGER.error("Failed to read @Config field {} in {}", field.getName(), getClass().getName(), e);
            }
        }
    }

    public void readConfig() {
        configValues.forEach((field, value) -> {
            try {
                field.set(null, value.get());
            } catch (IllegalAccessException e) {
                RuneEnchanting.LOGGER.error("Failed to write @Config field {} in {}", field.getName(), getClass().getName(), e);
            }
        });
    }

    private ModConfigSpec.ConfigValue<?> buildConfigValue(ModConfigSpec.Builder builder, String name, Config annotation, Object def, Class<?> type) {
        if (type == double.class || type == Double.class)
            return builder.defineInRange(name, (double) def, annotation.min(), annotation.max());
        if (type == int.class || type == Integer.class)
            return builder.defineInRange(name, (int) def, (int) annotation.min(), (int) annotation.max());
        if (type == boolean.class || type == Boolean.class)
            return builder.define(name, (boolean) def);
        if (type == String.class)
            return builder.define(name, (String) def);
        throw new IllegalArgumentException("Unsupported @Config type: " + type.getName() + " in " + getClass().getName());
    }

    private static String toConfigName(String fieldName) {
        String spaced = fieldName.replaceAll("([A-Z])", " $1");
        return Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1);
    }

    public float onOffGroundMiningSpeedPenalty(Player player, ItemStack stack, BlockState state, BlockPos pos, float original, float speedPenalty) {
        return speedPenalty;
    }

    public void onSprintCheck(PlayerSprintEvent event, ItemStack stack) {}

    @Nullable
    public String getInfo() { return null; }

    public String getInfoTranslationKey() { return getOrCreateNameTranslationKey() + ".info"; }

    public MutableComponent getInfoComponent() { return Component.translatable(getInfoTranslationKey()); }

    public MutableComponent getInfoComponent(ItemStack stack) { return getInfoComponent(); }

    public void addInfo(ItemStack stack, List<Component> tooltip) {
        if (getInfo() == null) return;
        tooltip.add(CommonComponents.space().append(getInfoComponent(stack)).withStyle(ChatFormatting.BLUE).withStyle(ChatFormatting.ITALIC));
    }

    public void addTooltip(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {
        if (RuneFeature.showExtraInfos(flag))
            addInfo(stack, tooltip);
    }
}
