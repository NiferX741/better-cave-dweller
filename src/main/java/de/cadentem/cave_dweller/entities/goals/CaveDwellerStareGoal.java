package de.cadentem.cave_dweller.entities.goals;

import de.cadentem.cave_dweller.entities.CaveDwellerEntity;
import de.cadentem.cave_dweller.util.Utils;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.vector.Vector3d;

import java.util.Arrays;

public class CaveDwellerStareGoal extends Goal {
    private final CaveDwellerEntity caveDweller;
    private boolean wasNotLookingPreviously;
    private int lookedAtCount;
    private final int lookedAtMax;

    public CaveDwellerStareGoal(CaveDwellerEntity caveDweller) {
        this.caveDweller = caveDweller;
        this.lookedAtMax = caveDweller.getRandom().nextInt(10) + 4;
    }

    @Override
    public boolean canUse() {
        if (this.caveDweller.isInvisible()) {
            return false;
        }
        if (!Utils.isValidTarget(this.caveDweller.getTarget())) {
            return false;
        }
        return this.caveDweller.currentRoll == Roll.STARE;
    }

    @Override
    public boolean canContinueToUse() {
        if (!Utils.isValidTarget(this.caveDweller.getTarget())) {
            return false;
        }
        return this.caveDweller.currentRoll == Roll.STARE;
    }

    @Override
    public void stop() {
        this.lookedAtCount = 0;
        this.wasNotLookingPreviously = false;
        this.caveDweller.pleaseStopMoving = false;
        this.caveDweller.setSpotted(false);
    }

    @Override
    public void tick() {
        LivingEntity target = this.caveDweller.getTarget();
        if (target == null) {
            this.caveDweller.disappear();
            return;
        }
        boolean actuallyLooking = this.caveDweller.targetIsFacingMe && target.canSee(this.caveDweller);
        if (this.wasNotLookingPreviously && actuallyLooking) {
            this.lookedAtCount++;
        }
        if (this.lookedAtCount > this.lookedAtMax) {
            if (!actuallyLooking && this.caveDweller.getRandom().nextDouble() < 0.1D) {
                this.caveDweller.disappear();
            } else if (this.caveDweller.getRandom().nextDouble() < 0.3D) {
                this.caveDweller.pickRoll(Arrays.asList(Roll.CHASE, Roll.FLEE));
            }
        }
        if (!actuallyLooking) {
            this.caveDweller.pleaseStopMoving = false;
            this.caveDweller.getNavigation().moveTo(target, 1.0D);
        } else {
            this.caveDweller.pleaseStopMoving = true;
            this.caveDweller.getNavigation().stop();
            this.caveDweller.setDeltaMovement(Vector3d.ZERO);
        }
        this.caveDweller.getLookControl().setLookAt(target, 180.0F, 180.0F);
        this.wasNotLookingPreviously = !actuallyLooking;
    }
}
