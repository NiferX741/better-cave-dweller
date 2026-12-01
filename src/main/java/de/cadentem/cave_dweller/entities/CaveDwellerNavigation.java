package de.cadentem.cave_dweller.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.MobEntity;
import net.minecraft.pathfinding.ClimberPathNavigator;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Set;
import java.util.function.Supplier;

public class CaveDwellerNavigation extends ClimberPathNavigator {
    public CaveDwellerNavigation(MobEntity mob, World world) {
        super(mob, world);
        this.setMaxVisitedNodesMultiplier(4.0F);
    }

    @Override
    public Path createPath(Entity entity, int accuracy) {
        return this.withCrawlHitbox(() -> super.createPath(entity, accuracy));
    }

    @Override
    public Path createPath(BlockPos pos, int accuracy) {
        return this.withCrawlHitbox(() -> super.createPath(pos, accuracy));
    }

    @Override
    protected Path createPath(Set<BlockPos> targets, int regionOffset, boolean offsetUpward, int accuracy) {
        return this.withCrawlHitbox(() -> super.createPath(targets, regionOffset, offsetUpward, accuracy));
    }

    @Override
    protected boolean canUpdatePath() {
        if (this.mob instanceof CaveDwellerEntity) {
            CaveDwellerEntity dweller = (CaveDwellerEntity) this.mob;
            if (super.canUpdatePath()) {
                return true;
            }
            return !dweller.hasSpawned() || dweller.isCrawling();
        }
        return super.canUpdatePath();
    }

    private Path withCrawlHitbox(Supplier<Path> action) {
        if (!(this.mob instanceof CaveDwellerEntity)) {
            return action.get();
        }
        CaveDwellerEntity dweller = (CaveDwellerEntity) this.mob;
        boolean previous = dweller.isCrawling();
        dweller.setCrawling(true);
        try {
            return action.get();
        } finally {
            dweller.setCrawling(previous);
        }
    }
}
