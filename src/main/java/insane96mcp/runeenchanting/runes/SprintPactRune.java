package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;
import insane96mcp.insanelib.event.PlayerSprintEvent;
import insane96mcp.runeenchanting.RuneEnchanting;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.extensions.IAttributeExtension;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

import javax.annotation.Nullable;

public class SprintPactRune extends Rune {
    @Config
    public static Double bonusSpeed = 0.15d;

    @Override
    public String getName() {
        return "Sprint Pact";
    }

    @Override
    public String getDescription() {
        return "Increased movement speed but can no longer sprint";
    }

    @Override
    public @Nullable String getInfo() {
        return "Movement speed: +%s%%";
    }

    @Override
    public MutableComponent getInfoComponent() {
        return Component.translatable(getInfoTranslationKey(), IAttributeExtension.FORMAT.format(bonusSpeed * 100));
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(ItemTags.LEG_ARMOR_ENCHANTABLE);
    }

    @Override
    public void addAttributeModifiers(ItemAttributeModifierEvent event) {
        EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(RuneEnchanting.getEquipmentSlotForItem(event.getItemStack()));
        event.addModifier(Attributes.MOVEMENT_SPEED, new AttributeModifier(modifierId("sprint_pact", slot), bonusSpeed, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), slot);
    }

    @Override
    public void onSprintCheck(PlayerSprintEvent event, ItemStack stack) {
        event.setCanceled(true);
    }
}
