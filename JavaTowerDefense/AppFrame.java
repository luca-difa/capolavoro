package towerdefense;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;

/*
Finestra principale — senza decorazioni e sempre in primo piano.
Gestisce la barra di controllo, i preset S/M/L, l'aggancio agli angoli e il menu impostazioni.
*/
public class AppFrame extends JFrame {

    // Riferimenti allo stato di gioco e ai pannelli principali
    private final GameState   state;
    private final GamePanel   gamePanel;
    private final BottomPanel bottomPanel;

    private JPanel  mainWrapper;
    private JPanel  innerPanel;
    private JButton startBtn;
    private JButton pauseBtn;
    private JButton stopBtn;
    // Solo un menu impostazioni aperto alla volta
    private JDialog activeMenu = null;


    // Costruttore
    public AppFrame(GameState state, GamePanel gp, BottomPanel bp) {
        this.state = state; this.gamePanel = gp; this.bottomPanel = bp;
        setUndecorated(true);
        setAlwaysOnTop(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        buildUI();
        applySize(state.sizeIndex);
        snapToCorner(state.corner);
    }


    // Layout
    private void buildUI() {
        // mainWrapper dipinge il colore del bordo; EmptyBorder crea il gap visivo
        mainWrapper = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(state.border());
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainWrapper.setOpaque(true);

        innerPanel = new JPanel(new BorderLayout(0, 0)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(state.panel());
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        innerPanel.setOpaque(false);

        innerPanel.add(buildTopBar(),  BorderLayout.NORTH);
        innerPanel.add(gamePanel,      BorderLayout.CENTER);
        innerPanel.add(bottomPanel,    BorderLayout.SOUTH);

        int b = Constants.BORDER;
        mainWrapper.add(innerPanel, BorderLayout.CENTER);
        mainWrapper.setBorder(new EmptyBorder(b, b, b, b));
        setContentPane(mainWrapper);
    }

    // Barra superiore con GridBagLayout: [titolo] [glue] [START|PAUSE|STOP] [glue] [✕/☰]
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new GridBagLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(0, 6, 0, 4));
        bar.setPreferredSize(new Dimension(0, Constants.TOP_BAR_H));

        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor = GridBagConstraints.CENTER;
        gc.fill   = GridBagConstraints.NONE;
        gc.insets = new Insets(0, 0, 0, 0);

        // Titolo
        JLabel title = new JLabel("Java TD");
        title.setFont(new Font("SansSerif", Font.BOLD, 11));
        title.setForeground(state.accent());
        gc.gridx = 0; gc.weightx = 0;
        bar.add(title, gc);

        // Spaziatore sinistro
        gc.gridx = 1; gc.weightx = 1;
        bar.add(Box.createHorizontalGlue(), gc);

        // Bottoni di controllo
        startBtn = makeCtrlBtn("START", new Color(45, 155, 60));
        startBtn.addActionListener(e -> { state.startGame(); syncButtons(); redrawAll(); });

        pauseBtn = makeCtrlBtn("PAUSE", new Color(55, 115, 175));
        pauseBtn.setEnabled(false);
        pauseBtn.addActionListener(e -> { state.paused = !state.paused; syncButtons(); });

        stopBtn = makeCtrlBtn("STOP", new Color(160, 50, 50));
        stopBtn.setEnabled(false);
        stopBtn.addActionListener(e -> { state.stopGame(); syncButtons(); redrawAll(); });

        gc.weightx = 0; gc.insets = new Insets(0, 3, 0, 3);
        gc.gridx = 2; bar.add(startBtn, gc);
        gc.gridx = 3; bar.add(pauseBtn, gc);
        gc.gridx = 4; bar.add(stopBtn,  gc);

        // Spaziatore destro
        gc.gridx = 5; gc.weightx = 1; gc.insets = new Insets(0, 0, 0, 0);
        bar.add(Box.createHorizontalGlue(), gc);

        // Bottoni icona ✕ e ☰ impilati verticalmente
        JPanel rightBox = new JPanel(new GridLayout(2, 1, 0, 1));
        rightBox.setOpaque(false);
        rightBox.setPreferredSize(new Dimension(26, Constants.TOP_BAR_H));

        JButton closeBtn = makeIconBtn("✕");
        closeBtn.setForeground(new Color(220, 70, 70));
        closeBtn.addActionListener(e -> System.exit(0));

        JButton menuBtn = makeIconBtn("☰");
        menuBtn.setForeground(state.text());
        menuBtn.addActionListener(e -> toggleMenu());

        rightBox.add(closeBtn);
        rightBox.add(menuBtn);

        gc.gridx = 6; gc.weightx = 0;
        bar.add(rightBox, gc);
        return bar;
    }


