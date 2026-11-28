package com.wdiscute.artisan.machines.hopper;

import com.wdiscute.artisan.ArtisanConfig;
import com.wdiscute.artisan.registry.ArtisanBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

public class MiniHopperBlockEntity extends HopperBlockEntity
{
    public MiniHopperBlockEntity(BlockPos blockPos, BlockState blockState)
    {
        super(ArtisanBlockEntities.MINI_HOPPER.get(), blockPos, blockState);
    }

    @Override
    public int getRangeX()
    {
        return ArtisanConfig.MINI_HOPPER_RANGE_X.get();
    }

    @Override
    public int getRangeY()
    {
        return ArtisanConfig.MINI_HOPPER_RANGE_Y.get();
    }

    @Override
    public int getRangeZ()
    {
        return ArtisanConfig.MINI_HOPPER_RANGE_Z.get();
    }

    @Override
    public Component getDisplayName()
    {
        return Component.translatable("block.artisan_machines.mini_hopper");
    }
}
