package ru.kpss111.improvedbackpacksaddon.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import ru.kpss111.improvedbackpacksaddon.ImprovedBackpacksAddon;

public class ItemRawHide extends Item {
    public ItemRawHide() {
        setCreativeTab(ImprovedBackpacksAddon.CREATIVE_TAB);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        if (!canClean(player, hand)) {
            return new ActionResult<ItemStack>(EnumActionResult.PASS, player.getHeldItem(hand));
        }
        if (!world.isRemote) cleanOne(player, hand);
        return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
    }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world,
                                           net.minecraft.util.math.BlockPos pos,
                                           net.minecraft.util.EnumFacing side,
                                           float hitX, float hitY, float hitZ,
                                           EnumHand hand) {
        if (!canClean(player, hand)) return EnumActionResult.PASS;
        if (!world.isRemote) cleanOne(player, hand);
        return EnumActionResult.SUCCESS;
    }

    private boolean canClean(EntityPlayer player, EnumHand hand) {
        ItemStack raw = player.getHeldItem(hand);
        EnumHand toolHand = hand == EnumHand.MAIN_HAND ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND;
        ItemStack tool = player.getHeldItem(toolHand);
        return !raw.isEmpty() && raw.getItem() == this && !tool.isEmpty()
                && (tool.getItem() == net.minecraft.init.Items.SHEARS
                || tool.getItem() == net.minecraft.init.Items.FLINT);
    }

    private boolean cleanOne(EntityPlayer player, EnumHand hand) {
        if (!canClean(player, hand)) return false;
        ItemStack raw = player.getHeldItem(hand);
        EnumHand toolHand = hand == EnumHand.MAIN_HAND ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND;
        ItemStack tool = player.getHeldItem(toolHand);

        if (raw.getCount() == 1) {
            player.setHeldItem(hand, new ItemStack(AddonItems.cleanedHide));
        } else {
            if (!player.inventory.addItemStackToInventory(new ItemStack(AddonItems.cleanedHide))) return false;
            if (!player.isCreative()) raw.shrink(1);
        }

        if (!player.isCreative()) {
            if (tool.getItem() == net.minecraft.init.Items.SHEARS) {
                tool.damageItem(1, player);
                if (tool.isEmpty()) player.setHeldItem(toolHand, ItemStack.EMPTY);
            } else {
                tool.shrink(1);
                if (tool.isEmpty()) player.setHeldItem(toolHand, ItemStack.EMPTY);
            }
        }
        return true;
    }
}
