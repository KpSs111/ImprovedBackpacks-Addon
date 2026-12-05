## In-game configuration

Open Forge's **Mods** list, select **Improved Backpacks Addon**, and press
**Config**. Pocket limits and the number of slots granted by each pocket can
be changed there. Press **Done** to save and reload the values.

In multiplayer, the server's configuration remains authoritative: apply the
same settings on the server to keep client and server backpack capacities in
sync.

## Sewing table recipes (CraftTweaker)

CraftTweaker is optional. When it is installed, sewing-table recipes can be
changed from `.zs` files in the game's `scripts` folder. The add-on exposes
`mods.improvedbackpacks_addon.SewingTable` to ZenScript.

The built-in material recipe IDs are:

| ID | First input slot | Second input slot | Result |
| --- | --- | --- | --- |
| `bound_leather` | 1 tanned leather | 2 string | 1 bound leather |
| `pocket_tiny` | 1 bound leather | 1 bound leather | 1 small pocket |
| `pocket_medium` | 2 bound leather | 1 bound leather | 1 medium pocket |
| `pocket_large` | 3 bound leather | 1 bound leather | 1 large pocket |
| `backpack` | 5 bound leather | 5 bound leather | 1 backpack |
| `ender_backpack` | 8 obsidian | 1 eye of ender | 1 Ender Backpack |

The spool and shears are required by the table itself; they are not specified
in CraftTweaker recipe calls. Ingredient parameters accept CraftTweaker
`IIngredient` values, including item stacks and Ore Dictionary ingredients.

### Replace a built-in recipe

Calling `addRecipe` with an existing recipe ID replaces that recipe. This
example changes the small pocket recipe while keeping the result item:

```zenscript
mods.improvedbackpacks_addon.SewingTable.addRecipe(
    "pocket_tiny",
    <improvedbackpacks:bound_leather>, 1,
    <improvedbackpacks:bound_leather>, 1,
    <improvedbackpacks_addon:tiny_pocket>
);
```

### Add and remove recipes

Use a new ID to add a recipe. Remove one recipe by ID, or remove every recipe
that produces a specified output:

```zenscript
mods.improvedbackpacks_addon.SewingTable.addRecipe(
    "custom_leather_patch",
    <minecraft:leather>, 2,
    <minecraft:string>, 1,
    <minecraft:leather>
);

mods.improvedbackpacks_addon.SewingTable.removeRecipe("custom_leather_patch");
mods.improvedbackpacks_addon.SewingTable.removeRecipes(<improvedbackpacks_addon:tiny_pocket>);
```

`removeAll()` clears all material recipes and disables all three pocket
installation operations. Pocket installation can be controlled separately:

```zenscript
mods.improvedbackpacks_addon.SewingTable.removePocketInstallation("tiny");
mods.improvedbackpacks_addon.SewingTable.enablePocketInstallation("tiny");
```

Pocket type names are `tiny`, `medium`, and `large`. These methods affect
the special operation that attaches an existing pocket to an existing
backpack; they do not remove the pocket's material recipe.
removed. This does not affect the colored backpack recipes at the sewing
table.
