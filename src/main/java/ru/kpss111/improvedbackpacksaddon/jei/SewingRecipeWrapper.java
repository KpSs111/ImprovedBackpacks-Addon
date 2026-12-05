package ru.kpss111.improvedbackpacksaddon.jei;

import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeWrapper;
import mezz.jei.api.ingredients.VanillaTypes;

public class SewingRecipeWrapper implements IRecipeWrapper {
    private final SewingDisplayRecipe recipe;

    public SewingRecipeWrapper(SewingDisplayRecipe recipe) {
        this.recipe = recipe;
    }

    @Override
    public void getIngredients(IIngredients ingredients) {
        ingredients.setInputLists(VanillaTypes.ITEM, recipe.getInputs());
        ingredients.setOutput(VanillaTypes.ITEM, recipe.getOutput());
    }

    public SewingDisplayRecipe getRecipe() {
        return recipe;
    }
}
