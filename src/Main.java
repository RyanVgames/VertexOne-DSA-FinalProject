import GUIs.LoginGUI;
import OtherSystems.AgriLinkSystem;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            AgriLinkSystem system = new AgriLinkSystem();
            new LoginGUI(system).setVisible(true);
        });
    }
}