package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.registry.ArtisanModifiers;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;

public class InfiniteCraftModifier extends AbstractModifier
{
    private final List<ChancedStack> output;
    private final int hours;

    public static final MapCodec<InfiniteCraftModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    ChancedStack.LIST_CODEC.fieldOf("output").forGetter(o -> o.output),
                    Codec.INT.fieldOf("processing_hours").forGetter(o -> o.hours)
            ).apply(instance, InfiniteCraftModifier::new));

    public InfiniteCraftModifier(List<ChancedStack> output, int hours)
    {
        this.output = output;
        this.hours = hours;
    }

    public InfiniteCraftModifier()
    {
        this.output = List.of();
        this.hours = 99999;
    }

    @Override
    public void onAdd(AbstractMachineBlockEntity machine)
    {
        super.onAdd(machine);
        machine.startWorking(null, output, hours);
    }

    @Override
    public void onFinishedHarvest(AbstractMachineBlockEntity machine)
    {
        super.onFinishedHarvest(machine);
        machine.startWorking(null, output, hours);
    }

    @Override
    public List<Component> getDetails()
    {
        List<Component> names = new ArrayList<>();
        for (ChancedStack stack : output)
            names.add(stack.firstStack().getHoverName());

        List<Component> list = new ArrayList<>();
        list.add(detail("keeps_making", join(names)));
        list.add(detail("hours", hours));
        return list;
    }

    @Override
    public MapCodec<? extends AbstractModifier> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractModifier, ? extends AbstractModifier> getRegistryHolder()
    {
        return ArtisanModifiers.INFINITE_CRAFT;
    }
}
