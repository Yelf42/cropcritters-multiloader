package com.yelf42.cropcritters.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import folk.sisby.kaleido.api.WrappedConfig;
import folk.sisby.kaleido.lib.quiltconfig.api.annotations.Comment;
import folk.sisby.kaleido.lib.quiltconfig.api.annotations.FloatRange;
import folk.sisby.kaleido.lib.quiltconfig.api.annotations.IntegerRange;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class CropCrittersConfig extends WrappedConfig {

    @Comment("Base chance for a crop to become a weed:")
    @Comment("Note: To fully disable weeds, monoculturePenalize must also be false")
    @IntegerRange(min=0, max=100)
    public int regularWeedChance = 2;
    @IntegerRange(min=0, max=100)
    public int netherWeedChance = 3;

    @Comment("")
    @Comment("Should monocultures have increased weed chances")
    public boolean monoculturePenalize = true;

    @Comment("")
    @Comment("Should crops degrade farmland?")
    @Comment("Note: This will make some critters default behaviour useless for farming")
    public boolean degradeFarmland = true;

    @Comment("")
    @Comment("Should crops be plantable like other plants?")
    @Comment("Note: This only affects player agency (ie placing and Seedballs), farmland degradation is unaffected by this")
    public boolean strictCropPlacement = false;

    @Comment("")
    @Comment("Should bonemealing trigger crop farmland degradation/weed growth?")
    @Comment("Note: Uses degradeFarmland and the weed chances from above directly")
    @Comment("Note: Designed primarily to catch blocks that use performBonemeal to grow crops")
    @Comment("Note: Off by default, but recommended for more challenge (it's more mild than you'd think)")
    public boolean bonemealTriggersGrowthEffects = false;

    @Comment("")
    @Comment("-------------------------------")
    @Comment("")
    @Comment("Base LostSoul drop chance:")
    @IntegerRange(min=0, max=100)
    public int lostSoulDropChance = 6;

    @Comment("")
    @Comment("-------------------------------")
    @Comment("")
    @Comment("Mazewood spread amount:")
    @Comment("Note: Be careful lol")
    @IntegerRange(min=1, max=128)
    public int mazewoodSpread = 4;

    @Comment("")
    @Comment("-------------------------------")
    @Comment("")
    @Comment("Base chance for a critter to spawn when a crop matures:")
    @IntegerRange(min=0, max=100)
    public int critterSpawnChance = 8;

    @Comment("")
    @Comment("-------------------------------")
    @Comment("")
    @Comment("Critter work speed multiplier:")
    @Comment("Note: To make critters work faster, make this number smaller")
    @FloatRange(min=0.1, max=10.0)
    public double critterWorkSpeedMultiplier = 1.0;

    @Comment("")
    @Comment("-------------------------------")
    @Comment("")
    @Comment("Biome modifications:")
    @Comment("Note: StrangleFern is disabled by default because it was too evil for me")
    public boolean deadCoralGeneration = true;
    public boolean soulRoseHintGeneration = true;
    public boolean thornweedGeneration = true;
    public boolean waftgrassGeneration = true;
    public boolean spiteweedGeneration = true;
    public boolean strangleFernGeneration = false;
    public boolean puffbombGeneration = true;
    public boolean liverwortGeneration = true;

    @Comment("")
    @Comment("Drier farmland:")
    @Comment("Biomes without precipitation (ie deserts) cause farmland to dry out more easily")
    @Comment("This results in water only irrigating farmland up to 2 blocks away instead of 4")
    public boolean drierFarmland = true;

    @Comment("")
    @Comment("Snowfall affects farming:")
    @Comment("Farmland exposed to snowfall without adequate light can be covered by snow")
    @Comment("Any crop on the farmland will be broken")
    public boolean snowImpact = true;

    @Comment("")
    @Comment("-------------------------------")
    @Comment("")
    @Comment("Percentage for a crop to skip a random tick when near a copper SoulRose:")
    @IntegerRange(min=0, max=100)
    public int copperSoulRoseSlowdown = 25;

    @Comment("")
    @Comment("-------------------------------")
    @Comment("")
    @Comment("Display time until critter will work when a debug screen is active:")
    @Comment("This will appear above the critters head when using F3, F3+G, F3+B, etc")
    public boolean displayTimeTillWorkInDebug = false;



    // Farm block mappings:
    public record BlockToBlockMapping(ResourceLocation from, ResourceLocation to) {
        public static final Codec<CropCrittersConfig.BlockToBlockMapping> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        ResourceLocation.CODEC.fieldOf("from").forGetter(CropCrittersConfig.BlockToBlockMapping::from),
                        ResourceLocation.CODEC.fieldOf("to").forGetter(CropCrittersConfig.BlockToBlockMapping::to)
                ).apply(instance, CropCrittersConfig.BlockToBlockMapping::new)
        );
    }

    public record BlockToBlockMappingFile(List<CropCrittersConfig.BlockToBlockMapping> mappings) {
        public static final Codec<CropCrittersConfig.BlockToBlockMappingFile> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        CropCrittersConfig.BlockToBlockMapping.CODEC.listOf().fieldOf("mappings").forGetter(CropCrittersConfig.BlockToBlockMappingFile::mappings)
                ).apply(instance, CropCrittersConfig.BlockToBlockMappingFile::new)
        );
    }

    public record BlockToBlockListMapping(ResourceLocation from, List<ResourceLocation> to) {
        public static final Codec<CropCrittersConfig.BlockToBlockListMapping> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        ResourceLocation.CODEC.fieldOf("from").forGetter(CropCrittersConfig.BlockToBlockListMapping::from),
                        ResourceLocation.CODEC.listOf().fieldOf("to").forGetter(CropCrittersConfig.BlockToBlockListMapping::to)
                ).apply(instance, CropCrittersConfig.BlockToBlockListMapping::new)
        );
    }
    public record BlockToBlockListMappingFile(List<CropCrittersConfig.BlockToBlockListMapping> mappings) {
        public static final Codec<CropCrittersConfig.BlockToBlockListMappingFile> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        CropCrittersConfig.BlockToBlockListMapping.CODEC.listOf().fieldOf("mappings").forGetter(CropCrittersConfig.BlockToBlockListMappingFile::mappings)
                ).apply(instance, CropCrittersConfig.BlockToBlockListMappingFile::new)
        );
    }
}