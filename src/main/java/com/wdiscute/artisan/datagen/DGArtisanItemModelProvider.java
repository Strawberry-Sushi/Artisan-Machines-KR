package com.wdiscute.artisan.datagen;

import com.wdiscute.artisan.Artisan;
import com.wdiscute.artisan.machines.AbstractMachineBlock;
import com.wdiscute.artisan.registry.ArtisanBlocks;
import com.wdiscute.artisan.registry.ArtisanItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

public class DGArtisanItemModelProvider extends ItemModelProvider
{
    public DGArtisanItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper)
    {
        super(output, Artisan.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels()
    {
        //make item model that just links to base block model
        ArtisanBlocks.BLOCKS.getEntries().stream().filter(o -> o.get() instanceof AbstractMachineBlock && o != ArtisanBlocks.TAPPER && o != ArtisanBlocks.MUSHROOM_LOG).forEach(
                o -> withExistingParent(BuiltInRegistries.BLOCK.getKey(o.get()).toString(),
                        Artisan.rl("block/" + BuiltInRegistries.BLOCK.getKey(o.get()).getPath() + "_working")

                ));

        getBuilder(ArtisanBlocks.HOPPER.getId().toString()).parent(new ModelFile.UncheckedModelFile(Artisan.rl("block/hopper")));
        getBuilder(ArtisanBlocks.MINI_HOPPER.getId().toString()).parent(new ModelFile.UncheckedModelFile(Artisan.rl("block/mini_hopper")));
        getBuilder(ArtisanBlocks.TAPPER.getId().toString()).parent(new ModelFile.UncheckedModelFile(Artisan.rl("block/tapper")));
        getBuilder(ArtisanBlocks.MUSHROOM_LOG.getId().toString()).parent(new ModelFile.UncheckedModelFile(Artisan.rl("block/mushroom_log_idle")));

        ArtisanItems.UPGRADES.getEntries().forEach(this::simpleItem);

    }

    private ItemModelBuilder simpleItem(DeferredHolder<Item, ? extends Item> item)
    {
        return withExistingParent(item.getId().getPath(), mcLoc("item/generated")).texture("layer0", modLoc("item/" + item.getId().getPath()));
    }
}
