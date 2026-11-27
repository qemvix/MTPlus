package dev.mtplus.fabric121;

import dev.mtplus.core.DragController;
import dev.mtplus.core.InventoryPort;
import dev.mtplus.fabric121.mixin.HandledScreenAccess;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.Click;
import org.lwjgl.glfw.GLFW;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.CrafterOutputSlot;
import net.minecraft.screen.slot.CraftingResultSlot;
import net.minecraft.screen.slot.FurnaceOutputSlot;
import net.minecraft.screen.slot.TradeOutputSlot;
import net.minecraft.item.ItemStack;

/** Fabric 1.21.x adapter routing inventory changes through vanilla ScreenHandler clicks. */
final class FabricInventoryAdapter {
    private static final int LEFT_BUTTON = 0;
    private static final int RIGHT_BUTTON = 1;
    private static final int QUICK_CRAFT_START = 0;
    private static final int QUICK_CRAFT_ADD = 1;
    private static final int QUICK_CRAFT_END = 2;

    private FabricInventoryAdapter() { }

    static ScreenGestureState createState(HandledScreen<?> screen) { return new ScreenGestureState(screen); }

    static boolean mouseClicked(ScreenGestureState state, Click click) {
        if (!state.supported || MinecraftClient.getInstance().player == null) return false;
        int button = normalizeButton(click.button());
        if (button < 0) return false;
        Slot slot = hovered(state.screen, click.x(), click.y());
        if (slot == null) { state.clearGesture(); return false; }
        boolean cursorEmpty = !state.port.hasCursorStack();
        if (button == LEFT_BUTTON && (!cursorEmpty || !ClientConfig.INSTANCE.leftDrag)) {
            state.clearGesture();
            return false;
        }
        if (button == RIGHT_BUTTON && (cursorEmpty || !ClientConfig.INSTANCE.rightDrag
                || state.port.isCraftingResult(slot.id) || !state.port.canTweak(slot.id, false, true))) {
            state.clearGesture();
            return false;
        }
        state.armedButton = button;
        state.armedShift = hasShift(click.modifiers());
        state.sourceSlot = slot.id;
        if (button == RIGHT_BUTTON) {
            state.drag.beginTweakGesture(state.port, state.sourceSlot, DragController.Button.RIGHT, false, true);
            state.port.performTweak(state.sourceSlot, false, true);
            state.activeButton = button;
            state.lastSlot = state.sourceSlot;
        }
        return false;
    }

    static boolean mouseDragged(ScreenGestureState state, Click click) {
        if (!state.supported || MinecraftClient.getInstance().player == null) return false;
        int button = normalizeButton(click.button());
        if (button < 0) return false;
        Slot slot = hovered(state.screen, click.x(), click.y());
        if (button != state.armedButton) return state.drag.isActive();
        boolean shiftDown = hasShift(click.modifiers());
        if (button == LEFT_BUTTON && (!ClientConfig.INSTANCE.leftDrag
                || shiftDown && !ClientConfig.INSTANCE.shiftDrag)) {
            state.clearGesture();
            return false;
        }
        if (button == RIGHT_BUTTON && !ClientConfig.INSTANCE.rightDrag) {
            state.drag.cancel(state.port);
            state.clearGesture();
            return false;
        }
        if (!state.drag.isActive()) {
            boolean shift = state.armedShift && shiftDown;
            if (button == RIGHT_BUTTON) {
                state.drag.beginTweakGesture(state.port, state.sourceSlot, DragController.Button.RIGHT, shift, true);
                state.port.performTweak(state.sourceSlot, false, true);
            } else if (!state.drag.beginTweakGesture(state.port, state.sourceSlot,
                    DragController.Button.LEFT, shift, true)) return false;
            state.activeButton = button;
            state.lastSlot = state.sourceSlot;
        }
        if (button != state.activeButton) return true;
        if (slot == null || slot.id == state.lastSlot) return true;
        if (state.port.canTweak(slot.id, shiftDown, button == RIGHT_BUTTON)) {
            state.drag.move(state.port, slot.id, shiftDown);
            state.lastSlot = slot.id;
        }
        return true;
    }

