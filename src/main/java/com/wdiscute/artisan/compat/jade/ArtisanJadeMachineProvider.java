package com.wdiscute.artisan.compat.jade;

import com.wdiscute.artisan.Artisan;
import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.machines.AbstractMachineBlock;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.machines.AbstractTallMachineBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElementHelper;

public class ArtisanJadeMachineProvider implements IBlockComponentProvider
{
    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config)
    {
        BlockPos pos = AbstractTallMachineBlock.isUpper(accessor.getBlockState()) ? accessor.getPosition().below() : accessor.getPosition();
        if (!(accessor.getLevel().getBlockEntity(pos) instanceof AbstractMachineBlockEntity adbe))
            return;

        AbstractMachineBlock.State state = adbe.getBlockState().getOptionalValue(AbstractMachineBlock.STATE).orElse(AbstractMachineBlock.State.IDLE);

        if (!state.equals(AbstractMachineBlock.State.IDLE))
        {
            IElementHelper helper = IElementHelper.get();
            for (ChancedStack cs : ChancedStack.flatten(adbe.recipeResult))
            {
                ItemStack is = cs.firstStack();
                if (is.isEmpty())
                    continue;

                MutableComponent comp = is.getHoverName().copy();
                if (is.getCount() > 1)
                    comp.append(" x" + is.getCount());

                if (cs.chance() < 1)
                    comp.append(Component.translatable("jade.artisan_machines.chance", Math.round(cs.chance() * 100)));

                tooltip.add(helper.smallItem(is));
                tooltip.append(helper.text(comp));
            }
        }

        if (state.equals(AbstractMachineBlock.State.WORKING) && adbe.getHoursRemaining() >= 0)
            tooltip.add(Component.translatable("jade.artisan_machines.time_left", time(adbe.getHoursRemaining())));

        if (state.equals(AbstractMachineBlock.State.HARVESTABLE))
            tooltip.add(Component.translatable("jade.artisan_machines.harvestable").withStyle(ChatFormatting.GREEN));
    }

    private static MutableComponent time(int processing)
    {
        int days = processing / 24;
        int hours = processing % 24;

        if (days > 0)
        {
            if (hours != 0)
                return Component.translatable("jemi.processing_time.days_hours", days, hours);

            return Component.translatable(days == 1 ? "jemi.processing_time.day" : "jemi.processing_time.days", days);
        }

        return Component.translatable(hours == 1 ? "jemi.processing_time.hour" : "jemi.processing_time.hours", hours);
    }

    @Override
    public ResourceLocation getUid()
    {
        return Artisan.rl("machine_time");
    }
}
