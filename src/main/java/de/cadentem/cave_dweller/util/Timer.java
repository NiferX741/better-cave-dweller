package de.cadentem.cave_dweller.util;

import de.cadentem.cave_dweller.CaveDweller;
import de.cadentem.cave_dweller.config.ServerConfig;
import net.minecraft.entity.Entity;

import javax.annotation.Nullable;

public class Timer {
    @Nullable
    public Entity currentVictim;
    public int currentSpawn;
    public int currentNoise;
    public int targetSpawn;
    public int targetNoise;

    public Timer() {
        this.resetSpawnTimer();
        this.resetNoiseTimer();
    }

    public boolean isSpawnTimerReached() {
        if (Utils.isOnSurface(this.currentVictim)) {
            return this.currentSpawn >= (int) (this.targetSpawn * ServerConfig.SURFACE_TIMER_MULTIPLIER.get());
        }
        return this.currentSpawn >= this.targetSpawn;
    }

    public boolean isNoiseTimerReached() {
        if (Utils.isOnSurface(this.currentVictim)) {
            return this.currentNoise >= (int) (this.targetNoise * ServerConfig.SURFACE_TIMER_MULTIPLIER.get());
        }
        return this.currentNoise >= this.targetNoise;
    }

    public void resetNoiseTimer() {
        int min = ServerConfig.RESET_NOISE_MIN.get();
        int max = ServerConfig.RESET_NOISE_MAX.get();
        if (max < min) {
            int temp = min;
            min = max;
            max = temp;
            CaveDweller.LOG.error("Configuration for RESET_NOISE was wrong - max [{}] was smaller than min [{}]", max, min);
        }
        int noiseTimer = Utils.randomRange(CaveDweller.RANDOM, Utils.secondsToTicks(min), Utils.secondsToTicks(max + 1));
        this.currentNoise = 0;
        this.targetNoise = noiseTimer;
    }

    public void resetSpawnTimer() {
        int spawnTimer;
        if (CaveDweller.RANDOM.nextDouble() <= ServerConfig.CAN_SPAWN_COOLDOWN_CHANCE.get()) {
            spawnTimer = Utils.secondsToTicks(ServerConfig.CAN_SPAWN_COOLDOWN.get());
        } else {
            int min = ServerConfig.CAN_SPAWN_MIN.get();
            int max = ServerConfig.CAN_SPAWN_MAX.get();
            if (max < min) {
                int temp = min;
                min = max;
                max = temp;
                CaveDweller.LOG.error("Configuration for CAN_SPAWN was wrong - max [{}] was smaller than min [{}]", max, min);
            }
            spawnTimer = Utils.randomRange(CaveDweller.RANDOM, Utils.secondsToTicks(min), Utils.secondsToTicks(max + 1));
        }
        this.currentSpawn = 0;
        this.targetSpawn = spawnTimer;
    }

    @Override
    public String toString() {
        String name = this.currentVictim != null ? this.currentVictim.getName().getString() : "NONE";
        return name + " | " + this.currentSpawn + "/" + this.targetSpawn + " | " + this.currentNoise + "/" + this.targetNoise;
    }
}
