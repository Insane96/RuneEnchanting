package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;
import insane96mcp.runeenchanting.data.provider.REItemTagProvider;
import insane96mcp.runeenchanting.setup.REMobEffects;
import insane96mcp.runeenchanting.setup.RESoundEvents;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentTarget;
import net.neoforged.neoforge.common.extensions.IAttributeExtension;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import javax.annotation.Nullable;

public class FireGuardianRune extends Rune {
    @Config(description = "Duration of the fire resistance effect in seconds")
    public static Double resistanceDuration = 15d;
    @Config(description = "Cooldown between activations in seconds")
    public static Double cooldown = 90d;

    @Override
    public String getName() { return "Fire Guardian"; }

    @Override
    public String getDescription() { return "Gives fire resistance for a few seconds after taking fire damage, with a cooldown"; }

    @Override
    public @Nullable String getInfo() {
        return "Fire resistance duration: %ss. Cooldown on use: %ss";
    }

    @Override
    public MutableComponent getInfoComponent() {
        return Component.translatable(getInfoTranslationKey(),
                IAttributeExtension.FORMAT.format(resistanceDuration),
                IAttributeExtension.FORMAT.format(cooldown));
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(REItemTagProvider.CHEST_ARMOR)
                .addTag(REItemTagProvider.HORSE_ARMOR);
    }

    @Override
    public void onLivingDamagePre(LivingDamageEvent.Pre event, ItemStack stack, EnchantmentTarget target) {
        if (target != EnchantmentTarget.VICTIM
                || !(event.getEntity().level() instanceof ServerLevel level)
                || !event.getSource().is(DamageTypeTags.IS_FIRE)
                || event.getEntity().getEffect(MobEffects.FIRE_RESISTANCE) != null
                || event.getEntity().hasEffect(REMobEffects.FIRE_GUARDIAN_COOLDOWN))
            return;

        event.getEntity().addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, (int) (resistanceDuration * 20d)));
        event.getEntity().addEffect(new MobEffectInstance(REMobEffects.FIRE_GUARDIAN_COOLDOWN, (int) (cooldown * 20d), 0, false, false, true));
        event.getEntity().playSound(RESoundEvents.FIRE_GUARDIAN.get());
        event.setNewDamage(0);
    }
}
