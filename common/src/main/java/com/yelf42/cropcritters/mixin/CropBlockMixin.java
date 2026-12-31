package com.yelf42.cropcritters.mixin;

import com.yelf42.cropcritters.CropCritters;
import com.yelf42.cropcritters.config.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.biome.Biomes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.minecraft.world.level.block.Block.pushEntitiesUp;

@Mixin(CropBlock.class)
public abstract class CropBlockMixin {

    @Shadow
    protected abstract boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos);

    @Inject(method = "canSurvive", at = @At("RETURN"), cancellable = true)
    private void allowSurviveOnDirtFamily(BlockState state, LevelReader world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) return;

        BlockState below = world.getBlockState(pos.below());
        if (state.getFluidState().isEmpty() && (below.is(BlockTags.SUPPORTS_VEGETATION) || below.getBlock() instanceof FarmlandBlock)) {
            cir.setReturnValue(true);
        }
    }

    @Redirect(method = "growCrops", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private boolean catchBonemealing(Level instance, BlockPos pos, BlockState blockState, int updateFlags) {
        if (CropCritters.CONFIG.bonemealTriggersGrowthEffects
                && instance instanceof ServerLevel serverLevel
                && blockState.getBlock() instanceof CropBlock cropBlock) {
            BlockState soilCheck = serverLevel.getBlockState(pos.below());
            if (cropBlock.getAge(blockState) == cropBlock.getMaxAge()) {
                boolean expected = instance.setBlock(pos, blockState, updateFlags);
                if (expected && CropCritters.CONFIG.degradeFarmland) {
                    BlockState degradeTo = FarmlandDegradationMapping.INSTANCE.getFarmlandDegradationMapping(soilCheck).orElse(null);
                    BlockState maturedState = serverLevel.getBlockState(pos);
                    if (degradeTo != null && FarmlandDegradationMapping.canSurviveOn(maturedState, serverLevel, pos, degradeTo)) {
                        pushEntitiesUp(soilCheck, degradeTo, instance, pos.below());
                        serverLevel.setBlock(pos.below(), degradeTo, Block.UPDATE_ALL);
                    }
                }
                return expected;
            }

            boolean expected = instance.setBlock(pos, blockState, updateFlags);
            WeedHelper.generateWeed(blockState, serverLevel, pos, serverLevel.getRandom(), soilCheck.is(CropCritters.GROWS_NETHER_WEEDS));
            return expected;
        }

        return instance.setBlock(pos, blockState, updateFlags);
    }

    // Inject into hasRandomTicks to make always true
    @Inject(method = "isRandomlyTicking", at = @At("HEAD"), cancellable = true)
    private void overrideMatureStoppingRandomTicks(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }

    // Replace farmland with a dirt if just matured
    // Chance to spawn critter if just matured
    @Inject(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z", shift = At.Shift.AFTER))
    private void removeNutrientsAndSpawnCritters(BlockState state, ServerLevel world, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (state.getBlock() instanceof CropBlock cropBlock) {
            if (cropBlock.getAge(state) + 1 != cropBlock.getMaxAge()) return;
            if (CropCritters.CONFIG.degradeFarmland) {
                BlockState soilCheck = world.getBlockState(pos.below());
                BlockState degradeTo = FarmlandDegradationMapping.INSTANCE.getFarmlandDegradationMapping(soilCheck).orElse(null);
                BlockState maturedState = world.getBlockState(pos);
                if (degradeTo != null && FarmlandDegradationMapping.canSurviveOn(maturedState, world, pos, degradeTo)) {
                    pushEntitiesUp(soilCheck, degradeTo, world, pos.below());
                    world.setBlock(pos.below(), degradeTo, Block.UPDATE_ALL);
                }
            }

            if (CritterHelper.spawnCritter(world, state, random, pos)) return;
        }
    }

    // Stop ticking / aging if not on farmland
    // Percent chance to cancel if in gold Soul Rose area
    // Try spawn critter if soul_sand_valley
    // Try to generate weed if on farmland (scale chance with age)
    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void stopGrowthAndSpawnSoulSandValleyCrittersOrWeeds(BlockState state, ServerLevel world, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (random.nextInt(100) < CropCritters.CONFIG.copperSoulRoseSlowdown && AffectorsHelper.copperSoulRoseCheck(world, pos)) {
            ci.cancel();
            return;
        }

        BlockPos soilPos = pos.below();
        BlockState soilCheck = world.getBlockState(soilPos);

        boolean nativeGrowable = this.mayPlaceOn(soilCheck, world, soilPos);
        boolean registeredMedium = FarmlandDegradationMapping.INSTANCE.growingMedium(soilCheck);

        if (!nativeGrowable && !registeredMedium) {
            ci.cancel();
            return;
        }

        if (state.getBlock() instanceof CropBlock cropBlock) {
            if (world.getBiome(pos).is(Biomes.SOUL_SAND_VALLEY) && cropBlock.isMaxAge(state)) {
                if (CritterHelper.spawnCritter(world, state, random, pos)) return;
            }
            if (random.nextDouble() < 0.03 * ((double) cropBlock.getAge(state) / (cropBlock.getMaxAge() - 1))) {
                WeedHelper.generateWeed(state, world, pos, random, soilCheck.is(CropCritters.GROWS_NETHER_WEEDS));
            }
        }
    }


}
