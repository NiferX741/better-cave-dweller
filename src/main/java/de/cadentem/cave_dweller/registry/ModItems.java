package de.cadentem.cave_dweller.registry;

import de.cadentem.cave_dweller.CaveDweller;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CaveDweller.MODID);
    public static final RegistryObject<Item> CAVE_DWELLER_SPAWN_EGG = ITEMS.register("cave_dweller_spawn_egg",
            () -> new ForgeSpawnEggItem(() -> ModEntityTypes.CAVE_DWELLER.get(), 0xC4C4C4, 790333, new Item.Properties().tab(ItemGroup.TAB_MISC)));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
