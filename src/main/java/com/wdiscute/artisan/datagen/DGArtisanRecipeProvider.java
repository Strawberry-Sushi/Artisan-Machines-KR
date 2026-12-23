package com.wdiscute.artisan.datagen;

import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.modifiers.*;
import com.wdiscute.artisan.recipe.*;
import com.wdiscute.artisan.registry.ArtisanItems;
import com.wdiscute.utils.EntryOrTag;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class DGArtisanRecipeProvider extends RecipeProvider
{
    public DGArtisanRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
    {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output, HolderLookup.Provider provider)
    {
        HolderLookup.RegistryLookup<Item> items = provider.lookupOrThrow(Registries.ITEM);
        HolderLookup.RegistryLookup<Block> blocks = provider.lookupOrThrow(Registries.BLOCK);
        HolderLookup.RegistryLookup<Biome> biomes = provider.lookupOrThrow(Registries.BIOME);

        //loom
        ItemStack loom = Items.WHITE_WOOL.getDefaultInstance();
        loom.setCount(4);
        ArtisanRecipeBuilder loomRecipe = new ArtisanRecipeBuilder(
                loom,
                LoomRecipe::new,
                8,
                Ingredient.of(Items.STRING),
                Ingredient.of(Items.STRING),
                Ingredient.of(Items.STRING),
                Ingredient.of(Items.STRING)
        )
                .group("loom")
                .unlockedBy("has_string", has(Items.STRING));
        loomRecipe.setModifiers(
                //double output indoors
                new ConditionalModifier(new MachineCondition.Builder().seesSky(false).build(), false,
                        List.of(new MultiplyOutputModifier(2, 1, Optional.empty())))
        );
        loomRecipe.save(output);

        //cheese press
        ArtisanRecipeBuilder cheesePress = new ArtisanRecipeBuilder(
                Items.YELLOW_WOOL.getDefaultInstance(),
                CheesePressRecipe::new,
                8,
                Ingredient.of(Items.MILK_BUCKET)
        )
                .group("cheese_press")
                .unlockedBy("has_milk", has(Items.MILK_BUCKET));
        cheesePress.setModifiers(
                //twice as fast next to ice
                new ConditionalModifier(new MachineCondition.Builder().nearbyBlocks(List.of(new EntryOrTag.Tag<>(BlockTags.ICE)), 2).build(), false,
                        List.of(new ProcessingTimeMultiplierModifier(0.5f)))
        );
        cheesePress.save(output);

        //wine keg
        ArtisanRecipeBuilder wineKeg = new ArtisanRecipeBuilder(
                Items.POTION.getDefaultInstance(),
                WineKegRecipe::new,
                8,
                Ingredient.of(Items.SWEET_BERRIES)
        )
                .group("wine_keg")
                .unlockedBy("has_grapes", has(Items.SWEET_BERRIES));
        wineKeg.setModifiers(
                //rename the output
                new SetComponentsModifier(DataComponentPatch.builder().set(DataComponents.ITEM_NAME, Component.translatableWithFallback("item.artisan_machines.berry_wine", "Berry Wine")).build(), 1, Optional.empty()),
                //rare vintage
                new ConditionalModifier(new MachineCondition.Builder().chance(0.1f).build(), false,
                        List.of(new SetComponentsModifier(DataComponentPatch.builder()
                                .set(DataComponents.RARITY, Rarity.RARE)
                                .set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                                .build(), 1, Optional.empty())))
        );
        wineKeg.save(output);

        //aging cask
        ItemStack agingCask = new ItemStack(Items.SWEET_BERRIES);
        FoodProperties food = new FoodProperties.Builder()
                .nutrition(4)
                .saturationModifier(0.3f)
                .effect(new MobEffectInstance(MobEffects.REGENERATION, 1000, 0), 1.0f)
                .build();
        agingCask.set(DataComponents.FOOD, food);
        agingCask.set(DataComponents.RARITY, Rarity.UNCOMMON);
        agingCask.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);

        ArtisanRecipeBuilder agingCaskRecipe = new ArtisanRecipeBuilder(
                agingCask,
                AgingCaskRecipe::new,
                40,
                Ingredient.of(Items.SWEET_BERRIES),
                Ingredient.of(Items.SUGAR)
        )
                .group("aging_cask")
                .unlockedBy("has_grapes", has(Items.SWEET_BERRIES));
        agingCaskRecipe.setModifiers(
                //pauses in daylight
                new ConditionalModifier(new MachineCondition.Builder().seesSky(true).time(MachineCondition.Time.DAY).build(), false,
                        List.of(new PauseModifier())),
                //twice as fast underground
                new ConditionalModifier(new MachineCondition.Builder().maxY(0).build(), false,
                        List.of(new ProcessingTimeMultiplierModifier(0.5f)))
        );
        agingCaskRecipe.save(output);

        //ancient cask
        ArtisanRecipeBuilder ancientCask = new ArtisanRecipeBuilder(
                Items.DRAGON_BREATH.getDefaultInstance(),
                AncientCaskRecipe::new,
                48,
                Ingredient.of(Items.SWEET_BERRIES)
        )
                .group("ancient_cask")
                .unlockedBy("has_grapes", has(Items.SWEET_BERRIES));
        ancientCask.setModifiers(
                new ExperienceModifier(10, 1)
        );
        ancientCask.save(output);

        //ancient cask - upgraded
        ArtisanRecipeBuilder ancientCaskUpgraded = new ArtisanRecipeBuilder(
                List.of(
                        new ChancedStack(new MaybeStack(Items.DRAGON_BREATH)),
                        new ChancedStack(new MaybeStack(Items.DRAGON_BREATH)),
                        new ChancedStack(new MaybeStack(Items.DRAGON_BREATH)),
                        new ChancedStack(new MaybeStack(Items.DRAGON_BREATH))
                ),
                AncientCaskRecipe::new,
                48,
                List.of(Ingredient.of(ArtisanItems.INSERTER)),
                Ingredient.of(Items.SWEET_BERRIES)
        )
                .group("ancient_cask")
                .unlockedBy("has_grapes", has(Items.SWEET_BERRIES));
        ancientCaskUpgraded.setModifiers(
                //only starts in the nether
                new ConditionalModifier(new MachineCondition.Builder().dimensions(List.of(Level.NETHER)).build(), true,
                        List.of(new PreventStartModifier()))
        );
        ancientCaskUpgraded.save(output, "upgraded");

        //crystalarium
        ItemStack crystalarium = Items.DIAMOND.getDefaultInstance();
        crystalarium.setCount(2);
        ArtisanRecipeBuilder crystalariumDiamond = new ArtisanRecipeBuilder(
                crystalarium,
                CrystalariumRecipe::new,
                8,
                Ingredient.of(Items.DIAMOND)
        )
                .group("crystalarium")
                .unlockedBy("has_diamond", has(Items.DIAMOND));
        crystalariumDiamond.setModifiers(
                new ExperienceModifier(5, 0.5f)
        );
        crystalariumDiamond.save(output);

        ItemStack crystalarium2 = Items.EMERALD.getDefaultInstance();
        crystalarium2.setCount(2);
        ArtisanRecipeBuilder crystalariumEmerald = new ArtisanRecipeBuilder(
                crystalarium2,
                CrystalariumRecipe::new,
                8,
                Ingredient.of(Items.EMERALD)
        )
                .group("crystalarium")
                .unlockedBy("has_emerald", has(Items.EMERALD));
        crystalariumEmerald.setModifiers(
                //more emeralds in the mountains
                new ConditionalModifier(new MachineCondition.Builder().biomes(List.of(new EntryOrTag.Tag<>(BiomeTags.IS_MOUNTAIN))).build(), false,
                        List.of(new MultiplyOutputModifier(1.5f, 1, Optional.empty())))
        );
        crystalariumEmerald.save(output);

        //deluxe worm farm
        ArtisanRecipeBuilder wormFarm = new ArtisanRecipeBuilder(
                Items.SLIME_BALL.getDefaultInstance(),
                DeluxeWormFarmRecipe::new,
                4,
                Ingredient.of(Items.DIRT)
        )
                .group("deluxe_worm_farm")
                .unlockedBy("has_dirt", has(Items.DIRT));
        wormFarm.setModifiers(
                //double output in the rain
                new ConditionalModifier(new MachineCondition.Builder().weather(MachineCondition.Weather.RAIN).build(), false,
                        List.of(new MultiplyOutputModifier(2, 1, Optional.empty()))),
                //random fish in thunderstorms
                new ConditionalModifier(new MachineCondition.Builder().weather(MachineCondition.Weather.THUNDER).build(), false,
                        List.of(new AddRandomToOutputModifier(List.of(), List.of(new EntryOrTag.Tag<>(ItemTags.FISHES)), 1)))
        );
        wormFarm.save(output);

        //fish smoker
        ArtisanRecipeBuilder smokedCod = new ArtisanRecipeBuilder(
                Items.COOKED_COD.getDefaultInstance(),
                FishSmokerRecipe::new,
                1,
                Ingredient.of(Items.COD)
        )
                .group("fish_smoker")
                .unlockedBy("has_cod", has(Items.COD));
        smokedCod.setModifiers(new QualityModifier());
        smokedCod.save(output);

        ArtisanRecipeBuilder smokedSalmon = new ArtisanRecipeBuilder(
                Items.COOKED_SALMON.getDefaultInstance(),
                FishSmokerRecipe::new,
                1,
                Ingredient.of(Items.SALMON)
        )
                .group("fish_smoker")
                .unlockedBy("has_salmon", has(Items.SALMON));
        smokedSalmon.setModifiers(
                new QualityModifier(),
                //twice as fast next to a campfire
                new ConditionalModifier(new MachineCondition.Builder().nearbyBlocks(List.of(new EntryOrTag.Tag<>(BlockTags.CAMPFIRES)), 3).build(), false,
                        List.of(new ProcessingTimeMultiplierModifier(0.5f)))
        );
        smokedSalmon.save(output);


        //dehydrator
        ArtisanRecipeBuilder dehydrator = new ArtisanRecipeBuilder(
                Items.HAY_BLOCK.getDefaultInstance(),
                DehydratorRecipe::new,
                8,
                Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS),
                Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS),
                Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS),
                Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS),
                Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS),
                Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS),
                Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS),
                Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS),
                Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS)
        )
                .group("dehydrator")
                .unlockedBy("has_seeds", has(ItemTags.VILLAGER_PLANTABLE_SEEDS));
        dehydrator.setModifiers(
                //pauses in the rain
                new ConditionalModifier(new MachineCondition.Builder().weather(MachineCondition.Weather.RAIN).build(), false,
                        List.of(new PauseModifier())),
                //4 times as fast in the badlands
                new ConditionalModifier(new MachineCondition.Builder().biomes(List.of(new EntryOrTag.Tag<>(BiomeTags.IS_BADLANDS))).build(), false,
                        List.of(new ProcessingTimeMultiplierModifier(0.25f)))
        );
        dehydrator.save(output);

        //dehydrator upgraded
        ArtisanRecipeBuilder dehydratorUpgraded = new ArtisanRecipeBuilder(
                List.of(
                        new ChancedStack(new MaybeStack(Items.HAY_BLOCK)),
                        new ChancedStack(new MaybeStack(Items.HAY_BLOCK))
                ),
                DehydratorRecipe::new,
                8,
                List.of(Ingredient.of(ArtisanItems.CORDYCEP)),
                Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS),
                Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS),
                Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS),
                Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS),
                Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS),
                Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS),
                Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS),
                Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS),
                Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS)
        )
                .group("dehydrator")
                .unlockedBy("has_seeds", has(ItemTags.VILLAGER_PLANTABLE_SEEDS));
        dehydratorUpgraded.setModifiers(
                new RefundInputsModifier(0.1f, Optional.empty())
        );
        dehydratorUpgraded.save(output, "upgraded");

        //mayonnaise machine
        ItemStack mayo = Items.MILK_BUCKET.getDefaultInstance();
        mayo.set(DataComponents.ITEM_NAME, Component.translatableWithFallback("item.artisan_machines.mayo_for_real", "Mayo (for real)"));
        ArtisanRecipeBuilder mayoRecipe = new ArtisanRecipeBuilder(
                mayo,
                MayonnaiseMachineRecipe::new,
                4,
                Ingredient.of(Items.EGG)
        )
                .group("mayonnaise_machine")
                .unlockedBy("has_egg", has(Items.EGG));
        mayoRecipe.setModifiers(
                new LootTableModifier(BuiltInLootTables.VILLAGE_BUTCHER, 0.1f)
        );
        mayoRecipe.save(output);

        //preserves jar
        ArtisanRecipeBuilder preservesJar = new ArtisanRecipeBuilder(
                Items.SEA_PICKLE.getDefaultInstance(),
                PreservesJarRecipe::new,
                2,
                List.of(),
                Ingredient.of(Items.CACTUS),
                Ingredient.of(Items.CACTUS),
                Ingredient.of(Items.CACTUS),
                Ingredient.of(Items.CACTUS)
        )
                .group("preserves_jar")
                .unlockedBy("has_cactus", has(Items.CACTUS));
        preservesJar.setModifiers(
                new TransmuteOutputModifier(new TransmuteOutputModifier.TransmuteOutput(Ingredient.of(Items.SEA_PICKLE), new MaybeStack(Items.SLIME_BALL), 0.1f))
        );
        preservesJar.save(output);

        //preserves jar - Upgraded
        new ArtisanRecipeBuilder(
                Items.SEA_PICKLE.getDefaultInstance(),
                PreservesJarRecipe::new,
                2,
                List.of(Ingredient.of(ArtisanItems.STONE_HAND)),
                Ingredient.of(Items.CACTUS),
                Ingredient.of(Items.CACTUS)
        )
                .group("preserves_jar")
                .unlockedBy("has_cactus", has(Items.CACTUS))
                .save(output, "upgraded");

        //seed maker
        ItemStack wheatSeeds = Items.WHEAT_SEEDS.getDefaultInstance();
        wheatSeeds.setCount(10);
        ArtisanRecipeBuilder seedMaker = new ArtisanRecipeBuilder(
                wheatSeeds,
                SeedMakerRecipe::new,
                2,
                Ingredient.of(Items.SHORT_GRASS),
                Ingredient.of(Items.SHORT_GRASS),
                Ingredient.of(Items.SHORT_GRASS)
        )
                .group("seed_maker")
                .unlockedBy("has_grass", has(Items.SHORT_GRASS));
        seedMaker.setModifiers(
                new AddRandomToOutputModifier(List.of(), List.of(new EntryOrTag.Tag<>(ItemTags.VILLAGER_PLANTABLE_SEEDS)), 0.5f)
        );
        seedMaker.save(output);

        //recycling machine
        ArtisanRecipeBuilder recyclingMachine = new ArtisanRecipeBuilder(
                List.of(
                        //rarest tier first, each stops the rest on success
                        new ChancedStack(List.of(new MaybeStack(Items.DIAMOND)), 0.01f, true),
                        new ChancedStack(List.of(new MaybeStack(Items.RAW_IRON), new MaybeStack(Items.LAPIS_LAZULI)), 0.1f, true),
                        new ChancedStack(List.of(new MaybeStack(Items.RAW_COPPER)), 0.3f, true),
                        new ChancedStack(List.of(new MaybeStack(Items.COBBLESTONE), new MaybeStack(Items.DEEPSLATE)), 1, true)
                ),
                RecyclingMachineRecipe::new,
                2,
                Ingredient.of(ItemTags.STONE_CRAFTING_MATERIALS),
                Ingredient.of(ItemTags.STONE_CRAFTING_MATERIALS),
                Ingredient.of(ItemTags.STONE_CRAFTING_MATERIALS),
                Ingredient.of(ItemTags.STONE_CRAFTING_MATERIALS),
                Ingredient.of(ItemTags.STONE_CRAFTING_MATERIALS)
        )
                .group("recycling_machine")
                .unlockedBy("has_stone", has(Items.STONE));
        recyclingMachine.setModifiers(
                new RefundInputsModifier(0.2f, Optional.of(List.of(new EntryOrTag.Tag<>(ItemTags.STONE_CRAFTING_MATERIALS)))),
                new LootTableModifier(BuiltInLootTables.ABANDONED_MINESHAFT, 0.05f),
                //experience when recycling blackstone
                new ConditionalModifier(new MachineCondition.Builder().inputs(List.of(new EntryOrTag.Entry<>(Items.BLACKSTONE.builtInRegistryHolder().key()))).build(), false,
                        List.of(new ExperienceModifier(20, 1)))
        );
        recyclingMachine.save(output);

        //bait maker
        ArtisanRecipeBuilder baitMaker = new ArtisanRecipeBuilder(
                List.of(
                        new ChancedStack(new MaybeStack(Items.BONE, 3)),
                        new ChancedStack(List.of(new MaybeStack(Items.BONE_MEAL, 2), new MaybeStack(Items.STRING)), 0.5f, false)
                ),
                BaitMakerRecipe::new,
                2,
                Ingredient.of(Items.SALMON)
        )
                .group("bait_maker")
                .unlockedBy("has_salmon", has(Items.SALMON));
        baitMaker.setModifiers(
                //feathers when placed high up
                new ConditionalModifier(new MachineCondition.Builder().minY(100).build(), false,
                        List.of(new AddAllToOutputModifier(List.of(new MaybeStack(Items.FEATHER, 2)), List.of(), 1)))
        );
        baitMaker.save(output);

        //oil maker
        ItemStack oil = Items.HONEY_BOTTLE.getDefaultInstance();
        oil.set(DataComponents.ITEM_NAME, Component.translatableWithFallback("item.artisan_machines.sunflower_oil", "Sunflower Oil"));
        ArtisanRecipeBuilder oilMaker = new ArtisanRecipeBuilder(
                oil,
                OilMakerRecipe::new,
                2,
                Ingredient.of(Items.SUNFLOWER)
        )
                .group("oil_maker")
                .unlockedBy("has_sunflower", has(Items.SUNFLOWER));
        oilMaker.setModifiers(
                //keeps the sunflower's custom name
                new CopyComponentsModifier(List.of(DataComponents.CUSTOM_NAME), Optional.empty(), Optional.empty())
        );
        oilMaker.save(output);

        //espresso machine
        ItemStack espresso = Items.HONEY_BOTTLE.getDefaultInstance();
        espresso.set(DataComponents.ITEM_NAME, Component.translatableWithFallback("item.artisan_machines.espresso", "Espresso"));
        ArtisanRecipeBuilder espressoMachine = new ArtisanRecipeBuilder(
                espresso,
                EspressoMachineRecipe::new,
                4,
                Ingredient.of(Items.COCOA_BEANS)
        )
                .group("espresso_machine")
                .unlockedBy("has_cocoa_beans", has(Items.COCOA_BEANS));
        espressoMachine.setModifiers(
                //night brew
                new ConditionalModifier(new MachineCondition.Builder().time(MachineCondition.Time.NIGHT).build(), false,
                        List.of(new SetComponentsModifier(DataComponentPatch.builder()
                                .set(DataComponents.ITEM_NAME, Component.translatableWithFallback("item.artisan_machines.midnight_espresso", "Midnight Espresso"))
                                .set(DataComponents.RARITY, Rarity.EPIC)
                                .build(), 1, Optional.empty())))
        );
        espressoMachine.save(output);


    }
}
