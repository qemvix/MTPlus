package dev.mtplus.fabric;

import dev.mtplus.core.DragController;
import dev.mtplus.core.InventoryPort;
import dev.mtplus.fabric.mixin.AbstractContainerScreenAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.MerchantResultSlot;
import net.minecraft.world.inventory.NonInteractiveResultSlot;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Modern Fabric bridge from screen events to vanilla menu click transactions. */
final class FabricInventoryAdapter {
    private static final int LEFT_BUTTON = 0;
    private static final int RIGHT_BUTTON = 1;
    private static final int LEFT_EVENT_BUTTON = 1;
    private static final int RIGHT_EVENT_BUTTON = 3;
    private static final int QUICK_CRAFT_START = 0;
    private static final int QUICK_CRAFT_ADD = 1;
    private static final int QUICK_CRAFT_END = 2;

    private FabricInventoryAdapter() { }

    static ScreenGestureState createState(AbstractContainerScreen<?> screen) {
        return new ScreenGestureState(screen);
    }

    static boolean mouseClicked(ScreenGestureState state, MouseButtonEvent event) {
        if (!state.supported || Minecraft.getInstance().player == null) return false;
        int button = normalizeButton(event.button());
        if (button < 0) return false;

        Slot slot = hovered(state.screen, event.x(), event.y());
        if (slot == null) {
            state.clearGesture();
            return false;
        }
        boolean cursorEmpty = !state.port.hasCursorStack();
        if (button == LEFT_BUTTON && (!cursorEmpty || !ClientConfig.INSTANCE.leftDrag)) {
            state.clearGesture();
            return false;
        }
        if (button == RIGHT_BUTTON && (cursorEmpty || !ClientConfig.INSTANCE.rightDrag
                || isCraftingResult(slot) || !state.port.canTweak(slot.index, false, true))) {
            state.clearGesture();
            return false;
        }
        state.armedButton = button;
        state.armedShift = event.hasShiftDown();
        state.sourceSlot = slot.index;

        if (button == RIGHT_BUTTON) {
            state.drag.beginTweakGesture(state.port, state.sourceSlot, DragController.Button.RIGHT, false, true);
            state.port.performTweak(state.sourceSlot, false, true);
            state.activeButton = button;
            state.lastSlot = state.sourceSlot;
            // Keep the initial click vanilla; the tweak owns only subsequent drag/release events.
            return false;
        }
        return false;
    }

    static boolean mouseDragged(ScreenGestureState state, MouseButtonEvent event) {
        if (!state.supported || Minecraft.getInstance().player == null) return false;
        int button = normalizeButton(event.button());
        if (button < 0) return false;
        Slot slot = hovered(state.screen, event.x(), event.y());
        int slotIndex = slot == null ? -1 : slot.index;

        if (button != state.armedButton) return state.drag.isActive();
        if (button == LEFT_BUTTON && (!ClientConfig.INSTANCE.leftDrag
                || event.hasShiftDown() && !ClientConfig.INSTANCE.shiftDrag)) {
            state.clearGesture();
            return false;
        }
        if (button == RIGHT_BUTTON && !ClientConfig.INSTANCE.rightDrag) {
            state.drag.cancel(state.port);
            state.clearGesture();
            return false;
        }
        if (!state.drag.isActive()) {
            boolean shift = state.armedShift && event.hasShiftDown();
            if (button == RIGHT_BUTTON) {
                state.drag.beginTweakGesture(state.port, state.sourceSlot, DragController.Button.RIGHT, shift, true);
                state.port.performTweak(state.sourceSlot, false, true);
            } else {
                boolean started = state.drag.beginTweakGesture(state.port, state.sourceSlot,
                        DragController.Button.LEFT, shift, true);
                if (!started) return false;
            }
            state.activeButton = button;
            state.lastSlot = state.sourceSlot;
        }
        if (button != state.activeButton) return true;
        if (slot == null || slot.index == state.lastSlot) return true;
        boolean shiftDown = event.hasShiftDown();
        if (state.port.canTweak(slot.index, shiftDown, button == RIGHT_BUTTON)) {
            state.drag.move(state.port, slotIndex, shiftDown);
            state.lastSlot = slotIndex;
        }
        // Once a tweak gesture starts, never let vanilla start a competing quick-craft.
        return true;
    }

    static boolean mouseReleased(ScreenGestureState state, MouseButtonEvent event) {
        int button = normalizeButton(event.button());
        if (state.drag.isActive() && button == state.activeButton) {
            if (Minecraft.getInstance().player != null) state.drag.end(state.port);
            else state.drag.cancel(state.port);
            state.clearGesture();
            return true;
        }
        if (button == state.armedButton) state.clearGesture();
        return false;
    }

    static void screenRemoved(ScreenGestureState state) {
        state.drag.cancel(state.port);
        state.clearGesture();
    }

    private static int normalizeButton(int button) {
        if (button == LEFT_EVENT_BUTTON) return LEFT_BUTTON;
        if (button == RIGHT_EVENT_BUTTON) return RIGHT_BUTTON;
        return -1;
    }

    private static Slot hovered(AbstractContainerScreen<?> screen, double mouseX, double mouseY) {
        return ((AbstractContainerScreenAccess) screen).mtplus$getHoveredSlot(mouseX, mouseY);
    }

