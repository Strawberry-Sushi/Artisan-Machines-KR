package com.wdiscute.artisan.upgrades;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.artisan.modifiers.AbstractModifier;

import java.util.List;

public record MachineSettings
        (
                List<AbstractModifier> baseModifiers,
                int upgradeSlots,
                boolean canUseRepeatedUpgrades
        )
{

    public static final MachineSettings DEFAULT = new MachineSettings(List.of(), 1, false);

    public static final Codec<MachineSettings> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    AbstractModifier.CODEC.listOf().fieldOf("base_modifiers").forGetter(MachineSettings::baseModifiers),
                    Codec.INT.fieldOf("upgrade_slots").forGetter(MachineSettings::upgradeSlots),
                    Codec.BOOL.fieldOf("can_use_repeated_upgrades").forGetter(MachineSettings::canUseRepeatedUpgrades)
            ).apply(instance, MachineSettings::new));

}
