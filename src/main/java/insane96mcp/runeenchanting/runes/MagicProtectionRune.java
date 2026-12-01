package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;
import insane96mcp.runeenchanting.data.provider.REItemTagProvider;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.world.item.Item;

public class MagicProtectionRune extends DamageReductionRune {
    @Config
    public static Double damageReduction = 0.30d;

    @Override
    public String getName() {
        return "Magic Protection";
    }

    @Override
    public String getDescription() {
        return "Reduces damage taken by magic attacks";
    }

    @Override
    public float damageReduction() {
        return damageReduction.floatValue();
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        super.addItemsToApplicableTag(appender);
        //Wolf armor already absorbs every other damage type, while magic bypasses it
        appender.addTag(REItemTagProvider.WOLF_ARMOR);
    }
}
