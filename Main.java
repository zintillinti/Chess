import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SachGui hra = new SachGui();
            hra.setVisible(true);
        });
    }
}