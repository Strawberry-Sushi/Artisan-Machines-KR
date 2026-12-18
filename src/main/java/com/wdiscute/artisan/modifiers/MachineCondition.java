package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.Optional;

public record MachineCondition
        (
                Optional<List<ResourceKey<Level>>> dimensions,
                Optional<HolderSet<Biome>> biomes,
                Optional<Weather> weather,
                Optional<Time> time,
                Optional<Integer> minY,
                Optional<Integer> maxY,
                Optional<Boolean> seesSky,
                Optional<HolderSet<Block>> nearbyBlocks,
                int nearbyRadius,
                Optional<HolderSet<Item>> inputs,
                Optional<HolderSet<Item>> outputs,
                float chance
        )
{
    public static final Codec<MachineCondition> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    ResourceKey.codec(Registries.DIMENSION).listOf().optionalFieldOf("dimensions").forGetter(MachineCondition::dimensions),
                    RegistryCodecs.homogeneousList(Registries.BIOME).optionalFieldOf("biomes").forGetter(MachineCondition::biomes),
                    StringRepresentable.fromEnum(Weather::values).optionalFieldOf("weather").forGetter(MachineCondition::weather),
                    StringRepresentable.fromEnum(Time::values).optionalFieldOf("time").forGetter(MachineCondition::time),
                    Codec.INT.optionalFieldOf("min_y").forGetter(MachineCondition::minY),
                    Codec.INT.optionalFieldOf("max_y").forGetter(MachineCondition::maxY),
                    Codec.BOOL.optionalFieldOf("sees_sky").forGetter(MachineCondition::seesSky),
                    RegistryCodecs.homogeneousList(Registries.BLOCK).optionalFieldOf("nearby_blocks").forGetter(MachineCondition::nearbyBlocks),
                    Codec.INT.optionalFieldOf("nearby_radius", 2).forGetter(MachineCondition::nearbyRadius),
                    RegistryCodecs.homogeneousList(Registries.ITEM).optionalFieldOf("inputs").forGetter(MachineCondition::inputs),
                    RegistryCodecs.homogeneousList(Registries.ITEM).optionalFieldOf("outputs").forGetter(MachineCondition::outputs),
                    Codec.FLOAT.optionalFieldOf("chance", 1f).forGetter(MachineCondition::chance)
            ).apply(instance, MachineCondition::new));

    public boolean test(AbstractMachineBlockEntity machine)
    {
        Level level = machine.getLevel();
        BlockPos pos = machine.getBlockPos();

        //dimension
        if (dimensions.isPresent())
            if (!dimensions.get().contains(level.dimension())) return false;

        //biome
        if (biomes.isPresent())
            if (!biomes.get().contains(level.getBiome(pos))) return false;

        //weather
        if (weather.isPresent())
        {
            boolean matches = !level.isRaining();
            if (weather.get().equals(Weather.RAIN))
                matches = level.isRaining();
            else if (weather.get().equals(Weather.THUNDER))
                matches = level.isThundering();

            if (!matches) return false;
        }

        //time of day
        if (time.isPresent())
        {
            boolean matches = level.isDay();
            if (time.get().equals(Time.NIGHT))
                matches = level.isNight();

            if (!matches) return false;
        }

        //height
        if (minY.isPresent())
            if (pos.getY() < minY.get()) return false;
        if (maxY.isPresent())
            if (pos.getY() > maxY.get()) return false;

        //sky
        if (seesSky.isPresent())
            if (level.canSeeSky(pos.above()) != seesSky.get()) return false;

        //nearby blocks
        if (nearbyBlocks.isPresent())
        {
            boolean found = false;
            for (BlockPos bp : BlockPos.betweenClosed(pos.offset(-nearbyRadius, -nearbyRadius, -nearbyRadius), pos.offset(nearbyRadius, nearbyRadius, nearbyRadius)))
                if (!bp.equals(pos) && level.getBlockState(bp).is(nearbyBlocks.get()))
                    found = true;

            if (!found) return false;
        }

        //items inside the machine
        if (inputs.isPresent())
            if (machine.items.stream().map(MaybeStack::toStack).noneMatch(o -> inputs.get().contains(o.getItemHolder()))) return false;

        //items the machine is making
        if (outputs.isPresent())
            if (machine.recipeResult.stream().flatMap(o -> o.toStacks().stream()).map(ItemStack::getItemHolder).noneMatch(outputs.get()::contains)) return false;

        //random chance
        return level.getRandom().nextFloat() < chance;
    }

    public enum Weather implements StringRepresentable
    {
        CLEAR("clear"),
        RAIN("rain"),
        THUNDER("thunder");

        String name;

        Weather(String name)
        {
            this.name = name;
        }

        @Override
        public String getSerializedName()
        {
            return name;
        }
    }

    public enum Time implements StringRepresentable
    {
        DAY("day"),
        NIGHT("night");

        String name;

        Time(String name)
        {
            this.name = name;
        }

        @Override
        public String getSerializedName()
        {
            return name;
        }
    }

    public static class Builder
    {
        Optional<List<ResourceKey<Level>>> dimensions = Optional.empty();
        Optional<HolderSet<Biome>> biomes = Optional.empty();
        Optional<Weather> weather = Optional.empty();
        Optional<Time> time = Optional.empty();
        Optional<Integer> minY = Optional.empty();
        Optional<Integer> maxY = Optional.empty();
        Optional<Boolean> seesSky = Optional.empty();
        Optional<HolderSet<Block>> nearbyBlocks = Optional.empty();
        int nearbyRadius = 2;
        Optional<HolderSet<Item>> inputs = Optional.empty();
        Optional<HolderSet<Item>> outputs = Optional.empty();
        float chance = 1;

        public Builder dimensions(List<ResourceKey<Level>> dimensions)
        {
            this.dimensions = Optional.of(dimensions);
            return this;
        }

        public Builder biomes(HolderSet<Biome> biomes)
        {
            this.biomes = Optional.of(biomes);
            return this;
        }

        public Builder weather(Weather weather)
        {
            this.weather = Optional.of(weather);
            return this;
        }

        public Builder time(Time time)
        {
            this.time = Optional.of(time);
            return this;
        }

        public Builder minY(int minY)
        {
            this.minY = Optional.of(minY);
            return this;
        }

        public Builder maxY(int maxY)
        {
            this.maxY = Optional.of(maxY);
            return this;
        }

        public Builder seesSky(boolean seesSky)
        {
            this.seesSky = Optional.of(seesSky);
            return this;
        }

        public Builder nearbyBlocks(HolderSet<Block> nearbyBlocks, int nearbyRadius)
        {
            this.nearbyBlocks = Optional.of(nearbyBlocks);
            this.nearbyRadius = nearbyRadius;
            return this;
        }

        public Builder inputs(HolderSet<Item> inputs)
        {
            this.inputs = Optional.of(inputs);
            return this;
        }

        public Builder outputs(HolderSet<Item> outputs)
        {
            this.outputs = Optional.of(outputs);
            return this;
        }

        public Builder chance(float chance)
        {
            this.chance = chance;
            return this;
        }

        public MachineCondition build()
        {
            return new MachineCondition(dimensions, biomes, weather, time, minY, maxY, seesSky, nearbyBlocks, nearbyRadius, inputs, outputs, chance);
        }
    }
}
