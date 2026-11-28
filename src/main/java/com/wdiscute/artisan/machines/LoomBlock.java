package com.wdiscute.artisan.machines;

import com.wdiscute.artisan.registry.ArtisanBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class LoomBlock extends AbstractTallMachineBlock
{
    public LoomBlock(Properties p)
    {
        super(p
                .destroyTime(2)
                .sound(SoundType.WOOD)
        );
    }

    private static final VoxelShape SHAPE_LOWER_NORTH = Block.box(0.0, 0.0, 1.0, 16.0, 16.0, 16.0);
    private static final VoxelShape SHAPE_LOWER_SOUTH = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 15.0);
    private static final VoxelShape SHAPE_LOWER_EAST = Block.box(0.0, 0.0, 0.0, 15.0, 16.0, 16.0);
    private static final VoxelShape SHAPE_LOWER_WEST = Block.box(1.0, 0.0, 0.0, 16.0, 16.0, 16.0);
    private static final VoxelShape SHAPE_UPPER_NORTH = Block.box(0.0, 0.0, 8.0, 16.0, 10.0, 15.0);
    private static final VoxelShape SHAPE_UPPER_SOUTH = Block.box(0.0, 0.0, 1.0, 16.0, 10.0, 8.0);
    private static final VoxelShape SHAPE_UPPER_EAST = Block.box(1.0, 0.0, 0.0, 8.0, 10.0, 16.0);
    private static final VoxelShape SHAPE_UPPER_WEST = Block.box(8.0, 0.0, 0.0, 15.0, 10.0, 16.0);

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        boolean upper = isUpper(state);

        return switch (state.getValue(FACING))
        {
            case SOUTH -> upper ? SHAPE_UPPER_SOUTH : SHAPE_LOWER_SOUTH;
            case EAST -> upper ? SHAPE_UPPER_EAST : SHAPE_LOWER_EAST;
            case WEST -> upper ? SHAPE_UPPER_WEST : SHAPE_LOWER_WEST;
            default -> upper ? SHAPE_UPPER_NORTH : SHAPE_LOWER_NORTH;
        };
    }


    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState)
    {
        if (isUpper(blockState))
            return null;
        return ArtisanBlockEntities.LOOM.get().create(blockPos, blockState);
    }
}
