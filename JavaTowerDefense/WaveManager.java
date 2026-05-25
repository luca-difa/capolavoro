package towerdefense;

import java.util.*;

/*
Gestisce i nemici e le ondate
Spawn nemici a intervallo regolare e intercetta il completamento dell'ondata
3 sec tra le wave
Boss ogni 10
*/
public class WaveManager {

    // Riferimenti a GameState e alla torre
    private final GameState state;
    private final Tower     tower;

    // Lista nemici e coda di spawn
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Enemy> spawnQ  = new ArrayList<>();

    // Timer di spawn
    private double spawnTimer    = 0;
    private double spawnInterval = 0.7;

    // Flag booleane di stato dell'ondata
    private boolean waveActive   = false;
    public  boolean betweenWaves = false; // read by GamePanel to show "Wave cleared" banner
    private double  betweenTimer = 0;
    private static final double BETWEEN_DELAY = 3.0;

    // Dimensioni torre per la grafica
    public int panelW = 360, panelH = 260;
    public int towerX = 180, towerY = 55;
    
    // Costruttore
    public WaveManager(GameState state, Tower tower) {
        this.state = state; this.tower = tower;
    }

    // Metodo di reset
    public void reset() {
        // Reset liste, code e flag booleani
        enemies.clear(); spawnQ.clear();
        waveActive = false; betweenWaves = false; betweenTimer = 0;
        launchNextWave();
    }

    // Update ogni tick
    public void update() {
        if (!state.gameAlive) return;
        double dt = Constants.TICK;

        // cd tra le wave
        if (betweenWaves) {
            betweenTimer -= dt;
            if (betweenTimer <= 0) launchNextWave();
            return;
        }

        // Spawna seguendo la coda
        if (!spawnQ.isEmpty()) {
            spawnTimer -= dt;
            if (spawnTimer <= 0) {
                Enemy e = spawnQ.remove(0);
                placeAtEdge(e);
                enemies.add(e);
                spawnTimer = spawnInterval;
            }
        }

        // Update dei nemici e aggiunge monete all'uccisione
        for (Enemy e : enemies) {
            e.update(towerX, towerY, dt, tower);
            if (e.isDead() && !e.reachedTower) {
                state.addCoins(e.getCoinReward());
                if (Math.random() < e.getPullDropChance()) state.addPullCoins(1);
            }
        }
        enemies.removeIf(Enemy::isDead);

        // Wave-clear se il giocatore ha ucciso tutti i nemici
        if (waveActive && spawnQ.isEmpty() && enemies.isEmpty()) {
            waveActive = false;
            if (state.wave % Constants.BOSS_INTERVAL == 0) tower.fullHeal(); // boss wave bonus
            betweenWaves = true;
            betweenTimer = BETWEEN_DELAY;
        }
    }

    // Creazione wave
    private void launchNextWave() {
        state.wave++;
        spawnQ.clear(); enemies.clear();

        int count      = Constants.WAVE_BASE + (state.wave - 1) * Constants.WAVE_INC;
        boolean isBoss = (state.wave % Constants.BOSS_INTERVAL == 0);

        for (int i = 0; i < count; i++) {
            Enemy.Type t;
            if (isBoss && i == 0) {
                t = Enemy.Type.BOSS;
            } else {
                double r = Math.random();
                if      (r < 0.15) t = Enemy.Type.TANK;
                else if (r < 0.30) t = Enemy.Type.FAST;
                else               t = Enemy.Type.NORMAL;
            }
            spawnQ.add(Enemy.create(t, state.wave));
        }

        waveActive = true; betweenWaves = false;
        spawnTimer = 0.2; spawnInterval = 0.7;
    }

    // Spawn dei nemici
    private void placeAtEdge(Enemy e) {
        int side = (int)(Math.random() * 4);
        int pad  = 8;
        switch (side) {
            case 0 -> { e.x = rndInRange(pad, panelW - pad); e.y = pad;           } // top
            case 1 -> { e.x = rndInRange(pad, panelW - pad); e.y = panelH - pad;  } // bottom
            case 2 -> { e.x = pad;          e.y = rndInRange(pad, panelH - pad);  } // left
            default-> { e.x = panelW - pad; e.y = rndInRange(pad, panelH - pad);  } // right
        }
    }

    // Metodo random
    private double rndInRange(int lo, int hi) { return lo + Math.random() * (hi - lo); }

    // getter lista nemici
    public List<Enemy> getEnemies() { return enemies; }
}