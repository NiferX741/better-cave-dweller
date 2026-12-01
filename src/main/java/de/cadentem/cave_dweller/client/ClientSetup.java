package de.cadentem.cave_dweller.client;

import de.cadentem.cave_dweller.CaveDweller;
import de.cadentem.cave_dweller.registry.ModEntityTypes;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = CaveDweller.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void client(FMLClientSetupEvent event) {
        // Register during the event itself. enqueueWork runs after Forge copies
        // RenderingRegistry into EntityRendererManager, so a late registration
        // leaves this entity with a null renderer and crashes on render.
        RenderingRegistry.registerEntityRenderingHandler(ModEntityTypes.CAVE_DWELLER.get(), CaveDwellerRenderer::new);
    }
}
