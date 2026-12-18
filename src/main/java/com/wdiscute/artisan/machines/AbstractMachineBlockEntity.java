package com.wdiscute.artisan.machines;

import com.mojang.serialization.Codec;
import com.wdiscute.artisan.ArtisanConfig;
import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.event.MachineEvent;
import com.wdiscute.artisan.modifiers.AbstractModifier;
import com.wdiscute.artisan.recipe.AbstractArtisanRecipe;
import com.wdiscute.artisan.recipe.ArtisanRecipes;
import com.wdiscute.artisan.registry.ArtisanDataMaps;
import com.wdiscute.artisan.upgrades.MachineUpgrade;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.ValueHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractMachineBlockEntity extends BlockEntity
{
    public int tickOffset = -1;
    public long lastTickHour = -1;
    public int hoursRemaining = -1;
    public int totalHours = -1;

    public List<MaybeStack> upgrades = new ArrayList<>();
    public List<MaybeStack> items = new ArrayList<>();
    public List<ChancedStack> recipeResult = List.of();
    public List<AbstractModifier> recipeModifiers = List.of();

    public AbstractMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState)
    {
        super(type, pos, blockState);
    }

    public boolean isWorking()
    {
        BlockState blockState = getBlockState();
        return blockState.getOptionalValue(AbstractMachineBlock.STATE)
                .orElse(AbstractMachineBlock.State.IDLE).equals(AbstractMachineBlock.State.WORKING);
    }

    public int getHoursRemaining()
    {
        return hoursRemaining;
    }

    public boolean shouldTickNonWorking()
    {
        return false;
    }

    public void putItem(ItemStack itemStack)
    {
        items.add(new MaybeStack(itemStack.copyWithCount(1)));
        sync();
    }

    public void putUpgrade(ItemStack itemStack, MachineUpgrade machineUpgrade)
    {
        upgrades.add(new MaybeStack(itemStack.copyWithCount(1)));
        invalidateModifierCache();
        machineUpgrade.modifiers().forEach(o -> o.onAdd(this));
        level.setBlockAndUpdate(worldPosition, getBlockState().setValue(AbstractMachineBlock.UPGRADED, true));
        sync();
    }


    private @Nullable List<AbstractModifier> modifiersCache;

    public void invalidateModifierCache() { modifiersCache = null; }

    public List<AbstractModifier> getModifiers()
    {
        if (modifiersCache == null)
        {
            List<AbstractModifier> list = new ArrayList<>(recipeModifiers);
            list.addAll(ArtisanDataMaps.getOrDefault(this).baseModifiers());
            for (MaybeStack stack : upgrades)
                list.addAll(ArtisanDataMaps.getOrDefault(stack.toStack()).modifiers());
            modifiersCache = List.copyOf(list);
        }
        return modifiersCache;
    }

    public List<ItemStack> getHarvestResults(List<AbstractModifier> playerModifiers)
    {
        List<ItemStack> results = ChancedStack.roll(recipeResult, level.getRandom());

        for (AbstractModifier modifier : getModifiers())
            results = modifier.modifyHarvestResult(this, results);

        for (AbstractModifier modifier : playerModifiers)
            results = modifier.modifyHarvestResult(this, results);

        return NeoForge.EVENT_BUS.post(new MachineEvent.HarvestResults(this, playerModifiers, results)).results;
    }

    public List<ItemStack> harvest(List<AbstractModifier> playerModifiers)
    {
        return harvest(playerModifiers, getHarvestResults(playerModifiers));
    }

    public List<ItemStack> harvest(List<AbstractModifier> playerModifiers, List<ItemStack> results)
    {
        getModifiers().forEach(o -> o.onHarvest(this));
        playerModifiers.forEach(o -> o.onHarvest(this));

        List<AbstractModifier> finishedRecipeModifiers = recipeModifiers;

        items.clear();
        recipeResult = List.of();
        recipeModifiers = List.of();
        invalidateModifierCache();

        hoursRemaining = -1;
        totalHours = -1;

        //set back to idle
        level.setBlockAndUpdate(worldPosition, getBlockState().setValue(AbstractMachineBlock.STATE, AbstractMachineBlock.State.IDLE));
        getModifiers().forEach(o -> o.onFinishedHarvest(this));
        finishedRecipeModifiers.forEach(o -> o.onFinishedHarvest(this));
        sync();

        NeoForge.EVENT_BUS.post(new MachineEvent.Harvested(this, playerModifiers, results));

        return results;
    }

    public boolean tryStartRecipe(ItemStack stack, List<ItemStack> inventory, boolean consume)
    {
        var recipesUsingItem = ArtisanRecipes.getAll(level, getRecipeType())
                .stream()
                .filter(recipe -> recipe.ingredients.stream().anyMatch(o -> o.test(stack)))
                .toList();

        for (AbstractArtisanRecipe recipe : recipesUsingItem)
        {
            if (!recipe.upgradesMatches(upgrades.stream().map(MaybeStack::toStack).toList())) continue;

            int[] toConsume = AbstractMachineBlock.matchIngredients(recipe.ingredients, inventory);
            if (toConsume == null) continue;

            if (level.isClientSide) return true;

            if (!startRecipe(recipe)) continue;

            if (consume)
            {
                for (int s = 0; s < toConsume.length; s++)
                {
                    int amount = toConsume[s];
                    if (amount <= 0) continue;

                    ItemStack stackToStore = inventory.get(s);
                    putItem(stackToStore.copyWithCount(amount));
                    stackToStore.shrink(amount);
                }
            }

            return true;
        }

        return false;
    }

    public boolean startRecipe(AbstractArtisanRecipe recipe)
    {
        MachineEvent.StartRecipe event = NeoForge.EVENT_BUS.post(new MachineEvent.StartRecipe(this, recipe));
        if (event.isCanceled()) return false;

        recipeModifiers = event.modifiers;
        invalidateModifierCache();

        //+1 as a recipe put 1 second before daily reset shouldn't be finished
        if (startWorking(recipe, event.results, event.processingHours + 1)) return true;

        //a modifier stopped the recipe
        recipeModifiers = List.of();
        invalidateModifierCache();
        return false;
    }

    public boolean startWorking(@Nullable AbstractArtisanRecipe recipe, List<ChancedStack> output, int hours)
    {
        for (AbstractModifier modifier : getModifiers())
            if (!modifier.canStartRecipe(recipe, this)) return false;

        recipeResult = output;
        hoursRemaining = hours;
        lastTickHour = -1;
        level.setBlockAndUpdate(worldPosition, getBlockState().setValue(AbstractMachineBlock.STATE, AbstractMachineBlock.State.WORKING));
        getModifiers().forEach(o -> o.onRecipeStarted(recipe, this));
        totalHours = hoursRemaining;

        sync();
        return true;
    }

    public boolean shouldTickWhenIdle()
    {
        if (shouldTickNonWorking()) return true;
        return getModifiers().stream().anyMatch(o -> o.shouldTickWhenIdle(this));
    }

    public int getComparatorSignal()
    {
        AbstractMachineBlock.State state = getBlockState().getOptionalValue(AbstractMachineBlock.STATE).orElse(AbstractMachineBlock.State.IDLE);

        //finished
        if (state.equals(AbstractMachineBlock.State.HARVESTABLE)) return 15;

        //idle
        if (!state.equals(AbstractMachineBlock.State.WORKING)) return 0;

        //just started
        if (totalHours <= 1) return 1;

        //1 just started, 14 about to finish
        int hoursDone = totalHours - hoursRemaining;
        return Mth.clamp(1 + hoursDone * 13 / (totalHours - 1), 1, 14);
    }

    public void sync()
    {
        setChanged();
        if (level != null)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }

    public List<MaybeStack> getItems()
    {
        return items;
    }

    public List<ChancedStack> getResultItem()
    {
        return recipeResult;
    }

    public abstract RecipeType<? extends AbstractArtisanRecipe> getRecipeType();

    /**
     * ticks with an offset based on the tick delay config - does NOT tick every tick
     */
    public void tick()
    {
        getModifiers().forEach(o -> o.onTick(this));
    }

    /**
     * ticks hourly, adds one to last tick hour so if the machine was unloaded all days are ticked
     */
    public void hourlyTick(long hour, BlockState state)
    {
        if (lastTickHour == -1)
            lastTickHour = hour;
        else
            lastTickHour++;

        getModifiers().forEach(o -> o.onHourlyTick(this, lastTickHour));

        //if working and no modifier pauses it
        if (state.getValue(AbstractMachineBlock.STATE).equals(AbstractMachineBlock.State.WORKING) && getModifiers().stream().allMatch(o -> o.shouldProgress(this)))
        {
            hoursRemaining--;
            level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
        }

        //if recipe finished
        if (state.getValue(AbstractMachineBlock.STATE).equals(AbstractMachineBlock.State.WORKING) && hoursRemaining <= 0)
        {
            if (level instanceof ServerLevel sl)
            {
                BlockPos pos = getBlockPos();
                sl.sendParticles(ParticleTypes.ASH, pos.getX() + 0.5f, pos.getY(), pos.getZ() + 0.5f,
                        20, 0.3f, 1, 0.3f, 0);
            }

            level.setBlockAndUpdate(worldPosition, state.setValue(AbstractMachineBlock.STATE, AbstractMachineBlock.State.HARVESTABLE));
            NeoForge.EVENT_BUS.post(new MachineEvent.Finished(this));
        }

        sync();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.saveAdditional(tag, registries);
        ValueHelper.store("last_tick_hour", Codec.LONG, lastTickHour, tag);
        ValueHelper.store("hours_remaining", Codec.INT, hoursRemaining, tag);
        ValueHelper.store("total_hours", Codec.INT, totalHours, tag);

        ValueHelper.store("upgrades", MaybeStack.CODEC.listOf(), upgrades, tag);
        ValueHelper.store("items", MaybeStack.CODEC.listOf(), items, tag);
        ValueHelper.store("result", ChancedStack.CODEC.listOf(), recipeResult, tag);
        ValueHelper.store("recipe_modifiers", AbstractModifier.CODEC.listOf(), recipeModifiers, tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.loadAdditional(tag, registries);
        lastTickHour =  ValueHelper.read("last_tick_hour", Codec.LONG, tag).orElse(-1L);
        hoursRemaining = ValueHelper.read("hours_remaining", Codec.INT, tag).orElse(-1);
        totalHours = ValueHelper.read("total_hours", Codec.INT, tag).orElse(-1);

        upgrades = new ArrayList<>(ValueHelper.read("upgrades", MaybeStack.CODEC.listOf(), tag).orElse(List.of()));
        invalidateModifierCache();
        items = new ArrayList<>(ValueHelper.read("items", MaybeStack.CODEC.listOf(), tag).orElse(List.of()));
        recipeResult = new ArrayList<>(ValueHelper.read("result", ChancedStack.CODEC.listOf(), tag).orElse(List.of()));
        recipeModifiers = ValueHelper.read("recipe_modifiers", AbstractModifier.CODEC.listOf(), tag, registries).orElse(List.of());
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        return saveWithoutMetadata(registries);
    }

    private int getTickOffset(Level level)
    {
        if (tickOffset != -1) return tickOffset;
        tickOffset = level.getRandom().nextInt(ArtisanConfig.TICK_DELAY.get());
        return tickOffset;
    }

    public static <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l)
    {
        //don't tick on client
        if (l.isClientSide) return null;

        return (level, pos, state, blockEntity) ->
        {
            AbstractMachineBlockEntity adbe = ((AbstractMachineBlockEntity) blockEntity);

            //only tick for working machines
            if (state.getValue(AbstractMachineBlock.STATE).equals(AbstractMachineBlock.State.WORKING) || adbe.shouldTickWhenIdle())
            {
                //tick with offset
                int tickOffset = adbe.getTickOffset(level);
                if ((level.getDayTime() + tickOffset) % ArtisanConfig.TICK_DELAY.get() == 0)
                    adbe.tick();

                //daily tick
                long hour = (level.getDayTime() + tickOffset) / 1000;

                if (adbe.lastTickHour > hour)
                    adbe.lastTickHour = hour;

                if (adbe.lastTickHour < hour)
                    adbe.hourlyTick(hour, state);
            }
        };
    }
}
