package de.cadentem.cave_dweller.registry;

import de.cadentem.cave_dweller.CaveDweller;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, CaveDweller.MODID);
    public static final RegistryObject<SoundEvent> CAVENOISE_1 = register("cavenoise_1");
    public static final RegistryObject<SoundEvent> CAVENOISE_2 = register("cavenoise_2");
    public static final RegistryObject<SoundEvent> CAVENOISE_3 = register("cavenoise_3");
    public static final RegistryObject<SoundEvent> CAVENOISE_4 = register("cavenoise_4");
    public static final RegistryObject<SoundEvent> CHASE_STEP_1 = register("chase_step_1");
    public static final RegistryObject<SoundEvent> CHASE_STEP_2 = register("chase_step_2");
    public static final RegistryObject<SoundEvent> CHASE_STEP_3 = register("chase_step_3");
    public static final RegistryObject<SoundEvent> CHASE_STEP_4 = register("chase_step_4");
    public static final RegistryObject<SoundEvent> CHASE_1 = register("chase_1");
    public static final RegistryObject<SoundEvent> CHASE_2 = register("chase_2");
    public static final RegistryObject<SoundEvent> CHASE_3 = register("chase_3");
    public static final RegistryObject<SoundEvent> CHASE_4 = register("chase_4");
    public static final RegistryObject<SoundEvent> FLEE_1 = register("flee_1");
    public static final RegistryObject<SoundEvent> FLEE_2 = register("flee_2");
    public static final RegistryObject<SoundEvent> SPOTTED = register("spotted");
    public static final RegistryObject<SoundEvent> DISAPPEAR = register("disappear");
    public static final RegistryObject<SoundEvent> DWELLER_HURT_1 = register("dweller_hurt_1");
    public static final RegistryObject<SoundEvent> DWELLER_HURT_2 = register("dweller_hurt_2");
    public static final RegistryObject<SoundEvent> DWELLER_HURT_3 = register("dweller_hurt_3");
    public static final RegistryObject<SoundEvent> DWELLER_HURT_4 = register("dweller_hurt_4");
    public static final RegistryObject<SoundEvent> DWELLER_DEATH = register("dweller_death");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name, () -> new SoundEvent(new ResourceLocation(CaveDweller.MODID, name)));
    }

    public static void register(IEventBus bus) {
        SOUND_EVENTS.register(bus);
    }
}
