package com.wdiscute.artisan.compat.jei;

import com.wdiscute.artisan.Artisan;
import com.wdiscute.artisan.ArtisanConfig;
import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.registry.ArtisanBlocks;
import com.wdiscute.utils.ScreenUtils;
import com.wdiscute.utils.Utils;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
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
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;

public class ArtisanJeiMushroomLogRecipe extends AbstractRecipeCategory<ArtisanJeiMushroomLogRecipe.Recipe>
{
    public static final RecipeType<Recipe> TYPE = new RecipeType<>(Artisan.rl("mushroom_log"), Recipe.class);

    public ArtisanJeiMushroomLogRecipe(IGuiHelper guiHelper, DeferredBlock<Block> block)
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
                .addItemStack(recipe.block.asItem().getDefaultInstance())
                .setStandardSlotBackground();

        builder.addInputSlot(55, 2)
                .addItemStack(ArtisanBlocks.MUSHROOM_LOG.get().asItem().getDefaultInstance())
                .setStandardSlotBackground();

        builder.addOutputSlot(109, 2)
                .addItemStacks(recipe.output.toStacks())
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
        Font font = Minecraft.getInstance().font;

        ArtisanJeiPlugin.drawProcessingTime(g, ArtisanConfig.MUSHROOM_LOG_HOURS.get(), 95, 25);

        ScreenUtils.text(g, font, chanceText(recipe), 2, 21, 0xffffffff, true);
        ScreenUtils.text(g, font, priorityText(recipe), 2, 31, 0xffffffff, true);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, Recipe recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY)
    {
        Font font = Minecraft.getInstance().font;

        if (mouseX >= 2 && mouseX < 2 + font.width(chanceText(recipe)) && mouseY >= 21 && mouseY < 21 + font.lineHeight)
            tooltip.addAll(font.getSplitter().splitLines(Component.translatable("jemi.mushroom_log.chance.tooltip"), 150, Style.EMPTY));

        if (mouseX >= 2 && mouseX < 2 + font.width(priorityText(recipe)) && mouseY >= 31 && mouseY < 31 + font.lineHeight)
        {
            tooltip.addAll(font.getSplitter().splitLines(Component.translatable("jemi.mushroom_log.priority.tooltip"), 150, Style.EMPTY));

            //stop on success
            if (recipe.output.stopOnSuccess())
                tooltip.addAll(font.getSplitter().splitLines(Component.translatable("jemi.mushroom_log.stop_on_success.tooltip"), 150, Style.EMPTY));
        }
    }

    private static Component chanceText(Recipe recipe)
    {
        float pct = recipe.output.chance() * 100;
        String chance = pct == (int) pct ? String.valueOf((int) pct) : String.valueOf(pct);

        return Component.translatable("jemi.mushroom_log.chance", chance);
    }

    private static Component priorityText(Recipe recipe)
    {
        return Component.translatable("jemi.mushroom_log.priority", recipe.priority);
    }

    @Override
    public ResourceLocation getRegistryName(Recipe recipe)
    {
        return BuiltInRegistries.BLOCK.getKey(recipe.block);
    }

    public record Recipe(Block block, ChancedStack output, int priority)
    {
        public static Recipe of(ResourceKey<Block> key, Utils.Duo<ChancedStack, Integer> duo)
        {
            return new Recipe(
                    BuiltInRegistries.BLOCK.get(key),
                    duo.first(),
                    duo.second()
            );
        }
    }
}
