package Kyo.afkfish.fabric;

import Kyo.afkfish.AFKFishCore;
import Kyo.afkfish.gui.AFKFishConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ModMenuApiAFKFish implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new AFKFishConfigScreen(AFKFishCore.getInstance(), parent);
    }
}
