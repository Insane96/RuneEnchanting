package insane96mcp.runeenchanting;

import com.mojang.logging.LogUtils;
import insane96mcp.insanelib.core.feature.Module;
import insane96mcp.insanelib.module.base.items.ItemComponentsReloadListener;
import insane96mcp.insanelib.setup.ILModConfig;
import insane96mcp.insanelib.util.KillCredit;
import insane96mcp.runeenchanting.compat.StaminaCompat;
import insane96mcp.runeenchanting.data.EnchantmentToRuneReloadListener;
import insane96mcp.runeenchanting.data.provider.*;
import insane96mcp.runeenchanting.network.NetworkHandler;
import insane96mcp.runeenchanting.setup.*;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import org.slf4j.Logger;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@Mod(RuneEnchanting.MOD_ID)
public class RuneEnchanting {
    public static final String MOD_ID = "runeenchanting";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final String MAIN_MODULE = MOD_ID + ":main";

    public static ILModConfig CONFIG;
    public static ILModConfig COMMON_CONFIG;
    public static ILModConfig CLIENT_CONFIG;
    public static final String CONFIG_FOLDER = "config/" + MOD_ID;

    public static final DecimalFormat ONE_DECIMAL_FORMATTER = Util.make(new DecimalFormat("#.#"), fmt -> fmt.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT)));
    public static final DecimalFormat NO_DECIMAL_FORMATTER = Util.make(new DecimalFormat("#"), fmt -> fmt.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT)));

    public RuneEnchanting(IEventBus modEventBus, ModContainer modContainer) {
        // The module must be created before the configs loading its features
        Module.Builder.create(ResourceLocation.parse(MAIN_MODULE), "Rune Enchanting", ModConfig.Type.SERVER, modEventBus)
                .canBeDisabled(false)
                .build();
        CONFIG = new ILModConfig(MOD_ID, ModConfig.Type.SERVER, modEventBus, RuneEnchanting.class.getClassLoader());
        modContainer.registerConfig(ModConfig.Type.SERVER, CONFIG.spec, MOD_ID + "/main.toml");
        COMMON_CONFIG = new ILModConfig(MOD_ID, ModConfig.Type.COMMON, modEventBus, RuneEnchanting.class.getClassLoader());
        modContainer.registerConfig(ModConfig.Type.COMMON, COMMON_CONFIG.spec, MOD_ID + "/common.toml");
        CLIENT_CONFIG = new ILModConfig(MOD_ID, ModConfig.Type.CLIENT, modEventBus, RuneEnchanting.class.getClassLoader());
        modContainer.registerConfig(ModConfig.Type.CLIENT, CLIENT_CONFIG.spec, MOD_ID + "/client.toml");
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(RERunes::registerRegistry);
        NeoForge.EVENT_BUS.addListener(this::onAddReloadListeners);
        modEventBus.addListener(RuneEnchanting::gatherData);
        modEventBus.addListener(NetworkHandler::register);
        RERunes.RUNES.register(modEventBus);
        RERunes.registerConfigs(modEventBus, modContainer);
        REAttachments.REGISTRY.register(modEventBus);
        REDataComponents.REGISTRY.register(modEventBus);
        REBlocks.REGISTRY.register(modEventBus);
        REBlockEntities.REGISTRY.register(modEventBus);
        REEntityTypes.REGISTRY.register(modEventBus);
        REMobEffects.REGISTRY.register(modEventBus);
        RESoundEvents.REGISTRY.register(modEventBus);
        REItems.REGISTRY.register(modEventBus);
        REMenus.REGISTRY.register(modEventBus);
        RELootModifiers.REGISTRY.register(modEventBus);
        RELootFunctions.REGISTRY.register(modEventBus);
        RERecipes.REGISTRY.register(modEventBus);
        RECriteriaTriggers.REGISTRY.register(modEventBus);
        StaminaCompat.init();
        // Drops (Looting included, which Luck mimics) depend on the weapon that killed the entity instead of what the killer is holding
        KillCredit.enable();
        ItemComponentsReloadListener.PROGRAMMATIC_PROVIDERS.add(RuneFeature::addDefaultSockets);
        if (FMLLoader.getDist().isClient()) {
            modEventBus.addListener(ClientSetup::onClientSetup);
            modEventBus.addListener(ClientSetup::onBuildCreativeModeTabContents);
            modEventBus.addListener(ClientSetup::onRegisterItemDecorations);
            modEventBus.addListener(ClientSetup::onRegisterClientTooltipComponentFactories);
            modEventBus.addListener(ClientSetup::onRegisterMenuScreens);
            modEventBus.addListener(ClientSetup::onRegisterEntityRenderers);
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static String lang(String path) {
        return MOD_ID + "." + path;
    }

    public static MutableComponent translatableLang(String path) {
        return Component.translatable(lang(path));
    }

    private void commonSetup(FMLCommonSetupEvent event) {
    }

    private void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(EnchantmentToRuneReloadListener.INSTANCE);
    }

    public static void gatherData(GatherDataEvent event) {
        event.createDatapackRegistryObjects(new RegistrySetBuilder().add(Registries.DAMAGE_TYPE, REDamageTypeProvider::bootstrap));
        PackOutput output = event.getGenerator().getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        BlockTagsProvider blockTagsProvider = new REBlockTagProvider(output, lookupProvider, MOD_ID, existingFileHelper);
        event.getGenerator().addProvider(event.includeServer(), blockTagsProvider);
        event.getGenerator().addProvider(event.includeServer(),
                new REItemTagProvider(output, lookupProvider, blockTagsProvider.contentsGetter(), MOD_ID, existingFileHelper));
        event.getGenerator().addProvider(event.includeServer(),
                new REEntityTypeTagProvider(output, lookupProvider, MOD_ID, existingFileHelper));
        event.getGenerator().addProvider(event.includeServer(),
                new REEnchantmentTagProvider(output, lookupProvider, MOD_ID, existingFileHelper));
        event.getGenerator().addProvider(event.includeServer(),
                new REDamageTypeTagProvider(output, lookupProvider, MOD_ID, existingFileHelper));
        event.getGenerator().addProvider(event.includeServer(),
                new RERuneTagProvider(output, lookupProvider, MOD_ID, existingFileHelper));
        event.getGenerator().addProvider(event.includeServer(),
                new REGlobalLootModifierProvider(output, lookupProvider));
        event.getGenerator().addProvider(event.includeServer(),
                new RERecipeProvider(output, lookupProvider));
        event.getGenerator().addProvider(event.includeServer(),
                new LootTableProvider(output, Set.of(), List.of(new LootTableProvider.SubProviderEntry(REBlockLootProvider::new, LootContextParamSets.BLOCK)), lookupProvider));
        event.getGenerator().addProvider(event.includeClient(),
                new RELanguageProvider(output));
        event.getGenerator().addProvider(event.includeClient(),
                new RESoundDefinitionsProvider(output, existingFileHelper));
    }

    public static EquipmentSlot getEquipmentSlotForItem(ItemStack stack) {
        final EquipmentSlot slot = stack.getEquipmentSlot();
        if (slot != null) return slot; // FORGE: Allow modders to set a non-default equipment slot for a stack; e.g. a non-armor chestplate-slot item
        Equipable equipable = Equipable.get(stack);
        if (equipable != null)
            return equipable.getEquipmentSlot();

        return EquipmentSlot.MAINHAND;
    }
}
