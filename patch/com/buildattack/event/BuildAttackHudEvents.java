package com.buildattack.event;

import com.buildattack.data.BuildAttackState;
import com.buildattack.data.RoundRules;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** HUD de ronda y cronómetro enviado por el servidor a la barra de acción. */
@Mod.EventBusSubscriber
public final class BuildAttackHudEvents {
    private static int ticks;
    private static BuildAttackState.Phase previous = BuildAttackState.Phase.IDLE;
    private BuildAttackHudEvents() {}
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        BuildAttackState.Phase phase = BuildAttackState.getPhase();
        if (phase != previous) {
            previous = phase;
            if (phase == BuildAttackState.Phase.VOTING)
                event.getServer().getPlayerList().broadcastSystemMessage(Component.literal("★ BUILD ATTACK | ¡VOTACIÓN ABIERTA! Usa /buildattack votar 1-9").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
        }
        if (phase != BuildAttackState.Phase.BUILDING || ++ticks < 20) return;
        ticks = 0; BuildAttackState.tickSecond();
        int r = BuildAttackState.getCurrentRound(), time = BuildAttackState.getSecondsRemaining();
        Component hud = Component.literal("✂ BUILD ATTACK  ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
            .append(Component.literal("RONDA " + r + "/6  ").withStyle(ChatFormatting.YELLOW))
            .append(Component.literal(String.format("%02d:%02d", time / 60, time % 60) + "  ").withStyle(time <= 60 ? ChatFormatting.RED : ChatFormatting.WHITE))
            .append(Component.literal(RoundRules.condition(r)).withStyle(ChatFormatting.AQUA));
        event.getServer().getPlayerList().getPlayers().forEach(p -> p.sendSystemMessage(hud, true));
        if (time == 0) {
            BuildAttackState.beginVoting();
            event.getServer().getPlayerList().broadcastSystemMessage(Component.literal("BUILD ATTACK | ¡Se acabó el tiempo! Comienza la votación."), false);
        }
    }
}
