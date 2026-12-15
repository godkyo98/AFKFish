package Kyo.afkfish;

import Kyo.afkfish.config.Config;
import Kyo.afkfish.config.ConfigManager;
import Kyo.afkfish.gui.AFKFishConfigScreen;
import Kyo.afkfish.platform.PlatformHelper;
import Kyo.afkfish.scheduler.AFKFishScheduler;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.world.entity.Entity;

public class AFKFishCore {

    public static final String MOD_ID = "afkfish";

    private static AFKFishCore instance;

    private final ConfigManager configManager;
    private final AFKFishScheduler scheduler;
    private final AFKFish afkFish;
    private final KeyMapping openGuiKey;

    private AFKFishCore(PlatformHelper platform) {
        this.configManager = new ConfigManager(platform.getConfigDir());
        this.openGuiKey = new KeyMapping(
                "key.afkfish.open_gui",
                InputConstants.KEY_V,
                KeyMapping.Category.MISC
        );
        this.scheduler = new AFKFishScheduler(this);
        this.afkFish = new AFKFish(this);
    }

    public static AFKFishCore init(PlatformHelper platform) {
        if (instance == null) {
            instance = new AFKFishCore(platform);
        }
        return instance;
    }

    public static AFKFishCore getInstance() {
        return instance;
    }

    public KeyMapping getOpenGuiKey() {
        return openGuiKey;
    }

    public void onClientTick(Minecraft client) {
        while (openGuiKey.consumeClick()) {
            client.gui.setScreen(new AFKFishConfigScreen(this, client.gui.screen()));
        }
        afkFish.tick(client);
        scheduler.tick(client);
    }

    /**
     * Mixin callback for Sound and EntityVelocity packets (multiplayer detection)
     */
    public void handlePacket(Packet<?> packet) {
        afkFish.handlePacket(packet);
    }

    /**
     * Mixin callback for chat packets
     */
    public void handleChat(ClientboundSystemChatPacket packet) {
        afkFish.handleChat(packet);
    }

    /**
     * Mixin callback for catchingFish method of FishingHook (singleplayer detection)
     */
    public void tickFishingLogic(Entity owner, int ticksCatchable) {
        afkFish.tickFishingLogic(owner, ticksCatchable);
    }

    public AFKFish getAFKFish() {
        return afkFish;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public Config getConfig() {
        return configManager.getConfig();
    }

    public AFKFishScheduler getScheduler() {
        return scheduler;
    }
}
