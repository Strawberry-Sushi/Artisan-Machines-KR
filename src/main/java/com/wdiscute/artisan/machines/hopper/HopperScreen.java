package com.wdiscute.artisan.machines.hopper;

import com.wdiscute.artisan.Artisan;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public class HopperScreen extends AbstractContainerScreen<HopperMenu>
{
    private static final ScreenUtils.Image BACKGROUND = new ScreenUtils.Image(ResourceLocation.withDefaultNamespace("textures/gui/container/dispenser.png"), 256, 256);
    private static final ScreenUtils.Image FURNACE = new ScreenUtils.Image(ResourceLocation.withDefaultNamespace("textures/gui/container/furnace.png"), 256, 256);
    private static final ScreenUtils.Image FIRE = new ScreenUtils.Image(Artisan.rl("textures/gui/hopper/lit_progress.png"), 14, 14);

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

        BACKGROUND.render(g, x, y, 0, 0, imageWidth, imageHeight);

        ScreenUtils.fill(g, x + 61, y + 16, 54, 54, 0xFFC6C6C6);
        BACKGROUND.render(g, x + 7, y + 16, 61, 16, 54, 54);
        BACKGROUND.render(g, x + 115, y + 16, 61, 16, 54, 54);
        BACKGROUND.render(g, x + 79, y + 52, 61, 16, 18, 18);

        FURNACE.render(g, x + 80, y + 36, 56, 36, 14, 14);

        if (menu.hbe.charges > 0 && menu.hbe.maxCharges > 0)
        {
            int h = Mth.ceil((float) menu.hbe.charges / menu.hbe.maxCharges * 13) + 1;
            FIRE.render(g, x + 80, y + 36 + 14 - h, 0, 14 - h, 14, h);
        }
    }
}
