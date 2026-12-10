package insane96mcp.runeenchanting.runes.curse;

import insane96mcp.insanelib.core.feature.config.Config;
import insane96mcp.insanelib.module.base.Wetness;
import insane96mcp.runeenchanting.CurseKnowledge;
import insane96mcp.runeenchanting.RuneEnchanting;
import insane96mcp.runeenchanting.RuneHelper;
import insane96mcp.runeenchanting.data.provider.REItemTagProvider;
import insane96mcp.runeenchanting.runes.Rune;
import insane96mcp.runeenchanting.setup.RERunes;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class CurseOfCorrosionRune extends Rune {
    @Config
    public static Double damageAmount = 1d;
    @Config
    public static Double secondsBetweenDamage = 2d;
    @Config(description = "How much damage is dealt to the armor with the curse")
    public static Integer armorDamage = 3;

    @Override
    public String getName() {
        return "Curse of Corrosion";
    }

    @Override
    public String getDescription() {
        return "Take damage while wet";
    }

    @Override
    public String getInfo() {
        return "Damage: %s every %ss";
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(REItemTagProvider.ARMOR)
                .addTag(REItemTagProvider.HORSE_ARMOR)
                .addTag(REItemTagProvider.WOLF_ARMOR);
    }

    @Override
    public void tickEffects(ServerLevel level, ItemStack stack, LivingEntity entity) {
        int slotOffset = RuneEnchanting.getEquipmentSlotForItem(stack).getIndex();
        if ((entity.tickCount + entity.getId() + slotOffset) % (secondsBetweenDamage * 20) != 0
                || !Wetness.isWet(entity))
            return;

        if (entity.hurt(entity.damageSources().drown(), damageAmount.floatValue()))
            CurseKnowledge.reveal(entity, RERunes.CURSE_OF_CORROSION);
        RuneHelper.hurtEquipment(stack, armorDamage, entity, RuneEnchanting.getEquipmentSlotForItem(stack));
    }

    @Override
    public MutableComponent getInfoComponent() {
        return Component.translatable(getInfoTranslationKey(), RuneEnchanting.ONE_DECIMAL_FORMATTER.format(damageAmount), RuneEnchanting.NO_DECIMAL_FORMATTER.format(secondsBetweenDamage));
    }
}
