package com.wdiscute.artisan.machines.hopper;

import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class HopperScreen extends AbstractContainerScreen<HopperMenu>
{
    private static final ScreenUtils.Image TEXTURE = new ScreenUtils.Image(ResourceLocation.withDefaultNamespace("textures/gui/container/dispenser.png"), 256, 256);

    public HopperScreen(HopperMenu menu, Inventory playerInventory, Component title)
    {
        super(menu, playerInventory, title);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick)
    {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY)
    {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        TEXTURE.render(g, x, y);
    }
}
