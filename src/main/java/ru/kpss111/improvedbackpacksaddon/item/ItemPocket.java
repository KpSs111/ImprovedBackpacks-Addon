package ru.kpss111.improvedbackpacksaddon.item;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import ru.kpss111.improvedbackpacksaddon.ImprovedBackpacksAddon;
import ru.kpss111.improvedbackpacksaddon.pocket.PocketData;
import ru.kpss111.improvedbackpacksaddon.pocket.PocketKind;

import javax.annotation.Nullable;
import java.util.List;

public class ItemPocket extends Item {
    private final PocketKind kind;

    public ItemPocket(PocketKind kind) {
        this.kind = kind;
        setUnlocalizedName(kind.name().toLowerCase() + "_pocket");
        setMaxStackSize(16);
        setCreativeTab(ImprovedBackpacksAddon.CREATIVE_TAB);
    }

    public PocketKind getKind() {
        return kind;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(TextFormatting.GRAY + net.minecraft.client.resources.I18n.format(
                "tooltip.improvedbackpacks_addon.pocket_slots", PocketData.getSlotsPerPocket(kind)));
        tooltip.add(TextFormatting.GRAY + net.minecraft.client.resources.I18n.format(
                "tooltip.improvedbackpacks_addon.pocket_limit", PocketData.getMaximum(kind)));
        tooltip.add(TextFormatting.GRAY + net.minecraft.client.resources.I18n.format(
                "tooltip.improvedbackpacks_addon.pocket_sewing"));
    }
}
