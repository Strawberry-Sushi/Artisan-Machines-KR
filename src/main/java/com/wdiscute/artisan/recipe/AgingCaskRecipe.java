package com.wdiscute.artisan.recipe;

import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.modifiers.AbstractModifier;
import com.wdiscute.artisan.registry.ArtisanBlocks;
import com.wdiscute.artisan.registry.ArtisanRecipeSerializers;
import com.wdiscute.artisan.registry.ArtisanRecipeTypes;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public class AgingCaskRecipe extends AbstractArtisanRecipe
{
    public AgingCaskRecipe(List<Ingredient> ingredients, List<ChancedStack> result, int processing_days, List<Ingredient> requiredUpgrades, int rank, List<AbstractModifier> modifiers)
    {
        super(ArtisanRecipeTypes.AGING_CASK, ArtisanRecipeSerializers.AGING_CASK, ArtisanBlocks.AGING_CASK, ingredients, result, processing_days, requiredUpgrades, rank, modifiers);
    }
}
