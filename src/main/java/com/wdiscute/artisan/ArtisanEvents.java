package com.wdiscute.artisan;

import com.wdiscute.artisan.machines.hopper.HopperBlockEntity;
import com.wdiscute.artisan.registry.ArtisanBlockEntities;
import com.wdiscute.artisan.registry.ArtisanDataMaps;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

@EventBusSubscriber(modid = Artisan.MOD_ID)
public class ArtisanEvents
{
    @SubscribeEvent
    public static void addRegistry(NewRegistryEvent event)
    {
        event.register(Artisan.MODIFIER_REGISTRY);
    }

    @SubscribeEvent
    public static void addDataMap(RegisterDataMapTypesEvent event)
    {
        event.register(ArtisanDataMaps.ARTISAN_UPGRADES);
        event.register(ArtisanDataMaps.MACHINE_SETTINGS);
        event.register(ArtisanDataMaps.HOPPER_FUEL);
        event.register(ArtisanDataMaps.TAPPER);
        event.register(ArtisanDataMaps.MUSHROOM_LOG);
        event.register(ArtisanDataMaps.EFFECT_MODIFIERS);
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event)
    {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ArtisanBlockEntities.HOPPER.get(), HopperBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ArtisanBlockEntities.MINI_HOPPER.get(), HopperBlockEntity::getItemHandler);
    }
}
