package de.cadentem.cave_dweller.network;

import de.cadentem.cave_dweller.client.HandleCaveSound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class CaveSound {
    public final ResourceLocation soundResource;
    public final BlockPos position;
    public final float volume;
    public final float pitch;

    public CaveSound(ResourceLocation soundResource, BlockPos position, float volume, float pitch) {
        this.soundResource = soundResource;
        this.position = position;
        this.volume = volume;
        this.pitch = pitch;
    }

    public void encode(PacketBuffer buffer) {
        buffer.writeResourceLocation(this.soundResource);
        buffer.writeBlockPos(this.position);
        buffer.writeFloat(this.volume);
        buffer.writeFloat(this.pitch);
    }

    public static CaveSound decode(PacketBuffer buffer) {
        return new CaveSound(buffer.readResourceLocation(), buffer.readBlockPos(), buffer.readFloat(), buffer.readFloat());
    }

    public static void handle(CaveSound packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> HandleCaveSound.handle(packet));
        context.setPacketHandled(true);
    }
}
