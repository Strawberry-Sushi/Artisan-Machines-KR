package com.wdiscute.artisan.machines.hopper;

import com.wdiscute.artisan.registry.ArtisanBlockEntities;
import com.wdiscute.utils.TickableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class HopperBlock extends Block implements EntityBlock
{
    public HopperBlock(Properties properties)
    {
        super(properties
                .noOcclusion()
        );
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType)
    {
        return TickableBlockEntity.getTicketHelper(level);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity entity, ItemStack stack)
    {
        super.setPlacedBy(level, pos, state, entity, stack);

        if (level instanceof ServerLevel sl && entity instanceof Player player && level.getBlockEntity(pos) instanceof HopperBlockEntity hbe)
        {
            hbe.player = player.getUUID();
            hbe.refreshModifiers(sl);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult)
    {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof HopperBlockEntity hbe)
            player.openMenu(hbe, pos);

        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston)
    {
        if (state.is(newState.getBlock())) return;

        if (level.getBlockEntity(pos) instanceof HopperBlockEntity hbe)
        {
            List<ItemStack> stacks = new ArrayList<>();
            stacks.add(hbe.fuel.getStackInSlot(0));
            for (int i = 0; i < hbe.input.getSlots(); i++)
                stacks.add(hbe.input.getStackInSlot(i));
            for (int i = 0; i < hbe.inventory.getSlots(); i++)
                stacks.add(hbe.inventory.getStackInSlot(i));

            for (ItemStack stack : stacks)
            {
                if (stack.isEmpty()) continue;

                Vec3 vec3 = Vec3.atLowerCornerWithOffset(pos, 0.5, 0.5, 0.5).offsetRandom(level.random, 0.7F);
                ItemEntity itementity = new ItemEntity(level, vec3.x(), vec3.y(), vec3.z(), stack.copy());
                itementity.setDefaultPickUpDelay();
                level.addFreshEntity(itementity);
            }
        }

        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return ArtisanBlockEntities.HOPPER.get().create(pos, state);
    }
}
