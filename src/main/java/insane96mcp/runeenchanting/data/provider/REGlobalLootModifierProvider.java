package insane96mcp.runeenchanting.data.provider;

import insane96mcp.runeenchanting.RuneEnchanting;
import insane96mcp.runeenchanting.data.loot.ItemToRuneLootModifier;
import insane96mcp.runeenchanting.data.loot.RuneCatchAllLootModifier;
import insane96mcp.runeenchanting.data.loot.RuneLootModifier;
import insane96mcp.runeenchanting.data.loot.VoidCurseLootModifier;
import insane96mcp.runeenchanting.runes.Rune;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class REGlobalLootModifierProvider extends GlobalLootModifierProvider {
    public REGlobalLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, RuneEnchanting.MOD_ID);
    }

    @Override
    protected void start() {
        // Every location pool is picked 75% of the times (weight 3), any rune the other 25% (weight 1)
        addRuneLootModifier("abandoned_mineshaft", RERuneTagProvider.LOOT_ABANDONED_MINESHAFT);
        addRuneLootModifier("ancient_city", List.of(
                new RuneLootModifier.WeightedTag(Optional.of(RERuneTagProvider.LOOT_ANCIENT_CITY_SPECIFIC), 2),
                new RuneLootModifier.WeightedTag(Optional.of(RERuneTagProvider.LOOT_ANCIENT_CITY), 1),
                new RuneLootModifier.WeightedTag(Optional.empty(), 1)
        ));
        addRuneLootModifier("bastion_other", RERuneTagProvider.LOOT_BASTION_OTHER);
        addRuneLootModifier("end_city_treasure", RERuneTagProvider.LOOT_END_CITY_TREASURE);
        addRuneLootModifier("pillager_outpost", RERuneTagProvider.LOOT_PILLAGER_OUTPOST);
        addRuneLootModifier("shipwreck_supply", RERuneTagProvider.LOOT_SHIPWRECK_SUPPLY);
        addRuneLootModifier("shipwreck_treasure", RERuneTagProvider.LOOT_SHIPWRECK_TREASURE);
        // Global loot modifiers only see the rolled table's ID, not the nested ones: reward_ominous_rare would never match
        addRuneLootModifier("trial_chambers/reward_ominous", RERuneTagProvider.LOOT_TRIAL_CHAMBERS_REWARD_OMINOUS_RARE);
        addRuneLootModifier("underwater_ruin_big", RERuneTagProvider.LOOT_UNDERWATER_RUIN_BIG);
        addRuneLootModifier("underwater_ruin_small", RERuneTagProvider.LOOT_UNDERWATER_RUIN_SMALL);
        // Fishing rolls its treasure as a nested table, so the modifier targets the main one
        addRuneLootModifier("fishing", ResourceLocation.withDefaultNamespace("gameplay/fishing"), RERuneTagProvider.LOOT_FISHING);
        addRuneLootModifier("piglin_bartering", ResourceLocation.withDefaultNamespace("gameplay/piglin_bartering"), RERuneTagProvider.LOOT_PIGLIN_BARTERING);

        add("void_curse", new VoidCurseLootModifier(new LootItemCondition[0]));
        add("experience_bottle_to_rune", new ItemToRuneLootModifier(new LootItemCondition[0], Items.EXPERIENCE_BOTTLE, 1f));
        add("catch_all", new RuneCatchAllLootModifier(new LootItemCondition[0]));
    }

    private static LootItemCondition[] conditions(ResourceLocation lootTable) {
        return new LootItemCondition[]{LootTableIdCondition.builder(lootTable).build()};
    }

    public void addRuneLootModifier(String lootTable, List<RuneLootModifier.WeightedTag> weightedTags) {
        add(lootTable, new RuneLootModifier(conditions(ResourceLocation.parse("minecraft:chests/" + lootTable)), weightedTags));
    }

    /// Runes from the location's tag 75% of the times, any rune the other 25%
    public void addRuneLootModifier(String lootTable, TagKey<Rune> runesTag) {
        addRuneLootModifier(lootTable, ResourceLocation.withDefaultNamespace("chests/" + lootTable), runesTag);
    }

    public void addRuneLootModifier(String name, ResourceLocation lootTable, TagKey<Rune> runesTag) {
        add(name, new RuneLootModifier(
                conditions(lootTable),
                List.of(
                        new RuneLootModifier.WeightedTag(Optional.of(runesTag), 3),
                        new RuneLootModifier.WeightedTag(Optional.empty(), 1)
                )
        ));
    }
}
