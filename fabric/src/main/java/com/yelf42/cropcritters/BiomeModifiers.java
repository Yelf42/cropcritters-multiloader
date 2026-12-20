package com.yelf42.cropcritters;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;

public class BiomeModifiers {

    public static void register() {
        CropCritters.LOGGER.info("Starting biome changes for " + CropCritters.MOD_ID);
        if (CropCritters.CONFIG.deadCoralGeneration) {
            BiomeModifications.addFeature(
                    BiomeSelectors.tag(BiomeTags.IS_BEACH),
                    GenerationStep.Decoration.UNDERGROUND_ORES,
                    ResourceKey.create(Registries.PLACED_FEATURE,  CropCritters.identifier("dead_coral_shelf"))
            );
        }
        if (CropCritters.CONFIG.thornweedGeneration) {
            BiomeModifications.addFeature(
                    BiomeSelectors.includeByKey(Biomes.CRIMSON_FOREST),
                    GenerationStep.Decoration.VEGETAL_DECORATION,
                    ResourceKey.create(Registries.PLACED_FEATURE, CropCritters.identifier("crimson_thornweed"))
            );
        }
        if (CropCritters.CONFIG.waftgrassGeneration) {
            BiomeModifications.addFeature(
                    BiomeSelectors.includeByKey(Biomes.WARPED_FOREST),
                    GenerationStep.Decoration.VEGETAL_DECORATION,
                    ResourceKey.create(Registries.PLACED_FEATURE, CropCritters.identifier("waftgrass"))
            );
        }
        if (CropCritters.CONFIG.spiteweedGeneration) {
            BiomeModifications.addFeature(
                    BiomeSelectors.includeByKey(Biomes.SOUL_SAND_VALLEY),
                    GenerationStep.Decoration.SURFACE_STRUCTURES,
                    ResourceKey.create(Registries.PLACED_FEATURE, CropCritters.identifier("withering_spiteweed"))
            );
        }
        if (CropCritters.CONFIG.strangleFernGeneration) {
            BiomeModifications.addFeature(
                    BiomeSelectors.includeByKey(Biomes.SWAMP),
                    GenerationStep.Decoration.VEGETAL_DECORATION,
                    ResourceKey.create(Registries.PLACED_FEATURE, CropCritters.identifier("strangle_fern"))
            );
        }
        if (CropCritters.CONFIG.liverwortGeneration) {
            BiomeModifications.addFeature(
                    BiomeSelectors.includeByKey(Biomes.SWAMP),
                    GenerationStep.Decoration.VEGETAL_DECORATION,
                    ResourceKey.create(Registries.PLACED_FEATURE, CropCritters.identifier("liverwort"))
            );
        }
        if (CropCritters.CONFIG.puffbombGeneration) {
            BiomeModifications.addFeature(
                    BiomeSelectors.includeByKey(Biomes.PLAINS),
                    GenerationStep.Decoration.VEGETAL_DECORATION,
                    ResourceKey.create(Registries.PLACED_FEATURE, CropCritters.identifier("plains_puffbomb_blob"))
            );
        }
        if (CropCritters.CONFIG.soulRoseHintGeneration) {
            BiomeModifications.addFeature(
                    BiomeSelectors.includeByKey(Biomes.SOUL_SAND_VALLEY),
                    GenerationStep.Decoration.VEGETAL_DECORATION,
                    ResourceKey.create(Registries.PLACED_FEATURE, CropCritters.identifier("soul_rose_hint"))
            );
        }
    }
}
