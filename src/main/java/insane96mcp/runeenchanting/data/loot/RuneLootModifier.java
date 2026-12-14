package insane96mcp.runeenchanting.data.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import insane96mcp.runeenchanting.RuneFeature;
import insane96mcp.runeenchanting.RuneHelper;
import insane96mcp.runeenchanting.runes.Rune;
import insane96mcp.runeenchanting.setup.REDataComponents;
import insane96mcp.runeenchanting.setup.RERunes;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import javax.annotation.Nullable;
import java.util.*;

public class RuneLootModifier extends LootModifier {

    public record WeightedTag(Optional<TagKey<Rune>> tag, int weight) {
        public static final Codec<WeightedTag> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                ResourceLocation.CODEC.optionalFieldOf("tag").forGetter(wt -> wt.tag().map(TagKey::location)),
                Codec.INT.fieldOf("weight").forGetter(WeightedTag::weight)
        ).apply(inst, (id, w) -> new WeightedTag(id.map(rl -> TagKey.create(RERunes.REGISTRY_KEY, rl)), w)));
    }

    public static final MapCodec<RuneLootModifier> CODEC = RecordCodecBuilder.mapCodec(inst ->
            codecStart(inst)
                    .and(WeightedTag.CODEC.listOf().optionalFieldOf("rune_tags", List.of()).forGetter(m -> m.runeTags))
                    .apply(inst, RuneLootModifier::new));

    private final List<WeightedTag> runeTags;

    /// Enchanted books that already generated a rune. When experience is enabled they're kept in the loot, so this prevents
    /// the next modifiers (e.g. catch all) from generating another rune. Identity based and weak, as ItemStack doesn't override equals
    static final Set<ItemStack> PROCESSED_BOOKS = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    /// The location pool of the loot being generated. Every global loot modifier of the same loot generation receives the
    /// same LootContext, so the modifiers that run after this one (experience bottles to runes, catch all) pick their runes
    /// from the same pool. Identity based and weak, as LootContext doesn't override equals
    private static final Map<LootContext, List<WeightedTag>> CONTEXT_POOLS = Collections.synchronizedMap(new WeakHashMap<>());

    public RuneLootModifier(LootItemCondition[] conditions, List<WeightedTag> runeTags) {
        super(conditions);
        this.runeTags = runeTags;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (!this.runeTags.isEmpty())
            CONTEXT_POOLS.put(context, this.runeTags);
        var runeRegistry = context.getLevel().registryAccess().registryOrThrow(RERunes.REGISTRY_KEY);
        List<? extends Holder<Rune>> allRunes = runeRegistry.holders().toList();

        List<ItemStack> toAdd = new ArrayList<>();
        List<ItemStack> toRemove = new ArrayList<>();

        for (ItemStack stack : generatedLoot) {
            if (stack.has(REDataComponents.RUNES.get()) || PROCESSED_BOOKS.contains(stack))
                continue;

            var enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null && !enchantments.isEmpty()) {
                if (RuneFeature.disableExperience)
                    stack.set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
                addRandomRunes(stack, enchantments.size(), this.runeTags, runeRegistry, allRunes, context.getRandom());
            }
            else if (stack.is(Items.ENCHANTED_BOOK)) {
                var stored = stack.get(DataComponents.STORED_ENCHANTMENTS);
                if (stored != null && !stored.isEmpty()) {
                    List<? extends Holder<Rune>> pool = resolvePool(this.runeTags, null, runeRegistry, allRunes, context.getRandom());
                    ItemStack runeItem = RuneHelper.createRandomRuneItem(context.getRandom(), pool);
                    if (!runeItem.isEmpty())
                        toAdd.add(runeItem);
                    if (RuneFeature.disableExperience)
                        toRemove.add(stack);
                    else
                        PROCESSED_BOOKS.add(stack);
                }
            }
        }

        generatedLoot.addAll(toAdd);
        toRemove.forEach(generatedLoot::remove);
        return generatedLoot;
    }

    /// Adds up to amount runes to the item, rolling the location's weights again for each rune, so an item can mix the
    /// location's runes with any rune. Tags with no rune left to add to the item are skipped, so it doesn't lose runes when
    /// the location has few runes applicable to it
    public static void addRandomRunes(ItemStack stack, int amount, List<WeightedTag> runeTags, Registry<Rune> runeRegistry, List<? extends Holder<Rune>> allRunes, RandomSource random) {
        for (int i = 0; i < amount; i++)
            RuneHelper.addRandomRunes(stack, 1, random, resolvePool(runeTags, stack, runeRegistry, allRunes, random));
    }

    /// Adds up to amount runes to the item from the location pool set by a rune_loot modifier of the same loot generation,
    /// or from every rune if no rune_loot modifier applied. Each rune rolls the location's weights on its own
    public static void addRandomRunes(LootContext context, ItemStack stack, int amount, Registry<Rune> runeRegistry, List<? extends Holder<Rune>> allRunes) {
        addRandomRunes(stack, amount, CONTEXT_POOLS.getOrDefault(context, List.of()), runeRegistry, allRunes, context.getRandom());
    }

    /// The pool to pick runes from for the loot being generated: the location pool set by a rune_loot modifier of the same
    /// loot generation, or every rune if no rune_loot modifier applied. Resolved again for each rune, so each one rolls
    /// the location's weights on its own
    public static List<? extends Holder<Rune>> resolveContextPool(LootContext context, @Nullable ItemStack stack, Registry<Rune> runeRegistry, List<? extends Holder<Rune>> allRunes) {
        List<WeightedTag> runeTags = CONTEXT_POOLS.get(context);
        if (runeTags == null) return allRunes;
        return resolvePool(runeTags, stack, runeRegistry, allRunes, context.getRandom());
    }

    /// Picks one of the weighted tags. With an item, tags with no rune applicable to it (and not already on it) are skipped;
    /// without (rune items), every tag with an enabled rune can be picked. Falls back to every rune
    private static List<? extends Holder<Rune>> resolvePool(List<WeightedTag> runeTags, @Nullable ItemStack stack, Registry<Rune> runeRegistry, List<? extends Holder<Rune>> allRunes, RandomSource random) {
        if (runeTags.isEmpty()) return allRunes;

        List<Holder<Rune>> present = stack == null ? List.of() : stack.getOrDefault(REDataComponents.RUNES, List.of());

        List<WeightedTag> eligible = runeTags.stream()
                .filter(wt -> {
                    if (wt.weight() <= 0) return false;
                    if (wt.tag().isEmpty()) return true;
                    return runeRegistry.getTag(wt.tag().get())
                            .stream()
                            .flatMap(HolderSet.ListBacked::stream)
                            .anyMatch(h -> {
                                if (!Rune.isEnabled(h)) return false;
                                if (stack == null) return true;
                                return !present.contains(h) && stack.is(TagKey.create(Registries.ITEM, h.value().getApplicableToItemTag()));
                            });
                })
                .toList();

        if (eligible.isEmpty()) return allRunes;

        int totalWeight = eligible.stream().mapToInt(WeightedTag::weight).sum();
        int roll = random.nextInt(totalWeight);
        int cumulative = 0;
        for (WeightedTag wt : eligible) {
            cumulative += wt.weight();
            if (roll < cumulative) {
                if (wt.tag().isEmpty()) return allRunes;
                return runeRegistry.getTag(wt.tag().get())
                        .stream()
                        .flatMap(HolderSet.ListBacked::stream)
                        .toList();
            }
        }
        return allRunes;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
