package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.registry.ArtisanModifiers;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;
import java.util.Optional;

public class SetComponentsModifier extends AbstractModifier
{
    DataComponentPatch components;
    float chance;
    Optional<HolderSet<Item>> outputs;

    public static final MapCodec<SetComponentsModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    DataComponentPatch.CODEC.fieldOf("components").forGetter(o -> o.components),
                    Codec.FLOAT.optionalFieldOf("chance", 1f).forGetter(o -> o.chance),
                    RegistryCodecs.homogeneousList(Registries.ITEM).optionalFieldOf("outputs").forGetter(o -> o.outputs)
            ).apply(instance, SetComponentsModifier::new));

    public SetComponentsModifier()
    {
        this(DataComponentPatch.EMPTY, 1, Optional.empty());
    }

    public SetComponentsModifier(DataComponentPatch components, float chance, Optional<HolderSet<Item>> outputs)
    {
        this.components = components;
        this.chance = chance;
        this.outputs = outputs;
    }

    @Override
    public List<ItemStack> modifyHarvestResult(AbstractMachineBlockEntity machine, List<ItemStack> results)
    {
        if (machine.getLevel().getRandom().nextFloat() >= chance) return results;

        for (ItemStack result : results)
        {
            if (outputs.isPresent())
                if (!outputs.get().contains(result.getItemHolder())) continue;

            result.applyComponents(components);
        }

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
        return ArtisanModifiers.SET_COMPONENTS;
    }
}
