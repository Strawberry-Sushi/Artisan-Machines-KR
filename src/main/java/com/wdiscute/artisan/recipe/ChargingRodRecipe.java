package com.wdiscute.artisan.recipe;

import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.modifiers.AbstractModifier;
import com.wdiscute.artisan.registry.ArtisanBlocks;
import com.wdiscute.artisan.registry.ArtisanRecipeSerializers;
import com.wdiscute.artisan.registry.ArtisanRecipeTypes;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public class ChargingRodRecipe extends AbstractArtisanRecipe
{
    public ChargingRodRecipe(List<Ingredient> ingredients, List<ChancedStack> result, int processing_days, List<Ingredient> requiredUpgrades, int rank, List<AbstractModifier> modifiers)
    {
        super(ArtisanRecipeTypes.CHARGING_ROD, ArtisanRecipeSerializers.CHARGING_ROD, ArtisanBlocks.CHARGING_ROD, ingredients, result, processing_days, requiredUpgrades, rank, modifiers);
    }
}
