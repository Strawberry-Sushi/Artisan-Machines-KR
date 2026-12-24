package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.registry.ArtisanModifiers;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;

public class LootTableModifier extends AbstractModifier
{
    ResourceKey<LootTable> lootTable;
    float chance;

    public static final MapCodec<LootTableModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("loot_table").forGetter(o -> o.lootTable),
                    Codec.FLOAT.optionalFieldOf("chance", 1f).forGetter(o -> o.chance)
            ).apply(instance, LootTableModifier::new));

    public LootTableModifier()
    {
        this(BuiltInLootTables.EMPTY, 1);
    }

    public LootTableModifier(ResourceKey<LootTable> lootTable, float chance)
    {
        this.lootTable = lootTable;
        this.chance = chance;
    }

    @Override
    public List<ItemStack> modifyHarvestResult(AbstractMachineBlockEntity machine, List<ItemStack> results)
    {
        if (!(machine.getLevel() instanceof ServerLevel sl)) return results;
        if (sl.getRandom().nextFloat() >= chance) return results;

        LootTable table = sl.getServer().reloadableRegistries().getLootTable(lootTable);
        LootParams params = new LootParams.Builder(sl)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(machine.getBlockPos()))
                .create(LootContextParamSets.CHEST);

        results.addAll(table.getRandomItems(params));
        return results;
    }

    @Override
    public List<Component> getDetails()
    {
        List<Component> list = new ArrayList<>();
        String id = lootTable.location().toString();
        list.add(detail("loot_table", Component.translatableWithFallback(lootTable.location().toLanguageKey("loot_table"), id)));
        if (chance < 1)
            list.add(detail("chance", percent(chance)));
        return list;
    }

    @Override
    public MapCodec<? extends AbstractModifier> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractModifier, ? extends AbstractModifier> getRegistryHolder()
    {
        return ArtisanModifiers.LOOT_TABLE;
    }
}
