# **Changelog**

## **1.1.2 — December 5, 2026**

### **Fixed**

- Fixed CraftTweaker sewing recipes accepting output stacks larger than one item.
- Fixed client/server pocket-capacity mismatches in multiplayer.
- Fixed cauldron tanning not consuming one complete ingredient set per hide.
- Fixed obsolete bundled HitWithAxe scripts remaining after the mod is removed; user-edited scripts are preserved.
- Crafting recipes for multicolored backpacks are available at the workbench.

## **1.1.0 — December 4, 2026**

### **Added**

- Added pockets for backpack upgrades.
- Added a hide-processing chain: raw hides drop instead of regular leather; they can be cleaned using shears or flint, washed in a water-filled cauldron, and dried in a furnace to obtain vanilla leather.
- Added a tanning process for vanilla leather in a cauldron. When HitWithAxe is installed, bark is used; otherwise, bone meal and charcoal are required.
- Added Russian localization for HitWithAxe and built-in CraftTweaker scripts for tree chopping, including separate compatibility scripts for additional mods.

### **Changed**

- The spool in the sewing table slot is now displayed on the table model. The number of spools installed by the player is displayed separately.
- HitWithAxe scripts are now installed automatically when both HitWithAxe and CraftTweaker are present.
- Changed backpack recipes: backpacks are now crafted using the sewing table, just like pockets.
- Added CraftTweaker support for adding, replacing, and removing sewing-table recipes; documented recipe IDs and ZenScript methods in the README.
- Removed wooden, stone, and other material-based upgrades.

### **Configuration**

- `pockets`: Maximum number of pockets of each size and the number of slots added by each pocket.
- `sewing.harddurabilityshears`: Increased shears durability consumption when used on the sewing table.
- `cauldron.consumeCauldronWater`: Whether to consume a water level when processing leather; disabled by default.
- `jei.showLeatherProcessInfo`: Whether to display leather-processing information in JEI; enabled by default.
