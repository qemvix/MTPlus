package dev.mtplus.core;

/** Dependency-free regression tests; run by Gradle's testCore task. */
public final class CoreSelfTest {
    private CoreSelfTest() { }

    public static void main(String[] args) {
        leftDragUsesOneVanillaTransactionAndIgnoresDuplicateSlots();
        rightDragPassesRightButtonToVanilla();
        shiftDragQuickMovesOnlyNewValidSlots();
        unsupportedScreensAndInvalidSlotsAreIgnored();
        cancelClosesOpenGesture();
        quickTransferUsesVanillaAndRejectsUnsafeCases();
        tweakGestureIgnoresIneligibleSlotsAndRoutesEachButton();
        System.out.println("MT+ core tests passed (7 scenarios).");
    }

    private static void leftDragUsesOneVanillaTransactionAndIgnoresDuplicateSlots() {
        FakeInventory inventory = new FakeInventory(4);
        inventory.cursor = true;
        DragController drag = new DragController();
        check(drag.begin(inventory, 0, DragController.Button.LEFT, false, true), "begin left drag");
        check(drag.move(inventory, 0) == false, "duplicate slot ignored");
        check(drag.move(inventory, 1), "new slot included");
        check(!drag.move(inventory, 2), "disallowed slot ignored");
        check(drag.end(inventory), "drag ended");
        check(inventory.beginCount == 1 && inventory.endCount == 1, "single quick-craft transaction");
        check(inventory.quickCraftButton == 0 && inventory.addedCount == 1, "left distribution slots");
    }

    private static void rightDragPassesRightButtonToVanilla() {
        FakeInventory inventory = new FakeInventory(3);
        inventory.cursor = true;
        DragController drag = new DragController();
        check(drag.begin(inventory, 0, DragController.Button.RIGHT, false, true), "begin right drag");
        check(inventory.quickCraftButton == 1, "right quick-craft mode");
        check(drag.end(inventory), "right drag ended");
    }

    private static void shiftDragQuickMovesOnlyNewValidSlots() {
        FakeInventory inventory = new FakeInventory(4);
        DragController drag = new DragController();
        check(drag.begin(inventory, 0, DragController.Button.LEFT, true, true), "begin shift drag");
        check(inventory.quickMoves == 1, "initial slot quick moved");
        check(!drag.move(inventory, 0), "duplicate quick move ignored");
        check(drag.move(inventory, 1), "next quick move");
        check(!drag.move(inventory, 2), "disabled slot skipped");
        check(inventory.quickMoves == 2, "only supported slots quick moved");
        drag.end(inventory);
    }

    private static void unsupportedScreensAndInvalidSlotsAreIgnored() {
        FakeInventory inventory = new FakeInventory(3);
        inventory.cursor = true;
        DragController drag = new DragController();
        check(!drag.begin(inventory, 0, DragController.Button.LEFT, false, false), "unsupported screen ignored");
        check(!drag.begin(inventory, -1, DragController.Button.LEFT, false, true), "negative slot ignored");
        check(!drag.begin(inventory, 9, DragController.Button.LEFT, false, true), "out-of-range slot ignored");
        check(inventory.beginCount == 0, "no menu operation for rejected gestures");
    }

    private static void cancelClosesOpenGesture() {
        FakeInventory inventory = new FakeInventory(2);
        inventory.cursor = true;
        DragController drag = new DragController();
        drag.begin(inventory, 0, DragController.Button.LEFT, false, true);
        drag.cancel(inventory);
        drag.cancel(inventory);
        check(inventory.endCount == 1 && !drag.isActive(), "cancel is idempotent");
    }

    private static void quickTransferUsesVanillaAndRejectsUnsafeCases() {
        FakeInventory inventory = new FakeInventory(4);
        check(QuickTransfer.move(inventory, 0, true), "valid quick transfer requested");
        check(inventory.quickMoves == 1, "transfer delegates to vanilla quick-move");
        inventory.cursor = true;
        check(!QuickTransfer.move(inventory, 1, true), "held cursor stack prevents conflicting transfer");
        inventory.cursor = false;
        check(!QuickTransfer.move(inventory, 3, true), "craft result is not quick transferred");
        check(!QuickTransfer.move(inventory, 0, false), "unsupported screen is untouched");
        check(inventory.quickMoves == 1, "rejected transfers do not call the menu");
    }

    private static void tweakGestureIgnoresIneligibleSlotsAndRoutesEachButton() {
        FakeInventory inventory = new FakeInventory(4);
        DragController drag = new DragController();
        check(drag.beginTweakGesture(inventory, 0, DragController.Button.RIGHT, false, true), "begin right tweak");
        check(drag.move(inventory, 1), "new right tweak slot");
        check(!drag.move(inventory, 1), "same tweak slot ignored");
        check(!drag.move(inventory, 3), "crafting result rejected");
        drag.end(inventory);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static final class FakeInventory implements InventoryPort {
        private final boolean[] enabled;
        private boolean cursor;
        private int beginCount, endCount, addedCount, quickMoves, quickCraftButton;

        private FakeInventory(int slots) {
            enabled = new boolean[slots];
            for (int i = 0; i < slots; i++) enabled[i] = i != 2;
        }
        public int slotCount() { return enabled.length; }
        public boolean isSlotValid(int slot) { return slot >= 0 && slot < enabled.length; }
        public boolean isSlotEnabled(int slot) { return isSlotValid(slot) && enabled[slot]; }
        public boolean hasCursorStack() { return cursor; }
        public boolean canPlaceCursorStack(int slot) { return slot != 3; }
        public boolean isCraftingResult(int slot) { return slot == 3; }
        public void beginQuickCraft(int mouseButton) { beginCount++; quickCraftButton = mouseButton; }
        public void addQuickCraftSlot(int slot) { addedCount++; }
        public void endQuickCraft() { endCount++; }
        public void clickSlot(int slot, int mouseButton, boolean quickMove) { if (quickMove) quickMoves++; }
        public boolean canTweak(int slot, boolean shiftDown, boolean rightDrag) { return slot != 3; }
        public void performTweak(int slot, boolean shiftDown, boolean rightDrag) { }
    }
}
