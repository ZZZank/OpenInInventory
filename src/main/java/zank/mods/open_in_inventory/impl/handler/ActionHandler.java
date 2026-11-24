package zank.mods.open_in_inventory.impl.handler;

import dev.architectury.event.EventResult;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import zank.mods.open_in_inventory.OpenInInventory;
import zank.mods.open_in_inventory.api.OpenAction;
import zank.mods.open_in_inventory.mixin.AccessHandledScreen;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * @author ZZZank
 */
public class ActionHandler {
    private ActionState state;

    public ActionHandler() {
        reset();
    }

    public void reset() {
        state = ActionState.IDLE;
    }

    public EventResult beforeMouseClicked(
        Minecraft client,
        Screen _screen,
        //$ if <26.1 'double mouseX, double mouseY, int button' else 'net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick'
        double mouseX, double mouseY, int button
    ) {
        //? if >= 26.1
        //var button = event.button();
        if (button != GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            return EventResult.pass();
        }

        var newState = state.onRightClick(client, _screen);
        if (newState != state) {
            state = newState;
            return EventResult.interruptFalse();
        }

        return EventResult.pass();
    }

    public void tick(ClientLevel world) {
        state = state.tick(Minecraft.getInstance(), world);
    }

    public void screenClosed(Minecraft client) {
        state = state.screenClosed(client);
    }

    public void tooltip(
        ItemStack stack,
        List<Component> lines,
        //? if > 1.21
        //net.minecraft.world.item.Item.TooltipContext ignored1,
        TooltipFlag ignored2
    ) {
        if (!(state instanceof Idle)) {
            return;
        }

        var client = Minecraft.getInstance();
        if (client.screen instanceof AccessHandledScreen access) {
            var matched = matchAction(client.screen, client.player, access.getHoveredSlot());
            if (matched != null) {
                lines.add(Component.translatable("open_in_inventory.tooltip.use"));
            }
        }
    }

    private static OpenAction matchAction(@Nullable Screen screen, @Nullable Player player, @Nullable Slot focused) {
        if (
            // basic
            screen != null
            && player != null
            && focused != null
            && !OpenInInventory.isShiftPressed(Minecraft.getInstance())
            // config
            && (!OpenInInventory.CONFIG.requireSingleStack() || focused.getItem().getCount() == 1)
            && (!OpenInInventory.CONFIG.requireEmptyMainHand() || player.getMainHandItem().isEmpty())
            && !OpenInInventory.isScreenBlackListed(screen)
            // container
            && focused.container == player.getInventory()
            && screen instanceof AbstractContainerScreen<?> handled
            && handled.getMenu().getCarried().isEmpty()
        ) {
            return OpenInInventory.ACTION_REGISTRY.get(focused.getItem());
        }
        return null;
    }

    private static void toggleSneak(Minecraft client, boolean sneak) {
        if (client.options.toggleCrouch().get()) {
            // when 'toggleCrouch' is on, press the key once will toggle sneak on/off
            // if pressing: sneaking = !sneaking
            client.options.keyShift.setDown(true);
        } else {
            // sneaking = pressing
            client.options.keyShift.setDown(sneak);
        }
    }

    private interface ActionState {
        ActionState IDLE = new Idle();

        default ActionState onRightClick(Minecraft client, Screen screen) {
            return this;
        }

        default ActionState tick(Minecraft client, ClientLevel world) {
            return this;
        }

        default ActionState screenClosed(Minecraft client) {
            return this;
        }
    }

