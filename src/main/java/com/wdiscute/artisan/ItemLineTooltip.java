package com.wdiscute.artisan;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public record ItemLineTooltip(ItemStack stack, Component text) implements TooltipComponent
{
    public record Client(ItemLineTooltip tooltip) implements ClientTooltipComponent
    {
        @Override
        public int getHeight()
        {
            return 18;
        }

        @Override
        public int getWidth(Font font)
        {
            return 20 + font.width(tooltip.text);
        }

        @Override
        public void renderText(Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource bufferSource)
        {
            //text right of the item
            font.drawInBatch(tooltip.text, x + 20, y + 4, -1, true, matrix, bufferSource, Font.DisplayMode.NORMAL, 0, 15728880);
        }

        @Override
        public void renderImage(Font font, int x, int y, GuiGraphics guiGraphics)
        {
            guiGraphics.renderItem(tooltip.stack, x, y);
        }
    }
}
