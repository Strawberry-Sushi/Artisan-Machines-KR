package com.wdiscute.artisan.machines;

import com.wdiscute.artisan.registry.ArtisanBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class MushroomLogBlock extends AbstractMachineBlock
{
    public MushroomLogBlock(Properties p)
    {
        super(p
                .destroyTime(2)
                .sound(SoundType.WOOD)
        );
    }

    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 13.0, 16.0);

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return SHAPE;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack)
    {
        super.setPlacedBy(level, pos, state, placer, stack);

        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MushroomLogBlockEntity mlbe)
            mlbe.startCycle();
    }

    @Override
    public void displayTimeRemainingClientMessage(Player player, AbstractMachineBlockEntity adbe)
    {
        int days = adbe.getHoursRemaining() / 24;
        int hours = adbe.getHoursRemaining() % 24;

        MutableComponent comp;

        if (days > 0)
        {
            if (hours != 0)
                comp = Component.translatable("jemi.processing_time.days_hours", days, hours);
            else
                comp = Component.translatable(days == 1 ? "jemi.processing_time.day" : "jemi.processing_time.days", days);
        }
        else
        {
            comp = Component.translatable(hours == 1 ? "jemi.processing_time.hour" : "jemi.processing_time.hours", hours);
        }

        player.displayClientMessage(Component.translatable("block.artisan_machines.mushroom_log.time_left", comp), true);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState)
    {
        return ArtisanBlockEntities.MUSHROOM_LOG.get().create(blockPos, blockState);
    }
}
