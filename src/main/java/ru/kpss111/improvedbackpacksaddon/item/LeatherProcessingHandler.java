package ru.kpss111.improvedbackpacksaddon.item;

import net.minecraft.block.BlockCauldron;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.oredict.OreDictionary;
import ru.kpss111.improvedbackpacksaddon.config.AddonConfig;

import java.util.ArrayList;
import java.util.List;

public class LeatherProcessingHandler {
    @SubscribeEvent
    public void replaceMobLeatherDrops(LivingDropsEvent event) {
        if (event.getEntityLiving().world.isRemote) return;
        for (EntityItem drop : event.getDrops()) {
            ItemStack stack = drop.getItem();
            if (!stack.isEmpty() && stack.getItem() == Items.LEATHER) {
                drop.setItem(new ItemStack(AddonItems.rawHide, stack.getCount()));
            }
        }
    }

    @SubscribeEvent
    public void onCauldronRightClick(PlayerInteractEvent.RightClickBlock event) {
        World world = event.getWorld();
        BlockPos cauldron = event.getPos();
        if (world.isRemote || !isWaterCauldron(world, cauldron)) return;

        EntityPlayer player = event.getEntityPlayer();
        EnumHand hand = event.getHand();
        ItemStack held = player.getHeldItem(hand);
        if (held.isEmpty()) return;

        if (held.getItem() == AddonItems.cleanedHide) {
            if (transformOneInHand(player, hand, new ItemStack(AddonItems.washedHide))) {
                if (AddonConfig.consumeCauldronWater) drainWater(world, cauldron);
                player.openContainer.detectAndSendChanges();
                cancelInteraction(event);
            }
            return;
        }

        if (held.getItem() == Items.LEATHER) {
            ItemStack tanned = getTannedLeather();
            TanningMaterials materials = findTanningMaterials(world, cauldron);
            if (!tanned.isEmpty() && materials != null
                    && transformOneInHand(player, hand, tanned)) {
                materials.consume();
                if (AddonConfig.consumeCauldronWater) drainWater(world, cauldron);
                player.openContainer.detectAndSendChanges();
                cancelInteraction(event);
            }
        }
    }

    private static void cancelInteraction(PlayerInteractEvent.RightClickBlock event) {
        event.setCanceled(true);
        event.setUseBlock(Event.Result.DENY);
        event.setUseItem(Event.Result.DENY);
    }

    /**
     * Ingredients remain as ordinary item entities in the cauldron. Every hide
     * consumes one complete set; no cauldron readiness state is saved.
     */
    @SubscribeEvent
    public void processDroppedItems(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote
                || event.world.getTotalWorldTime() % 5L != 0L) {
            return;
        }

        World world = event.world;
        ItemStack tannedLeather = getTannedLeather();
        if (tannedLeather.isEmpty()) return;

