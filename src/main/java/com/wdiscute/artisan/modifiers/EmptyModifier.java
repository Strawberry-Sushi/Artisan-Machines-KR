package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.MapCodec;
import com.wdiscute.artisan.registry.ArtisanModifiers;
import net.neoforged.neoforge.registries.DeferredHolder;

public class EmptyModifier extends AbstractModifier
{
    public static final MapCodec<AbstractModifier> CODEC = MapCodec.unit(EmptyModifier::new);

    @Override
    public MapCodec<? extends AbstractModifier> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractModifier, ? extends AbstractModifier> getRegistryHolder()
    {
        return ArtisanModifiers.EMPTY;
    }
}
