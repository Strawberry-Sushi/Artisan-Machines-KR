package com.wdiscute.artisan.machines;

import com.wdiscute.artisan.registry.ArtisanBlockEntities;
import com.wdiscute.artisan.registry.ArtisanDataMaps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class TapperBlock extends AbstractMachineBlock
{
    public TapperBlock(Properties p)
    {
        super(p
                .destroyTime(1)
                .sound(SoundType.WOOD)
        );
    }

    private static final VoxelShape SHAPE_NORTH = Shapes.or(Block.box(3.0, 0.0, 6.0, 13.0, 11.0, 16.0), Block.box(6.0, 12.0, 12.0, 10.0, 16.0, 16.0));
    private static final VoxelShape SHAPE_SOUTH = Shapes.or(Block.box(3.0, 0.0, 0.0, 13.0, 11.0, 10.0), Block.box(6.0, 12.0, 0.0, 10.0, 16.0, 4.0));
    private static final VoxelShape SHAPE_EAST = Shapes.or(Block.box(0.0, 0.0, 3.0, 10.0, 11.0, 13.0), Block.box(0.0, 12.0, 6.0, 4.0, 16.0, 10.0));
    private static final VoxelShape SHAPE_WEST = Shapes.or(Block.box(6.0, 0.0, 3.0, 16.0, 11.0, 13.0), Block.box(12.0, 12.0, 6.0, 16.0, 16.0, 10.0));

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return switch (state.getValue(FACING))
        {
            case SOUTH -> SHAPE_SOUTH;
            case EAST -> SHAPE_EAST;
            case WEST -> SHAPE_WEST;
            default -> SHAPE_NORTH;
        };
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context)
    {
        Direction direction = context.getClickedFace();
        if (direction.getAxis().isVertical())
            return null;

        BlockState bs = this.defaultBlockState().setValue(FACING, direction);
        if (!bs.canSurvive(context.getLevel(), context.getClickedPos()))
            return null;

        return bs;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack)
    {
        super.setPlacedBy(level, pos, state, placer, stack);

        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TapperBlockEntity tbe)
            tbe.startTapping();
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos)
    {
        return ArtisanDataMaps.getTapper(level.getBlockState(pos.relative(state.getValue(FACING).getOpposite()))) != null;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos)
    {
        if (direction == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos))
            return Blocks.AIR.defaultBlockState();

        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState)
    {
        return ArtisanBlockEntities.TAPPER.get().create(blockPos, blockState);
    }
}