    /// before anything happened
    private record Idle() implements ActionState {
        @Override
        public ActionState onRightClick(Minecraft client, Screen _screen) {
            var player = client.player;
            var world = client.level;
            if (player == null || world == null || !(_screen instanceof AbstractContainerScreen<?> screen)) {
                return this;
            }

            var focused = ((AccessHandledScreen) screen).getHoveredSlot();
            var matched = matchAction(screen, player, focused);
            if (matched == null) {
                return this;
            }

            var swapFrom = focused.getContainerSlot();
            var swapTo = player.getInventory()
                //$ if <26.1 '.selected;' else '.getSelectedSlot();'
                .selected;

            var stackBeforeSwap = focused.getItem();

            if (OpenInInventory.CONFIG.debug()) {
                OpenInInventory.LOGGER.info(
                    "IDLE -> SWAPPED, attempt to swap slot(index {}, id {}) with hotbar {} in gui {}",
                    focused.getContainerSlot(),
                    focused.index,
                    swapTo,
                    screen
                );
            }

            ((AccessHandledScreen) screen).invokeSlotClicked(
                focused,
                focused.index,
                swapTo,
                //$ if <26.1 'net.minecraft.world.inventory.ClickType.SWAP' else 'net.minecraft.world.inventory.ContainerInput.SWAP'
                net.minecraft.world.inventory.ClickType.SWAP
            );
            if (player.getMainHandItem() != stackBeforeSwap) {
                return this;
            }

            var shouldUpdateSneak = matched.sneak() != client.options.keyShift.isDown();
            if (shouldUpdateSneak) {
                toggleSneak(client, matched.sneak());
            }

            return new Swapped(swapFrom, swapTo, world.getGameTime() + OpenInInventory.CONFIG.openDelay(), matched, shouldUpdateSneak);
        }
    }

    /// stack swapped, but not yet used
    private record Swapped(int swapFrom, int swapTo, long itemUseAt, OpenAction action, boolean shouldUpdateSneak) implements ActionState {

        @Override
        public ActionState tick(Minecraft client, ClientLevel world) {
            var player = client.player;
            if (player == null || world.getGameTime() < itemUseAt) {
                return this;
            }

            if (!action.match(player.getMainHandItem())) {
                if (OpenInInventory.CONFIG.debug()) {
                    OpenInInventory.LOGGER.info("SWAPPED -> USED, skipped using");
                }
                return new Used(swapFrom, swapTo);
            }

            // player.closeContainer();
            // ^ can be used for clearing container menu, so that when we open a chest after
            // SWAP_BACK stage, it will not revert the inventory back to SWAPPED

            // the two lines below is for simulating .closeContainer() without closing screen
            // because closing screen will grab the mouse cursor, which is an awful experience
            player.connection.send(new ServerboundContainerClosePacket(player.containerMenu.containerId));
            player.containerMenu = player.inventoryMenu;

            assert client.gameMode != null;
            client.gameMode.useItem(player, InteractionHand.MAIN_HAND);

            if (shouldUpdateSneak) {
                toggleSneak(client, !action.sneak());
            }
            if (OpenInInventory.CONFIG.debug()) {
                OpenInInventory.LOGGER.info("SWAPPED -> USED, action match: {}", action);
            }

            return new Used(swapFrom, swapTo);
        }
    }

    /// stack used, but not yet swapped back
    private record Used(int swapA, int swapB) implements ActionState {

        @Override
        public ActionState screenClosed(Minecraft client) {
            var player = client.player;
            if (player != null) {
                if (OpenInInventory.CONFIG.debug()) {
                    OpenInInventory.LOGGER.info("USED -> SWAP_BACK_SCREEN");
                }
                client.setScreen(new InventoryScreen(player));
            }
            return new SwapBackScreen(swapA, swapB);
        }
    }

    /// the screen for swapping back stack is opened
    private record SwapBackScreen(int swapFrom, int swapTo) implements ActionState {
        @Override
        public ActionState tick(Minecraft client, ClientLevel world) {
            var player = client.player;
            if (player == null || !(client.screen instanceof AbstractContainerScreen<?> screen)) {
                return this;
            }

            Slot swapTarget = null;
            for (Slot slot : screen.getMenu().slots) {
                if (slot.getContainerSlot() == this.swapFrom) {
                    swapTarget = slot;
                    break;
                }
            }

            if (swapTarget != null) {
                ((AccessHandledScreen) screen).invokeSlotClicked(
                    swapTarget,
                    swapTarget.index,
                    swapTo,
                    //$ if <26.1 'net.minecraft.world.inventory.ClickType.SWAP' else 'net.minecraft.world.inventory.ContainerInput.SWAP'
                    net.minecraft.world.inventory.ClickType.SWAP
                );
            } else {
                // TODO: debug log
            }
            return ActionState.IDLE;
        }
    }
}
