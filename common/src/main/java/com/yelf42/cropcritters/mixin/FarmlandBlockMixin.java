package com.yelf42.cropcritters.mixin;

import com.yelf42.cropcritters.CropCritters;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FarmlandBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FarmlandBlock.class)
public abstract class FarmlandBlockMixin {

    @Inject(method = "isNearWater", at = @At("HEAD"), cancellable = true)
    private static void isWaterNearby(LevelReader world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!CropCritters.CONFIG.drierFarmland) return;

        if (!world.getBiome(pos).value().hasPrecipitation()) {
            for(BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-2, 0, -2), pos.offset(2, 1, 2))) {
                if (world.getFluidState(blockPos).is(FluidTags.WATER)) {
                    cir.setReturnValue(true);
                    return;
                }
            }
            cir.setReturnValue(false);
        }
    }

}
