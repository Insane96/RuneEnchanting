package insane96mcp.runeenchanting.data.provider;

import insane96mcp.runeenchanting.RuneEnchanting;
import insane96mcp.runeenchanting.runes.Rune;
import insane96mcp.runeenchanting.setup.RERunes;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

public class RERuneTagProvider extends TagsProvider<Rune> {
    public static final TagKey<Rune> CURSE = TagKey.create(RERunes.REGISTRY_KEY, RuneEnchanting.id("curse"));
    public static final TagKey<Rune> DISABLED = TagKey.create(RERunes.REGISTRY_KEY, RuneEnchanting.id("disabled"));
    public static final TagKey<Rune> VANISHABLE = TagKey.create(RERunes.REGISTRY_KEY, RuneEnchanting.id("vanishable"));
    public static final TagKey<Rune> ARMOR_HEAD_ONLY = TagKey.create(RERunes.REGISTRY_KEY, RuneEnchanting.id("armor_head_only"));
    public static final TagKey<Rune> ARMOR_CHEST_ONLY = TagKey.create(RERunes.REGISTRY_KEY, RuneEnchanting.id("armor_chest_only"));
    public static final TagKey<Rune> ARMOR_LEGS_ONLY = TagKey.create(RERunes.REGISTRY_KEY, RuneEnchanting.id("armor_legs_only"));
    public static final TagKey<Rune> ARMOR_FEET_ONLY = TagKey.create(RERunes.REGISTRY_KEY, RuneEnchanting.id("armor_feet_only"));
    public static final TagKey<Rune> ARMOR_ONLY = TagKey.create(RERunes.REGISTRY_KEY, RuneEnchanting.id("armor_only"));
    /// Runes tied to water and fishing, used by the loot pools of oceans and fishing
    public static final TagKey<Rune> AQUATIC = TagKey.create(RERunes.REGISTRY_KEY, RuneEnchanting.id("aquatic"));
    public static final TagKey<Rune> LOOT_ABANDONED_MINESHAFT = TagKey.create(RERunes.REGISTRY_KEY, loot("abandoned_mineshaft"));
    public static final TagKey<Rune> LOOT_ANCIENT_CITY_SPECIFIC = TagKey.create(RERunes.REGISTRY_KEY, loot("ancient_city_specific"));
    public static final TagKey<Rune> LOOT_ANCIENT_CITY = TagKey.create(RERunes.REGISTRY_KEY, loot("ancient_city"));
    public static final TagKey<Rune> LOOT_BASTION_OTHER = TagKey.create(RERunes.REGISTRY_KEY, loot("bastion_other"));
    public static final TagKey<Rune> LOOT_END_CITY_TREASURE = TagKey.create(RERunes.REGISTRY_KEY, loot("end_city_treasure"));
    public static final TagKey<Rune> LOOT_FISHING = TagKey.create(RERunes.REGISTRY_KEY, loot("fishing"));
    public static final TagKey<Rune> LOOT_PIGLIN_BARTERING = TagKey.create(RERunes.REGISTRY_KEY, loot("piglin_bartering"));
    public static final TagKey<Rune> LOOT_PILLAGER_OUTPOST = TagKey.create(RERunes.REGISTRY_KEY, loot("pillager_outpost"));
    public static final TagKey<Rune> LOOT_SHIPWRECK_SUPPLY = TagKey.create(RERunes.REGISTRY_KEY, loot("shipwreck_supply"));
    public static final TagKey<Rune> LOOT_SHIPWRECK_TREASURE = TagKey.create(RERunes.REGISTRY_KEY, loot("shipwreck_treasure"));
    public static final TagKey<Rune> LOOT_TRIAL_CHAMBERS_REWARD_OMINOUS_RARE = TagKey.create(RERunes.REGISTRY_KEY, loot("trial_chambers/reward_ominous_rare"));
    public static final TagKey<Rune> LOOT_UNDERWATER_RUIN_BIG = TagKey.create(RERunes.REGISTRY_KEY, loot("underwater_ruin_big"));
    public static final TagKey<Rune> LOOT_UNDERWATER_RUIN_SMALL = TagKey.create(RERunes.REGISTRY_KEY, loot("underwater_ruin_small"));

    public RERuneTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, String modId, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, RERunes.REGISTRY_KEY, lookupProvider, modId, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        add(CURSE,
                RERunes.CURSE_OF_BINDING,
                RERunes.CURSE_OF_VANISHING,
                RERunes.CURSE_OF_BLOOD_PACT,
                RERunes.CURSE_OF_SLOW_SWING,
                RERunes.CURSE_OF_SHORT_ARM,
                RERunes.CURSE_OF_UNHURRIED,
                RERunes.CURSE_OF_FRAGILITY,
                RERunes.CURSE_OF_ENDER,
                RERunes.CURSE_OF_STEEL_FALL,
                RERunes.CURSE_OF_THE_VOID,
                RERunes.CURSE_OF_SLOW_CHARGE,
                RERunes.CURSE_OF_HOP,
                RERunes.CURSE_OF_OBSCURITY,
                RERunes.CURSE_OF_FRENZY,
                RERunes.CURSE_OF_UNSTABLE_MOTION,
                RERunes.CURSE_OF_STATIC_CHARGE,
                RERunes.CURSE_OF_EXPLOSION,
                RERunes.CURSE_OF_CORROSION,
                RERunes.CURSE_OF_UNDEAD,
                RERunes.CURSE_OF_INACCURACY,
                RERunes.CURSE_OF_SLIPPERINESS,
                RERunes.CURSE_OF_EXPOSURE);

