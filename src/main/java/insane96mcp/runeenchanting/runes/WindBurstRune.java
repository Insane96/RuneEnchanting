package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;
import insane96mcp.runeenchanting.setup.RESoundEvents;
import net.minecraft.core.HolderSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.enchantment.EnchantmentTarget;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SimpleExplosionDamageCalculator;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.extensions.IAttributeExtension;

import javax.annotation.Nullable;
import java.util.Optional;

/// Like vanilla Wind Burst: smash attacks create a wind charge like explosion at the attacker, launching them upwards.
/// The fall damage after being launched is prevented by the mace's smash attack itself ({@link MaceItem#hurtEnemy}).
public class WindBurstRune extends Rune {
    @Config(min = 0d, description = "Knockback multiplier of the wind burst (vanilla Wind Burst I, II and III: 1.2, 1.75, 2.2)")
    public static Double knockbackMultiplier = 1.5d;

    private static final float RADIUS = 3.5f;

    @Override
    public String getName() {
        return "Wind Burst";
    }

    @Override
    public String getDescription() {
        return "Smash attacks release a burst of wind, launching you upwards";
    }

    @Override
    public @Nullable String getInfo() {
        return "Knockback: x%s";
    }

    @Override
    public MutableComponent getInfoComponent() {
        return Component.translatable(getInfoTranslationKey(), IAttributeExtension.FORMAT.format(knockbackMultiplier));
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(ItemTags.MACE_ENCHANTABLE);
    }

    /// Called before {@link MaceItem#postHurtEnemy} resets the fall distance, like vanilla's post attack effects
    @Override
    public void onPostAttack(ServerLevel level, @Nullable ItemStack stack, EnchantmentTarget target, Entity attacked, DamageSource damageSource) {
        if (target != EnchantmentTarget.ATTACKER
                || !(damageSource.getEntity() instanceof LivingEntity attacker)
                || damageSource.getDirectEntity() != attacker
                || !MaceItem.canSmashAttack(attacker))
            return;

        Optional<HolderSet<Block>> immuneBlocks = BuiltInRegistries.BLOCK.getTag(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).map(tag -> tag);
        level.explode(
                null,
                null,
                new SimpleExplosionDamageCalculator(true, false, Optional.of(knockbackMultiplier.floatValue()), immuneBlocks),
                attacker.getX(), attacker.getY(), attacker.getZ(),
                RADIUS,
                false,
                Level.ExplosionInteraction.TRIGGER,
                ParticleTypes.GUST_EMITTER_SMALL,
                ParticleTypes.GUST_EMITTER_LARGE,
                RESoundEvents.WIND_BURST);
    }
}
