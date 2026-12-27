package io.github.fishyumc.multidyna;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class MultiDynaCommand {
    private MultiDynaCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("multidyna")
                .requires(source -> source.hasPermission(2))
                .executes(context -> {
                    status(context.getSource());
                    return 1;
                })
                .then(Commands.literal("reload").executes(context -> {
                    CommandSourceStack source = context.getSource();
                    if (!MultiDynaConfig.load()) {
                        source.sendFailure(Component.literal("Could not read config/multidyna.json, keeping the current settings. See the log for details."));
                        return 0;
                    }
                    ShowdownBridge.install();
                    MultiDyna.syncAll(source.getServer());
                    source.sendSuccess(() -> Component.literal("MultiDyna config reloaded.").withStyle(ChatFormatting.GREEN), true);
                    status(source);
                    return 1;
                })));
    }

    private static void status(CommandSourceStack source) {
        MultiDynaConfig c = MultiDynaConfig.get();
        source.sendSuccess(() -> Component.literal("MultiDyna " + (c.enabled ? "enabled" : "disabled"))
                .withStyle(c.enabled ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GRAY), false);
        source.sendSuccess(() -> Component.literal(" Dynamaxes per battle: " + c.describeLimit()), false);
        source.sendSuccess(() -> Component.literal(" Same turn in doubles: " + c.allowSameTurn), false);
        source.sendSuccess(() -> Component.literal(" Once per Pokémon: " + c.oncePerPokemon), false);
        source.sendSuccess(() -> Component.literal(" Players only: " + c.playersOnly), false);
    }
}
