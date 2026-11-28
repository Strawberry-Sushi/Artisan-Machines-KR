package com.wdiscute.artisan.compat.jei;

import com.wdiscute.artisan.Artisan;
import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.registry.ArtisanBlocks;
import com.wdiscute.utils.Utils;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.List;

public class ArtisanJeiTapperRecipe extends AbstractRecipeCategory<ArtisanJeiTapperRecipe.Recipe>
{
    public static final RecipeType<Recipe> TYPE = new RecipeType<>(Artisan.rl("tapper"), Recipe.class);

    public ArtisanJeiTapperRecipe(IGuiHelper guiHelper, DeferredBlock<Block> block)
    {
        super(
                TYPE,
                Component.translatable("emi.category.artisan." + block.getId().getPath()),
                guiHelper.createDrawableItemLike(block),
                160,
                40
        );
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Recipe recipe, IFocusGroup focuses)
    {
        builder.addInputSlot(2, 2)
                .addItemStack(recipe.log.asItem().getDefaultInstance())
                .setStandardSlotBackground();

        builder.addInputSlot(55, 2)
                .addItemStack(ArtisanBlocks.TAPPER.get().asItem().getDefaultInstance())
                .setStandardSlotBackground();

        var rStream = recipe.output.stream().map(o -> Ingredient.of(o.stack().toStack())).toArray(Ingredient[]::new);
        builder.addOutputSlot(109, 2)
                .addIngredients(CompoundIngredient.of(rStream))
                .setStandardSlotBackground();
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, Recipe recipe, IFocusGroup focuses)
    {
        super.createRecipeExtras(builder, recipe, focuses);

        builder.addRecipeArrow().setPosition(26, 1);
        builder.addRecipeArrow().setPosition(79, 1);
    }

    @Override
    public void draw(Recipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics g, double mouseX, double mouseY)
    {
        ArtisanJeiPlugin.drawProcessingTime(g, recipe.processing, 95, 25);
    }

    @Override
    public ResourceLocation getRegistryName(Recipe recipe)
    {
        return BuiltInRegistries.BLOCK.getKey(recipe.log);
    }

    public record Recipe(int processing, Block log, List<ChancedStack> output)
    {
        public static Recipe of(ResourceKey<Block> key, Utils.Duo<Integer, List<ChancedStack>> duo)
        {
            return new Recipe(
                    duo.first(),
                    BuiltInRegistries.BLOCK.get(key),
                    ArtisanJeiPlugin.condenseOutputs(duo.second())
            );
        }
    }
}