    private static boolean isCraftingResult(Slot slot) {
        return slot instanceof ResultSlot || slot instanceof FurnaceResultSlot
                || slot instanceof MerchantResultSlot || slot instanceof NonInteractiveResultSlot;
    }

    static final class ScreenGestureState {
        final AbstractContainerScreen<?> screen;
        final boolean supported;
        final DragController drag = new DragController();
        final ScreenInventoryPort port;
        int armedButton = -1;
        int activeButton = -1;
        int sourceSlot = -1;
        int lastSlot = -1;
        boolean armedShift;

        ScreenGestureState(AbstractContainerScreen<?> screen) {
            this.screen = screen;
            this.supported = screen.getMenu() != null && screen.getMenu().slots != null;
            this.port = new ScreenInventoryPort(screen);
        }

        void clearGesture() {
            armedButton = -1;
            activeButton = -1;
            sourceSlot = -1;
            lastSlot = -1;
            armedShift = false;
        }
    }

    private static final class ScreenInventoryPort implements InventoryPort {
        private final AbstractContainerScreen<?> screen;
        private final AbstractContainerMenu menu;
        private final AbstractContainerScreenAccess access;

        private ScreenInventoryPort(AbstractContainerScreen<?> screen) {
            this.screen = screen;
            this.menu = screen.getMenu();
            this.access = (AbstractContainerScreenAccess) screen;
        }

        @Override public int slotCount() { return menu.slots.size(); }
        @Override public boolean isSlotValid(int slot) { return slot >= 0 && slot < menu.slots.size(); }
        @Override public boolean isSlotEnabled(int slot) {
            if (!isSlotValid(slot)) return false;
            Slot target = menu.slots.get(slot);
            return target != null && target.isActive();
        }
        @Override public boolean hasCursorStack() { return !menu.getCarried().isEmpty(); }
        @Override public boolean canPlaceCursorStack(int slot) {
            return isSlotValid(slot) && menu.slots.get(slot).mayPlace(menu.getCarried());
        }
        @Override public boolean isCraftingResult(int slot) {
            return isSlotValid(slot) && FabricInventoryAdapter.isCraftingResult(menu.slots.get(slot));
        }
        private int quickCraftButton = -1;

        @Override public void beginQuickCraft(int mouseButton) {
            quickCraftButton = mouseButton;
            click(null, -999, quickCraftMask(QUICK_CRAFT_START, mouseButton), ContainerInput.QUICK_CRAFT);
        }
        @Override public void addQuickCraftSlot(int slot) {
            if (isSlotValid(slot)) {
                click(menu.slots.get(slot), slot,
                        quickCraftMask(QUICK_CRAFT_ADD, quickCraftButton), ContainerInput.QUICK_CRAFT);
            }
        }
        @Override public void endQuickCraft() {
            if (quickCraftButton >= 0) click(null, -999,
                    quickCraftMask(QUICK_CRAFT_END, quickCraftButton), ContainerInput.QUICK_CRAFT);
            quickCraftButton = -1;
        }
        @Override public void clickSlot(int slot, int mouseButton, boolean quickMove) {
            if (!isSlotValid(slot)) return;
            click(menu.slots.get(slot), slot, mouseButton,
                    quickMove ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP);
        }

        @Override public boolean canTweak(int slot, boolean shiftDown, boolean rightDrag) {
            if (!isSlotValid(slot) || !isSlotEnabled(slot)) return false;
            Slot target = menu.slots.get(slot);
            if (target == null || FabricInventoryAdapter.isCraftingResult(target)) return false;
            ItemStack cursor = menu.getCarried();
            if (shiftDown && cursor.isEmpty()) return target.hasItem();
            if (cursor.isEmpty()) return rightDrag && target.hasItem();
            if (!target.mayPlace(cursor)) return false;
            if (!target.hasItem()) return rightDrag;
            ItemStack onSlot = target.getItem();
            if (!ItemStack.isSameItemSameComponents(cursor, onSlot)) return false;
            return rightDrag
                    ? onSlot.getCount() < target.getMaxStackSize(onSlot)
                    : shiftDown || cursor.getCount() + onSlot.getCount() <= target.getMaxStackSize(cursor);
        }

        @Override public void performTweak(int slot, boolean shiftDown, boolean rightDrag) {
            if (!isSlotValid(slot)) return;
            if (shiftDown) {
                clickSlot(slot, LEFT_BUTTON, true);
                return;
            }
            Slot target = menu.slots.get(slot);
            if (target == null || FabricInventoryAdapter.isCraftingResult(target)) return;
            if (rightDrag) {
                clickSlot(slot, RIGHT_BUTTON, false);
                return;
            }
            ItemStack cursor = menu.getCarried();
            if (cursor.isEmpty() || !target.hasItem()
                    || !ItemStack.isSameItemSameComponents(cursor, target.getItem())
                    || cursor.getCount() + target.getItem().getCount() > cursor.getMaxStackSize()) return;
            clickSlot(slot, LEFT_BUTTON, false);
            clickSlot(slot, LEFT_BUTTON, false);
        }

        private void click(Slot slot, int index, int button, ContainerInput input) {
            access.mtplus$invokeSlotClicked(slot, index, button, input);
        }

        private static int quickCraftMask(int stage, int button) {
            int type = button == RIGHT_BUTTON ? 1 : 0;
            return (stage & 3) | ((type & 3) << 2);
        }
    }

}
