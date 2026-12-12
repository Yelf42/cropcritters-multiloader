package com.yelf42.cropcritters.mixin;

import com.yelf42.cropcritters.CropCritters;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.yelf42.cropcritters.registry.ModBlocks;
import com.yelf42.cropcritters.events.ModEventHandlers;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {

    @Inject(method = "canPlace", at = @At("HEAD"), cancellable = true)
    private void canPlaceCrop(BlockPlaceContext context, BlockState stateForPlacement, CallbackInfoReturnable<Boolean> cir) {
        if (!CropCritters.CONFIG.strictCropPlacement) return;

        BlockItem self = (BlockItem) (Object) this;
        if (!(self.getBlock() instanceof CropBlock cropBlock)) return;

        BlockPos soilPos = context.getClickedPos().below();
        BlockState soilCheck = context.getLevel().getBlockState(soilPos);

        cir.setReturnValue(((CropBlockAccessor) cropBlock).invokeMayPlaceOn(soilCheck, context.getLevel(), soilPos));
    }
}
