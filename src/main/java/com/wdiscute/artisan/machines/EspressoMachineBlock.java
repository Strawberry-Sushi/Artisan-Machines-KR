package com.wdiscute.artisan.machines;

import com.wdiscute.artisan.registry.ArtisanBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class EspressoMachineBlock extends AbstractMachineBlock
{
    public EspressoMachineBlock(Properties p)
    {
        super(p
                .destroyTime(2)
                .sound(SoundType.METAL)
        );
    }

    private static final VoxelShape SHAPE_IDLE_NORTH = Shapes.or(
            Block.box(4.0, 11.0, 3.0, 12.0, 14.0, 14.0),
            Block.box(4.0, 0.0, 2.0, 12.0, 2.0, 14.0),
            Block.box(5.0, 2.0, 9.0, 11.0, 11.0, 14.0),
            Block.box(6.0, 8.0, 4.0, 10.0, 11.0, 8.0),
            Block.box(7.0, 8.0, 0.0, 9.0, 10.0, 4.0)
    );

    private static final VoxelShape SHAPE_NORTH = Shapes.or(
            SHAPE_IDLE_NORTH,
            Block.box(6.0, 2.0, 3.0, 10.0, 6.0, 7.0) 
    );

    private static final VoxelShape SHAPE_IDLE_EAST = Shapes.or(
            Block.box(2.0, 11.0, 4.0, 13.0, 14.0, 12.0),
            Block.box(2.0, 0.0, 4.0, 14.0, 2.0, 12.0),
            Block.box(2.0, 2.0, 5.0, 7.0, 11.0, 11.0),
            Block.box(8.0, 8.0, 6.0, 12.0, 11.0, 10.0),
            Block.box(12.0, 8.0, 7.0, 16.0, 10.0, 9.0)
    );

    private static final VoxelShape SHAPE_EAST = Shapes.or(
            SHAPE_IDLE_EAST,
            Block.box(9.0, 2.0, 6.0, 13.0, 6.0, 10.0)
    );

    private static final VoxelShape SHAPE_IDLE_SOUTH = Shapes.or(
            Block.box(4.0, 11.0, 2.0, 12.0, 14.0, 13.0),
            Block.box(4.0, 0.0, 2.0, 12.0, 2.0, 14.0),
            Block.box(5.0, 2.0, 2.0, 11.0, 11.0, 7.0),
            Block.box(6.0, 8.0, 8.0, 10.0, 11.0, 12.0),
            Block.box(7.0, 8.0, 12.0, 9.0, 10.0, 16.0)
    );

    private static final VoxelShape SHAPE_SOUTH = Shapes.or(
            SHAPE_IDLE_SOUTH,
            Block.box(6.0, 2.0, 9.0, 10.0, 6.0, 13.0)
    );

    private static final VoxelShape SHAPE_IDLE_WEST = Shapes.or(
            Block.box(3.0, 11.0, 4.0, 14.0, 14.0, 12.0),
            Block.box(2.0, 0.0, 4.0, 14.0, 2.0, 12.0),
            Block.box(9.0, 2.0, 5.0, 14.0, 11.0, 11.0),
            Block.box(4.0, 8.0, 6.0, 8.0, 11.0, 10.0),
            Block.box(0.0, 8.0, 7.0, 4.0, 10.0, 9.0)
    );

    private static final VoxelShape SHAPE_WEST = Shapes.or(
            SHAPE_IDLE_WEST,
            Block.box(3.0, 2.0, 6.0, 7.0, 6.0, 10.0)
    );

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        Direction dir = state.getOptionalValue(FACING).orElse(Direction.NORTH);
        boolean idle = state.getOptionalValue(STATE).orElse(State.IDLE).equals(State.IDLE);

        if (dir.equals(Direction.EAST))
            return idle ? SHAPE_IDLE_EAST : SHAPE_EAST;

        if (dir.equals(Direction.SOUTH))
            return idle ? SHAPE_IDLE_SOUTH : SHAPE_SOUTH;

        if (dir.equals(Direction.WEST))
            return idle ? SHAPE_IDLE_WEST : SHAPE_WEST;

        return idle ? SHAPE_IDLE_NORTH : SHAPE_NORTH;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState)
    {
        return ArtisanBlockEntities.ESPRESSO_MACHINE.get().create(blockPos, blockState);
    }
}
