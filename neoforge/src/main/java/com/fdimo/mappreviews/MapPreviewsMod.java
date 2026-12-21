package com.fdimo.mappreviews;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class MapPreviewsMod {

    public MapPreviewsMod(IEventBus eventBus) {
        CommonClass.init();
    }
}
