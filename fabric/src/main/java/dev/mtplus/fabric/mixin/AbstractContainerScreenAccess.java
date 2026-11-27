package dev.mtplus.fabric.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Narrow access to the same hit-test and click route used by the vanilla container screen. */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccess {
    @Invoker("getHoveredSlot")
    Slot mtplus$getHoveredSlot(double mouseX, double mouseY);

    @Invoker("slotClicked")
    void mtplus$invokeSlotClicked(Slot slot, int slotIndex, int button, ContainerInput input);
}
