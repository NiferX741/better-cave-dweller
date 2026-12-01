package de.cadentem.cave_dweller.registry;

import de.cadentem.cave_dweller.CaveDweller;
import de.cadentem.cave_dweller.entities.CaveDwellerEntity;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModEntityTypes {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITIES, CaveDweller.MODID);
    public static final RegistryObject<EntityType<CaveDwellerEntity>> CAVE_DWELLER = ENTITY_TYPES.register("cave_dweller",
            () -> EntityType.Builder.of(CaveDwellerEntity::new, EntityClassification.MONSTER)
                    .sized(0.5F, 2.7F)
                    .clientTrackingRange(10)
                    .build(CaveDweller.MODID + ":cave_dweller"));

    public static void register(IEventBus bus) {
        ENTITY_TYPES.register(bus);
    }
}
