package com.yelf42.cropcritters.entity.goals;

import com.yelf42.cropcritters.CropCritters;
import com.yelf42.cropcritters.config.CropCrittersFakePlayer;
import com.yelf42.cropcritters.entity.AbstractCropCritterEntity;
import com.yelf42.cropcritters.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

public class HarvestTargetWorkGoal extends TargetWorkGoal{
    public HarvestTargetWorkGoal(AbstractCropCritterEntity abstractCropCritterEntity) {
        super(abstractCropCritterEntity);
    }

    private boolean tryInteractHavest(ServerLevel level, BlockPos pos, BlockState state) {
        UUID ownerUUID = abstractCropCritterEntity.getOwnerUUID();
        ServerPlayer player = Services.PLATFORM.getFakePlayer(level, CropCrittersFakePlayer.getProfile(ownerUUID));

        Vec3 oldPosition = player.position();
        float oldYRot = player.getYRot();
        float oldXRot = player.getXRot();

        try {
            player.setPos(abstractCropCritterEntity.position());
            player.setYRot(abstractCropCritterEntity.getYRot());
            player.setXRot(abstractCropCritterEntity.getXRot());

            player.stopUsingItem();
            player.getInventory().dropAll();

            return tryUseBlock(level, pos, state, player);
        } finally {
            player.stopUsingItem();
            player.getInventory().dropAll();

            player.setPos(oldPosition.x, oldPosition.y, oldPosition.z);
            player.setYRot(oldYRot);
            player.setXRot(oldXRot);
        }
    }

    // TODO test
    private boolean tryUseBlock(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer player) {
        BlockHitResult hitResult = new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false);
        ItemInteractionResult result = state.useItemOn(ItemStack.EMPTY, level, player, InteractionHand.MAIN_HAND, hitResult);
        InteractionResult result2 = InteractionResult.PASS;

        if (result == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
            result2 = state.useWithoutItem(level, player, hitResult);
        }

        return result2 != InteractionResult.PASS;
    }

    @Override
    public void completeTargetGoal() {
        if (!abstractCropCritterEntity.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()
                || abstractCropCritterEntity.getTargetPos() == null
                || abstractCropCritterEntity.level().isClientSide()) return;

        BlockPos targetPos = abstractCropCritterEntity.getTargetPos();
        ServerLevel world = (ServerLevel) abstractCropCritterEntity.level();
        BlockState state = world.getBlockState(targetPos);
        if (!getTargetBlockFilter().test(state)) return;

        if (tryInteractHavest(world, targetPos, state)) return;
        if (state.is(CropCritters.COCOA_INTERACT_HARVEST)) return;

        LootParams.Builder builder = (new LootParams.Builder(world)).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(targetPos)).withParameter(LootContextParams.TOOL, ItemStack.EMPTY);
        List<ItemStack> items = state.getDrops(builder);
        if (items.isEmpty()) return;

        int index = world.getRandom().nextInt(items.size());
        ItemStack toDrop = items.remove(index);
        toDrop.setCount(Math.clamp(toDrop.getCount(), 1, 5));
        abstractCropCritterEntity.setItemSlot(EquipmentSlot.MAINHAND, toDrop);
        abstractCropCritterEntity.setGuaranteedDrop(EquipmentSlot.MAINHAND);
        items.forEach((stack) -> {
            Block.popResource(world, targetPos, stack);
        });

        world.levelEvent(null, 2001, targetPos, Block.getId(state));
        world.setBlock(targetPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected Predicate<BlockState> getTargetBlockFilter() {
        return state -> {
            Block block = state.getBlock();

            if (block instanceof CropBlock cropBlock) {
                return cropBlock.isMaxAge(state);
            }

            if (block instanceof NetherWartBlock) {
                return state.getOptionalValue(NetherWartBlock.AGE).orElse(0) >= NetherWartBlock.MAX_AGE;
            }

            return state.is(CropCritters.COCOA_INTERACT_HARVEST)
                    && isHarvestable(state);
        };
    }

    private static boolean isHarvestable(BlockState state) {
        for (Property<?> property : state.getProperties()) {
            if (property instanceof IntegerProperty ageProperty
                    && ageProperty.getName().contains("age")) {
                int maxAge = ageProperty.getPossibleValues().stream().max(Comparator.naturalOrder()).orElse(0);
                return state.getValue(ageProperty) >= maxAge;
            }
        }
        return false;
    }

    @Override
    public int getTargetOffset() {
        return 0;
    }
}
