package towerdefense;

import java.awt.Color;

/*
Tutte le costanti condivise del gioco.
*/
public class Constants {

    // Finestra
    public static final int    BORDER     = 4;
    public static final int    TOP_BAR_H  = 50;
    // Proporzione dello spazio dedicato al canvas di gioco rispetto alla finestra
    public static final double GAME_RATIO = 0.60;
    // Preset di dimensioni finestra [larghezza, altezza]
    public static final int[]   SMALL  = {270, 360};
    public static final int[]   MEDIUM = {360, 480};
    public static final int[]   LARGE  = {450, 600};
    public static final int[][] SIZES  = {SMALL, MEDIUM, LARGE};


    // Game loop
    public static final int    TICK_MS = 16;
    // Tick in secondi, usato per calcoli fisici frame-indipendenti
    public static final double TICK    = TICK_MS / 1000.0;


    // Stats base della torre
    public static final double BASE_DAMAGE     = 5.0;
    public static final double BASE_HP         = 50.0;
    public static final double BASE_FIRE_RATE  = 1.0;
    public static final double BASE_CRIT_RATE  = 0.05;
    public static final double BASE_CRIT_MULTI = 1.1;

    // Costo upgrade: BASE_COST × SCALE^livelloAttuale
    public static final int    UPGRADE_BASE_COST  = 10;
    public static final double UPGRADE_COST_SCALE = 1.18;

    // Guadagno flat per livello di upgrade
    public static final double UP_DMG_PER_LV  = 3.0;
    public static final double UP_HP_PER_LV   = 25.0;
    public static final double UP_FR_PER_LV   = 0.08;
    public static final double UP_CR_PER_LV   = 0.015;
    public static final double UP_CM_PER_LV   = 0.05;


    // Economia
    // Probabilità che un nemico lasci cadere una draw coin alla morte
    public static final double PULL_DROP_CHANCE = 0.05;
    public static final double RARE_CHANCE      = 0.10;
    public static final int    DRAW_COST        = 1;


    // Ondate
    // Nemici nella prima ondata, poi +WAVE_INC per ogni ondata successiva
    public static final int    WAVE_BASE     = 5;
    public static final int    WAVE_INC      = 2;
    // Ogni quante ondate appare un boss
    public static final int    BOSS_INTERVAL = 10;
    // Rigenerazione passiva: 0.5% degli HP massimi al secondo
    public static final double REGEN_RATE    = 0.005;


    // Palette dark mode
    public static final Color D_BG      = new Color(16,  16,  22);
    public static final Color D_PANEL   = new Color(26,  26,  34);
    public static final Color D_BORDER  = new Color(4,   4,   6);
    public static final Color D_TEXT    = new Color(220, 220, 225);
    public static final Color D_SUBTEXT = new Color(220, 220, 225);
    public static final Color D_ACCENT  = new Color(255, 200, 50);
    public static final Color D_BTN     = new Color(42,  42,  58);
    public static final Color D_TOWER   = new Color(100, 180, 255);
    public static final Color D_PROJ    = new Color(255, 230, 70);


    // Colori nemici
    public static final Color E_NORMAL = new Color(215, 75,  75);
    public static final Color E_FAST   = new Color(70,  210, 110);
    public static final Color E_TANK   = new Color(75,  95,  215);
    public static final Color E_BOSS   = new Color(255, 50,  190);
}