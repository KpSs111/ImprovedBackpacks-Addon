package ru.kpss111.improvedbackpacksaddon.recipe;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.oredict.OreDictionary;
import ru.kpss111.improvedbackpacksaddon.item.AddonItems;
import ru.kpss111.improvedbackpacksaddon.pocket.PocketKind;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class SewingRecipeRegistry {
    private interface RegistryOperation { void apply(); }

    private static final Map<String, SewingRecipe> RECIPES = new LinkedHashMap<String, SewingRecipe>();
    private static final List<RegistryOperation> PENDING = new ArrayList<RegistryOperation>();
    private static final Set<PocketKind> DISABLED_POCKET_INSTALLATIONS =
            EnumSet.noneOf(PocketKind.class);
    private static boolean initialized;

    private SewingRecipeRegistry() { }

    /** Registers defaults once, then applies CraftTweaker operations queued during earlier pre-init. */
    public static synchronized void registerDefaults() {
        if (initialized) return;
        ItemStack tannedLeather = itemStack("improvedbackpacks", "tanned_leather");
        ItemStack boundLeather = itemStack("improvedbackpacks", "bound_leather");
        ItemStack backpack = itemStack("improvedbackpacks", "backpack");
        ItemStack enderBackpack = itemStack("improvedbackpacks", "ender_backpack");

        if (!tannedLeather.isEmpty() && !boundLeather.isEmpty()) {
            addDefault("bound_leather", SewingRecipe.exact(tannedLeather), 1,
                    SewingRecipe.exact(new ItemStack(Items.STRING)), 2, boundLeather);
        }
        if (!boundLeather.isEmpty()) {
            if (AddonItems.tinyPocket != null) {
                addDefault("pocket_tiny", SewingRecipe.exact(boundLeather), 1,
                        SewingRecipe.exact(boundLeather), 1, new ItemStack(AddonItems.tinyPocket));
            }
            if (AddonItems.mediumPocket != null) {
                addDefault("pocket_medium", SewingRecipe.exact(boundLeather), 2,
                        SewingRecipe.exact(boundLeather), 1, new ItemStack(AddonItems.mediumPocket));
            }
            if (AddonItems.largePocket != null) {
                addDefault("pocket_large", SewingRecipe.exact(boundLeather), 3,
                        SewingRecipe.exact(boundLeather), 1, new ItemStack(AddonItems.largePocket));
            }
            if (!backpack.isEmpty()) {
                addDefault("backpack", SewingRecipe.exact(boundLeather), 5,
                        SewingRecipe.exact(boundLeather), 5, backpack);
            }
        }
        // Colored backpacks remain craftable at the sewing table. Only the original
        // crafting-table dye recipes are removed by BackpackDyeRecipeRemover.
        if (!boundLeather.isEmpty() && !backpack.isEmpty()) {
            for (EnumDyeColor color : EnumDyeColor.values()) {
                ItemStack coloredBackpack = backpack.copy();
                NBTTagCompound colorTag = coloredBackpack.hasTagCompound()
                        ? coloredBackpack.getTagCompound().copy() : new NBTTagCompound();
                colorTag.setInteger("Color", color.getMetadata());
                coloredBackpack.setTagCompound(colorTag);

                ItemStack coloredWool = new ItemStack(Blocks.WOOL, 1, color.getMetadata());
                addDefault("backpack_" + color.getName(),
                        SewingRecipe.exact(boundLeather), 5,
                        SewingRecipe.exact(coloredWool), 3,
                        coloredBackpack);
            }
        }

        if (!enderBackpack.isEmpty() && isEnderBackpackEnabled()) {
            List<ItemStack> obsidian = new ArrayList<ItemStack>();
            for (ItemStack stack : OreDictionary.getOres("obsidian")) {
                if (stack != null && !stack.isEmpty()) obsidian.add(stack.copy());
            }
            if (obsidian.isEmpty()) obsidian.add(new ItemStack(Item.getItemFromBlock(Blocks.OBSIDIAN)));
            addDefault("ender_backpack", SewingRecipe.anyOf(obsidian), 8,
                    SewingRecipe.exact(new ItemStack(Items.ENDER_EYE)), 1, enderBackpack);
        }

        initialized = true;
        List<RegistryOperation> queued = new ArrayList<RegistryOperation>(PENDING);
        PENDING.clear();
        for (RegistryOperation operation : queued) operation.apply();
    }

    public static synchronized void addRecipe(final SewingRecipe recipe) {
        runOrQueue(new RegistryOperation() {
            @Override public void apply() { RECIPES.put(recipe.getName(), recipe); }
        });
    }

    public static synchronized void removeRecipe(final String name) {
        final String key = normalizeName(name);
        runOrQueue(new RegistryOperation() {
            @Override public void apply() { RECIPES.remove(key); }
        });
    }

    public static synchronized void removeRecipesForOutput(final ItemStack output) {
        final ItemStack target = output == null ? ItemStack.EMPTY : output.copy();
        runOrQueue(new RegistryOperation() {
            @Override
            public void apply() {
                if (target.isEmpty()) return;
                List<String> remove = new ArrayList<String>();
                for (SewingRecipe recipe : RECIPES.values()) {
                    ItemStack result = recipe.getOutput();
                    if (ItemStack.areItemsEqual(result, target)
                            && ItemStack.areItemStackTagsEqual(result, target)) remove.add(recipe.getName());
                }
                for (String name : remove) RECIPES.remove(name);
            }
        });
    }

    public static synchronized void removeAll() {
        runOrQueue(new RegistryOperation() {
            @Override
            public void apply() {
                RECIPES.clear();
                DISABLED_POCKET_INSTALLATIONS.addAll(EnumSet.allOf(PocketKind.class));
            }
        });
    }

    public static synchronized void setPocketInstallationEnabled(final PocketKind kind,
                                                                  final boolean enabled) {
        if (kind == null) throw new IllegalArgumentException("Pocket type cannot be null");
        runOrQueue(new RegistryOperation() {
            @Override
            public void apply() {
                if (enabled) DISABLED_POCKET_INSTALLATIONS.remove(kind);
                else DISABLED_POCKET_INSTALLATIONS.add(kind);
            }
        });
    }

    public static synchronized boolean isPocketInstallationEnabled(@Nullable PocketKind kind) {
        return kind != null && !DISABLED_POCKET_INSTALLATIONS.contains(kind);
    }

    @Nullable
    public static synchronized SewingRecipe findRecipe(ItemStack first, ItemStack second) {
        if (!initialized) return null;
        for (SewingRecipe recipe : RECIPES.values()) {
            if (recipe.matches(first, second)) return recipe;
        }
        return null;
    }

    public static synchronized List<SewingRecipe> getRecipes() {
        return new ArrayList<SewingRecipe>(RECIPES.values());
    }

    private static void addDefault(String name, SewingRecipe.IngredientMatcher first, int firstCount,
                                   SewingRecipe.IngredientMatcher second, int secondCount, ItemStack output) {
        RECIPES.put(name, new SewingRecipe(name, first, firstCount, second, secondCount, output));
    }

    private static void runOrQueue(RegistryOperation operation) {
        if (initialized) operation.apply();
        else PENDING.add(operation);
    }

    private static String normalizeName(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Sewing recipe name cannot be empty");
        return name.trim().toLowerCase(Locale.ROOT);
    }

    private static ItemStack itemStack(String domain, String path) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(domain, path));
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    private static boolean isEnderBackpackEnabled() {
        try {
            Class<?> config = Class.forName("ru.poopycoders.improvedbackpacks.init.ModConfig");
            return config.getField("enderBackpackEnabled").getBoolean(null);
        } catch (ReflectiveOperationException exception) {
            return true;
        }
    }
}
