package mycraft.yuyears.neofavoriteitems.neoforge;

import mycraft.yuyears.neofavoriteitems.common.util.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.PlayerMainInvWrapper;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.lang.reflect.Field;
import java.util.Set;

public final class NeoForgeSlotResolver {
    private static final int MAX_WRAPPER_DEPTH = 16;

    private NeoForgeSlotResolver() {}

    public static boolean isPlayerInventorySlot(Slot slot) {
        var player = Minecraft.getInstance().player;
        return player != null && getPlayerInventoryIndex(slot) >= 0;
    }

    public static int getPlayerInventoryIndex(Slot slot) {
        var player = Minecraft.getInstance().player;
        if (player == null || slot == null) {
            return -1;
        }
        return resolvePlayerInventoryIndex(slot, player.getInventory());
    }

    public static boolean hasItem(Slot slot) {
        return slot.hasItem();
    }

    public static int resolvePlayerInventoryIndex(Slot slot, Inventory inventory) {
        return resolveInventoryIndex(slot, inventory);
    }

    static int resolveInventoryIndex(Slot slot, Container inventory) {
        Slot resolvedSlot = unwrapSlot(slot);
        if (resolvedSlot == null || inventory == null) {
            return -1;
        }
        if (resolvedSlot.container == inventory) {
            return resolvedSlot.getContainerSlot();
        }
        if (resolvedSlot instanceof SlotItemHandler itemHandlerSlot) {
            return resolveHandlerInventoryIndex(
                itemHandlerSlot.getItemHandler(),
                itemHandlerSlot.getContainerSlot(),
                inventory
            );
        }
        return -1;
    }

    private static int resolveHandlerInventoryIndex(IItemHandler handler, int slot, Container inventory) {
        try {
            for (int depth = 0; depth < MAX_WRAPPER_DEPTH; depth++) {
                if (handler == null || slot < 0 || slot >= handler.getSlots()) {
                    return -1;
                }
                if (handler instanceof PlayerMainInvWrapper playerMainInvWrapper) {
                    return playerMainInvWrapper.getInventoryPlayer() == inventory && slot < 36 ? slot : -1;
                }
                if (handler instanceof InvWrapper invWrapper) {
                    Container container = invWrapper.getInv();
                    return container == inventory ? slot : -1;
                }
                if (handler instanceof RangedWrapper rangedWrapper) {
                    Object compose = readField(rangedWrapper, "compose");
                    Integer minSlot = readIntField(rangedWrapper, "minSlot");
                    if (!(compose instanceof IItemHandler nestedHandler) || minSlot == null) {
                        return -1;
                    }
                    handler = nestedHandler;
                    slot += minSlot;
                    continue;
                }
                if (handler instanceof CombinedInvWrapper combinedInvWrapper) {
                    IItemHandlerModifiable[] handlers = ReflectionHelper.readField(
                        combinedInvWrapper, "itemHandler", IItemHandlerModifiable[].class
                    );
                    if (handlers == null) {
                        return -1;
                    }
                    IItemHandler selectedHandler = null;
                    for (IItemHandler child : handlers) {
                        int childSlotCount = child.getSlots();
                        if (slot < childSlotCount) {
                            selectedHandler = child;
                            break;
                        }
                        slot -= childSlotCount;
                    }
                    if (selectedHandler == null) {
                        return -1;
                    }
                    handler = selectedHandler;
                    continue;
                }
                return -1;
            }
        } catch (RuntimeException | LinkageError ignored) {
            return -1;
        }
        return -1;
    }

    private static Slot unwrapSlot(Slot slot) {
        if (slot == null) {
            return null;
        }

        Set<Slot> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        while (slot != null && visited.size() < MAX_WRAPPER_DEPTH && visited.add(slot)) {
            Slot wrappedSlot = findWrappedSlot(slot);
            if (wrappedSlot == null) {
                return slot;
            }
            slot = wrappedSlot;
        }
        return null;
    }

    private static Slot findWrappedSlot(Slot slot) {
        Class<?> type = slot.getClass();
        while (type != null && type != Slot.class) {
            for (Field field : type.getDeclaredFields()) {
                if (Slot.class.isAssignableFrom(field.getType())) {
                    try {
                        field.setAccessible(true);
                        Object value = field.get(slot);
                        if (value instanceof Slot wrappedSlot && wrappedSlot != slot) {
                            return wrappedSlot;
                        }
                    } catch (IllegalAccessException ignored) {
                        return null;
                    }
                }
            }
            type = type.getSuperclass();
        }
        return null;
    }

    private static Object readField(Object target, String name) {
        Class<?> type = target.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException ignored) {
                type = type.getSuperclass();
            } catch (IllegalAccessException ignored) {
                return null;
            }
        }
        return null;
    }

    private static Integer readIntField(Object target, String name) {
        Object value = readField(target, name);
        return value instanceof Integer integer ? integer : null;
    }
}
