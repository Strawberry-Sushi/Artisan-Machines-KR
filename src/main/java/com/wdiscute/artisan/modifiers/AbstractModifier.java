package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.wdiscute.artisan.Artisan;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.machines.hopper.HopperBlockEntity;
import com.wdiscute.artisan.recipe.AbstractArtisanRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;

import javax.annotation.Nullable;
import java.util.List;

public abstract class AbstractModifier
{
    public static final Codec<AbstractModifier> CODEC = ResourceLocation.CODEC
            .dispatch(mod -> mod.getRegistryHolderOrThrow().getId(),
                    rl -> Artisan.MODIFIER_REGISTRY.get(rl).getCodecOrThrow());

    public abstract MapCodec<? extends AbstractModifier> codec();

    public abstract DeferredHolder<AbstractModifier, ? extends AbstractModifier> getRegistryHolder();

    public DeferredHolder<AbstractModifier, ? extends AbstractModifier> getRegistryHolderOrThrow()
    {
        var holder = getRegistryHolder();
        if (holder == null)
        {
            throw new IllegalStateException("Modifier " + this + " does not have a registry holder!");
        }

        return holder;
    }

    public MapCodec<? extends AbstractModifier> getCodecOrThrow()
    {
        var codec = codec();
        if (codec == null)
        {
            throw new IllegalStateException("Modifier " + this + " does not have a codec!");
        }
        return codec;
    }

    public void onHarvest(AbstractMachineBlockEntity machine)
    {
    }

    /**
     * ticks hourly when working, or when blockEntity overrides shouldTickNonWorking()
     */
    public void onHourlyTick(AbstractMachineBlockEntity machine, long hour)
    {
    }

    /**
     * ticks with an offset based on the tick delay config - does NOT tick every tick
     */
    public void onTick(AbstractMachineBlockEntity machine)
    {
    }

    public void onFinishedHarvest(AbstractMachineBlockEntity machine)
    {
    }

    public List<ItemStack> modifyHarvestResult(AbstractMachineBlockEntity machine, List<ItemStack> results)
    {
        return results;
    }

    public void onAdd(AbstractMachineBlockEntity abstractMachineBlockEntity)
    {

    }

    public void onRecipeStarted(@Nullable AbstractArtisanRecipe recipe, AbstractMachineBlockEntity machine)
    {

    }

    public boolean shouldConsumeHopperFuel(HopperBlockEntity hopper, AbstractMachineBlockEntity machine)
    {
        return true;
    }

    public boolean shouldTickWhenIdle(AbstractMachineBlockEntity machine)
    {
        return false;
    }

    public boolean canStartRecipe(@Nullable AbstractArtisanRecipe recipe, AbstractMachineBlockEntity machine)
    {
        return true;
    }

    public boolean shouldProgress(AbstractMachineBlockEntity machine)
    {
        return true;
    }
}
