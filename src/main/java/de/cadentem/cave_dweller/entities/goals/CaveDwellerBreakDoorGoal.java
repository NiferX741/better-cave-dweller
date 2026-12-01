package de.cadentem.cave_dweller.entities.goals;

import de.cadentem.cave_dweller.config.ServerConfig;
import de.cadentem.cave_dweller.util.Utils;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.Difficulty;

import java.util.function.Predicate;

public class CaveDwellerBreakDoorGoal extends BreakDoorGoal {
    public CaveDwellerBreakDoorGoal(MobEntity mob, Predicate<Difficulty> validDifficulties) {
        super(mob, validDifficulties);
    }

    @Override
    protected int getDoorBreakTime() {
        return Utils.secondsToTicks(ServerConfig.BREAK_DOOR_TIME.get());
    }
}
