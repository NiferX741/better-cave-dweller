package de.cadentem.cave_dweller.events;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import de.cadentem.cave_dweller.CaveDweller;
import de.cadentem.cave_dweller.config.ServerConfig;
import de.cadentem.cave_dweller.entities.CaveDwellerEntity;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.ISuggestionProvider;
import net.minecraft.command.arguments.DimensionArgument;
import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = CaveDweller.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeEvents {
    public static final ConcurrentHashMap<Integer, Integer> HIT_COUNTER = new ConcurrentHashMap<Integer, Integer>();

    @SubscribeEvent
    public static void handleHurt(LivingAttackEvent event) {
        if (!(event.getEntityLiving() instanceof CaveDwellerEntity)) {
            return;
        }
        CaveDwellerEntity caveDweller = (CaveDwellerEntity) event.getEntityLiving();
        DamageSource source = event.getSource();
        boolean skipDamage = source == DamageSource.DROWN || source == DamageSource.OUT_OF_WORLD || source == DamageSource.IN_WALL;
        boolean increaseCounter = source == DamageSource.DROWN || source == DamageSource.OUT_OF_WORLD;
        if (skipDamage) {
            if (increaseCounter && !caveDweller.level.isClientSide) {
                HIT_COUNTER.merge(caveDweller.getId(), 1, Integer::sum);
                if (HIT_COUNTER.get(caveDweller.getId()) > 5) {
                    HIT_COUNTER.remove(caveDweller.getId());
                    boolean couldTeleport = caveDweller.teleportToTarget();
                    caveDweller.hurtMarked = true;
                    if (!couldTeleport) {
                        String key = caveDweller.level.dimension().location().toString();
                        if (ServerConfig.isValidDimension(key)) {
                            int spawnDelta = (int) (ServerConfig.CAN_SPAWN_MIN.get() * 0.3D);
                            int noiseDelta = (int) (ServerConfig.RESET_NOISE_MIN.get() * 0.3D);
                            CaveDweller.speedUpTimers(key, spawnDelta, noiseDelta);
                        }
                        caveDweller.disappear();
                    }
                }
            }
            event.setCanceled(true);
        } else if (source == DamageSource.FALL) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void handleKnockback(LivingKnockBackEvent event) {
        if (event.getEntityLiving() instanceof CaveDwellerEntity && ((CaveDwellerEntity) event.getEntityLiving()).isClimbing()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("cave_dweller").requires(source -> source.hasPermission(2))
                .then(Commands.literal("fast_forward")
                        .then(Commands.argument("dimension", DimensionArgument.dimension())
                                .then(Commands.argument("spawn_delta_ticks", IntegerArgumentType.integer())
                                        .then(Commands.argument("noise_delta_ticks", IntegerArgumentType.integer())
                                                .executes(context -> {
                                                    ServerWorld dimension = DimensionArgument.getDimension(context, "dimension");
                                                    String key = dimension.dimension().location().toString();
                                                    int spawnDelta = IntegerArgumentType.getInteger(context, "spawn_delta_ticks");
                                                    int noiseDelta = IntegerArgumentType.getInteger(context, "noise_delta_ticks");
                                                    CommandSource source = context.getSource();
                                                    if (CaveDweller.speedUpTimers(key, spawnDelta, noiseDelta)) {
                                                        source.sendSuccess(new StringTextComponent("Timer has been successfully changed"), true);
                                                    } else {
                                                        source.sendFailure(new StringTextComponent("Timer for dimension [" + key + "] does not exist"));
                                                    }
                                                    return 1;
                                                })))))
                .then(Commands.literal("get_target")
                        .then(Commands.argument("dimension", DimensionArgument.dimension())
                                .executes(context -> {
                                    String key = DimensionArgument.getDimension(context, "dimension").dimension().location().toString();
                                    Entity victim = CaveDweller.getCurrentVictim(key);
                                    CommandSource source = context.getSource();
                                    if (victim != null) {
                                        source.sendSuccess(new StringTextComponent(victim.toString()), true);
                                    } else {
                                        source.sendFailure(new StringTextComponent("Timer for dimension [" + key + "] does not exist or has no target"));
                                    }
                                    return 1;
                                })))
                .then(Commands.literal("get_timer")
                        .then(Commands.argument("dimension", DimensionArgument.dimension())
                                .then(Commands.argument("type", StringArgumentType.string())
                                        .suggests((context, builder) -> ISuggestionProvider.suggest(new String[]{"spawn", "noise"}, builder))
                                        .executes(context -> {
                                            String key = DimensionArgument.getDimension(context, "dimension").dimension().location().toString();
                                            String type = StringArgumentType.getString(context, "type");
                                            com.mojang.datafixers.util.Pair<Integer, Integer> timer = CaveDweller.getTimer(key, type);
                                            CommandSource source = context.getSource();
                                            if (timer.getFirst() != -1 && timer.getSecond() != -1) {
                                                double currentSeconds = timer.getFirst() / 20.0D;
                                                double targetSeconds = timer.getSecond() / 20.0D;
                                                source.sendSuccess(new StringTextComponent(currentSeconds + " / " + targetSeconds + " seconds"), true);
                                            } else {
                                                source.sendFailure(new StringTextComponent("Timer for dimension [" + key + "] does not exist"));
                                            }
                                            return 1;
                                        })))));
    }
}
