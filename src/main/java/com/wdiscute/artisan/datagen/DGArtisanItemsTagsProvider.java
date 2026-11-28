package com.wdiscute.artisan.datagen;

import com.wdiscute.artisan.Artisan;
import com.wdiscute.artisan.ArtisanTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class DGArtisanItemsTagsProvider extends ItemTagsProvider
{
    public DGArtisanItemsTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                                      CompletableFuture<TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper)
    {
        super(output, lookupProvider, blockTags, Artisan.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider)
    {
        copy(ArtisanTags.MACHINES_BLOCKS, ArtisanTags.MACHINES);
    }
}
