package Kyo.afkfish.fabric;

import Kyo.afkfish.AFKFishCore;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

public class FabricModAFKFish implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        AFKFishCore core = AFKFishCore.init(new FabricPlatformHelper());
        KeyMappingHelper.registerKeyMapping(core.getOpenGuiKey());
        ClientTickEvents.END_CLIENT_TICK.register(core::onClientTick);
    }
}
