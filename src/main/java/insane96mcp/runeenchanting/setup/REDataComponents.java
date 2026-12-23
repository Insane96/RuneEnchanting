package insane96mcp.runeenchanting.setup;

import com.mojang.serialization.Codec;
import insane96mcp.runeenchanting.RuneEnchanting;
import insane96mcp.runeenchanting.runes.Rune;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.UUID;

public class REDataComponents {
    public static final DeferredRegister<DataComponentType<?>> REGISTRY =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, RuneEnchanting.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<Holder<Rune>>>> RUNES =
            REGISTRY.register("runes", () -> DataComponentType.<List<Holder<Rune>>>builder()
                    .persistent(RERunes.REGISTRY.holderByNameCodec().listOf())
                    .networkSynchronized(ByteBufCodecs.holderRegistry(RERunes.REGISTRY_KEY).apply(ByteBufCodecs.list()))
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SOCKETS =
            REGISTRY.register("sockets", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.INT)
                    .build());

    ///Maximum number of curses the item can have. Items without it use {@code RuneFeature.defaultCurseSockets}
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CURSE_SOCKETS =
            REGISTRY.register("curse_sockets", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.INT)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Holder<Rune>>> STORED_RUNE =
            REGISTRY.register("stored_rune", () -> DataComponentType.<Holder<Rune>>builder()
                    .persistent(RERunes.REGISTRY.holderByNameCodec())
                    .networkSynchronized(ByteBufCodecs.holderRegistry(RERunes.REGISTRY_KEY))
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> STACKED_DAMAGE =
            REGISTRY.register("stacked_damage", () -> DataComponentType.<Float>builder()
                    .persistent(Codec.FLOAT)
                    .networkSynchronized(ByteBufCodecs.FLOAT)
                    .build());

    ///No longer used, Recovery now stores it on the entity. Kept registered so items saved with it can still be loaded (Recovery removes it)
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> STORED_DAMAGE =
            REGISTRY.register("stored_damage", () -> DataComponentType.<Float>builder()
                    .persistent(Codec.FLOAT)
                    .networkSynchronized(ByteBufCodecs.FLOAT)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> ELECTROCUTION_CHARGE =
            REGISTRY.register("electrocution_charge", () -> DataComponentType.<Float>builder()
                    .persistent(Codec.FLOAT)
                    .networkSynchronized(ByteBufCodecs.FLOAT)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> ELECTROCUTION_LAST_CHARGED_AT =
            REGISTRY.register("electrocution_last_charged_at", () -> DataComponentType.<Long>builder()
                    .persistent(Codec.LONG)
                    .networkSynchronized(ByteBufCodecs.VAR_LONG)
                    .build());

    ///Identifies a bow/crossbow with Electrocution, so that arrows (which carry a copy of the weapon) can find and charge it in the shooter's inventory
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> ELECTROCUTION_WEAPON_ID =
            REGISTRY.register("electrocution_weapon_id", () -> DataComponentType.<UUID>builder()
                    .persistent(UUIDUtil.CODEC)
                    .networkSynchronized(UUIDUtil.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CHARGED_JUMP =
            REGISTRY.register("charged_jump", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.INT)
                    .build());

    ///No longer written (Fire Guardian's cooldown is now the {@link REMobEffects#FIRE_GUARDIAN_COOLDOWN} effect), kept registered only to load old items
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> FIRE_GUARDIAN_LAST_USED =
            REGISTRY.register("fire_guardian_last_used", () -> DataComponentType.<Long>builder()
                    .persistent(Codec.LONG)
                    .networkSynchronized(ByteBufCodecs.VAR_LONG)
                    .build());
}
