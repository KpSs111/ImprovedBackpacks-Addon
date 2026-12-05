package ru.kpss111.improvedbackpacksaddon.tooltip;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import ru.kpss111.improvedbackpacksaddon.pocket.PocketData;
import ru.kpss111.improvedbackpacksaddon.pocket.PocketKind;

@SideOnly(Side.CLIENT)
public final class BackpackTooltipHandler {
    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!PocketData.isBackpack(stack)) {
            return;
        }

        addPocketLine(event, stack, PocketKind.TINY,
                "tooltip.improvedbackpacks_addon.backpack.tiny_pockets");
        addPocketLine(event, stack, PocketKind.MEDIUM,
                "tooltip.improvedbackpacks_addon.backpack.medium_pockets");
        addPocketLine(event, stack, PocketKind.LARGE,
                "tooltip.improvedbackpacks_addon.backpack.large_pockets");

        Minecraft minecraft = Minecraft.getMinecraft();
        if (GuiScreen.isShiftKeyDown()) {
            String useKey = GameSettings.getKeyDisplayString(
                    minecraft.gameSettings.keyBindUseItem.getKeyCode());
            event.getToolTip().add(TextFormatting.GRAY + I18n.format("tooltip.hint.place", useKey));
            event.getToolTip().add(TextFormatting.GRAY + I18n.format("tooltip.hint.rename", useKey));
        } else {
            String sneakKey = GameSettings.getKeyDisplayString(
                    minecraft.gameSettings.keyBindSneak.getKeyCode());
            event.getToolTip().add(TextFormatting.GRAY + I18n.format("tooltip.backpack_info", sneakKey));
        }
    }

    private static void addPocketLine(ItemTooltipEvent event, ItemStack backpack,
                                      PocketKind kind, String translationKey) {
        event.getToolTip().add(TextFormatting.GRAY + I18n.format(translationKey,
                PocketData.getPocketCount(backpack, kind), PocketData.getMaximum(kind)));
    }
}
