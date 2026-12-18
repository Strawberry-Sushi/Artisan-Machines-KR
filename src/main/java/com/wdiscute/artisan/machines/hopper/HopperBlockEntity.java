package com.wdiscute.artisan.machines.hopper;

import com.mojang.serialization.Codec;
import com.wdiscute.artisan.ArtisanConfig;
import com.wdiscute.artisan.machines.AbstractMachineBlock;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.modifiers.AbstractModifier;
import com.wdiscute.artisan.registry.ArtisanBlockEntities;
import com.wdiscute.artisan.registry.ArtisanDataAttachments;
import com.wdiscute.artisan.registry.ArtisanDataMaps;
import com.wdiscute.utils.TickableBlockEntity;
import com.wdiscute.utils.ValueHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class HopperBlockEntity extends BlockEntity implements TickableBlockEntity, MenuProvider
{
    List<AbstractModifier> modifiers = List.of();
    public UUID player;
    int index = 0;
    public int charges = 0;
    public int maxCharges = 0;

    public ItemStackHandler fuel = new ItemStackHandler(1)
    {
        @Override
        public boolean isItemValid(int slot, ItemStack stack)
        {
            return ArtisanDataMaps.getHopperCharges(stack) > 0;
        }

        @Override
        protected void onContentsChanged(int slot)
        {
            setChanged();
        }
    };

    public ItemStackHandler input = new ItemStackHandler(9)
    {
        @Override
        protected void onContentsChanged(int slot)
        {
            setChanged();
        }
    };

    public ItemStackHandler inventory = new ItemStackHandler(9)
    {
        @Override
        protected void onContentsChanged(int slot)
        {
            setChanged();
        }
    };

    IItemHandler inputHandler = insertOnly(input);
    IItemHandler fuelHandler = insertOnly(fuel);

    IItemHandler outputHandler = new IItemHandler()
    {
        @Override
        public int getSlots()
        {
            return inventory.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot)
        {
            return inventory.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate)
        {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate)
        {
            return inventory.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot)
        {
            return inventory.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack)
        {
            return false;
        }
    };

    public HopperBlockEntity(BlockPos blockPos, BlockState blockState)
    {
        super(ArtisanBlockEntities.HOPPER.get(), blockPos, blockState);
    }

    public HopperBlockEntity(BlockEntityType<?> type, BlockPos blockPos, BlockState blockState)
    {
        super(type, blockPos, blockState);
    }

    public int getRangeX()
    {
        return ArtisanConfig.HOPPER_RANGE_X.get();
    }

    public int getRangeY()
    {
        return ArtisanConfig.HOPPER_RANGE_Y.get();
    }

    public int getRangeZ()
    {
        return ArtisanConfig.HOPPER_RANGE_Z.get();
    }

    private static IItemHandler insertOnly(ItemStackHandler handler)
    {
        return new IItemHandler()
        {
            @Override
            public int getSlots()
            {
                return handler.getSlots();
            }

            @Override
            public ItemStack getStackInSlot(int slot)
            {
                return handler.getStackInSlot(slot);
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate)
            {
                return handler.insertItem(slot, stack, simulate);
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate)
            {
                return ItemStack.EMPTY;
            }

            @Override
            public int getSlotLimit(int slot)
            {
                return handler.getSlotLimit(slot);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack)
            {
                return handler.isItemValid(slot, stack);
            }
        };
    }

    public @Nullable IItemHandler getItemHandler(@Nullable Direction side)
    {
        if (side == null) return null;
        if (side == Direction.UP) return inputHandler;
        if (side == Direction.DOWN) return outputHandler;
        return fuelHandler;
    }

    @Override
    public void tickServer(ServerLevel level, BlockPos pos, BlockState state)
    {
        TickableBlockEntity.super.tickServer(level, pos, state);

        int rangeX = getRangeX();
        int rangeY = getRangeY();
        int rangeZ = getRangeZ();
        int sizeX = rangeX * 2 + 1;
        int sizeZ = rangeZ * 2 + 1;

        index = (index + 1) % (sizeX * sizeZ * (rangeY * 2 + 1));

        BlockPos bp = pos.offset(index % sizeX - rangeX, index / (sizeX * sizeZ) - rangeY, index / sizeX % sizeZ - rangeZ);

        if (!hasCharge()) return;
        if (!level.isLoaded(bp)) return;

        if (!(level.getBlockEntity(bp) instanceof AbstractMachineBlockEntity adbe)) return;

        AbstractMachineBlock.State machineState = level.getBlockState(bp).getOptionalValue(AbstractMachineBlock.STATE).orElse(AbstractMachineBlock.State.WORKING);

        if (machineState.equals(AbstractMachineBlock.State.WORKING)) return;

        refreshModifiers(level);

        if (machineState.equals(AbstractMachineBlock.State.IDLE))
            insert(level, bp, adbe);

        if (machineState.equals(AbstractMachineBlock.State.HARVESTABLE))
            harvest(adbe);
    }

    private void insert(ServerLevel level, BlockPos bp, AbstractMachineBlockEntity adbe)
    {
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < input.getSlots(); i++)
            stacks.add(input.getStackInSlot(i));

        for (ItemStack stack : stacks)
        {
            if (stack.isEmpty()) continue;

            if (adbe.tryStartRecipe(stack, stacks, true))
            {
                level.playSound(null, bp, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS);
                useCharge(adbe);
                return;
            }
        }
    }

    private void harvest(AbstractMachineBlockEntity adbe)
    {
        List<ItemStack> results = adbe.getHarvestResults(modifiers);
        if (!canFit(results)) return;

        for (ItemStack stack : adbe.harvest(modifiers, results))
            ItemHandlerHelper.insertItemStacked(inventory, stack, false);

        useCharge(adbe);
    }

    private boolean hasCharge()
    {
        return charges > 0 || ArtisanDataMaps.getHopperCharges(fuel.getStackInSlot(0)) > 0;
    }

    private void useCharge(AbstractMachineBlockEntity adbe)
    {
        if (modifiers.stream().anyMatch(o -> !o.shouldConsumeHopperFuel(this, adbe))) return;

        if (charges <= 0)
        {
            charges = ArtisanDataMaps.getHopperCharges(fuel.getStackInSlot(0));
            maxCharges = charges;
            fuel.extractItem(0, 1, false);
        }

        charges--;
        setChanged();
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

    public void refreshModifiers(ServerLevel level)
    {
        if (player == null) return;

        Player owner = level.getPlayerByUUID(player);
        if (owner == null) return;

        modifiers = List.copyOf(owner.getData(ArtisanDataAttachments.MODIFIERS));
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.saveAdditional(tag, registries);

        ValueHelper.store("player", UUIDUtil.CODEC, player, tag);
        ValueHelper.store("modifiers", AbstractModifier.CODEC.listOf(), modifiers, tag, registries);
        ValueHelper.store("charges", Codec.INT, charges, tag);
        ValueHelper.store("max_charges", Codec.INT, maxCharges, tag);
        tag.put("fuel", fuel.serializeNBT(registries));
        tag.put("input", input.serializeNBT(registries));
        tag.put("inventory", inventory.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.loadAdditional(tag, registries);

        player = ValueHelper.read("player", UUIDUtil.CODEC, tag).orElse(null);
        modifiers = ValueHelper.read("modifiers", AbstractModifier.CODEC.listOf(), tag, registries).orElse(List.of());
        charges = ValueHelper.read("charges", Codec.INT, tag).orElse(0);
        maxCharges = ValueHelper.read("max_charges", Codec.INT, tag).orElse(0);
        fuel.deserializeNBT(registries, tag.getCompound("fuel"));
        input.deserializeNBT(registries, tag.getCompound("input"));
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
    }
}
