package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;
import insane96mcp.insanelib.event.HurtItemStackEvent;
import insane96mcp.runeenchanting.data.provider.REItemTagProvider;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.extensions.IAttributeExtension;
import org.jetbrains.annotations.Nullable;

public class EnduringRune extends Rune {
    @Config(min = 0d, max = 1d, description = "Chance to not consume durability. 0.6 makes the item last 2.5 times longer")
    public static Double saveChance = 0.6d;

    @Override
    public String getName() {
        return "Enduring";
    }

    @Override
    public String getDescription() {
        return "Chance to not consume durability";
    }

    @Override
    public @Nullable String getInfo() {
        return "Chance to not consume durability: %s%%";
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(ItemTags.DURABILITY_ENCHANTABLE)
                .addTag(REItemTagProvider.WOLF_ARMOR);
    }

    @Override
    public void onItemHurt(HurtItemStackEvent event, ItemStack stack) {
        int amount = event.getAmount();
        int saved = 0;
        for (int i = 0; i < amount; i++) {
            if (event.getRandom().nextFloat() < saveChance.floatValue())
                saved++;
        }
        event.setAmount(amount - saved);
    }

    @Override
    public MutableComponent getInfoComponent() {
        return Component.translatable(getInfoTranslationKey(), IAttributeExtension.FORMAT.format(saveChance * 100));
    }
}
