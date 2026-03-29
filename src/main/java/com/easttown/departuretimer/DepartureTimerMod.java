package com.easttown.departuretimer;

import com.easttown.departuretimer.registry.ModDisplaySources;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(DepartureTimerMod.MOD_ID)
public class DepartureTimerMod {
    public static final String MOD_ID = "departuretimer";

    public DepartureTimerMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // 注册显示源
        ModDisplaySources.register(modEventBus);

        // 将显示源与列车站方块绑定
        modEventBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            DisplaySource.BY_BLOCK.add(AllBlocks.TRACK_STATION.get(), ModDisplaySources.DEPARTURE_COUNTDOWN.get());
        });
    }
}