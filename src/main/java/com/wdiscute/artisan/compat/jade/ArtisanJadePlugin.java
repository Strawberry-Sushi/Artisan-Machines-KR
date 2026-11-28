package com.wdiscute.artisan.compat.jade;

import com.wdiscute.artisan.machines.AbstractMachineBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class ArtisanJadePlugin implements IWailaPlugin
{
    @Override
    public void registerClient(IWailaClientRegistration registration)
    {
        registration.registerBlockComponent(new ArtisanJadeMachineProvider(), AbstractMachineBlock.class);
    }
}
