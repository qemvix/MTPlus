package dev.mtplus.legacy;

import dev.mtplus.core.InventoryPort;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** Thin bridge to PlayerControllerMP.windowClick; never edits inventory stacks directly. */
final class LegacyInventoryPort implements InventoryPort {
    private final Minecraft minecraft = Minecraft.getMinecraft();

    private Container container() {
        GuiContainer gui = minecraft.currentScreen instanceof GuiContainer
                ? (GuiContainer) minecraft.currentScreen : null;
        return gui == null ? null : gui.inventorySlots;
    }

    @Override public int slotCount() {
        Container container = container();
        return container == null ? 0 : container.inventorySlots.size();
    }
    @Override public boolean isSlotValid(int slot) { return slot >= 0 && slot < slotCount(); }
    @Override public boolean isSlotEnabled(int slot) {
        if (!isSlotValid(slot)) return false;
        Slot target = container().getSlot(slot);
        return target != null && target.canBeHovered();
    }
    @Override public boolean hasCursorStack() {
        return minecraft.thePlayer != null && minecraft.thePlayer.inventory.getItemStack() != null;
    }
    @Override public boolean canPlaceCursorStack(int slot) {
        if (!isSlotValid(slot) || !hasCursorStack()) return false;
        return container().getSlot(slot).isItemValid(minecraft.thePlayer.inventory.getItemStack());
    }
    @Override public boolean isCraftingResult(int slot) {
        if (!isSlotValid(slot)) return false;
        Slot target = container().getSlot(slot);
        String name = target.getClass().getName();
        return name.contains("SlotCrafting") || name.contains("SlotFurnaceOutput")
                || name.contains("SlotMerchantResult");
    }
    @Override public void beginQuickCraft(int mouseButton) { }
    @Override public void addQuickCraftSlot(int slot) { }
    @Override public void endQuickCraft() { }

    @Override public void clickSlot(int slot, int mouseButton, boolean quickMove) {
        if (minecraft.thePlayer == null || !isSlotValid(slot)) return;
        minecraft.playerController.windowClick(container().windowId, slot, mouseButton,
                quickMove ? 1 : 0, minecraft.thePlayer);
    }

    @Override public boolean canTweak(int slot, boolean shiftDown, boolean rightDrag) {
        if (!isSlotValid(slot) || !isSlotEnabled(slot) || isCraftingResult(slot)) return false;
        Slot target = container().getSlot(slot);
        ItemStack cursor = minecraft.thePlayer.inventory.getItemStack();
        if (shiftDown && cursor == null) return target.getHasStack();
        if (cursor == null) {
            if (shiftDown) return target.getHasStack() && target.canTakeStack(minecraft.thePlayer);
            return rightDrag && target.getHasStack();
        }
        if (!target.isItemValid(cursor)) return false;
        if (!target.getHasStack()) return rightDrag;
        ItemStack onSlot = target.getStack();
        if (!ItemStack.areItemsEqual(cursor, onSlot) || !ItemStack.areItemStackTagsEqual(cursor, onSlot)) return false;
        return rightDrag ? onSlot.stackSize < target.getSlotStackLimit()
                : shiftDown || cursor.stackSize + onSlot.stackSize <= Math.min(cursor.getMaxStackSize(), target.getSlotStackLimit());
    }

    @Override public void performTweak(int slot, boolean shiftDown, boolean rightDrag) {
        if (!isSlotValid(slot) || isCraftingResult(slot)) return;
        if (shiftDown) {
            clickSlot(slot, 0, true);
            return;
        }
        if (rightDrag) {
            clickSlot(slot, 1, false);
            return;
        }
        Slot target = container().getSlot(slot);
        ItemStack cursor = minecraft.thePlayer.inventory.getItemStack();
        if (cursor == null || !target.getHasStack()
                || !ItemStack.areItemsEqual(cursor, target.getStack())
                || !ItemStack.areItemStackTagsEqual(cursor, target.getStack())
                || cursor.stackSize + target.getStack().stackSize > Math.min(cursor.getMaxStackSize(), target.getSlotStackLimit())) return;
        clickSlot(slot, 0, false);
        clickSlot(slot, 0, false);
    }
}
