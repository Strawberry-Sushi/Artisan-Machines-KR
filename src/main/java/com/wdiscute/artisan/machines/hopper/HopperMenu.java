package com.wdiscute.artisan.machines.hopper;

import com.wdiscute.artisan.registry.ArtisanBlocks;
import com.wdiscute.artisan.registry.ArtisanMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.SlotItemHandler;

public class HopperMenu extends AbstractContainerMenu
{
    public final HopperBlockEntity hbe;
    public final Level level;

    public HopperMenu(int containerId, Inventory inv, BlockEntity blockEntity)
    {
        super(ArtisanMenuTypes.HOPPER.get(), containerId);
        hbe = ((HopperBlockEntity) blockEntity);
        level = inv.player.level();

        for (int y = 0; y < 3; y++)
            for (int x = 0; x < 3; x++)
                addSlot(new SlotItemHandler(hbe.inventory, x + y * 3, 62 + x * 18, 17 + y * 18)
                {
                    @Override
                    public boolean mayPlace(ItemStack stack)
                    {
                        return false;
                    }
                });

        for (int y = 0; y < 3; y++)
            for (int x = 0; x < 9; x++)
                addSlot(new Slot(inv, x + y * 9 + 9, 8 + x * 18, 84 + y * 18));

        for (int x = 0; x < 9; x++)
            addSlot(new Slot(inv, x, 8 + x * 18, 142));
    }

    public HopperMenu(int containerId, Inventory inv, FriendlyByteBuf extraData)
    {
        this(containerId, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index)
    {
        Slot slot = slots.get(index);
        if (index >= 9 || !slot.hasItem()) return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (!moveItemStackTo(stack, 9, slots.size(), true)) return ItemStack.EMPTY;

        if (stack.isEmpty())
            slot.setByPlayer(ItemStack.EMPTY);
        else
            slot.setChanged();

        return copy;
    }

    @Override
    public boolean stillValid(Player player)
    {
        return stillValid(ContainerLevelAccess.create(level, hbe.getBlockPos()), player, ArtisanBlocks.HOPPER.get());
    }
}
