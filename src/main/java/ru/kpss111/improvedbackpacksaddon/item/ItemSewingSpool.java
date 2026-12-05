package ru.kpss111.improvedbackpacksaddon.item;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import ru.kpss111.improvedbackpacksaddon.ImprovedBackpacksAddon;
import ru.kpss111.improvedbackpacksaddon.entity.EntitySewingSpool;
import ru.kpss111.improvedbackpacksaddon.gui.ContainerSewingTable;
import ru.kpss111.improvedbackpacksaddon.tile.TileEntitySewingTable;

public class ItemSewingSpool extends Item {
    public ItemSewingSpool() {
        setMaxStackSize(64);
        setCreativeTab(ImprovedBackpacksAddon.CREATIVE_TAB);
    }

    /**
     * Normal right-click delegates to the block first, so blocks with interfaces
     * keep their interaction. Sneaking bypasses the block and places the spool.
     * Spools can only be attached to the upper face.
     */
    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos,
                                           EnumFacing side, float hitX, float hitY, float hitZ,
                                           EnumHand hand) {
        ItemStack held = player.getHeldItem(hand);
        if (held.isEmpty() || world.isAirBlock(pos)) {
            return EnumActionResult.PASS;
        }

        IBlockState state = world.getBlockState(pos);
        if (!player.isSneaking()
                && state.getBlock().onBlockActivated(world, pos, state, player, hand,
                side, hitX, hitY, hitZ)) {
            return EnumActionResult.SUCCESS;
        }

        // Sneaking bypasses the target block's activation. A non-top face is not a
        // valid mounting surface, so consume this use without opening the interface.
        if (side != EnumFacing.UP) {
            return player.isSneaking() ? EnumActionResult.SUCCESS : EnumActionResult.PASS;
        }

        if (!player.canPlayerEdit(pos, side, held)) {
            return EnumActionResult.FAIL;
        }

        Vec3d hitPoint = new Vec3d(
                pos.getX() + (double) hitX,
                pos.getY() + (double) hitY,
                pos.getZ() + (double) hitZ);

        if (!world.isRemote) {
            EntitySewingSpool spool = new EntitySewingSpool(world);
            spool.setAttachment(hitPoint, EnumFacing.UP, pos, player.rotationYaw);

            TileEntity tile = world.getTileEntity(pos);
            TileEntitySewingTable sewingTable = tile instanceof TileEntitySewingTable
                    ? (TileEntitySewingTable) tile : null;
            if (sewingTable != null) {
                spool.setTablePlacedSpool(true);
            }

            if (!world.spawnEntity(spool)) {
                return EnumActionResult.FAIL;
            }

            if (sewingTable != null && !sewingTable.addPlacedSpool()) {
                spool.setDead();
                return EnumActionResult.FAIL;
            }

            if (!player.isCreative()) {
                held.shrink(1);
            }

            if (sewingTable != null && player.openContainer instanceof ContainerSewingTable) {
                ContainerSewingTable container = (ContainerSewingTable) player.openContainer;
                if (container.isForTable(sewingTable)) {
                    container.syncTableSlots();
                }
            }
        }

        return EnumActionResult.SUCCESS;
    }
}