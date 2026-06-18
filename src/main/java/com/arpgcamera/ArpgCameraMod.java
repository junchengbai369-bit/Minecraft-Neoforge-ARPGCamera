package com.arpgcamera;

import com.arpgcamera.config.ArpgCameraClientConfig;
import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.bus.api.IEventBus;
import org.slf4j.Logger;

@Mod(ArpgCameraMod.MODID)
public final class ArpgCameraMod {
    public static final String MODID = "arpgcamera";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ArpgCameraMod(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, ArpgCameraClientConfig.SPEC);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientBootstrap.init(modEventBus);
        }

        LOGGER.info("Initialized {}", MODID);
    }

    private static final class ClientBootstrap {
        private static void init(IEventBus modEventBus) {
            com.arpgcamera.client.ArpgCameraClient.init(modEventBus);
        }
    }
}
