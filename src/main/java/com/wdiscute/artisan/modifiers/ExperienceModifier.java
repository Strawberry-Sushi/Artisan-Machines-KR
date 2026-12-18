package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.registry.ArtisanModifiers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ExperienceModifier extends AbstractModifier
{
    int experience;
    float chance;

    public static final MapCodec<ExperienceModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.fieldOf("experience").forGetter(o -> o.experience),
                    Codec.FLOAT.optionalFieldOf("chance", 1f).forGetter(o -> o.chance)
            ).apply(instance, ExperienceModifier::new));

    public ExperienceModifier()
    {
        this(0, 1);
    }

    public ExperienceModifier(int experience, float chance)
    {
        this.experience = experience;
        this.chance = chance;
    }

    @Override
    public void onHarvest(AbstractMachineBlockEntity machine)
    {
        if (!(machine.getLevel() instanceof ServerLevel sl)) return;
        if (sl.getRandom().nextFloat() >= chance) return;

        ExperienceOrb.award(sl, Vec3.atCenterOf(machine.getBlockPos()), experience);
    }

    @Override
    public MapCodec<? extends AbstractModifier> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractModifier, ? extends AbstractModifier> getRegistryHolder()
    {
        return ArtisanModifiers.EXPERIENCE;
    }
}
