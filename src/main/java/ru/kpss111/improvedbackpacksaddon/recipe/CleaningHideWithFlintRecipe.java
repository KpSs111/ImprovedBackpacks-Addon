package ru.kpss111.improvedbackpacksaddon.recipe;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import ru.kpss111.improvedbackpacksaddon.item.AddonItems;

public class CleaningHideWithFlintRecipe extends ShapelessOreRecipe {
    public CleaningHideWithFlintRecipe() {
        super(null, new ItemStack(AddonItems.cleanedHide), AddonItems.rawHide, Items.FLINT);
    }
}
