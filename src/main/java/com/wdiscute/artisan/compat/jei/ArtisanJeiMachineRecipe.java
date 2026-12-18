package com.wdiscute.artisan.compat.jei;

import com.wdiscute.artisan.Artisan;
import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.modifiers.AbstractModifier;
import com.wdiscute.artisan.recipe.AbstractArtisanRecipe;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.List;
import java.util.function.Supplier;

public class ArtisanJeiMachineRecipe extends AbstractRecipeCategory<ArtisanJeiMachineRecipe.Recipe>
{
    final DeferredBlock<Block> block;
    final Supplier<net.minecraft.world.item.crafting.RecipeType<AbstractArtisanRecipe>> recipeType;

    public ArtisanJeiMachineRecipe(IGuiHelper guiHelper, DeferredBlock<Block> block, Supplier<net.minecraft.world.item.crafting.RecipeType<AbstractArtisanRecipe>> recipeType)
    {
        super(
                new RecipeType<>(Artisan.rl(block.getId().getPath()), Recipe.class),
                Component.translatable("emi.category.artisan." + block.getId().getPath()),
                guiHelper.createDrawableItemLike(block),
                160,
                40
        );

        this.block = block;
        this.recipeType = recipeType;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Recipe recipe, IFocusGroup focuses)
    {
        for (int i = 0; i < recipe.input.size(); i++)
        {
            if (i == 0)
                builder.addInputSlot(2, 2)
                        .addItemStacks(recipe.input.get(i))
                        .setStandardSlotBackground();
            else
                builder.addInputSlot(2 + i * 20 - 20, 20)
                        .addItemStacks(recipe.input.get(i))
                        .setStandardSlotBackground();
        }

        builder.addInputSlot(55, 2)
                .addItemStack(block.get().asItem().getDefaultInstance())
                .setStandardSlotBackground()
                .setOverlay(ArtisanJeiPlugin.upgradeOverlay(recipe.requiredUpgrades), 0, 0)
                .addRichTooltipCallback((view, tooltip) ->
                {
                    ArtisanJeiPlugin.addUpgradeTooltip(tooltip, recipe.requiredUpgrades);
                    ArtisanJeiPlugin.addModifiersTooltip(tooltip, "jemi.machine_modifiers", ArtisanJeiPlugin.machineModifiers(block.get()));
                    ArtisanJeiPlugin.addModifiersTooltip(tooltip, "jemi.recipe_modifiers", recipe.modifiers);
                });

        builder.addOutputSlot(109, 2)
                .addItemStacks(recipe.output.stream().map(ChancedStack::firstStack).toList())
                .setStandardSlotBackground()
                .addRichTooltipCallback((view, tooltip) -> ArtisanJeiPlugin.addOutputsTooltip(tooltip, recipe.output));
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
        return BuiltInRegistries.ITEM.getKey(recipe.output.getFirst().firstStack().getItem());
    }

    public record Recipe(int processing, List<List<ItemStack>> input, List<ChancedStack> output,
                         List<Ingredient> requiredUpgrades, List<AbstractModifier> modifiers)
    {
        public static Recipe of(AbstractArtisanRecipe recipe)
        {
            return new Recipe(
                    recipe.processing_hours,
                    ArtisanJeiPlugin.condenseInputs(recipe.ingredients),
                    ArtisanJeiPlugin.condenseOutputs(recipe.result),
                    recipe.requiresUpgrade.stream().filter(i -> !i.isEmpty()).toList(),
                    recipe.modifiers
            );
        }
    }
}
