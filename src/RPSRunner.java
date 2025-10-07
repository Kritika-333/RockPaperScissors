public class RPSRunner {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            RPSFrame frame = new RPSFrame();
            frame.setVisible(true);
        });
    }
}
