package ru.kpss111.improvedbackpacksaddon.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import ru.kpss111.improvedbackpacksaddon.ImprovedBackpacksAddon;
import ru.kpss111.improvedbackpacksaddon.tile.TileEntitySewingTable;

public class GuiSewingTable extends GuiContainer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(ImprovedBackpacksAddon.MODID, "textures/gui/sewing_table.png");
    private static final ResourceLocation EMPTY_SPOOL =
            new ResourceLocation(ImprovedBackpacksAddon.MODID, "textures/gui/slots/empty_spool_slot.png");
    private static final ResourceLocation EMPTY_SHEARS =
            new ResourceLocation(ImprovedBackpacksAddon.MODID, "textures/gui/slots/empty_shears_slot.png");
    private final InventoryPlayer playerInventory;
    private final TileEntitySewingTable table;

    public GuiSewingTable(InventoryPlayer playerInventory, TileEntitySewingTable table) {
        super(new ContainerSewingTable(playerInventory, table));
        this.playerInventory = playerInventory;
        this.table = table;
        xSize = 176;
        ySize = 166;
    }

    /** GuiContainer tracks the hovered slot, but does not invoke its tooltip method in 1.12.2. */
    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        super.renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = net.minecraft.client.resources.I18n.format(
                "container.improvedbackpacks_addon.sewing_table");
        fontRenderer.drawString(title, (xSize - fontRenderer.getStringWidth(title)) / 2, 6, 0x404040);
        fontRenderer.drawString(playerInventory.getDisplayName().getUnformattedText(), 8, 70, 0x404040);

    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        mc.getTextureManager().bindTexture(TEXTURE);
        int left = (width - xSize) / 2;
        int top = (height - ySize) / 2;
        drawTexturedModalRect(left, top, 0, 0, xSize, ySize);

        if (table.getStackInSlot(0).isEmpty()) {
            mc.getTextureManager().bindTexture(EMPTY_SPOOL);
            drawModalRectWithCustomSizedTexture(left + 16, top + 16, 0, 0, 16, 16, 16, 16);
        }
        if (table.getStackInSlot(1).isEmpty()) {
            mc.getTextureManager().bindTexture(EMPTY_SHEARS);
            drawModalRectWithCustomSizedTexture(left + 16, top + 34, 0, 0, 16, 16, 16, 16);
        }
    }
}
