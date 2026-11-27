package dev.mtplus.core;

/** Stateful, allocation-free drag gesture recognizer shared by loader adapters. */
public final class DragController {
    public enum Button { LEFT, RIGHT }

    private enum Mode { IDLE, QUICK_CRAFT, QUICK_MOVE }

    private Mode mode = Mode.IDLE;
    private int button;
    private int lastSlot = -1;
    private boolean active;

    /**
     * Begins a gesture on a real slot. Left drag distributes held items through
     * vanilla quick-craft; right drag uses vanilla's one-item-per-slot mode.
     * Empty cursor starts a quick-move gesture when shift is held.
     */
    public boolean begin(InventoryPort inventory, int slot, Button mouseButton,
                         boolean shiftDown, boolean screenSupported) {
        finish(inventory);
        if (!screenSupported || !valid(inventory, slot)) return false;

        if (inventory.hasCursorStack()) {
            mode = Mode.QUICK_CRAFT;
            button = mouseButton == Button.RIGHT ? 1 : 0;
            inventory.beginQuickCraft(button);
            add(inventory, slot);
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

    /** Updates only when the pointer enters a new slot; repeated frame events are ignored. */
    public boolean move(InventoryPort inventory, int slot) {
        if (!active || !valid(inventory, slot) || slot == lastSlot) return false;
        if (mode == Mode.QUICK_CRAFT) {
            if (!inventory.hasCursorStack() || inventory.isCraftingResult(slot)
                    || !inventory.canPlaceCursorStack(slot)) return false;
            add(inventory, slot);
            return true;
        }
        if (mode == Mode.QUICK_MOVE) {
            if (inventory.isCraftingResult(slot)) return false;
            lastSlot = slot;
            inventory.clickSlot(slot, button, true);
            return true;
        }
        return false;
    }

    /** Ends the gesture and commits vanilla quick-craft exactly once. */
    public boolean end(InventoryPort inventory) {
        if (!active) return false;
        boolean quickCraft = mode == Mode.QUICK_CRAFT;
        if (quickCraft) inventory.endQuickCraft();
        reset();
        return true;
    }

    /** Cancels state on screen close, focus loss, or adapter invalidation. */
    public void cancel(InventoryPort inventory) {
        finish(inventory);
    }

    public boolean isActive() { return active; }

    private void add(InventoryPort inventory, int slot) {
        lastSlot = slot;
        inventory.addQuickCraftSlot(slot);
    }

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
        active = false;
    }
}
