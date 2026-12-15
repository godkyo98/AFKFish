package Kyo.afkfish.mixin;

import Kyo.afkfish.AFKFishCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.CommonListenerCookie;
import net.minecraft.network.Connection;
import net.minecraft.network.TickablePacketListener;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class MixinClientPlayNetworkHandler extends ClientCommonPacketListenerImpl implements TickablePacketListener, ClientGamePacketListener {
    protected MixinClientPlayNetworkHandler(Minecraft client, Connection connection, CommonListenerCookie connectionState) {
        super(client, connection, connectionState);
    }

    @Inject(method = "handleSoundEvent", at = @At("HEAD"))
    public void onPlaySound(ClientboundSoundPacket soundPacket, CallbackInfo ci) {
        if (minecraft.isSameThread() && AFKFishCore.getInstance() != null) {
            AFKFishCore.getInstance().handlePacket(soundPacket);
        }
    }

    @Inject(method = "handleSoundEntityEvent", at = @At("HEAD"))
    public void onPlayEntitySound(ClientboundSoundEntityPacket soundEntityPacket, CallbackInfo ci) {
        if (minecraft.isSameThread() && AFKFishCore.getInstance() != null) {
            AFKFishCore.getInstance().handlePacket(soundEntityPacket);
        }
    }

    @Inject(method = "handleSetEntityMotion", at = @At("HEAD"))
    public void onVelocityUpdate(ClientboundSetEntityMotionPacket velocityPacket, CallbackInfo ci) {
        if (minecraft.isSameThread() && AFKFishCore.getInstance() != null) {
            AFKFishCore.getInstance().handlePacket(velocityPacket);
        }
    }

    @Inject(method = "handleSystemChat", at = @At("HEAD"))
    public void onChatMessage(ClientboundSystemChatPacket chatPacket, CallbackInfo ci) {
        if (minecraft.isSameThread() && AFKFishCore.getInstance() != null) {
            AFKFishCore.getInstance().handleChat(chatPacket);
        }
    }
}
