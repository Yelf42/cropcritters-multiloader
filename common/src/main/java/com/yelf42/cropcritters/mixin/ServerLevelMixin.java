package com.yelf42.cropcritters.mixin;

import com.yelf42.cropcritters.CropCritters;
import com.yelf42.cropcritters.events.WeedGrowNotifier;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.WritableLevelData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.yelf42.cropcritters.area_affectors.AffectorPositions;
import com.yelf42.cropcritters.registry.ModBlocks;

import java.util.function.Supplier;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin extends Level {

    public ServerLevelMixin(WritableLevelData properties, ResourceKey<Level> registryRef, RegistryAccess registryManager, Holder<DimensionType> dimensionEntry, Supplier<ProfilerFiller> profiler, boolean isClient, boolean debugWorld, long seed, int maxChainedNeighborUpdates) {
        super(properties, registryRef, registryManager, dimensionEntry, profiler, isClient, debugWorld, seed, maxChainedNeighborUpdates);
    }

    @Inject(method = "onBlockStateChange", at = @At("HEAD"))
    public void injectAreaAffectorCheck(BlockPos pos, BlockState oldState, BlockState newState, CallbackInfo ci) {
        AffectorPositions.onBlockStateChange(ServerLevel.class.cast(this), pos, oldState, newState);

        if (oldState.is(newState.getBlock())) return;
        if (oldState.is(CropCritters.WEEDS)) WeedGrowNotifier.notifyRemoval(ServerLevel.class.cast(this), pos);
        if (newState.is(CropCritters.WEEDS)) WeedGrowNotifier.notifyEvent(ServerLevel.class.cast(this), pos);
    }

    @Inject(method = "tickChunk", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/GameRules;getInt(Lnet/minecraft/world/level/GameRules$Key;)I", shift = At.Shift.AFTER))
    public void injectFarmlandSnowFall(LevelChunk chunk, int randomTickSpeed, CallbackInfo ci) {
        if (!CropCritters.CONFIG.snowImpact) return;

        ChunkPos chunkpos = chunk.getPos();
        int i = chunkpos.getMinBlockX();
        int j = chunkpos.getMinBlockZ();
        BlockPos pos = this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, this.getBlockRandomPos(i, 0, j, 15));

        BlockPos blockPos = this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).below();
        if (!this.getBiome(blockPos.above()).value().shouldSnow(this, blockPos.above())) return;

        BlockState blockState = this.getBlockState(blockPos);
        if (blockState.is(Blocks.FARMLAND)) {
            Block.pushEntitiesUp(blockState, Blocks.DIRT.defaultBlockState(), this, blockPos);
            this.setBlockAndUpdate(blockPos, Blocks.DIRT.defaultBlockState());
        } else if (blockState.is(ModBlocks.SOUL_FARMLAND)) {
            Block.pushEntitiesUp(blockState, Blocks.SOUL_SOIL.defaultBlockState(), this, blockPos);
            this.setBlockAndUpdate(blockPos, Blocks.SOUL_SOIL.defaultBlockState());
        }
    }

}
