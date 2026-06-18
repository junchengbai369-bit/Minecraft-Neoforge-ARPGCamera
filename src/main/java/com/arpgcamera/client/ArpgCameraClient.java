package com.arpgcamera.client;

import com.arpgcamera.client.input.ArpgKeyMappings;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;

public final class ArpgCameraClient {
    private ArpgCameraClient() {
    }

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ArpgKeyMappings::register);
        NeoForge.EVENT_BUS.register(ClientEvents.class);
    }
}
