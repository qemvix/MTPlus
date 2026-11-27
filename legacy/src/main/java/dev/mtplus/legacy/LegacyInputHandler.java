package dev.mtplus.legacy;

import dev.mtplus.core.DragController;
import dev.mtplus.core.InventoryPort;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Mouse;

/** Cancels vanilla click only when MT+ owns a supported inventory gesture. */
final class LegacyInputHandler {
    private final DragController drag = new DragController();
    private final LegacyInventoryPort port = new LegacyInventoryPort();
    private GuiContainer screen;
    private int armedButton = -1;
    private int activeButton = -1;
    private int sourceSlot = -1;
    private int lastSlot = -1;
    private boolean started;
    private boolean shiftMove;

    @SubscribeEvent
    public void onMousePre(GuiScreenEvent.MouseInputEvent.Pre event) {
        if (!(event.gui instanceof GuiContainer) || !isSupported((GuiContainer) event.gui)) {
            if (event.gui == screen) reset();
            return;
        }
        GuiContainer current = (GuiContainer) event.gui;
        if (screen != current) {
            reset();
            screen = current;
        }
        if (!Mouse.getEventButtonState()) return;
        int button = Mouse.getEventButton();
        if (button != 0 && button != 1) return;
        Slot slot = hovered(current);
        if (slot == null || slot.slotNumber < 0 || slot.slotNumber >= port.slotCount()) return;

        boolean left = button == 0;
        if (started) return;
        boolean cursorEmpty = !port.hasCursorStack();
        boolean shiftDown = isShiftDown();
        if (left && (!cursorEmpty || (shiftDown ? !LegacyConfig.shiftDrag : !LegacyConfig.leftDrag))) return;
        if (!left && (cursorEmpty || !LegacyConfig.rightDrag || !port.canTweak(slot.slotNumber, false, true))) return;
        if (left && !slot.getHasStack()) return;
        if (port.isCraftingResult(slot.slotNumber)) return;

        armedButton = button;
        sourceSlot = slot.slotNumber;
        lastSlot = sourceSlot;
        activeButton = -1;
        started = false;
        if (!left) {
            // Delay the source-slot right click until the pointer leaves it, like vanilla mouse-drag input.
            activeButton = button;
            started = true;
        } else if (shiftDown && LegacyConfig.shiftDrag) {
            if (!drag.begin(port, sourceSlot, DragController.Button.LEFT, true, true)) return;
            shiftMove = true;
            activeButton = button;
            started = true;
        } else {
            if (!drag.beginTweakGesture(port, sourceSlot, DragController.Button.LEFT, false, true)) return;
            // Reproduce the first vanilla pickup using its ordinary click transaction.
            port.clickSlot(sourceSlot, button, false);
            started = true;
            activeButton = button;
        }
        event.setCanceled(true);
    }

    @SubscribeEvent
    public void onMousePost(GuiScreenEvent.MouseInputEvent.Post event) {
        if (!(event.gui instanceof GuiContainer) || event.gui != screen) return;
        int button = Mouse.getEventButton();
        if (Mouse.getEventButtonState()) return;
        if (button == activeButton && started) {
            if (button == 1 && !drag.isActive() && port.canTweak(sourceSlot, false, true)) {
                port.performTweak(sourceSlot, false, true);
            }
            drag.end(port);
            resetGesture();
        } else if (button == armedButton) {
            resetGesture();
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        tick();
    }

    void tick() {
        if (!started || screen == null) return;
        if (Minecraft.getMinecraft().currentScreen != screen || !isSupported(screen)) {
            drag.cancel(port);
            reset();
            return;
        }
        if (!Mouse.isButtonDown(armedButton)) {
            drag.end(port);
            resetGesture();
            return;
        }
        boolean shift = isShiftDown();
        if (shiftMove && !shift) {
            drag.cancel(port);
            resetGesture();
            return;
        }
        if (armedButton == 0 && shift && !LegacyConfig.shiftDrag) {
            drag.cancel(port);
            resetGesture();
            return;
        }
        if (armedButton == 1 && !LegacyConfig.rightDrag) {
            drag.cancel(port);
            resetGesture();
            return;
        }
        Slot slot = hovered(screen);
        if (slot != null && (slot.slotNumber < 0 || slot.slotNumber >= port.slotCount())) return;
        if (slot != null && slot.slotNumber == lastSlot) return;
        if (armedButton == 1 && !drag.isActive()) {
            if (!drag.beginTweakGesture(port, sourceSlot, DragController.Button.RIGHT, false, true)) {
                resetGesture();
                return;
            }
            port.performTweak(sourceSlot, false, true);
            cancelVanillaRightDrag(screen);
        }
        if (slot == null) return;
        if (drag.move(port, slot.slotNumber, shift)
                || drag.isActive() && slot.slotNumber != lastSlot) lastSlot = slot.slotNumber;
    }

    private Slot hovered(GuiContainer gui) {
        return gui.getSlotUnderMouse();
    }

    private static void cancelVanillaRightDrag(GuiContainer gui) {
        try {
            java.lang.reflect.Field dragSplitting = GuiContainer.class.getDeclaredField("dragSplitting");
            dragSplitting.setAccessible(true);
            dragSplitting.setBoolean(gui, false);
            java.lang.reflect.Field slots = GuiContainer.class.getDeclaredField("dragSplittingSlots");
            slots.setAccessible(true);
            ((java.util.Set<?>) slots.get(gui)).clear();
        } catch (ReflectiveOperationException ignored) {
            // Vanilla 1.8.9 Forge uses these MCP fields; if unavailable, leave its drag state alone.
        }
    }

    private static boolean isSupported(GuiContainer gui) {
        return gui.inventorySlots != null && gui.inventorySlots.inventorySlots != null;
    }

    private static boolean isShiftDown() {
        return org.lwjgl.input.Keyboard.isKeyDown(org.lwjgl.input.Keyboard.KEY_LSHIFT)
                || org.lwjgl.input.Keyboard.isKeyDown(org.lwjgl.input.Keyboard.KEY_RSHIFT);
    }

    private void resetGesture() {
        armedButton = activeButton = sourceSlot = lastSlot = -1;
        started = false;
        shiftMove = false;
    }

    private void reset() {
        if (drag.isActive()) drag.cancel(port);
        screen = null;
        resetGesture();
    }
}
