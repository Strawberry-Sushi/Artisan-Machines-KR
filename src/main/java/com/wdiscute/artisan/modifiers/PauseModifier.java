package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.MapCodec;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.registry.ArtisanModifiers;
import net.neoforged.neoforge.registries.DeferredHolder;

public class PauseModifier extends AbstractModifier
{
    public static final MapCodec<PauseModifier> CODEC = MapCodec.unit(PauseModifier::new);

    @Override
    public boolean shouldProgress(AbstractMachineBlockEntity machine)
    {
        return false;
    }

    @Override
    public MapCodec<? extends AbstractModifier> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractModifier, ? extends AbstractModifier> getRegistryHolder()
    {
        return ArtisanModifiers.PAUSE;
    }
}
