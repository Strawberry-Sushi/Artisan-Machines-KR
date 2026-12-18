package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.machines.hopper.HopperBlockEntity;
import com.wdiscute.artisan.recipe.AbstractArtisanRecipe;
import com.wdiscute.artisan.registry.ArtisanModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

public class ConditionalModifier extends AbstractModifier
{
    MachineCondition conditions;
    boolean invert;
    List<AbstractModifier> modifiers;

    public static final MapCodec<ConditionalModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    MachineCondition.CODEC.fieldOf("conditions").forGetter(o -> o.conditions),
                    Codec.BOOL.optionalFieldOf("invert", false).forGetter(o -> o.invert),
                    AbstractModifier.CODEC.listOf().fieldOf("modifiers").forGetter(o -> o.modifiers)
            ).apply(instance, ConditionalModifier::new));

    public ConditionalModifier()
    {
        this(new MachineCondition(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), 2, Optional.empty(), Optional.empty(), 1), false, List.of());
    }

    public ConditionalModifier(MachineCondition conditions, boolean invert, List<AbstractModifier> modifiers)
    {
        this.conditions = conditions;
        this.invert = invert;
        this.modifiers = modifiers;
    }

    public boolean passes(AbstractMachineBlockEntity machine)
    {
        return conditions.test(machine) != invert;
    }

    @Override
    public void onHarvest(AbstractMachineBlockEntity machine)
    {
        if (passes(machine))
            modifiers.forEach(o -> o.onHarvest(machine));
    }

    @Override
    public void onHourlyTick(AbstractMachineBlockEntity machine, long hour)
    {
        if (passes(machine))
            modifiers.forEach(o -> o.onHourlyTick(machine, hour));
    }

    @Override
    public void onTick(AbstractMachineBlockEntity machine)
    {
        if (passes(machine))
            modifiers.forEach(o -> o.onTick(machine));
    }

    @Override
    public void onFinishedHarvest(AbstractMachineBlockEntity machine)
    {
        if (passes(machine))
            modifiers.forEach(o -> o.onFinishedHarvest(machine));
    }

    @Override
    public List<ItemStack> modifyHarvestResult(AbstractMachineBlockEntity machine, List<ItemStack> results)
    {
        if (!passes(machine)) return results;

        for (AbstractModifier modifier : modifiers)
            results = modifier.modifyHarvestResult(machine, results);

        return results;
    }

    @Override
    public void onAdd(AbstractMachineBlockEntity machine)
    {
        if (passes(machine))
            modifiers.forEach(o -> o.onAdd(machine));
    }

    @Override
    public void onRecipeStarted(@Nullable AbstractArtisanRecipe recipe, AbstractMachineBlockEntity machine)
    {
        if (passes(machine))
            modifiers.forEach(o -> o.onRecipeStarted(recipe, machine));
    }

    @Override
    public boolean shouldConsumeHopperFuel(HopperBlockEntity hopper, AbstractMachineBlockEntity machine)
    {
        if (!passes(machine)) return true;
        return modifiers.stream().allMatch(o -> o.shouldConsumeHopperFuel(hopper, machine));
    }

    @Override
    public boolean shouldTickWhenIdle(AbstractMachineBlockEntity machine)
    {
        return modifiers.stream().anyMatch(o -> o.shouldTickWhenIdle(machine));
    }

    @Override
    public boolean canStartRecipe(@Nullable AbstractArtisanRecipe recipe, AbstractMachineBlockEntity machine)
    {
        if (!passes(machine)) return true;
        return modifiers.stream().allMatch(o -> o.canStartRecipe(recipe, machine));
    }

    @Override
    public boolean shouldProgress(AbstractMachineBlockEntity machine)
    {
        if (!passes(machine)) return true;
        return modifiers.stream().allMatch(o -> o.shouldProgress(machine));
    }

    @Override
    public List<Component> getDetails()
    {
        List<Component> list = new ArrayList<>();
        if (invert)
            list.add(detail("invert"));
        list.addAll(conditions.getDetails());
        return list;
    }

    @Override
    public List<AbstractModifier> getChildren()
    {
        return modifiers;
    }

    @Override
    public MapCodec<? extends AbstractModifier> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractModifier, ? extends AbstractModifier> getRegistryHolder()
    {
        return ArtisanModifiers.CONDITIONAL;
    }
}
