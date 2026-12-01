package de.cadentem.cave_dweller.entities.goals;

import de.cadentem.cave_dweller.config.ServerConfig;
import de.cadentem.cave_dweller.entities.CaveDwellerEntity;
import de.cadentem.cave_dweller.util.Utils;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.Hand;

import java.util.EnumSet;

public class CaveDwellerChaseGoal extends Goal {
    private final CaveDwellerEntity caveDweller;
    private final boolean followTargetEvenIfNotSeen;
    private LivingEntity previousTarget;
    private long lastGameTimeCheck;
    private int ticksUntilLeave;
    private int ticksUntilNextAttack;
    private int speedUp;

    public CaveDwellerChaseGoal(CaveDwellerEntity caveDweller, boolean followTargetEvenIfNotSeen) {
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        this.caveDweller = caveDweller;
        this.followTargetEvenIfNotSeen = followTargetEvenIfNotSeen;
        this.ticksUntilLeave = Utils.secondsToTicks(ServerConfig.TIME_UNTIL_LEAVE_CHASE.get());
    }

    @Override
    public boolean canUse() {
        if (this.caveDweller.isInvisible()) {
            return false;
        }
        if (this.caveDweller.currentRoll != Roll.CHASE) {
            return false;
        }
        if (!this.caveDweller.targetIsFacingMe) {
            return false;
        }
        long ticks = this.caveDweller.level.getGameTime();
        if (ticks - this.lastGameTimeCheck < 20L) {
            return false;
        }
        this.lastGameTimeCheck = ticks;
        LivingEntity target = this.caveDweller.getTarget();
        if (!Utils.isValidTarget(target)) {
            return false;
        }
        Path path = this.caveDweller.getNavigation().createPath(target, 0);
        if (path != null) {
            return true;
        }
        return this.getAttackReachSqr(target) >= this.caveDweller.distanceToSqr(target);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.caveDweller.getTarget();
        if (!Utils.isValidTarget(target)) {
            if (target == null && this.previousTarget instanceof PlayerEntity) {
                this.caveDweller.disappear();
            }
            return false;
        }
        this.previousTarget = target;
        if (!this.followTargetEvenIfNotSeen) {
            return !this.caveDweller.getNavigation().isDone();
        }
        return this.caveDweller.isWithinRestriction(target.blockPosition());
    }

    @Override
    public void start() {
        this.caveDweller.setAggressive(true);
        this.ticksUntilNextAttack = 0;
    }

    @Override
    public void stop() {
        LivingEntity target = this.caveDweller.getTarget();
        if (!Utils.isValidTarget(target)) {
            this.caveDweller.setTarget(null);
        }
        this.speedUp = 0;
        this.previousTarget = null;
        this.caveDweller.setAggressive(false);
        this.caveDweller.getEntityData().set(CaveDwellerEntity.CRAWLING_ACCESSOR, false);
        this.caveDweller.getNavigation().stop();
        this.caveDweller.refreshDimensions();
    }

    @Override
    public void tick() {
        if (this.ticksUntilLeave <= 0 && !this.caveDweller.targetIsFacingMe) {
            this.caveDweller.disappear();
        }
        LivingEntity target = this.caveDweller.getTarget();
        if (!Utils.isValidTarget(target)) {
            return;
        }
        Path path = this.caveDweller.getNavigation().getPath();
        this.fixPath(path);
        boolean targetMoved = path != null && path.getTarget() != null && path.getTarget().distSqr(target.blockPosition()) > 4.0D;
        if (path == null || this.caveDweller.getNavigation().isStuck() || targetMoved || path.isDone() && !this.shouldClimb(path) || this.caveDweller.tickCount % 20 == 0) {
            path = this.caveDweller.getNavigation().createPath(target, 0);
            this.fixPath(path);
        }
        if (path != null && !path.isDone() && this.caveDweller.canSee(target)) {
            this.caveDweller.playChaseSound();
        }
        this.caveDweller.getNavigation().moveTo(path, this.caveDweller.getSpeedModifier());
        if (!this.caveDweller.isCrawling()) {
            if (this.caveDweller.isAggressive()) {
                this.caveDweller.getLookControl().setLookAt(target, 90.0F, 90.0F);
            } else {
                this.caveDweller.getLookControl().setLookAt(target, 180.0F, 1.0F);
            }
        }
        this.ticksUntilNextAttack = Math.max(this.ticksUntilNextAttack - 1, 0);
        this.checkAndPerformAttack(target, this.caveDweller.distanceToSqr(target));
        this.ticksUntilLeave--;
        this.speedUp++;
    }

    private void fixPath(Path path) {
        LivingEntity target = this.caveDweller.getTarget();
        if (target == null || path == null || path.getNodeCount() <= 0) {
            return;
        }
        PathPoint node = path.getNode(0);
        if (this.shouldClimb(path) && node.distanceManhattan(target.blockPosition()) > 0.1F) {
            path.replaceNode(0, node.cloneAndMove(target.blockPosition().getX(), target.blockPosition().getY(), target.blockPosition().getZ()));
        }
    }

    private boolean shouldClimb(Path path) {
        if (this.caveDweller.getTarget() == null || path == null) {
            return false;
        }
        return path.getNodeCount() == 1 && this.caveDweller.getTarget().blockPosition().getY() > this.caveDweller.blockPosition().getY() + this.caveDweller.maxUpStep;
    }

    private void checkAndPerformAttack(LivingEntity target, double distanceToTarget) {
        if (distanceToTarget <= this.getAttackReachSqr(target) && this.ticksUntilNextAttack <= 0) {
            this.ticksUntilNextAttack = 20;
            this.caveDweller.swing(Hand.MAIN_HAND);
            this.caveDweller.doHurtTarget(target);
        }
    }

    private double getAttackReachSqr(LivingEntity target) {
        return this.caveDweller.getBbWidth() * 4.0F * this.caveDweller.getBbWidth() * 4.0F + target.getBbWidth();
    }
}
