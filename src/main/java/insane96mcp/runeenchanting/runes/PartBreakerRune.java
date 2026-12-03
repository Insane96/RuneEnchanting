package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.util.KillCredit;
import insane96mcp.runeenchanting.data.provider.REItemTagProvider;
import insane96mcp.runeenchanting.util.REUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

public class PartBreakerRune extends Rune {

    @Override
    public String getName() {
        return "Part Breaker";
    }

    @Override
    public String getDescription() {
        return "Drops extra items from special loot tables on kill";
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(REItemTagProvider.WEAPONS)
                .addTag(REItemTagProvider.RANGED_WEAPONS);
    }

    @Override
    public void onLivingDrops(LivingDropsEvent event, ItemStack stack, LivingEntity killer) {
        //Has the killer as attacker even if the entity died on its own (e.g. burning) shortly after being hit
        DamageSource source = KillCredit.creditLastHit(event.getEntity(), event.getSource());
        if (!(event.getEntity().level() instanceof ServerLevel level)
                || REUtils.isMeleeHitWithNonWeapon(stack, source))
            return;

        ResourceLocation entityTypeId = event.getEntity().getType().builtInRegistryHolder().key().location();
        ResourceLocation lootTableLocation = ResourceLocation.fromNamespaceAndPath(
                entityTypeId.getNamespace(), "part_breaking/" + entityTypeId.getPath());
        LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, lootTableLocation));
        if (lootTable == LootTable.EMPTY)
            return;

        LootParams.Builder paramsBuilder = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, event.getEntity())
                .withParameter(LootContextParams.ORIGIN, event.getEntity().position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, source)
                .withParameter(LootContextParams.ATTACKING_ENTITY, killer)
                .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, source.getDirectEntity());
        if (killer instanceof Player player)
            paramsBuilder.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player);

        LootParams lootParams = paramsBuilder.create(LootContextParamSets.ENTITY);
        lootTable.getRandomItems(lootParams).forEach(bonusStack ->
                event.getDrops().add(new ItemEntity(level,
                        event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), bonusStack)));
    }
}
