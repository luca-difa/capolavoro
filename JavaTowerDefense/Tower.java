package towerdefense;

import java.awt.*;
import java.util.*;
import java.util.List;

/*
La torre è il giocatore, ha 5 stats migliorabili.
La classe gestisce la vita e spara al nemico più vicino
*/
public class Tower {

    // Riferimenti alle variabili di stato del gioco e al sistema di carte
    private final GameState  state;
    private final CardSystem cards;

    // Index: 0=damage  1=maxHP  2=fireRate  3=critRate  4=critMultiplier
    public int[] lvl = new int[5];

    // Vita
    private double hp;
    // Cooldown
    private double shootCd = 0;

    // Lista proiettili per il rendering e la logica
    private final List<Projectile> projectiles = new ArrayList<>();

    public int tx, ty, hexR = 28; // Posizione e raggio della torre

    
    // Costruttore
    public Tower(GameState state, CardSystem cards) {
        this.state = state; this.cards = cards;
        hp = getMaxHp();
    }

    // Metodo di reset
    public void reset() {
        // Azzera tutti i livelli della torre
        Arrays.fill(lvl, 0);
        projectiles.clear();
        shootCd = 0;
        hp = getMaxHp();
    }

    // Statistiche
    // Getters di danni / hp / firerate / critrate / critmulti, contanti i moltiplicatori delle carte
    public double getDamage()    { return (Constants.BASE_DAMAGE    + lvl[0] * Constants.UP_DMG_PER_LV + cards.flatDmg())  * cards.dmgMult(); }
    public double getMaxHp()     { return (Constants.BASE_HP         + lvl[1] * Constants.UP_HP_PER_LV  + cards.flatHp())   * cards.hpMult(); }
    public double getFireRate()  { return (Constants.BASE_FIRE_RATE  + lvl[2] * Constants.UP_FR_PER_LV  + cards.flatFire()) * cards.fireMult(); }
    public double getCritRate()  { return Math.min(1.0, Constants.BASE_CRIT_RATE  + lvl[3] * Constants.UP_CR_PER_LV + cards.critRateBonus()); }
    public double getCritMulti() { return Constants.BASE_CRIT_MULTI + lvl[4] * Constants.UP_CM_PER_LV + cards.critMultiBonus(); }

    // Metodi gestione salute
    public double getCurrentHp()       { return hp; }
    public void   takeDamage(double d) { hp -= d; }
    public void   fullHeal()           { hp = getMaxHp(); }

    
    // Miglioramenti
    // Il prezzo dei miglioramenti scala esponenzialmente: BASE_COST × SCALE^currentLevel
    public long upgradeCost(int stat) {
        return (long)(Constants.UPGRADE_BASE_COST * Math.pow(Constants.UPGRADE_COST_SCALE, lvl[stat]));
    }

    // Metodo di upgrade, spende le monete e aumenta il livello dell'abilità
    public void upgrade(int stat) {
        if (state.spendCoins(upgradeCost(stat))) {
            lvl[stat]++;
            // L'upgrade agli hp cura
            if (stat == 1) hp = Math.min(hp + Constants.UP_HP_PER_LV * cards.hpMult(), getMaxHp());
        }
    }

    // Update ogni frame 
    public void update(List<Enemy> enemies) {
        double dt = Constants.TICK;
        // Se gli hp sono <= 0 la partita è persa.
        if (hp <= 0) return;

        // Rigenerazione passiva
        hp = Math.min(getMaxHp(), hp + getMaxHp() * Constants.REGEN_RATE * dt);

        // Se il cooldown è a zero spara al nemico più vicino
        shootCd -= dt;
        if (shootCd <= 0 && !enemies.isEmpty()) {
            Enemy t = nearest(enemies);
            if (t != null) { shoot(t); shootCd = 1.0 / getFireRate(); }
        }

        // Aggiorna e rimuove i proiettili se necessario
        projectiles.removeIf(p -> { p.update(enemies, dt); return !p.alive; });
    }

    // Calcola il nemico più vicino
    private Enemy nearest(List<Enemy> list) {
        Enemy best = null; double minD = Double.MAX_VALUE;
        // Ricerca del minimo
        for (Enemy e : list) {
            // Controlla se il nemico è morto
            if (e.isDead()) continue;
            // Calcola distanza
            double d = dist2(e.x, e.y, tx, ty);
            if (d < minD) { minD = d; best = e; }
        }
        return best;
    }

