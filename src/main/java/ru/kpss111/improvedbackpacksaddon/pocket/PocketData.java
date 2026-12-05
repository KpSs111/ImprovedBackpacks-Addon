package ru.kpss111.improvedbackpacksaddon.pocket;

import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import ru.kpss111.improvedbackpacksaddon.item.AddonItems;
import ru.kpss111.improvedbackpacksaddon.network.PocketConfigSync;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public final class PocketData {
    private static final String UPGRADES_TAG = "upgrades";
    private static final int MAX_SAVED_SLOTS = 256;

    private PocketData() {
    }

    /** Entry point used by the ItemBackpack transformer. */
    public static int calculateInventorySize(Object reference) {
        if (!(reference instanceof ItemStack)) {
            return 18;
        }

        ItemStack backpack = (ItemStack) reference;
        NBTTagCompound tag = backpack.getTagCompound();
        int size = 18 + getLegacyTierSlots(tag) + getAddedPocketSlots(tag);
        size = Math.max(size, getHighestSavedSlotCount(tag));
        return clampInventorySize(size);
    }

    /** Used by the original backpack containers and by the placed backpack tile. */
    public static int calculateInventorySizeForStorage(Object storage) {
        if (storage instanceof ItemStack) {
            return calculateInventorySize(storage);
        }
        if (storage == null) {
            return 18;
        }

        String type = storage.getClass().getName();
        try {
            if ("ru.poopycoders.improvedbackpacks.inventory.InventoryBackpack".equals(type)) {
                Field backpackField = storage.getClass().getField("backpack");
                return calculateInventorySize(backpackField.get(storage));
            }
            if ("ru.poopycoders.improvedbackpacks.tiles.TileEntityBackpack".equals(type)) {
                return calculateTileInventorySize(storage);
            }
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Cannot read the original Improved Backpacks inventory", exception);
        }
        return 18;
    }

    /** Called by the TileEntityBackpack transformer. */
    public static int calculateTileInventorySize(Object tile) {
        if (tile == null) {
            return 18;
        }
        try {
            int tier = Math.max(0, Math.min(5, getIntField(tile, "tier")));
            NBTTagCompound upgrades = getTileUpgrades(tile);
            int size = 18 + tier * 9 + getPocketSlotsFromUpgradeData(upgrades);

            size = Math.max(size, getIntField(tile, "addonRequiredSlots"));
            return clampInventorySize(size);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Cannot calculate placed backpack capacity", exception);
        }
    }

    /** Recalculates already-loaded placed backpacks after server settings arrive. */
    public static void refreshLoadedPlacedBackpacks(World world) {
        if (world == null) return;
        List<TileEntity> loaded = new ArrayList<TileEntity>(world.loadedTileEntityList);
        for (TileEntity tile : loaded) {
            if (tile == null || !"ru.poopycoders.improvedbackpacks.tiles.TileEntityBackpack"
                    .equals(tile.getClass().getName())) continue;
            try {
                resizeTileInventory(tile, calculateTileInventorySize(tile));
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("Cannot refresh placed backpack capacity after config sync", exception);
            }
        }
    }

    public static int getPocketCount(ItemStack backpack, PocketKind kind) {
        if (backpack.isEmpty() || !backpack.hasTagCompound()) {
            return 0;
        }
        NBTTagCompound upgrades = backpack.getTagCompound().getCompoundTag(UPGRADES_TAG);
        return Math.max(0, Math.min(256, upgrades.getInteger(kind.getNbtKey())));
    }

    public static int getMaximum(PocketKind kind) {
        return PocketConfigSync.getMaximum(kind);
    }

    public static int getSlotsPerPocket(PocketKind kind) {
        return PocketConfigSync.getSlotsPerPocket(kind);
    }

    public static boolean canInstall(ItemStack backpack, PocketKind kind) {
        return isBackpack(backpack) && getPocketCount(backpack, kind) < getMaximum(kind);
    }

    public static ItemStack installPocket(ItemStack backpack, PocketKind kind) {
        if (!canInstall(backpack, kind)) {
            return ItemStack.EMPTY;
        }

        ItemStack upgraded = backpack.copy();
        NBTTagCompound root = upgraded.hasTagCompound()
                ? upgraded.getTagCompound().copy() : new NBTTagCompound();
        NBTTagCompound upgrades = root.getCompoundTag(UPGRADES_TAG).copy();
        upgrades.setInteger(kind.getNbtKey(), getPocketCount(backpack, kind) + 1);
        root.setTag(UPGRADES_TAG, upgrades);
        upgraded.setTagCompound(root);
        return upgraded;
    }

    public static PocketKind getPocketKind(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem() == null) {
            return null;
        }
        if (stack.getItem() == AddonItems.tinyPocket) return PocketKind.TINY;
        if (stack.getItem() == AddonItems.mediumPocket) return PocketKind.MEDIUM;
        if (stack.getItem() == AddonItems.largePocket) return PocketKind.LARGE;
        return null;
    }

    public static boolean isBackpack(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem().getRegistryName() != null
                && "improvedbackpacks:backpack".equals(stack.getItem().getRegistryName().toString());
    }

    /** Prefix hook for readFromNBT and readFirstSyncNBT in the original tile entity. */
    public static void readTilePocketData(Object tile, NBTTagCompound source) {
        if (tile == null || source == null) return;
        try {
            NBTTagCompound saved = source.hasKey(UPGRADES_TAG, 10)
                    ? source.getCompoundTag(UPGRADES_TAG).copy() : new NBTTagCompound();
            setField(tile, "addonPocketData", saved);
            int requiredSlots = getHighestSavedSlotCount(source);
            if (source.hasKey("AddonRequiredSlots", 3)) {
                requiredSlots = Math.max(requiredSlots, source.getInteger("AddonRequiredSlots"));
            }
            setIntField(tile, "addonRequiredSlots", Math.max(0, Math.min(MAX_SAVED_SLOTS, requiredSlots)));
            if (source.hasKey("Tier", 3)) {
                setIntField(tile, "tier", Math.max(0, Math.min(5, source.getInteger("Tier"))));
            }

            // Update packets can arrive without a full chunk NBT reload. Keep the client-side
            // inventory list in step with the pocket count so IInventory never sees a short list.
            resizeTileInventory(tile, calculateTileInventorySize(tile));
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Cannot restore pocket data on placed backpack", exception);
        }
    }

    /** Suffix hook for the original tile NBT writer. */
    public static void writeTilePocketData(NBTTagCompound target, Object tile) {
        if (target == null || tile == null) return;
        try {
            NBTTagCompound upgrades = getTileUpgrades(tile);
            if (upgrades.hasNoTags()) target.removeTag(UPGRADES_TAG);
            else target.setTag(UPGRADES_TAG, upgrades.copy());
            int requiredSlots = Math.max(getIntField(tile, "addonRequiredSlots"), getHighestSavedSlotCount(target));
            requiredSlots = Math.max(requiredSlots, getHighestNonEmptyTileSlot(tile));
            requiredSlots = Math.min(MAX_SAVED_SLOTS, requiredSlots);
            setIntField(tile, "addonRequiredSlots", requiredSlots);
            target.setInteger("AddonRequiredSlots", requiredSlots);

            int tier = Math.max(0, Math.min(5, getIntField(tile, "tier")));
            if (tier > 0) target.setInteger("Tier", tier);
            else target.removeTag("Tier");
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Cannot save pocket data on placed backpack", exception);
        }
    }

    /** Replaces the original item loader after BlockBackpack sets the tile's old tier. */
    public static void loadPlacedBackpack(Object tile, Object stackReference) {
        if (tile == null || !(stackReference instanceof ItemStack)) return;
        ItemStack backpack = (ItemStack) stackReference;
        NBTTagCompound tag = backpack.getTagCompound();
        try {
            int tier = tag == null ? 0 : Math.max(0, Math.min(5, tag.getInteger("Tier")));
            setField(tile, "tier", tier);
            readTilePocketData(tile, tag == null ? new NBTTagCompound() : tag);

            int inventorySize = calculateTileInventorySize(tile);
            NonNullList<ItemStack> contents = NonNullList.withSize(inventorySize, ItemStack.EMPTY);
            setField(tile, "items", contents);
            if (tag != null) {
                ItemStackHelper.loadAllItems(tag, contents);
            }
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Cannot move backpack contents into its placed block", exception);
        }
    }

    /** Preserves tier compatibility and pocket data when a placed backpack becomes an item. */
    public static void copyTilePocketDataToStack(Object stackReference, Object tile) {
        if (!(stackReference instanceof ItemStack) || tile == null) return;
        ItemStack stack = (ItemStack) stackReference;
        try {
            NBTTagCompound root = stack.hasTagCompound()
                    ? stack.getTagCompound().copy() : new NBTTagCompound();
            int tier = Math.max(0, Math.min(5, getIntField(tile, "tier")));
            if (tier > 0) root.setInteger("Tier", tier);
            else root.removeTag("Tier");

            NBTTagCompound upgrades = getTileUpgrades(tile);
            if (upgrades.hasNoTags()) root.removeTag(UPGRADES_TAG);
            else root.setTag(UPGRADES_TAG, upgrades.copy());
            stack.setTagCompound(root);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Cannot copy pocket data back to the backpack item", exception);
        }
    }

    private static void resizeTileInventory(Object tile, int newSize) throws ReflectiveOperationException {
        Field inventoryField = getDeclaredField(tile, "items");
        Object value = inventoryField.get(tile);
        if (!(value instanceof NonNullList)) {
            inventoryField.set(tile, NonNullList.withSize(newSize, ItemStack.EMPTY));
            return;
        }

        @SuppressWarnings("unchecked")
        NonNullList<ItemStack> oldItems = (NonNullList<ItemStack>) value;
        if (oldItems.size() == newSize) return;

        NonNullList<ItemStack> resized = NonNullList.withSize(newSize, ItemStack.EMPTY);
        int slotsToCopy = Math.min(oldItems.size(), resized.size());
        for (int slot = 0; slot < slotsToCopy; slot++) {
            resized.set(slot, oldItems.get(slot));
        }
        inventoryField.set(tile, resized);
    }

    private static int getLegacyTierSlots(NBTTagCompound tag) {
        if (tag == null) return 0;
        int tier = Math.max(0, Math.min(5, tag.getInteger("Tier")));
        return tier * 9;
    }

    private static int getAddedPocketSlots(NBTTagCompound backpackTag) {
        if (backpackTag == null || !backpackTag.hasKey(UPGRADES_TAG, 10)) return 0;
        return getPocketSlotsFromUpgradeData(backpackTag.getCompoundTag(UPGRADES_TAG));
    }

    private static int getPocketSlotsFromUpgradeData(NBTTagCompound upgrades) {
        if (upgrades == null) return 0;
        int total = 0;
        for (PocketKind kind : PocketKind.values()) {
            int count = Math.max(0, Math.min(256, upgrades.getInteger(kind.getNbtKey())));
            total += count * getSlotsPerPocket(kind);
        }
        return total;
    }

    /** Retains the highest occupied tile slot even before vanilla writes its Items tag. */
    private static int getHighestNonEmptyTileSlot(Object tile) throws ReflectiveOperationException {
        Object value = getField(tile, "items");
        if (!(value instanceof NonNullList)) return 0;
        NonNullList<?> inventory = (NonNullList<?>) value;
        for (int slot = inventory.size() - 1; slot >= 0; slot--) {
            Object stack = inventory.get(slot);
            if (stack instanceof ItemStack && !((ItemStack) stack).isEmpty()) return slot + 1;
        }
        return 0;
    }

    private static int getHighestSavedSlotCount(NBTTagCompound tag) {
        if (tag == null || !tag.hasKey("Items", 9)) return 0;
        NBTTagList savedItems = tag.getTagList("Items", 10);
        int required = 0;
        for (int i = 0; i < savedItems.tagCount(); i++) {
            int slot = savedItems.getCompoundTagAt(i).getByte("Slot") & 255;
            required = Math.max(required, slot + 1);
        }
        return required;
    }

    private static int clampInventorySize(int size) {
        // ItemStackHelper stores slot indices in a byte and reads them unsigned: 0..255.
        return Math.max(18, Math.min(MAX_SAVED_SLOTS, size));
    }

    private static NBTTagCompound getTileUpgrades(Object tile) throws ReflectiveOperationException {
        Object value = getField(tile, "addonPocketData");
        return value instanceof NBTTagCompound ? (NBTTagCompound) value : new NBTTagCompound();
    }

    private static int getIntField(Object target, String name) throws ReflectiveOperationException {
        return getDeclaredField(target, name).getInt(target);
    }

    private static Object getField(Object target, String name) throws ReflectiveOperationException {
        return getDeclaredField(target, name).get(target);
    }

    private static void setField(Object target, String name, Object value) throws ReflectiveOperationException {
        getDeclaredField(target, name).set(target, value);
    }

    private static void setIntField(Object target, String name, int value) throws ReflectiveOperationException {
        getDeclaredField(target, name).setInt(target, value);
    }

    private static Field getDeclaredField(Object target, String name) throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }
}
