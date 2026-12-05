package ru.kpss111.improvedbackpacksaddon.block;

import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import ru.kpss111.improvedbackpacksaddon.ImprovedBackpacksAddon;

public final class AddonBlocks {
    public static BlockSewingTable sewingTable;
    public static ItemBlock sewingTableItem;
    public static BlockSewingSpool sewingSpool;

    private AddonBlocks() {
    }

    public static void register() {
        sewingTable = new BlockSewingTable();
        sewingTable.setRegistryName(new ResourceLocation(ImprovedBackpacksAddon.MODID, "sewing_table"));
        ForgeRegistries.BLOCKS.register(sewingTable);

        sewingTableItem = new ItemBlock(sewingTable);
        sewingTableItem.setUnlocalizedName(ImprovedBackpacksAddon.MODID + ".sewing_table");
        sewingTableItem.setRegistryName(sewingTable.getRegistryName());
        sewingTableItem.setCreativeTab(ImprovedBackpacksAddon.CREATIVE_TAB);
        ForgeRegistries.ITEMS.register(sewingTableItem);

        // Keep the legacy block registered so existing worlds can still load it.
        // New spool items place EntitySewingSpool instances instead.
        sewingSpool = new BlockSewingSpool();
        sewingSpool.setRegistryName(new ResourceLocation(ImprovedBackpacksAddon.MODID, "sewing_spool"));
        ForgeRegistries.BLOCKS.register(sewingSpool);
    }
}
