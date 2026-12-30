package com.buildattack.data;

/** Reglas oficiales de participantes y eliminaciones de BuildAttack. */
public final class RoundRules {
    private static final int[] PLAYERS = {96, 80, 64, 48, 20, 10};
    private static final int[] ELIMINATED = {16, 16, 16, 28, 10, 9};
    private static final String[] CONDITIONS = {
        "NORMAL", "DALTÓNICOS", "COMO EN LOS VIEJOS TIEMPOS (BLANCO Y NEGRO)",
        "SIN BLOQUES DE COLORES", "NORMAL", "NORMAL"
    };
    private RoundRules() {}
    public static int players(int round) { check(round); return PLAYERS[round - 1]; }
    public static int eliminated(int round) { check(round); return ELIMINATED[round - 1]; }
    public static int remaining(int round) { return players(round) - eliminated(round); }
    public static int pairs(int round) { check(round); return round <= 4 ? PLAYERS[round - 1] / 2 : 0; }
    public static boolean isIndividual(int round) { check(round); return round >= 5; }
    public static String condition(int round) { check(round); return CONDITIONS[round - 1]; }
    private static void check(int round) {
        if (round < 1 || round > 6) throw new IllegalArgumentException("La ronda debe estar entre 1 y 6");
    }
}
