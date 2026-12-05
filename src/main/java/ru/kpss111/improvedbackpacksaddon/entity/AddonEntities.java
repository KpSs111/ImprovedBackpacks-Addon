package ru.kpss111.improvedbackpacksaddon.entity;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;
import ru.kpss111.improvedbackpacksaddon.ImprovedBackpacksAddon;

@Mod.EventBusSubscriber(modid = ImprovedBackpacksAddon.MODID)
public final class AddonEntities {
    private AddonEntities() {
    }

    @SubscribeEvent
    public static void registerEntities(RegistryEvent.Register<EntityEntry> event) {
        event.getRegistry().register(EntityEntryBuilder.create()
                .entity(EntitySewingSpool.class)
                .id(new ResourceLocation(ImprovedBackpacksAddon.MODID, "sewing_spool_entity"), 0)
                .name("sewing_spool")
                .tracker(64, 1, false)
                .build());
    }
}
