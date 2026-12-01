package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;
import insane96mcp.runeenchanting.RuneEnchanting;
import insane96mcp.runeenchanting.RuneHelper;
import insane96mcp.runeenchanting.data.provider.REItemTagProvider;
import insane96mcp.runeenchanting.setup.REAttachments;
import insane96mcp.runeenchanting.setup.REAttachments.HealthyStoredHealth;
import insane96mcp.runeenchanting.setup.RERunes;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.extensions.IAttributeExtension;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;

import javax.annotation.Nullable;

/**
 * The health above the max health without the rune is stored on the entity when an item with the rune is unequipped and
 * given back when one is equipped again, so taking off and putting back on the armor doesn't require regenerating health.
 */
public class HealthyRune extends Rune {
    @Config
    public static Double bonusHealth = 2d;

    @Override
    public String getName() {
        return "Healthy";
    }

    @Override
    public String getDescription() {
        return "Increases max health";
    }

    @Override
    public @Nullable String getInfo() {
        return "Bonus max health: +%s";
    }

    @Override
    public MutableComponent getInfoComponent() {
        return Component.translatable(getInfoTranslationKey(), IAttributeExtension.FORMAT.format(bonusHealth));
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(ItemTags.ARMOR_ENCHANTABLE)
                .addTag(REItemTagProvider.HORSE_ARMOR)
                .addTag(REItemTagProvider.WOLF_ARMOR);
    }

    @Override
    public void addAttributeModifiers(ItemAttributeModifierEvent event) {
        EquipmentSlot slot = RuneEnchanting.getEquipmentSlotForItem(event.getItemStack());
        event.addModifier(Attributes.MAX_HEALTH, new AttributeModifier(RuneEnchanting.id("healthy_" + slot.getName()), bonusHealth, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.bySlot(slot));
    }

    ///Whether the stack gives the bonus max health when in the given slot
    private static boolean givesBonus(ItemStack stack, EquipmentSlot slot) {
        return RuneEnchanting.getEquipmentSlotForItem(stack) == slot && RuneHelper.hasRune(stack, RERunes.HEALTHY);
    }

    @Override
    public void onEquipmentChange(LivingEquipmentChangeEvent event, ItemStack stack) {
        LivingEntity entity = event.getEntity();
        //Swapping with another item with the rune doesn't change the max health
        if (entity.level().isClientSide()
                || !givesBonus(stack, event.getSlot())
                || givesBonus(event.getTo(), event.getSlot()))
            return;
        //The item's modifier is still applied and the health isn't capped yet. Items unequipped before this one in the
        //same tick already had their modifiers removed, so the health lost is split correctly between them
        float bonus = bonusHealth.floatValue();
        float lost = Mth.clamp(entity.getHealth() - (entity.getMaxHealth() - bonus), 0f, bonus);
        if (lost <= 0f)
            return;
        HealthyStoredHealth data = entity.getData(REAttachments.HEALTHY_STORED_HEALTH);
        entity.setData(REAttachments.HEALTHY_STORED_HEALTH, new HealthyStoredHealth(data.stored() + lost, data.toRestore()));
    }

    @Override
    public void onEquip(LivingEquipmentChangeEvent event, ItemStack stack) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()
                || !givesBonus(stack, event.getSlot())
                || givesBonus(event.getFrom(), event.getSlot()))
            return;
        HealthyStoredHealth data = entity.getExistingDataOrNull(REAttachments.HEALTHY_STORED_HEALTH);
        if (data == null || data.stored() <= 0f)
            return;
        //Health can't be given back now, as the item's max health modifier is applied after this event
        float restored = Math.min(data.stored(), bonusHealth.floatValue());
        entity.setData(REAttachments.HEALTHY_STORED_HEALTH, new HealthyStoredHealth(data.stored() - restored, data.toRestore() + restored));
    }

    @Override
    public void tickEffects(ServerLevel level, ItemStack stack, LivingEntity entity) {
        HealthyStoredHealth data = entity.getExistingDataOrNull(REAttachments.HEALTHY_STORED_HEALTH);
        if (data == null || data.toRestore() <= 0f || entity.isDeadOrDying())
            return;
        //Not a heal, so it doesn't fire LivingHealEvent. Health that doesn't fit is lost, like when unequipping
        entity.setHealth(entity.getHealth() + data.toRestore());
        entity.setData(REAttachments.HEALTHY_STORED_HEALTH, new HealthyStoredHealth(data.stored(), 0f));
    }

    @Override
    public void removeEffects(LivingEntity entity) {
        //The rune stopped being active before the health could be given back, so it's stored again
        HealthyStoredHealth data = entity.getExistingDataOrNull(REAttachments.HEALTHY_STORED_HEALTH);
        if (data == null || data.toRestore() <= 0f)
            return;
        entity.setData(REAttachments.HEALTHY_STORED_HEALTH, new HealthyStoredHealth(data.stored() + data.toRestore(), 0f));
    }
}
