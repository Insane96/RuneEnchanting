package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;
import insane96mcp.runeenchanting.RuneEnchanting;
import insane96mcp.runeenchanting.RuneHelper;
import insane96mcp.runeenchanting.setup.RERunes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import org.jetbrains.annotations.Nullable;

public class EarthbendRune extends Rune {
    @Config(min = 0, max = 1, description = "Percentage mining speed reduction, applied to every block")
    public static Double miningSpeedPenalty = 0.65d;

    public EarthbendRune() {
        //Run before Tunneling and Veining, as their penalties must apply to the tool's speed
        super(-2);
    }

    @Override
    public String getName() {
        return "Earthbend";
    }

    @Override
    public String getDescription() {
        return "The tool is effective on all the blocks that don't require a tool, but mines slower";
    }

    @Override
    public @Nullable String getInfo() {
        return "Mining speed: -%s%%";
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(ItemTags.PICKAXES)
                .addTag(ItemTags.AXES)
                .addTag(ItemTags.SHOVELS)
                .addTag(ItemTags.HOES);
    }

    /**
     * Whether the tool has Earthbend and the block is one that only Earthbend makes the tool effective on.
     * Blocks without hardness (e.g. torches, crops) are excluded as no tool mines them faster
     */
    public static boolean isEffectiveOn(ItemStack stack, BlockState state) {
        return stack.getItem() instanceof DiggerItem
                && !state.requiresCorrectToolForDrops()
                && !stack.isCorrectToolForDrops(state)
                && state.getDestroySpeed(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) > 0f
                && RuneHelper.hasRune(stack, RERunes.EARTHBEND);
    }

    @Override
    public float onMiningSpeed(Player player, ItemStack stack, BlockState state, @Nullable BlockPos pos, float original, float speed) {
        Tool tool = stack.get(DataComponents.TOOL);
        if (tool == null || !isEffectiveOn(stack, state))
            return speed;

        float toolSpeed = tool.rules().stream()
                .filter(r -> r.correctForDrops().orElse(false) && r.speed().isPresent())
                .map(r -> r.speed().get())
                .max(Float::compare)
                .orElse(tool.defaultMiningSpeed());

        return speed + Math.max(0f, toolSpeed - original);
    }

    //The penalty is an attribute modifier and not in onMiningSpeed, as Mining Efficiency (e.g. from the Efficiency rune) is added after that and wouldn't be reduced
    @Override
    public void addAttributeModifiers(ItemAttributeModifierEvent event) {
        if (!(event.getItemStack().getItem() instanceof DiggerItem))
            return;
        event.addModifier(Attributes.BLOCK_BREAK_SPEED, new AttributeModifier(RuneEnchanting.id("earthbend"), -miningSpeedPenalty, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.MAINHAND);
    }

    @Override
    public MutableComponent getInfoComponent() {
        return Component.translatable(getInfoTranslationKey(), RuneEnchanting.NO_DECIMAL_FORMATTER.format(miningSpeedPenalty * 100));
    }
}
