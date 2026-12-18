package com.wdiscute.artisan.registry;

import com.wdiscute.artisan.Artisan;
import com.wdiscute.artisan.modifiers.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public interface ArtisanModifiers
{
    DeferredRegister<AbstractModifier> MODIFIERS_REGISTRY =
            DeferredRegister.create(Artisan.MODIFIER_REGISTRY, Artisan.MOD_ID);

    DeferredHolder<AbstractModifier, AbstractModifier> EMPTY = register("empty", EmptyModifier::new);
    DeferredHolder<AbstractModifier, AbstractModifier> INFINITE_CRAFT = register("infinite_craft", InfiniteCraftModifier::new);
    DeferredHolder<AbstractModifier, AbstractModifier> QUALITY = register("quality", QualityModifier::new);
    DeferredHolder<AbstractModifier, AbstractModifier> PRESERVE_QUALITY = register("preserve_quality", QualityModifier::new);
    DeferredHolder<AbstractModifier, AbstractModifier> ADD_ALL_TO_OUTPUT = register("add_all_to_output", AddAllToOutputModifier::new);
    DeferredHolder<AbstractModifier, AbstractModifier> ADD_RANDOM_TO_OUTPUT = register("add_random_to_output", AddRandomToOutputModifier::new);
    DeferredHolder<AbstractModifier, AbstractModifier> TRANSMUTE_OUTPUT = register("transmute_output", TransmuteOutputModifier::new);
    DeferredHolder<AbstractModifier, AbstractModifier> PROCESSING_TIME_MULTIPLIER = register("processing_time_multiplier", ProcessingTimeMultiplierModifier::new);
    DeferredHolder<AbstractModifier, AbstractModifier> MULTIPLY_OUTPUT = register("multiply_output", MultiplyOutputModifier::new);
    DeferredHolder<AbstractModifier, AbstractModifier> CHARGING_ROD = register("start_recipe", StartRecipeModifier::new);
    DeferredHolder<AbstractModifier, AbstractModifier> CONDITIONAL = register("conditional", ConditionalModifier::new);
    DeferredHolder<AbstractModifier, AbstractModifier> PAUSE = register("pause", PauseModifier::new);
    DeferredHolder<AbstractModifier, AbstractModifier> PREVENT_START = register("prevent_start", PreventStartModifier::new);
    DeferredHolder<AbstractModifier, AbstractModifier> LOOT_TABLE = register("loot_table", LootTableModifier::new);
    DeferredHolder<AbstractModifier, AbstractModifier> REFUND_INPUTS = register("refund_inputs", RefundInputsModifier::new);
    DeferredHolder<AbstractModifier, AbstractModifier> EXPERIENCE = register("experience", ExperienceModifier::new);
    DeferredHolder<AbstractModifier, AbstractModifier> SET_COMPONENTS = register("set_components", SetComponentsModifier::new);
    DeferredHolder<AbstractModifier, AbstractModifier> COPY_COMPONENTS = register("copy_components", CopyComponentsModifier::new);

    static DeferredHolder<AbstractModifier, AbstractModifier> register(String name, Supplier<AbstractModifier> supplier)
    {
        return MODIFIERS_REGISTRY.register(name, supplier);
    }

    static void register(IEventBus eventBus)
    {
        MODIFIERS_REGISTRY.register(eventBus);
    }

}
