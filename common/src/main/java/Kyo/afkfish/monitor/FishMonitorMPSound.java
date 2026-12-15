package Kyo.afkfish.monitor;

import Kyo.afkfish.AFKFish;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FishingHook;

public class FishMonitorMPSound implements FishMonitorMP {

    public static final double HOOKSOUND_DISTANCESQ_THRESHOLD = 25D;
    private static final Identifier SPLASH_SOUND_ID = SoundEvents.FISHING_BOBBER_SPLASH.location();

    @Override
    public void hookTick(AFKFish afkFish, Minecraft minecraft, FishingHook hook) {
    }

    @Override
    public void handleHookRemoved() {
    }

    @Override
    public void handlePacket(AFKFish afkFish, Packet<?> packet, Minecraft minecraft) {
        if (minecraft == null || minecraft.player == null || minecraft.player.fishing == null) {
            return;
        }
        FishingHook hook = minecraft.player.fishing;

        if (packet instanceof ClientboundSoundPacket soundPacket) {
            if (isSplashSound(soundPacket.getSound().value())) {
                if (hook.distanceToSqr(soundPacket.getX(), soundPacket.getY(), soundPacket.getZ()) < HOOKSOUND_DISTANCESQ_THRESHOLD) {
                    afkFish.catchFish();
                }
            }
        } else if (packet instanceof ClientboundSoundEntityPacket soundEntityPacket) {
            if (isSplashSound(soundEntityPacket.getSound().value())) {
                if (soundEntityPacket.getId() == hook.getId()) {
                    afkFish.catchFish();
                } else if (minecraft.level != null) {
                    Entity sourceEntity = minecraft.level.getEntity(soundEntityPacket.getId());
                    if (sourceEntity != null && hook.distanceToSqr(sourceEntity) < HOOKSOUND_DISTANCESQ_THRESHOLD) {
                        afkFish.catchFish();
                    }
                }
            }
        }
    }

    private static boolean isSplashSound(SoundEvent soundEvent) {
        return SPLASH_SOUND_ID.equals(soundEvent.location());
    }
}
