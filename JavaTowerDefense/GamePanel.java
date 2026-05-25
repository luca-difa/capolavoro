package towerdefense;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/*
Canvas di gioco — ridisegna tutto ad ogni tick.
Imposta i riferimenti spaziali (posizione torre, raggio esagono, dimensioni pannello)
che Tower e WaveManager usano per scalare la loro geometria. Nessuna logica di gioco qui.
*/
public class GamePanel extends JPanel {

    // Riferimenti allo stato di gioco, alla torre e al gestore delle ondate
    private final GameState   state;
    private final Tower       tower;
    private final WaveManager waves;

    // Costruttore
    public GamePanel(GameState state, Tower tower, WaveManager waves) {
        this.state = state; this.tower = tower; this.waves = waves;
        setOpaque(false);
    }


    // Rendering
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        // Abilita antialiasing per grafica e testo
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();

        // Sfondo
        g2.setColor(state.bg());
        g2.fillRect(0, 0, w, h);

        // Aggiorna i riferimenti spaziali così la geometria scala con la finestra
        tower.hexR   = Math.max(10, (int)(w / 10 * 0.60));
        tower.tx     = w / 2;
        tower.ty     = h / 2;
        waves.panelW = w; waves.panelH = h;
        waves.towerX = tower.tx; waves.towerY = tower.ty;

        // Schermata idle — mostra torre e titolo prima che la partita inizi
        if (!state.gameStarted) {
            tower.draw(g2);
            drawIdleScreen(g2, w, h);
            g2.dispose();
            return;
        }

        // Partita attiva
        // Disegna nemici e torre
        List<Enemy> enemies = waves.getEnemies();
        for (Enemy e : enemies) e.draw(g2);
        tower.draw(g2);

        // Overlay in ordine di priorità
        if (waves.betweenWaves) drawWaveClear(g2, w, h);
        if (!state.gameAlive)   drawGameOver(g2, w, h);
        else if (state.paused)  drawPaused(g2, w, h);
        // HUD sempre visibile sopra tutto
        drawHUD(g2, w, h);

