package com.yelf42.cropcritters.entity.goals;

import com.yelf42.cropcritters.entity.MelonCritterEntity;
import com.yelf42.cropcritters.registry.ModPackets;
import com.yelf42.cropcritters.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class WateringGoal extends Goal {
    private final MelonCritterEntity melonCritterEntity;
    List<BlockPos> wateringTargets;

    public WateringGoal(MelonCritterEntity melonCritterEntity) {
        this.melonCritterEntity = melonCritterEntity;
        this.setFlags(EnumSet.of(Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (melonCritterEntity.getWateringDuration() <= 0) return false;
        wateringTargets = new ArrayList<>(3);
        findWateringTargets();
        if (wateringTargets.isEmpty()) {
            melonCritterEntity.setWateringDuration(0);
            return false;
        }
        return true;
    }

    @Override
    public void start() {
        melonCritterEntity.getNavigation().stop();
    }

    @Override
    public boolean canContinueToUse() {
        return melonCritterEntity.getWateringDuration() > 0;
    }

    @Override
    public void tick() {
        melonCritterEntity.decWateringDuration();
        melonCritterEntity.getNavigation().stop();
        Level world = melonCritterEntity.level();
        if (world instanceof ServerLevel serverWorld) {
            if (melonCritterEntity.getRandom().nextInt(10) == 0) {
                BlockPos toWater = wateringTargets.get(melonCritterEntity.getRandom().nextInt(wateringTargets.size()));
                BlockState toWaterState = serverWorld.getBlockState(toWater);
                if (toWaterState.getBlock() instanceof BonemealableBlock fertilizable) {
                    if (fertilizable.isValidBonemealTarget(serverWorld, toWater, toWaterState)) {
                        if (fertilizable.isBonemealSuccess(serverWorld, serverWorld.getRandom(), toWater, toWaterState)) {
                            fertilizable.performBonemeal(serverWorld, serverWorld.getRandom(), toWater, toWaterState);
                        }
                    }
                }
            }
            Vec3 facing = melonCritterEntity.getLookAngle().normalize().scale(3);
            Vec3 start = melonCritterEntity.position().add(0F, 0.1F, 0F);

            ModPackets.WaterSprayS2CPayload payload = new ModPackets.WaterSprayS2CPayload(start, facing);
            ClientboundCustomPayloadPacket packet = new ClientboundCustomPayloadPacket(payload);

            for (ServerPlayer player : serverWorld.players()) {
                if (start.closerThan(player.position(), 64)) {
                    player.connection.send(packet);
                }
            }

            melonCritterEntity.playSound(ModSounds.ENTITY_CRITTER_WATER, 0.01F, 0.8F / (melonCritterEntity.getRandom().nextFloat() * 0.4F + 0.8F));
        }


    }

    private void findWateringTargets() {
        Vec3 facing = Vec3.atLowerCornerOf(melonCritterEntity.getNearestViewDirection().getNormal());
        BlockPos start = melonCritterEntity.blockPosition();
        float stepSize = 0.3F;
        for (int i = 0; i < 10; i++) {
            Vec3 offset = facing.scale(i * stepSize);
            BlockPos check = start.offset(Math.round((float) offset.x), 0, Math.round((float) offset.z));
            if (!melonCritterEntity.level().getBlockState(check).getCollisionShape(melonCritterEntity.level(), check).isEmpty())
                return;
            if (!wateringTargets.contains(check)) wateringTargets.add(check);
        }
    }
}
