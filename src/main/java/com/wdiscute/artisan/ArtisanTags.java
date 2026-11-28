package com.wdiscute.artisan;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ArtisanTags
{
    public static final TagKey<Block> MACHINES_BLOCKS = BlockTags.create(Artisan.rl("machines"));
    public static final TagKey<Item> MACHINES = ItemTags.create(Artisan.rl("machines"));
}
