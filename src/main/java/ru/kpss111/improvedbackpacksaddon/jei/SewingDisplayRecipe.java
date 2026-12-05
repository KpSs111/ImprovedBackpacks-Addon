package ru.kpss111.improvedbackpacksaddon.jei;

import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SewingDisplayRecipe {
    private final List<List<ItemStack>> inputs;
    private final ItemStack output;

    public SewingDisplayRecipe(List<List<ItemStack>> inputs, ItemStack output) {
        List<List<ItemStack>> copy = new ArrayList<List<ItemStack>>();
        for (List<ItemStack> slot : inputs) {
            List<ItemStack> stacks = new ArrayList<ItemStack>();
            for (ItemStack stack : slot) stacks.add(stack.copy());
            copy.add(stacks);
        }
        this.inputs = Collections.unmodifiableList(copy);
        this.output = output.copy();
    }

    public List<List<ItemStack>> getInputs() {
        return inputs;
    }

    public ItemStack getOutput() {
        return output;
    }
}
