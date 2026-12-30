package com.buildattack.command;

import com.buildattack.data.BuildAttackState;
import com.buildattack.data.Plot;
import com.buildattack.data.RoundRules;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class BuildAttackCommands {
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        var root = Commands.literal("buildattack").requires(s -> s.hasPermission(2));
        root.then(Commands.literal("parcela").then(Commands.literal("crear")
            .then(Commands.argument("ronda", IntegerArgumentType.integer(1, 6))
            .then(Commands.argument("x1", IntegerArgumentType.integer())
            .then(Commands.argument("y1", IntegerArgumentType.integer())
            .then(Commands.argument("z1", IntegerArgumentType.integer())
            .then(Commands.argument("x2", IntegerArgumentType.integer())
            .then(Commands.argument("y2", IntegerArgumentType.integer())
            .then(Commands.argument("z2", IntegerArgumentType.integer())
            .executes(ctx -> {
                int round = IntegerArgumentType.getInteger(ctx, "ronda");
                var a = new net.minecraft.core.BlockPos(IntegerArgumentType.getInteger(ctx,"x1"), IntegerArgumentType.getInteger(ctx,"y1"), IntegerArgumentType.getInteger(ctx,"z1"));
                var b = new net.minecraft.core.BlockPos(IntegerArgumentType.getInteger(ctx,"x2"), IntegerArgumentType.getInteger(ctx,"y2"), IntegerArgumentType.getInteger(ctx,"z2"));
                Plot plot = BuildAttackState.createPlot(round, a, b);
                ctx.getSource().sendSuccess(() -> Component.literal("Parcela " + plot.getId() + " creada para ronda " + round), true);
                return 1;
            })))))))));
        root.then(Commands.literal("parcela").then(Commands.literal("listar").executes(ctx -> {
            var plots = BuildAttackState.getPlots();
            ctx.getSource().sendSuccess(() -> Component.literal("Parcelas registradas: " + plots.size()), false);
            for (Plot p : plots) ctx.getSource().sendSuccess(() -> Component.literal("#" + p.getId() + " | Ronda " + p.getRound() + " | " + p.getMin().toShortString() + " -> " + p.getMax().toShortString()), false);
            return plots.size();
        })));
        root.then(Commands.literal("parcela").then(Commands.literal("eliminar").then(Commands.argument("id", IntegerArgumentType.integer(1)).executes(ctx -> {
            int id = IntegerArgumentType.getInteger(ctx, "id"); boolean removed = BuildAttackState.deletePlot(id);
            ctx.getSource().sendSuccess(() -> Component.literal(removed ? "Parcela " + id + " eliminada." : "No existe esa parcela."), true); return removed ? 1 : 0;
        }))));
        root.then(Commands.literal("iniciar").then(Commands.argument("ronda", IntegerArgumentType.integer(1,6)).then(Commands.argument("minutos", IntegerArgumentType.integer(1,120)).executes(ctx -> {
            int round = IntegerArgumentType.getInteger(ctx,"ronda"), minutes = IntegerArgumentType.getInteger(ctx,"minutos");
            BuildAttackState.start(round, minutes);
            ctx.getSource().getServer().getPlayerList().broadcastSystemMessage(Component.literal("BUILD ATTACK | Ronda " + round + " iniciada. Tiempo: " + minutes + " minutos. Condición: " + RoundRules.condition(round)), false);
            return 1;
        }))));
        root.then(Commands.literal("votacion").then(Commands.literal("iniciar").executes(ctx -> {
            BuildAttackState.beginVoting();
            ctx.getSource().getServer().getPlayerList().broadcastSystemMessage(Component.literal("BUILD ATTACK | ¡Comienza la votación!"), false); return 1;
        })));
        root.then(Commands.literal("votar").then(Commands.argument("puntuacion", IntegerArgumentType.integer(1,9)).executes(ctx -> {
            ServerPlayer player = ctx.getSource().getPlayerOrException(); int score = IntegerArgumentType.getInteger(ctx,"puntuacion");
            boolean ok = BuildAttackState.vote(player, score);
            player.sendSystemMessage(Component.literal(ok ? "Voto registrado: " + score + "/9." : "No puedes votar ahora."));
            return ok ? 1 : 0;
        })));
        root.then(Commands.literal("detener").executes(ctx -> { BuildAttackState.stop(); ctx.getSource().sendSuccess(() -> Component.literal("BuildAttack pausado."), true); return 1; }));
        root.then(Commands.literal("continuar").executes(ctx -> { BuildAttackState.resume(); ctx.getSource().sendSuccess(() -> Component.literal("BuildAttack reanudado."), true); return 1; }));
        root.then(Commands.literal("finalizar").executes(ctx -> { BuildAttackState.finish(); ctx.getSource().sendSuccess(() -> Component.literal("BuildAttack finalizado."), true); return 1; }));
        root.then(Commands.literal("creativo").then(Commands.literal("bloquear").executes(ctx -> { BuildAttackState.setCreativePageLocked(true); ctx.getSource().sendSuccess(() -> Component.literal("Indicador de bloqueo creativo activado; aún no restringe la interfaz."), true); return 1; }))
            .then(Commands.literal("desbloquear").executes(ctx -> { BuildAttackState.setCreativePageLocked(false); ctx.getSource().sendSuccess(() -> Component.literal("Bloqueo creativo desactivado."), true); return 1; })));
        root.then(Commands.literal("reglas").then(Commands.argument("ronda", IntegerArgumentType.integer(1,6)).executes(ctx -> {
            int r = IntegerArgumentType.getInteger(ctx,"ronda");
            String mode = RoundRules.isIndividual(r) ? "Individual" : RoundRules.pairs(r) + " parejas";
            ctx.getSource().sendSuccess(() -> Component.literal("Ronda " + r + " | " + mode + " | " + RoundRules.players(r) + " jugadores | -" + RoundRules.eliminated(r) + " eliminados | Quedan " + RoundRules.remaining(r) + " | " + RoundRules.condition(r)), false); return 1;
        })));
        root.then(Commands.literal("estado").executes(ctx -> {
            int r = BuildAttackState.getCurrentRound();
            ctx.getSource().sendSuccess(() -> Component.literal("Estado: " + BuildAttackState.getPhase() + " | Ronda: " + r + " | Tiempo: " + BuildAttackState.getSecondsRemaining() + "s"), false); return 1;
        }));
        event.getDispatcher().register(root);
    }
}
