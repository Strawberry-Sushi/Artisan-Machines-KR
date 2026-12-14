package com.wdiscute.artisan.recipe;

import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.registry.ArtisanBlocks;
import com.wdiscute.artisan.registry.ArtisanRecipeSerializers;
import com.wdiscute.artisan.registry.ArtisanRecipeTypes;
import com.wdiscute.artisan.upgrades.AbstractUpgrade;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.List;

public class EspressoMachineRecipe extends AbstractArtisanRecipe
{
    public EspressoMachineRecipe(List<Ingredient> ingredients, List<ChancedStack> result, int processing_hours, List<Ingredient> requiredUpgrades, int rank, List<AbstractUpgrade> upgrades)
    {
        super(ArtisanRecipeTypes.ESPRESSO_MACHINE.get(), ingredients, result, processing_hours, requiredUpgrades, rank, upgrades);
    }

    @Override
    public ItemStack getToastSymbol()
    {
        return new ItemStack(ArtisanBlocks.ESPRESSO_MACHINE);
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return ArtisanRecipeSerializers.ESPRESSO_MACHINE.get();
    }

}
