package ru.kpss111.improvedbackpacksaddon.recipe;

import com.google.common.collect.Lists;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.NonNullList;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import ru.kpss111.improvedbackpacksaddon.item.AddonItems;

public class CleaningHideRecipe extends ShapelessOreRecipe {
    private static Ingredient createToolIngredient() {
        return Ingredient.merge(Lists.newArrayList(
                Ingredient.fromItem(Items.SHEARS),
                Ingredient.fromItem(Items.FLINT)));
    }

    public CleaningHideRecipe() {
        super(null, new ItemStack(AddonItems.cleanedHide),
                AddonItems.rawHide, createToolIngredient());
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(InventoryCrafting inventory) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(
                inventory.getSizeInventory(), ItemStack.EMPTY);

        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty() || stack.getItem() != Items.SHEARS) continue;

            ItemStack damaged = stack.copy();
            int newDamage = damaged.getItemDamage() + 1;
            if (newDamage < damaged.getMaxDamage()) {
                damaged.setItemDamage(newDamage);
                remaining.set(slot, damaged);
            }
            break;
        }
        return remaining;
    }
}
