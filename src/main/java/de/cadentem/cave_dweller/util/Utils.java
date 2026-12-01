package de.cadentem.cave_dweller.util;

import de.cadentem.cave_dweller.CaveDweller;
import de.cadentem.cave_dweller.config.ServerConfig;
import de.cadentem.cave_dweller.entities.CaveDwellerEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.Random;

public class Utils {
    public static int secondsToTicks(int seconds) {
        return seconds * 20;
    }

    public static int randomRange(Random random, int minInclusive, int maxExclusive) {
        if (maxExclusive <= minInclusive) {
            return minInclusive;
        }
        return minInclusive + random.nextInt(maxExclusive - minInclusive);
    }

    public static String getTextureAppend() {
        return "";
    }

    public static boolean isValidTarget(Entity entity) {
        if (entity == null || !entity.isAlive()) {
            return false;
        }
        if (!ServerConfig.TARGET_INVISIBLE.get() && entity.isInvisible()) {
            return false;
        }
        if (entity instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) entity;
            return !player.isCreative() && !player.isSpectator();
        }
        return true;
    }

    public static LivingEntity getValidTarget(CaveDwellerEntity caveDweller) {
        PlayerEntity player = caveDweller.level.getNearestPlayer(caveDweller, 128.0D);
        if (isValidTarget(player)) {
            return player;
        }
        return null;
    }

    public static boolean isOnSurface(@Nullable Entity entity) {
        if (entity == null || !(entity.level instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world = (ServerWorld) entity.level;
        BlockPos pos = entity.blockPosition();
        if (world.canSeeSky(pos)) {
            return true;
        }
        int sky = world.getBrightness(LightType.SKY, pos) - world.getSkyDarken();
        return sky > 0;
    }

    public static <T extends MobEntity> Optional<T> trySpawnMob(Entity currentVictim, EntityType<T> entityType, ServerWorld level, BlockPos blockPosition, int attempts, int xzOffset, int yOffset) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        for (int i = 0; i < attempts; i++) {
            int xOffset = MathHelper.nextInt(level.random, -xzOffset, xzOffset);
            int zOffset = MathHelper.nextInt(level.random, -xzOffset, xzOffset);
            mutable.set(blockPosition.getX() + xOffset, blockPosition.getY() + yOffset, blockPosition.getZ() + zOffset);
            if (!level.getWorldBorder().isWithinBounds(mutable) || !moveToPossibleSpawnPosition(level, yOffset, mutable)) {
                continue;
            }
            T entity = entityType.create(level);
            if (!(entity instanceof CaveDwellerEntity)) {
                if (entity != null) {
                    entity.remove();
                }
                continue;
            }
            entity.moveTo(mutable.getX() + 0.5D, mutable.getY(), mutable.getZ() + 0.5D, 0.0F, 0.0F);
            entity.finalizeSpawn(level, level.getCurrentDifficultyAt(mutable), SpawnReason.TRIGGERED, null, null);
            if (entity.checkSpawnRules(level, SpawnReason.TRIGGERED) && entity.checkSpawnObstruction(level)) {
                boolean valid = level.getNearestPlayer(entity, ServerConfig.SPAWN_DISTANCE.get()) == null;
                if (valid && ServerConfig.CHECK_PATH_TO_SPAWN.get()) {
                    Path path = entity.getNavigation().createPath(currentVictim, 0);
                    valid = path != null && path.canReach();
                }
                if (valid) {
                    entity.getNavigation().stop();
                    level.addFreshEntity(entity);
                    return Optional.of(entity);
                }
            }
            entity.remove();
        }
        CaveDweller.LOG.debug("Cave Dweller could not pass the spawn checks, target: [{}]", currentVictim);
        return Optional.empty();
    }

    private static boolean moveToPossibleSpawnPosition(ServerWorld level, int attempts, BlockPos.Mutable mutable) {
        BlockPos.Mutable above = new BlockPos.Mutable();
        above.set(mutable);
        BlockState state = level.getBlockState(above);
        for (int i = attempts; i >= -attempts; i--) {
            mutable.move(Direction.DOWN);
            above.set(mutable.getX(), mutable.getY() + 1, mutable.getZ());
            BlockState below = level.getBlockState(mutable);
            if (state.getCollisionShape(level, above).isEmpty() && Block.isFaceFull(below.getCollisionShape(level, mutable), Direction.UP)) {
                mutable.move(Direction.UP);
                return true;
            }
            state = below;
        }
        return false;
    }
}
