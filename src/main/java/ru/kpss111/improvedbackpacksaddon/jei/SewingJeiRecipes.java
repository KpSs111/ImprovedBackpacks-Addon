package ru.kpss111.improvedbackpacksaddon.jei;

import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import ru.kpss111.improvedbackpacksaddon.item.AddonItems;
import ru.kpss111.improvedbackpacksaddon.pocket.PocketData;
import ru.kpss111.improvedbackpacksaddon.pocket.PocketKind;
import ru.kpss111.improvedbackpacksaddon.recipe.SewingRecipe;
import ru.kpss111.improvedbackpacksaddon.recipe.SewingRecipeRegistry;

import java.util.ArrayList;
import java.util.List;

public final class SewingJeiRecipes {
    private SewingJeiRecipes() { }

    public static List<SewingDisplayRecipe> create() {
        List<SewingDisplayRecipe> recipes = new ArrayList<SewingDisplayRecipe>();
        for (SewingRecipe recipe : SewingRecipeRegistry.getRecipes()) {
            addSewingRecipe(recipes, recipe.getFirstDisplayStacks(),
                    recipe.getSecondDisplayStacks(), recipe.getOutput());
        }

        Item backpack = ForgeRegistries.ITEMS.getValue(new ResourceLocation("improvedbackpacks", "backpack"));
        if (backpack != null) {
            // Existing colored backpacks can still receive pockets. No recipe here
            // creates a colored backpack from leather and wool.
            for (EnumDyeColor color : EnumDyeColor.values()) {
                ItemStack coloredPack = coloredBackpack(backpack, color);
                for (PocketKind kind : PocketKind.values()) {
                    Item pocket = pocketItem(kind);
                    if (pocket == null || !SewingRecipeRegistry.isPocketInstallationEnabled(kind)
                            || !PocketData.canInstall(coloredPack, kind)) continue;
                    ItemStack upgraded = PocketData.installPocket(coloredPack, kind);
                    if (!upgraded.isEmpty()) {
                        addPocketInstallation(recipes, coloredPack, new ItemStack(pocket), upgraded);
                    }
                }
            }
        }
        return recipes;
    }

    private static ItemStack coloredBackpack(Item backpack, EnumDyeColor color) {
        ItemStack result = new ItemStack(backpack);
        NBTTagCompound tag = result.hasTagCompound() ? result.getTagCompound().copy() : new NBTTagCompound();
        tag.setInteger("Color", color.getMetadata());
        result.setTagCompound(tag);
        return result;
    }

    private static Item pocketItem(PocketKind kind) {
        switch (kind) {
            case TINY: return AddonItems.tinyPocket;
            case MEDIUM: return AddonItems.mediumPocket;
            case LARGE: return AddonItems.largePocket;
            default: return null;
        }
    }

    private static void addPocketInstallation(List<SewingDisplayRecipe> recipes,
                                              ItemStack backpack, ItemStack pocket, ItemStack output) {
        List<List<ItemStack>> inputs = new ArrayList<List<ItemStack>>();
        inputs.add(one(new ItemStack(AddonItems.sewingSpool)));
        inputs.add(one(new ItemStack(Items.SHEARS)));
        inputs.add(one(backpack));
        inputs.add(one(pocket));
        recipes.add(new SewingDisplayRecipe(inputs, output));
    }

    private static void addSewingRecipe(List<SewingDisplayRecipe> recipes,
                                        List<ItemStack> first, List<ItemStack> second, ItemStack output) {
        if (first == null || first.isEmpty() || second == null || second.isEmpty()
                || output == null || output.isEmpty()) return;
        List<List<ItemStack>> inputs = new ArrayList<List<ItemStack>>();
        inputs.add(one(new ItemStack(AddonItems.sewingSpool)));
        inputs.add(one(new ItemStack(Items.SHEARS)));
        inputs.add(first);
        inputs.add(second);
        recipes.add(new SewingDisplayRecipe(inputs, output));
    }

    private static List<ItemStack> one(ItemStack stack) {
        List<ItemStack> list = new ArrayList<ItemStack>();
        list.add(stack);
        return list;
    }
}
