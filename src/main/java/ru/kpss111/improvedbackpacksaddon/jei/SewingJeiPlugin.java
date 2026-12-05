package ru.kpss111.improvedbackpacksaddon.jei;

import mezz.jei.api.JEIPlugin;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.IJeiRuntime;
import mezz.jei.api.IRecipeRegistry;
import mezz.jei.api.recipe.IRecipeCategory;
import mezz.jei.api.recipe.IRecipeWrapper;
import mezz.jei.api.recipe.VanillaRecipeCategoryUid;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import ru.kpss111.improvedbackpacksaddon.config.AddonConfig;
import ru.kpss111.improvedbackpacksaddon.item.AddonItems;
import ru.kpss111.improvedbackpacksaddon.block.AddonBlocks;
import ru.kpss111.improvedbackpacksaddon.gui.GuiSewingTable;

import java.util.ArrayList;

@JEIPlugin
public class SewingJeiPlugin implements IModPlugin {
    private static final String ORIGINAL_BACKPACK_DYE_WRAPPER =
            "ru.poopycoders.improvedbackpacks.integration.jei.BackpackDyeWrapper";

    @Override
    public void registerCategories(IRecipeCategoryRegistration registry) {
        registry.addRecipeCategories(new SewingTableCategory(registry.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void register(IModRegistry registry) {
        registry.handleRecipes(SewingDisplayRecipe.class, SewingRecipeWrapper::new, SewingTableCategory.UID);
        registry.addRecipes(SewingJeiRecipes.create(), SewingTableCategory.UID);
        registry.addRecipeCatalyst(new ItemStack(AddonBlocks.sewingTableItem), SewingTableCategory.UID);
        registry.addRecipeClickArea(GuiSewingTable.class, 110, 15, 29, 25, SewingTableCategory.UID);

        if (AddonConfig.showLeatherProcessInfo) {
            String washedHideDescription =
                    "jei.description.improvedbackpacks_addon.washed_cleaned_hide";

            // Both stages use the same processing description.
            registry.addDescription(new ItemStack(AddonItems.cleanedHide), washedHideDescription);
            registry.addDescription(new ItemStack(AddonItems.washedHide), washedHideDescription);

            String tannedLeatherDescription = Loader.isModLoaded("hitwithaxe")
                    ? "jei.description.improvedbackpacks_addon.tanned_leather_leather_bark"
                    : "jei.description.improvedbackpacks_addon.tanned_leather_leather_bonemeal";

            // Show the same tanning description on vanilla leather and the resulting tanned leather.
            registry.addDescription(new ItemStack(Items.LEATHER), tannedLeatherDescription);

            Item tannedLeather = ForgeRegistries.ITEMS.getValue(
                    new ResourceLocation("improvedbackpacks", "tanned_leather"));
            if (tannedLeather != null) {
                registry.addDescription(new ItemStack(tannedLeather), tannedLeatherDescription);
            }
        }
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        if (!Loader.isModLoaded("improvedbackpacks")) {
            return;
        }

        IRecipeRegistry recipeRegistry = jeiRuntime.getRecipeRegistry();
        IRecipeCategory craftingCategory =
                recipeRegistry.getRecipeCategory(VanillaRecipeCategoryUid.CRAFTING);
        if (craftingCategory == null) {
            return;
        }

        for (Object wrapper : new ArrayList<Object>(recipeRegistry.getRecipeWrappers(craftingCategory))) {
            if (wrapper instanceof IRecipeWrapper
                    && ORIGINAL_BACKPACK_DYE_WRAPPER.equals(wrapper.getClass().getName())) {
                recipeRegistry.hideRecipe((IRecipeWrapper) wrapper, VanillaRecipeCategoryUid.CRAFTING);
            }
        }
    }
}
