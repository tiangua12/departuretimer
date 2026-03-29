package com.easttown.departuretimer.registry;

import com.easttown.departuretimer.DepartureTimerMod;
import com.easttown.departuretimer.display.DepartureCountdownDisplaySource;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.minecraftforge.eventbus.api.IEventBus;

public class ModDisplaySources {
    private static final CreateRegistrate REGISTRATE = CreateRegistrate.create(DepartureTimerMod.MOD_ID);

    public static final RegistryEntry<DepartureCountdownDisplaySource> DEPARTURE_COUNTDOWN =
            REGISTRATE.displaySource("departure_countdown", DepartureCountdownDisplaySource::new)
                    .register();

    public static void register(IEventBus modEventBus) {
        REGISTRATE.registerEventListeners(modEventBus);
    }
}