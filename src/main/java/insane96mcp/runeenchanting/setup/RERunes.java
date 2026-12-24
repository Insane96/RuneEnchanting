package insane96mcp.runeenchanting.setup;

import insane96mcp.insanelib.network.message.ServerConfigSyncMessage;
import insane96mcp.runeenchanting.RuneEnchanting;
import insane96mcp.runeenchanting.runes.*;
import insane96mcp.runeenchanting.runes.curse.*;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RERunes {
    public static final ResourceKey<Registry<Rune>> REGISTRY_KEY = ResourceKey.createRegistryKey(RuneEnchanting.id("rune"));
    public static final Registry<Rune> REGISTRY = new RegistryBuilder<>(REGISTRY_KEY).sync(true).create();
    public static final DeferredRegister<Rune> RUNES = DeferredRegister.create(REGISTRY, RuneEnchanting.MOD_ID);

    private static final List<Map.Entry<String, Rune>> RUNE_ENTRIES = new ArrayList<>();

    // Tools
    public static final DeferredHolder<Rune, EfficiencyRune> EFFICIENCY = register("efficiency", new EfficiencyRune());
    public static final DeferredHolder<Rune, SunlitRune> SUNLIT = register("sunlit", new SunlitRune());
    public static final DeferredHolder<Rune, EarthbendRune> EARTHBEND = register("earthbend", new EarthbendRune());
    public static final DeferredHolder<Rune, SilkTouchRune> SILK_TOUCH = register("silk_touch", new SilkTouchRune());
    public static final DeferredHolder<Rune, VeiningRune> VEINING = register("veining", new VeiningRune());
    public static final DeferredHolder<Rune, ExchangeRune> EXCHANGE = register("exchange", new ExchangeRune());

    // Pickaxe + Shovel
    public static final DeferredHolder<Rune, TunnelingRune> TUNNELING = register("tunneling", new TunnelingRune());

    // Pickaxe
    public static final DeferredHolder<Rune, BlastingRune> BLASTING = register("blasting", new BlastingRune());
    public static final DeferredHolder<Rune, DwarfingRune> DWARFING = register("dwarfing", new DwarfingRune());

    // Tools, Weapons and Fishing Rods
    public static final DeferredHolder<Rune, LuckRune> LUCK = register("luck", new LuckRune());

    // Weapons
    public static final DeferredHolder<Rune, SharpnessRune> SHARPNESS = register("sharpness", new SharpnessRune());
    public static final DeferredHolder<Rune, MoonlitRune> MOONLIT = register("moonlit", new MoonlitRune());
    public static final DeferredHolder<Rune, BaneOfHissingRune> BANE_OF_HISSING = register("bane_of_hissing", new BaneOfHissingRune());
    public static final DeferredHolder<Rune, ImpalingRune> IMPALING = register("impaling", new ImpalingRune());
    public static final DeferredHolder<Rune, WaterCoolantRune> WATER_COOLANT = register("water_coolant", new WaterCoolantRune());
    public static final DeferredHolder<Rune, SmiteRune> SMITE = register("smite", new SmiteRune());
    public static final DeferredHolder<Rune, BaneOfNosesRune> BANE_OF_NOSES = register("bane_of_noses", new BaneOfNosesRune());
    public static final DeferredHolder<Rune, RageRune> RAGE = register("rage", new RageRune());
    public static final DeferredHolder<Rune, FireSurgeRune> FIRE_SURGE = register("fire_surge", new FireSurgeRune());
    public static final DeferredHolder<Rune, SwiftStrikeRune> SWIFT_STRIKE = register("swift_strike", new SwiftStrikeRune());
    public static final DeferredHolder<Rune, AirStealerRune> AIR_STEALER = register("air_stealer", new AirStealerRune());
    public static final DeferredHolder<Rune, ExplosiveRune> EXPLOSIVE = register("explosive", new ExplosiveRune());
    public static final DeferredHolder<Rune, ElectrocutionRune> ELECTROCUTION = register("electrocution", new ElectrocutionRune());
    public static final DeferredHolder<Rune, PartBreakerRune> PART_BREAKER = register("part_breaker", new PartBreakerRune());
    public static final DeferredHolder<Rune, PaddingRune> PADDING = register("padding", new PaddingRune());

    // Swords
    public static final DeferredHolder<Rune, SweepingEdgeRune> SWEEPING_EDGE = register("sweeping_edge", new SweepingEdgeRune());

    // Mace
    public static final DeferredHolder<Rune, DensityRune> DENSITY = register("density", new DensityRune());
    public static final DeferredHolder<Rune, BreachRune> BREACH = register("breach", new BreachRune());
    public static final DeferredHolder<Rune, WindBurstRune> WIND_BURST = register("wind_burst", new WindBurstRune());

    // Weapons, Bows and Crossbows
    public static final DeferredHolder<Rune, LifeStealRune> LIFE_STEAL = register("life_steal", new LifeStealRune());
    public static final DeferredHolder<Rune, TrueDamageRune> TRUE_DAMAGE = register("true_damage", new TrueDamageRune());
    public static final DeferredHolder<Rune, ExecutionerRune> EXECUTIONER = register("executioner", new ExecutionerRune());
    public static final DeferredHolder<Rune, WeakSpotRune> WEAK_SPOT = register("weak_spot", new WeakSpotRune());
    public static final DeferredHolder<Rune, FlameRune> FLAME = register("flame", new FlameRune());
    public static final DeferredHolder<Rune, KnockbackRune> KNOCKBACK = register("knockback", new KnockbackRune());

    // Bows and Crossbows
    public static final DeferredHolder<Rune, InfinityRune> INFINITY = register("infinity", new InfinityRune());
    public static final DeferredHolder<Rune, GravityDefyingRune> GRAVITY_DEFYING = register("gravity_defying", new GravityDefyingRune());
    public static final DeferredHolder<Rune, HunterRune> HUNTER = register("hunter", new HunterRune());
    public static final DeferredHolder<Rune, PiercingRune> PIERCING = register("piercing", new PiercingRune());
    public static final DeferredHolder<Rune, QuickChargeRune> QUICK_CHARGE = register("quick_charge", new QuickChargeRune());
    public static final DeferredHolder<Rune, MultishotRune> MULTISHOT = register("multishot", new MultishotRune());
    public static final DeferredHolder<Rune, SniperRune> SNIPER = register("sniper", new SniperRune());
    public static final DeferredHolder<Rune, ShatterburstRune> SHATTERBURST = register("shatterburst", new ShatterburstRune());

    // Armor
    public static final DeferredHolder<Rune, EnvironmentalProtectionRune> ENVIRONMENTAL_PROTECTION = register("environmental_protection", new EnvironmentalProtectionRune());
    public static final DeferredHolder<Rune, BlastProtectionRune> BLAST_PROTECTION = register("blast_protection", new BlastProtectionRune());
    public static final DeferredHolder<Rune, ProjectileProtectionRune> PROJECTILE_PROTECTION = register("projectile_protection", new ProjectileProtectionRune());
    public static final DeferredHolder<Rune, MeleeProtectionRune> MELEE_PROTECTION = register("melee_protection", new MeleeProtectionRune());
    public static final DeferredHolder<Rune, MagicProtectionRune> MAGIC_PROTECTION = register("magic_protection", new MagicProtectionRune());
    public static final DeferredHolder<Rune, HealthyRune> HEALTHY = register("healthy", new HealthyRune());
    public static final DeferredHolder<Rune, ThornsRune> THORNS = register("thorns", new ThornsRune());
    public static final DeferredHolder<Rune, MagneticRune> MAGNETIC = register("magnetic", new MagneticRune());

    // Helmet
    public static final DeferredHolder<Rune, RespirationRune> RESPIRATION = register("respiration", new RespirationRune());
    public static final DeferredHolder<Rune, AquaAffinityRune> AQUA_AFFINITY = register("aqua_affinity", new AquaAffinityRune());
    public static final DeferredHolder<Rune, EnlightenedRune> ENLIGHTENED = register("enlightened", new EnlightenedRune());
    public static final DeferredHolder<Rune, SmokescreenRune> SMOKESCREEN = register("smokescreen", new SmokescreenRune());
    public static final DeferredHolder<Rune, VibrationDetectionRune> VIBRATION_DETECTION = register("vibration_detection", new VibrationDetectionRune());

    // Chestplate
    public static final DeferredHolder<Rune, AirAffinityRune> AIR_AFFINITY = register("air_affinity", new AirAffinityRune());
    public static final DeferredHolder<Rune, VindicationRune> VINDICATION = register("vindication", new VindicationRune());
    public static final DeferredHolder<Rune, RecoveryRune> RECOVERY = register("recovery", new RecoveryRune());
    public static final DeferredHolder<Rune, IFramedRune> I_FRAMED = register("i_framed", new IFramedRune());
    public static final DeferredHolder<Rune, FireGuardianRune> FIRE_GUARDIAN = register("fire_guardian", new FireGuardianRune());
    public static final DeferredHolder<Rune, AbsorbingRune> ABSORBING = register("absorbing", new AbsorbingRune());

    // Leggings
    public static final DeferredHolder<Rune, SwiftSneakRune> SWIFT_SNEAK = register("swift_sneak", new SwiftSneakRune());
    public static final DeferredHolder<Rune, StepUpRune> STEP_UP = register("step_up", new StepUpRune());
    public static final DeferredHolder<Rune, ZippyRune> ZIPPY = register("zippy", new ZippyRune());
    public static final DeferredHolder<Rune, SprintPactRune> SPRINT_PACT = register("sprint_pact", new SprintPactRune());
    public static final DeferredHolder<Rune, ChargedJumpRune> CHARGED_JUMP = register("charged_jump", new ChargedJumpRune());
    public static final DeferredHolder<Rune, RetreatRune> RETREAT = register("retreat", new RetreatRune());
    public static final DeferredHolder<Rune, SprintyRune> SPRINTY = register("sprinty", new SprintyRune());

    // Boots
    public static final DeferredHolder<Rune, FeatherFallingRune> FEATHER_FALLING = register("feather_falling", new FeatherFallingRune());
    public static final DeferredHolder<Rune, DepthStriderRune> DEPTH_STRIDER = register("depth_strider", new DepthStriderRune());
    public static final DeferredHolder<Rune, FrostWalkerRune> FROST_WALKER = register("frost_walker", new FrostWalkerRune());
    public static final DeferredHolder<Rune, SoulSpeedRune> SOUL_SPEED = register("soul_speed", new SoulSpeedRune());
    public static final DeferredHolder<Rune, HoppyRune> HOPPY = register("hoppy", new HoppyRune());
    public static final DeferredHolder<Rune, DoubleJumpRune> DOUBLE_JUMP = register("double_jump", new DoubleJumpRune());
    public static final DeferredHolder<Rune, SteadyFallRune> STEADY_FALL = register("steady_fall", new SteadyFallRune());

    // Trident
    public static final DeferredHolder<Rune, ChannelingRune> CHANNELING = register("channeling", new ChannelingRune());
    public static final DeferredHolder<Rune, LoyaltyRune> LOYALTY = register("loyalty", new LoyaltyRune());
    public static final DeferredHolder<Rune, RiptideRune> RIPTIDE = register("riptide", new RiptideRune());

    // Fishing Rods
    public static final DeferredHolder<Rune, LureRune> LURE = register("lure", new LureRune());
    public static final DeferredHolder<Rune, JuicyBaitRune> JUICY_BAIT = register("juicy_bait", new JuicyBaitRune());
    public static final DeferredHolder<Rune, PullerRune> PULLER = register("puller", new PullerRune());

    // Tools and Weapons
    public static final DeferredHolder<Rune, AdrenalineRune> ADRENALINE = register("adrenaline", new AdrenalineRune());
    public static final DeferredHolder<Rune, MomentumRune> MOMENTUM = register("momentum", new MomentumRune());

    // Tools, Weapons, Trident, Bow, Crossbow and Shears
    public static final DeferredHolder<Rune, TelekinesisRune> TELEKINESIS = register("telekinesis", new TelekinesisRune());

    // Tools, Weapons and Chestplate
    public static final DeferredHolder<Rune, ReachRune> REACH = register("reach", new ReachRune());

    // All durability items
    public static final DeferredHolder<Rune, EnduringRune> ENDURING = register("enduring", new EnduringRune());
    public static final DeferredHolder<Rune, LapisFueledRune> LAPIS_FUELED = register("lapis_fueled", new LapisFueledRune());
    public static final DeferredHolder<Rune, BloodFueledRune> BLOOD_FUELED = register("blood_fueled", new BloodFueledRune());
    public static final DeferredHolder<Rune, SoulboundRune> SOULBOUND = register("soulbound", new SoulboundRune());

    // Curse
    public static final DeferredHolder<Rune, CurseOfBindingRune> CURSE_OF_BINDING = register("curse_of_binding", new CurseOfBindingRune());
    public static final DeferredHolder<Rune, CurseOfVanishingRune> CURSE_OF_VANISHING = register("curse_of_vanishing", new CurseOfVanishingRune());
    public static final DeferredHolder<Rune, CurseOfBloodPactRune> CURSE_OF_BLOOD_PACT = register("curse_of_blood_pact", new CurseOfBloodPactRune());
    public static final DeferredHolder<Rune, CurseOfSlowSwingRune> CURSE_OF_SLOW_SWING = register("curse_of_slow_swing", new CurseOfSlowSwingRune());
    public static final DeferredHolder<Rune, CurseOfShortArmRune> CURSE_OF_SHORT_ARM = register("curse_of_short_arm", new CurseOfShortArmRune());
    public static final DeferredHolder<Rune, CurseOfUnhurriedRune> CURSE_OF_UNHURRIED = register("curse_of_unhurried", new CurseOfUnhurriedRune());
    public static final DeferredHolder<Rune, CurseOfFragilityRune> CURSE_OF_FRAGILITY = register("curse_of_fragility", new CurseOfFragilityRune());
    public static final DeferredHolder<Rune, CurseOfEnderRune> CURSE_OF_ENDER = register("curse_of_ender", new CurseOfEnderRune());
    public static final DeferredHolder<Rune, CurseOfSteelFallRune> CURSE_OF_STEEL_FALL = register("curse_of_steel_fall", new CurseOfSteelFallRune());
    public static final DeferredHolder<Rune, CurseOfTheVoidRune> CURSE_OF_THE_VOID = register("curse_of_the_void", new CurseOfTheVoidRune());
    public static final DeferredHolder<Rune, CurseOfSlowChargeRune> CURSE_OF_SLOW_CHARGE = register("curse_of_slow_charge", new CurseOfSlowChargeRune());
    public static final DeferredHolder<Rune, CurseOfHopRune> CURSE_OF_HOP = register("curse_of_hop", new CurseOfHopRune());
    public static final DeferredHolder<Rune, CurseOfObscurityRune> CURSE_OF_OBSCURITY = register("curse_of_obscurity", new CurseOfObscurityRune());
    public static final DeferredHolder<Rune, CurseOfFrenzyRune> CURSE_OF_FRENZY = register("curse_of_frenzy", new CurseOfFrenzyRune());
    public static final DeferredHolder<Rune, CurseOfUnstableMotionRune> CURSE_OF_UNSTABLE_MOTION = register("curse_of_unstable_motion", new CurseOfUnstableMotionRune());
    public static final DeferredHolder<Rune, CurseOfStaticChargeRune> CURSE_OF_STATIC_CHARGE = register("curse_of_static_charge", new CurseOfStaticChargeRune());
    public static final DeferredHolder<Rune, CurseOfExplosionRune> CURSE_OF_EXPLOSION = register("curse_of_explosion", new CurseOfExplosionRune());
    public static final DeferredHolder<Rune, CurseOfCorrosionRune> CURSE_OF_CORROSION = register("curse_of_corrosion", new CurseOfCorrosionRune());
    public static final DeferredHolder<Rune, CurseOfUndeadRune> CURSE_OF_UNDEAD = register("curse_of_undead", new CurseOfUndeadRune());
    public static final DeferredHolder<Rune, CurseOfInaccuracyRune> CURSE_OF_INACCURACY = register("curse_of_inaccuracy", new CurseOfInaccuracyRune());
    public static final DeferredHolder<Rune, CurseOfSlipperinessRune> CURSE_OF_SLIPPERINESS = register("curse_of_slipperiness", new CurseOfSlipperinessRune());
    public static final DeferredHolder<Rune, CurseOfExposureRune> CURSE_OF_EXPOSURE = register("curse_of_exposure", new CurseOfExposureRune());

    static {
        //Power has been merged into Sharpness, items with Power are loaded with Sharpness
        RUNES.addAlias(RuneEnchanting.id("power"), RuneEnchanting.id("sharpness"));
        //Atmospheric has been split into Sunlit and Moonlit, items with Atmospheric are loaded with Sunlit
        RUNES.addAlias(RuneEnchanting.id("atmospheric"), RuneEnchanting.id("sunlit"));
        //Curse of Inefficiency and Curse of Slow Strike have been merged into Curse of Slow Swing
        RUNES.addAlias(RuneEnchanting.id("curse_of_inefficiency"), RuneEnchanting.id("curse_of_slow_swing"));
        RUNES.addAlias(RuneEnchanting.id("curse_of_slow_strike"), RuneEnchanting.id("curse_of_slow_swing"));
        //Protection has been replaced by Environmental Protection, items with Protection are loaded with Environmental Protection
        RUNES.addAlias(RuneEnchanting.id("protection"), RuneEnchanting.id("environmental_protection"));
        //Fire Protection has been merged into Environmental Protection, items with Fire Protection are loaded with Environmental Protection (duplicates are inactive, see RuneHelper.isDuplicate)
        RUNES.addAlias(RuneEnchanting.id("fire_protection"), RuneEnchanting.id("environmental_protection"));
        //Invulnerability has been renamed to I-Framed, items with Invulnerability are loaded with I-Framed
        RUNES.addAlias(RuneEnchanting.id("invulnerability"), RuneEnchanting.id("i_framed"));
    }

    private static <T extends Rune> DeferredHolder<Rune, T> register(String id, T instance) {
        RUNE_ENTRIES.add(Map.entry(id, instance));
        return RUNES.register(id, () -> instance);
    }

    public static void registerRegistry(NewRegistryEvent event) {
        event.register(RERunes.REGISTRY);
    }

    public static void registerConfigs(IEventBus modEventBus, ModContainer modContainer) {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        for (var entry : RUNE_ENTRIES) {
            builder.push(entry.getKey());
            entry.getValue().loadConfig(builder);
            builder.pop();
        }
        ModConfigSpec runeSpec = builder.build();
        modContainer.registerConfig(ModConfig.Type.SERVER, runeSpec, RuneEnchanting.MOD_ID + "/runes.toml");
        modEventBus.addListener((ModConfigEvent event) -> {
            // SERVER configs get unloaded when the server stops; the values can no longer be read, so the last ones read are kept
            if (event.getConfig().getSpec() != runeSpec
                    || event instanceof ModConfigEvent.Unloading)
                return;
            for (var entry : RUNE_ENTRIES)
                entry.getValue().readConfig();
            if (event instanceof ModConfigEvent.Reloading)
                syncToClients(event.getConfig());
        });
    }

    /**
     * NeoForge syncs SERVER configs only on login, so when the server reloads the file the config is sent again to clients
     */
    private static void syncToClients(ModConfig modConfig) {
        // Null on clients, that receive the synced config with a Reloading event too
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null)
            return;
        // Reloading is fired from the config file watcher thread
        server.execute(() -> ServerConfigSyncMessage.syncToAll(modConfig, server));
    }
}
