package dev.mtplus.core;

/**
 * Narrow boundary implemented by a loader/version integration. All mutations are
 * delegated to the game's normal menu click machinery; this core never edits stacks.
 */
public interface InventoryPort {
    int slotCount();

    boolean isSlotValid(int slot);

    boolean isSlotEnabled(int slot);

    boolean hasCursorStack();

    boolean canPlaceCursorStack(int slot);

    boolean isCraftingResult(int slot);

    /** Starts vanilla's quick-craft transaction using the supplied mouse button. */
    void beginQuickCraft(int mouseButton);

    /** Adds a slot to vanilla's active quick-craft transaction. */
    void addQuickCraftSlot(int slot);

    /** Finishes vanilla's quick-craft transaction. */
    void endQuickCraft();

    /** Performs the game's standard slot click; quickMove means vanilla shift-click. */
    void clickSlot(int slot, int mouseButton, boolean quickMove);
}
