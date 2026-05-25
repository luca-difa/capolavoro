package towerdefense;

import java.awt.Color;

public class GameState {

    // Stato della partita (flag pausa, avvio partita e vita giocatore)
    public boolean gameAlive   = false;
    public boolean gameStarted = false;
    public boolean paused      = false;

    // Progressi in ondate e monete
    public int  wave      = 0;
    public long coins     = 0;
    public int  drawCoins = 0;

    // Personalizzazione UI
    public int sizeIndex = 1;  // 0=S 1=M 2=L
    public int corner    = 0;  // 0=BR 1=BL 2=TR 3=TL

    // Riferimenti al giocatore e ai sottosistemi (WaveManager e CardSystem)
    public Tower       tower;
    public CardSystem  cardSystem;
    public WaveManager waveManager;

    // Metodi per lo start e stop della partita
    public void startGame() {
        wave = 0; coins = 0; drawCoins = 0;
        gameAlive = true; gameStarted = true; paused = false;
        if (tower       != null) tower.reset();
        if (waveManager != null) waveManager.reset();
    }
    // Questo metodo resetta la partita
    public void stopGame() {
        gameAlive = false; gameStarted = false; paused = false;
        wave = 0; coins = 0; drawCoins = 0;
        if (tower       != null) tower.reset();
        if (waveManager != null) waveManager.reset();
    }
    
    // Metodi di gestione monete
    public void    addCoins(long n)      { coins += n; }
    public boolean spendCoins(long n)    { if (coins >= n)     { coins     -= n; return true; } return false; }
    public void    addPullCoins(int n)   { drawCoins += n; }
    public boolean spendPullCoins(int n) { if (drawCoins >= n) { drawCoins -= n; return true; } return false; }
    
    // Getter palette
    public Color bg()       { return Constants.D_BG;      }
    public Color panel()    { return Constants.D_PANEL;   }
    public Color border()   { return Constants.D_BORDER;  }
    public Color text()     { return Constants.D_TEXT;    }
    public Color subtext()  { return Constants.D_SUBTEXT; }
    public Color accent()   { return Constants.D_ACCENT;  }
    public Color btn()      { return Constants.D_BTN;     }
    public Color towerCol() { return Constants.D_TOWER;   }
    public Color proj()     { return Constants.D_PROJ;    }
}