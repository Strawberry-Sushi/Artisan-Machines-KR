package com.wdiscute.artisan.modifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.wdiscute.artisan.Artisan;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.machines.hopper.HopperBlockEntity;
import com.wdiscute.artisan.recipe.AbstractArtisanRecipe;
import com.wdiscute.artisan.registry.ArtisanDataAttachments;
import com.wdiscute.artisan.registry.ArtisanDataMaps;
import com.wdiscute.utils.EntryOrTag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredHolder;

import javax.annotation.Nullable;
import java.util.ArrayList;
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

    public Component getName()
    {
        ResourceLocation id = getRegistryHolderOrThrow().getId();
        return Component.translatableWithFallback("modifier." + id.getNamespace() + "." + id.getPath(), id.toString());
    }

    //lines under the name in tooltips
    public List<Component> getDetails()
    {
        return List.of();
    }

    //modifiers shown under this one in tooltips
    public List<AbstractModifier> getChildren()
    {
        return List.of();
    }

    public static Component detail(String key, Object... args)
    {
        return Component.translatable("modifier.artisan_machines.detail." + key, args);
    }

    public static String number(float f)
    {
        if (f == (int) f) return String.valueOf((int) f);
        return String.valueOf(f);
    }

    public static String percent(float chance)
    {
        return Math.round(chance * 100) + "%";
    }

    public static Component join(List<Component> components)
    {
        MutableComponent out = Component.empty();
        for (int i = 0; i < components.size(); i++)
        {
            if (i > 0)
                out.append(", ");
            out.append(components.get(i));
        }
        return out;
    }

    //item names and tag names
    public static Component items(List<EntryOrTag<Item>> entries)
    {
        List<Component> names = new ArrayList<>();
        for (EntryOrTag<Item> entry : entries)
        {
            if (entry instanceof EntryOrTag.Entry<Item> e)
                names.add(BuiltInRegistries.ITEM.get(e.key()).getDescription());
            if (entry instanceof EntryOrTag.Tag<Item> t)
                names.add(tagName(t.tag()));
        }
        return join(names);
    }

    //names from the lang file, prefix is block, biome...
    public static <T> Component names(List<EntryOrTag<T>> entries, String prefix)
    {
        List<Component> names = new ArrayList<>();
        for (EntryOrTag<T> entry : entries)
        {
            if (entry instanceof EntryOrTag.Entry<T> e)
                names.add(Component.translatableWithFallback(entry.getTranslation(prefix), e.key().location().toString()));
            if (entry instanceof EntryOrTag.Tag<T> t)
                names.add(tagName(t.tag()));
        }
        return join(names);
    }

    public static Component tagName(TagKey<?> tag)
    {
        return Component.translatableWithFallback(Tags.getTagTranslationKey(tag), "#" + tag.location());
    }

    //stored player modifiers and mob effect modifiers
    public static List<AbstractModifier> getPlayerModifiers(Player player)
    {
        List<AbstractModifier> modifiers = new ArrayList<>(player.getData(ArtisanDataAttachments.MODIFIERS));

        //mob effects, once per level
        for (MobEffectInstance mei : player.getActiveEffects())
        {
            List<AbstractModifier> list = ArtisanDataMaps.getEffectModifiers(mei.getEffect());
            for (int i = 0; i <= mei.getAmplifier(); i++)
                modifiers.addAll(list);
        }

        return modifiers;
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
