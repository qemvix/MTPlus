package dev.mtplus.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Fabric client entry point for modern Minecraft releases. */
public final class MTPlusFabric implements ClientModInitializer {
    public static final String MOD_ID = "mtplus";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        ScreenEvents.BEFORE_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof AbstractContainerScreen<?> containerScreen)) {
                return;
            }
            FabricInventoryAdapter.ScreenGestureState state = FabricInventoryAdapter.createState(containerScreen);
            ScreenMouseEvents.allowMouseClick(screen).register((current, event) ->
                    !FabricInventoryAdapter.mouseClicked(state, event));
            ScreenMouseEvents.allowMouseDrag(screen).register((current, event, deltaX, deltaY) ->
                    !FabricInventoryAdapter.mouseDragged(state, event));
            ScreenMouseEvents.allowMouseRelease(screen).register((current, event) ->
                    !FabricInventoryAdapter.mouseReleased(state, event));
            ScreenEvents.remove(screen).register(removed -> FabricInventoryAdapter.screenRemoved(state));
        });
        LOGGER.info("MT+ Fabric client initialized");
    }
}
