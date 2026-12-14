package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;
import insane96mcp.insanelib.util.MCUtils;
import insane96mcp.runeenchanting.RuneEnchanting;
import insane96mcp.runeenchanting.data.provider.REItemTagProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentTarget;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.common.extensions.IAttributeExtension;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.jetbrains.annotations.Nullable;

public class ThornsRune extends Rune {
    ///Damage types reflected by Thorns (direct melee attacks)
    public static final TagKey<DamageType> REFLECTED_DAMAGE_TYPES = TagKey.create(Registries.DAMAGE_TYPE, RuneEnchanting.id("reflected_by/thorns"));

    @Config(min = 0, description = "Percentage of the damage taken (before armor) dealt back to the attacker")
    public static Double reflectedDamage = 0.3d;

    @Override
    public String getName() {
        return "Thorns";
    }

    @Override
    public String getDescription() {
        return "Damages melee attackers";
    }

    @Override
    public @Nullable String getInfo() {
        return "Reflects %s%% of the damage taken (before armor)";
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(REItemTagProvider.CHEST_ARMOR)
                .addTag(REItemTagProvider.HORSE_ARMOR)
                .addTag(REItemTagProvider.WOLF_ARMOR);
    }

    @Override
    public void onLivingDamagePre(LivingDamageEvent.Pre event, ItemStack stack, EnchantmentTarget target) {
        DamageSource source = event.getSource();
        if (target != EnchantmentTarget.VICTIM
                || !source.is(REFLECTED_DAMAGE_TYPES)
                || source.getEntity() != source.getDirectEntity()
                || !(source.getEntity() instanceof LivingEntity attacker)
                || attacker == event.getEntity())
            return;
        DamageContainer container = event.getContainer();
        float damageBeforeArmor = container.getNewDamage()
                + container.getReduction(DamageContainer.Reduction.ARMOR)
                + container.getReduction(DamageContainer.Reduction.ENCHANTMENTS)
                + container.getReduction(DamageContainer.Reduction.MOB_EFFECTS);
        float damage = damageBeforeArmor * reflectedDamage.floatValue();
        if (damage <= 0f)
            return;
        LivingEntity attacked = event.getEntity();
        MCUtils.hurtIgnoreInvulnerability(attacker, attacked.damageSources().thorns(attacked), damage);
    }

    @Override
    public MutableComponent getInfoComponent() {
        return Component.translatable(getInfoTranslationKey(), IAttributeExtension.FORMAT.format(reflectedDamage * 100));
    }
}
