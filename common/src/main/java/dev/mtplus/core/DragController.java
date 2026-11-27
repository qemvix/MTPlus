package dev.mtplus.core;

/** Stateful, allocation-free drag gesture recognizer shared by loader adapters. */
public final class DragController {
    public enum Button { LEFT, RIGHT }

    private enum Mode { IDLE, QUICK_CRAFT, QUICK_MOVE, TWEAK_LEFT, TWEAK_RIGHT }

    private Mode mode = Mode.IDLE;
    private int button;
    private int lastSlot = -1;
    private boolean shiftDown;
    private boolean active;

    /**
     * Begins vanilla quick-craft when holding a stack, or shift quick-move when
     * the cursor is empty. All state changes go through the adapter port.
     */
    public boolean begin(InventoryPort inventory, int slot, Button mouseButton,
                         boolean shiftDown, boolean screenSupported) {
        finish(inventory);
        if (!screenSupported || !valid(inventory, slot)) return false;
        if (inventory.hasCursorStack()) {
            mode = Mode.QUICK_CRAFT;
            button = mouseButton == Button.RIGHT ? 1 : 0;
            inventory.beginQuickCraft(button);
            lastSlot = slot;
            active = true;
            return true;
        }
        if (shiftDown) {
            mode = Mode.QUICK_MOVE;
            button = mouseButton == Button.RIGHT ? 1 : 0;
            active = true;
            move(inventory, slot);
            return true;
        }
        return false;
    }

    /** Begins MouseTweaks-style per-slot drag actions, not vanilla quick-craft. */
    public boolean beginTweakGesture(InventoryPort inventory, int sourceSlot, Button mouseButton,
                                     boolean shiftDown, boolean screenSupported) {
        finish(inventory);
        if (!screenSupported) return false;
        mode = mouseButton == Button.RIGHT ? Mode.TWEAK_RIGHT : Mode.TWEAK_LEFT;
        button = mouseButton == Button.RIGHT ? 1 : 0;
        this.shiftDown = shiftDown;
        lastSlot = sourceSlot;
        active = true;
        return true;
    }

    /** Updates only when the pointer enters a new slot; repeated frame events are ignored. */
    public boolean move(InventoryPort inventory, int slot) {
        return move(inventory, slot, shiftDown);
    }

    /** Updates the shift modifier dynamically during a tweak gesture. */
    public boolean move(InventoryPort inventory, int slot, boolean shiftDown) {
        if (mode == Mode.TWEAK_LEFT || mode == Mode.TWEAK_RIGHT) this.shiftDown = shiftDown;
        if (!active || !valid(inventory, slot) || slot == lastSlot) return false;
        if (mode == Mode.QUICK_CRAFT) {
            if (!inventory.hasCursorStack() || inventory.isCraftingResult(slot)
                    || !inventory.canPlaceCursorStack(slot)) return false;
            lastSlot = slot;
            inventory.addQuickCraftSlot(slot);
            return true;
        }
        if (mode == Mode.QUICK_MOVE) {
            if (inventory.isCraftingResult(slot)) return false;
            lastSlot = slot;
            inventory.clickSlot(slot, button, true);
            return true;
        }
        if (mode == Mode.TWEAK_LEFT || mode == Mode.TWEAK_RIGHT) {
            if (!inventory.canTweak(slot, shiftDown, mode == Mode.TWEAK_RIGHT)) return false;
            lastSlot = slot;
            inventory.performTweak(slot, shiftDown, mode == Mode.TWEAK_RIGHT);
            return true;
        }
        return false;
    }

    /** Ends the gesture and commits vanilla quick-craft exactly once. */
    public boolean end(InventoryPort inventory) {
        if (!active) return false;
        if (mode == Mode.QUICK_CRAFT) inventory.endQuickCraft();
        reset();
        return true;
    }

    /** Cancels state on screen close, focus loss, or adapter invalidation. */
    public void cancel(InventoryPort inventory) {
        finish(inventory);
    }

    public boolean isActive() { return active; }

    private static boolean valid(InventoryPort inventory, int slot) {
        return slot >= 0 && slot < inventory.slotCount()
                && inventory.isSlotValid(slot) && inventory.isSlotEnabled(slot);
    }

    private void finish(InventoryPort inventory) {
        if (active && mode == Mode.QUICK_CRAFT) inventory.endQuickCraft();
        reset();
    }

    private void reset() {
        mode = Mode.IDLE;
        button = 0;
        lastSlot = -1;
        shiftDown = false;
        active = false;
    }
}
