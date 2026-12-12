package com.yelf42.cropcritters.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.ticks.TickPriority;

// TODO assets
public class LostSoulBlock extends Block {

    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public LostSoulBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, false));
    }

    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(ACTIVE, !ctx.getLevel().isBrightOutside());
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean target = !level.isBrightOutside();
        if (state.getValue(ACTIVE) == target) return;

        level.setBlock(pos, state.setValue(ACTIVE, target), UPDATE_CLIENTS);

        for (Direction d : Direction.values()) {
            BlockPos np = pos.relative(d);
            BlockState neighbor = level.getBlockState(np);
            if (neighbor.is(this) && neighbor.getValue(ACTIVE) != target
                    && !level.getBlockTicks().hasScheduledTick(np, this)) {
                level.scheduleTick(np, this, 10, TickPriority.EXTREMELY_LOW);
            }
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean active = state.getValue(ACTIVE);
        boolean bright = level.isBrightOutside();
        if ((bright && active) || (!bright && !active)) {
            level.scheduleTick(pos, this, 10, TickPriority.EXTREMELY_LOW);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }

}