    // In base alle carte, inizializza il proiettile e i suoi effetti
    private void shoot(Enemy target) {
        // Getters delle carte
        int    shots  = cards.multishot();
        int    pierce = cards.pierce();
        int    chain  = cards.chainLevel();
        double burn   = cards.burn();
        double dmg    = getDamage();
        // Genera se il colpo è critico o no in base a getCritRate()
        boolean crit  = Math.random() < getCritRate();
        if (crit) dmg *= getCritMulti();

        // Calcola direzione e velocità proiettile
        double bx = target.x - tx, by = target.y - ty;
        double bd = Math.sqrt(bx * bx + by * by);
        double ndx = bx / bd, ndy = by / bd;
        double spd = 200.0;

        // Spara (ciclo causa multishot)
        for (int i = 0; i < shots; i++) {
            // Apertura a ventaglio dei proiettili
            double spread = shots > 1 ? Math.toRadians((i - (shots - 1) / 2.0) * 11.0) : 0;
            double cos = Math.cos(spread), sin = Math.sin(spread);
            // Aggiunge alla lista di proiettili un oggetto di classe Projectile
            projectiles.add(new Projectile(
                // Posizione di inizio (la torre)
                tx, ty,
                (ndx * cos - ndy * sin) * spd,
                (ndx * sin + ndy * cos) * spd,
                dmg, pierce, chain, burn, crit, spd
            ));
        }
    }


    // Grafica
    public void draw(Graphics2D g) {
        for (Projectile p : projectiles) p.draw(g);

        // Disegna l'esagono
        int[] xs = new int[6], ys = new int[6];
        for (int i = 0; i < 6; i++) {
            double a = Math.toRadians(60 * i - 30);
            xs[i] = tx + (int)(hexR * Math.cos(a));
            ys[i] = ty + (int)(hexR * Math.sin(a));
        }
        g.setColor(state.towerCol());
        g.fillPolygon(xs, ys, 6);
    }

    // Helper per la distanza
    private static double dist2(double ax, double ay, double bx, double by) {
        double dx = ax - bx, dy = ay - by; return dx * dx + dy * dy;
    }

    // CLASSE PROIETTILE
    /*
    3 modalità:
    Pierce: passa attraverso N nemici
    Chain: cambia direzione verso il nemico più vicino
    Normal: colpisce e sparisce
    */
    public class Projectile {

        // Posizione e velocità in x e y
        public double  x, y;
        private double vx, vy;
        // Danno
        private final double  damage;
        // Variabili per pierce e chain, indicano quanti rimbalzi / attraversamenti rimandono
        private int    pierceLeft;
        private int    chainLeft;
        // Danno da burn
        private final double  burn;
        // Flag per danno critico
        private final boolean crit;
        // Velocità
        private final double  speed;
        // Se ha / non ha esaurito il suo time to live
        public boolean alive = true;
        // Lista dei nemici che ha colpito (più di uno se chain / pierce)
        private final Set<Enemy> hit  = new HashSet<>();
        // Tick di gioco a cui è sopravvissuto
        private int              life = 0;
        // Tick di gioco massimi
        private static final int MAX_LIFE = 150;

        // Costruttore
        Projectile(double x, double y, double vx, double vy,
                   double damage, int pierce, int chain,
                   double burn, boolean crit, double speed) {
            this.x = x; this.y = y; this.vx = vx; this.vy = vy;
            this.damage = damage; this.pierceLeft = pierce; this.chainLeft = chain;
            this.burn = burn; this.crit = crit; this.speed = speed;
        }


        // Aggiornamento
        void update(List<Enemy> enemies, double dt) {
            // Aggiornamento posizione in base alla velocità
            x += vx * dt; y += vy * dt;
            // Aumento tick di vita; se > MAX_LIFE sparisce
            if (++life > MAX_LIFE) { alive = false; return; }

            // Cicla su tutti i nemici presenti
            for (Enemy e : enemies) {
                // Se un nemico è morto e il proiettile l'ha colpito l'iterazione salta
                if (e.isDead() || hit.contains(e)) continue;
                
                // Controlla la distanza da ogni nemico con 4px di margine
                double dx = e.x - x, dy = e.y - y;
                double r2 = e.getRadius() + 4.0; 
                
                // Se colpisce aggiunge il nemico al set "hit" e lo danneggia
                // eventuale redirect se chain è attivo
                if (dx * dx + dy * dy < r2 * r2) {
                    hit.add(e);
                    e.takeDamage(damage, burn);
                    if      (chainLeft  > 0) { chainLeft--;  redirectNearest(enemies); }
                    else if (pierceLeft > 0) { pierceLeft--; }
                    else                     { alive = false; }
                    return; // una collisione per tick
                }
            }
        }

        // Cambia la direzione del proiettile dopo che ha "rimbalzato" sul nemico (se chain è attivo)
        private void redirectNearest(List<Enemy> enemies) {
            Enemy best = null; double minD = Double.MAX_VALUE;
            for (Enemy e : enemies) {
                if (e.isDead() || hit.contains(e)) continue;
                double dx = e.x - x, dy = e.y - y, d = dx * dx + dy * dy;
                if (d < minD) { minD = d; best = e; }
            }
            if (best != null) {
                double dx = best.x - x, dy = best.y - y, d = Math.sqrt(minD);
                if (d > 0) { vx = (dx / d) * speed; vy = (dy / d) * speed; }
            } else { alive = false; }
        }


        // Draw override
        void draw(Graphics2D g) {
            // Se è critico cambia il colore
            Color base = crit ? new Color(255, 110, 30) : state.proj();
            int sz = crit ? 7 : 5;
            g.setColor(base);
            g.fillOval((int)(x - sz / 2), (int)(y - sz / 2), sz, sz);
        }
    }
}