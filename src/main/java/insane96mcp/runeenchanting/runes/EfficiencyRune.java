package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;
import insane96mcp.runeenchanting.RuneEnchanting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Tool;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.extensions.IAttributeExtension;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

import javax.annotation.Nullable;

public class EfficiencyRune extends Rune {
    @Config(description = "Percentage bonus mining speed")
    public static Double bonusMiningSpeed = 0.8d;
    @Config
    public static Double bonusFlatMiningSpeed = 2.5d;
    @Config(description = "Percentage bonus brushing speed")
    public static Double brushSpeedBonus = 1d;

    @Override
    public String getName() {
        return "Efficiency";
    }

    @Override
    public String getDescription() {
        return "Increases mining and brushing speed";
    }

    @Override
    public @Nullable String getInfo() {
        return "Mining speed: +%s%%, +%s flat. Brushing speed: +%s%%";
    }

    @Override
    public MutableComponent getInfoComponent() {
        return Component.translatable(getInfoTranslationKey(), IAttributeExtension.FORMAT.format(bonusMiningSpeed * 100), IAttributeExtension.FORMAT.format(bonusFlatMiningSpeed), IAttributeExtension.FORMAT.format(brushSpeedBonus * 100));
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(ItemTags.PICKAXES)
                .addTag(ItemTags.AXES)
                .addTag(ItemTags.SHOVELS)
                .addTag(ItemTags.HOES)
                .addTag(Tags.Items.TOOLS_SHEAR)
                .add(Items.BRUSH);
    }

    @Override
    public float onBrushSpeed(Player player, ItemStack stack, float speed) {
        return speed + brushSpeedBonus.floatValue();
    }

    @Override
    public void addAttributeModifiers(ItemAttributeModifierEvent event) {
        EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(RuneEnchanting.getEquipmentSlotForItem(event.getItemStack()));
        Tool tool = event.getItemStack().get(DataComponents.TOOL);
        if (tool != null) {
            float toolSpeed = tool.rules().stream()
                    .filter(r -> r.correctForDrops().orElse(false) && r.speed().isPresent())
                    .map(r -> r.speed().get())
                    .max(Float::compare)
                    .orElse(tool.defaultMiningSpeed());
            event.addModifier(Attributes.MINING_EFFICIENCY, new AttributeModifier(modifierId("efficiency", slot), toolSpeed * bonusMiningSpeed + bonusFlatMiningSpeed, AttributeModifier.Operation.ADD_VALUE), slot);
        }
    }
}
