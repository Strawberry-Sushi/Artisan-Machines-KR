package com.wdiscute.artisan;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.wdiscute.artisan.machines.AbstractMachineBlock;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.modifiers.AbstractModifier;
import com.wdiscute.artisan.recipe.AbstractArtisanRecipe;
import com.wdiscute.artisan.recipe.ArtisanRecipes;
import com.wdiscute.artisan.registry.ArtisanDataAttachments;
import com.wdiscute.artisan.registry.ArtisanDataMaps;
import com.wdiscute.artisan.upgrades.MachineSettings;
import com.wdiscute.artisan.upgrades.MachineUpgrade;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Static helpers for mods and scripts that work with Artisan Machines.
 * Call anything that changes a machine or a player on the server.
 */
public interface ArtisanMachinesAPI
{
    //
    //        ,--.                                                              ,--. ,--.  ,---. ,--.
    // ,---.  |  |  ,--,--. ,--. ,--.  ,---.  ,--.--.     ,--,--,--.  ,---.   ,-|  | `--' /  .-' `--'  ,---.  ,--.--.  ,---.
    //| .-. | |  | ' ,-.  |  \  '  /  | .-. : |  .--'     |        | | .-. | ' .-. | ,--. |  `-, ,--. | .-. : |  .--' (  .-'
    //| '-' ' |  | \ '-'  |   \   '   \   --. |  |        |  |  |  | ' '-' ' \ `-' | |  | |  .-' |  | \   --. |  |    .-'  `)
    //|  |-'  `--'  `--`--' .-'  /     `----' `--'        `--`--`--'  `---'   `---'  `--' `--'   `--'  `----' `--'    `----'
    //`--'                  `---'

    /**
     * Gets a player's stored modifiers. They apply when the player harvests by hand and in hoppers the player placed.
     * Modifiers from mob effects aren't included, see {@link #getAllPlayerModifiers(Player)}.
     *
     * @param player the player
     * @return the modifiers, never null
     */
    static List<AbstractModifier> getPlayerModifiers(Player player)
    {
        return player.getData(ArtisanDataAttachments.MODIFIERS);
    }

    /**
     * Gets every modifier that applies to a player: the stored ones plus the ones from active mob effects,
     * added once per effect level.
     *
     * @param player the player
     * @return the modifiers, never null
     */
    static List<AbstractModifier> getAllPlayerModifiers(Player player)
    {
        return AbstractModifier.getPlayerModifiers(player);
    }

    /**
     * Replaces a player's modifiers. They're kept on death.
     *
     * @param player    the player
     * @param modifiers the new modifiers
     */
    static void setPlayerModifiers(Player player, List<AbstractModifier> modifiers)
    {
        player.setData(ArtisanDataAttachments.MODIFIERS, List.copyOf(modifiers));
    }

    /**
     * Adds a modifier to a player.
     *
     * @param player   the player
     * @param modifier the modifier to add
     */
    static void addPlayerModifier(Player player, AbstractModifier modifier)
    {
        List<AbstractModifier> list = new ArrayList<>(getPlayerModifiers(player));
        list.add(modifier);
        setPlayerModifiers(player, list);
    }

    /**
     * Removes this exact modifier instance from a player.
     * To remove by type, use {@link #removePlayerModifiers(Player, ResourceLocation)}.
     *
     * @param player   the player
     * @param modifier the instance to remove
     */
    static void removePlayerModifier(Player player, AbstractModifier modifier)
    {
        List<AbstractModifier> list = new ArrayList<>(getPlayerModifiers(player));
        list.remove(modifier);
        setPlayerModifiers(player, list);
    }

    /**
     * Removes all of a player's modifiers of one type.
     *
     * @param player the player
     * @param type   the modifier type id, e.g. {@code artisan_machines:multiply_output}
     */
    static void removePlayerModifiers(Player player, ResourceLocation type)
    {
        List<AbstractModifier> list = new ArrayList<>(getPlayerModifiers(player));
        list.removeIf(o -> o.getRegistryHolderOrThrow().getId().equals(type));
        setPlayerModifiers(player, list);
    }

    /**
     * Checks whether a player has any modifier of a type.
     *
     * @param player the player
     * @param type   the modifier type id, e.g. {@code artisan_machines:multiply_output}
     * @return true if they have one
     */
    static boolean hasPlayerModifier(Player player, ResourceLocation type)
    {
        return getPlayerModifiers(player).stream().anyMatch(o -> o.getRegistryHolderOrThrow().getId().equals(type));
    }

    /**
     * Removes all of a player's modifiers.
     *
     * @param player the player
     */
    static void clearPlayerModifiers(Player player)
    {
        setPlayerModifiers(player, List.of());
    }

    /**
     * Parses a modifier from JSON in the datapack format.
     *
     * @param json       the JSON, like {@code {"type": "artisan_machines:multiply_output", "multiplier": 2}}
     * @param registries registry access for tags and ids, usually {@code level.registryAccess()}
     * @return the modifier, or empty if the JSON isn't a valid modifier
     * @throws com.google.gson.JsonParseException if the string isn't valid JSON
     */
    static Optional<AbstractModifier> parseModifier(String json, HolderLookup.Provider registries)
    {
        return AbstractModifier.CODEC.parse(registries.createSerializationContext(JsonOps.INSTANCE), JsonParser.parseString(json)).result();
    }

