package com.yelf42.cropcritters.entity.goals;

import com.yelf42.cropcritters.entity.AbstractCropCritterEntity;
import com.yelf42.cropcritters.entity.GlowBerryCritterEntity;
import com.yelf42.cropcritters.entity.TorchflowerCritterEntity;
import com.yelf42.cropcritters.registry.ModParticles;
import com.yelf42.cropcritters.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;

import java.util.*;

public class DanceGoal extends Goal {
    public final int MAX_DANCE_DURATION = 200;
    public final int BUFF_COOLDOWN = 20;
    public final AABB BOUNDING_BOX = new AABB(-8, -2, -8, 8, 2, 8);

    protected final AbstractCropCritterEntity abstractCropCritterEntity;
    protected final Set<UUID> alreadyBuffed = new HashSet<>();
    protected boolean running;
    protected int ticks;

    public DanceGoal(AbstractCropCritterEntity abstractCropCritterEntity) {
        this.abstractCropCritterEntity = abstractCropCritterEntity;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (abstractCropCritterEntity.getTicksUntilCanWork() > 0) return false;

        return abstractCropCritterEntity.canWork()
                && !getBuffTargets().isEmpty();
    }

    @Override
    public boolean canContinueToUse() {
        return this.running;
    }

    public void start() {
        this.running = true;
        this.ticks = 0;
        abstractCropCritterEntity.getNavigation().stop();
        alreadyBuffed.clear();

        ((GlowBerryCritterEntity) abstractCropCritterEntity).setDancing(true);
    }

    public void stop() {
        this.running = false;
        ((GlowBerryCritterEntity) abstractCropCritterEntity).setDancing(false);
        ((GlowBerryCritterEntity) abstractCropCritterEntity).resetTicksUntilCanDance(MAX_DANCE_DURATION - ticks);
        alreadyBuffed.clear();
    }

    public void cancel() {
        stop();
    }

    public void tick() {
        this.ticks++;
        if (ticks > MAX_DANCE_DURATION) {
            cancel();
            return;
        }

        // TODO check if annoying
        if (ticks % 4 == 0) {
            abstractCropCritterEntity.playSound(ModSounds.ENTITY_CRITTER_JINGLE, 0.05F, 1F + (abstractCropCritterEntity.getRandom().nextFloat() * 0.1f));
        }

        if (((float) this.ticks / BUFF_COOLDOWN) >= alreadyBuffed.size()) {
            List<AbstractCropCritterEntity> targets = getBuffTargets();
            if (targets.isEmpty()) {
                cancel();
                return;
            }
            for (AbstractCropCritterEntity target : targets) {
                if (target.getTicksUntilCanWork() > BUFF_COOLDOWN) {
                    ((ServerLevel)abstractCropCritterEntity.level()).sendParticles(ModParticles.GLOW_BERRY_GLOW, abstractCropCritterEntity.getX(), abstractCropCritterEntity.getY() + 0.7, abstractCropCritterEntity.getZ(), 4, 0.2, 0.2, 0.2, 0.0);
                    target.setTicksUntilCanWork(5);
                    alreadyBuffed.add(target.getUUID());
                    break;
                }
            }

        }
    }

    private List<AbstractCropCritterEntity> getBuffTargets() {
        return abstractCropCritterEntity.level().getEntitiesOfClass(
                AbstractCropCritterEntity.class,
                BOUNDING_BOX.move(abstractCropCritterEntity.position()),
                (entity) -> !(entity instanceof TorchflowerCritterEntity)
                        && !(entity instanceof GlowBerryCritterEntity)
                        && !alreadyBuffed.contains(entity.getUUID())
                        && entity.isTrusting()
                        && entity.getTicksUntilCanWork() > BUFF_COOLDOWN
        );
    }

}
