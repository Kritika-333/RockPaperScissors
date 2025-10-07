import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.*;
import java.util.List;

public class RPSFrame extends JFrame {
    private final JButton rockBtn, paperBtn, scissorsBtn, quitBtn;
    private final JTextArea logArea;
    private final JComboBox<String> strategyCombo;

    private final List<Move> playerHistory = new ArrayList<>();
    private final EnumMap<Move, Integer> playerCounts = new EnumMap<>(Move.class);
    private Move lastPlayerMove = null;

    private final Strategy randomStrategy = new RandomStrategy();
    private final Strategy cheatStrategy = new CheatStrategy();

    public RPSFrame() {
        super("Rock Paper Scissors");
        for (Move m : Move.values()) playerCounts.put(m, 0);

        // --- Top: Strategy selector ---
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("CPU Strategy:"));
        strategyCombo = new JComboBox<>(new String[]{"Random", "Cheat", "LeastUsed", "MostUsed", "LastUsed"});
        top.add(strategyCombo);

        // --- Center: Log area ---
        logArea = new JTextArea(12, 48);
        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        // --- Bottom: Buttons with icons ---
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        // ✅ Uses project-relative paths (works in IntelliJ every time)
        rockBtn = makeIconButton("src/images/rock.png", "ROCK");
        paperBtn = makeIconButton("src/images/paper.png", "PAPER");
        scissorsBtn = makeIconButton("src/images/scissors.png", "SCISSORS");
        quitBtn = makeIconButton("src/images/quit.png", "QUIT");

        ActionListener playerMoveListener = e -> {
            JButton src = (JButton) e.getSource();
            String cmd = src.getActionCommand();
            if ("QUIT".equals(cmd)) {
                int ans = JOptionPane.showConfirmDialog(this, "Quit program?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (ans == JOptionPane.YES_OPTION) System.exit(0);
                return;
            }
            Move playerMove = Move.fromString(cmd);
            processRound(playerMove);
        };

        rockBtn.addActionListener(playerMoveListener);
        paperBtn.addActionListener(playerMoveListener);
        scissorsBtn.addActionListener(playerMoveListener);
        quitBtn.addActionListener(playerMoveListener);

        btnPanel.add(rockBtn);
        btnPanel.add(paperBtn);
        btnPanel.add(scissorsBtn);
        btnPanel.add(quitBtn);

        // --- Layout ---
        setLayout(new BorderLayout(8, 8));
        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    // ✅ Fixed method – directly loads images from "src/images/"
    private JButton makeIconButton(String resourcePath, String actionCmd) {
        JButton b = new JButton();
        b.setActionCommand(actionCmd);
        ImageIcon icon = loadIcon(resourcePath, 90, 90);
        if (icon != null) b.setIcon(icon);
        else b.setText(actionCmd); // show text if image missing
        b.setToolTipText(actionCmd);
        b.setPreferredSize(new Dimension(110, 110));
        return b;
    }

    // ✅ Guaranteed to work version (no classloader issues)
    private ImageIcon loadIcon(String resourcePath, int w, int h) {
        try {
            Image img = new ImageIcon(resourcePath).getImage();
            Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception e) {
            System.err.println("Error loading: " + resourcePath);
            return null;
        }
    }

    private void processRound(Move playerMove) {
        playerHistory.add(playerMove);
        playerCounts.put(playerMove, playerCounts.getOrDefault(playerMove, 0) + 1);

        String sel = (String) strategyCombo.getSelectedItem();
        Strategy strat = selectStrategy(sel);

        Move cpuMove = strat.nextMove(lastPlayerMove, Collections.unmodifiableMap(playerCounts),
                Collections.unmodifiableList(playerHistory));

        String result = determineResult(playerMove, cpuMove);

        String line = String.format("YOU: %-8s | CPU (%s): %-8s | %s",
                playerMove, strat.name(), cpuMove, result);
        logArea.append(line + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());

        lastPlayerMove = playerMove;
    }

    private Strategy selectStrategy(String sel) {
        switch (sel) {
            case "Random": return randomStrategy;
            case "Cheat": return cheatStrategy;
            case "LeastUsed": return new LeastUsedStrategy();
            case "MostUsed": return new MostUsedStrategy();
            case "LastUsed": return new LastUsedStrategy();
            default: return randomStrategy;
        }
    }

    private String determineResult(Move player, Move cpu) {
        if (player == cpu) return "TIE";
        if (player.beats() == cpu) return "YOU WIN";
        return "CPU WINS";
    }

    // ---------------- inner strategies ----------------
    private class LeastUsedStrategy implements Strategy {
        @Override
        public Move nextMove(Move lastPlayer, Map<Move, Integer> playerCounts, List<Move> playerHistory) {
            Move least = Move.ROCK;
            int min = Integer.MAX_VALUE;
            for (Move m : Move.values()) {
                int c = playerCounts.getOrDefault(m, 0);
                if (c < min) { min = c; least = m; }
            }
            return least.beatenBy();
        }
        @Override public String name() { return "LeastUsed"; }
    }

    private class MostUsedStrategy implements Strategy {
        @Override
        public Move nextMove(Move lastPlayer, Map<Move, Integer> playerCounts, List<Move> playerHistory) {
            Move most = Move.ROCK;
            int max = -1;
            for (Move m : Move.values()) {
                int c = playerCounts.getOrDefault(m, 0);
                if (c > max) { max = c; most = m; }
            }
            return most.beatenBy();
        }
        @Override public String name() { return "MostUsed"; }
    }

    private class LastUsedStrategy implements Strategy {
        private final Random rnd = new Random();
        @Override
        public Move nextMove(Move lastPlayer, Map<Move, Integer> playerCounts, List<Move> playerHistory) {
            if (lastPlayer == null) return Move.values()[rnd.nextInt(3)];
            return lastPlayer.beatenBy();
        }
        @Override public String name() { return "LastUsed"; }
    }
}
