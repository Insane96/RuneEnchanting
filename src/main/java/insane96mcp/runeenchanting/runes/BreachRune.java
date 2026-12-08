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

/// Like vanilla Breach: lowers the effectiveness of the target's armor (clamped between 0 and 1 by {@link net.minecraft.world.damagesource.CombatRules})
public class BreachRune extends Rune {
    @Config(min = 0d, max = 1d, description = "Reduction of the target's armor effectiveness (0.4 = armor is 40% less effective)")
    public static Double armorEffectivenessReduction = 0.4d;

    @Override
    public String getName() {
        return "Breach";
    }

    @Override
    public String getDescription() {
        return "Reduces the effectiveness of the target's armor";
    }

    @Override
    public @Nullable String getInfo() {
        return "Armor effectiveness: -%s%%";
    }

    @Override
    public MutableComponent getInfoComponent() {
        return Component.translatable(getInfoTranslationKey(), IAttributeExtension.FORMAT.format(armorEffectivenessReduction * 100d));
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(ItemTags.MACE_ENCHANTABLE);
    }

    @Override
    public float modifyArmorEffectiveness(ServerLevel level, ItemStack tool, Entity entity, DamageSource damageSource, float original, float armorEffectiveness) {
        return armorEffectiveness - armorEffectivenessReduction.floatValue();
    }
}