    // Menu impostazioni
    // Apre il menu se chiuso, lo chiude se già aperto
    private void toggleMenu() {
        if (activeMenu != null && activeMenu.isVisible()) {
            activeMenu.dispose(); activeMenu = null; return;
        }
        activeMenu = buildMenu();
        activeMenu.setVisible(true);
    }

    private JDialog buildMenu() {
        JDialog dlg = new JDialog(this, false);
        dlg.setUndecorated(true);
        dlg.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) { activeMenu = null; }
        });

        JPanel mp = new JPanel();
        mp.setLayout(new BoxLayout(mp, BoxLayout.Y_AXIS));
        mp.setBackground(state.panel());
        mp.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(state.accent(), 1),
            new EmptyBorder(8, 12, 8, 12)
        ));

        // Titolo del menu
        JLabel menuTitle = new JLabel("MENU", SwingConstants.CENTER);
        menuTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        menuTitle.setForeground(state.accent());
        menuTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        mp.add(menuTitle);
        mp.add(Box.createVerticalStrut(7));

        // Selettore dimensione finestra
        JLabel szHdr = new JLabel("Window Size", SwingConstants.CENTER);
        szHdr.setFont(new Font("SansSerif", Font.BOLD, 11));
        szHdr.setForeground(state.subtext());
        szHdr.setAlignmentX(Component.CENTER_ALIGNMENT);
        mp.add(szHdr);
        mp.add(Box.createVerticalStrut(3));

        JPanel sizeRow = new JPanel(new GridLayout(1, 3, 3, 0));
        sizeRow.setOpaque(false);
        sizeRow.setMaximumSize(new Dimension(190, 26));
        sizeRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        String[] szLbls = {"S", "M", "L"};
        for (int i = 0; i < 3; i++) {
            final int si = i;
            // Il bottone del preset attivo ha il bordo evidenziato
            JButton b = makeToggleBtn(szLbls[i], state.sizeIndex == i);
            b.addActionListener(e -> {
                state.sizeIndex = si; applySize(si); snapToCorner(state.corner);
                dlg.dispose(); activeMenu = null;
            });
            sizeRow.add(b);
        }
        mp.add(sizeRow);
        mp.add(Box.createVerticalStrut(7));

        // Selettore angolo (griglia 2×2 che specchia gli angoli dello schermo)
        JLabel posHdr = new JLabel("Position", SwingConstants.CENTER);
        posHdr.setFont(new Font("SansSerif", Font.BOLD, 11));
        posHdr.setForeground(state.subtext());
        posHdr.setAlignmentX(Component.CENTER_ALIGNMENT);
        mp.add(posHdr);
        mp.add(Box.createVerticalStrut(3));

        JPanel cornerGrid = new JPanel(new GridLayout(2, 2, 3, 3));
        cornerGrid.setOpaque(false);
        cornerGrid.setMaximumSize(new Dimension(190, 56));
        cornerGrid.setAlignmentX(Component.CENTER_ALIGNMENT);
        // Gli id degli angoli sono disposti in ordine che corrisponde alla griglia visiva
        int[]    cids  = {3, 2, 1, 0};
        String[] clbls = {"Top Left", "Top Right", "Bot Left", "Bot Right"};
        for (int i = 0; i < 4; i++) {
            final int cid = cids[i];
            JButton b = makeToggleBtn(clbls[i], state.corner == cid);
            b.addActionListener(e -> {
                state.corner = cid; snapToCorner(cid);
                dlg.dispose(); activeMenu = null;
            });
            cornerGrid.add(b);
        }
        mp.add(cornerGrid);
        mp.add(Box.createVerticalStrut(7));

        JButton closeBtn = makeMenuBtn("Close Menu");
        closeBtn.addActionListener(e -> { dlg.dispose(); activeMenu = null; });
        mp.add(closeBtn);

        dlg.setContentPane(mp);
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        return dlg;
    }


    // Dimensionamento e aggancio angoli
    public void applySize(int idx) {
        int[] dim = Constants.SIZES[idx];
        setSize(dim[0], dim[1]);
        // Calcola le altezze dei pannelli in base alla proporzione GAME_RATIO
        int innerH  = dim[1] - Constants.BORDER * 2 - Constants.TOP_BAR_H;
        int gameH   = (int)(innerH * Constants.GAME_RATIO);
        int innerW  = dim[0] - Constants.BORDER * 2;
        gamePanel.setPreferredSize(new Dimension(innerW, gameH));
        bottomPanel.setPreferredSize(new Dimension(innerW, innerH - gameH));
        revalidate(); repaint();
    }

    // getMaximumWindowBounds() rispetta la taskbar
    public void snapToCorner(int corner) {
        Rectangle screen = java.awt.GraphicsEnvironment
                .getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int fw = getWidth(), fh = getHeight();
        int x, y;
        switch (corner) {
            case 3 -> { x = screen.x;                      y = screen.y;                      }
            case 2 -> { x = screen.x + screen.width - fw;  y = screen.y;                      }
            case 1 -> { x = screen.x;                      y = screen.y + screen.height - fh; }
            default-> { x = screen.x + screen.width - fw;  y = screen.y + screen.height - fh; }
        }
        setLocation(x, y);
    }


    // Sincronizzazione stato bottoni
    public void syncButtons() {
        if (startBtn == null) return;
        boolean running = state.gameStarted;
        boolean paused  = state.paused;

        // START diventa RESTART una volta che la partita è iniziata
        startBtn.setText(running ? "RESTART" : "START");
        startBtn.setBackground(running ? new Color(150, 75, 35) : new Color(45, 155, 60));

        pauseBtn.setEnabled(state.gameAlive);
        pauseBtn.setText(paused ? "RESUME" : "PAUSE");
        pauseBtn.setBackground(paused ? new Color(45, 155, 60) : new Color(55, 115, 175));

        stopBtn.setEnabled(running);
    }

    public void redrawAll() {
        syncButtons(); mainWrapper.repaint(); bottomPanel.refresh(); repaint();
    }


    // Helper bottoni
    private JButton makeCtrlBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 11));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setPreferredSize(new Dimension(66, 28));
        b.setMargin(new Insets(0, 0, 0, 0));
        return b;
    }

    private JButton makeIconBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.PLAIN, 11));
        b.setPreferredSize(new Dimension(26, 18));
        b.setMinimumSize(new Dimension(26, 18));
        b.setMaximumSize(new Dimension(26, 18));
        b.setFocusPainted(false); b.setContentAreaFilled(false);
        b.setBorderPainted(false); b.setOpaque(false);
        b.setHorizontalAlignment(SwingConstants.CENTER);
        b.setMargin(new Insets(0, 0, 0, 0));
        return b;
    }

    private JButton makeMenuBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 11));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setBackground(state.btn()); b.setForeground(state.text());
        b.setMaximumSize(new Dimension(190, 28));
        b.setPreferredSize(new Dimension(190, 28));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        return b;
    }

    private JButton makeToggleBtn(String text, boolean selected) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 11));
        b.setFocusPainted(false);
        // Il bordo evidenzia la selezione attiva
        b.setBorderPainted(selected);
        b.setBackground(selected ? state.accent() : state.btn());
        b.setForeground(state.text());
        return b;
    }
}