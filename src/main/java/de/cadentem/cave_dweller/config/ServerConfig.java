package de.cadentem.cave_dweller.config;

import net.minecraft.entity.Entity;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ServerConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;
    public static ForgeConfigSpec.IntValue CAN_SPAWN_MIN;
    public static ForgeConfigSpec.IntValue CAN_SPAWN_MAX;
    public static ForgeConfigSpec.IntValue CAN_SPAWN_COOLDOWN;
    public static ForgeConfigSpec.DoubleValue CAN_SPAWN_COOLDOWN_CHANCE;
    public static ForgeConfigSpec.IntValue RESET_NOISE_MIN;
    public static ForgeConfigSpec.IntValue RESET_NOISE_MAX;
    public static ForgeConfigSpec.IntValue TIME_UNTIL_LEAVE;
    public static ForgeConfigSpec.IntValue TIME_UNTIL_LEAVE_CHASE;
    public static ForgeConfigSpec.DoubleValue SURFACE_TIMER_MULTIPLIER;
    public static ForgeConfigSpec.DoubleValue SPAWN_CHANCE_PER_TICK;
    public static ForgeConfigSpec.ConfigValue<Integer> SPAWN_HEIGHT;
    public static ForgeConfigSpec.BooleanValue ALLOW_SURFACE_SPAWN;
    public static ForgeConfigSpec.IntValue SKY_LIGHT_LEVEL;
    public static ForgeConfigSpec.IntValue BLOCK_LIGHT_LEVEL;
    public static ForgeConfigSpec.IntValue MAXIMUM_AMOUNT;
    public static ForgeConfigSpec.IntValue SPAWN_DISTANCE;
    public static ForgeConfigSpec.BooleanValue CHECK_PATH_TO_SPAWN;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> DIMENSION_WHITELIST;
    public static ForgeConfigSpec.BooleanValue OVERRIDE_BIOME_DATAPACK_CONFIG;
    public static ForgeConfigSpec.BooleanValue SURFACE_BIOMES_IS_WHITELIST;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> SURFACE_BIOMES;
    public static ForgeConfigSpec.IntValue SPOTTING_RANGE;
    public static ForgeConfigSpec.BooleanValue CAN_DISABLE_SHIELDS;
    public static ForgeConfigSpec.BooleanValue CAN_CLIMB;
    public static ForgeConfigSpec.BooleanValue CAN_BREAK_DOOR;
    public static ForgeConfigSpec.IntValue BREAK_DOOR_TIME;
    public static ForgeConfigSpec.BooleanValue ALLOW_RIDING;
    public static ForgeConfigSpec.BooleanValue TARGET_INVISIBLE;
    public static ForgeConfigSpec.DoubleValue MAX_HEALTH;
    public static ForgeConfigSpec.DoubleValue ATTACK_DAMAGE;
    public static ForgeConfigSpec.DoubleValue ATTACK_SPEED;
    public static ForgeConfigSpec.DoubleValue MOVEMENT_SPEED;
    public static ForgeConfigSpec.DoubleValue DEPTH_STRIDER_BONUS;
    public static ForgeConfigSpec.BooleanValue ONLY_PLAY_NOISE_TO_TARGET;

    private static boolean resourcePredicate(Object element) {
        return element instanceof String && ((String) element).split(":").length == 2;
    }

    public static boolean isValidDimension(String key) {
        return DIMENSION_WHITELIST.get().contains(key);
    }

    public static boolean isInValidBiome(Entity entity) {
        if (entity == null || !(entity.level instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world = (ServerWorld) entity.level;
        Biome biome = world.getBiome(entity.blockPosition());
        boolean whitelist = SURFACE_BIOMES_IS_WHITELIST.get();
        boolean listed;
        if (OVERRIDE_BIOME_DATAPACK_CONFIG.get()) {
            ResourceLocation id = biome.getRegistryName();
            listed = id != null && SURFACE_BIOMES.get().contains(id.toString());
        } else {
            ResourceLocation id = biome.getRegistryName();
            listed = false;
            if (id != null) {
                RegistryKey<Biome> key = RegistryKey.create(Registry.BIOME_REGISTRY, id);
                listed = BiomeDictionary.hasType(key, BiomeDictionary.Type.SPOOKY);
            }
        }
        return whitelist && listed || !whitelist && !listed;
    }

    static {
        BUILDER.push("Timers");
        BUILDER.push("Spawn");
        CAN_SPAWN_MIN = BUILDER.comment("Minimum time between spawns in seconds").defineInRange("can_spawn_min", 300, 0, 86400);
        CAN_SPAWN_MAX = BUILDER.comment("Maximum time between spawns in seconds").defineInRange("can_spawn_max", 600, 0, 86400);
        CAN_SPAWN_COOLDOWN_CHANCE = BUILDER.comment("Chance for a spawn cooldown to occur").defineInRange("can_spawn_cooldown_chance", 0.4D, 0.0D, 1.0D);
        CAN_SPAWN_COOLDOWN = BUILDER.comment("Spawn cooldown length in seconds").defineInRange("can_spawn_cooldown", 1200, 0, 86400);
        BUILDER.pop();
        BUILDER.push("Noise");
        RESET_NOISE_MIN = BUILDER.comment("Minimum time between noise occurrences in seconds").defineInRange("reset_noise_min", 240, 0, 86400);
        RESET_NOISE_MAX = BUILDER.comment("Maximum time between noise occurrences in seconds").defineInRange("reset_noise_max", 360, 0, 86400);
        BUILDER.pop();
        BUILDER.push("Leave");
        TIME_UNTIL_LEAVE = BUILDER.comment("Time (in seconds) it takes for the Cave Dweller to leave").defineInRange("time_until_leave", 300, 1, 6000);
        TIME_UNTIL_LEAVE_CHASE = BUILDER.comment("Time (in seconds) it takes for the Cave Dweller to leave once a chase begins").defineInRange("time_until_leave_chase", 30, 1, 600);
        BUILDER.pop();
        SURFACE_TIMER_MULTIPLIER = BUILDER.comment("Modify the timers for the surface").defineInRange("surface_timer_multiplier", 1.0D, 0.0D, 5.0D);
        BUILDER.pop();
        BUILDER.push("Spawn Conditions");
        SPAWN_CHANCE_PER_TICK = BUILDER.comment("The spawn chance per tick (once the spawn timer is finished)").defineInRange("spawn_chance_per_tick", 0.005D, 0.0D, 1.0D);
        SPAWN_HEIGHT = BUILDER.comment("Depth at which the Cave Dweller can start to spawn").define("spawn_height", 40);
        ALLOW_SURFACE_SPAWN = BUILDER.comment("Whether the Cave Dweller can spawn on the surface or not").define("allow_surface_spawn", false);
        SKY_LIGHT_LEVEL = BUILDER.comment("The maximum sky light level the Cave Dweller can spawn at").defineInRange("sky_light_level", 8, 0, 15);
        BLOCK_LIGHT_LEVEL = BUILDER.comment("The maximum block light level the Cave Dweller can spawn at").defineInRange("block_light_level", 15, 0, 15);
        MAXIMUM_AMOUNT = BUILDER.comment("The maximum amount of cave dwellers which can exist at the same time").defineInRange("maximum_amount", 3, 0, 100);
        SPAWN_DISTANCE = BUILDER.comment("How close to players the cave dweller is allowed to spawn (in blocks)").defineInRange("spawn_distance", 16, 0, 64);
        CHECK_PATH_TO_SPAWN = BUILDER.comment("If set to true the cave dweller will try to find a spawn position with a possible path to the player").define("check_path_to_spawn", true);
        BUILDER.push("Dimensions");
        List<String> dimensions = new ArrayList<String>();
        dimensions.add("minecraft:overworld");
        DIMENSION_WHITELIST = BUILDER.comment("The dimensions where the Cave Dweller can spawn in (Whitelist)").defineList("dimension_whitelist", dimensions, ServerConfig::resourcePredicate);
        BUILDER.pop();
        BUILDER.push("Biomes");
        OVERRIDE_BIOME_DATAPACK_CONFIG = BUILDER.comment("Use the surface biome list instead of the spooky biome dictionary").define("override_biome_datapack_config", false);
        SURFACE_BIOMES_IS_WHITELIST = BUILDER.comment("Use the surface biome list either as white- or blacklist").define("surface_biomes_is_whitelist", true);
        SURFACE_BIOMES = BUILDER.comment("Either white- or blacklist of the surface biomes (modid:biome)").defineListAllowEmpty(Arrays.asList("Spawn Conditions", "Biomes", "surface_biomes"), () -> new ArrayList<String>(), ServerConfig::resourcePredicate);
        BUILDER.pop();
        BUILDER.pop();
        BUILDER.push("Behaviour");
        SPOTTING_RANGE = BUILDER.comment("The distance in blocks at which the Cave Dweller can detect whether a player is looking at it").defineInRange("spotting_range", 60, 0, 128);
        CAN_DISABLE_SHIELDS = BUILDER.comment("Whether it can disable shields or not").define("can_disable_shields", false);
        CAN_CLIMB = BUILDER.comment("Whether the cave dweller can climb or not").define("can_climb", true);
        CAN_BREAK_DOOR = BUILDER.comment("Whether the cave dweller can break down doors or not").define("can_break_door", true);
        BREAK_DOOR_TIME = BUILDER.comment("Time (in seconds) it takes the Cave Dweller to break down a door").defineInRange("break_door_time", 3, 1, 60);
        ALLOW_RIDING = BUILDER.comment("Allow the Cave Dweller to follow vanilla riding logic (e.g. boats)").define("allow_riding", false);
        TARGET_INVISIBLE = BUILDER.comment("Whether invisible players can be targets or not").define("target_invisible", true);
        BUILDER.pop();
        BUILDER.push("Attributes");
        MAX_HEALTH = BUILDER.comment("Maximum health").defineInRange("maximum_health", 60.0D, 1.0D, 100000.0D);
        ATTACK_DAMAGE = BUILDER.comment("Attack damage").defineInRange("attack_damage", 6.0D, 0.0D, 1000.0D);
        ATTACK_SPEED = BUILDER.comment("Attack speed").defineInRange("attack_speed", 0.35D, 0.0D, 10.0D);
        MOVEMENT_SPEED = BUILDER.comment("Movement speed").defineInRange("movement_speed", 0.5D, 0.0D, 5.0D);
        DEPTH_STRIDER_BONUS = BUILDER.comment("Depth Strider (movement speed in water) bonus").defineInRange("depth_strider_bonus", 1.5D, 0.0D, 3.0D);
        BUILDER.pop();
        BUILDER.push("Misc");
        ONLY_PLAY_NOISE_TO_TARGET = BUILDER.comment("Only play the ambient noises to the current spawn target").define("only_play_noise_to_target", false);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }
}
