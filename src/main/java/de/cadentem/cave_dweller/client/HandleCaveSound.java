package de.cadentem.cave_dweller.client;

import de.cadentem.cave_dweller.CaveDweller;
import de.cadentem.cave_dweller.network.CaveSound;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.registries.ForgeRegistries;

public class HandleCaveSound {
    public static void handle(CaveSound packet) {
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(packet.soundResource);
        if (sound == null) {
            CaveDweller.LOG.error("Sound Event [{}] was null while handling packet", packet.soundResource);
            return;
        }
        Minecraft.getInstance().getSoundManager().play(new SimpleSound(sound, SoundCategory.AMBIENT, packet.volume, packet.pitch, packet.position));
    }
}
