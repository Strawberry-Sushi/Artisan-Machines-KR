package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.recipe.AbstractArtisanRecipe;
import com.wdiscute.artisan.registry.ArtisanModifiers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ProcessingTimeMultiplierModifier extends AbstractModifier
{
    private final float multiplier;

    public static final MapCodec<ProcessingTimeMultiplierModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("multiplier").forGetter(o -> o.multiplier)
            ).apply(instance, ProcessingTimeMultiplierModifier::new));

    public ProcessingTimeMultiplierModifier(float multiplier)
    {
        this.multiplier = multiplier;
    }

    public ProcessingTimeMultiplierModifier()
    {
        this.multiplier = 1;
    }

    @Override
    public void onRecipeStarted(@Nullable AbstractArtisanRecipe recipe, AbstractMachineBlockEntity machine)
    {
        super.onRecipeStarted(recipe, machine);
        machine.hoursRemaining = (int) (machine.hoursRemaining * multiplier);
    }

    @Override
    public List<Component> getDetails()
    {
        return List.of(detail("processing_time", number(multiplier)));
    }

    @Override
    public MapCodec<? extends AbstractModifier> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractModifier, ? extends AbstractModifier> getRegistryHolder()
    {
        return ArtisanModifiers.PROCESSING_TIME_MULTIPLIER;
    }
}
