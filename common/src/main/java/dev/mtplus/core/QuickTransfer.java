package dev.mtplus.core;

/** Safe one-slot quick transfer routed through the game's ordinary shift-click. */
public final class QuickTransfer {
    private QuickTransfer() { }

    /**
     * Requests the host menu's native quick-move action. The game/server decides
     * whether the stack can move and where it belongs; this class never moves it.
     */
    public static boolean move(InventoryPort inventory, int slot, boolean screenSupported) {
        if (!screenSupported || slot < 0 || slot >= inventory.slotCount()
                || !inventory.isSlotValid(slot) || !inventory.isSlotEnabled(slot)
                || inventory.hasCursorStack() || inventory.isCraftingResult(slot)) {
            return false;
        }
        inventory.clickSlot(slot, 0, true);
        return true;
    }
}
