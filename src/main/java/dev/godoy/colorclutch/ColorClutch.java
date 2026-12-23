package dev.godoy.colorclutch;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ColorClutch implements ModInitializer {
    public static final String MOD_ID = "colorclutch";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ColorClutchConfig.load();
        ServerTickEvents.END_SERVER_TICK.register(ColorClutchManager::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(ColorClutchManager::restoreAll);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                ColorClutchCommands.register(dispatcher));
        LOGGER.info("Color Clutch initialized.");
    }
}
