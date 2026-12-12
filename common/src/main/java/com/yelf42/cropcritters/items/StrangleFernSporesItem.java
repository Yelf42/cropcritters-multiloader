package com.yelf42.cropcritters.items;

import com.yelf42.cropcritters.events.ModEventHandlers;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class StrangleFernSporesItem extends BlockItem {
    public StrangleFernSporesItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        if (world.isClientSide()) return InteractionResult.SUCCESS_SERVER;

        Player player = context.getPlayer();
        ItemStack stack = player.getItemInHand(context.getHand());
        BlockPos pos = context.getClickedPos();
        BlockState state = world.getBlockState(pos);

        if (ModEventHandlers.handleStrangleFernPlanting(player, world, stack, pos, state)) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
