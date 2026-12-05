package ru.kpss111.improvedbackpacksaddon.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;
import ru.kpss111.improvedbackpacksaddon.ImprovedBackpacksAddon;
import ru.kpss111.improvedbackpacksaddon.tile.TileEntitySewingTable;

public class AddonGuiHandler implements IGuiHandler {
    public static final int SEWING_TABLE = 1;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id != SEWING_TABLE) return null;
        TileEntitySewingTable table = getTable(world, x, y, z);
        return table == null ? null : new ContainerSewingTable(player.inventory, table);
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return ImprovedBackpacksAddon.PROXY.createClientGui(id, player, world, x, y, z);
    }

    private TileEntitySewingTable getTable(World world, int x, int y, int z) {
        if (world.getTileEntity(new BlockPos(x, y, z)) instanceof TileEntitySewingTable) {
            return (TileEntitySewingTable) world.getTileEntity(new BlockPos(x, y, z));
        }
        return null;
    }
}