    static boolean mouseReleased(ScreenGestureState state, Click click) {
        int button = normalizeButton(click.button());
        if (state.drag.isActive() && button == state.activeButton) {
            if (MinecraftClient.getInstance().player != null) state.drag.end(state.port);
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

    private static boolean hasShift(int modifiers) {
        return (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
    }

    private static int normalizeButton(int button) {
        return button == 0 ? LEFT_BUTTON : button == 1 ? RIGHT_BUTTON : -1;
    }

    private static Slot hovered(HandledScreen<?> screen, double mouseX, double mouseY) {
        return ((HandledScreenAccess) screen).mtplus$getSlotAt(mouseX, mouseY);
    }

    static final class ScreenGestureState {
        final HandledScreen<?> screen;
        final boolean supported;
        final DragController drag = new DragController();
        final ScreenInventoryPort port;
        int armedButton = -1, activeButton = -1, sourceSlot = -1, lastSlot = -1;
        boolean armedShift;
        ScreenGestureState(HandledScreen<?> screen) {
            this.screen = screen;
            this.supported = screen.getScreenHandler() != null && screen.getScreenHandler().slots != null;
            this.port = new ScreenInventoryPort(screen);
        }
        void clearGesture() {
            armedButton = activeButton = sourceSlot = lastSlot = -1;
            armedShift = false;
        }
    }

    private static final class ScreenInventoryPort implements InventoryPort {
        private final HandledScreen<?> screen;
        private final ScreenHandler handler;
        private final HandledScreenAccess access;
        private int quickCraftButton = -1;
        ScreenInventoryPort(HandledScreen<?> screen) {
            this.screen = screen;
            handler = screen.getScreenHandler();
            access = (HandledScreenAccess) screen;
        }
        @Override public int slotCount() { return handler.slots.size(); }
        @Override public boolean isSlotValid(int slot) { return slot >= 0 && slot < handler.slots.size(); }
        @Override public boolean isSlotEnabled(int slot) { return isSlotValid(slot) && handler.slots.get(slot).isEnabled(); }
        @Override public boolean hasCursorStack() { return !handler.getCursorStack().isEmpty(); }
        @Override public boolean canPlaceCursorStack(int slot) {
            return isSlotValid(slot) && handler.slots.get(slot).canInsert(handler.getCursorStack());
        }
        @Override public boolean isCraftingResult(int slot) {
            if (!isSlotValid(slot)) return false;
            Slot target = handler.slots.get(slot);
            return target instanceof CraftingResultSlot || target instanceof FurnaceOutputSlot
                    || target instanceof TradeOutputSlot || target instanceof CrafterOutputSlot;
        }
        @Override public void beginQuickCraft(int button) {
            quickCraftButton = button;
            click(null, -999, ScreenHandler.packQuickCraftData(QUICK_CRAFT_START, button), SlotActionType.QUICK_CRAFT);
        }
        @Override public void addQuickCraftSlot(int slot) {
            if (isSlotValid(slot)) click(handler.slots.get(slot), slot,
                    ScreenHandler.packQuickCraftData(QUICK_CRAFT_ADD, quickCraftButton), SlotActionType.QUICK_CRAFT);
        }
        @Override public void endQuickCraft() {
            if (quickCraftButton >= 0) click(null, -999,
                    ScreenHandler.packQuickCraftData(QUICK_CRAFT_END, quickCraftButton), SlotActionType.QUICK_CRAFT);
            quickCraftButton = -1;
        }
        @Override public void clickSlot(int slot, int button, boolean quickMove) {
            if (isSlotValid(slot)) click(handler.slots.get(slot), slot, button,
                    quickMove ? SlotActionType.QUICK_MOVE : SlotActionType.PICKUP);
        }
        @Override public boolean canTweak(int slot, boolean shiftDown, boolean rightDrag) {
            if (!isSlotValid(slot) || !isSlotEnabled(slot)) return false;
            Slot target = handler.slots.get(slot);
            if (isCraftingResult(slot)) return false;
            ItemStack cursor = handler.getCursorStack();
            if (shiftDown && cursor.isEmpty()) return target.hasStack();
            if (cursor.isEmpty()) return rightDrag && target.hasStack();
            if (!target.canInsert(cursor)) return false;
            if (!target.hasStack()) return rightDrag;
            ItemStack onSlot = target.getStack();
            if (!ItemStack.areItemsAndComponentsEqual(cursor, onSlot)) return false;
            return rightDrag ? onSlot.getCount() < target.getMaxItemCount(onSlot)
                    : shiftDown || cursor.getCount() + onSlot.getCount() <= target.getMaxItemCount(cursor);
        }
        @Override public void performTweak(int slot, boolean shiftDown, boolean rightDrag) {
            if (!isSlotValid(slot)) return;
            if (shiftDown) { clickSlot(slot, LEFT_BUTTON, true); return; }
            Slot target = handler.slots.get(slot);
            if (isCraftingResult(slot)) return;
            if (rightDrag) { clickSlot(slot, RIGHT_BUTTON, false); return; }
            ItemStack cursor = handler.getCursorStack();
            if (cursor.isEmpty() || !target.hasStack()
                    || !ItemStack.areItemsAndComponentsEqual(cursor, target.getStack())
                    || cursor.getCount() + target.getStack().getCount() > cursor.getMaxCount()) return;
            clickSlot(slot, LEFT_BUTTON, false);
            clickSlot(slot, LEFT_BUTTON, false);
        }
        private void click(Slot slot, int id, int button, SlotActionType action) {
            access.mtplus$onMouseClick(slot, id, button, action);
        }
    }
}
