package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.registry.ArtisanModifiers;
import com.wdiscute.utils.EntryOrTag;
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

public class MultiplyOutputModifier extends AbstractModifier
{
    float multiplier;
    float chance;
    Optional<List<EntryOrTag<Item>>> outputs;

    public static final MapCodec<MultiplyOutputModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.optionalFieldOf("multiplier", 2f).forGetter(o -> o.multiplier),
                    Codec.FLOAT.optionalFieldOf("chance", 1f).forGetter(o -> o.chance),
                    EntryOrTag.listCodec(Registries.ITEM).optionalFieldOf("outputs").forGetter(o -> o.outputs)
            ).apply(instance, MultiplyOutputModifier::new));

    public MultiplyOutputModifier()
    {
        this(2, 1, Optional.empty());
    }

    public MultiplyOutputModifier(float multiplier, float chance, Optional<List<EntryOrTag<Item>>> outputs)
    {
        this.multiplier = multiplier;
        this.chance = chance;
        this.outputs = outputs;
    }

    @Override
    public List<ItemStack> modifyHarvestResult(AbstractMachineBlockEntity machine, List<ItemStack> results)
    {
        RandomSource random = machine.getLevel().getRandom();
        if (random.nextFloat() >= chance) return results;

        List<ItemStack> multiplied = new ArrayList<>();
        for (ItemStack result : results)
        {
            //outputs that aren't multiplied
            boolean matches = outputs.isEmpty() || EntryOrTag.matchesAny(outputs.get(), result.getItemHolder(), BuiltInRegistries.ITEM);
            if (!matches)
            {
                multiplied.add(result);
                continue;
            }

            float exact = result.getCount() * multiplier;
            int count = (int) exact;

            //leftover fraction is a chance for one more
            if (random.nextFloat() < exact - count)
                count++;

            //split into full stacks
            while (count > 0)
            {
                int size = Math.min(count, result.getMaxStackSize());
                multiplied.add(result.copyWithCount(size));
                count -= size;
            }
        }

        return multiplied;
    }

    @Override
    public List<Component> getDetails()
    {
        List<Component> list = new ArrayList<>();
        list.add(detail("multiply", number(multiplier)));
        if (outputs.isPresent())
            list.add(detail("only", items(outputs.get())));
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
        return ArtisanModifiers.MULTIPLY_OUTPUT;
    }
}
