package com.wdiscute.artisan.compat.jei;

import com.wdiscute.artisan.Artisan;
import com.wdiscute.artisan.ArtisanConfig;
import com.wdiscute.artisan.registry.ArtisanBlocks;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.ScreenUtils;
import com.wdiscute.utils.Utils;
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
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;

public class ArtisanJeiMushroomLogRecipe extends AbstractRecipeCategory<ArtisanJeiMushroomLogRecipe.Recipe>
{
    final ItemStack clock;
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

        clock = Items.CLOCK.getDefaultInstance();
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
                .addItemStack(recipe.output.toStack())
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

        int processing = ArtisanConfig.MUSHROOM_LOG_HOURS.get();
        int days = processing / 24;
        int hours = processing % 24;
        int x = 95;
        int y = 25;

        MutableComponent comp;

        if (days > 0)
        {
            if (hours != 0)
                comp = Component.translatable("jemi.processing_time.days_hours", days, hours);
            else
                comp = Component.translatable(days == 1 ? "jemi.processing_time.day" : "jemi.processing_time.days", days);
        }
        else
        {
            comp = Component.translatable(hours == 1 ? "jemi.processing_time.hour" : "jemi.processing_time.hours", hours);
        }

        ScreenUtils.text(g, font, comp, x, y, 0xffffffff, true);

        ScreenUtils.item(g, clock, x - 20, y + font.lineHeight / 2 - 8);

        float pct = recipe.chance * 100;
        String chance = pct == (int) pct ? String.valueOf((int) pct) : String.valueOf(pct);

        ScreenUtils.text(g, font, Component.translatable("jemi.mushroom_log.chance", chance), 2, 21, 0xffffffff, true);
        ScreenUtils.text(g, font, Component.translatable("jemi.mushroom_log.priority", recipe.priority), 2, 31, 0xffffffff, true);
    }

    @Override
    public ResourceLocation getRegistryName(Recipe recipe)
    {
        return BuiltInRegistries.BLOCK.getKey(recipe.block);
    }

    public record Recipe(Block block, MaybeStack output, float chance, int priority)
    {
        public static Recipe of(ResourceKey<Block> key, Utils.Trio<MaybeStack, Float, Integer> trio)
        {
            return new Recipe(
                    BuiltInRegistries.BLOCK.get(key),
                    trio.first(),
                    trio.second(),
                    trio.third()
            );
        }
    }
}
