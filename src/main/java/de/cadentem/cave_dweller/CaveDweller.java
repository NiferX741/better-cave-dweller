package de.cadentem.cave_dweller;

import com.mojang.datafixers.util.Pair;
import de.cadentem.cave_dweller.config.ClientConfig;
import de.cadentem.cave_dweller.config.ServerConfig;
import de.cadentem.cave_dweller.entities.CaveDwellerEntity;
import de.cadentem.cave_dweller.network.CaveSound;
import de.cadentem.cave_dweller.network.NetworkHandler;
import de.cadentem.cave_dweller.registry.ModEntityTypes;
import de.cadentem.cave_dweller.registry.ModItems;
import de.cadentem.cave_dweller.registry.ModSounds;
import de.cadentem.cave_dweller.util.Timer;
import de.cadentem.cave_dweller.util.Utils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.server.FMLServerStartedEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.network.PacketDistributor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import software.bernie.geckolib3.GeckoLib;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Mod(CaveDweller.MODID)
public class CaveDweller {
    public static final String MODID = "cave_dweller";
    public static final Logger LOG = LogManager.getLogger();
    public static final Random RANDOM = new Random();
    private static final HashMap<String, Timer> TIMERS = new HashMap<String, Timer>();
    public static boolean RELOAD_ALL = false;

    public CaveDweller() {
        GeckoLib.initialize();
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.addListener(this::commonSetup);
        ModItems.register(bus);
        ModSounds.register(bus);
        ModEntityTypes.register(bus);
        MinecraftForge.EVENT_BUS.register(this);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        NetworkHandler.register();
    }

    @SubscribeEvent
    public void serverStartup(FMLServerStartedEvent event) {
        RELOAD_ALL = true;
    }

