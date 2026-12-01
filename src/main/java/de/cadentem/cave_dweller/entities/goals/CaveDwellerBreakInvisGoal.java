package de.cadentem.cave_dweller.entities.goals;

import de.cadentem.cave_dweller.entities.CaveDwellerEntity;
import net.minecraft.entity.ai.goal.Goal;

public class CaveDwellerBreakInvisGoal extends Goal {
    private final CaveDwellerEntity caveDweller;

    public CaveDwellerBreakInvisGoal(CaveDwellerEntity caveDweller) {
        this.caveDweller = caveDweller;
    }

    @Override
    public boolean canUse() {
        return this.caveDweller.isInvisible() && !this.caveDweller.targetIsFacingMe;
    }

    @Override
    public void start() {
        this.caveDweller.setInvisible(false);
    }
}
