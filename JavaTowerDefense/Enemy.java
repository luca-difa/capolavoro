package towerdefense;

import java.awt.*;

/*
Singola unità nemica. Quattro tipi:
  NORMAL — cammina verso la torre, infligge danno da contatto
  FAST   — diamante con pochi HP, si muove molto più veloce
  TANK   — quadrato con molti HP, lento ma colpisce forte
  BOSS   — HP enormi, quadrato, appare primo ogni BOSS_INTERVAL ondate

Tutte le stats scalano +15% per ondata. Il burn DoT mantiene il tasso più alto applicato.
*/
public class Enemy {

    public enum Type { NORMAL, FAST, TANK, BOSS }

    // Campi
    public Type   type;
    public double x, y;
    private double hp;
    private double speed;
    // Danno inflitto alla torre al contatto
    private double contactDmg;
    private long   coinReward;
    private double pullDropChance;
    private int    radius;

    // Danno al secondo del burn (0 se non in fiamme)
    private double burnDps = 0;

    public boolean dead         = false;
    public boolean reachedTower = false;


    // Factory
    // Crea un nemico del tipo richiesto con le stats scalate per l'ondata corrente
    public static Enemy create(Type type, int wave) {
        Enemy e  = new Enemy();
        e.type   = type;
        // Moltiplicatore +15% per ogni ondata oltre la prima
        double ws = 1.0 + (wave - 1) * 0.15;

        switch (type) {
            case NORMAL -> { e.hp = 10  * ws; e.speed = 34; e.contactDmg = 3  * ws; e.coinReward = 2  + wave / 5; e.radius = 7;  }
            case FAST   -> { e.hp = 6   * ws; e.speed = 75; e.contactDmg = 2  * ws; e.coinReward = 2  + wave / 5; e.radius = 5;  }
            case TANK   -> { e.hp = 38  * ws; e.speed = 13; e.contactDmg = 8  * ws; e.coinReward = 6  + wave / 2; e.radius = 12; }
            case BOSS   -> { e.hp = 130 * ws; e.speed = 18; e.contactDmg = 18 * ws; e.coinReward = 20 + wave * 2; e.radius = 18; }
        }
        e.pullDropChance = Constants.PULL_DROP_CHANCE;
        return e;
    }


    // Aggiornamento per tick
    public void update(double tx, double ty, double dt, Tower tower) {
        if (dead) return;

        // Applica danno da burn se attivo
        if (burnDps > 0) {
            hp -= burnDps * dt;
            if (hp <= 0) { dead = true; return; }
        }

        // Movimento verso la torre; danno da contatto all'arrivo
        double dx = tx - x, dy = ty - y;
        double dist = Math.sqrt(dx * dx + dy * dy);

        if (dist > radius + 2) {
            x += (dx / dist) * speed * dt;
            y += (dy / dist) * speed * dt;
        } else {
            tower.takeDamage(contactDmg);
            reachedTower = true;
            dead = true;
        }
    }

    // Il burn rate sale soltanto — mantiene sempre il tasso più alto applicato
    public void takeDamage(double dmg, double burnDps) {
        hp -= dmg;
        if (burnDps > this.burnDps) this.burnDps = burnDps;
        if (hp <= 0) dead = true;
    }


    // Rendering
    // Cerchio = Normal, Diamante = Fast, Quadrato = Tank/Boss
    // I nemici in fiamme ricevono una tinta arancione
    public void draw(Graphics2D g) {
        if (dead) return;

        // Colore base in base al tipo
        Color c = switch (type) {
            case FAST -> Constants.E_FAST;
            case TANK -> Constants.E_TANK;
            case BOSS -> Constants.E_BOSS;
            default   -> Constants.E_NORMAL;
        };

        // Tinta arancione se il burn è attivo (blend 40% verso arancio)
        if (burnDps > 0) c = new Color(
            (int)(c.getRed()   * 0.6 + 255 * 0.4),
            (int)(c.getGreen() * 0.6 + 120 * 0.4),
            (int)(c.getBlue()  * 0.6));

        g.setColor(c);
        g.setStroke(new BasicStroke(1f));

        // Forma diversa per ogni tipo
        switch (type) {
            case TANK, BOSS -> g.fillRect((int)(x - radius), (int)(y - radius), radius * 2, radius * 2);
            case FAST -> {
                // Diamante: quattro vertici a 90° attorno al centro
                int[] xs = { (int)x, (int)(x - radius), (int)x, (int)(x + radius) };
                int[] ys = { (int)(y - radius), (int)y, (int)(y + radius), (int)y };
                g.fillPolygon(xs, ys, 4);
            }
            default -> g.fillOval((int)(x - radius), (int)(y - radius), radius * 2, radius * 2);
        }
    }


    // Accessors
    public boolean isDead()            { return dead; }
    public int     getRadius()         { return radius; }
    public long    getCoinReward()     { return coinReward; }
    public double  getPullDropChance() { return pullDropChance; }
}