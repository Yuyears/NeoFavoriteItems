package mycraft.yuyears.neofavoriteitems.neoforge.mixin.compat;

import java.lang.reflect.Method;
import java.util.List;
import mycraft.yuyears.neofavoriteitems.neoforge.NeoFavoriteItemsNeoForge;
import mycraft.yuyears.neofavoriteitems.neoforge.NeoForgeLockOperationStateMachine;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.wintercogs.beyonddimensions.client.ui.base.BdInventoryScreen", remap = false)
public abstract class BeyondDimensionsMouseTweaksCompatMixin {
    public boolean MT_isMouseTweaksDisabled() {
        return false;
    }

    public boolean MT_isWheelTweakDisabled() {
        return false;
    }

    public List<Slot> MT_getSlots() {
        return ((AbstractContainerScreen<?>) (Object) this).getMenu().slots;
    }

    public Slot MT_getSlotUnderMouse(double mouseX, double mouseY) {
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
        Object slot = invokeScreenMethod(screen, "slotAt", mouseX, mouseY);
        if (slot instanceof Slot resolvedSlot) {
            return resolvedSlot;
        }
        slot = invokeScreenMethod(screen, "findSlot", mouseX, mouseY);
        return slot instanceof Slot resolvedSlot ? resolvedSlot : null;
    }

    public boolean MT_isCraftingOutput(Slot slot) {
        return slot instanceof ResultSlot;
    }

    public boolean MT_isIgnored(Slot slot) {
        if (NeoFavoriteItemsNeoForge.isLockOperationKeyHeld() && NeoForgeLockOperationStateMachine.INSTANCE.isActive()) {
            NeoForgeLockOperationStateMachine.INSTANCE.toggleEnteredSlot(slot, "mousetweaks-interface-drag-slot");
            return true;
        }
        return slot == null || !slot.isActive();
    }

    public boolean MT_disableRMBDraggingFunctionality() {
        MouseTweaksScreenAccessor screen = (MouseTweaksScreenAccessor) this;
        screen.neoFavoriteItems$setSkipNextRelease(true);
        if (screen.neoFavoriteItems$isQuickCrafting() && screen.neoFavoriteItems$getQuickCraftingButton() == 1) {
            screen.neoFavoriteItems$setQuickCrafting(false);
            return true;
        }
        return false;
    }

    public void MT_clickSlot(Slot slot, int mouseButton, ClickType clickType) {
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
        invokeSlotClicked(screen, slot, mouseButton, clickType);
    }

    private static Object invokeScreenMethod(AbstractContainerScreen<?> screen, String name, double mouseX, double mouseY) {
        Class<?> type = screen.getClass();
        while (type != null) {
            try {
                Method method = type.getDeclaredMethod(name, double.class, double.class);
                method.setAccessible(true);
                return method.invoke(screen, mouseX, mouseY);
            } catch (NoSuchMethodException ignored) {
                type = type.getSuperclass();
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                return null;
            }
        }
        return null;
    }

    private static void invokeSlotClicked(AbstractContainerScreen<?> screen, Slot slot, int mouseButton, ClickType clickType) {
        Class<?> type = screen.getClass();
        while (type != null) {
            try {
                Method method = type.getDeclaredMethod("slotClicked", Slot.class, int.class, int.class, ClickType.class);
                method.setAccessible(true);
                method.invoke(screen, slot, slot.index, mouseButton, clickType);
                return;
            } catch (NoSuchMethodException ignored) {
                type = type.getSuperclass();
            } catch (ReflectiveOperationException | RuntimeException exception) {
                throw new IllegalStateException("Failed to dispatch Mouse Tweaks slot click", exception);
            }
        }
        throw new IllegalStateException("Beyond Dimensions screen has no slotClicked method");
    }
}