        g2.dispose();
    }


    // HUD
    private void drawHUD(Graphics2D g2, int w, int h) {
        // Badge ondata — in alto al centro
        g2.setFont(new Font("SansSerif", Font.BOLD, 17));
        String wt = "Wave " + state.wave;
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(wt) + 14;
        g2.setColor(new Color(0, 0, 0, 130));
        g2.fillRoundRect(w / 2 - tw / 2, 4, tw, 22, 6, 6);
        g2.setColor(state.text());
        g2.drawString(wt, w / 2 - fm.stringWidth(wt) / 2, 21);

        // Blocco economia — in basso a sinistra
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        fm = g2.getFontMetrics();
        // Larghezza del pannello calcolata sul testo più lungo
        int eW = Math.max(Math.max(fm.stringWidth("Coins " + state.coins),
                          fm.stringWidth("Draw Coins " + state.drawCoins)) + 20, 110);
        g2.setColor(new Color(0, 0, 0, 130));
        g2.fillRoundRect(4, h - 42, eW, 40, 6, 6);
        g2.setColor(state.accent());
        g2.drawString("Coins " + state.coins, 10, h - 24);
        g2.setColor(new Color(100, 210, 255));
        g2.drawString("Draw Coins " + state.drawCoins, 10, h - 5);

        // Barra HP — in basso a destra
        drawHpBar(g2, w, h);
    }

    private void drawHpBar(Graphics2D g2, int w, int h) {
        double hp    = tower.getCurrentHp();
        double maxHp = tower.getMaxHp();
        // Rapporto vita attuale / vita massima, mai negativo
        double ratio = Math.max(0, hp / maxHp);
        int bw = 112, bh = 40, bx = w - bw - 4, by = h - bh - 2;

        // Sfondo del pannello HP
        g2.setColor(new Color(0, 0, 0, 130));
        g2.fillRoundRect(bx, by, bw, bh, 6, 6);

        // Etichetta "HP"
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.setColor(state.subtext());
        g2.drawString("HP", bx + 5, by + 12);

        // Track della barra, poi riempimento: verde → giallo → rosso in base alla vita
        int tx = bx + 5, ty2 = by + 14, barW = bw - 10, barH = 8;
        g2.setColor(new Color(20, 20, 20, 200));
        g2.fillRoundRect(tx, ty2, barW, barH, 3, 3);
        Color hpC = ratio > 0.5  ? new Color(55, 195, 65)
                  : ratio > 0.25 ? new Color(210, 175, 0)
                  :                new Color(210, 50, 50);
        g2.setColor(hpC);
        g2.fillRoundRect(tx, ty2, Math.max(0, (int)(barW * ratio)), barH, 3, 3);

        // Valori esatti di HP sotto la barra
        String hpStr = (int)hp + " / " + (int)maxHp;
        g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(state.text());
        g2.drawString(hpStr, bx + (bw - fm.stringWidth(hpStr)) / 2, by + bh - 3);
    }


    // Schermate overlay
    private void drawWaveClear(Graphics2D g2, int w, int h) {
        // Messaggio centrato sopra la torre
        g2.setFont(new Font("SansSerif", Font.BOLD, 19));
        String msg = "Wave " + state.wave + " cleared!";
        FontMetrics fm = g2.getFontMetrics();
        int mx = w / 2 - fm.stringWidth(msg) / 2;
        int my = tower.ty - tower.hexR - 22;
        g2.setColor(new Color(0, 0, 0, 130));
        g2.fillRoundRect(mx - 8, my - 16, fm.stringWidth(msg) + 16, 22, 8, 8);
        g2.setColor(new Color(75, 225, 95));
        g2.drawString(msg, mx, my);
    }

    private void drawGameOver(Graphics2D g2, int w, int h) {
        // Overlay scuro sull'intera finestra
        g2.setColor(new Color(0, 0, 0, 175));
        g2.fillRect(0, 0, w, h);
        int cy = h / 2 - 22;

        // Titolo "GAME OVER" in rosso
        g2.setFont(new Font("SansSerif", Font.BOLD, 28));
        FontMetrics fm = g2.getFontMetrics();
        String go = "GAME OVER";
        g2.setColor(new Color(220, 55, 55));
        g2.drawString(go, w / 2 - fm.stringWidth(go) / 2, cy);

        // Ondate sopravvissute (con plurale condizionale)
        g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
        fm = g2.getFontMetrics();
        String ws = "Survived " + state.wave + " wave" + (state.wave == 1 ? "" : "s");
        g2.setColor(state.text());
        g2.drawString(ws, w / 2 - fm.stringWidth(ws) / 2, cy + 24);

        // Suggerimento per ricominciare
        g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
        fm = g2.getFontMetrics();
        String hint = "Press RESTART to play again";
        g2.setColor(state.subtext());
        g2.drawString(hint, w / 2 - fm.stringWidth(hint) / 2, cy + 44);
    }

    private void drawPaused(Graphics2D g2, int w, int h) {
        // Overlay semitrasparente + scritta centrata
        g2.setColor(new Color(0, 0, 0, 110));
        g2.fillRect(0, 0, w, h);
        g2.setFont(new Font("SansSerif", Font.BOLD, 26));
        FontMetrics fm = g2.getFontMetrics();
        String msg = "PAUSED";
        g2.setColor(new Color(200, 200, 210, 230));
        g2.drawString(msg, w / 2 - fm.stringWidth(msg) / 2, h / 2);
    }

    private void drawIdleScreen(Graphics2D g2, int w, int h) {
        // Titolo sopra la torre, sottotitolo sotto
        g2.setFont(new Font("SansSerif", Font.BOLD, 21));
        FontMetrics fm = g2.getFontMetrics();
        String title = "Java Tower Defense";
        g2.setColor(state.accent());
        g2.drawString(title, w / 2 - fm.stringWidth(title) / 2, tower.ty - tower.hexR - 26);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        fm = g2.getFontMetrics();
        String sub = "Press START to begin";
        g2.setColor(state.subtext());
        g2.drawString(sub, w / 2 - fm.stringWidth(sub) / 2, tower.ty + tower.hexR + 22);
    }
}