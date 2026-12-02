package insane96mcp.runeenchanting.setup;

import insane96mcp.runeenchanting.RuneHelper;
import insane96mcp.runeenchanting.runes.Rune;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public class RuneItem extends Item {
    public RuneItem(Properties properties) {
        super(properties);
    }

    ///Disabled runes can be used to turn them into a random enabled one
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Holder<Rune> rune = stack.get(REDataComponents.STORED_RUNE);
        if (rune == null || Rune.isEnabled(rune))
            return InteractionResultHolder.pass(stack);
        if (level.isClientSide)
            return InteractionResultHolder.success(stack);
        ItemStack rerolled = RuneHelper.createRandomRuneItem(level.getRandom(), RERunes.REGISTRY.holders().toList());
        //Every rune is disabled
        if (rerolled.isEmpty())
            return InteractionResultHolder.fail(stack);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), RESoundEvents.RUNE_REROLL.get(), SoundSource.PLAYERS, 1.0F, level.random.nextFloat() * 0.1F + 0.9F);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.consume(ItemUtils.createFilledResult(stack, player, rerolled));
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        Holder<Rune> rune = stack.get(REDataComponents.STORED_RUNE);
        if (rune == null || !Rune.isEnabled(rune))
            return Optional.empty();
        List<ItemStack> displayItems = RuneHelper.getApplicableDisplayItems(rune);
        if (displayItems.isEmpty())
            return Optional.empty();
        return Optional.of(new RuneApplicableItemsTooltip(displayItems));
    }
}
