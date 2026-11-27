package dev.mtplus.fabric121.mixin;

import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(HandledScreen.class)
public interface HandledScreenAccess {
    @Invoker("getSlotAt")
    Slot mtplus$getSlotAt(double mouseX, double mouseY);

    @Invoker("onMouseClick")
    void mtplus$onMouseClick(Slot slot, int slotId, int button, SlotActionType actionType);
}
