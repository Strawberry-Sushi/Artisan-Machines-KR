package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.registry.ArtisanModifiers;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;

public class TransmuteOutputModifier extends AbstractModifier
{
    private final List<TransmuteOutput> transmutations;

    public static final MapCodec<TransmuteOutputModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    TransmuteOutput.CODEC.listOf().fieldOf("transmutations").forGetter(o -> o.transmutations)
            ).apply(instance, TransmuteOutputModifier::new));

    public TransmuteOutputModifier(List<TransmuteOutput> transmutations)
    {
        this.transmutations = transmutations;
    }

    public TransmuteOutputModifier(TransmuteOutput transmutations)
    {
        this.transmutations = List.of(transmutations);
    }

    public TransmuteOutputModifier()
    {
        this.transmutations = List.of();
    }

    @Override
    public List<ItemStack> modifyHarvestResult(AbstractMachineBlockEntity machine, List<ItemStack> results)
    {
        for (TransmuteOutput transmutation : transmutations)
            transmutation.transmute(results, machine.getLevel().getRandom());

        return results;
    }

    @Override
    public List<Component> getDetails()
    {
        List<Component> list = new ArrayList<>();
        for (TransmuteOutput t : transmutations)
        {
            ItemStack[] stacks = t.original().getItems();
            Component from = Component.literal("?");
            if (stacks.length > 0)
                from = stacks[0].getHoverName();

            if (t.chance() < 1)
                list.add(detail("transmute_chance", from, t.transmuted().toStack().getHoverName(), percent(t.chance())));
            else
                list.add(detail("transmute", from, t.transmuted().toStack().getHoverName()));
        }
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
        return ArtisanModifiers.TRANSMUTE_OUTPUT;
    }

    public record TransmuteOutput(Ingredient original, MaybeStack transmuted, float chance)
    {
        public static final Codec<TransmuteOutput> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        Ingredient.CODEC.fieldOf("original").forGetter(TransmuteOutput::original),
                        MaybeStack.CODEC.fieldOf("transmuted").forGetter(TransmuteOutput::transmuted),
                        Codec.FLOAT.fieldOf("chance").forGetter(TransmuteOutput::chance)
                ).apply(instance, TransmuteOutput::new));

        public void transmute(List<ItemStack> results, RandomSource randomSource)
        {
            //return if chance not good
            if(randomSource.nextFloat() > chance) return;

            List<ItemStack> stacksToRemove = new ArrayList<>();
            for (ItemStack originalStack : results)
            {
                if(original.test(originalStack))
                {
                    stacksToRemove.add(originalStack);
                    results.add(transmuted.toStack());
                }
            }

            results.removeAll(stacksToRemove);
        }
    }

}
