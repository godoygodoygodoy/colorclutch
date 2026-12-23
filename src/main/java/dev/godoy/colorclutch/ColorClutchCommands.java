package dev.godoy.colorclutch;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class ColorClutchCommands {
    private ColorClutchCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("colorclutch")
            .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
            .then(Commands.literal("start").executes(ctx -> {
                ColorClutchManager.start(ctx.getSource().getServer());
                ctx.getSource().sendSuccess(() -> Component.literal("Color Clutch: ciclo iniciado."), true);
                return 1;
            }))
            .then(Commands.literal("stop").executes(ctx -> {
                ColorClutchManager.stop(ctx.getSource().getServer());
                ctx.getSource().sendSuccess(() -> Component.literal("Color Clutch: parado e mapa restaurado."), true);
                return 1;
            }))
            .then(Commands.literal("reload").executes(ctx -> {
                ColorClutchConfig.reload(ctx.getSource().getServer());
                ctx.getSource().sendSuccess(() -> Component.literal("Color Clutch: configuração recarregada."), true);
                return 1;
            }))
            .then(Commands.literal("force")
                .then(Commands.argument("cor", StringArgumentType.word()).suggests((ctx, builder) -> {
                    ColorClutchConfig.current.colorNames().forEach(builder::suggest);
                    return builder.buildFuture();
                }).executes(ctx -> {
                    String color = StringArgumentType.getString(ctx, "cor");
                    if (!ColorClutchConfig.current.colors.containsKey(color)) {
                        ctx.getSource().sendFailure(Component.literal("Cor desconhecida. Use /colorclutch reload e confira o JSON."));
                        return 0;
                    }
                    ColorClutchManager.force(ctx.getSource().getServer(), color);
                    ctx.getSource().sendSuccess(() -> Component.literal("Rodada forçada: " + color), true);
                    return 1;
                })))
        );
    }
}
