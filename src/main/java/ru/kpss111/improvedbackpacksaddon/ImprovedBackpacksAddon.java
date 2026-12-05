package ru.kpss111.improvedbackpacksaddon;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import ru.kpss111.improvedbackpacksaddon.recipe.BackpackDyeRecipeRemover;
import ru.kpss111.improvedbackpacksaddon.item.LeatherProcessingHandler;
import ru.kpss111.improvedbackpacksaddon.block.AddonBlocks;
import ru.kpss111.improvedbackpacksaddon.config.AddonConfig;
import ru.kpss111.improvedbackpacksaddon.config.OriginalConfigGuiFactoryInstaller;
import ru.kpss111.improvedbackpacksaddon.compat.HitWithAxeScriptInstaller;
import ru.kpss111.improvedbackpacksaddon.gui.AddonGuiHandler;
import ru.kpss111.improvedbackpacksaddon.item.AddonItems;
import ru.kpss111.improvedbackpacksaddon.network.PocketConfigMessage;
import ru.kpss111.improvedbackpacksaddon.network.PocketConfigMessageHandler;
import ru.kpss111.improvedbackpacksaddon.network.PocketConfigSyncHandler;
import ru.kpss111.improvedbackpacksaddon.pocket.LegacyUpgradeRemover;
import ru.kpss111.improvedbackpacksaddon.proxy.CommonProxy;
import ru.kpss111.improvedbackpacksaddon.recipe.AddonRecipes;
import ru.kpss111.improvedbackpacksaddon.recipe.SewingRecipeRegistry;
import ru.kpss111.improvedbackpacksaddon.tile.AddonTileEntities;

@Mod(modid = ImprovedBackpacksAddon.MODID,
        name = ImprovedBackpacksAddon.NAME,
        version = ImprovedBackpacksAddon.VERSION,
        acceptedMinecraftVersions = "[1.12.2]",
        dependencies = "required-after:improvedbackpacks;after:crafttweaker;after:hitwithaxe",
        guiFactory = "ru.kpss111.improvedbackpacksaddon.gui.AddonGuiFactory")
public class ImprovedBackpacksAddon {
    public static final String MODID = "improvedbackpacks_addon";
    public static final String NAME = "Improved Backpacks Addon";
    public static final String VERSION = "1.1.2";
    public static final SimpleNetworkWrapper NETWORK =
            NetworkRegistry.INSTANCE.newSimpleChannel("ibaddon");

    @Mod.Instance(MODID)
    public static ImprovedBackpacksAddon INSTANCE;

    @SidedProxy(clientSide = "ru.kpss111.improvedbackpacksaddon.proxy.ClientProxy",
            serverSide = "ru.kpss111.improvedbackpacksaddon.proxy.CommonProxy")
    public static CommonProxy PROXY;

    public static final CreativeTabs CREATIVE_TAB = new CreativeTabs(MODID) {
        @Override
        public ItemStack getTabIconItem() {
            return AddonItems.sewingSpool == null ? ItemStack.EMPTY : new ItemStack(AddonItems.sewingSpool);
        }
    };

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        HitWithAxeScriptInstaller.install();
        AddonConfig.load(event.getSuggestedConfigurationFile());

        NETWORK.registerMessage(PocketConfigMessageHandler.class,
                PocketConfigMessage.class, 0, Side.CLIENT);
        FMLCommonHandler.instance().bus().register(new PocketConfigSyncHandler());

        // Add the original mod's own config screen to its Mods -> Config button.
        // Its Configuration object remains owned and saved by the original mod.
        OriginalConfigGuiFactoryInstaller.install();

        // The original mod completes its pre-initialization first because of required-after.
        LegacyUpgradeRemover.removeOldTierSystem();
        AddonBlocks.register();
        AddonItems.register();
        SewingRecipeRegistry.registerDefaults();
        MinecraftForge.EVENT_BUS.register(new LeatherProcessingHandler());
        AddonTileEntities.register();
        AddonRecipes.registerCraftingRecipes();
        PROXY.registerModels();
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new AddonGuiHandler());
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        BackpackDyeRecipeRemover.removeOriginalWorkbenchDyeRecipes();
    }
}
