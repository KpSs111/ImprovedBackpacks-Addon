package ru.kpss111.improvedbackpacksaddon.tile;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;
import ru.kpss111.improvedbackpacksaddon.ImprovedBackpacksAddon;

public final class AddonTileEntities {
    private AddonTileEntities() {
    }

    public static void register() {
        GameRegistry.registerTileEntity(TileEntitySewingTable.class,
                new ResourceLocation(ImprovedBackpacksAddon.MODID, "sewing_table"));
    }
}
