package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.artisan.compat.QualityFoodCompat;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.registry.ArtisanModifiers;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class QualityModifier extends AbstractModifier
{
    Source source;
    int level;
    Optional<HolderSet<Item>> inputs;
    Optional<HolderSet<Item>> outputs;
    HolderSet<Item> excludedInputs;
    HolderSet<Item> excludedOutputs;
    int modifier;
    float modifierChance;
    int min;
    int max;
    Mode mode;

    public static final MapCodec<QualityModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    StringRepresentable.fromEnum(Source::values).optionalFieldOf("source", Source.LOWEST).forGetter(o -> o.source),
                    Codec.INT.optionalFieldOf("level", 0).forGetter(o -> o.level),
                    RegistryCodecs.homogeneousList(Registries.ITEM).optionalFieldOf("inputs").forGetter(o -> o.inputs),
                    RegistryCodecs.homogeneousList(Registries.ITEM).optionalFieldOf("outputs").forGetter(o -> o.outputs),
                    RegistryCodecs.homogeneousList(Registries.ITEM).optionalFieldOf("excluded_inputs", HolderSet.empty()).forGetter(o -> o.excludedInputs),
                    RegistryCodecs.homogeneousList(Registries.ITEM).optionalFieldOf("excluded_outputs", HolderSet.empty()).forGetter(o -> o.excludedOutputs),
                    Codec.INT.optionalFieldOf("modifier", 0).forGetter(o -> o.modifier),
                    Codec.FLOAT.optionalFieldOf("modifier_chance", 1f).forGetter(o -> o.modifierChance),
                    Codec.INT.optionalFieldOf("min", 0).forGetter(o -> o.min),
                    Codec.INT.optionalFieldOf("max", Integer.MAX_VALUE).forGetter(o -> o.max),
                    StringRepresentable.fromEnum(Mode::values).optionalFieldOf("mode", Mode.RAISE).forGetter(o -> o.mode)
            ).apply(instance, QualityModifier::new));

    public QualityModifier()
    {
        this(Source.LOWEST, 0, Optional.empty(), Optional.empty(), HolderSet.empty(), HolderSet.empty(), 0, 1, 0, Integer.MAX_VALUE, Mode.RAISE);
    }

    public QualityModifier(Source source, int level, Optional<HolderSet<Item>> inputs, Optional<HolderSet<Item>> outputs,
                          HolderSet<Item> excludedInputs, HolderSet<Item> excludedOutputs,
                          int modifier, float modifierChance, int min, int max, Mode mode)
    {
        this.source = source;
        this.level = level;
        this.inputs = inputs;
        this.outputs = outputs;
        this.excludedInputs = excludedInputs;
        this.excludedOutputs = excludedOutputs;
        this.modifier = modifier;
        this.modifierChance = modifierChance;
        this.min = min;
        this.max = max;
        this.mode = mode;
    }

    @Override
    public List<ItemStack> modifyHarvestResult(AbstractMachineBlockEntity machine, List<ItemStack> results)
    {
        if (!ModList.get().isLoaded("quality_food")) return results;

        //inputs that count towards the quality
        List<ItemStack> validInputs = new ArrayList<>(machine.items.stream().map(MaybeStack::toStack).toList());
        validInputs.removeIf(o -> excludedInputs.contains(o.getItemHolder()));
        if (inputs.isPresent())
            validInputs.removeIf(o -> !inputs.get().contains(o.getItemHolder()));

        int sourceLevel = getSourceLevel(validInputs);
        boolean modify = machine.getLevel().getRandom().nextFloat() < modifierChance;

        for (ItemStack result : results)
        {
            if (excludedOutputs.contains(result.getItemHolder())) continue;
            if (outputs.isPresent())
                if (!outputs.get().contains(result.getItemHolder())) continue;

            int current = QualityFoodCompat.getLevel(result);
            int newLevel = sourceLevel;

            //keep the result's own quality
            if (source == Source.RESULT)
                newLevel = current;

            if (modify)
                newLevel += modifier;

            newLevel = Mth.clamp(newLevel, min, max);

            //raise only goes up, lower only goes down
            if (mode == Mode.RAISE && newLevel <= current) continue;
            if (mode == Mode.LOWER && newLevel >= current) continue;

            QualityFoodCompat.setLevel(result, newLevel, machine.getLevel().registryAccess());
        }

        return results;
    }

    private int getSourceLevel(List<ItemStack> validInputs)
    {
        //fixed level
        if (source == Source.FIXED) return level;

        //first input, with or without quality
        if (source == Source.FIRST)
        {
            if (validInputs.isEmpty()) return 0;
            return QualityFoodCompat.getLevel(validInputs.getFirst());
        }

        //lowest, highest and average only count inputs with quality
        List<Integer> levels = new ArrayList<>();
        for (ItemStack input : validInputs)
        {
            int inputLevel = QualityFoodCompat.getLevel(input);
            if (inputLevel > 0)
                levels.add(inputLevel);
        }

        if (levels.isEmpty()) return 0;

        if (source == Source.HIGHEST)
            return levels.stream().mapToInt(o -> o).max().getAsInt();

        if (source == Source.AVERAGE)
            return Math.round((float) levels.stream().mapToInt(o -> o).sum() / levels.size());

        if (source == Source.LOWEST)
            return levels.stream().mapToInt(o -> o).min().getAsInt();

        return 0;
    }

    @Override
    public MapCodec<? extends AbstractModifier> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractModifier, ? extends AbstractModifier> getRegistryHolder()
    {
        return ArtisanModifiers.QUALITY;
    }

    public enum Source implements StringRepresentable
    {
        LOWEST("lowest"),
        HIGHEST("highest"),
        AVERAGE("average"),
        FIRST("first"),
        FIXED("fixed"),
        RESULT("result");

        String name;

        Source(String name)
        {
            this.name = name;
        }

        @Override
        public String getSerializedName()
        {
            return name;
        }
    }

    public enum Mode implements StringRepresentable
    {
        RAISE("raise"),
        SET("set"),
        LOWER("lower");

        String name;

        Mode(String name)
        {
            this.name = name;
        }

        @Override
        public String getSerializedName()
        {
            return name;
        }
    }
}