    /**
     * Parses a JSON array of modifiers in the datapack format.
     *
     * @param json       the JSON array
     * @param registries registry access for tags and ids, usually {@code level.registryAccess()}
     * @return the modifiers, or an empty list if the JSON isn't valid
     * @throws com.google.gson.JsonParseException if the string isn't valid JSON
     */
    static List<AbstractModifier> parseModifiers(String json, HolderLookup.Provider registries)
    {
        return AbstractModifier.CODEC.listOf().parse(registries.createSerializationContext(JsonOps.INSTANCE), JsonParser.parseString(json)).result().orElse(List.of());
    }

    //
    //                           ,--.      ,--.
    //,--,--,--.  ,--,--.  ,---. |  ,---.  `--' ,--,--,   ,---.   ,---.
    //|        | ' ,-.  | | .--' |  .-.  | ,--. |      \ | .-. : (  .-'
    //|  |  |  | \ '-'  | \ `--. |  | |  | |  | |  ||  | \   --. .-'  `)
    //`--`--`--'  `--`--'  `---' `--' `--' `--' `--''--'  `----' `----'
    //

    /**
     * Gets the machine block entity at a position.
     *
     * @param level the level
     * @param pos   the machine's position
     * @return the machine, or null if there isn't one
     */
    static @Nullable AbstractMachineBlockEntity getMachine(Level level, BlockPos pos)
    {
        if (level.getBlockEntity(pos) instanceof AbstractMachineBlockEntity ambe) return ambe;
        return null;
    }

    /**
     * Checks whether there's a machine at a position.
     *
     * @param level the level
     * @param pos   the position
     * @return true if there is
     */
    static boolean isMachine(Level level, BlockPos pos)
    {
        return getMachine(level, pos) != null;
    }

    /**
     * Gets a machine's state.
     *
     * @param level the level
     * @param pos   the machine's position
     * @return the state, or null if there's no machine
     */
    static @Nullable AbstractMachineBlock.State getState(Level level, BlockPos pos)
    {
        return level.getBlockState(pos).getOptionalValue(AbstractMachineBlock.STATE).orElse(null);
    }

    /**
     * Checks whether a machine is idle.
     *
     * @param level the level
     * @param pos   the machine's position
     * @return true if it's idle
     */
    static boolean isIdle(Level level, BlockPos pos)
    {
        return AbstractMachineBlock.State.IDLE.equals(getState(level, pos));
    }

    /**
     * Checks whether a machine is working.
     *
     * @param level the level
     * @param pos   the machine's position
     * @return true if it's working
     */
    static boolean isWorking(Level level, BlockPos pos)
    {
        return AbstractMachineBlock.State.WORKING.equals(getState(level, pos));
    }

    /**
     * Checks whether a machine is done and can be harvested.
     *
     * @param level the level
     * @param pos   the machine's position
     * @return true if it's done
     */
    static boolean isFinished(Level level, BlockPos pos)
    {
        return AbstractMachineBlock.State.HARVESTABLE.equals(getState(level, pos));
    }

    /**
     * Gets how many in-game hours a machine has left.
     *
     * @param level the level
     * @param pos   the machine's position
     * @return the hours, or -1 if it isn't working
     */
    static int getHoursRemaining(Level level, BlockPos pos)
    {
        AbstractMachineBlockEntity machine = getMachine(level, pos);
        if (machine == null) return -1;
        if (!machine.isWorking()) return -1;
        return machine.hoursRemaining;
    }

    /**
     * Gets a machine's progress.
     *
     * @param level the level
     * @param pos   the machine's position
     * @return from 0 (idle or just started) to 1 (done)
     */
    static float getProgress(Level level, BlockPos pos)
    {
        if (isFinished(level, pos)) return 1;

        AbstractMachineBlockEntity machine = getMachine(level, pos);
        if (machine == null) return 0;
        if (!machine.isWorking()) return 0;
        if (machine.totalHours <= 0) return 0;

        return 1 - (float) machine.hoursRemaining / machine.totalHours;
    }

    /**
     * Sets how many in-game hours a working machine has left. Does nothing if it isn't working.
     *
     * @param level the level
     * @param pos   the machine's position
     * @param hours the hours left; 0 finishes it on the next in-game hour
     */
    static void setHoursRemaining(Level level, BlockPos pos, int hours)
    {
        AbstractMachineBlockEntity machine = getMachine(level, pos);
        if (machine == null) return;
        if (!machine.isWorking()) return;

        machine.hoursRemaining = Math.max(hours, 0);
        machine.setChanged();
        machine.sync();
    }

