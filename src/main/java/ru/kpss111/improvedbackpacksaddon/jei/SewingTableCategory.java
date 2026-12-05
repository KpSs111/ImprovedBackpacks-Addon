package ru.kpss111.improvedbackpacksaddon.jei;

import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.resources.I18n;
import ru.kpss111.improvedbackpacksaddon.ImprovedBackpacksAddon;

public class SewingTableCategory implements IRecipeCategory<SewingRecipeWrapper> {
    public static final String UID = ImprovedBackpacksAddon.MODID + ".sewing_table";
    private final IDrawable background;
    private final IDrawable icon;

    public SewingTableCategory(IGuiHelper helper) {
        background = helper.createDrawable(
                new ResourceLocation(ImprovedBackpacksAddon.MODID, "textures/gui/sewing_table_jei.png"),
                0, 0, 147, 40);
        icon = helper.createDrawableIngredient(new net.minecraft.item.ItemStack(
                ru.kpss111.improvedbackpacksaddon.block.AddonBlocks.sewingTableItem));
    }

    @Override public String getUid() { return UID; }
    @Override public String getTitle() { return I18n.format("jei.category.improvedbackpacks_addon.sewing_table"); }
    @Override public String getModName() { return "Improved Backpacks"; }
    @Override public IDrawable getBackground() { return background; }
    @Override public IDrawable getIcon() { return icon; }

    @Override
    public void setRecipe(IRecipeLayout layout, SewingRecipeWrapper wrapper, IIngredients ingredients) {
        IGuiItemStackGroup stacks = layout.getItemStacks();
        stacks.init(0, true, 0, 0);
        stacks.init(1, true, 0, 22);
        stacks.init(3, true, 22, 11);
        stacks.init(4, true, 71, 11);
        stacks.init(5, false, 129, 11);

        java.util.List<java.util.List<net.minecraft.item.ItemStack>> inputs =
                ingredients.getInputs(mezz.jei.api.ingredients.VanillaTypes.ITEM);
        stacks.set(0, inputs.get(0));
        stacks.set(1, inputs.get(1));
        stacks.set(3, inputs.get(2));
        stacks.set(4, inputs.get(3));
        stacks.set(5, ingredients.getOutputs(mezz.jei.api.ingredients.VanillaTypes.ITEM).get(0));
    }
}
