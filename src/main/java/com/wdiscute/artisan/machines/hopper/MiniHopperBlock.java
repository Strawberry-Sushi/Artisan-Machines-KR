package com.wdiscute.artisan.machines.hopper;

import com.wdiscute.artisan.registry.ArtisanBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class MiniHopperBlock extends HopperBlock
{
    public MiniHopperBlock(Properties properties)
    {
        super(properties);
    }

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(4.0, 0.0, 4.0, 12.0, 12.0, 12.0),
            Block.box(0.0, 4.0, 6.0, 4.0, 8.0, 10.0),
            Block.box(6.0, 4.0, 0.0, 10.0, 8.0, 4.0),
            Block.box(12.0, 4.0, 6.0, 16.0, 8.0, 10.0),
            Block.box(6.0, 4.0, 12.0, 10.0, 8.0, 16.0),
            Block.box(1.0, 12.0, 1.0, 15.0, 16.0, 15.0)
    );

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return SHAPE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return ArtisanBlockEntities.MINI_HOPPER.get().create(pos, state);
    }
}
