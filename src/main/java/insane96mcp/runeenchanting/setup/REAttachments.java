package insane96mcp.runeenchanting.setup;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import insane96mcp.runeenchanting.RuneEnchanting;
import insane96mcp.runeenchanting.runes.Rune;
import net.minecraft.core.Holder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class REAttachments {
    public static final DeferredRegister<AttachmentType<?>> REGISTRY =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, RuneEnchanting.MOD_ID);

    ///Curses a player has learned about (by having used an item cursed with them long enough). Synced to the owning player only.
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<List<Holder<Rune>>>> LEARNED_CURSES =
            REGISTRY.register("learned_curses", () -> AttachmentType.builder((Supplier<List<Holder<Rune>>>) ArrayList::new)
                    .serialize(RERunes.REGISTRY.holderByNameCodec().listOf())
                    .copyOnDeath()
                    .sync((holder, player) -> holder == player, ByteBufCodecs.holderRegistry(RERunes.REGISTRY_KEY).apply(ByteBufCodecs.list()))
                    .build());

    ///Cumulative durability damage dealt while wielding/wearing an item cursed with a not-yet-learned curse. Server only.
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Map<Holder<Rune>, Integer>>> CURSE_LEARN_PROGRESS =
            REGISTRY.register("curse_learn_progress", () -> AttachmentType.builder((Supplier<Map<Holder<Rune>, Integer>>) HashMap::new)
                    .serialize(Codec.unboundedMap(RERunes.REGISTRY.holderByNameCodec(), Codec.INT))
                    .copyOnDeath()
                    .build());

    ///Items with the Soulbound rune pulled out of the inventory on death, to be returned to the same slot on respawn. Server only.
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<List<SoulboundEntry>>> SOULBOUND_ITEMS =
            REGISTRY.register("soulbound_items", () -> AttachmentType.builder((Supplier<List<SoulboundEntry>>) ArrayList::new)
                    .serialize(SoulboundEntry.CODEC.listOf())
                    .copyOnDeath()
                    .build());

    ///Health lost by unequipping items with the Healthy rune, given back when items with the rune are equipped again. Server only, lost on death.
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<HealthyStoredHealth>> HEALTHY_STORED_HEALTH =
            REGISTRY.register("healthy_stored_health", () -> AttachmentType.builder(() -> HealthyStoredHealth.EMPTY)
                    .serialize(HealthyStoredHealth.CODEC)
                    .build());

    ///Weapon that scheduled the explosion of the entity with the Explosive rune, credited for the entities it kills. Server only.
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ItemStack>> EXPLOSIVE_WEAPON =
            REGISTRY.register("explosive_weapon", () -> AttachmentType.builder(() -> ItemStack.EMPTY)
                    .serialize(ItemStack.OPTIONAL_CODEC)
                    .build());

    /**
     * @param stored health lost by unequipping items with the Healthy rune
     * @param toRestore health taken from {@code stored} when an item with the rune was equipped, given back on the next
     *                  tick, once the item's max health modifier is applied
     */
    public record HealthyStoredHealth(float stored, float toRestore) {
        public static final HealthyStoredHealth EMPTY = new HealthyStoredHealth(0f, 0f);
        public static final Codec<HealthyStoredHealth> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.FLOAT.fieldOf("stored").forGetter(HealthyStoredHealth::stored),
                Codec.FLOAT.fieldOf("to_restore").forGetter(HealthyStoredHealth::toRestore)
        ).apply(instance, HealthyStoredHealth::new));
    }

    public record SoulboundEntry(int slot, ItemStack stack) {
        public static final Codec<SoulboundEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("slot").forGetter(SoulboundEntry::slot),
                ItemStack.CODEC.fieldOf("stack").forGetter(SoulboundEntry::stack)
        ).apply(instance, SoulboundEntry::new));
    }
}
