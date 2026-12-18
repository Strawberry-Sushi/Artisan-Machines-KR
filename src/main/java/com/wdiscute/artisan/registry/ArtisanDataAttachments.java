package com.wdiscute.artisan.registry;

import com.wdiscute.artisan.Artisan;
import com.wdiscute.artisan.modifiers.AbstractModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.function.Supplier;

public interface ArtisanDataAttachments
{
    DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(
            NeoForgeRegistries.ATTACHMENT_TYPES, Artisan.MOD_ID);

    Supplier<AttachmentType<List<AbstractModifier>>> MODIFIERS = ATTACHMENT_TYPES.register(
            "modifiers", () -> AttachmentType.builder(() -> List.<AbstractModifier>of())
                    .serialize(AbstractModifier.CODEC.listOf())
                    .copyOnDeath()
                    .build()
    );

    static void register(IEventBus eventBus)
    {
        ATTACHMENT_TYPES.register(eventBus);
    }
}
