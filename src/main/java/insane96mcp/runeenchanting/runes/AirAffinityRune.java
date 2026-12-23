package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.setup.ILAttributes;
import insane96mcp.runeenchanting.RuneEnchanting;
import insane96mcp.runeenchanting.data.provider.REItemTagProvider;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

public class AirAffinityRune extends Rune {
    @Override
    public String getName() {
        return "Air Affinity";
    }

    @Override
    public String getDescription() {
        return "Negates the mining speed penalty when off ground";
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(REItemTagProvider.CHEST_ARMOR);
    }

    @Override
    public void addAttributeModifiers(ItemAttributeModifierEvent event) {
        EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(RuneEnchanting.getEquipmentSlotForItem(event.getItemStack()));
        event.addModifier(ILAttributes.OFF_GROUND_MINING_SPEED, new AttributeModifier(modifierId("air_affinity", slot), 1, AttributeModifier.Operation.ADD_VALUE), slot);
    }
}
