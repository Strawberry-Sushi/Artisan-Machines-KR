package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.MapCodec;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.recipe.AbstractArtisanRecipe;
import com.wdiscute.artisan.registry.ArtisanModifiers;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;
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
    public List<Component> getDetails()
    {
        return List.of(detail("prevent_start"));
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
