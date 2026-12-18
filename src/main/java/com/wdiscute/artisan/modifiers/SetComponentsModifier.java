package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.registry.ArtisanModifiers;
import com.wdiscute.utils.EntryOrTag;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SetComponentsModifier extends AbstractModifier
{
    DataComponentPatch components;
    float chance;
    Optional<List<EntryOrTag<Item>>> outputs;

    public static final MapCodec<SetComponentsModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    DataComponentPatch.CODEC.fieldOf("components").forGetter(o -> o.components),
                    Codec.FLOAT.optionalFieldOf("chance", 1f).forGetter(o -> o.chance),
                    EntryOrTag.listCodec(Registries.ITEM).optionalFieldOf("outputs").forGetter(o -> o.outputs)
            ).apply(instance, SetComponentsModifier::new));

    public SetComponentsModifier()
    {
        this(DataComponentPatch.EMPTY, 1, Optional.empty());
    }

    public SetComponentsModifier(DataComponentPatch components, float chance, Optional<List<EntryOrTag<Item>>> outputs)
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
                if (!EntryOrTag.matchesAny(outputs.get(), result.getItemHolder(), BuiltInRegistries.ITEM)) continue;

            result.applyComponents(components);
        }

        return results;
    }

    @Override
    public List<Component> getDetails()
    {
        List<Component> names = new ArrayList<>();
        components.entrySet().forEach(o -> names.add(Component.literal(String.valueOf(BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(o.getKey())))));

        List<Component> list = new ArrayList<>();
        list.add(detail("sets", join(names)));
        if (outputs.isPresent())
            list.add(detail("onto", items(outputs.get())));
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
        return ArtisanModifiers.SET_COMPONENTS;
    }
}
