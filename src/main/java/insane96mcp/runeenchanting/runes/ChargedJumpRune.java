package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;
import insane96mcp.runeenchanting.setup.REDataComponents;
import insane96mcp.runeenchanting.setup.RESoundEvents;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.extensions.IAttributeExtension;

import javax.annotation.Nullable;

public class ChargedJumpRune extends Rune {
    @Config
    public static Integer timeToCharge = 5;
    @Config
    public static Integer maxJumpBoostAmplifier = 9;

    @Override
    public String getName() {
        return "Charged Jump";
    }

    @Override
    public String getDescription() {
        return "Crouch for a few seconds to charge up a strong jump";
    }

    @Override
    public @Nullable String getInfo() {
        return "Time to full charge: %ss. Max jump boost: %s";
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(ItemTags.LEG_ARMOR_ENCHANTABLE);
    }

    @Override
    public void tickEffects(ServerLevel level, ItemStack stack, LivingEntity entity) {
        if (!entity.isCrouching() || !entity.onGround()) {
            stack.set(REDataComponents.CHARGED_JUMP, 0);
            return;
        }
        int ticks = stack.getOrDefault(REDataComponents.CHARGED_JUMP, 0);
        ticks++;
        if (isReadyToJump(stack)) {
            ticks = 0;
            MobEffectInstance current = entity.getEffect(MobEffects.JUMP);
            int amplifier = Math.min((current == null ? -1 : current.getAmplifier()) + 2, maxJumpBoostAmplifier);
            // Must be checked before addEffect, as it updates the current instance
            boolean isIncreased = current == null || current.getAmplifier() < amplifier;
            entity.addEffect(new MobEffectInstance(MobEffects.JUMP, (int) (timeToCharge * 1.5d * 2), amplifier, false, false, true));
            if (isIncreased) {
                float pitch = 0.5f + 0.5f * amplifier / Math.max(1, maxJumpBoostAmplifier);
                level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), RESoundEvents.CHARGED_JUMP.get(), entity.getSoundSource(), 0.25f, pitch);
            }
        }
        stack.set(REDataComponents.CHARGED_JUMP, ticks);
    }

    public static boolean isReadyToJump(ItemStack stack) {
        return stack.getOrDefault(REDataComponents.CHARGED_JUMP, 0) >= timeToCharge * 2;
    }

    @Override
    public MutableComponent getInfoComponent() {
        return Component.translatable(getInfoTranslationKey(), IAttributeExtension.FORMAT.format(timeToCharge * (maxJumpBoostAmplifier + 1) / 20f), Component.translatable("potion.potency." + maxJumpBoostAmplifier));
    }
}
