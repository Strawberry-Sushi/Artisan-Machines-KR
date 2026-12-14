package com.wdiscute.artisan.compat;

import de.cadentem.quality_food.core.codecs.Quality;
import de.cadentem.quality_food.registry.QFComponents;
import de.cadentem.quality_food.util.QualityUtils;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class QualityFoodCompat
{
    public static void applyLowestQualityToItem(List<ItemStack> inputs, List<ItemStack> results, HolderSet<Item> excludedOutputs)
    {
        Quality lowestQuality = null;

        //lowest valid quality of inputs
        for (ItemStack input : inputs)
        {
            Quality quality = QualityUtils.getQuality(input);
            if (!QualityUtils.isValidQuality(quality)) continue;
            if (lowestQuality == null || quality.level() < lowestQuality.level())
                lowestQuality = quality;
        }

        if (lowestQuality == null) return;

        //for every result
        for (ItemStack result : results)
        {
            //if result is excluded, skip
            if (excludedOutputs.contains(result.getItemHolder())) continue;

            Quality resultQuality = QualityUtils.getQuality(result);

            //if result doesn't have quality, set to lowest
            if (!QualityUtils.isValidQuality(resultQuality))
            {
                result.set(QFComponents.QUALITY_DATA_COMPONENT, lowestQuality);
            }
            else
            {
                //if result has quality and result has lower quality than lowest, set to lowest
                if (resultQuality.level() < lowestQuality.level())
                    result.set(QFComponents.QUALITY_DATA_COMPONENT, lowestQuality);
            }
        }
    }
}
