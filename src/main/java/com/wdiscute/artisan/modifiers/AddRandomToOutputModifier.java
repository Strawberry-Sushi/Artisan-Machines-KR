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

public class AddRandomToOutputModifier extends AbstractModifier
{
    private final List<MaybeStack> stacksToAdd;
    private final List<EntryOrTag<Item>> tagsToAdd;
    private final float chance;

    public static final MapCodec<AddRandomToOutputModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    MaybeStack.CODEC.listOf().fieldOf("stacks").forGetter(o -> o.stacksToAdd),
                    EntryOrTag.codec(Registries.ITEM).listOf().fieldOf("tags").forGetter(o -> o.tagsToAdd),
                    Codec.FLOAT.fieldOf("chance").forGetter(o -> o.chance)
            ).apply(instance, AddRandomToOutputModifier::new));

    public AddRandomToOutputModifier(List<MaybeStack> result, List<EntryOrTag<Item>> tagsToAdd, float chance)
    {
        this.stacksToAdd = result;
        this.tagsToAdd = tagsToAdd;
        this.chance = chance;
    }

    public AddRandomToOutputModifier()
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

        if (allItems.isEmpty()) return results;

        if (random.nextFloat() < chance)
            results.add(allItems.get(random.nextInt(allItems.size())));

        return results;
    }

    @Override
    public List<Component> getDetails()
    {
        List<Component> options = new ArrayList<>();
        for (MaybeStack stack : stacksToAdd)
            options.add(stack.toStack().getHoverName());
        for (EntryOrTag<Item> tag : tagsToAdd)
            options.add(items(List.of(tag)));

        List<Component> list = new ArrayList<>();
        list.add(detail("adds_random", join(options)));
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
        return ArtisanModifiers.ADD_RANDOM_TO_OUTPUT;
    }
}
