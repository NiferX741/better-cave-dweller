package de.cadentem.cave_dweller.entities.goals;

import de.cadentem.cave_dweller.entities.CaveDwellerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.math.vector.Vector3d;

public class CaveDwellerFleeGoal extends Goal {
    private final CaveDwellerEntity caveDweller;
    private final double speedModifier;
    private float ticksUntilLeave;
    private float ticksUntilFlee;
    private boolean shouldLeave;
    private Path fleePath;
    private int ticksUntilNextPathRecalculation;

    public CaveDwellerFleeGoal(CaveDwellerEntity caveDweller, float ticksUntilLeave, double speedModifier) {
        this.caveDweller = caveDweller;
        this.ticksUntilLeave = ticksUntilLeave;
        this.ticksUntilFlee = 10.0F;
        this.speedModifier = speedModifier;
    }

    @Override
    public boolean canUse() {
        if (this.caveDweller.isInvisible()) {
            return false;
        }
        if (this.caveDweller.currentRoll != Roll.FLEE) {
            return false;
        }
        return this.caveDweller.getTarget() != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.caveDweller.currentRoll != Roll.FLEE) {
            return false;
        }
        return this.caveDweller.getTarget() != null;
    }

    @Override
    public void start() {
        this.setFleePath();
        this.shouldLeave = false;
    }

    @Override
    public void tick() {
        LivingEntity target = this.caveDweller.getTarget();
        if (this.shouldLeave && !this.caveDweller.targetIsFacingMe) {
            this.caveDweller.disappear();
        }
        this.ticksUntilFlee -= 1.0F;
        this.ticksUntilLeave -= 1.0F;
        if (this.ticksUntilLeave < 0.0F) {
            this.shouldLeave = true;
        }
        if (this.ticksUntilFlee <= 0.0F) {
            this.fleeTick();
            this.caveDweller.isFleeing = true;
            this.caveDweller.getEntityData().set(CaveDwellerEntity.FLEEING_ACCESSOR, true);
        } else if (target != null) {
            this.caveDweller.getLookControl().setLookAt(target, 180.0F, 1.0F);
        }
    }

    private void setFleePath() {
        LivingEntity target = this.caveDweller.getTarget();
        if (target == null) {
            return;
        }
        Vector3d fleePosition = RandomPositionGenerator.getPosAvoid(this.caveDweller, 32, 7, target.position());
        if (fleePosition != null) {
            this.fleePath = this.caveDweller.getNavigation().createPath(fleePosition.x, fleePosition.y, fleePosition.z, 0);
        }
    }

    private void fleeTick() {
        if (this.fleePath == null || this.fleePath.isDone()) {
            this.setFleePath();
        }
        this.caveDweller.playFleeSound();
        this.ticksUntilNextPathRecalculation = Math.max(this.ticksUntilNextPathRecalculation - 1, 0);
        if (this.ticksUntilNextPathRecalculation == 0) {
            this.ticksUntilNextPathRecalculation = 2;
            if (!this.caveDweller.getNavigation().moveTo(this.fleePath, this.speedModifier)) {
                this.ticksUntilNextPathRecalculation += 2;
            }
        }
    }
}
