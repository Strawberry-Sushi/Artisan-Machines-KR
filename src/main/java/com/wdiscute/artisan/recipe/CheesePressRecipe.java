package com.wdiscute.artisan.recipe;

import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.modifiers.AbstractModifier;
import com.wdiscute.artisan.registry.ArtisanBlocks;
import com.wdiscute.artisan.registry.ArtisanRecipeSerializers;
import com.wdiscute.artisan.registry.ArtisanRecipeTypes;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public class CheesePressRecipe extends AbstractArtisanRecipe
{
    public CheesePressRecipe(List<Ingredient> ingredients, List<ChancedStack> result, int processing_days, List<Ingredient> requiredUpgrades, int rank, List<AbstractModifier> modifiers)
    {
        super(ArtisanRecipeTypes.CHEESE_PRESS, ArtisanRecipeSerializers.CHEESE_PRESS, ArtisanBlocks.CHEESE_PRESS, ingredients, result, processing_days, requiredUpgrades, rank, modifiers);
    }
}
