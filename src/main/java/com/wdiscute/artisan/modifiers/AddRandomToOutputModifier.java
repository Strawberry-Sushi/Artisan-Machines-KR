package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.registry.ArtisanModifiers;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;

public class AddRandomToOutputModifier extends AbstractModifier
{
    private final List<ItemStack> stacksToAdd;
    private final List<HolderSet<Item>> tagsToAdd;
    private final float chance;

    public static final MapCodec<AddRandomToOutputModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    ItemStack.CODEC.listOf().fieldOf("stacks").forGetter(o -> o.stacksToAdd),
                    RegistryCodecs.homogeneousList(Registries.ITEM).listOf().fieldOf("tags").forGetter(o -> o.tagsToAdd),
                    Codec.FLOAT.fieldOf("chance").forGetter(o -> o.chance)
            ).apply(instance, AddRandomToOutputModifier::new));

    public AddRandomToOutputModifier(List<ItemStack> result, List<HolderSet<Item>> tagsToAdd, float chance)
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

        List<ItemStack> allItems = new ArrayList<>(stacksToAdd.stream().map(ItemStack::copy).toList());

        tagsToAdd.forEach(tag -> allItems.addAll(tag.stream().map(o -> o.value().getDefaultInstance()).toList()));

        if (allItems.isEmpty()) return results;

        if (random.nextFloat() < chance)
            results.add(allItems.get(random.nextInt(allItems.size())));

        return results;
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
