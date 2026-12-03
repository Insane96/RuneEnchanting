package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;
import insane96mcp.insanelib.module.base.Wetness;
import insane96mcp.runeenchanting.data.provider.REItemTagProvider;
import insane96mcp.runeenchanting.util.REUtils;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.extensions.IAttributeExtension;

import javax.annotation.Nullable;

public class ImpalingRune extends Rune {
    @Config
    public static Double bonusDamage = 0.7d;
    @Config(description = "Percentage bonus damage dealt by arrows shot with bows and crossbows")
    public static Double arrowBonusDamage = 1d;
    //TODO Bonus effect like Smite and BoH
    //@Config
    //public static Integer weaknessAmplifier = 3;
    //@Config(description = "In seconds")
    //public static Double weaknessDurationMin = 1.5d;
    //@Config(description = "In seconds")
    //public static Double weaknessDurationMax = 3d;

    @Override
    public String getName() {
        return "Impaling";
    }

    @Override
    public String getDescription() {
        return "Increases damage dealt to wet creatures";
    }

    @Override
    public @Nullable String getInfo() {
        return "Bonus damage: %s%% (Arrows: %s%%)";
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(REItemTagProvider.WEAPONS)
                .addTag(REItemTagProvider.RANGED_WEAPONS);
    }

    @Override
    public float modifyEnchantmentDamage(LivingEntity attacker, Entity attacked, float damage, float originalDamage, DamageSource damageSource, ItemStack stack) {
        if (!Wetness.isWet(attacked))
            return super.modifyEnchantmentDamage(attacker, attacked, damage, originalDamage, damageSource, stack);
        return (float) (damage + (originalDamage * (REUtils.isArrowHit(damageSource) ? arrowBonusDamage : bonusDamage)));
    }

    /*@Override
    public void onPostAttack(ServerLevel level, @Nullable ItemStack stack, EnchantmentTarget target, Entity attacked, DamageSource damageSource) {
        if (target != EnchantmentTarget.ATTACKER
                || damageSource.getDirectEntity() != damageSource.getEntity()
                || !attacked.getType().is(SENSITIVE)
                || !(attacked instanceof LivingEntity livingEntity))
            return;

        livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, (int) (Mth.nextDouble(level.random, weaknessDurationMin, weaknessDurationMax) * 20f), weaknessAmplifier));
    }*/

    @Override
    public MutableComponent getInfoComponent() {
        return Component.translatable(getInfoTranslationKey(), IAttributeExtension.FORMAT.format(bonusDamage * 100), IAttributeExtension.FORMAT.format(arrowBonusDamage * 100));
    }
}
