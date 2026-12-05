#modloaded naturesaura
import mods.hitwithaxe.Chopping;

// Ancient
Chopping.addRecipe("naturesaura:ancient_log", 1, "hitwithaxe:debarked_ancient", 0, <hitwithaxe:bark:32>); //X Axis
Chopping.addRecipe("naturesaura:ancient_log", 2, "hitwithaxe:debarked_ancient", 1, <hitwithaxe:bark:32>); //Y Axis
Chopping.addRecipe("naturesaura:ancient_log", 3, "hitwithaxe:debarked_ancient", 2, <hitwithaxe:bark:32>); //Z Axis
Chopping.addRecipe("hitwithaxe:debarked_ancient", 32767, <naturesaura:ancient_planks>);


//Plank -> Stick
Chopping.addRecipe("naturesaura:ancient_planks", 32767, <minecraft:stick> * 2);
