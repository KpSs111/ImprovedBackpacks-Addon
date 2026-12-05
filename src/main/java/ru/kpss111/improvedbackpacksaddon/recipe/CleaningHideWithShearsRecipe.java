package ru.kpss111.improvedbackpacksaddon.recipe;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import ru.kpss111.improvedbackpacksaddon.item.AddonItems;

public class CleaningHideWithShearsRecipe extends ShapelessOreRecipe {
    public CleaningHideWithShearsRecipe() {
        super(null, new ItemStack(AddonItems.cleanedHide), AddonItems.rawHide, Items.SHEARS);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(InventoryCrafting inventory) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(
                inventory.getSizeInventory(), ItemStack.EMPTY);
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty() && stack.getItem() == Items.SHEARS) {
                ItemStack damaged = stack.copy();
                int nextDamage = damaged.getItemDamage() + 1;
                if (nextDamage < damaged.getMaxDamage()) {
                    damaged.setItemDamage(nextDamage);
                    remaining.set(slot, damaged);
                }
                break;
            }
        }
        return remaining;
    }
}
