package com.drypted.lifesteal;

import com.drypted.lifesteal.command.LifestealCommands;
import com.drypted.lifesteal.config.LifestealConfigManager;
import com.drypted.lifesteal.event.LifestealEvents;
import com.drypted.lifesteal.recipe.ModRecipes;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public class Lifesteal implements ModInitializer {
    public static final String MOD_ID = "lifesteal";

    @Override
    public void onInitialize() {
        LifestealEvents.register();
        LifestealCommands.register();
        ModRecipes.register();

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            LifestealConfigManager.load(server);
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            LifestealConfigManager.save(server);
        });
    }
}
