package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.MapCodec;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.recipe.AbstractArtisanRecipe;
import com.wdiscute.artisan.registry.ArtisanModifiers;
import net.neoforged.neoforge.registries.DeferredHolder;

import javax.annotation.Nullable;

public class PreventStartModifier extends AbstractModifier
{
    public static final MapCodec<PreventStartModifier> CODEC = MapCodec.unit(PreventStartModifier::new);

    @Override
    public boolean canStartRecipe(@Nullable AbstractArtisanRecipe recipe, AbstractMachineBlockEntity machine)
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
        return ArtisanModifiers.PREVENT_START;
    }
}
