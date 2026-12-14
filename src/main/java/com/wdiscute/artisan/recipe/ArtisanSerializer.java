package com.wdiscute.artisan.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.upgrades.AbstractUpgrade;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;

import java.util.List;

public class ArtisanSerializer<T extends AbstractArtisanRecipe> implements RecipeSerializer<T>
{
    private final MapCodec<T> codec;
    private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

    public ArtisanSerializer(AbstractArtisanRecipe.Factory<T> factory)
    {
        this.codec = RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                                Ingredient.LIST_CODEC.fieldOf("ingredients").forGetter(recipe -> recipe.ingredients),
                                ChancedStack.CODEC.listOf().fieldOf("chanced_results").forGetter(recipe -> recipe.result),
                                Codec.INT.fieldOf("processing_hours").forGetter(recipe -> recipe.processing_hours),
                                Ingredient.LIST_CODEC.fieldOf("required_upgrades").forGetter(recipe -> recipe.requiresUpgrade),
                                Codec.INT.fieldOf("rank").forGetter(recipe -> recipe.rank),
                                AbstractUpgrade.CODEC.listOf().optionalFieldOf("upgrades", List.of()).forGetter(recipe -> recipe.upgrades)
                        )
                        .apply(instance, factory::create)
        );

        this.streamCodec = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), o -> o.ingredients,
                ChancedStack.LIST_STREAM_CODEC, o -> o.result,
                ByteBufCodecs.INT, o -> o.processing_hours,
                Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), o -> o.requiresUpgrade,
                ByteBufCodecs.INT, o -> o.rank,
                ByteBufCodecs.fromCodecWithRegistries(AbstractUpgrade.CODEC.listOf()), o -> o.upgrades,
                factory::create
        );
    }

    @Override
    public MapCodec<T> codec()
    {
        return this.codec;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec()
    {
        return this.streamCodec;
    }
}
