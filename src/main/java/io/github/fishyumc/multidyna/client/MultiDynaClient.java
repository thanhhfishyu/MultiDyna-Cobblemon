package io.github.fishyumc.multidyna.client;

import io.github.fishyumc.multidyna.network.SyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class MultiDynaClient implements ClientModInitializer {
    /** Set by the server. Stays false on servers without MultiDyna, so the normal button rules apply there. */
    public static volatile boolean allowSameTurn = false;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(SyncPayload.TYPE, (payload, context) -> allowSameTurn = payload.allowSameTurn());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> allowSameTurn = false);
    }
}
