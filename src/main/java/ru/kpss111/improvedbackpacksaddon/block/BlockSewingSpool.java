package ru.kpss111.improvedbackpacksaddon.block;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.NonNullList;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import ru.kpss111.improvedbackpacksaddon.ImprovedBackpacksAddon;
import ru.kpss111.improvedbackpacksaddon.item.AddonItems;

public class BlockSewingSpool extends Block {
    /** 0 = full spool, 1 = partly unwound, 2 = empty core. */
    public static final PropertyInteger LEVEL = PropertyInteger.create("level", 0, 2);
    public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);

    /** Four-pixel footprint around the winding core in the north-facing model. */
    private static final double BOUNDS_MIN = 10.5D / 16.0D;
    private static final double BOUNDS_MAX = 14.5D / 16.0D;
    private static final double ROTATED_MIN = 1.5D / 16.0D;
    private static final double ROTATED_MAX = 5.5D / 16.0D;
    private static final double BOUNDS_HEIGHT = 7.5D / 16.0D;

    public BlockSewingSpool() {
        super(Material.WOOD);
        setUnlocalizedName(ImprovedBackpacksAddon.MODID + ".sewing_spool");
        setHardness(0.0F);
        setResistance(0.0F);
        setSoundType(SoundType.WOOD);
        setCreativeTab(ImprovedBackpacksAddon.CREATIVE_TAB);
        setDefaultState(blockState.getBaseState()
                .withProperty(LEVEL, 0)
                .withProperty(FACING, EnumFacing.NORTH));
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.MODEL;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getBlockLayer() {
        return BlockRenderLayer.CUTOUT;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return getSpoolBounds(state);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return getSpoolBounds(state);
    }

    /**
     * Legacy block bounds retained for worlds that already contain a block spool.
     * New spool items are mounted as entities at exact ray-trace hit coordinates.
     */
    private AxisAlignedBB getSpoolBounds(IBlockState state) {
        double minX = BOUNDS_MIN;
        double maxX = BOUNDS_MAX;
        double minZ = BOUNDS_MIN;
        double maxZ = BOUNDS_MAX;

        switch (state.getValue(FACING)) {
            case EAST:
                minX = ROTATED_MIN;
                maxX = ROTATED_MAX;
                break;
            case SOUTH:
                minX = ROTATED_MIN;
                maxX = ROTATED_MAX;
                minZ = ROTATED_MIN;
                maxZ = ROTATED_MAX;
                break;
            case WEST:
                minZ = ROTATED_MIN;
                maxZ = ROTATED_MAX;
                break;
            default:
                break;
        }

        return new AxisAlignedBB(minX, 0.0D, minZ, maxX, BOUNDS_HEIGHT, maxZ);
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing side,
                                             float hitX, float hitY, float hitZ,
                                             int meta, EntityLivingBase placer, EnumHand hand) {
        EnumFacing facing = side.getAxis().isHorizontal()
                ? side
                : (placer == null ? EnumFacing.NORTH : placer.getHorizontalFacing().getOpposite());
        return getDefaultState().withProperty(LEVEL, 0).withProperty(FACING, facing);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        int level = (meta >> 2) & 3;
        return getDefaultState()
                .withProperty(LEVEL, Math.min(2, level))
                .withProperty(FACING, EnumFacing.getHorizontal(meta & 3));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return (state.getValue(LEVEL) << 2) | state.getValue(FACING).getHorizontalIndex();
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, LEVEL, FACING);
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        return state.withProperty(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(FACING)));
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state,
                                    EntityPlayer player, EnumHand hand, EnumFacing side,
                                    float hitX, float hitY, float hitZ) {
        int level = state.getValue(LEVEL);
        ItemStack held = player.getHeldItem(hand);

        if (held.isEmpty()) {
            if (level >= 2) return false;
            if (!world.isRemote) {
                ItemStack thread = new ItemStack(Items.STRING);
                // Use the same inventory insertion path as vanilla item pickup.
                if (player.inventory.addItemStackToInventory(thread)) {
                    world.setBlockState(pos, state.withProperty(LEVEL, level + 1), 3);
                    player.inventoryContainer.detectAndSendChanges();
                    player.addStat(StatList.getObjectsPickedUpStats(Items.STRING), 1);
                }
            }
            return true;
        }

        if (held.getItem() == Items.STRING) {
            if (level > 0 && !world.isRemote) {
                world.setBlockState(pos, state.withProperty(LEVEL, level - 1), 3);
                if (!player.isCreative()) {
                    held.shrink(1);
                    if (held.isEmpty()) player.setHeldItem(hand, ItemStack.EMPTY);
                }
            }
            return true;
        }

        return false;
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world,
                         BlockPos pos, IBlockState state, int fortune) {
        int level = state.getValue(LEVEL);
        if (level == 0) {
            if (AddonItems.sewingSpool != null) {
                drops.add(new ItemStack(AddonItems.sewingSpool));
            }
            return;
        }

        if (RANDOM.nextBoolean()) drops.add(new ItemStack(Items.STICK));
        if (level == 1 && RANDOM.nextBoolean()) drops.add(new ItemStack(Items.STRING));
    }

    @Override
    public boolean canSilkHarvest(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        return false;
    }

    @Override
    public ItemStack getPickBlock(IBlockState state, RayTraceResult target,
                                  World world, BlockPos pos, EntityPlayer player) {
        return AddonItems.sewingSpool == null
                ? ItemStack.EMPTY
                : new ItemStack(AddonItems.sewingSpool);
    }
}
