package de.cadentem.cave_dweller.entities.goals;

import de.cadentem.cave_dweller.entities.CaveDwellerEntity;
import de.cadentem.cave_dweller.util.Utils;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.player.PlayerEntity;

public class CaveDwellerTargetTooCloseGoal extends NearestAttackableTargetGoal<PlayerEntity> {
    private final CaveDwellerEntity caveDweller;
    private final float distanceThreshold;

    public CaveDwellerTargetTooCloseGoal(CaveDwellerEntity mob, float distanceThreshold) {
        super((MobEntity) mob, PlayerEntity.class, false);
        this.caveDweller = mob;
        this.distanceThreshold = distanceThreshold;
    }

    @Override
    public boolean canUse() {
        if (this.caveDweller.isInvisible()) {
            return false;
        }
        PlayerEntity found = this.caveDweller.level.getNearestPlayer(this.caveDweller, this.distanceThreshold);
        if (!Utils.isValidTarget(found)) {
            return false;
        }
        this.target = found;
        return true;
    }

    @Override
    public void start() {
        this.caveDweller.setAggressive(true);
        this.caveDweller.currentRoll = Roll.CHASE;
        this.caveDweller.setTarget(this.target);
        super.start();
    }

    @Override
    public boolean canContinueToUse() {
        return Utils.isValidTarget(this.target);
    }
}