        List<Entity> loaded = new ArrayList<Entity>(world.loadedEntityList);
        for (Entity entity : loaded) {
            if (!(entity instanceof EntityItem) || entity.isDead) continue;

            EntityItem leatherEntity = (EntityItem) entity;
            ItemStack leather = leatherEntity.getItem();
            if (leather.isEmpty() || leather.getItem() != Items.LEATHER) continue;

            BlockPos cauldron = findCauldron(world, leatherEntity);
            if (cauldron == null) continue;

            while (!leatherEntity.isDead && !leatherEntity.getItem().isEmpty()
                    && leatherEntity.getItem().getItem() == Items.LEATHER
                    && isWaterCauldron(world, cauldron)) {
                TanningMaterials materials = findTanningMaterials(world, cauldron);
                if (materials == null) break;

                materials.consume();
                consumeOne(leatherEntity);
                spawnResult(world, cauldron, tannedLeather.copy());
                if (AddonConfig.consumeCauldronWater) drainWater(world, cauldron);
            }
        }
    }

    private static BlockPos findCauldron(World world, EntityItem item) {
        BlockPos candidate = new BlockPos(item.posX, item.posY, item.posZ);
        AxisAlignedBB bounds = item.getEntityBoundingBox();
        for (BlockPos pos : new BlockPos[]{candidate, candidate.down()}) {
            if (world.getBlockState(pos).getBlock() != Blocks.CAULDRON) continue;
            if (bounds.intersects(getCauldronBasin(pos))) return pos;
        }
        return null;
    }

    private static AxisAlignedBB getCauldronBasin(BlockPos pos) {
        return new AxisAlignedBB(
                pos.getX() + 0.16D, pos.getY() + 0.12D, pos.getZ() + 0.16D,
                pos.getX() + 0.84D, pos.getY() + 0.94D, pos.getZ() + 0.84D);
    }

    private static boolean isWaterCauldron(World world, BlockPos pos) {
        if (world.getBlockState(pos).getBlock() != Blocks.CAULDRON) return false;
        return world.getBlockState(pos).getValue(BlockCauldron.LEVEL) > 0;
    }

    private static TanningMaterials findTanningMaterials(World world, BlockPos cauldron) {
        List<EntityItem> items = world.getEntitiesWithinAABB(EntityItem.class, getCauldronBasin(cauldron));
        if (Loader.isModLoaded("hitwithaxe")) {
            for (EntityItem item : items) {
                if (!item.isDead && isBark(item.getItem())) {
                    return new TanningMaterials(item, null);
                }
            }
            return null;
        }

        EntityItem boneMeal = null;
        EntityItem charcoal = null;
        for (EntityItem item : items) {
            if (item.isDead || item.getItem().isEmpty()) continue;
            if (boneMeal == null && isBoneMeal(item.getItem())) boneMeal = item;
            else if (charcoal == null && isCharcoal(item.getItem())) charcoal = item;
            if (boneMeal != null && charcoal != null) {
                return new TanningMaterials(boneMeal, charcoal);
            }
        }
        return null;
    }

    private static boolean isBoneMeal(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() == Items.DYE && stack.getMetadata() == 15;
    }

    private static boolean isCharcoal(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() == Items.COAL && stack.getMetadata() == 1;
    }

    private static boolean isBark(ItemStack stack) {
        if (stack.isEmpty()) return false;
        for (ItemStack bark : OreDictionary.getOres("barkWood")) {
            if (OreDictionary.itemMatches(bark, stack, false)) return true;
        }
        return false;
    }

    private static void consumeOne(EntityItem entity) {
        ItemStack stack = entity.getItem().copy();
        stack.shrink(1);
        if (stack.isEmpty()) entity.setDead();
        else entity.setItem(stack);
    }

    private static ItemStack getTannedLeather() {
        net.minecraft.item.Item item = net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS
                .getValue(new net.minecraft.util.ResourceLocation("improvedbackpacks", "tanned_leather"));
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    private static void spawnResult(World world, BlockPos cauldron, ItemStack result) {
        world.spawnEntity(new EntityItem(world,
                cauldron.getX() + 0.5D, cauldron.getY() + 0.2D, cauldron.getZ() + 0.5D, result));
    }

    private static void drainWater(World world, BlockPos pos) {
        int level = world.getBlockState(pos).getValue(BlockCauldron.LEVEL);
        if (level > 0) {
            int newLevel = level - 1;
            world.setBlockState(pos, world.getBlockState(pos).withProperty(BlockCauldron.LEVEL, newLevel), 2);
        }
    }

    private static boolean transformOneInHand(EntityPlayer player, EnumHand hand, ItemStack result) {
        ItemStack held = player.getHeldItem(hand);
        if (held.isEmpty()) return false;
        if (held.getCount() == 1) {
            player.setHeldItem(hand, result.copy());
            return true;
        }
        if (!player.inventory.addItemStackToInventory(result.copy())) return false;
        held.shrink(1);
        return true;
    }

    private static final class TanningMaterials {
        private final EntityItem primary;
        private final EntityItem secondary;

        private TanningMaterials(EntityItem primary, EntityItem secondary) {
            this.primary = primary;
            this.secondary = secondary;
        }

        private void consume() {
            consumeOne(primary);
            if (secondary != null) consumeOne(secondary);
        }
    }
}
