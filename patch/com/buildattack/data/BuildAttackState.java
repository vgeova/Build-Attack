package com.buildattack.data;

import net.minecraft.server.level.ServerPlayer;
import java.util.*;

public final class BuildAttackState {
    private static final List<Plot> PLOTS = new ArrayList<>();
    private static final Map<UUID, Integer> PLAYER_PLOTS = new HashMap<>();
    private static final Map<UUID, Integer> VOTES = new HashMap<>();
    private static int nextPlotId = 1;
    private static int currentRound = 0;
    private static int durationMinutes = 0;
    private static int secondsRemaining = 0;
    private static Phase phase = Phase.IDLE;
    private static boolean creativePageLocked = false;
    public enum Phase { IDLE, BUILDING, VOTING, PAUSED, FINISHED }
    private BuildAttackState() {}
    public static Plot createPlot(int round, net.minecraft.core.BlockPos a, net.minecraft.core.BlockPos b) {
        Plot plot = new Plot(nextPlotId++, round, a, b); PLOTS.add(plot); return plot;
    }
    public static List<Plot> getPlots() { return Collections.unmodifiableList(PLOTS); }
    public static Plot getPlot(int id) { return PLOTS.stream().filter(p -> p.getId() == id).findFirst().orElse(null); }
    public static boolean deletePlot(int id) { return PLOTS.removeIf(p -> p.getId() == id); }
    public static int getCurrentRound() { return currentRound; }
    public static int getDurationMinutes() { return durationMinutes; }
    public static int getSecondsRemaining() { return secondsRemaining; }
    public static void tickSecond() { if (phase == Phase.BUILDING && secondsRemaining > 0) secondsRemaining--; }
    public static Phase getPhase() { return phase; }
    public static boolean isCreativePageLocked() { return creativePageLocked; }
    public static void setCreativePageLocked(boolean value) { creativePageLocked = value; }
    public static void start(int round, int minutes) {
        currentRound = round; durationMinutes = minutes; secondsRemaining = minutes * 60;
        phase = Phase.BUILDING; VOTES.clear(); PLAYER_PLOTS.clear();
    }
    public static void stop() { if (phase == Phase.BUILDING) phase = Phase.PAUSED; }
    public static void resume() { if (phase == Phase.PAUSED && secondsRemaining > 0) phase = Phase.BUILDING; }
    public static void finish() { phase = Phase.FINISHED; }
    public static void beginVoting() { if (phase == Phase.BUILDING) phase = Phase.VOTING; }
    public static boolean vote(ServerPlayer player, int score) {
        if (phase != Phase.VOTING || score < 1 || score > 9) return false;
        VOTES.put(player.getUUID(), score); return true;
    }
    public static Integer getVote(UUID player) { return VOTES.get(player); }
    public static void assignPlayer(UUID player, int plotId) { PLAYER_PLOTS.put(player, plotId); }
    public static Integer getPlayerPlot(UUID player) { return PLAYER_PLOTS.get(player); }
    public static Plot findPlotAt(net.minecraft.core.BlockPos pos, int round) {
        return PLOTS.stream().filter(p -> p.getRound() == round && p.containsXZ(pos)).findFirst().orElse(null);
    }
}
