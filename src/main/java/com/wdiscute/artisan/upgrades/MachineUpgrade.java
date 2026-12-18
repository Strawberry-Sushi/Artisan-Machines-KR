package com.wdiscute.artisan.upgrades;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.artisan.modifiers.AbstractModifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.List;

public record MachineUpgrade
        (
                List<BlockEntityType<?>> machines,
                List<AbstractModifier> modifiers
        )
{
    public static final MachineUpgrade EMPTY = new MachineUpgrade(List.of(), List.of());

    public static final Codec<MachineUpgrade> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BuiltInRegistries.BLOCK_ENTITY_TYPE.byNameCodec().listOf().fieldOf("machines").forGetter(MachineUpgrade::machines),
                    AbstractModifier.CODEC.listOf().optionalFieldOf("modifiers", List.of()).forGetter(MachineUpgrade::modifiers)
            ).apply(instance, MachineUpgrade::new));


    public MachineUpgrade(BlockEntityType<?> machine, AbstractModifier modifier)
    {
        this(List.of(machine), List.of(modifier));
    }

    public MachineUpgrade(BlockEntityType<?> machine)
    {
        this(List.of(machine), List.of());
    }

    public MachineUpgrade(List<BlockEntityType<?>> machines, AbstractModifier modifier)
    {
        this(machines, List.of(modifier));
    }

    public MachineUpgrade(BlockEntityType<?> machine, List<AbstractModifier> modifiers)
    {
        this(List.of(machine), modifiers);
    }
}
