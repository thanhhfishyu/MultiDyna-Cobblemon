package io.github.fishyumc.multidyna;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.battles.model.actor.ActorType;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import io.github.fishyumc.multidyna.network.SyncPayload;
import kotlin.Unit;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MultiDyna implements ModInitializer {
    public static final String MOD_ID = "multidyna";
    public static final Logger LOGGER = LoggerFactory.getLogger("MultiDyna");

    @Override
    public void onInitialize() {
        MultiDynaConfig.load();

        PayloadTypeRegistry.playS2C().register(SyncPayload.TYPE, SyncPayload.CODEC);

        ServerLifecycleEvents.SERVER_STARTING.register(server -> ShowdownBridge.install());
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> sendSync(handler.getPlayer()));

        // /reloadshowdown throws the whole simulator away, so the patch is checked again before every battle.
        CobblemonEvents.BATTLE_STARTED_PRE.subscribe(Priority.NORMAL, event -> {
            List<UUID> players = new ArrayList<>();
            for (BattleActor actor : event.getBattle().getActors()) {
                if (actor.getType() == ActorType.PLAYER) {
                    players.add(actor.getUuid());
                }
            }
            ShowdownBridge.prepareBattle(players);
            return Unit.INSTANCE;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> MultiDynaCommand.register(dispatcher));
    }

    public static void sendSync(ServerPlayer player) {
        if (ServerPlayNetworking.canSend(player, SyncPayload.TYPE)) {
            MultiDynaConfig c = MultiDynaConfig.get();
            ServerPlayNetworking.send(player, new SyncPayload(c.enabled && c.allowSameTurn && c.maxDynamaxPerBattle != 1));
        }
    }

    public static void syncAll(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            sendSync(player);
        }
    }
}
