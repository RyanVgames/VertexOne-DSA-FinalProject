package GUIs;

import Models.Location;
import Models.User;
import OtherSystems.AgriLinkSystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class TempLoginGUI extends JFrame {

    private final AgriLinkSystem system;

    // Login tab fields
    private final JTextField loginIdentifierField = new JTextField(16);
    private final JPasswordField loginPasswordField = new JPasswordField(16);

    // Sign Up tab fields
    private final JTextField signUpNameField = new JTextField(16);
    private final JTextField signUpContactField = new JTextField(16);
    private final JComboBox<String> signUpRoleBox = new JComboBox<>(new String[]{"Buyer", "Farmer", "Admin"});
    private final JComboBox<String> signUpLocationBox = new JComboBox<>();
    private final JPasswordField signUpPassField = new JPasswordField(16);
    private final JPasswordField signUpConfirmField = new JPasswordField(16);

    public TempLoginGUI(AgriLinkSystem system) {
        super("AgriLink - Temporary Login & Sign Up");
        this.system = system;

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                system.shutdownAndSave();
                dispose();
                System.exit(0);
            }
        });

        setSize(450, 410);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JLabel title = new JLabel("AgriLink Agricultural Marketplace", SwingConstants.CENTER);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(12, 10, 4, 10));
        add(title, BorderLayout.NORTH);

        loadLocationsIntoCombo();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Log In", buildLoginPanel());
        tabs.addTab("Sign Up", buildSignUpPanel());
        add(tabs, BorderLayout.CENTER);

        JLabel hint = new JLabel("Starter IDs (pass: 1234): FRM-1001 (Farmer), BUY-1002 (Buyer), ADM-1003 (admin)", SwingConstants.CENTER);
        hint.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        hint.setBorder(BorderFactory.createEmptyBorder(4, 8, 10, 8));
        add(hint, BorderLayout.SOUTH);
    }

    private void loadLocationsIntoCombo() {
        signUpLocationBox.removeAllItems();
        for (Location loc : system.getGraph().getLocations().values()) {
            signUpLocationBox.addItem(loc.getLocationID() + " - " + loc.getName());
        }
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("User ID / Name:"), gbc);
        gbc.gridx = 1;
        panel.add(loginIdentifierField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        panel.add(loginPasswordField, gbc);

        JButton loginBtn = new JButton("Log In");
        loginBtn.addActionListener(e -> handleLogin());
        loginPasswordField.addActionListener(e -> handleLogin());

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 6, 6, 6);
        panel.add(loginBtn, gbc);

        return panel;
    }

    private JPanel buildSignUpPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(panel, gbc, 0, "Full Name:", signUpNameField);
        addFormRow(panel, gbc, 1, "Contact Info:", signUpContactField);
        addFormRow(panel, gbc, 2, "Role:", signUpRoleBox);
        addFormRow(panel, gbc, 3, "Location:", signUpLocationBox);
        addFormRow(panel, gbc, 4, "Password:", signUpPassField);
        addFormRow(panel, gbc, 5, "Confirm Password:", signUpConfirmField);

        JButton registerBtn = new JButton("Create Account");
        registerBtn.addActionListener(e -> handleSignUp());

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 6, 4, 6);
        panel.add(registerBtn, gbc);

        return panel;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        panel.add(comp, gbc);
    }

    private void handleLogin() {
        String id = loginIdentifierField.getText().trim();
        String pass = new String(loginPasswordField.getPassword());
        if (id.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter both User ID/Name and Password.");
            return;
        }

        User user = system.getAuthService().login(id, pass);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Invalid credentials.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        openMainWorkspace();
    }

    private void handleSignUp() {
        String name = signUpNameField.getText().trim();
        String contact = signUpContactField.getText().trim();
        String role = (String) signUpRoleBox.getSelectedItem();
        String locSelection = (String) signUpLocationBox.getSelectedItem();
        String pass = new String(signUpPassField.getPassword());
        String confirm = new String(signUpConfirmField.getPassword());

        if (name.isEmpty() || contact.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in Name, Contact Info, and Password.");
            return;
        }
        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Sign Up Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String locationID = (locSelection != null && locSelection.contains(" - "))
                ? locSelection.split(" - ")[0].trim()
                : "LOC-BOAC";

        User created = system.getAuthService().signUp(name, contact, locationID, role, pass);
        if (created == null) {
            JOptionPane.showMessageDialog(this, "Could not create account.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Account created!\nYour generated User ID is: " + created.getUserID() + "\nKeep this ID for future logins.");
        openMainWorkspace();
    }

    private void openMainWorkspace() {
        dispose();
        new TempMainGUI(system).setVisible(true);
    }
}