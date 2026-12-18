package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.utils.EntryOrTag;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record MachineCondition
        (
                Optional<List<ResourceKey<Level>>> dimensions,
                Optional<List<EntryOrTag<Biome>>> biomes,
                Optional<Weather> weather,
                Optional<Time> time,
                Optional<Integer> minY,
                Optional<Integer> maxY,
                Optional<Boolean> seesSky,
                Optional<List<EntryOrTag<Block>>> nearbyBlocks,
                int nearbyRadius,
                Optional<List<EntryOrTag<Item>>> inputs,
                Optional<List<EntryOrTag<Item>>> outputs,
                float chance
        )
{
    public static final Codec<MachineCondition> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    ResourceKey.codec(Registries.DIMENSION).listOf().optionalFieldOf("dimensions").forGetter(MachineCondition::dimensions),
                    AbstractModifier.entries(Registries.BIOME).optionalFieldOf("biomes").forGetter(MachineCondition::biomes),
                    StringRepresentable.fromEnum(Weather::values).optionalFieldOf("weather").forGetter(MachineCondition::weather),
                    StringRepresentable.fromEnum(Time::values).optionalFieldOf("time").forGetter(MachineCondition::time),
                    Codec.INT.optionalFieldOf("min_y").forGetter(MachineCondition::minY),
                    Codec.INT.optionalFieldOf("max_y").forGetter(MachineCondition::maxY),
                    Codec.BOOL.optionalFieldOf("sees_sky").forGetter(MachineCondition::seesSky),
                    AbstractModifier.entries(Registries.BLOCK).optionalFieldOf("nearby_blocks").forGetter(MachineCondition::nearbyBlocks),
                    Codec.INT.optionalFieldOf("nearby_radius", 2).forGetter(MachineCondition::nearbyRadius),
                    AbstractModifier.entries(Registries.ITEM).optionalFieldOf("inputs").forGetter(MachineCondition::inputs),
                    AbstractModifier.entries(Registries.ITEM).optionalFieldOf("outputs").forGetter(MachineCondition::outputs),
                    Codec.FLOAT.optionalFieldOf("chance", 1f).forGetter(MachineCondition::chance)
            ).apply(instance, MachineCondition::new));

    public List<Component> getDetails()
    {
        List<Component> list = new ArrayList<>();
        if (dimensions.isPresent())
            list.add(AbstractModifier.detail("dimensions", AbstractModifier.join(dimensions.get().stream().map(o -> (Component) Component.literal(o.location().toString())).toList())));
        if (biomes.isPresent())
            list.add(AbstractModifier.detail("biomes", AbstractModifier.names(biomes.get(), "biome")));
        if (weather.isPresent())
            list.add(AbstractModifier.detail("weather." + weather.get().getSerializedName()));
        if (time.isPresent())
            list.add(AbstractModifier.detail("time." + time.get().getSerializedName()));
        if (minY.isPresent())
            list.add(AbstractModifier.detail("min_y", minY.get()));
        if (maxY.isPresent())
            list.add(AbstractModifier.detail("max_y", maxY.get()));
        if (seesSky.isPresent())
            list.add(AbstractModifier.detail("sees_sky." + seesSky.get()));
        if (nearbyBlocks.isPresent())
            list.add(AbstractModifier.detail("nearby_blocks", nearbyRadius, AbstractModifier.names(nearbyBlocks.get(), "block")));
        if (inputs.isPresent())
            list.add(AbstractModifier.detail("inputs", AbstractModifier.items(inputs.get())));
        if (outputs.isPresent())
            list.add(AbstractModifier.detail("outputs", AbstractModifier.items(outputs.get())));
        if (chance < 1)
            list.add(AbstractModifier.detail("chance", AbstractModifier.percent(chance)));
        return list;
    }

    public boolean test(AbstractMachineBlockEntity machine)
    {
        Level level = machine.getLevel();
        BlockPos pos = machine.getBlockPos();

        //dimension
        if (dimensions.isPresent())
            if (!dimensions.get().contains(level.dimension())) return false;

        //biome
        if (biomes.isPresent())
            if (!AbstractModifier.matches(biomes.get(), level.getBiome(pos), level.registryAccess().registryOrThrow(Registries.BIOME))) return false;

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
                if (!bp.equals(pos) && AbstractModifier.matches(nearbyBlocks.get(), level.getBlockState(bp).getBlockHolder(), BuiltInRegistries.BLOCK))
                    found = true;

            if (!found) return false;
        }

        //items inside the machine
        if (inputs.isPresent())
            if (machine.items.stream().map(MaybeStack::toStack).noneMatch(o -> AbstractModifier.matches(inputs.get(), o.getItemHolder(), BuiltInRegistries.ITEM))) return false;

        //items the machine is making
        if (outputs.isPresent())
            if (machine.recipeResult.stream().flatMap(o -> o.toStacks().stream()).map(ItemStack::getItemHolder).noneMatch(o -> AbstractModifier.matches(outputs.get(), o, BuiltInRegistries.ITEM))) return false;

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
        Optional<List<EntryOrTag<Biome>>> biomes = Optional.empty();
        Optional<Weather> weather = Optional.empty();
        Optional<Time> time = Optional.empty();
        Optional<Integer> minY = Optional.empty();
        Optional<Integer> maxY = Optional.empty();
        Optional<Boolean> seesSky = Optional.empty();
        Optional<List<EntryOrTag<Block>>> nearbyBlocks = Optional.empty();
        int nearbyRadius = 2;
        Optional<List<EntryOrTag<Item>>> inputs = Optional.empty();
        Optional<List<EntryOrTag<Item>>> outputs = Optional.empty();
        float chance = 1;

        public Builder dimensions(List<ResourceKey<Level>> dimensions)
        {
            this.dimensions = Optional.of(dimensions);
            return this;
        }

        public Builder biomes(List<EntryOrTag<Biome>> biomes)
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

        public Builder nearbyBlocks(List<EntryOrTag<Block>> nearbyBlocks, int nearbyRadius)
        {
            this.nearbyBlocks = Optional.of(nearbyBlocks);
            this.nearbyRadius = nearbyRadius;
            return this;
        }

        public Builder inputs(List<EntryOrTag<Item>> inputs)
        {
            this.inputs = Optional.of(inputs);
            return this;
        }

        public Builder outputs(List<EntryOrTag<Item>> outputs)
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
