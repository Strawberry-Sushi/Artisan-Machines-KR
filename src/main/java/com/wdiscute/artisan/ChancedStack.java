package com.wdiscute.artisan;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public record ChancedStack(List<MaybeStack> stacks, float chance, boolean stopOnSuccess)
{
    public ChancedStack(MaybeStack stack)
    {
        this(List.of(stack), 1, false);
    }

    public ChancedStack(MaybeStack stack, float chance)
    {
        this(List.of(stack), chance, false);
    }

    public static final Codec<ChancedStack> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    //single stack or list of stacks
                    Codec.either(MaybeStack.CODEC.listOf(), MaybeStack.CODEC)
                            .xmap(o -> o.map(list -> list, List::of), o -> o.size() == 1 ? Either.right(o.getFirst()) : Either.left(o))
                            .fieldOf("stacks").forGetter(ChancedStack::stacks),
                    Codec.FLOAT.optionalFieldOf("chance", 1f).forGetter(ChancedStack::chance),
                    Codec.BOOL.optionalFieldOf("stop_on_success", false).forGetter(ChancedStack::stopOnSuccess)
            ).apply(instance, ChancedStack::new));

    public static final Codec<List<ChancedStack>> LIST_CODEC = CODEC.listOf();

    public static final StreamCodec<RegistryFriendlyByteBuf, ChancedStack> STREAM_CODEC = StreamCodec.composite(
            MaybeStack.STREAM_CODEC.apply(ByteBufCodecs.list()), o -> o.stacks,
            ByteBufCodecs.FLOAT, o -> o.chance,
            ByteBufCodecs.BOOL, o -> o.stopOnSuccess,
            ChancedStack::new
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, List<ChancedStack>> LIST_STREAM_CODEC =
            STREAM_CODEC.apply(ByteBufCodecs.list());

    public ItemStack firstStack()
    {
        if (stacks.isEmpty()) return ItemStack.EMPTY;
        return stacks.getFirst().toStack();
    }

    public List<ItemStack> toStacks()
    {
        List<ItemStack> list = new ArrayList<>();
        for (MaybeStack stack : stacks)
            list.add(stack.toStack());
        return list;
    }

    public List<ItemStack> roll(RandomSource random)
    {
        if (random.nextFloat() < chance)
            return toStacks();
        return new ArrayList<>();
    }

    public static List<ItemStack> roll(List<ChancedStack> chancedStacks, RandomSource random)
    {
        List<ItemStack> results = new ArrayList<>();

        for (ChancedStack chancedStack : chancedStacks)
        {
            if (random.nextFloat() >= chancedStack.chance) continue;

            results.addAll(chancedStack.toStacks());

            //stop on success, skip the rest
            if (chancedStack.stopOnSuccess) return results;
        }

        return results;
    }

    //one entry per stack, chance includes stop on success entries above
    public static List<ChancedStack> flatten(List<ChancedStack> chancedStacks)
    {
        List<ChancedStack> list = new ArrayList<>();
        float reachChance = 1;

        for (ChancedStack chancedStack : chancedStacks)
        {
            for (MaybeStack stack : chancedStack.stacks)
                list.add(new ChancedStack(List.of(stack), reachChance * chancedStack.chance, chancedStack.stopOnSuccess));

            if (chancedStack.stopOnSuccess)
                reachChance *= 1 - chancedStack.chance;
        }

        return list;
    }
}
