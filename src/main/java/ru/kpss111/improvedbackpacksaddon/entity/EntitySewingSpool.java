package ru.kpss111.improvedbackpacksaddon.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.stats.StatList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import java.util.List;
import net.minecraft.world.World;
import ru.kpss111.improvedbackpacksaddon.item.AddonItems;
import ru.kpss111.improvedbackpacksaddon.tile.TileEntitySewingTable;

public class EntitySewingSpool extends Entity {
    public static final double SURFACE_OFFSET = 0.001D;
    private static final double HALF_WIDTH = 2.0D / 16.0D;
    private static final double OUTWARD_LENGTH = 7.5D / 16.0D;

    private static final DataParameter<Integer> LEVEL =
            EntityDataManager.createKey(EntitySewingSpool.class, DataSerializers.VARINT);
    private static final DataParameter<Byte> ATTACHED_FACE =
            EntityDataManager.createKey(EntitySewingSpool.class, DataSerializers.BYTE);
    private static final DataParameter<Boolean> TABLE_SLOT_DISPLAY =
            EntityDataManager.createKey(EntitySewingSpool.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> TABLE_PLACED_SPOOL =
            EntityDataManager.createKey(EntitySewingSpool.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> SUPPORT_X =
            EntityDataManager.createKey(EntitySewingSpool.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> SUPPORT_Y =
            EntityDataManager.createKey(EntitySewingSpool.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> SUPPORT_Z =
            EntityDataManager.createKey(EntitySewingSpool.class, DataSerializers.VARINT);

    private BlockPos supportPos = BlockPos.ORIGIN;
    private boolean hasSupportBlock;

    public EntitySewingSpool(World worldIn) {
        super(worldIn);
        setSize(0.25F, 0.46875F);
        setNoGravity(true);
        noClip = true;
        isImmuneToFire = true;
    }

    @Override
    protected void entityInit() {
        dataManager.register(LEVEL, 0);
        dataManager.register(ATTACHED_FACE, (byte) EnumFacing.UP.getIndex());
        dataManager.register(TABLE_SLOT_DISPLAY, false);
        dataManager.register(TABLE_PLACED_SPOOL, false);
        dataManager.register(SUPPORT_X, 0);
        dataManager.register(SUPPORT_Y, 0);
        dataManager.register(SUPPORT_Z, 0);
    }

    public void setAttachment(Vec3d hitPoint, EnumFacing face, BlockPos blockPos, float yaw) {
        dataManager.set(ATTACHED_FACE, (byte) face.getIndex());
        supportPos = blockPos.toImmutable();
        hasSupportBlock = true;
        dataManager.set(SUPPORT_X, blockPos.getX());
        dataManager.set(SUPPORT_Y, blockPos.getY());
        dataManager.set(SUPPORT_Z, blockPos.getZ());
        setLocationAndAngles(hitPoint.x, hitPoint.y, hitPoint.z, yaw, 0.0F);
        setNoGravity(true);
        noClip = true;
        setEntityBoundingBox(createSpoolBounds(posX, posY, posZ));
        motionX = motionY = motionZ = 0.0D;
    }

    public int getLevel() {
        return dataManager.get(LEVEL);
    }

    private void setLevel(int level) {
        int nextLevel = Math.max(0, Math.min(2, level));
        int currentLevel = dataManager.get(LEVEL);
        if (!world.isRemote && isTablePlacedSpool() && currentLevel == 0 && nextLevel > 0) {
            BlockPos support = new BlockPos(
                    dataManager.get(SUPPORT_X),
                    dataManager.get(SUPPORT_Y),
                    dataManager.get(SUPPORT_Z));
            net.minecraft.tileentity.TileEntity tile = world.getTileEntity(support);
            if (tile instanceof TileEntitySewingTable) {
                ((TileEntitySewingTable) tile).removePlacedSpool(this);
            }
        }
        dataManager.set(LEVEL, nextLevel);
    }

    public EnumFacing getAttachedFace() {
        return EnumFacing.getFront(dataManager.get(ATTACHED_FACE) & 255);
    }

    public void setTableSlotDisplay(boolean display) {
        dataManager.set(TABLE_SLOT_DISPLAY, display);
    }

    public boolean isTableSlotDisplay() {
        return dataManager.get(TABLE_SLOT_DISPLAY);
    }

    public void setTablePlacedSpool(boolean placed) {
        dataManager.set(TABLE_PLACED_SPOOL, placed);
    }

    public boolean isTablePlacedSpool() {
        return dataManager.get(TABLE_PLACED_SPOOL);
    }

    public boolean isAttachedTo(BlockPos support) {
        if (support == null || getAttachedFace() != EnumFacing.UP) return false;
        BlockPos syncedSupport = new BlockPos(
                dataManager.get(SUPPORT_X),
                dataManager.get(SUPPORT_Y),
                dataManager.get(SUPPORT_Z));
        return syncedSupport.equals(support);
    }

    /** Counts only player-placed spools, not the single visual spool representing the GUI slot. */
    public static int countPlayerPlacedOnTop(World world, BlockPos support) {
        if (world == null || support == null) return 0;
        AxisAlignedBB search = new AxisAlignedBB(
                support.getX() - 0.25D, support.getY() + 0.95D, support.getZ() - 0.25D,
                support.getX() + 1.25D, support.getY() + 2.0D, support.getZ() + 1.25D);
        List<EntitySewingSpool> spools = world.getEntitiesWithinAABB(EntitySewingSpool.class, search);
        int count = 0;
        for (EntitySewingSpool spool : spools) {
            if (!spool.isDead && spool.isTablePlacedSpool()
                    && spool.getLevel() == 0 && spool.isAttachedTo(support)) {
                count++;
            }
        }
        return count;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        // Keep the entity fixed to its selected face and restore its model-sized hitbox.
        setNoGravity(true);
        noClip = true;
        motionX = motionY = motionZ = 0.0D;
        setEntityBoundingBox(createSpoolBounds(posX, posY, posZ));

        if (!world.isRemote && hasSupportBlock && world.isBlockLoaded(supportPos)
                && world.isAirBlock(supportPos)) {
            // The sewing-table inventory contains and drops all mounted table spools.
            // These visual entities must not create duplicate drops when the table is broken.
            if (isTableSlotDisplay() || (isTablePlacedSpool() && getLevel() == 0)) setDead();
            else removeAndDrop();
        }
    }

    private AxisAlignedBB createSpoolBounds(double x, double y, double z) {
        EnumFacing face = getAttachedFace();
        double offsetX = face.getFrontOffsetX() * SURFACE_OFFSET;
        double offsetY = face.getFrontOffsetY() * SURFACE_OFFSET;
        double offsetZ = face.getFrontOffsetZ() * SURFACE_OFFSET;

        double minX = x - HALF_WIDTH + offsetX;
        double maxX = x + HALF_WIDTH + offsetX;
        double minY = y - HALF_WIDTH + offsetY;
        double maxY = y + HALF_WIDTH + offsetY;
        double minZ = z - HALF_WIDTH + offsetZ;
        double maxZ = z + HALF_WIDTH + offsetZ;

        switch (face) {
            case UP:
                minY = y + offsetY;
                maxY = minY + OUTWARD_LENGTH;
                break;
            case DOWN:
                maxY = y + offsetY;
                minY = maxY - OUTWARD_LENGTH;
                break;
            case NORTH:
                maxZ = z + offsetZ;
                minZ = maxZ - OUTWARD_LENGTH;
                break;
            case SOUTH:
                minZ = z + offsetZ;
                maxZ = minZ + OUTWARD_LENGTH;
                break;
            case WEST:
                maxX = x + offsetX;
                minX = maxX - OUTWARD_LENGTH;
                break;
            case EAST:
                minX = x + offsetX;
                maxX = minX + OUTWARD_LENGTH;
                break;
            default:
                break;
        }

        return new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    @Override
    public boolean processInitialInteract(EntityPlayer player, EnumHand hand) {
        if (isTableSlotDisplay()) return true;

        ItemStack held = player.getHeldItem(hand);
        int level = getLevel();

        if (held.isEmpty()) {
            if (level >= 2) {
                return false;
            }

            if (!world.isRemote) {
                ItemStack thread = new ItemStack(Items.STRING);
                // Same inventory insertion path as vanilla item pickup: merge first, then empty slot.
                if (player.inventory.addItemStackToInventory(thread)) {
                    setLevel(level + 1);
                    player.inventoryContainer.detectAndSendChanges();
                    player.addStat(StatList.getObjectsPickedUpStats(Items.STRING), 1);
                }
            }
            return true;
        }

        if (held.getItem() == Items.STRING) {
            // String interaction takes priority over placing the held stack nearby.
            if (level > 0 && !world.isRemote) {
                if (level == 1 && isTablePlacedSpool()) {
                    BlockPos support = new BlockPos(
                            dataManager.get(SUPPORT_X),
                            dataManager.get(SUPPORT_Y),
                            dataManager.get(SUPPORT_Z));
                    net.minecraft.tileentity.TileEntity tile = world.getTileEntity(support);
                    if (tile instanceof TileEntitySewingTable
                            && !((TileEntitySewingTable) tile).addPlacedSpool()) {
                        return true;
                    }
                }
                setLevel(level - 1);
                if (!player.isCreative()) {
                    held.shrink(1);
                    if (held.isEmpty()) {
                        player.setHeldItem(hand, ItemStack.EMPTY);
                    }
                }
            }
            return true;
        }

        return false;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (isTableSlotDisplay()) return false;
        if (isEntityInvulnerable(source)) {
            return false;
        }
        if (!world.isRemote) {
            removeAndDrop();
        }
        return true;
    }

    @Override
    public void onKillCommand() {
        if (!world.isRemote) {
            removeAndDrop();
        }
    }

    private void removeAndDrop() {
        if (isDead) {
            return;
        }

        if (isTableSlotDisplay()) {
            setDead();
            return;
        }

        if (isTablePlacedSpool()) {
            BlockPos support = new BlockPos(
                    dataManager.get(SUPPORT_X),
                    dataManager.get(SUPPORT_Y),
                    dataManager.get(SUPPORT_Z));
            if (world.isAirBlock(support)) {
                if (getLevel() == 0) {
                    setDead();
                    return;
                }
            } else {
                net.minecraft.tileentity.TileEntity tile = world.getTileEntity(support);
                if (tile instanceof TileEntitySewingTable) {
                    ((TileEntitySewingTable) tile).removePlacedSpool(this);
                }
            }
        }

        if (getLevel() == 0) {
            dropStack(new ItemStack(AddonItems.sewingSpool));
        } else {
            if (rand.nextBoolean()) {
                dropStack(new ItemStack(Items.STICK));
            }
            if (getLevel() == 1 && rand.nextBoolean()) {
                dropStack(new ItemStack(Items.STRING));
            }
        }

        setDead();
    }

    private void dropStack(ItemStack stack) {
        if (!stack.isEmpty()) {
            world.spawnEntity(new EntityItem(world, posX, posY, posZ, stack));
        }
    }

    @Override
    public ItemStack getPickedResult(RayTraceResult target) {
        return new ItemStack(AddonItems.sewingSpool);
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public boolean canBeAttackedWithItem() {
        return true;
    }

    @Override
    public AxisAlignedBB getEntityBoundingBox() {
        return createSpoolBounds(posX, posY, posZ);
    }

    /** The spool is selectable, but it does not obstruct entities walking past the support block. */
    @Override
    public AxisAlignedBB getCollisionBoundingBox() {
        return null;
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return createSpoolBounds(posX, posY, posZ).grow(0.25D);
    }

    @Override
    public boolean isEntityInsideOpaqueBlock() {
        return false;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        setLevel(compound.getInteger("SpoolLevel"));
        dataManager.set(ATTACHED_FACE,
                compound.hasKey("AttachedFace")
                        ? compound.getByte("AttachedFace")
                        : (byte) EnumFacing.UP.getIndex());

        hasSupportBlock = compound.getBoolean("HasSupportBlock");
        dataManager.set(TABLE_SLOT_DISPLAY, compound.getBoolean("TableSlotDisplay"));
        dataManager.set(TABLE_PLACED_SPOOL, compound.getBoolean("TablePlacedSpool"));
        if (hasSupportBlock) {
            supportPos = new BlockPos(
                    compound.getInteger("SupportX"),
                    compound.getInteger("SupportY"),
                    compound.getInteger("SupportZ"));
            dataManager.set(SUPPORT_X, supportPos.getX());
            dataManager.set(SUPPORT_Y, supportPos.getY());
            dataManager.set(SUPPORT_Z, supportPos.getZ());
        } else {
            dataManager.set(SUPPORT_X, 0);
            dataManager.set(SUPPORT_Y, 0);
            dataManager.set(SUPPORT_Z, 0);
        }
        setEntityBoundingBox(createSpoolBounds(posX, posY, posZ));
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        compound.setInteger("SpoolLevel", getLevel());
        compound.setByte("AttachedFace", dataManager.get(ATTACHED_FACE));
        compound.setBoolean("HasSupportBlock", hasSupportBlock);
        compound.setBoolean("TableSlotDisplay", isTableSlotDisplay());
        compound.setBoolean("TablePlacedSpool", isTablePlacedSpool());
        if (hasSupportBlock) {
            compound.setInteger("SupportX", supportPos.getX());
            compound.setInteger("SupportY", supportPos.getY());
            compound.setInteger("SupportZ", supportPos.getZ());
        }
    }
}
