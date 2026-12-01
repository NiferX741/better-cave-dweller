package de.cadentem.cave_dweller.entities.goals;

import de.cadentem.cave_dweller.entities.CaveDwellerEntity;
import de.cadentem.cave_dweller.util.Utils;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.player.PlayerEntity;

import java.util.Arrays;

public class CaveDwellerTargetSeesMeGoal extends NearestAttackableTargetGoal<PlayerEntity> {
    private final CaveDwellerEntity caveDweller;

    public CaveDwellerTargetSeesMeGoal(CaveDwellerEntity mob) {
        super((MobEntity) mob, PlayerEntity.class, false);
        this.caveDweller = mob;
    }

    @Override
    public boolean canUse() {
        if (this.caveDweller.isInvisible()) {
            return false;
        }
        this.target = Utils.getValidTarget(this.caveDweller);
        if (!Utils.isValidTarget(this.target)) {
            return false;
        }
        return this.caveDweller.isLookingAtMe(this.target, true);
    }

    @Override
    public void start() {
        this.caveDweller.setTarget(this.target);
        this.caveDweller.setSpotted(true);
        if (this.target != null) {
            this.caveDweller.pickRoll(Arrays.asList(Roll.CHASE, Roll.STARE, Roll.STARE, Roll.FLEE));
        }
        super.start();
    }

    @Override
    public boolean canContinueToUse() {
        return Utils.isValidTarget(this.target);
    }
}
