package towerdefense;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

/*
Pannello inferiore diviso in due tab:
  Upgrades — cinque righe di stat, ognuna con etichetta valore corrente e bottone UP
  Cards    — bottone DRAW più la collezione permanente a due colonne

refresh() viene chiamato ad ogni tick per mantenere tutto sincronizzato.
*/
public class BottomPanel extends JPanel {

    // Riferimenti allo stato di gioco, alla torre e al sistema di carte
    private final GameState  state;
    private final Tower      tower;
    private final CardSystem cards;

    // Layout a schede per alternare tra tab Upgrades e Cards
    private final CardLayout cardLayout  = new CardLayout();
    private final JPanel     contentArea = new JPanel(cardLayout);

    // Nomi delle cinque stat mostrate nel tab Upgrades
    private static final String[] STAT_NAMES = {"Damage", "Max HP", "Fire Rate", "Crit Rate", "Crit DMG"};
    // Etichette e bottoni delle righe upgrade (uno per stat)
    private final JLabel[]  statLabels = new JLabel[5];
    private final JButton[] upgBtns    = new JButton[5];

    // Elementi del tab Cards
    private JLabel  drawCoinLbl;
    private JButton drawBtn;
    private JPanel  cardCenter;

    // Offerta attiva di 3 carte dopo un draw; null se nessun draw in corso
    private List<CardSystem.Card> offer = null;


    // Costruttore
    public BottomPanel(GameState state, Tower tower, CardSystem cards) {
        this.state = state; this.tower = tower; this.cards = cards;
        setLayout(new BorderLayout(0, 0));
        setOpaque(false);

        // Header con i due tab
        JPanel header = new JPanel(new BorderLayout(4, 0));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(2, 3, 0, 3));
        header.setPreferredSize(new Dimension(0, 24));

        JPanel tabs = new JPanel(new GridLayout(1, 2, 2, 0));
        tabs.setOpaque(false);
        JButton tabUpg = makeTabBtn("Upgrades");
        JButton tabCrd = makeTabBtn("Cards");
        // Cambio tab al click; il tab Cards aggiorna anche la collezione
        tabUpg.addActionListener(e -> cardLayout.show(contentArea, "UPG"));
        tabCrd.addActionListener(e -> { cardLayout.show(contentArea, "CARDS"); refreshCardCenter(); });
        tabs.add(tabUpg); tabs.add(tabCrd);
        header.add(tabs, BorderLayout.CENTER);

        // Registra i due pannelli nel CardLayout
        contentArea.setOpaque(false);
        contentArea.add(buildUpgradePanel(), "UPG");
        contentArea.add(buildCardPanel(),    "CARDS");

