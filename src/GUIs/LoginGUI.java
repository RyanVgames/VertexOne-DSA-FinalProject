package GUIs;

import Models.Location;
import Models.User;
import OtherSystems.AgriLinkSystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class LoginGUI extends JFrame {

    private final AgriLinkSystem system;

    private final JTextField loginIdentifierField = new JTextField(16);
    private final JPasswordField loginPasswordField = new JPasswordField(16);

    private final JTextField signUpNameField = new JTextField(16);
    private final JTextField signUpContactField = new JTextField(16);
    private final JComboBox<String> signUpRoleBox = new JComboBox<>(new String[]{"Buyer", "Farmer", "Admin"});
    private final JComboBox<String> signUpLocationBox = new JComboBox<>();
    private final JPasswordField signUpPassField = new JPasswordField(16);
    private final JPasswordField signUpConfirmField = new JPasswordField(16);

    public LoginGUI(AgriLinkSystem system) {
        super("AgriLink - Log In & Sign Up");
        BrandTheme.applyAppIcon(this);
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

        setSize(860, 520);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));

        add(buildBrandSide());
        add(buildFormSide());
    }

    private JPanel buildBrandSide() {

        JPanel logoCircle = BrandTheme.createCircularLogoBadge(
                190, Color.WHITE, BrandTheme.GOLD_ACCENT, 3
        );
        JPanel side = new JPanel(new BorderLayout(10, 10));
        side.setBackground(BrandTheme.FOREST_DARK);
        side.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JPanel logoBox = new JPanel();
        logoBox.setBackground(Color.WHITE);
        logoBox.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        logoBox.add(BrandTheme.createLogoLabel(210, 110, true));

        JLabel title = new JLabel("Welcome back", SwingConstants.CENTER);
        title.setFont(BrandTheme.FONT_TITLE);
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Farm-to-Market Supply Chain System", SwingConstants.CENTER);
        sub.setFont(BrandTheme.FONT_SMALL);
        sub.setForeground(BrandTheme.GOLD_ACCENT);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        top.add(logoCircle);
        top.add(Box.createVerticalStrut(12));
        top.add(title);

        JPanel demoPanel = new JPanel(new GridLayout(4, 1, 6, 6));
        demoPanel.setOpaque(false);
        JLabel demoHint = new JLabel("Quick Demo Accounts:");
        demoHint.setFont(BrandTheme.FONT_SMALL);
        demoHint.setForeground(new Color(205, 224, 214));
        demoPanel.add(demoHint);

        demoPanel.add(demoButton("Farmer: FRM-1001 (pass: 1234)", "FRM-1001", "1234"));
        demoPanel.add(demoButton("Buyer: BUY-1002 (pass: 1234)", "BUY-1002", "1234"));
        demoPanel.add(demoButton("Admin: ADM-1003 (pass: admin)", "ADM-1003", "admin"));

        side.add(top, BorderLayout.NORTH);
        side.add(demoPanel, BorderLayout.SOUTH);
        return side;
    }

    private JButton demoButton(String label, String id, String pass) {
        JButton btn = BrandTheme.button(label, Color.WHITE, BrandTheme.FOREST_DARK);
        btn.setFont(BrandTheme.FONT_SMALL);
        btn.addActionListener(e -> {
            loginIdentifierField.setText(id);
            loginPasswordField.setText(pass);
            handleLogin();
        });
        return btn;
    }

    private JPanel buildFormSide() {
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(BrandTheme.PAPER_BG);
        right.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        loadLocationsIntoCombo();

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(BrandTheme.FONT_BOLD);
        tabs.addTab("Log In", buildLoginPanel());
        tabs.addTab("Sign Up", buildSignUpPanel());

        right.add(tabs, BorderLayout.CENTER);
        return right;
    }

    private void loadLocationsIntoCombo() {
        signUpLocationBox.removeAllItems();
        for (Location loc : system.getGraph().getLocations().values()) {
            signUpLocationBox.addItem(loc.getLocationID() + " - " + loc.getName());
        }
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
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

        JButton loginBtn = BrandTheme.button("Login", Color.WHITE, BrandTheme.FOREST_DARK);
        loginBtn.addActionListener(e -> handleLogin());
        loginPasswordField.addActionListener(e -> handleLogin());

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 6, 6, 6);
        panel.add(loginBtn, gbc);

        return panel;
    }

    private JPanel buildSignUpPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(panel, gbc, 0, "Full Name:", signUpNameField);
        addFormRow(panel, gbc, 1, "Contact Info:", signUpContactField);
        addFormRow(panel, gbc, 2, "Role:", signUpRoleBox);
        addFormRow(panel, gbc, 3, "Location:", signUpLocationBox);
        addFormRow(panel, gbc, 4, "Password:", signUpPassField);
        addFormRow(panel, gbc, 5, "Confirm Password:", signUpConfirmField);

        JButton registerBtn = BrandTheme.button("Sign up", Color.WHITE, BrandTheme.FOREST_DARK);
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
                "Account created!\nYour generated User ID is: " + created.getUserID());
        openMainWorkspace();
    }

    private void openMainWorkspace() {
        dispose();
        new MainGUI(system).setVisible(true);
    }
}