package com.wdiscute.artisan.compat.jei;

import com.wdiscute.artisan.Artisan;
import com.wdiscute.artisan.registry.ArtisanBlocks;
import com.wdiscute.utils.ScreenUtils;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;

public class ArtisanJeiHopperFuelRecipe extends AbstractRecipeCategory<ArtisanJeiHopperFuelRecipe.Recipe>
{
    public static final RecipeType<Recipe> TYPE = new RecipeType<>(Artisan.rl("hopper_fuel"), Recipe.class);

    public ArtisanJeiHopperFuelRecipe(IGuiHelper guiHelper, DeferredBlock<Block> block)
    {
        super(
                TYPE,
                Component.translatable("emi.category.artisan.hopper_fuel"),
                guiHelper.createDrawableItemLike(block),
                160,
                22
        );
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Recipe recipe, IFocusGroup focuses)
    {
        builder.addInputSlot(2, 2)
                .addItemStack(recipe.item.getDefaultInstance())
                .setStandardSlotBackground();

        builder.addInputSlot(55, 2)
                .addItemStack(ArtisanBlocks.HOPPER.get().asItem().getDefaultInstance())
                .setStandardSlotBackground();

        builder.addInputSlot(73, 2)
                .addItemStack(ArtisanBlocks.MINI_HOPPER.get().asItem().getDefaultInstance())
                .setStandardSlotBackground();
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, Recipe recipe, IFocusGroup focuses)
    {
        super.createRecipeExtras(builder, recipe, focuses);

        builder.addRecipeArrow().setPosition(26, 1);
    }

    @Override
    public void draw(Recipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics g, double mouseX, double mouseY)
    {
        Font font = Minecraft.getInstance().font;

        Component comp = Component.translatable(recipe.charges == 1 ? "jemi.hopper_fuel.charge" : "jemi.hopper_fuel.charges", recipe.charges);

        ScreenUtils.text(g, font, comp, 97, 11 - font.lineHeight / 2, 0xffffffff, true);
    }

    @Override
    public ResourceLocation getRegistryName(Recipe recipe)
    {
        return BuiltInRegistries.ITEM.getKey(recipe.item);
    }

    public record Recipe(Item item, int charges)
    {
        public static Recipe of(ResourceKey<Item> key, int charges)
        {
            return new Recipe(BuiltInRegistries.ITEM.get(key), charges);
        }
    }
}
