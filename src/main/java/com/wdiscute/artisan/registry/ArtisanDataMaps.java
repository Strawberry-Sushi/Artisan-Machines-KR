package com.wdiscute.artisan.registry;

import com.mojang.serialization.Codec;
import com.wdiscute.artisan.Artisan;
import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.modifiers.AbstractModifier;
import com.wdiscute.artisan.upgrades.MachineSettings;
import com.wdiscute.artisan.upgrades.MachineUpgrade;
import com.wdiscute.utils.Utils;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface ArtisanDataMaps
{
    DataMapType<Item, MachineUpgrade> ARTISAN_UPGRADES = DataMapType.builder(
            Artisan.rl("artisan_upgrades"), Registries.ITEM, MachineUpgrade.CODEC
    ).synced(MachineUpgrade.CODEC, true).build();

    DataMapType<BlockEntityType<?>, MachineSettings> MACHINE_SETTINGS = DataMapType.builder(
            Artisan.rl("machine_settings"), Registries.BLOCK_ENTITY_TYPE, MachineSettings.CODEC
    ).synced(MachineSettings.CODEC, true).build();

    DataMapType<Item, Integer> HOPPER_FUEL = DataMapType.builder(
            Artisan.rl("hopper_fuel"), Registries.ITEM, Codec.INT
    ).synced(Codec.INT, true).build();

    DataMapType<Block, Utils.Duo<Integer, List<ChancedStack>>> TAPPER = DataMapType.builder(
            Artisan.rl("tapper"), Registries.BLOCK, Utils.Duo.codec(Codec.INT, "processing_hours", ChancedStack.LIST_CODEC, "result")
    ).synced(Utils.Duo.codec(Codec.INT, "processing_hours", ChancedStack.LIST_CODEC, "result"), true).build();

    DataMapType<Block, Utils.Duo<ChancedStack, Integer>> MUSHROOM_LOG = DataMapType.builder(
            Artisan.rl("mushroom_log"), Registries.BLOCK, Utils.Duo.codec(ChancedStack.CODEC, "result", Codec.INT, "priority")
    ).synced(Utils.Duo.codec(ChancedStack.CODEC, "result", Codec.INT, "priority"), true).build();

    DataMapType<MobEffect, List<AbstractModifier>> EFFECT_MODIFIERS = DataMapType.builder(
            Artisan.rl("modifiers"), Registries.MOB_EFFECT, AbstractModifier.CODEC.listOf()
    ).synced(AbstractModifier.CODEC.listOf(), true).build();

    static MachineUpgrade getOrDefault(ItemStack stack)
    {
        MachineUpgrade data = stack.getItemHolder().getData(ARTISAN_UPGRADES);
        if (data == null) return MachineUpgrade.EMPTY;
        return data;
    }

    static MachineSettings getOrDefault(BlockEntity be)
    {
        MachineSettings data = be.getType().builtInRegistryHolder().getData(MACHINE_SETTINGS);
        if (data == null) return MachineSettings.DEFAULT;
        return data;
    }

    static int getHopperCharges(ItemStack stack)
    {
        Integer data = stack.getItemHolder().getData(HOPPER_FUEL);
        if (data == null) return 0;
        return data;
    }

    static @Nullable Utils.Duo<Integer, List<ChancedStack>> getTapper(BlockState bs)
    {
        return bs.getBlockHolder().getData(TAPPER);
    }

    static @Nullable Utils.Duo<ChancedStack, Integer> getMushroomLog(BlockState bs)
    {
        return bs.getBlockHolder().getData(MUSHROOM_LOG);
    }

    static List<AbstractModifier> getEffectModifiers(Holder<MobEffect> effect)
    {
        List<AbstractModifier> data = effect.getData(EFFECT_MODIFIERS);
        if (data == null) return List.of();
        return data;
    }


}
