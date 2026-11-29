package com.wdiscute.artisan.datagen;

import com.wdiscute.artisan.Artisan;
import com.wdiscute.artisan.ArtisanTags;
import com.wdiscute.artisan.machines.AbstractMachineBlock;
import com.wdiscute.artisan.registry.ArtisanBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class DGArtisanBlocksTagsProvider extends BlockTagsProvider
{
    public DGArtisanBlocksTagsProvider(PackOutput output,
                                       CompletableFuture<HolderLookup.Provider> lookupProvider,
                                       @Nullable ExistingFileHelper existingFileHelper)
    {
        super(output, lookupProvider, Artisan.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider)
    {
        for (DeferredHolder<Block, ? extends Block> entry : ArtisanBlocks.BLOCKS.getEntries())
            if (entry.value() instanceof AbstractMachineBlock)
                tag(ArtisanTags.MACHINES_BLOCKS).add(entry.value());

        for (DeferredHolder<Block, ? extends Block> entry : ArtisanBlocks.BLOCKS.getEntries())
            tag(entry.value().defaultBlockState().getSoundType() == SoundType.WOOD ? BlockTags.MINEABLE_WITH_AXE : BlockTags.MINEABLE_WITH_PICKAXE).add(entry.value());
    }
}
