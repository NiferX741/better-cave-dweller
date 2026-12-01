package de.cadentem.cave_dweller.entities.goals;

import de.cadentem.cave_dweller.config.ServerConfig;
import de.cadentem.cave_dweller.entities.CaveDwellerEntity;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.player.PlayerEntity;

public class CustomHurtByTargetGoal extends HurtByTargetGoal {
    public CustomHurtByTargetGoal(CreatureEntity mob, Class<?>... toIgnoreDamage) {
        super(mob, toIgnoreDamage);
    }

    @Override
    public boolean canUse() {
        if (this.mob instanceof CaveDwellerEntity) {
            CaveDwellerEntity caveDweller = (CaveDwellerEntity) this.mob;
            if (caveDweller.currentRoll == Roll.CHASE || caveDweller.currentRoll == Roll.FLEE) {
                return this.mob.getRandom().nextDouble() < 0.2D && super.canUse();
            }
        }
        return super.canUse();
    }

    @Override
    public void start() {
        super.start();
        int memory = this.mob.getLastHurtByMob() instanceof PlayerEntity ? ServerConfig.TIME_UNTIL_LEAVE.get() : 300;
        this.setUnseenMemoryTicks(memory);
    }
}
