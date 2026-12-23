package insane96mcp.runeenchanting.runes;

import insane96mcp.runeenchanting.RuneEnchanting;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

public class AquaAffinityRune extends Rune {
    @Override
    public String getName() {
        return "Aqua Affinity";
    }

    @Override
    public String getDescription() {
        return "Negates the mining speed penalty when underwater";
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(ItemTags.HEAD_ARMOR_ENCHANTABLE);
    }

    @Override
    public void addAttributeModifiers(ItemAttributeModifierEvent event) {
        EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(RuneEnchanting.getEquipmentSlotForItem(event.getItemStack()));
        event.addModifier(Attributes.SUBMERGED_MINING_SPEED, new AttributeModifier(modifierId("aqua_affinity", slot), 4, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), slot);
    }
}
