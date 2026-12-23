package com.wdiscute.artisan.datagen;

import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.modifiers.*;
import com.wdiscute.artisan.registry.ArtisanBlockEntities;
import com.wdiscute.artisan.registry.ArtisanDataMaps;
import com.wdiscute.artisan.registry.ArtisanItems;
import com.wdiscute.artisan.upgrades.*;
import com.wdiscute.utils.EntryOrTag;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.Utils;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.data.DataMapProvider;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class DGArtisanDataMapsProvider extends DataMapProvider
{
    protected DGArtisanDataMapsProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider)
    {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider)
    {
        var itemUpgrades = this.builder(ArtisanDataMaps.ARTISAN_UPGRADES);

        //tiny gnome - loom
        itemUpgrades.add(ArtisanItems.TINY_GNOME,
                new MachineUpgrade(
                        ArtisanBlockEntities.LOOM.get(),
                        new AddRandomToOutputModifier
                                (
                                        List.of(),
                                        List.of(new EntryOrTag.Tag<>(ItemTags.BEDS)),
                                        0.25f
                                )
                ), false);

        //pink matter - cheese press
        itemUpgrades.add(ArtisanItems.PINK_MATTER,
                new MachineUpgrade(
                        ArtisanBlockEntities.CHEESE_PRESS.get(),
                        new TransmuteOutputModifier(
                                new TransmuteOutputModifier.TransmuteOutput(
                                        Ingredient.of(Items.YELLOW_WOOL), new MaybeStack(Items.YELLOW_GLAZED_TERRACOTTA), 1f
                                )
                        )
                ), false);

        //Gray Anatomy - wine keg
        itemUpgrades.add(ArtisanItems.GRAY_ANATOMY,
                new MachineUpgrade(
                        ArtisanBlockEntities.WINE_KEG.get(),
                        new MultiplyOutputModifier()
                ), false);

        //Broken Clock - Aging Cask
        itemUpgrades.add(ArtisanItems.BROKEN_CLOCK,
                new MachineUpgrade(
                        ArtisanBlockEntities.AGING_CASK.get(),
                        new ProcessingTimeMultiplierModifier(0.5f)
                ), false);

        //Inserter - Ancient Cask
        itemUpgrades.add(ArtisanItems.INSERTER,
                new MachineUpgrade(
                        ArtisanBlockEntities.ANCIENT_CASK.get(),
                        new EmptyModifier()
                ),
                false);

        //Black Opal - Crystalarium
        itemUpgrades.add(ArtisanItems.BLACK_OPAL,
                new MachineUpgrade(
                        ArtisanBlockEntities.CRYSTALARIUM.get(),
                        new TransmuteOutputModifier(
                                new TransmuteOutputModifier.TransmuteOutput(Ingredient.of(Items.DIAMOND), new MaybeStack(Items.DIAMOND_BLOCK), 0.1f)
                        )
                ),
                false);

        //Infinity Worm - Deluxe Worm Farm
        itemUpgrades.add(ArtisanItems.INFINITY_WORM,
                new MachineUpgrade(
                        ArtisanBlockEntities.DELUXE_WORM_FARM.get(),
                        new InfiniteCraftModifier(
                                List.of(new ChancedStack(new MaybeStack(Items.SLIME_BALL), 1)),
                                4
                        )
                ),
                false);

        //Ancient Roe - Fish Smoker
        itemUpgrades.add(ArtisanItems.ANCIENT_ROE,
                new MachineUpgrade(
                        ArtisanBlockEntities.FISH_SMOKER.get(),
                        new MultiplyOutputModifier()
                ),
                false);

        //Cordycep - Dehydrator
        itemUpgrades.add(ArtisanItems.CORDYCEP,
                new MachineUpgrade(
                        ArtisanBlockEntities.DEHYDRATOR.get(),
                        new EmptyModifier()
                ),
                false);

        //Enkephalin - Mayonnaise Machine
        ItemStack mayo = Items.WHITE_CARPET.getDefaultInstance();
        mayo.set(DataComponents.CUSTOM_NAME, Component.translatableWithFallback("item.artisan_machines.supreme_mayo", "Supreme Mayo"));
        itemUpgrades.add(ArtisanItems.ENKEPHALIN,
                new MachineUpgrade(
                        ArtisanBlockEntities.MAYONNAISE_MACHINE.get(),
                        new AddAllToOutputModifier(
                                List.of(new MaybeStack(mayo)),
                                List.of(),
                                1)
                ),
                false);


        //Stone Hand - Preserves Jar
        itemUpgrades.add(ArtisanItems.STONE_HAND,
                new MachineUpgrade(
                        ArtisanBlockEntities.PRESERVES_JAR.get()
                ),
                false);

        //Ancient Cog - Seed Maker
        itemUpgrades.add(ArtisanItems.ANCIENT_COG,
                new MachineUpgrade(
                        ArtisanBlockEntities.SEED_MAKER.get(),
                        new AddRandomToOutputModifier
                                (
                                        List.of(),
                                        List.of(new EntryOrTag.Tag<>(ItemTags.BEDS)),
                                        0.05f
                                )
                ), false);

        //Recycled Core = Recycling Machine
        itemUpgrades.add(ArtisanItems.RECYCLED_CORE,
                new MachineUpgrade(
                        ArtisanBlockEntities.RECYCLING_MACHINE.get(),
                        new MultiplyOutputModifier()
                ), false);


        var machineSettings = this.builder(ArtisanDataMaps.MACHINE_SETTINGS);

        ItemStack battery = Items.DIAMOND.getDefaultInstance();
        battery.set(DataComponents.CUSTOM_NAME, Component.translatableWithFallback("item.artisan_machines.battery", "Battery"));
        machineSettings.add(ArtisanBlockEntities.CHARGING_ROD,
                new MachineSettings(
                        List.of(new StartRecipeModifier(List.of(new ChancedStack(new MaybeStack(battery))), 8, 0.1f, true)),
                        1,
                        false
                ),
                false);


        var hopperFuel = this.builder(ArtisanDataMaps.HOPPER_FUEL);

        hopperFuel.add(Items.COAL.builtInRegistryHolder(), 8, false);


        var tapper = this.builder(ArtisanDataMaps.TAPPER);

        tapper.add(Blocks.OAK_LOG.builtInRegistryHolder(),
                new Utils.Duo<>(48, List.of(new ChancedStack(new MaybeStack(Items.HONEY_BOTTLE)))), false);

        tapper.add(Blocks.SPRUCE_LOG.builtInRegistryHolder(),
                new Utils.Duo<>(24, List.of(new ChancedStack(new MaybeStack(Items.SLIME_BALL)))), false);

        tapper.add(Blocks.BIRCH_LOG.builtInRegistryHolder(),
                new Utils.Duo<>(24, List.of(
                        new ChancedStack(new MaybeStack(Items.SUGAR)),
                        new ChancedStack(new MaybeStack(Items.SUGAR), 0.5f))), false);


        var mushroomLog = this.builder(ArtisanDataMaps.MUSHROOM_LOG);

        mushroomLog.add(Blocks.OAK_LEAVES.builtInRegistryHolder(),
                new Utils.Duo<>(new ChancedStack(List.of(new MaybeStack(Items.BROWN_MUSHROOM.getDefaultInstance().copyWithCount(2))), 0.1f, true), 1), false);

        mushroomLog.add(Blocks.BIRCH_LEAVES.builtInRegistryHolder(),
                new Utils.Duo<>(new ChancedStack(List.of(new MaybeStack(Items.RED_MUSHROOM.getDefaultInstance().copyWithCount(2))), 0.1f, true), 2), false);

        mushroomLog.add(Blocks.JUNGLE_LEAVES.builtInRegistryHolder(),
                new Utils.Duo<>(new ChancedStack(List.of(new MaybeStack(Items.BAMBOO.getDefaultInstance().copyWithCount(3))), 0.08f, true), 3), false);

        mushroomLog.add(Blocks.AZALEA_LEAVES.builtInRegistryHolder(),
                new Utils.Duo<>(new ChancedStack(List.of(new MaybeStack(Items.GLOW_BERRIES.getDefaultInstance().copyWithCount(3)), new MaybeStack(Items.MOSS_BLOCK)), 0.06f, false), 4), false);

        mushroomLog.add(Blocks.NETHER_WART_BLOCK.builtInRegistryHolder(),
                new Utils.Duo<>(new ChancedStack(List.of(new MaybeStack(Items.CRIMSON_FUNGUS.getDefaultInstance())), 0.12f, true), 5), false);

        mushroomLog.add(Blocks.WARPED_WART_BLOCK.builtInRegistryHolder(),
                new Utils.Duo<>(new ChancedStack(List.of(new MaybeStack(Items.WARPED_FUNGUS.getDefaultInstance())), 0.12f, true), 6), false);

    }
}
