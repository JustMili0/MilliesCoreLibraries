package net.justmili.mcl.client;

import net.fabricmc.api.ClientModInitializer;
import net.justmili.mcl.core.events.bridge.ClientEventsBridge;
import net.justmili.mcl.v1.common.configlib.sync.MConfigSync;
import net.justmili.mcl.v1.common.world.util.TickUtil;

public class FabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientEventsBridge.INSTANCE.init();
        TickUtil.INSTANCE.initClientQueue$Core_Libraries_CoreLibs();
        MConfigSync.initClientboundReceiver();
    }
}