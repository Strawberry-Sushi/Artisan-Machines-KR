package com.wdiscute.artisan.event;

import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.recipe.AbstractArtisanRecipe;
import com.wdiscute.artisan.upgrades.AbstractUpgrade;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

import java.util.List;

public abstract class MachineEvent extends Event
{
    public final AbstractMachineBlockEntity machine;

    public MachineEvent(AbstractMachineBlockEntity machine)
    {
        this.machine = machine;
    }

    public static class StartRecipe extends MachineEvent implements ICancellableEvent
    {
        public final AbstractArtisanRecipe recipe;
        public List<ChancedStack> results;
        public int processingHours;
        public List<AbstractUpgrade> upgrades;

        public StartRecipe(AbstractMachineBlockEntity machine, AbstractArtisanRecipe recipe)
        {
            super(machine);
            this.recipe = recipe;
            this.results = recipe.getResult();
            this.processingHours = recipe.getHours();
            this.upgrades = recipe.upgrades;
        }
    }

    public static class Finished extends MachineEvent
    {
        public Finished(AbstractMachineBlockEntity machine)
        {
            super(machine);
        }
    }

    public static class HarvestResults extends MachineEvent
    {
        public final List<AbstractUpgrade> playerUpgrades;
        public List<ItemStack> results;

        public HarvestResults(AbstractMachineBlockEntity machine, List<AbstractUpgrade> playerUpgrades, List<ItemStack> results)
        {
            super(machine);
            this.playerUpgrades = playerUpgrades;
            this.results = results;
        }
    }

    public static class Harvested extends MachineEvent
    {
        public final List<AbstractUpgrade> playerUpgrades;
        public final List<ItemStack> results;

        public Harvested(AbstractMachineBlockEntity machine, List<AbstractUpgrade> playerUpgrades, List<ItemStack> results)
        {
            super(machine);
            this.playerUpgrades = playerUpgrades;
            this.results = results;
        }
    }
}
