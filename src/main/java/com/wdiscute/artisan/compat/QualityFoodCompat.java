package com.wdiscute.artisan.compat;

import de.cadentem.quality_food.core.codecs.Quality;
import de.cadentem.quality_food.core.codecs.QualityType;
import de.cadentem.quality_food.registry.QFComponents;
import de.cadentem.quality_food.util.QualityUtils;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;

public class QualityFoodCompat
{
    public static int getLevel(ItemStack stack)
    {
        Quality quality = QualityUtils.getQuality(stack);
        if (!QualityUtils.isValidQuality(quality)) return 0;
        return quality.level();
    }

    public static void setLevel(ItemStack stack, int level, RegistryAccess registryAccess)
    {
        //level 0 removes the quality
        if (level <= 0)
        {
            stack.remove(QFComponents.QUALITY_DATA_COMPONENT.get());
            return;
        }

        //highest quality type at or below level
        Holder<QualityType> type = null;
        for (Holder<QualityType> holder : registryAccess.registryOrThrow(QFComponents.QUALITY_TYPE_REGISTRY).holders().toList())
        {
            int typeLevel = holder.value().level();
            if (typeLevel > level) continue;
            if (type == null || typeLevel > type.value().level())
                type = holder;
        }

        if (type == null) return;

        QualityUtils.applyQuality(stack, QualityType.createQuality(type, stack), true);
    }
}
