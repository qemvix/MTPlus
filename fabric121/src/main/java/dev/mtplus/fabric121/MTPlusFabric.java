package dev.mtplus.fabric121;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MTPlusFabric implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("mtplus");

    @Override
    public void onInitializeClient() {
        ScreenEvents.BEFORE_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof HandledScreen<?> handledScreen)) return;
            FabricInventoryAdapter.ScreenGestureState state = FabricInventoryAdapter.createState(handledScreen);
            ScreenMouseEvents.allowMouseClick(screen).register((current, click) ->
                    !FabricInventoryAdapter.mouseClicked(state, click));
            ScreenMouseEvents.allowMouseDrag(screen).register((current, click, deltaX, deltaY) ->
                    !FabricInventoryAdapter.mouseDragged(state, click));
            ScreenMouseEvents.allowMouseRelease(screen).register((current, click) ->
                    !FabricInventoryAdapter.mouseReleased(state, click));
            ScreenEvents.remove(screen).register(removed -> FabricInventoryAdapter.screenRemoved(state));
        });
        LOGGER.info("MT+ Fabric client initialized");
    }
}
