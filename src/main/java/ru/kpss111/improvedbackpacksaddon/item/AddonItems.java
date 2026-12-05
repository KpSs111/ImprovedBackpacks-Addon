package ru.kpss111.improvedbackpacksaddon.item;

import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import ru.kpss111.improvedbackpacksaddon.ImprovedBackpacksAddon;
import ru.kpss111.improvedbackpacksaddon.pocket.PocketKind;

public final class AddonItems {
    public static Item sewingSpool;
    public static Item rawHide;
    public static Item cleanedHide;
    public static Item washedHide;
    public static ItemPocket tinyPocket;
    public static ItemPocket mediumPocket;
    public static ItemPocket largePocket;

    private AddonItems() {
    }

    public static void register() {
        sewingSpool = register(new ItemSewingSpool(), "sewing_spool");
        rawHide = register(new ItemRawHide(), "raw_hide");
        cleanedHide = register(new Item().setCreativeTab(ImprovedBackpacksAddon.CREATIVE_TAB), "cleaned_hide");
        washedHide = register(new Item().setCreativeTab(ImprovedBackpacksAddon.CREATIVE_TAB), "washed_hide");
        tinyPocket = register(new ItemPocket(PocketKind.TINY), "tiny_pocket");
        mediumPocket = register(new ItemPocket(PocketKind.MEDIUM), "medium_pocket");
        largePocket = register(new ItemPocket(PocketKind.LARGE), "large_pocket");
    }

    private static <T extends Item> T register(T item, String name) {
        item.setUnlocalizedName(ImprovedBackpacksAddon.MODID + "." + name);
        item.setRegistryName(new ResourceLocation(ImprovedBackpacksAddon.MODID, name));
        ForgeRegistries.ITEMS.register(item);
        return item;
    }
}
