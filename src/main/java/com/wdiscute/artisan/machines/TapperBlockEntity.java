package com.wdiscute.artisan.machines;

import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.recipe.AbstractArtisanRecipe;
import com.wdiscute.artisan.registry.ArtisanBlockEntities;
import com.wdiscute.artisan.registry.ArtisanDataMaps;
import com.wdiscute.artisan.upgrades.AbstractUpgrade;
import com.wdiscute.utils.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class TapperBlockEntity extends AbstractMachineBlockEntity
{
    public TapperBlockEntity(BlockPos pos, BlockState blockState)
    {
        super(ArtisanBlockEntities.TAPPER.get(), pos, blockState);
    }

    @Override
    public boolean shouldTickNonWorking()
    {
        return true;
    }

    @Override
    public void tick()
    {
        super.tick();

        if (getBlockState().getOptionalValue(AbstractMachineBlock.STATE).orElse(AbstractMachineBlock.State.IDLE).equals(AbstractMachineBlock.State.IDLE))
            startTapping();
    }

    public void startTapping()
    {
        BlockPos bp = worldPosition.relative(getBlockState().getValue(AbstractMachineBlock.FACING).getOpposite());
        Utils.Duo<Integer, List<ChancedStack>> duo = ArtisanDataMaps.getTapper(level.getBlockState(bp));
        if (duo == null)
            return;

        recipeResult = duo.second();
        hoursRemaining = duo.first() + 1;
        lastTickHour = -1;
        level.setBlockAndUpdate(worldPosition, getBlockState().setValue(AbstractMachineBlock.STATE, AbstractMachineBlock.State.WORKING));
        getUpgrades().forEach(o -> o.onRecipeStarted(null, this));

        sync();
    }

    @Override
    public List<ItemStack> harvest(List<AbstractUpgrade> playerUpgrades, List<ItemStack> results)
    {
        List<ItemStack> list = super.harvest(playerUpgrades, results);
        startTapping();
        return list;
    }

    @Override
    public boolean tryStartRecipe(ItemStack stack, List<ItemStack> inventory, boolean consume)
    {
        return false;
    }

    @Override
    public RecipeType<? extends AbstractArtisanRecipe> getRecipeType()
    {
        return null;
    }
}
