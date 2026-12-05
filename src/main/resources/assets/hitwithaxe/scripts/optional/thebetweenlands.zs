#modloaded thebetweenlands
import mods.hitwithaxe.Chopping;

//Weedwood
Chopping.addRecipe("thebetweenlands:log_weedwood", 0, "hitwithaxe:debarked_weedwood", 1, <hitwithaxe:bark:21>); //Y Axis
Chopping.addRecipe("thebetweenlands:log_weedwood", 4, "hitwithaxe:debarked_weedwood", 0, <hitwithaxe:bark:21>); //X Axis
Chopping.addRecipe("thebetweenlands:log_weedwood", 8, "hitwithaxe:debarked_weedwood", 2, <hitwithaxe:bark:21>); //Z Axis
Chopping.addRecipe("thebetweenlands:log_weedwood", 12, "hitwithaxe:debarked_weedwood", 1, <hitwithaxe:bark:21>); //None Axis
Chopping.addRecipe("hitwithaxe:debarked_weedwood", 32767, <thebetweenlands:weedwood_planks>);


//Rubber
Chopping.addRecipe("thebetweenlands:log_rubber", 32767, "hitwithaxe:debarked_rubber", 1, <hitwithaxe:bark:17>); //None Axis
Chopping.addRecipe("hitwithaxe:debarked_rubber", 32767, <thebetweenlands:rubber_tree_planks>);


//Giant Root
Chopping.addRecipe("thebetweenlands:giant_root", 32767, "hitwithaxe:debarked_root", 1, <hitwithaxe:bark:16>); //None Axis
Chopping.addRecipe("hitwithaxe:debarked_root", 32767, <thebetweenlands:giant_root_planks>);


//Plank -> Stick
Chopping.addRecipe("thebetweenlands:weedwood_planks", 32767, <minecraft:stick> * 2);
//Plank -> Stick
Chopping.addRecipe("thebetweenlands:rubber_tree_planks", 32767, <minecraft:stick> * 2);
//Plank -> Stick
Chopping.addRecipe("thebetweenlands:giant_root_planks", 32767, <minecraft:stick> * 2);
