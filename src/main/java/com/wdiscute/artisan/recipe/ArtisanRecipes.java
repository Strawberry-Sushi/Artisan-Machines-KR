package com.wdiscute.artisan.recipe;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.List;

public interface ArtisanRecipes
{
    //all recipes of a type, highest rank first
    static <T extends AbstractArtisanRecipe> List<T> getAll(Level level, RecipeType<T> type)
    {
        return level.getRecipeManager().getAllRecipesFor(type).stream()
                .sorted((a, b) ->
                {
                    int c = Integer.compare(b.value().rank, a.value().rank);
                    return c != 0 ? c : a.id().compareTo(b.id());
                })
                .map(RecipeHolder::value)
                .toList();
    }
}
