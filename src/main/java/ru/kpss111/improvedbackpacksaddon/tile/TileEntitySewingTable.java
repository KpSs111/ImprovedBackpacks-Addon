package ru.kpss111.improvedbackpacksaddon.tile;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.state.IBlockState;
import ru.kpss111.improvedbackpacksaddon.config.AddonConfig;
import ru.kpss111.improvedbackpacksaddon.block.BlockSewingTable;
import ru.kpss111.improvedbackpacksaddon.entity.EntitySewingSpool;
import ru.kpss111.improvedbackpacksaddon.gui.ContainerSewingTable;
import ru.kpss111.improvedbackpacksaddon.item.AddonItems;
import ru.kpss111.improvedbackpacksaddon.pocket.PocketData;
import ru.kpss111.improvedbackpacksaddon.pocket.PocketKind;
import ru.kpss111.improvedbackpacksaddon.recipe.SewingRecipe;
import ru.kpss111.improvedbackpacksaddon.recipe.SewingRecipeRegistry;

import javax.annotation.Nullable;
import java.util.List;

public class TileEntitySewingTable extends TileEntity implements ISidedInventory, ITickable {
    private final NonNullList<ItemStack> contents = NonNullList.withSize(5, ItemStack.EMPTY);
    private CraftPlan activePlan;
    private boolean updating;

    @Override
    public void update() {
        if (world == null || world.isRemote) return;
        synchronizeSpoolSlotDisplay();
    }

    /**
     * A single display entity represents all spools stored through the GUI.
     * Physical spools placed on the tabletop are already included in slot 0's stack.
     */
    private void synchronizeSpoolSlotDisplay() {
        ItemStack storedSpools = contents.get(0);
        int physicalSpools = countTablePlacedSpools();
        boolean shouldDisplay = !storedSpools.isEmpty()
                && storedSpools.getItem() == AddonItems.sewingSpool
                && storedSpools.getCount() > physicalSpools;

        AxisAlignedBB search = new AxisAlignedBB(
                pos.getX() - 1.0D, pos.getY() + 0.75D, pos.getZ() - 1.0D,
                pos.getX() + 2.0D, pos.getY() + 2.0D, pos.getZ() + 2.0D);
        List<EntitySewingSpool> nearby = world.getEntitiesWithinAABB(EntitySewingSpool.class, search);
        EntitySewingSpool keptDisplay = null;

        for (EntitySewingSpool spool : nearby) {
            if (!spool.isTableSlotDisplay() || !spool.isAttachedTo(pos)) continue;
            if (shouldDisplay && keptDisplay == null) {
                keptDisplay = spool;
            } else {
                spool.setDead();
            }
        }

        if (!shouldDisplay || keptDisplay != null) return;

        IBlockState state = world.getBlockState(pos);
        EnumFacing facing = state.getBlock() instanceof BlockSewingTable
                ? state.getValue(BlockSewingTable.FACING) : EnumFacing.NORTH;

        // (4,4) in the table model's local coordinate space, rotated with table facing.
        double localX = 4.0D / 16.0D;
        double localZ = 4.0D / 16.0D;
        switch (facing) {
            case EAST:
                localX = 12.0D / 16.0D;
                break;
            case SOUTH:
                localX = 12.0D / 16.0D;
                localZ = 12.0D / 16.0D;
                break;
            case WEST:
                localZ = 12.0D / 16.0D;
                break;
            default:
                break;
        }

        EntitySewingSpool display = new EntitySewingSpool(world);
        display.setAttachment(new Vec3d(
                pos.getX() + localX, pos.getY() + 1.0D, pos.getZ() + localZ),
                EnumFacing.UP, pos, facing.getHorizontalAngle());
        display.setTableSlotDisplay(true);
        world.spawnEntity(display);
    }

    private int countTablePlacedSpools() {
        return EntitySewingSpool.countPlayerPlacedOnTop(world, pos);
    }

    /** Adds a spool placed directly on the tabletop to the stack in GUI slot 0. */
    public boolean addPlacedSpool() {
        ItemStack spools = contents.get(0);
        if (spools.isEmpty()) {
            contents.set(0, new ItemStack(AddonItems.sewingSpool, 1));
        } else {
            if (spools.getItem() != AddonItems.sewingSpool
                    || spools.getCount() >= getInventoryStackLimit()) {
                return false;
            }
            spools.grow(1);
        }
        markDirty();
        return true;
    }

    /** Removes the stock count when a physically mounted table spool is broken. */
    public void removePlacedSpool(EntitySewingSpool spool) {
        if (world == null || world.isRemote || spool == null
                || !spool.isTablePlacedSpool() || spool.getLevel() != 0
                || !spool.isAttachedTo(pos)) {
            return;
        }
        ItemStack spools = contents.get(0);
        if (!spools.isEmpty() && spools.getItem() == AddonItems.sewingSpool) {
            spools.shrink(1);
            if (spools.isEmpty()) contents.set(0, ItemStack.EMPTY);
            markDirty();
        }
    }