        add(VANISHABLE,
                RERunes.CURSE_OF_VANISHING,
                RERunes.ENDURING);

        add(ARMOR_HEAD_ONLY,
                RERunes.RESPIRATION,
                RERunes.AQUA_AFFINITY,
                RERunes.ENLIGHTENED,
                RERunes.SMOKESCREEN,
                RERunes.VIBRATION_DETECTION,
                RERunes.CURSE_OF_OBSCURITY,
                RERunes.CURSE_OF_STATIC_CHARGE,
                RERunes.CURSE_OF_EXPOSURE);

        add(ARMOR_CHEST_ONLY,
                RERunes.AIR_AFFINITY,
                RERunes.VINDICATION,
                RERunes.RECOVERY,
                RERunes.INVULNERABILITY,
                RERunes.FIRE_GUARDIAN,
                RERunes.CURSE_OF_FRENZY);

        add(ARMOR_LEGS_ONLY,
                RERunes.SWIFT_SNEAK,
                RERunes.STEP_UP,
                RERunes.ZIPPY,
                RERunes.SPRINT_PACT,
                RERunes.CHARGED_JUMP,
                RERunes.RETREAT,
                RERunes.CURSE_OF_UNSTABLE_MOTION);

        add(ARMOR_FEET_ONLY,
                RERunes.FEATHER_FALLING,
                RERunes.DEPTH_STRIDER,
                RERunes.FROST_WALKER,
                RERunes.SOUL_SPEED,
                RERunes.HOPPY,
                RERunes.DOUBLE_JUMP,
                RERunes.STEADY_FALL);

        add(ARMOR_ONLY,
                RERunes.ENVIRONMENTAL_PROTECTION,
                RERunes.BLAST_PROTECTION,
                RERunes.FIRE_PROTECTION,
                RERunes.PROJECTILE_PROTECTION,
                RERunes.MELEE_PROTECTION,
                RERunes.MAGIC_PROTECTION,
                RERunes.HEALTHY,
                RERunes.THORNS,
                RERunes.MAGNETIC)
                .addTag(ARMOR_HEAD_ONLY)
                .addTag(ARMOR_CHEST_ONLY)
                .addTag(ARMOR_LEGS_ONLY)
                .addTag(ARMOR_FEET_ONLY);

        add(AQUATIC,
                RERunes.RESPIRATION,
                RERunes.AQUA_AFFINITY,
                RERunes.DEPTH_STRIDER,
                RERunes.IMPALING,
                RERunes.CHANNELING,
                RERunes.LOYALTY,
                RERunes.RIPTIDE,
                RERunes.LURE,
                RERunes.JUICY_BAIT);

        add(LOOT_ABANDONED_MINESHAFT,
                RERunes.EFFICIENCY,
                RERunes.BLASTING,
                RERunes.SILK_TOUCH,
                RERunes.EARTHBEND,
                RERunes.DWARFING,
                RERunes.LUCK);

        add(LOOT_ANCIENT_CITY_SPECIFIC,
                RERunes.SWIFT_SNEAK);
        add(LOOT_ANCIENT_CITY)
                .addTag(ARMOR_LEGS_ONLY);

        add(LOOT_BASTION_OTHER)
                .addTag(ARMOR_FEET_ONLY);
        add(LOOT_PIGLIN_BARTERING)
                .addTag(ARMOR_FEET_ONLY);
        add(LOOT_END_CITY_TREASURE,
                RERunes.DOUBLE_JUMP,
                RERunes.FEATHER_FALLING,
                RERunes.GRAVITY_DEFYING,
                RERunes.HOPPY,
                RERunes.MOMENTUM,
                RERunes.ZIPPY);
        add(LOOT_PILLAGER_OUTPOST,
                RERunes.MULTISHOT,
                RERunes.PIERCING,
                RERunes.QUICK_CHARGE);
        add(LOOT_TRIAL_CHAMBERS_REWARD_OMINOUS_RARE,
                RERunes.WIND_BURST,
                RERunes.BREACH,
                RERunes.DENSITY);

        add(LOOT_FISHING)
                .addTag(AQUATIC);
        add(LOOT_SHIPWRECK_SUPPLY)
                .addTag(AQUATIC);
        add(LOOT_SHIPWRECK_TREASURE)
                .addTag(AQUATIC);
        add(LOOT_UNDERWATER_RUIN_BIG)
                .addTag(AQUATIC);
        add(LOOT_UNDERWATER_RUIN_SMALL)
                .addTag(AQUATIC);
    }

    @Override
    public String getName() {
        return RuneEnchanting.MOD_ID + " Rune Tags";
    }

    public static ResourceLocation loot(String path) {
        return RuneEnchanting.id("loot/" + path);
    }

    @SafeVarargs
    private TagAppender<Rune> add(TagKey<Rune> tagKey, Holder<Rune>... holders) {
        var appender = tag(tagKey);
        for (var holder : holders)
            appender.add(holder.unwrapKey().orElseThrow());
        return appender;
    }
}
