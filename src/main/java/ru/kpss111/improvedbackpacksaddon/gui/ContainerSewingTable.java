package ru.kpss111.improvedbackpacksaddon.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import ru.kpss111.improvedbackpacksaddon.tile.TileEntitySewingTable;

public class ContainerSewingTable extends Container {
    private final TileEntitySewingTable table;

    public ContainerSewingTable(InventoryPlayer playerInventory, TileEntitySewingTable table) {
        this.table = table;

        addInputSlot(0, 16, 16);
        addInputSlot(1, 16, 34);
        addInputSlot(2, 49, 30);
        addInputSlot(3, 90, 30);
        addSlotToContainer(new Slot(table, 4, 140, 30) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public ItemStack onTake(EntityPlayer player, ItemStack stack) {
                table.takeCraftedResult(player);
                return super.onTake(player, stack);
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlotToContainer(new Slot(playerInventory, column + row * 9 + 9,
                        8 + column * 18, 80 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlotToContainer(new Slot(playerInventory, column, 8 + column * 18, 138));
        }
    }

    private void addInputSlot(final int index, int x, int y) {
        addSlotToContainer(new Slot(table, index, x, y) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return table.isItemValidForSlot(index, stack);
            }
        });
    }

    public boolean isForTable(TileEntitySewingTable candidate) {
        return table == candidate;
    }

    /**
     * Immediately sends the sewing table's current inventory to every listener.
     * This avoids stale client-side tool counts/damage after an output click.
     */
    public void syncTableSlots() {
        for (int index = 0; index < 5; index++) {
            ItemStack current = table.getStackInSlot(index).copy();
            if (index < inventoryItemStacks.size()) {
                inventoryItemStacks.set(index, current.copy());
            }
            for (IContainerListener listener : listeners) {
                listener.sendSlotContents(this, index, current.copy());
            }
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return table.isUsableByPlayer(player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack original = ItemStack.EMPTY;
        Slot slot = inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return original;

        ItemStack moving = slot.getStack();
        original = moving.copy();
        ItemStack crafted = moving.copy();

        boolean takingResult = index == 4;
        if (takingResult) {
            if (!mergeItemStack(moving, 5, 41, true)) return ItemStack.EMPTY;
            slot.onSlotChange(moving, original);
            slot.onTake(player, crafted);
        } else if (index < 5) {
            if (!mergeItemStack(moving, 5, 41, true)) return ItemStack.EMPTY;
        } else if (!mergeItemStack(moving, 0, 4, false)) {
            return ItemStack.EMPTY;
        }

        // mergeItemStack mutates a table input stack directly, without calling
        // IInventory.decrStackSize(). Remove the same number of physical tabletop
        // spools when shift-clicking slot 0 into the player inventory.
        if (index == 0) {
            int movedCount = original.getCount() - moving.getCount();
            if (movedCount > 0) table.onSpoolItemsTaken(movedCount);
        }

        // The output slot is recalculated by the tile entity in onTake(). Do not overwrite
        // that freshly calculated preview with the emptied ItemStack instance we just moved.
        if (!takingResult) {
            if (moving.isEmpty()) slot.putStack(ItemStack.EMPTY);
            else slot.onSlotChanged();
        }

        return original;
    }
}
