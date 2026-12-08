package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.extensions.IAttributeExtension;

import javax.annotation.Nullable;

/// Like vanilla Density: the bonus is added to the mace's smash attack damage for each block fallen (only the mace calls {@link #modifyFallBasedDamage})
public class DensityRune extends Rune {
    @Config(min = 0d, description = "Bonus smash attack damage for each block fallen")
    public static Double damagePerBlock = 1d;

    @Override
    public String getName() {
        return "Density";
    }

    @Override
    public String getDescription() {
        return "Increases the damage of smash attacks for each block fallen";
    }

    @Override
    public @Nullable String getInfo() {
        return "Bonus damage: +%s per block fallen";
    }

    @Override
    public MutableComponent getInfoComponent() {
        return Component.translatable(getInfoTranslationKey(), IAttributeExtension.FORMAT.format(damagePerBlock));
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(ItemTags.MACE_ENCHANTABLE);
    }

    @Override
    public float modifyFallBasedDamage(ServerLevel level, ItemStack tool, Entity entity, DamageSource damageSource, float original, float fallBasedDamage) {
        return fallBasedDamage + damagePerBlock.floatValue();
    }
}
