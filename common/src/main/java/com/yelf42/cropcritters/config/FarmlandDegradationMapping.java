package com.yelf42.cropcritters.config;

import com.yelf42.cropcritters.CropCritters;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.attribute.EnvironmentAttributeReader;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.*;

public class FarmlandDegradationMapping extends SimpleJsonResourceReloadListener<CropCrittersConfig.BlockToBlockListMappingFile> {


    public static final FarmlandDegradationMapping INSTANCE = new FarmlandDegradationMapping();

    private static final Random random = new Random();

    // Storage
    private final Map<Identifier, List<Identifier>> blockToBlockList = new HashMap<>();

    public FarmlandDegradationMapping() {
        super(CropCrittersConfig.BlockToBlockListMappingFile.CODEC, FileToIdConverter.json("block_mappings/farmland_degradation"));
    }

    @Override
    protected void apply(Map<Identifier, CropCrittersConfig.BlockToBlockListMappingFile> jsons, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        blockToBlockList.clear();

        for (CropCrittersConfig.BlockToBlockListMappingFile file : jsons.values()) {
            for (CropCrittersConfig.BlockToBlockListMapping mapping : file.mappings()) {
                if (!BuiltInRegistries.BLOCK.containsKey(mapping.from())) {
                    CropCritters.LOGGER.debug("Skipping mapping - block not found: {}", mapping.from());
                    continue;
                }

                List<Identifier> mappedTo = new ArrayList<>();
                for (Identifier id : mapping.to()) {
                    if (!BuiltInRegistries.BLOCK.containsKey(id)) {
                        CropCritters.LOGGER.debug("Skipping mapping - block not found: {}", id);
                        continue;
                    }
                    mappedTo.add(id);
                }

                if (!mappedTo.isEmpty()) {
                    blockToBlockList.put(mapping.from(), mappedTo);
                }
            }
        }
    }


    public Optional<BlockState> getFarmlandDegradationMapping(BlockState blockState) {
        Identifier blockId = BuiltInRegistries.BLOCK.getKey(blockState.getBlock());

        List<Identifier> list = blockToBlockList.get(blockId);
        if (list == null || list.isEmpty()) return Optional.empty();

        Block mappedBlock = BuiltInRegistries.BLOCK.get(list.get(random.nextInt(list.size())))
                .map(Holder.Reference::value)
                .orElse(null);

        if (mappedBlock == null) return Optional.empty();

        BlockState mappedState = mappedBlock.defaultBlockState();
        return Optional.of(mappedState);
    }

    public boolean growingMedium(BlockState blockState) {
        Identifier blockId = BuiltInRegistries.BLOCK.getKey(blockState.getBlock());

        return blockToBlockList.containsKey(blockId) || blockState.getBlock() instanceof FarmlandBlock;
    }

    public static boolean canSurviveOn(BlockState cropState, LevelReader level, BlockPos cropPos, BlockState degradedSoil) {
        if (cropState == null || cropState.isAir() || degradedSoil == null) {
            return false;
        }
        return cropState.canSurvive(new SoilOverrideLevelReader(level, cropPos.below(), degradedSoil), cropPos);
    }

    private static final class SoilOverrideLevelReader implements LevelReader {
        private final LevelReader delegate;
        private final BlockPos overridePos;
        private final BlockState overrideState;

        private SoilOverrideLevelReader(LevelReader delegate, BlockPos overridePos, BlockState overrideState) {
            this.delegate = delegate;
            this.overridePos = overridePos.immutable();
            this.overrideState = overrideState;
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            return pos.equals(this.overridePos) ? this.overrideState : this.delegate.getBlockState(pos);
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return pos.equals(this.overridePos) ? this.overrideState.getFluidState() : this.delegate.getFluidState(pos);
        }

        @Override
        public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
            if (pos.equals(this.overridePos)) {
                return this.overrideState.hasBlockEntity() && this.delegate.getBlockState(pos).is(this.overrideState.getBlock())
                        ? this.delegate.getBlockEntity(pos)
                        : null;
            }
            return this.delegate.getBlockEntity(pos);
        }

        @Override
        public @Nullable ChunkAccess getChunk(int chunkX, int chunkZ, ChunkStatus targetStatus, boolean loadOrGenerate) {
            return this.delegate.getChunk(chunkX, chunkZ, targetStatus, loadOrGenerate);
        }

        @Override
        @Deprecated
        public boolean hasChunk(int chunkX, int chunkZ) {
            return this.delegate.hasChunk(chunkX, chunkZ);
        }

        @Override
        public int getHeight(Heightmap.Types type, int x, int z) {
            return this.delegate.getHeight(type, x, z);
        }

        @Override
        public int getSkyDarken() {
            return this.delegate.getSkyDarken();
        }

        @Override
        public BiomeManager getBiomeManager() {
            return this.delegate.getBiomeManager();
        }

        @Override
        public Holder<Biome> getBiome(BlockPos pos) {
            return this.delegate.getBiome(pos);
        }

        @Override
        public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ) {
            return this.delegate.getNoiseBiome(quartX, quartY, quartZ);
        }

        @Override
        public Holder<Biome> getUncachedNoiseBiome(int quartX, int quartY, int quartZ) {
            return this.delegate.getUncachedNoiseBiome(quartX, quartY, quartZ);
        }

        @Override
        public boolean isClientSide() {
            return this.delegate.isClientSide();
        }

        @Override
        public int getSeaLevel() {
            return this.delegate.getSeaLevel();
        }

        @Override
        public DimensionType dimensionType() {
            return this.delegate.dimensionType();
        }

        @Override
        public int getMinY() {
            return this.delegate.getMinY();
        }

        @Override
        public int getHeight() {
            return this.delegate.getHeight();
        }

        @Override
        public RegistryAccess registryAccess() {
            return this.delegate.registryAccess();
        }

        @Override
        public FeatureFlagSet enabledFeatures() {
            return this.delegate.enabledFeatures();
        }

        @Override
        public EnvironmentAttributeReader environmentAttributes() {
            return this.delegate.environmentAttributes();
        }

        @Override
        public LevelLightEngine getLightEngine() {
            return this.delegate.getLightEngine();
        }

        @Override
        public int getBrightness(LightLayer layer, BlockPos pos) {
            return this.delegate.getBrightness(layer, pos);
        }

        @Override
        public int getRawBrightness(BlockPos pos, int darkening) {
            return this.delegate.getRawBrightness(pos, darkening);
        }

        @Override
        public boolean canSeeSky(BlockPos pos) {
            return this.delegate.canSeeSky(pos);
        }

        @Override
        public WorldBorder getWorldBorder() {
            return this.delegate.getWorldBorder();
        }

        @Override
        public @Nullable BlockGetter getChunkForCollisions(int chunkX, int chunkZ) {
            return this.delegate.getChunkForCollisions(chunkX, chunkZ);
        }

        @Override
        public List<VoxelShape> getEntityCollisions(@Nullable Entity source, AABB testArea) {
            return this.delegate.getEntityCollisions(source, testArea);
        }
    }
}