    /**
     * Starts an idle machine without a recipe or inputs. Modifiers still apply,
     * so {@code processing_time_multiplier} changes the time and {@code prevent_start} can block it.
     *
     * @param level  the level
     * @param pos    the machine's position
     * @param output what it gives when harvested
     * @param hours  how long it takes, in in-game hours
     * @return false if it isn't idle or a modifier blocked it
     */
    static boolean startWorking(Level level, BlockPos pos, List<ChancedStack> output, int hours)
    {
        AbstractMachineBlockEntity machine = getMachine(level, pos);
        if (machine == null) return false;
        if (!isIdle(level, pos)) return false;

        return machine.startWorking(null, output, hours);
    }

    /**
     * Gets a machine's current modifiers from its recipe, settings and upgrades. Player modifiers aren't included.
     *
     * @param level the level
     * @param pos   the machine's position
     * @return the modifiers, or an empty list if there's no machine
     */
    static List<AbstractModifier> getModifiers(Level level, BlockPos pos)
    {
        AbstractMachineBlockEntity machine = getMachine(level, pos);
        if (machine == null) return List.of();
        return machine.getModifiers();
    }

    /**
     * Gets the upgrade items in a machine.
     *
     * @param level the level
     * @param pos   the machine's position
     * @return copies of the upgrades
     */
    static List<ItemStack> getUpgrades(Level level, BlockPos pos)
    {
        AbstractMachineBlockEntity machine = getMachine(level, pos);
        if (machine == null) return List.of();
        return machine.upgrades.stream().map(MaybeStack::toStack).toList();
    }

    /**
     * Gets the input items in a machine.
     *
     * @param level the level
     * @param pos   the machine's position
     * @return copies of the inputs
     */
    static List<ItemStack> getInputs(Level level, BlockPos pos)
    {
        AbstractMachineBlockEntity machine = getMachine(level, pos);
        if (machine == null) return List.of();
        return machine.items.stream().map(MaybeStack::toStack).toList();
    }

    /**
     * Harvests a finished machine like a player would, but returns the items instead of dropping them.
     *
     * @param level  the level
     * @param pos    the machine's position
     * @param player whose modifiers to apply, or null for none
     * @return the items, or an empty list if it isn't done
     */
    static List<ItemStack> harvest(Level level, BlockPos pos, @Nullable Player player)
    {
        AbstractMachineBlockEntity machine = getMachine(level, pos);
        if (machine == null) return List.of();
        if (!isFinished(level, pos)) return List.of();

        List<AbstractModifier> playerModifiers = List.of();
        if (player != null)
            playerModifiers = getAllPlayerModifiers(player);

        return machine.harvest(playerModifiers);
    }

    //
    //   ,--.            ,--.
    // ,-|  |  ,--,--. ,-'  '-.  ,--,--.
    //' .-. | ' ,-.  | '-.  .-' ' ,-.  |
    //\ `-' | \ '-'  |   |  |   \ '-'  |
    // `---'   `--`--'   `--'    `--`--'
    //

    /**
     * Checks whether an item is an upgrade, from the {@code artisan_machines:artisan_upgrades} data map.
     *
     * @param stack the item
     * @return true if it's an upgrade
     */
    static boolean isUpgrade(ItemStack stack)
    {
        return !ArtisanDataMaps.getOrDefault(stack).equals(MachineUpgrade.EMPTY);
    }

    /**
     * Gets which machines an upgrade fits and what modifiers it has.
     *
     * @param stack the item
     * @return the upgrade, or {@link MachineUpgrade#EMPTY} if the item isn't one
     */
    static MachineUpgrade getUpgrade(ItemStack stack)
    {
        return ArtisanDataMaps.getOrDefault(stack);
    }

    /**
     * Gets a machine's upgrade slots and built-in modifiers.
     *
     * @param level the level
     * @param pos   the machine's position
     * @return the settings, or null if there's no machine
     */
    static @Nullable MachineSettings getMachineSettings(Level level, BlockPos pos)
    {
        AbstractMachineBlockEntity machine = getMachine(level, pos);
        if (machine == null) return null;
        return ArtisanDataMaps.getOrDefault(machine);
    }

    /**
     * Gets how many hopper charges an item gives as fuel.
     *
     * @param stack the item
     * @return the charges, or 0 if it isn't fuel
     */
    static int getHopperCharges(ItemStack stack)
    {
        return ArtisanDataMaps.getHopperCharges(stack);
    }

    /**
     * Gets the modifiers a mob effect gives players, from the {@code artisan_machines:modifiers} data map.
     *
     * @param effect the mob effect
     * @return the modifiers per effect level, or an empty list if it has none
     */
    static List<AbstractModifier> getEffectModifiers(Holder<MobEffect> effect)
    {
        return ArtisanDataMaps.getEffectModifiers(effect);
    }

    /**
     * Gets all recipes of a machine type, in the order machines check them.
     *
     * @param level the level
     * @param type  the machine's recipe type
     * @param <T>   the recipe type
     * @return the recipes, highest rank first
     */
    static <T extends AbstractArtisanRecipe> List<T> getRecipes(Level level, RecipeType<T> type)
    {
        return ArtisanRecipes.getAll(level, type);
    }
}
