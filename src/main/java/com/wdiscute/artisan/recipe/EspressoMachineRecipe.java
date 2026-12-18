package com.wdiscute.artisan.recipe;

import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.modifiers.AbstractModifier;
import com.wdiscute.artisan.registry.ArtisanBlocks;
import com.wdiscute.artisan.registry.ArtisanRecipeSerializers;
import com.wdiscute.artisan.registry.ArtisanRecipeTypes;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public class EspressoMachineRecipe extends AbstractArtisanRecipe
{
    public EspressoMachineRecipe(List<Ingredient> ingredients, List<ChancedStack> result, int processing_hours, List<Ingredient> requiredUpgrades, int rank, List<AbstractModifier> modifiers)
    {
        super(ArtisanRecipeTypes.ESPRESSO_MACHINE, ArtisanRecipeSerializers.ESPRESSO_MACHINE, ArtisanBlocks.ESPRESSO_MACHINE, ingredients, result, processing_hours, requiredUpgrades, rank, modifiers);
    }
}
