package com.wdiscute.artisan.compat.jei;

import com.wdiscute.artisan.Artisan;
import com.wdiscute.artisan.ArtisanConfig;
import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.ItemLineTooltip;
import com.wdiscute.artisan.modifiers.AbstractModifier;
import com.wdiscute.artisan.recipe.ArtisanRecipes;
import com.wdiscute.artisan.registry.ArtisanBlocks;
import com.wdiscute.artisan.registry.ArtisanDataMaps;
import com.wdiscute.artisan.registry.ArtisanRecipeTypes;
import com.wdiscute.artisan.upgrades.MachineSettings;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.ScreenUtils;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@JeiPlugin
public class ArtisanJeiPlugin implements IModPlugin
{
    List<ArtisanJeiMachineRecipe> machines = new ArrayList<>();

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration)
    {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();

        machines = List.of(
                new ArtisanJeiMachineRecipe(guiHelper, ArtisanBlocks.LOOM, ArtisanRecipeTypes.LOOM),
                new ArtisanJeiMachineRecipe(guiHelper, ArtisanBlocks.CHEESE_PRESS, ArtisanRecipeTypes.CHEESE_PRESS),
                new ArtisanJeiMachineRecipe(guiHelper, ArtisanBlocks.WINE_KEG, ArtisanRecipeTypes.WINE_KEG),
                new ArtisanJeiMachineRecipe(guiHelper, ArtisanBlocks.AGING_CASK, ArtisanRecipeTypes.AGING_CASK),
                new ArtisanJeiMachineRecipe(guiHelper, ArtisanBlocks.ANCIENT_CASK, ArtisanRecipeTypes.ANCIENT_CASK),
                new ArtisanJeiMachineRecipe(guiHelper, ArtisanBlocks.CRYSTALARIUM, ArtisanRecipeTypes.CRYSTALARIUM),
                new ArtisanJeiMachineRecipe(guiHelper, ArtisanBlocks.DELUXE_WORM_FARM, ArtisanRecipeTypes.DELUXE_WORM_FARM),
                new ArtisanJeiMachineRecipe(guiHelper, ArtisanBlocks.FISH_SMOKER, ArtisanRecipeTypes.FISH_SMOKER),
                new ArtisanJeiMachineRecipe(guiHelper, ArtisanBlocks.DEHYDRATOR, ArtisanRecipeTypes.DEHYDRATOR),
                new ArtisanJeiMachineRecipe(guiHelper, ArtisanBlocks.MAYONNAISE_MACHINE, ArtisanRecipeTypes.MAYONNAISE_MACHINE),
                new ArtisanJeiMachineRecipe(guiHelper, ArtisanBlocks.PRESERVES_JAR, ArtisanRecipeTypes.PRESERVES_JAR),
                new ArtisanJeiMachineRecipe(guiHelper, ArtisanBlocks.SEED_MAKER, ArtisanRecipeTypes.SEED_MAKER),
                new ArtisanJeiMachineRecipe(guiHelper, ArtisanBlocks.RECYCLING_MACHINE, ArtisanRecipeTypes.RECYCLING_MACHINE),
                new ArtisanJeiMachineRecipe(guiHelper, ArtisanBlocks.BAIT_MAKER, ArtisanRecipeTypes.BAIT_MAKER),
                new ArtisanJeiMachineRecipe(guiHelper, ArtisanBlocks.OIL_MAKER, ArtisanRecipeTypes.OIL_MAKER),
                new ArtisanJeiMachineRecipe(guiHelper, ArtisanBlocks.CHARGING_ROD, ArtisanRecipeTypes.CHARGING_ROD),
                new ArtisanJeiMachineRecipe(guiHelper, ArtisanBlocks.ESPRESSO_MACHINE, ArtisanRecipeTypes.ESPRESSO_MACHINE)
        );

        //register categories
        machines.forEach(o -> registration.addRecipeCategories(o));
        registration.addRecipeCategories(
                new ArtisanJeiTapperRecipe(guiHelper, ArtisanBlocks.TAPPER),
                new ArtisanJeiMushroomLogRecipe(guiHelper, ArtisanBlocks.MUSHROOM_LOG),
                new ArtisanJeiHopperFuelRecipe(guiHelper, ArtisanBlocks.HOPPER)
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration)
    {
        for (ArtisanJeiMachineRecipe machine : machines)
            registration.addRecipes(machine.getRecipeType(),
                    ArtisanRecipes.getAll(Minecraft.getInstance().level, machine.recipeType.get())
                            .stream().map(ArtisanJeiMachineRecipe.Recipe::of).toList());

        registration.addRecipes(ArtisanJeiTapperRecipe.TYPE,
                BuiltInRegistries.BLOCK.getDataMap(ArtisanDataMaps.TAPPER).entrySet()
                        .stream().map(o -> ArtisanJeiTapperRecipe.Recipe.of(o.getKey(), o.getValue())).toList());

        registration.addRecipes(ArtisanJeiMushroomLogRecipe.TYPE,
                BuiltInRegistries.BLOCK.getDataMap(ArtisanDataMaps.MUSHROOM_LOG).entrySet()
                        .stream().map(o -> ArtisanJeiMushroomLogRecipe.Recipe.of(o.getKey(), o.getValue()))
                        .sorted(Comparator.comparingInt(ArtisanJeiMushroomLogRecipe.Recipe::priority).reversed()).toList());

        registration.addRecipes(ArtisanJeiHopperFuelRecipe.TYPE,
                BuiltInRegistries.ITEM.getDataMap(ArtisanDataMaps.HOPPER_FUEL).entrySet()
                        .stream().map(o -> ArtisanJeiHopperFuelRecipe.Recipe.of(o.getKey(), o.getValue())).toList());

        registration.addIngredientInfo(ArtisanBlocks.HOPPER,
                Component.translatable("jemi.info.hopper.range",
                        ArtisanConfig.HOPPER_RANGE_Z.get() * 2 + 1, ArtisanConfig.HOPPER_RANGE_Y.get() * 2 + 1, ArtisanConfig.HOPPER_RANGE_X.get() * 2 + 1),
                Component.translatable("jemi.info.hopper.charges"));

        registration.addIngredientInfo(ArtisanBlocks.MINI_HOPPER,
                Component.translatable("jemi.info.hopper.range",
                        ArtisanConfig.MINI_HOPPER_RANGE_Z.get() * 2 + 1, ArtisanConfig.MINI_HOPPER_RANGE_Y.get() * 2 + 1, ArtisanConfig.MINI_HOPPER_RANGE_X.get() * 2 + 1),
                Component.translatable("jemi.info.hopper.charges"));

        registration.addIngredientInfo(ArtisanBlocks.MUSHROOM_LOG,
                Component.translatable("jemi.info.mushroom_log.range",
                        ArtisanConfig.MUSHROOM_LOG_RANGE_Z.get() * 2 + 1, ArtisanConfig.MUSHROOM_LOG_RANGE_Y.get(), ArtisanConfig.MUSHROOM_LOG_RANGE_X.get() * 2 + 1),
                Component.translatable("jemi.info.mushroom_log.chance"));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration)
    {
        for (ArtisanJeiMachineRecipe machine : machines)
            registration.addRecipeCatalyst(machine.block.asItem().getDefaultInstance(), machine.getRecipeType());

        registration.addRecipeCatalyst(ArtisanBlocks.TAPPER.asItem().getDefaultInstance(), ArtisanJeiTapperRecipe.TYPE);
        registration.addRecipeCatalyst(ArtisanBlocks.MUSHROOM_LOG.asItem().getDefaultInstance(), ArtisanJeiMushroomLogRecipe.TYPE);
        registration.addRecipeCatalyst(ArtisanBlocks.HOPPER.asItem().getDefaultInstance(), ArtisanJeiHopperFuelRecipe.TYPE);
        registration.addRecipeCatalyst(ArtisanBlocks.MINI_HOPPER.asItem().getDefaultInstance(), ArtisanJeiHopperFuelRecipe.TYPE);
    }

    @Override
    public ResourceLocation getPluginUid()
    {
        return Artisan.rl("jei_plugin");
    }

    public static MutableComponent processingTime(int processing)
    {
        int days = processing / 24;
        int hours = processing % 24;

        if (days > 0)
        {
            if (hours != 0)
                return Component.translatable("jemi.processing_time.days_hours", days, hours);

            return Component.translatable(days == 1 ? "jemi.processing_time.day" : "jemi.processing_time.days", days);
        }

        return Component.translatable(hours == 1 ? "jemi.processing_time.hour" : "jemi.processing_time.hours", hours);
    }

    public static void drawProcessingTime(GuiGraphics g, int processing, int x, int y)
    {
        Font font = Minecraft.getInstance().font;

        ScreenUtils.text(g, font, processingTime(processing), x, y, 0xffffffff, true);

        ScreenUtils.item(g, Items.CLOCK.getDefaultInstance(), x - 20, y + font.lineHeight / 2 - 8);
    }

    public static IDrawable upgradeOverlay(List<Ingredient> upgrades)
    {
        return new IDrawable()
        {
            @Override
            public int getWidth()
            {
                return 16;
            }

            @Override
            public int getHeight()
            {
                return 16;
            }

            @Override
            public void draw(GuiGraphics g, int x, int y)
            {
                if (upgrades.isEmpty())
                    return;

                g.pose().pushPose();
                g.pose().translate(0, 0, 300);
                ScreenUtils.text(g, Minecraft.getInstance().font, Component.literal("+"), x + 12, y - 1, 0xff55ff55, true);
                g.pose().popPose();
            }
        };
    }

    public static void addUpgradeTooltip(ITooltipBuilder tooltip, List<Ingredient> upgrades)
    {
        if (upgrades.isEmpty())
            return;

        tooltip.add(Component.translatable("jemi.required_upgrades").withStyle(ChatFormatting.GOLD));

        for (Ingredient ingredient : upgrades)
        {
            MutableComponent comp = Component.literal("- ");
            ItemStack[] items = ingredient.getItems();

            for (int i = 0; i < items.length; i++)
            {
                if (i > 0)
                    comp.append(Component.translatable("jemi.required_upgrades.or"));
                comp.append(items[i].getHoverName());
            }

            tooltip.add(comp.withStyle(ChatFormatting.GRAY));
        }
    }

    public static void addModifiersTooltip(ITooltipBuilder tooltip, String key, List<AbstractModifier> modifiers)
    {
        if (modifiers.isEmpty())
            return;

        tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GOLD));

        for (AbstractModifier modifier : modifiers)
            addModifierLines(tooltip, modifier, "");
    }

    private static void addModifierLines(ITooltipBuilder tooltip, AbstractModifier modifier, String indent)
    {
        //name
        tooltip.add(Component.literal(indent + "- ").append(modifier.getName()).withStyle(ChatFormatting.WHITE));

        //details
        for (Component detail : modifier.getDetails())
            tooltip.add(Component.literal(indent + "   - ").append(detail).withStyle(ChatFormatting.GRAY));

        //nested modifiers
        for (AbstractModifier child : modifier.getChildren())
            addModifierLines(tooltip, child, indent + "   ");
    }

    public static List<AbstractModifier> machineModifiers(Block block)
    {
        for (BlockEntityType<?> type : BuiltInRegistries.BLOCK_ENTITY_TYPE)
        {
            if (!type.isValid(block.defaultBlockState())) continue;

            MachineSettings data = type.builtInRegistryHolder().getData(ArtisanDataMaps.MACHINE_SETTINGS);
            if (data != null) return data.baseModifiers();
        }
        return List.of();
    }

    public static void addOutputsTooltip(ITooltipBuilder tooltip, List<ChancedStack> outputs)
    {
        //single guaranteed output
        if (outputs.size() == 1 && outputs.getFirst().chance() >= 1) return;

        tooltip.add(Component.translatable("jemi.output.possible_outputs").withStyle(ChatFormatting.GOLD));

        for (ChancedStack output : outputs)
        {
            ItemStack stack = output.firstStack();
            if (stack.isEmpty()) continue;

            MutableComponent name = stack.getHoverName().copy();
            if (stack.getCount() > 1)
                name.append(" x" + stack.getCount());

            float pct = Math.round(output.chance() * 1000) / 10f;
            String chance = pct == (int) pct ? String.valueOf((int) pct) : String.valueOf(pct);

            //item icon, name and chance
            tooltip.add(new ItemLineTooltip(stack, Component.translatable("jemi.output.line", name, chance).withStyle(ChatFormatting.GRAY)));
        }
    }

    public static List<ChancedStack> condenseOutputs(List<ChancedStack> outputs)
    {
        List<ChancedStack> result = new ArrayList<>(outputs.size());

        for (ChancedStack chanced : ChancedStack.flatten(outputs))
        {
            MaybeStack stack = chanced.stacks().getFirst();
            if (stack.isEmpty()) continue;

            if (chanced.chance() >= 1)
            {
                boolean merged = false;
                for (int i = 0; i < result.size(); i++)
                {
                    ChancedStack existing = result.get(i);
                    MaybeStack es = existing.stacks().getFirst();

                    if (existing.chance() >= 1
                        && es.identifier().equals(stack.identifier())
                        && es.patch().equals(stack.patch()))
                    {
                        result.set(i, new ChancedStack(
                                List.of(new MaybeStack(es.identifier(), es.count() + stack.count(), es.patch())), 1, existing.stopOnSuccess()));
                        merged = true;
                        break;
                    }
                }
                if (merged) continue;
            }

            result.add(chanced);
        }

        return result;
    }

    public static List<List<ItemStack>> condenseInputs(List<Ingredient> ingredients)
    {
        Map<Ingredient, Integer> counts = new LinkedHashMap<>();
        for (Ingredient ingredient : ingredients)
        {
            if (ingredient.isEmpty()) continue;
            counts.merge(ingredient, 1, Integer::sum);
        }

        List<List<ItemStack>> result = new ArrayList<>(counts.size());
        counts.forEach((ingredient, count) ->
        {
            List<ItemStack> variants = new ArrayList<>();
            for (ItemStack stack : ingredient.getItems())
            {
                variants.add(stack.copyWithCount(count));
            }
            result.add(variants);
        });
        return result;
    }
}
