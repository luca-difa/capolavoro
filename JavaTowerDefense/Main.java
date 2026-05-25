package towerdefense;

import javax.swing.*;

/*
    Main. Inizializza e collega tutti i sistemi, poi avvia il loop principale
    Ogni frame: aggiorna le ondate, aggiorna la torre (giocatore), controlla lo stato 
    del giocatore e fa il repainting dei panels
*/
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            // SISTEMI
            // Manager stato partita
            GameState state = new GameState();
            // Manager per l'uso delle carte
            CardSystem cards = new CardSystem();
            // La torre (giocatore)
            Tower tower = new Tower(state, cards);
            // Manager per le ondate (waves)
            WaveManager waves = new WaveManager(state, tower);
            
            // 
            state.tower = tower;
            state.cardSystem = cards;
            state.waveManager = waves;

            // UI
            // Pannello di display torre e nemici
            GamePanel gamePanel = new GamePanel(state, tower, waves);
            // Pannello di display carte e powerups
            BottomPanel bottomPanel = new BottomPanel(state, tower, cards);
            // Frame di display dell'intera app (usa i pannelli come argomenti)
            AppFrame frame = new AppFrame(state, gamePanel, bottomPanel);

            frame.setVisible(true);
            bottomPanel.refresh();

            // Game loop
            Timer loop = new Timer(Constants.TICK_MS, e -> {
                if (state.gameAlive && !state.paused) {
                    waves.update();
                    tower.update(waves.getEnemies());
                    if (tower.getCurrentHp() <= 0) state.gameAlive = false;
                }
                gamePanel.repaint();
                bottomPanel.refresh();
            });
            loop.start();
        });
    }
}