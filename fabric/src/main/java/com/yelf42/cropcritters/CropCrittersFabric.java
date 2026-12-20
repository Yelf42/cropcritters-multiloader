package com.yelf42.cropcritters;

import com.yelf42.cropcritters.area_affectors.AffectorPositions;
import com.yelf42.cropcritters.area_affectors.TypedBlockArea;
import com.yelf42.cropcritters.config.FarmlandDegradationMapping;
import com.yelf42.cropcritters.config.TillingBlockMapping;
import com.yelf42.cropcritters.entity.*;
import com.yelf42.cropcritters.platform.FabricPlatformHelper;
import com.yelf42.cropcritters.registry.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.commands.Commands;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.decoration.PaintingVariant;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class CropCrittersFabric implements ModInitializer {

    public static final PaintingVariant RITUAL = Registry.register(
            BuiltInRegistries.PAINTING_VARIANT,
            CropCritters.identifier("ritual"),
            new PaintingVariant(16, 32)
    );

    @Override
    public void onInitialize() {

        CropCritters.init();

        bind(BuiltInRegistries.MOB_EFFECT, ModEffects::register);

        bind(BuiltInRegistries.PARTICLE_TYPE, ModParticles::register);

        bind(BuiltInRegistries.BLOCK, ModBlocks::registerBlocks);
        bind(BuiltInRegistries.ITEM, ModBlocks::registerItems);

        bind(BuiltInRegistries.BLOCK_ENTITY_TYPE, ModBlockEntities::register);

        bind(BuiltInRegistries.ITEM, ModItems::register);
        bind(BuiltInRegistries.CREATIVE_MODE_TAB, ModItems::registerTabs);
        bind(BuiltInRegistries.RECIPE_SERIALIZER, ModItems::registerRecipes);

        bind(BuiltInRegistries.FEATURE, ModFeatures::registerFeatures);

        bind(BuiltInRegistries.ENTITY_TYPE, ModEntities::register);
        registerEntityAttributes();

        ModDispenserBehaviours.registerDispenserBehavior();
        ModDispenserBehaviours.runDispenserRegistration();

        BiomeModifiers.register();

        FabricPlatformHelper.registerPackets();

        registerCompostable();
        registerFuel();

        registerOnReloadMappings();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("test_soul_rose")
                    .requires(source -> source.hasPermission(4))
                    .executes(context -> {
                        context.getSource().sendSuccess(() -> {
                            if (context.getSource().getPlayer() == null) return Component.literal("TestSoulRose: Player calls only");
                            AffectorPositions affectorPositions = CropCritters.getAffectorPositions(context.getSource().getLevel());
                            Collection<? extends TypedBlockArea> affectorsInSection = affectorPositions.getAffectorsInSection(context.getSource().getPlayer().getOnPos());
                            return Component.literal(affectorsInSection.stream().map(typedArea -> "Type: " + typedArea.type()).collect(Collectors.joining("\n")));
                        }, false);
                        return 1;
                    })
            );
        });
    }

    public static <T> void bind(Registry<T> registry, Consumer<BiConsumer<T, ResourceLocation>> source) {
        source.accept((t, rl) -> Registry.register(registry, rl, t));
    }

    private void registerEntityAttributes() {
        FabricDefaultAttributeRegistry.register(ModEntities.WHEAT_CRITTER, WheatCritterEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.MELON_CRITTER, MelonCritterEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.PUMPKIN_CRITTER, PumpkinCritterEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.POTATO_CRITTER, PotatoCritterEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.CARROT_CRITTER, CarrotCritterEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.BEETROOT_CRITTER, BeetrootCritterEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.NETHER_WART_CRITTER, NetherWartCritterEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.POISONOUS_POTATO_CRITTER, PoisonousPotatoCritterEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.TORCHFLOWER_CRITTER, TorchflowerCritterEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.PITCHER_CRITTER, PitcherCritterEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.COCOA_CRITTER, CocoaCritterEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.GLOW_BERRY_CRITTER, GlowBerryCritterEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.SWEET_BERRY_CRITTER, SweetBerryCritterEntity.createAttributes());
    }

    private void registerCompostable() {
        CompostingChanceRegistry.INSTANCE.add(ModItems.STRANGE_FERTILIZER, 1.0f);
        CompostingChanceRegistry.INSTANCE.add(ModItems.SEED_BALL, 0.8f);
        CompostingChanceRegistry.INSTANCE.add(ModItems.SEED_BAR, 0.8f);
        CompostingChanceRegistry.INSTANCE.add(ModItems.PUFFBOMB_SLICE, 0.4f);

        CompostingChanceRegistry.INSTANCE.add(ModBlocks.MAZEWOOD.asItem(), 0.8f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.PUFFBOMB_MUSHROOM.asItem(), 0.65f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.PUFFBOMB_MUSHROOM_BLOCK.asItem(), 0.65f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.BONE_TRAP.asItem(), 0.6f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.MAZEWOOD_SAPLING.asItem(), 0.4f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.CRAWL_THISTLE.asItem(), 0.3f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.CRIMSON_THORNWEED.asItem(), 0.2f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.STRANGLE_FERN.asItem(), 0.2f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.POPPER_PLANT.asItem(), 0.2f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.LIVERWORT.asItem(), 0.2f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.WAFTGRASS.asItem(), 0.2f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.WITHERING_SPITEWEED.asItem(), 0f);
    }

    private void registerFuel() {
        FuelRegistry.INSTANCE.add(ModItems.LOST_SOUL, 80 * 20);
    }

    private void registerOnReloadMappings() {
        registerReloadListener(CropCritters.identifier("block_mappings/carrot_tilling"), TillingBlockMapping.CARROT_INSTANCE);
        registerReloadListener(CropCritters.identifier("block_mappings/harrowing"), TillingBlockMapping.HARROWING_INSTANCE);
        registerReloadListener(CropCritters.identifier("block_mappings/farmland_degradation"), FarmlandDegradationMapping.INSTANCE);
    }

    private void registerReloadListener(ResourceLocation id, SimpleJsonResourceReloadListener listener) {
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(
                new IdentifiableResourceReloadListener() {
                    @Override
                    public ResourceLocation getFabricId() {
                        return id;
                    }

                    @Override
                    public CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager manager,
                                                          ProfilerFiller prepProfiler, ProfilerFiller applyProfiler,
                                                          Executor prepExec, Executor applyExec) {
                        return listener.reload(barrier, manager, prepProfiler, applyProfiler, prepExec, applyExec);
                    }
                }
        );
    }
}
