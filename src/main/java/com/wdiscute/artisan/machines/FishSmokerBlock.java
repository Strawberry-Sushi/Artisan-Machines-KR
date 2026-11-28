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

public class FishSmokerBlock extends AbstractTallMachineBlock
{
    public FishSmokerBlock(Properties p)
    {
        super(p
                .destroyTime(2)
                .sound(SoundType.WOOD)
        );
    }

    private static final VoxelShape SHAPE_LOWER_NS = Block.box(1.0, 0.0, 4.0, 15.0, 16.0, 12.0);
    private static final VoxelShape SHAPE_UPPER_NS = Block.box(1.0, 0.0, 4.0, 15.0, 12.0, 12.0);
    private static final VoxelShape SHAPE_LOWER_EW = Block.box(4.0, 0.0, 1.0, 12.0, 16.0, 15.0);
    private static final VoxelShape SHAPE_UPPER_EW = Block.box(4.0, 0.0, 1.0, 12.0, 12.0, 15.0);

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        boolean upper = isUpper(state);

        return switch (state.getValue(FACING))
        {
            case EAST, WEST -> upper ? SHAPE_UPPER_EW : SHAPE_LOWER_EW;
            default -> upper ? SHAPE_UPPER_NS : SHAPE_LOWER_NS;
        };
    }


    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState)
    {
        if (isUpper(blockState))
            return null;
        return ArtisanBlockEntities.FISH_SMOKER.get().create(blockPos, blockState);
    }
}
