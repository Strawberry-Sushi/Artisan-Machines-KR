package com.wdiscute.artisan.datagen;

import com.wdiscute.artisan.machines.AbstractTallMachineBlock;
import com.wdiscute.artisan.registry.ArtisanBlocks;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.Set;

public class DGArtisanBlockLootTableProvider extends BlockLootSubProvider
{
    protected DGArtisanBlockLootTableProvider(HolderLookup.Provider registries)
    {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate()
    {
        ArtisanBlocks.BLOCKS.getEntries().forEach(o ->
        {
            if (o.get() instanceof AbstractTallMachineBlock)
                add(o.get(), createSinglePropConditionTable(o.get(), AbstractTallMachineBlock.HALF, DoubleBlockHalf.LOWER));
            else
                dropSelf(o.get());
        });
    }

    @Override
    protected Iterable<Block> getKnownBlocks()
    {
        return ArtisanBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }
}
