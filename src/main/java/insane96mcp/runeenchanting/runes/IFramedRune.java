package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;
import insane96mcp.runeenchanting.RuneHelper;
import insane96mcp.runeenchanting.data.provider.REItemTagProvider;
import insane96mcp.runeenchanting.setup.RERunes;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.extensions.IAttributeExtension;

import javax.annotation.Nullable;

public class IFramedRune extends Rune {
    @Config(description = "Ticks subtracted from the invulnerability threshold and added to hurt duration after being hit")
    public static Integer bonusInvulnerability = 10;

    @Override
    public String getName() { return "I-Framed"; }

    @Override
    public String getDescription() { return "Increases the time you're invulnerable after a hit"; }

    @Override
    public @Nullable String getInfo() {
        return "I-frames bonus: %ss";
    }

    @Override
    public MutableComponent getInfoComponent() {
        return Component.translatable(getInfoTranslationKey(), IAttributeExtension.FORMAT.format(bonusInvulnerability / 20.0));
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(REItemTagProvider.CHEST_ARMOR)
                .addTag(REItemTagProvider.HORSE_ARMOR)
                .addTag(REItemTagProvider.WOLF_ARMOR);
    }

    public static float getInvulnerableTime(LivingEntity entity, float original) {
        if (!Rune.isEnabled(RERunes.I_FRAMED))
            return original;
        return RuneHelper.hasRuneOnArmor(entity, RERunes.I_FRAMED) ? original - bonusInvulnerability : original;
    }

    public static int getHurtDuration(LivingEntity entity, int original) {
        if (!Rune.isEnabled(RERunes.I_FRAMED))
            return original;
        return RuneHelper.hasRuneOnArmor(entity, RERunes.I_FRAMED) ? original + bonusInvulnerability : original;
    }
}
