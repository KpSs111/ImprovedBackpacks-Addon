package ru.kpss111.improvedbackpacksaddon.recipe;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.GameRegistry;
import ru.kpss111.improvedbackpacksaddon.ImprovedBackpacksAddon;
import ru.kpss111.improvedbackpacksaddon.block.AddonBlocks;
import ru.kpss111.improvedbackpacksaddon.item.AddonItems;

public final class AddonRecipes {
    private AddonRecipes() {
    }

    /**
     * The old workbench recolouring recipes are no longer registered.
     * Tanned leather is now processed in a prepared cauldron.
     * This method remains the target of the existing coremod recipe hook.
     */
    public static void registerOriginalSmelting() {
        // Deliberately empty: no original backpack dyeing or bound-leather smelting recipes.
    }

    public static void registerCraftingRecipes() {
        GameRegistry.addShapedRecipe(new ResourceLocation(ImprovedBackpacksAddon.MODID, "sewing_spool"),
                null, new ItemStack(AddonItems.sewingSpool),
                "#", "S", "#",
                '#', "string",
                'S', "stickWood");

        GameRegistry.addShapedRecipe(new ResourceLocation(ImprovedBackpacksAddon.MODID, "sewing_table"),
                null, new ItemStack(AddonBlocks.sewingTableItem),
                "S@", "##", "##",
                'S', "stickWood",
                '@', "leather",
                '#', "plankWood");

        CleaningHideRecipe cleaningRecipe = new CleaningHideRecipe();
        cleaningRecipe.setRegistryName(new ResourceLocation(ImprovedBackpacksAddon.MODID,
                "clean_raw_hide"));
        ForgeRegistries.RECIPES.register(cleaningRecipe);

        GameRegistry.addSmelting(AddonItems.washedHide, new ItemStack(Items.LEATHER), 0.1F);
    }
}
