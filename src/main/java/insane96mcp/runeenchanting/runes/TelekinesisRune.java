package insane96mcp.runeenchanting.runes;

import insane96mcp.runeenchanting.setup.RESoundEvents;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

import java.util.Collection;

public class TelekinesisRune extends Rune {
    @Override
    public String getName() {
        return "Telekinesis";
    }

    @Override
    public String getDescription() {
        return "Sends drops from mined or brushed blocks and killed mobs directly to your inventory";
    }

    // Run after all the other runes so they can change drops first
    @Override
    public int getPriority() {
        return 1;
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(ItemTags.SWORDS)
                .addTag(ItemTags.AXES)
                .addTag(ItemTags.PICKAXES)
                .addTag(ItemTags.SHOVELS)
                .addTag(ItemTags.HOES)
                .add(Items.TRIDENT, Items.BOW, Items.CROSSBOW, Items.BRUSH)
                .addTag(Tags.Items.TOOLS_SHEAR);
    }

    @Override
    public void onBlockDrops(BlockDropsEvent event, ItemStack stack) {
        if (!(event.getBreaker() instanceof Player player)) return;
        collectIntoInventory(player, event.getDrops());
    }

    @Override
    public void onLivingDrops(LivingDropsEvent event, ItemStack stack, LivingEntity killer) {
        if (!(killer instanceof Player player)) return;
        //Killed players' drops are their inventory, which must not be taken over (and grave mods must still find it)
        if (event.getEntity() instanceof Player) return;
        collectIntoInventory(player, event.getDrops());
    }

    @Override
    public void onBrushDrop(Player player, ItemStack stack, ItemEntity drop) {
        collectIntoInventory(player, drop);
    }

    private static void collectIntoInventory(Player player, Collection<ItemEntity> drops) {
        drops.removeIf(itemEntity -> collectIntoInventory(player, itemEntity));
    }

    /**
     * Picks up the item like the player touched it, so the pickup events are fired and other mods can put the item in
     * their containers (e.g. Supplementaries' quiver, shulker boxes with ISO's auto pickup). What doesn't fit is moved to
     * the player's feet.
     * @return true if the whole stack was picked up. The item entity is discarded, but its stack may not be empty
     * (see {@link ItemEntity#playerTouch})
     */
    private static boolean collectIntoInventory(Player player, ItemEntity itemEntity) {
        //Same conditions as vanilla pickup. E.g. items given to a player that died before their arrow killed the mob would be lost on respawn
        if (!player.isAlive() || player.isSpectator())
            return false;

        int originalCount = itemEntity.getItem().getCount();
        itemEntity.setNoPickUpDelay();
        int count;
        //Mods that pick up only part of the stack can prevent the rest from being picked up until the next touch
        do {
            count = itemEntity.getItem().getCount();
            itemEntity.playerTouch(player);
        } while (!isCollected(itemEntity) && itemEntity.getItem().getCount() < count);

        boolean collected = isCollected(itemEntity);
        if (!collected) {
            itemEntity.setDefaultPickUpDelay();
            //Fake players may be anywhere, and the player may have changed dimension after shooting
            if (!player.isFakePlayer() && player.level() == itemEntity.level()) {
                itemEntity.moveTo(player.position());
                itemEntity.setDeltaMovement(Vec3.ZERO);
            }
        }
        if (originalCount > 0 && (collected || itemEntity.getItem().getCount() < originalCount)) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), RESoundEvents.TELEKINESIS.get(), SoundSource.PLAYERS, 0.2F,
                    ((player.level().random.nextFloat() - player.level().random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
        }
        return collected;
    }

    private static boolean isCollected(ItemEntity itemEntity) {
        return itemEntity.isRemoved() || itemEntity.getItem().isEmpty();
    }
}