    @SubscribeEvent
    public void serverTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !(event.world instanceof ServerWorld)) {
            return;
        }
        if (RELOAD_ALL) {
            TIMERS.clear();
            RELOAD_ALL = false;
        }
        String key = event.world.dimension().location().toString();
        if (TIMERS.get(key) == null && ServerConfig.DIMENSION_WHITELIST.get().contains(key)) {
            TIMERS.put(key, new Timer());
        }
        if (TIMERS.get(key) != null) {
            this.handleLogic((ServerWorld) event.world);
        }
    }

    private void handleLogic(ServerWorld level) {
        List<ServerPlayerEntity> players = new ArrayList<ServerPlayerEntity>();
        for (ServerPlayerEntity player : level.players()) {
            if (this.isRelevantPlayer(player)) {
                players.add(player);
            }
        }
        if (players.isEmpty()) {
            return;
        }
        String key = level.dimension().location().toString();
        Timer timer = TIMERS.get(key);
        boolean victimMissing = true;
        if (timer.currentVictim != null) {
            for (ServerPlayerEntity player : players) {
                if (player.getUUID().equals(timer.currentVictim.getUUID())) {
                    victimMissing = false;
                    break;
                }
            }
        }
        if (victimMissing) {
            timer.currentVictim = players.get(RANDOM.nextInt(players.size()));
        }
        int caveDwellerCount = 0;
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof CaveDwellerEntity) {
                caveDwellerCount++;
            }
        }
        timer.currentSpawn++;
        timer.currentNoise++;
        if (timer.isNoiseTimerReached() && (caveDwellerCount > 0 || timer.currentSpawn >= Utils.secondsToTicks(ServerConfig.CAN_SPAWN_MAX.get()) / 2)) {
            this.playCaveSoundToSpelunkers(players, timer);
        }
        if (timer.isSpawnTimerReached() && caveDwellerCount < ServerConfig.MAXIMUM_AMOUNT.get() && RANDOM.nextDouble() <= ServerConfig.SPAWN_CHANCE_PER_TICK.get() && timer.currentVictim != null) {
            Optional<CaveDwellerEntity> spawned = Utils.trySpawnMob(timer.currentVictim, ModEntityTypes.CAVE_DWELLER.get(), level, timer.currentVictim.blockPosition(), 40, 35, 6);
            if (spawned.isPresent()) {
                this.playCaveSoundToSpelunkers(players, timer);
                CaveDwellerEntity caveDweller = spawned.get();
                caveDweller.setInvisible(true);
                caveDweller.hasSpawned = true;
                timer.resetSpawnTimer();
            } else {
                timer.currentVictim = null;
            }
        }
    }

    private void playCaveSoundToSpelunkers(List<ServerPlayerEntity> players, Timer timer) {
        Entity currentVictim = timer.currentVictim;
        if (currentVictim == null) {
            return;
        }
        SoundEvent sound;
        switch (RANDOM.nextInt(4)) {
            case 1:
                sound = ModSounds.CAVENOISE_2.get();
                break;
            case 2:
                sound = ModSounds.CAVENOISE_3.get();
                break;
            case 3:
                sound = ModSounds.CAVENOISE_4.get();
                break;
            default:
                sound = ModSounds.CAVENOISE_1.get();
                break;
        }
        ResourceLocation location = sound.getRegistryName();
        for (ServerPlayerEntity player : players) {
            if (!ServerConfig.ONLY_PLAY_NOISE_TO_TARGET.get() || player.getUUID().equals(currentVictim.getUUID())) {
                NetworkHandler.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new CaveSound(location, currentVictim.blockPosition(), 2.0F, 1.0F));
            }
        }
        timer.resetNoiseTimer();
    }

    private boolean isRelevantPlayer(ServerPlayerEntity player) {
        if (!Utils.isValidTarget(player)) {
            return false;
        }
        if (player.position().y > ServerConfig.SPAWN_HEIGHT.get()) {
            return false;
        }
        ServerWorld world = player.getServer().getLevel(player.level.dimension());
        if (world == null) {
            world = (ServerWorld) player.level;
        }
        int sky = world.getBrightness(LightType.SKY, player.blockPosition()) - world.getSkyDarken();
        float sunAngle = world.getTimeOfDay(1.0F);
        if (sky > 0) {
            float wrap = sunAngle < (float) Math.PI ? 0.0F : ((float) Math.PI * 2.0F);
            sunAngle += (wrap - sunAngle) * 0.2F;
            sky = Math.round(sky * MathHelper.cos(sunAngle));
        }
        sky = MathHelper.clamp(sky, 0, 15);
        if (sky > ServerConfig.SKY_LIGHT_LEVEL.get()) {
            return false;
        }
        if (world.getBrightness(LightType.BLOCK, player.blockPosition()) > ServerConfig.BLOCK_LIGHT_LEVEL.get()) {
            return false;
        }
        if (!Utils.isOnSurface(player)) {
            return true;
        }
        if (!ServerConfig.ALLOW_SURFACE_SPAWN.get()) {
            return false;
        }
        return ServerConfig.isInValidBiome(player);
    }

    public static boolean speedUpTimers(String key, int spawnDelta, int noiseDelta) {
        Timer timer = TIMERS.get(key);
        LOG.debug("Speeding up timers for the dimension [{}], timer: [{}]", key, timer);
        if (timer == null) {
            return false;
        }
        timer.currentSpawn += spawnDelta;
        timer.currentNoise += noiseDelta;
        return true;
    }

    public static Pair<Integer, Integer> getTimer(String key, String type) {
        Timer timer = TIMERS.get(key);
        int current = -1;
        int target = -1;
        if (timer != null) {
            if ("spawn".equals(type)) {
                current = timer.currentSpawn;
                target = timer.targetSpawn;
            } else if ("noise".equals(type)) {
                current = timer.currentNoise;
                target = timer.targetNoise;
            }
        }
        return Pair.of(current, target);
    }

    @Nullable
    public static Entity getCurrentVictim(String key) {
        Timer timer = TIMERS.get(key);
        return timer != null ? timer.currentVictim : null;
    }
}
