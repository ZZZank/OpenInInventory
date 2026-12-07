package zank.mods.open_in_inventory.mixin;

import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * The creative screen's inventory tab shows the player inventory through slots that delegate to the
 * player's inventory menu. Such a slot reports the wrapped slot's index in that menu as its
 * container slot, so it points at the wrong place in the player inventory.
 */
@Mixin(targets = "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen$SlotWrapper")
public interface AccessCreativeSlotWrapper {

    @Accessor("target")
    Slot getTarget();
}
