package ru.kpss111.improvedbackpacksaddon.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import ru.kpss111.improvedbackpacksaddon.ImprovedBackpacksAddon;
import ru.kpss111.improvedbackpacksaddon.pocket.PocketData;

/**
 * Renders the 18x18 backing texture over cells in the final backpack row which
 * are visible in the GUI grid but are not part of the actual inventory.
 */
@SideOnly(Side.CLIENT)
public final class BackpackGuiOverlay {
    private static final ResourceLocation BACK_TEXTURE = new ResourceLocation(
            ImprovedBackpacksAddon.MODID, "textures/gui/back.png");

    private BackpackGuiOverlay() {
    }

    public static void drawMissingSlots(Object inventory, int guiLeft, int guiTop, int inventoryRows) {
        Minecraft minecraft = Minecraft.getMinecraft();
        int capacity = Math.max(0, Math.min(256, PocketData.calculateInventorySizeForStorage(inventory)));
        // Like Improved Backpacks 1.16.5 BackpackScreen, row count is ceil(slots / 9).
        int rows = (capacity + 8) / 9;
        if (capacity <= 0 || rows <= 0 || inventoryRows != rows) {
            return;
        }

        int usedColumns = capacity % 9;
        if (usedColumns == 0) {
            return;
        }

        int finalRow = rows - 1;
        int y = guiTop + 17 + finalRow * 18;
        minecraft.getTextureManager().bindTexture(BACK_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        // 1.12.2's original GUI texture contains a static 9-column slot grid.
        // Paint only cells that are outside the live inventory capacity.
        for (int column = usedColumns; column < 9; column++) {
            int x = guiLeft + 7 + column * 18;
            Gui.drawModalRectWithCustomSizedTexture(x, y, 0.0F, 0.0F,
                    18, 18, 18.0F, 18.0F);
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
