package ru.kpss111.improvedbackpacksaddon.proxy;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.FMLCommonHandler;
import ru.kpss111.improvedbackpacksaddon.block.AddonBlocks;
import ru.kpss111.improvedbackpacksaddon.client.ClientPocketConfigEvents;
import ru.kpss111.improvedbackpacksaddon.config.AddonConfigChangedHandler;
import ru.kpss111.improvedbackpacksaddon.config.OriginalConfigChangedHandler;
import ru.kpss111.improvedbackpacksaddon.entity.EntitySewingSpool;
import ru.kpss111.improvedbackpacksaddon.gui.AddonGuiHandler;
import ru.kpss111.improvedbackpacksaddon.gui.GuiSewingTable;
import ru.kpss111.improvedbackpacksaddon.item.AddonItems;
import ru.kpss111.improvedbackpacksaddon.render.RenderSewingSpool;
import ru.kpss111.improvedbackpacksaddon.tile.TileEntitySewingTable;
import ru.kpss111.improvedbackpacksaddon.tooltip.BackpackTooltipHandler;

public class ClientProxy extends CommonProxy {
    @Override
    public void registerModels() {
        MinecraftForge.EVENT_BUS.register(new BackpackTooltipHandler());
        MinecraftForge.EVENT_BUS.register(new AddonConfigChangedHandler());
        MinecraftForge.EVENT_BUS.register(new OriginalConfigChangedHandler());
        FMLCommonHandler.instance().bus().register(new ClientPocketConfigEvents());

        registerItem(AddonItems.sewingSpool);
        registerItem(AddonItems.rawHide);
        registerItem(AddonItems.cleanedHide);
        registerItem(AddonItems.washedHide);
        registerItem(AddonItems.tinyPocket);
        registerItem(AddonItems.mediumPocket);
        registerItem(AddonItems.largePocket);
        registerItem(AddonBlocks.sewingTableItem);

        RenderingRegistry.registerEntityRenderingHandler(
                EntitySewingSpool.class, RenderSewingSpool::new);
    }

    @Override
    public Object createClientGui(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id != AddonGuiHandler.SEWING_TABLE) return null;
        if (world.getTileEntity(new BlockPos(x, y, z)) instanceof TileEntitySewingTable) {
            return new GuiSewingTable(player.inventory,
                    (TileEntitySewingTable) world.getTileEntity(new BlockPos(x, y, z)));
        }
        return null;
    }

    private void registerItem(Item item) {
        ModelLoader.setCustomModelResourceLocation(item, 0,
                new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }
}
