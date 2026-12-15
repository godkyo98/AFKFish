package Kyo.afkfish.neoforge;

import Kyo.afkfish.AFKFishCore;
import Kyo.afkfish.gui.AFKFishConfigScreen;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = AFKFishCore.MOD_ID, dist = Dist.CLIENT)
public class NeoForgeModAFKFish {

    public NeoForgeModAFKFish(IEventBus modEventBus, ModContainer container) {
        AFKFishCore core = AFKFishCore.init(new NeoForgePlatformHelper());

        modEventBus.addListener((RegisterKeyMappingsEvent event) ->
                event.register(core.getOpenGuiKey())
        );

        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) ->
                core.onClientTick(Minecraft.getInstance())
        );

        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                (client, parent) -> new AFKFishConfigScreen(core, parent)
        );
    }
}
