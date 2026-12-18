package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.registry.ArtisanModifiers;
import com.wdiscute.utils.EntryOrTag;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RefundInputsModifier extends AbstractModifier
{
    float chance;
    Optional<List<EntryOrTag<Item>>> inputs;

    public static final MapCodec<RefundInputsModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.optionalFieldOf("chance", 1f).forGetter(o -> o.chance),
                    EntryOrTag.listCodec(Registries.ITEM).optionalFieldOf("inputs").forGetter(o -> o.inputs)
            ).apply(instance, RefundInputsModifier::new));

    public RefundInputsModifier()
    {
        this(1, Optional.empty());
    }

    public RefundInputsModifier(float chance, Optional<List<EntryOrTag<Item>>> inputs)
    {
        this.chance = chance;
        this.inputs = inputs;
    }

    @Override
    public List<ItemStack> modifyHarvestResult(AbstractMachineBlockEntity machine, List<ItemStack> results)
    {
        RandomSource random = machine.getLevel().getRandom();

        //each input rolls on its own
        for (MaybeStack stack : machine.items)
        {
            ItemStack input = stack.toStack();
            if (inputs.isPresent())
                if (!EntryOrTag.matchesAny(inputs.get(), input.getItemHolder(), BuiltInRegistries.ITEM)) continue;

            if (random.nextFloat() < chance)
                results.add(input.copy());
        }

        return results;
    }

    @Override
    public List<Component> getDetails()
    {
        List<Component> list = new ArrayList<>();
        if (inputs.isPresent())
            list.add(detail("refunds", items(inputs.get())));
        else
            list.add(detail("refunds_all"));
        if (chance < 1)
            list.add(detail("chance", percent(chance)));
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
        return ArtisanModifiers.REFUND_INPUTS;
    }
}
