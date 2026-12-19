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

public class AddAllToOutputModifier extends AbstractModifier
{
    private final List<MaybeStack> stacksToAdd;
    private final List<EntryOrTag<Item>> tagsToAdd;
    private final float chance;

    public static final MapCodec<AddAllToOutputModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    MaybeStack.CODEC.listOf().fieldOf("stacks").forGetter(o -> o.stacksToAdd),
                    EntryOrTag.codec(Registries.ITEM).listOf().fieldOf("tags").forGetter(o -> o.tagsToAdd),
                    Codec.FLOAT.fieldOf("chance").forGetter(o -> o.chance)
            ).apply(instance, AddAllToOutputModifier::new));

    public AddAllToOutputModifier(List<MaybeStack> result, List<EntryOrTag<Item>> tagsToAdd, float chance)
    {
        this.stacksToAdd = result;
        this.tagsToAdd = tagsToAdd;
        this.chance = chance;
    }

    public AddAllToOutputModifier()
    {
        this.stacksToAdd = List.of();
        this.tagsToAdd = List.of();
        this.chance = 0;
    }

    @Override
    public List<ItemStack> modifyHarvestResult(AbstractMachineBlockEntity machine, List<ItemStack> results)
    {
        RandomSource random = machine.getLevel().getRandom();

        List<ItemStack> allItems = new ArrayList<>(stacksToAdd.stream().map(MaybeStack::toStack).toList());

        EntryOrTag.getHolders(tagsToAdd, BuiltInRegistries.ITEM).forEach(o -> allItems.add(o.value().getDefaultInstance()));

        if (random.nextFloat() < chance)
            results.addAll(allItems);

        return results;
    }

    @Override
    public List<Component> getDetails()
    {
        List<Component> list = new ArrayList<>();
        for (MaybeStack stack : stacksToAdd)
            list.add(detail("adds", stack.count(), stack.toStack().getHoverName()));
        for (EntryOrTag<Item> tag : tagsToAdd)
            list.add(detail("adds_from", items(List.of(tag))));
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
        return ArtisanModifiers.ADD_ALL_TO_OUTPUT;
    }
}
