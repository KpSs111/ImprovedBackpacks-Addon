package ru.kpss111.improvedbackpacksaddon.recipe;

import net.minecraft.item.ItemStack;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class SewingRecipe {
    public interface IngredientMatcher {
        boolean matches(ItemStack stack);
        List<ItemStack> getExamples();
    }

    private final String name;
    private final IngredientMatcher firstInput;
    private final int firstCount;
    private final IngredientMatcher secondInput;
    private final int secondCount;
    private final ItemStack output;

    public SewingRecipe(String name, IngredientMatcher firstInput, int firstCount,
                        IngredientMatcher secondInput, int secondCount, ItemStack output) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Sewing recipe name cannot be empty");
        if (firstInput == null || secondInput == null) throw new IllegalArgumentException("Both sewing-table input slots need an ingredient");
        if (firstCount < 1 || firstCount > 64 || secondCount < 1 || secondCount > 64) {
            throw new IllegalArgumentException("Sewing recipe ingredient counts must be between 1 and 64");
        }
        if (output == null || output.isEmpty()) throw new IllegalArgumentException("Sewing recipe output cannot be empty");
        if (output.getCount() != 1) {
            throw new IllegalArgumentException("Sewing recipe output must contain exactly one item; output stacks larger than 1 are not supported");
        }
        this.name = name.trim().toLowerCase(java.util.Locale.ROOT);
        this.firstInput = firstInput;
        this.firstCount = firstCount;
        this.secondInput = secondInput;
        this.secondCount = secondCount;
        this.output = output.copy();
    }

    public String getName() { return name; }
    public int getFirstCount() { return firstCount; }
    public int getSecondCount() { return secondCount; }
    public int getShearsDamage() { return firstCount + secondCount; }
    public ItemStack getOutput() { return output.copy(); }

    public boolean matches(ItemStack first, ItemStack second) {
        return first != null && !first.isEmpty() && first.getCount() >= firstCount
                && firstInput.matches(first)
                && second != null && !second.isEmpty() && second.getCount() >= secondCount
                && secondInput.matches(second);
    }

    public List<ItemStack> getFirstDisplayStacks() { return withCount(firstInput.getExamples(), firstCount); }
    public List<ItemStack> getSecondDisplayStacks() { return withCount(secondInput.getExamples(), secondCount); }

    public static IngredientMatcher exact(ItemStack stack) {
        if (stack == null || stack.isEmpty()) throw new IllegalArgumentException("Cannot create a sewing ingredient from an empty stack");
        return anyOf(Collections.singletonList(stack));
    }

    public static IngredientMatcher anyOf(List<ItemStack> stacks) {
        final List<ItemStack> examples = new ArrayList<ItemStack>();
        if (stacks != null) {
            for (ItemStack stack : stacks) {
                if (stack != null && !stack.isEmpty()) examples.add(stack.copy());
            }
        }
        return new IngredientMatcher() {
            @Override
            public boolean matches(ItemStack candidate) {
                if (candidate == null || candidate.isEmpty()) return false;
                for (ItemStack example : examples) {
                    if (ItemStack.areItemsEqual(example, candidate)
                            && ItemStack.areItemStackTagsEqual(example, candidate)) return true;
                }
                return false;
            }
            @Override
            public List<ItemStack> getExamples() {
                List<ItemStack> copy = new ArrayList<ItemStack>();
                for (ItemStack example : examples) copy.add(example.copy());
                return copy;
            }
        };
    }

    private static List<ItemStack> withCount(List<ItemStack> stacks, int count) {
        List<ItemStack> result = new ArrayList<ItemStack>();
        if (stacks != null) {
            for (ItemStack stack : stacks) {
                if (stack == null || stack.isEmpty()) continue;
                ItemStack copy = stack.copy();
                copy.setCount(count);
                result.add(copy);
            }
        }
        return result;
    }
}
