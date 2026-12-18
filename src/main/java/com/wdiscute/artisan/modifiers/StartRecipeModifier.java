package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.machines.AbstractMachineBlock;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.registry.ArtisanModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;

public class StartRecipeModifier extends AbstractModifier
{
    private final List<ChancedStack> output;
    private final int hours;
    private final float chance;
    private final boolean stormOnly;

    public static final MapCodec<StartRecipeModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    ChancedStack.LIST_CODEC.fieldOf("output").forGetter(o -> o.output),
                    Codec.INT.fieldOf("processing_hours").forGetter(o -> o.hours),
                    Codec.FLOAT.fieldOf("chance_to_start").forGetter(o -> o.chance),
                    Codec.BOOL.fieldOf("during_storm_only").forGetter(o -> o.stormOnly)
            ).apply(instance, StartRecipeModifier::new));

    public StartRecipeModifier(List<ChancedStack> output, int hours, float chance, boolean stormOnly)
    {
        this.output = output;
        this.hours = hours;
        this.chance = chance;
        this.stormOnly = stormOnly;
    }

    public StartRecipeModifier()
    {
        this.output = List.of();
        this.hours = 99999;
        this.chance = 0;
        this.stormOnly = true;
    }

    @Override
    public void onTick(AbstractMachineBlockEntity machine)
    {
        super.onTick(machine);

        if(machine.getBlockState().getValue(AbstractMachineBlock.STATE).equals(AbstractMachineBlock.State.IDLE)
                && machine.getLevel().getRandom().nextFloat() < chance)
        {
            Level level = machine.getLevel();

            if(stormOnly && level.getThunderLevel(0) < 0.5) return;

            if (!machine.startWorking(null, output, hours)) return;

            //summon lightning bolt
            LightningBolt lightningBolt = EntityType.LIGHTNING_BOLT.create(level);
            Vec3 vec3 = Vec3.atLowerCornerWithOffset(machine.getBlockPos(), 0.5, 1.01, 0.5).offsetRandom(level.random, 0.7F);
            lightningBolt.setPos(vec3);
            level.addFreshEntity(lightningBolt);
        }
    }

    @Override
    public boolean shouldTickWhenIdle(AbstractMachineBlockEntity machine)
    {
        return true;
    }

    @Override
    public List<Component> getDetails()
    {
        List<Component> names = new ArrayList<>();
        for (ChancedStack stack : output)
            names.add(stack.firstStack().getHoverName());

        List<Component> list = new ArrayList<>();
        list.add(detail("starts", join(names)));
        list.add(detail("hours", hours));
        if (chance < 1)
            list.add(detail("chance", percent(chance)));
        if (stormOnly)
            list.add(detail("storm_only"));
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
        return ArtisanModifiers.CHARGING_ROD;
    }
}
