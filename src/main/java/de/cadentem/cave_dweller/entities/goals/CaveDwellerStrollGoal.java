package de.cadentem.cave_dweller.entities.goals;

import de.cadentem.cave_dweller.entities.CaveDwellerEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;

public class CaveDwellerStrollGoal extends WaterAvoidingRandomWalkingGoal {
    private final CaveDwellerEntity caveDweller;

    public CaveDwellerStrollGoal(CaveDwellerEntity mob, double speedModifier) {
        super(mob, speedModifier);
        this.caveDweller = mob;
    }

    @Override
    public boolean canUse() {
        return this.caveDweller.currentRoll == Roll.STROLL && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return this.caveDweller.currentRoll == Roll.STROLL && super.canContinueToUse();
    }
}
