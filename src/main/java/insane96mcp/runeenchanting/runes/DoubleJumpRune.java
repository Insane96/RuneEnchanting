package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;
import insane96mcp.runeenchanting.RuneEnchanting;
import insane96mcp.runeenchanting.RuneHelper;
import insane96mcp.runeenchanting.network.message.ServerboundDoubleJumpMessage;
import insane96mcp.runeenchanting.setup.RERunes;
import insane96mcp.runeenchanting.setup.RESoundEvents;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.common.CommonHooks;

import javax.annotation.Nullable;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

public class DoubleJumpRune extends Rune {
    @Config
    public static Integer extraJumps = 1;
    @Config(min = 0)
    public static Integer durabilityConsumed = 4;

    private static final String DOUBLE_JUMPS_KEY = "runeenchanting:double_jumps";
    private static final List<Predicate<Player>> CLIMBING_CONDITIONS = new CopyOnWriteArrayList<>();

    @Override
    public String getName() {
        return "Double Jump";
    }

    @Override
    public String getDescription() {
        return "Press jump while in the air to jump again";
    }

    @Override
    public @Nullable String getInfo() {
        return "Durability consumed per double jump: %s";
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(ItemTags.FOOT_ARMOR_ENCHANTABLE);
    }

    /// Called by LocalPlayerMixin when jump starts being pressed (from the movement input, so it works with keyboard and controllers alike)
    @OnlyIn(Dist.CLIENT)
    public static void tryDoubleJump(LocalPlayer player) {
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        if (player.isSpectator() || RuneEnchanting.getEquipmentSlotForItem(boots) != EquipmentSlot.FEET || !RuneHelper.hasRune(boots, RERunes.DOUBLE_JUMP))
            return;
        if (canJumpNormally(player))
            return;
        int jumpsUsed = player.getPersistentData().getInt(DOUBLE_JUMPS_KEY);
        if (jumpsUsed >= extraJumps)
            return;

        //Not using jumpFromGround, as while sprinting it adds a forward boost that in the air (low friction) pushes the player much further
        Vec3 motion = player.getDeltaMovement();
        float jumpPower = (float) player.getAttributeValue(Attributes.JUMP_STRENGTH) + player.getJumpBoostPower();
        player.setDeltaMovement(motion.x, jumpPower, motion.z);
        player.hasImpulse = true;
        CommonHooks.onLivingJump(player);
        player.getPersistentData().putInt(DOUBLE_JUMPS_KEY, jumpsUsed + 1);
        player.fallDistance = 0f;
        ServerboundDoubleJumpMessage.send();

        RandomSource random = player.level().getRandom();
        for (int i = 0; i < 5; i++) {
            player.level().addParticle(ParticleTypes.CLOUD,
                    player.getX() - 0.25f + random.nextFloat() * 0.5f, player.getY(),
                    player.getZ() - 0.25f + random.nextFloat() * 0.5f, 0, 0, 0);
        }
        player.playSound(RESoundEvents.DOUBLE_JUMP.get(), 0.5f, 2f);
    }

    private static boolean canJumpNormally(Player player) {
        return player.onGround() || player.getAbilities().flying || player.onClimbable() || player.isInWaterOrBubble() || player.getVehicle() != null || isClimbing(player);
    }

    /**
     * Lets other mods mark players as climbing (e.g. ISO's ledge climbing): like on ladders, they can't double jump and their double jumps are reset.
     * Checked on the client only, so the condition must work client side.
     */
    public static void registerClimbingCondition(Predicate<Player> condition) {
        CLIMBING_CONDITIONS.add(condition);
    }

    private static boolean isClimbing(Player player) {
        for (Predicate<Player> condition : CLIMBING_CONDITIONS) {
            if (condition.test(player))
                return true;
        }
        return false;
    }

    ///The jump counter lives on the client only, so it's reset every client tick instead of only when jump is pressed on the ground.
    @OnlyIn(Dist.CLIENT)
    public static void resetJumpsIfLanded(Player player) {
        if (canJumpNormally(player))
            player.getPersistentData().remove(DOUBLE_JUMPS_KEY);
    }

    @Override
    public MutableComponent getInfoComponent() {
        return Component.translatable(getInfoTranslationKey(), durabilityConsumed);
    }
}
