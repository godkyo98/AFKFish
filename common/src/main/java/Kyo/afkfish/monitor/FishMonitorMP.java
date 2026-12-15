package Kyo.afkfish.monitor;

import Kyo.afkfish.AFKFish;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.projectile.FishingHook;

public interface FishMonitorMP {

    void hookTick(AFKFish afkFish, Minecraft minecraft, FishingHook hook);

    void handleHookRemoved();

    void handlePacket(AFKFish afkFish, Packet<?> packet, Minecraft minecraft);

}
