package io.github.fishyumc.multidyna;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.battles.runner.graal.GraalShowdownService;
import kotlin.Unit;
import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.Source;
import org.graalvm.polyglot.Value;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Talks to the Showdown simulator that Cobblemon runs inside GraalJS on the logical server.
 */
public final class ShowdownBridge {
    private static final String PATCH_FILE = "/multidyna/showdown_patch.js";
    private static Source patch;
    private static boolean warnedNoGraal = false;

    private ShowdownBridge() {
    }

    /** Applies the simulator patch (only once per JS context) and pushes the current config. */
    public static void install() {
        run(ShowdownBridge::install);
    }

    /** Makes sure the patch is in place and tells the simulator which sides belong to players. */
    public static void prepareBattle(List<UUID> players) {
        run(context -> {
            install(context);
            for (UUID player : players) {
                call(context, "__multiDynaAddPlayer", player.toString());
            }
        });
    }

    private static void install(Context context) {
        String state = String.valueOf(context.eval(patch()).as(Object.class));
        call(context, "__multiDynaSetConfig", MultiDynaConfig.get().toShowdownJson());
        if ("patched".equals(state)) {
            MultiDyna.LOGGER.info("Battle rules patched, Dynamaxes per battle: {}", MultiDynaConfig.get().describeLimit());
        }
    }

    private static void call(Context context, String function, String argument) {
        Value value = context.getBindings("js").getMember(function);
        if (value != null && value.canExecute()) {
            value.execute(argument);
        }
    }

    private static void run(Consumer<Context> action) {
        Cobblemon.INSTANCE.getShowdownThread().queue(service -> {
            if (service instanceof GraalShowdownService graal) {
                try {
                    action.accept(graal.getContext());
                } catch (RuntimeException e) {
                    MultiDyna.LOGGER.error("Could not change the battle rules, battles keep one Dynamax", e);
                }
            } else if (!warnedNoGraal) {
                warnedNoGraal = true;
                MultiDyna.LOGGER.warn("Cobblemon is not using its built-in battle simulator, MultiDyna cannot change battles");
            }
            return Unit.INSTANCE;
        });
    }

    private static Source patch() {
        if (patch == null) {
            try (InputStream in = ShowdownBridge.class.getResourceAsStream(PATCH_FILE)) {
                if (in == null) {
                    throw new IllegalStateException("Missing " + PATCH_FILE);
                }
                patch = Source.create("js", new String(in.readAllBytes(), StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new IllegalStateException("Could not read " + PATCH_FILE, e);
            }
        }
        return patch;
    }
}
