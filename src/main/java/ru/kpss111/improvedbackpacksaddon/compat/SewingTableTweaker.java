package ru.kpss111.improvedbackpacksaddon.compat;

import crafttweaker.CraftTweakerAPI;
import crafttweaker.IAction;
import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.item.IIngredient;
import crafttweaker.api.item.IItemStack;
import crafttweaker.api.minecraft.CraftTweakerMC;
import net.minecraft.item.ItemStack;
import ru.kpss111.improvedbackpacksaddon.pocket.PocketKind;
import ru.kpss111.improvedbackpacksaddon.recipe.SewingRecipe;
import ru.kpss111.improvedbackpacksaddon.recipe.SewingRecipeRegistry;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@ZenClass("mods.improvedbackpacks_addon.SewingTable")
@ZenRegister
public final class SewingTableTweaker {
    private SewingTableTweaker() { }

    /** Adds or replaces a recipe. The two ingredients match the two lower input slots. */
    @ZenMethod
    public static void addRecipe(String name, IIngredient first, int firstCount,
                                 IIngredient second, int secondCount, IItemStack output) {
        if (first == null || second == null || output == null) {
            throw new IllegalArgumentException("Sewing recipe inputs and output cannot be null");
        }
        if (firstCount < 1 || firstCount > 64 || secondCount < 1 || secondCount > 64) {
            throw new IllegalArgumentException("Sewing recipe ingredient counts must be between 1 and 64");
        }
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Sewing recipe name cannot be empty");
        CraftTweakerAPI.apply(new AddRecipeAction(name, first, firstCount, second, secondCount, output));
    }

    @ZenMethod
    public static void removeRecipe(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Sewing recipe name cannot be empty");
        CraftTweakerAPI.apply(new RemoveRecipeAction(name));
    }

    @ZenMethod
    public static void removeRecipes(IItemStack output) {
        if (output == null) throw new IllegalArgumentException("Sewing recipe output cannot be null");
        CraftTweakerAPI.apply(new RemoveRecipesAction(output));
    }

    /** Clears all material recipes and disables all three pocket-installation operations. */
    @ZenMethod
    public static void removeAll() {
        CraftTweakerAPI.apply(new RemoveAllAction());
    }

    @ZenMethod
    public static void removePocketInstallation(String pocketType) {
        setPocketInstallation(pocketType, false);
    }

    @ZenMethod
    public static void enablePocketInstallation(String pocketType) {
        setPocketInstallation(pocketType, true);
    }

    private static void setPocketInstallation(String name, boolean enabled) {
        CraftTweakerAPI.apply(new PocketInstallationAction(parsePocketKind(name), enabled));
    }

    private static PocketKind parsePocketKind(String name) {
        if (name == null) throw new IllegalArgumentException("Pocket type cannot be null");
        switch (name.trim().toLowerCase(Locale.ROOT)) {
            case "tiny":
            case "small": return PocketKind.TINY;
            case "medium": return PocketKind.MEDIUM;
            case "large": return PocketKind.LARGE;
            default:
                throw new IllegalArgumentException("Unknown pocket type '" + name
                        + "'. Expected tiny, medium, or large.");
        }
    }

    private static final class AddRecipeAction implements IAction {
        private final SewingRecipe recipe;

        private AddRecipeAction(String name, IIngredient first, int firstCount,
                                IIngredient second, int secondCount, IItemStack output) {
            this.recipe = new SewingRecipe(name,
                    new CraftTweakerIngredient(first), firstCount,
                    new CraftTweakerIngredient(second), secondCount,
                    CraftTweakerMC.getItemStack(output));
        }

        @Override public void apply() { SewingRecipeRegistry.addRecipe(recipe); }
        @Override public String describe() { return "Added or replaced sewing-table recipe '" + recipe.getName() + "'"; }
    }

    private static final class RemoveRecipeAction implements IAction {
        private final String name;
        private RemoveRecipeAction(String name) { this.name = name; }
        @Override public void apply() { SewingRecipeRegistry.removeRecipe(name); }
        @Override public String describe() { return "Removed sewing-table recipe '" + name + "'"; }
    }

    private static final class RemoveRecipesAction implements IAction {
        private final ItemStack output;
        private RemoveRecipesAction(IItemStack output) { this.output = CraftTweakerMC.getItemStack(output); }
        @Override public void apply() { SewingRecipeRegistry.removeRecipesForOutput(output); }
        @Override public String describe() { return "Removed sewing-table recipes for " + output.getDisplayName(); }
    }

    private static final class RemoveAllAction implements IAction {
        @Override public void apply() { SewingRecipeRegistry.removeAll(); }
        @Override public String describe() { return "Removed all sewing-table recipes and pocket-installation operations"; }
    }

    private static final class PocketInstallationAction implements IAction {
        private final PocketKind kind;
        private final boolean enabled;
        private PocketInstallationAction(PocketKind kind, boolean enabled) {
            this.kind = kind;
            this.enabled = enabled;
        }
        @Override public void apply() { SewingRecipeRegistry.setPocketInstallationEnabled(kind, enabled); }
        @Override public String describe() {
            return (enabled ? "Enabled " : "Disabled ") + kind.name().toLowerCase(Locale.ROOT)
                    + " pocket installation at the sewing table";
        }
    }

    private static final class CraftTweakerIngredient implements SewingRecipe.IngredientMatcher {
        private final IIngredient ingredient;
        private final List<ItemStack> examples = new ArrayList<ItemStack>();

        private CraftTweakerIngredient(IIngredient ingredient) {
            this.ingredient = ingredient;
            for (IItemStack stack : ingredient.getItems()) {
                ItemStack example = CraftTweakerMC.getItemStack(stack);
                if (!example.isEmpty()) examples.add(example.copy());
            }
            if (examples.isEmpty()) {
                throw new IllegalArgumentException("CraftTweaker sewing ingredient has no displayable item matches");
            }
        }

        @Override
        public boolean matches(ItemStack stack) {
            if (stack == null || stack.isEmpty()) return false;
            ItemStack matcher = stack.copy();
            // CraftTweaker compares stack sizes inside IIngredient.matches().
            // Recipe counts are validated separately by SewingRecipe.
            matcher.setCount(ingredient.getAmount());
            return ingredient.matches(CraftTweakerMC.getIItemStack(matcher));
        }

        @Override
        public List<ItemStack> getExamples() {
            List<ItemStack> result = new ArrayList<ItemStack>();
            for (ItemStack stack : examples) result.add(stack.copy());
            return result;
        }
    }
}
