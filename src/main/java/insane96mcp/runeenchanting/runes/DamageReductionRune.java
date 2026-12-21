package insane96mcp.runeenchanting.runes;

import insane96mcp.runeenchanting.data.provider.REItemTagProvider;
import insane96mcp.runeenchanting.setup.RERunes;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.extensions.IAttributeExtension;

import javax.annotation.Nullable;

public abstract class DamageReductionRune extends Rune {
    @Nullable
    private TagKey<DamageType> damageTypeTag;

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(REItemTagProvider.ARMOR)
                .addTag(REItemTagProvider.HORSE_ARMOR);
    }

    public static final String DESCRIPTION_DAMAGE_DIVISOR = "Damage taken is divided by this for each equipped item with the rune, with no cap (e.g. 1.7: 1 rune = 59% of the damage, 2 = 35%, 3 = 20%). If more protection runes reduce the same damage, only the strongest counts";

    /**
     * Damage is divided by this for each active copy of the rune on the entity's equipment
     */
    public abstract float damageDivisor();

    @Override
    public @Nullable String getInfo() {
        return "Damage reduced by %sx per rune";
    }

    @Override
    public MutableComponent getInfoComponent() {
        return Component.translatable(getInfoTranslationKey(), IAttributeExtension.FORMAT.format(damageDivisor()));
    }

    /**
     * If true, {@link #getDamageTypeTag()} is a blacklist (the rune protects from every damage type except the ones in the tag), otherwise it's a whitelist
     */
    public boolean isBlacklist() {
        return false;
    }

    /**
     * The damage type tag this rune protects from (or doesn't protect from, if {@link #isBlacklist()}).<br>
     * <code>runeenchanting:protected_by/&lt;rune&gt;</code> for whitelists, <code>runeenchanting:not_protected_by/&lt;rune&gt;</code> for blacklists
     */
    public TagKey<DamageType> getDamageTypeTag() {
        if (this.damageTypeTag == null) {
            ResourceLocation id = RERunes.REGISTRY.getKey(this);
            this.damageTypeTag = TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(id.getNamespace(), (this.isBlacklist() ? "not_protected_by/" : "protected_by/") + id.getPath()));
        }
        return this.damageTypeTag;
    }

    public boolean shouldApply(DamageSource damageSource) {
        if (damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return false;
        return damageSource.is(this.getDamageTypeTag()) != this.isBlacklist();
    }
}
