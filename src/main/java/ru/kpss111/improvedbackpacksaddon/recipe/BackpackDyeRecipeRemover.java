package ru.kpss111.improvedbackpacksaddon.recipe;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.registries.ForgeRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public final class BackpackDyeRecipeRemover {
    private static final Logger LOGGER = LogManager.getLogger("ImprovedBackpacks-Addon");
    private static final ResourceLocation TARGET_BACKPACK =
            new ResourceLocation("improvedbackpacks", "backpack");
    private static final String ORIGINAL_RECIPE_PREFIX = "backpack_dyeing_";
    private static final String ORIGINAL_RECIPE_CLASS =
            "ru.poopycoders.improvedbackpacks.init.recipes.RecipeBackpackDye";

    private BackpackDyeRecipeRemover() {
    }

    @SuppressWarnings("unchecked")
    public static void removeOriginalWorkbenchDyeRecipes() {
        disableOriginalBackpackDyeing();

        ForgeRegistry<IRecipe> registry = (ForgeRegistry<IRecipe>) (Object) ForgeRegistries.RECIPES;
        boolean wasLocked = registry.isLocked();
        if (wasLocked) {
            registry.unfreeze();
        }

        try {
            List<ResourceLocation> remove = new ArrayList<ResourceLocation>();

            for (IRecipe recipe : new ArrayList<IRecipe>(registry.getValuesCollection())) {
                ResourceLocation key = registry.getKey(recipe);
                if (key == null) {
                    key = recipe.getRegistryName();
                }
                if (key == null) {
                    continue;
                }

                if (isOriginalBackpackDyeRecipe(recipe, key) || isTargetModItemWithDye(recipe)) {
                    remove.add(key);
                }
            }

            for (ResourceLocation key : remove) {
                registry.remove(key);
            }

            LOGGER.info("Removed {} Improved Backpacks dye recipes from the crafting registry.", remove.size());
        } finally {
            if (wasLocked) {
                registry.freeze();
            }
        }
    }

    private static boolean isOriginalBackpackDyeRecipe(IRecipe recipe, ResourceLocation key) {
        boolean hasOriginalRecipeId = "improvedbackpacks".equals(key.getResourceDomain())
                && key.getResourcePath().startsWith(ORIGINAL_RECIPE_PREFIX);

        return hasOriginalRecipeId || ORIGINAL_RECIPE_CLASS.equals(recipe.getClass().getName());
    }

    /**
     * Detects ordinary recipes that create the original backpack item and use vanilla dye.
     * Improved Backpacks' own dynamic dye recipes are handled by their exact registry IDs above:
     * their getRecipeOutput() and getIngredients() are empty by design.
     */
    private static boolean isTargetModItemWithDye(IRecipe recipe) {
        if (recipe == null) {
            return false;
        }

        ItemStack output = recipe.getRecipeOutput();
        if (output.isEmpty()) {
            return false;
        }

        ResourceLocation regName = output.getItem().getRegistryName();
        boolean isTargetItem = TARGET_BACKPACK.equals(regName);
        if (!isTargetItem) {
            return false;
        }

        for (Ingredient ingredient : recipe.getIngredients()) {
            if (ingredient == null) {
                continue;
            }

            for (ItemStack stack : ingredient.getMatchingStacks()) {
                if (!stack.isEmpty() && stack.getItem() == Items.DYE) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Disables the original mod's dynamic recipe matcher as a fallback.
     * The saved configuration file is not modified.
     */
    private static void disableOriginalBackpackDyeing() {
        try {
            Class<?> configClass = Class.forName("ru.poopycoders.improvedbackpacks.init.ModConfig");
            Field allowDyeBackpacks = configClass.getField("allowDyeBackpacks");
            allowDyeBackpacks.setBoolean(null, false);
        } catch (ReflectiveOperationException | LinkageError e) {
            LOGGER.warn("Could not disable the original Improved Backpacks dye option.", e);
        }
    }
}
