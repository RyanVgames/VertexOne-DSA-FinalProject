import javax.swing.SwingUtilities;
public class Main {
 public static void main(String[] args){ SwingUtilities.invokeLater(Main::launch); }
 static void launch(){ LoginGUI.launch(DashboardGUI::launch); }
}