    /** Called by quick-move transfers, which merge stacks without calling IInventory.decrStackSize. */
    public void onSpoolItemsTaken(int amount) {
        removePlacedSpoolEntities(amount);
    }

    /** Removes tabletop models without drops when their matching slot items are consumed or taken. */
    private void removePlacedSpoolEntities(int amount) {
        if (world == null || world.isRemote || amount <= 0) return;
        AxisAlignedBB search = new AxisAlignedBB(
                pos.getX() - 0.25D, pos.getY() + 0.95D, pos.getZ() - 0.25D,
                pos.getX() + 1.25D, pos.getY() + 2.0D, pos.getZ() + 1.25D);
        List<EntitySewingSpool> spools = world.getEntitiesWithinAABB(EntitySewingSpool.class, search);
        int removed = 0;
        for (EntitySewingSpool spool : spools) {
            if (removed >= amount) break;
            if (!spool.isDead && spool.isTablePlacedSpool()
                    && spool.getLevel() == 0 && spool.isAttachedTo(pos)) {
                spool.setDead();
                removed++;
            }
        }
    }

    @Override
    public int getSizeInventory() {
        return contents.size();
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < contents.size(); i++) {
            if (!contents.get(i).isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getStackInSlot(int index) {
        return contents.get(index);
    }

    @Override
    public ItemStack decrStackSize(int index, int count) {
        if (index < 0 || index >= contents.size() || count <= 0) return ItemStack.EMPTY;
        if (index == 4) {
            ItemStack result = ItemStackHelper.getAndSplit(contents, index, count);
            if (!result.isEmpty()) markDirty();
            return result;
        }
        if (index == 0) {
            removePlacedSpoolEntities(Math.min(count, contents.get(0).getCount()));
        }
        ItemStack result = ItemStackHelper.getAndSplit(contents, index, count);
        if (!result.isEmpty()) markDirty();
        return result;
    }

    @Override
    public ItemStack removeStackFromSlot(int index) {
        if (index < 0 || index >= contents.size() || index == 4) return ItemStack.EMPTY;
        if (index == 0) removePlacedSpoolEntities(contents.get(0).getCount());
        ItemStack result = ItemStackHelper.getAndRemove(contents, index);
        if (!result.isEmpty()) markDirty();
        return result;
    }

    // Kept as a compatibility helper for callers using the pre-1.12 IInventory API.
    // In 1.12.2 this method is no longer declared by IInventory, so it is not an override.
    public ItemStack getStackInSlotOnClosing(int index) {
        if (index < 0 || index >= contents.size() || index == 4) return ItemStack.EMPTY;
        if (index == 0) removePlacedSpoolEntities(contents.get(0).getCount());
        ItemStack removed = ItemStackHelper.getAndRemove(contents, index);
        if (!removed.isEmpty()) markDirty();
        return removed;
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        if (index == 4) return;
        contents.set(index, stack);
        if (!stack.isEmpty() && stack.getCount() > getInventoryStackLimit()) {
            stack.setCount(getInventoryStackLimit());
        }
        markDirty();
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUsableByPlayer(EntityPlayer player) {
        return world != null && world.getTileEntity(pos) == this
                && player.getDistanceSq((double) pos.getX() + 0.5D,
                (double) pos.getY() + 0.5D, (double) pos.getZ() + 0.5D) <= 64.0D;
    }

    @Override public void openInventory(EntityPlayer player) { }
    @Override public void closeInventory(EntityPlayer player) { }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        if (stack.isEmpty()) return false;
        switch (index) {
            case 0:
                return stack.getItem() == AddonItems.sewingSpool;
            case 1:
                return stack.getItem() == Items.SHEARS;
            case 2:
            case 3:
                // The sewing recipes decide which materials are valid for a given operation.
                return true;
            default:
                return false;
        }
    }

    /** Automation may feed ingredients but cannot extract the preview output. */
    @Override
    public int[] getSlotsForFace(EnumFacing side) {
        return new int[]{0, 1, 2, 3};
    }

    @Override
    public boolean canInsertItem(int index, ItemStack stack, EnumFacing direction) {
        return isItemValidForSlot(index, stack);
    }

    @Override
    public boolean canExtractItem(int index, ItemStack stack, EnumFacing direction) {
        // The table output is a preview and ingredients/tools are consumed only through its container.
        return false;
    }

    @Override
    public int getField(int id) { return 0; }
    @Override
    public void setField(int id, int value) { }
    @Override
    public int getFieldCount() { return 0; }

    @Override
    public void clear() {
        removePlacedSpoolEntities(Integer.MAX_VALUE);
        for (int slot = 0; slot < contents.size(); slot++) {
            contents.set(slot, ItemStack.EMPTY);
        }
        activePlan = null;
        markDirty();
    }

    @Override
    public String getName() {
        return "container.improvedbackpacks_addon.sewing_table";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Nullable
    @Override
    public ITextComponent getDisplayName() {
        return new TextComponentTranslation(getName());
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        NonNullList<ItemStack> savedInputs = NonNullList.withSize(4, ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(compound, savedInputs);
        for (int slot = 0; slot < savedInputs.size(); slot++) {
            contents.set(slot, savedInputs.get(slot));
        }
        markDirty();
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        NonNullList<ItemStack> savedInputs = NonNullList.withSize(4, ItemStack.EMPTY);
        for (int slot = 0; slot < savedInputs.size(); slot++) {
            savedInputs.set(slot, contents.get(slot));
        }
        ItemStackHelper.saveAllItems(compound, savedInputs);
        return compound;
    }

    @Override
    public void markDirty() {
        super.markDirty();
        if (!updating) refreshOutput();
    }

    public void takeCraftedResult(EntityPlayer player) {
        if (world != null && world.isRemote) return;
        CraftPlan plan = activePlan;
        if (plan == null) return;

        updating = true;
        // Every sewing operation, including fitting a pocket, uses one spool and one
        // durability point from the shears in the two dedicated upper slots.
        consume(0, 1);
        consume(2, plan.firstCount);
        consume(3, plan.secondCount);

        ItemStack shears = contents.get(1);
        int shearsDamage = AddonConfig.hardDurabilitySheers ? plan.hardShearsDamage : 1;
        if (!shears.isEmpty() && shears.getItem() == Items.SHEARS && shearsDamage > 0) {
            shears.damageItem(shearsDamage, player);
            if (shears.isEmpty()) contents.set(1, ItemStack.EMPTY);
        }
        updating = false;
        markDirty();

        // Force immediate slot packets after consuming stacks and damaging the shears.
        // The open container's cached slot snapshots are updated at the same time.
        if (player.openContainer instanceof ContainerSewingTable) {
            ContainerSewingTable container = (ContainerSewingTable) player.openContainer;
            if (container.isForTable(this)) {
                container.syncTableSlots();
            }
        }
    }

    private void consume(int slot, int amount) {
        ItemStack stack = contents.get(slot);
        if (stack.isEmpty() || amount <= 0) return;
        if (slot == 0) removePlacedSpoolEntities(Math.min(amount, stack.getCount()));
        if (stack.getCount() <= amount) {
            contents.set(slot, ItemStack.EMPTY);
        } else {
            stack.shrink(amount);
        }
    }

    private void refreshOutput() {
        activePlan = createPlan();
        contents.set(4, activePlan == null ? ItemStack.EMPTY : activePlan.output.copy());
    }

    @Nullable
    private CraftPlan createPlan() {
        ItemStack first = contents.get(2);
        ItemStack second = contents.get(3);
        ItemStack spool = contents.get(0);
        ItemStack shears = contents.get(1);
        if (spool.isEmpty() || spool.getItem() != AddonItems.sewingSpool
                || shears.isEmpty() || shears.getItem() != Items.SHEARS
                || shears.getItemDamage() >= shears.getMaxDamage()) {
            return null;
        }

        // Script-defined and built-in material recipes share the same registry.
        SewingRecipe recipe = SewingRecipeRegistry.findRecipe(first, second);
        if (recipe != null) {
            return CraftPlan.sewn(recipe.getOutput(), recipe.getFirstCount(),
                    recipe.getSecondCount(), recipe.getShearsDamage());
        }

        // Installing an existing pocket is a special NBT-aware sewing operation.
        PocketKind pocketType = PocketData.getPocketKind(second);
        if (pocketType != null && SewingRecipeRegistry.isPocketInstallationEnabled(pocketType)
                && PocketData.isBackpack(first) && PocketData.canInstall(first, pocketType)) {
            ItemStack result = PocketData.installPocket(first, pocketType);
            return result.isEmpty() ? null : CraftPlan.sewn(
                    result, 1, 1, PocketData.getSlotsPerPocket(pocketType));
        }
        return null;
    }

    private static class CraftPlan {
        final ItemStack output;
        final int firstCount;
        final int secondCount;
        final int hardShearsDamage;

        private CraftPlan(ItemStack output, int firstCount, int secondCount, int hardShearsDamage) {
            this.output = output;
            this.firstCount = firstCount;
            this.secondCount = secondCount;
            this.hardShearsDamage = Math.max(0, hardShearsDamage);
        }

        static CraftPlan sewn(ItemStack output, int firstCount, int secondCount) {
            return sewn(output, firstCount, secondCount, firstCount + secondCount);
        }

        static CraftPlan sewn(ItemStack output, int firstCount, int secondCount, int hardShearsDamage) {
            return new CraftPlan(output, firstCount, secondCount, hardShearsDamage);
        }
    }
}