        add(header,      BorderLayout.NORTH);
        add(contentArea, BorderLayout.CENTER);
    }


    // Tab Upgrades
    private JPanel buildUpgradePanel() {
        JPanel p = new JPanel(new GridLayout(5, 1, 1, 1));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(2, 4, 2, 4));

        for (int i = 0; i < 5; i++) {
            final int idx = i;
            JPanel row = new JPanel(new BorderLayout(4, 0));
            row.setOpaque(false);

            statLabels[i] = new JLabel();
            statLabels[i].setFont(new Font("SansSerif", Font.PLAIN, 11));

            upgBtns[i] = new JButton("UP");
            upgBtns[i].setFont(new Font("SansSerif", Font.BOLD, 11));
            upgBtns[i].setFocusPainted(false); upgBtns[i].setBorderPainted(false);
            // L'altezza si adatta alla riga; la larghezza è fissa
            upgBtns[i].setPreferredSize(new Dimension(36, 999));
            upgBtns[i].setMargin(new Insets(0, 0, 0, 0));
            upgBtns[i].addActionListener(e -> { tower.upgrade(idx); refresh(); });

            row.add(statLabels[i], BorderLayout.CENTER);
            row.add(upgBtns[i],    BorderLayout.EAST);
            p.add(row);
        }
        return p;
    }


    // Tab Cards
    private JPanel buildCardPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(2, 4, 2, 4));

        // Riga in alto: bottone DRAW + contatore draw coin
        JPanel top = new JPanel(new BorderLayout(6, 0));
        top.setOpaque(false);

        drawBtn = new JButton("DRAW");
        drawBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        drawBtn.setFocusPainted(false); drawBtn.setBorderPainted(false);
        drawBtn.setPreferredSize(new Dimension(88, 22));
        drawBtn.setMinimumSize(new Dimension(88, 22));
        drawBtn.setMargin(new Insets(0, 0, 0, 0));
        drawBtn.addActionListener(e -> doDraw());

        drawCoinLbl = new JLabel("Draw Coins: 0");
        drawCoinLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        drawCoinLbl.setForeground(new Color(100, 210, 255));

        top.add(drawBtn,     BorderLayout.WEST);
        top.add(drawCoinLbl, BorderLayout.CENTER);

        // Area carte con scroll verticale
        cardCenter = new JPanel();
        cardCenter.setOpaque(false);

        JScrollPane scroll = new JScrollPane(cardCenter,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);

        p.add(top,    BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }


    // Logica draw
    private void doDraw() {
        // Blocca il draw se la partita non è iniziata o le coin non bastano
        if (!state.gameStarted) return;
        if (!state.spendPullCoins(Constants.DRAW_COST)) return;
        offer = cards.pull();
        showOffer();
    }

    // Mostra le 3 carte dell'offerta; scegliere una carta chiama collect() e torna alla collezione
    private void showOffer() {
        cardCenter.removeAll();
        cardCenter.setLayout(new GridLayout(1, 3, 4, 0));

        for (CardSystem.Card c : offer) {
            boolean isRare = c.rarity == CardSystem.Rarity.RARE;
            JButton btn = new JButton();
            btn.setLayout(new BorderLayout());
            btn.setFocusPainted(false); btn.setBorderPainted(true);
            // Sfondo viola scuro per le carte rare, colore standard per le comuni
            btn.setBackground(isRare ? new Color(55, 20, 85) : state.btn());
            btn.setForeground(isRare ? new Color(210, 160, 255) : state.text());

            String rareLbl = isRare ? "<font color='#CC88FF'>RARE</font><br>" : "";
            btn.setText("<html><center>" + rareLbl + "<b>" + c.name + "</b>"
                      + "<br><small>" + c.singleDesc() + "</small></center></html>");
            btn.setFont(new Font("SansSerif", Font.PLAIN, 11));
            btn.setMargin(new Insets(2, 2, 2, 2));
            // Al click: raccoglie la carta, azzera l'offerta e torna alla collezione
            btn.addActionListener(e -> { cards.collect(c); offer = null; refreshCardCenter(); });
            cardCenter.add(btn);
        }
        cardCenter.revalidate(); cardCenter.repaint();
    }


    // Vista collezione carte
    // Mostra l'offerta se attiva, altrimenti la collezione a due colonne
    private void refreshCardCenter() {
        if (offer != null) { showOffer(); return; }
        cardCenter.removeAll();
        cardCenter.setLayout(new GridLayout(1, 2, 6, 0));
        cardCenter.add(buildBuffColumn());
        cardCenter.add(buildTraitColumn());
        cardCenter.revalidate(); cardCenter.repaint();
    }

    // Colonna sinistra: totali flat e % per ogni stat
    private JPanel buildBuffColumn() {
        JPanel col = new JPanel(new GridLayout(0, 1, 0, 2));
        col.setOpaque(false);
        col.add(sectionHeader("Buffs"));
        col.add(buffRow("Damage",    totalBuff(CardSystem.CardType.C_DMG,        5,   " dmg", CardSystem.CardType.R_DMG_PCT, 8)));
        col.add(buffRow("Max HP",    totalBuff(CardSystem.CardType.C_HP,        30,   " HP",  CardSystem.CardType.R_HP_PCT,  8)));
        col.add(buffRow("Fire Rate", totalBuff(CardSystem.CardType.C_FIRERATE,   0.1, "/s",   CardSystem.CardType.R_FR_PCT,  6)));
        col.add(buffRow("Crit Rate", totalBuff(CardSystem.CardType.C_CRIT_RATE,  2,   "%",    CardSystem.CardType.R_CR_PCT,  4)));
        col.add(buffRow("Crit DMG",  totalBuff(CardSystem.CardType.C_CRIT_MULTI, 10,  "%",    CardSystem.CardType.R_CM_PCT,  8)));
        return col;
    }

    // Colonna destra: valori effettivi di pierce, chain, burn e multishot
    private JPanel buildTraitColumn() {
        JPanel col = new JPanel(new GridLayout(0, 1, 0, 2));
        col.setOpaque(false);
        col.add(sectionHeader("Traits"));

        int pierce    = cardLevel(CardSystem.CardType.R_PIERCE);
        int chain     = cardLevel(CardSystem.CardType.R_CHAIN);
        int burn      = cardLevel(CardSystem.CardType.R_BURN);
        int multishot = cardLevel(CardSystem.CardType.R_MULTISHOT);

        col.add(traitRow("Pierce",    pierce    == 0 ? "0" : pierce + " hits"));
        col.add(traitRow("Chain",     chain     == 0 ? "0" : "x" + chain));
        col.add(traitRow("Burn",      burn      == 0 ? "0" : (burn * 3) + "/s"));
        col.add(traitRow("Multishot", multishot == 0 ? "0" : (multishot + 1) + " shots"));
        return col;
    }


    // Costruttori di righe
    private JLabel sectionHeader(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(state.accent());
        l.setOpaque(true);
        l.setBackground(new Color(0, 0, 0, 60));
        l.setBorder(new EmptyBorder(1, 2, 1, 2));
        return l;
    }

    private JLabel buffRow(String name, String value) {
        // Grassetto se c'è un bonus attivo, grigio altrimenti
        boolean active = !value.equals("—");
        String val = active ? "<b>" + value + "</b>" : "<font color='#DCDCE1'>0</font>";
        JLabel l = new JLabel("<html><font color='#DCDCE1'>" + name + "</font>  " + val + "</html>");
        l.setFont(new Font("SansSerif", Font.PLAIN, 11));
        l.setForeground(state.text());
        l.setBorder(new EmptyBorder(1, 4, 1, 4));
        l.setOpaque(true); l.setBackground(state.panel());
        return l;
    }

    private JLabel traitRow(String name, String value) {
        // Viola se il trait è attivo, grigio se a zero
        boolean active = !value.equals("0");
        String nameCol = active ? "#CC88FF" : "#DCDCE1";
        String val     = active ? "<b><font color='#CC88FF'>" + value + "</font></b>"
                                : "<font color='#DCDCE1'>0</font>";
        JLabel l = new JLabel("<html><font color='" + nameCol + "'>" + name + "</font>  " + val + "</html>");
        l.setFont(new Font("SansSerif", Font.PLAIN, 11));
        l.setForeground(state.text());
        l.setBorder(new EmptyBorder(1, 4, 1, 4));
        l.setOpaque(true); l.setBackground(new Color(30, 10, 50));
        return l;
    }


    // Helper
    // Combina livelli flat e % in una stringa "+X  +Y%", oppure "—" se nessuno dei due è posseduto
    private String totalBuff(CardSystem.CardType flatType, double flatMult, String flatUnit,
                             CardSystem.CardType pctType, int pctMult) {
        int flat = cardLevel(flatType);
        int pct  = cardLevel(pctType);
        if (flat == 0 && pct == 0) return "—";

        StringBuilder sb = new StringBuilder();
        if (flat > 0) {
            sb.append("+");
            // Mostra intero se il risultato non ha decimali significativi
            if (flatMult == (int) flatMult) sb.append((int)(flat * flatMult));
            else sb.append(String.format("%.1f", flat * flatMult));
            sb.append(flatUnit);
        }
        if (pct > 0) { if (sb.length() > 0) sb.append("  "); sb.append("+").append(pct * pctMult).append("%"); }
        return sb.toString();
    }

    // Restituisce il livello di una carta dalla collezione, 0 se non posseduta
    private int cardLevel(CardSystem.CardType type) {
        for (CardSystem.Card c : cards.getCollection())
            if (c.type == type) return c.level;
        return 0;
    }


    // Aggiornamento per tick
    public void refresh() {
        setBackground(state.panel());

        // Tab Upgrades: aggiorna etichette e stato dei bottoni
        double[] vals = {
            tower.getDamage(), tower.getMaxHp(), tower.getFireRate(),
            tower.getCritRate() * 100, tower.getCritMulti() * 100
        };
        String[] fmt = {"%.1f", "%.0f", "%.2f/s", "%.1f%%", "%.0f%%"};

        for (int i = 0; i < 5; i++) {
            long    cost   = tower.upgradeCost(i);
            boolean canBuy = state.gameAlive && state.coins >= cost;
            String  val    = String.format(fmt[i], vals[i]);

            statLabels[i].setText(
                "<html><b>" + STAT_NAMES[i] + "</b>"
                + " <font color='#DCDCE1'>Lv" + tower.lvl[i] + "</font>"
                + "  " + val
                + "  <font color='#FFCC44'>C" + cost + "</font></html>"
            );
            statLabels[i].setForeground(state.text());
            // Bottone abilitato e colorato solo se si hanno abbastanza monete
            upgBtns[i].setEnabled(canBuy);
            upgBtns[i].setBackground(canBuy ? state.accent() : state.btn());
            upgBtns[i].setForeground(state.text());
        }

        // Tab Cards: aggiorna contatore e stato del bottone DRAW
        drawCoinLbl.setText("Draw Coins: " + state.drawCoins);
        boolean canDraw = state.drawCoins >= Constants.DRAW_COST;
        drawBtn.setEnabled(canDraw);
        drawBtn.setBackground(canDraw ? new Color(45, 140, 195) : state.btn());
        drawBtn.setForeground(Color.WHITE);

        // Aggiorna la collezione solo se non c'è un'offerta attiva
        if (offer == null) refreshCardCenter();
    }

    // Crea un bottone standard per i tab header
    private JButton makeTabBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 11));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setBackground(state.btn()); b.setForeground(state.text());
        return b;
    }
}