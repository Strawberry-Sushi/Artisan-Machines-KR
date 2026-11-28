package com.wdiscute.artisan.machines.hopper;

import com.wdiscute.artisan.machines.AbstractMachineBlock;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.registry.ArtisanBlockEntities;
import com.wdiscute.artisan.registry.ArtisanDataAttachments;
import com.wdiscute.artisan.upgrades.AbstractUpgrade;
import com.wdiscute.utils.TickableBlockEntity;
import com.wdiscute.utils.ValueHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class HopperBlockEntity extends BlockEntity implements TickableBlockEntity, MenuProvider
{
    List<AbstractUpgrade> upgrades = List.of();
    public UUID player;
    int index = 0;

    public ItemStackHandler inventory = new ItemStackHandler(9)
    {
        @Override
        protected void onContentsChanged(int slot)
        {
            setChanged();
        }
    };

    public HopperBlockEntity(BlockPos blockPos, BlockState blockState)
    {
        super(ArtisanBlockEntities.HOPPER.get(), blockPos, blockState);
    }

    @Override
    public void tickServer(ServerLevel level, BlockPos pos, BlockState state)
    {
        TickableBlockEntity.super.tickServer(level, pos, state);

        index = (index + 1) % 243;

        BlockPos bp = pos.offset(index % 9 - 4, index / 81 - 1, index / 9 % 9 - 4);

        if (!level.isLoaded(bp)) return;

        BlockState bs = level.getBlockState(bp);
        if (!bs.getOptionalValue(AbstractMachineBlock.STATE).orElse(AbstractMachineBlock.State.IDLE).equals(AbstractMachineBlock.State.HARVESTABLE))
            return;
        if (!(level.getBlockEntity(bp) instanceof AbstractMachineBlockEntity adbe)) return;

        List<ItemStack> results = adbe.getHarvestResults();
        if (!canFit(results)) return;

        for (ItemStack stack : adbe.harvest(upgrades, results))
            ItemHandlerHelper.insertItemStacked(inventory, stack, false);
    }

    private boolean canFit(List<ItemStack> results)
    {
        ItemStackHandler copy = new ItemStackHandler(inventory.getSlots());

        for (int i = 0; i < inventory.getSlots(); i++)
            copy.setStackInSlot(i, inventory.getStackInSlot(i).copy());

        for (ItemStack stack : results)
            if (!ItemHandlerHelper.insertItemStacked(copy, stack.copy(), false).isEmpty())
                return false;

        return true;
    }

    @Override
    public Component getDisplayName()
    {
        return Component.translatable("block.artisan_machines.hopper");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int i, Inventory inventory, Player player)
    {
        return new HopperMenu(i, inventory, this);
    }

    public void refreshUpgrades(ServerLevel level)
    {
        if (player == null) return;

        Player owner = level.getPlayerByUUID(player);
        if (owner == null) return;

        upgrades = List.copyOf(owner.getData(ArtisanDataAttachments.UPGRADES));
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.saveAdditional(tag, registries);

        ValueHelper.store("player", UUIDUtil.CODEC, player, tag);
        ValueHelper.store("upgrades", AbstractUpgrade.CODEC.listOf(), upgrades, tag);
        tag.put("inventory", inventory.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.loadAdditional(tag, registries);

        player = ValueHelper.read("player", UUIDUtil.CODEC, tag).orElse(null);
        upgrades = ValueHelper.read("upgrades", AbstractUpgrade.CODEC.listOf(), tag).orElse(List.of());
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
    }
}
