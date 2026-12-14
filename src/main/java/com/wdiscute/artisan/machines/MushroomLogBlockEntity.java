package com.wdiscute.artisan.machines;

import com.wdiscute.artisan.ArtisanConfig;
import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.recipe.AbstractArtisanRecipe;
import com.wdiscute.artisan.registry.ArtisanBlockEntities;
import com.wdiscute.artisan.registry.ArtisanDataMaps;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MushroomLogBlockEntity extends AbstractMachineBlockEntity
{
    public MushroomLogBlockEntity(BlockPos pos, BlockState blockState)
    {
        super(ArtisanBlockEntities.MUSHROOM_LOG.get(), pos, blockState);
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
            startCycle();
    }

    public void startCycle()
    {
        recipeResult = List.of();
        hoursRemaining = ArtisanConfig.MUSHROOM_LOG_HOURS.get() + 1;
        lastTickHour = -1;
        level.setBlockAndUpdate(worldPosition, getBlockState().setValue(AbstractMachineBlock.STATE, AbstractMachineBlock.State.WORKING));
        getUpgrades().forEach(o -> o.onRecipeStarted(null, this));

        sync();
    }

    @Override
    public void hourlyTick(long hour, BlockState state)
    {
        if (state.getValue(AbstractMachineBlock.STATE).equals(AbstractMachineBlock.State.WORKING) && hoursRemaining <= 1)
        {
            recipeResult = roll();
            if (recipeResult.isEmpty())
                hoursRemaining = ArtisanConfig.MUSHROOM_LOG_HOURS.get() + 1;
        }

        super.hourlyTick(hour, state);
    }

    public List<ChancedStack> roll()
    {
        int x = ArtisanConfig.MUSHROOM_LOG_RANGE_X.get();
        int y = ArtisanConfig.MUSHROOM_LOG_RANGE_Y.get();
        int z = ArtisanConfig.MUSHROOM_LOG_RANGE_Z.get();

        Map<Block, Integer> counts = new HashMap<>();
        Map<Block, Utils.Duo<ChancedStack, Integer>> data = new HashMap<>();

        for (BlockPos bp : BlockPos.betweenClosed(worldPosition.offset(-x, 0, -z), worldPosition.offset(x, y - 1, z)))
        {
            BlockState bs = level.getBlockState(bp);
            Utils.Duo<ChancedStack, Integer> duo = ArtisanDataMaps.getMushroomLog(bs);
            if (duo == null)
                continue;

            counts.merge(bs.getBlock(), 1, Integer::sum);
            data.put(bs.getBlock(), duo);
        }

        List<Block> blocks = new ArrayList<>(data.keySet());
        blocks.sort(Comparator.comparingInt((Block o) -> data.get(o).second()).reversed());

        List<ChancedStack> chancedStacks = new ArrayList<>();
        for (Block block : blocks)
        {
            ChancedStack chancedStack = data.get(block).first();
            //chance scales with block count
            chancedStacks.add(new ChancedStack(chancedStack.stacks(), chancedStack.chance() * counts.get(block), chancedStack.stopOnSuccess()));
        }

        return ChancedStack.roll(chancedStacks, level.getRandom()).stream().map(o -> new ChancedStack(new MaybeStack(o))).toList();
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
