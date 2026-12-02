package GUIs;

import Models.Location;
import Models.SystemSettings;
import Models.User;
import OtherSystems.AgriLinkSystem;

import javax.swing.*;
import java.awt.*;

public class SettingGUI extends JPanel {

    private final AgriLinkSystem system;
    private final Runnable onUpdate;
    private final Runnable onLogout;

    private final JLabel userIdLbl = new JLabel();
    private final JLabel roleLbl = new JLabel();
    private final JTextField nameField = new JTextField(16);
    private final JTextField contactField = new JTextField(16);
    private final JComboBox<String> locationBox = new JComboBox<>();

    private final JPasswordField oldPassField = new JPasswordField(14);
    private final JPasswordField newPassField = new JPasswordField(14);

    private final JTextField rateField = new JTextField(10);
    private final JTextField perKgField = new JTextField(10);
    private final JTextField lowStockField = new JTextField(10);
    private final JTextField dataDirField = new JTextField(10);

    public SettingGUI(AgriLinkSystem system, Runnable onUpdate, Runnable onLogout) {
        this.system = system;
        this.onUpdate = onUpdate;
        this.onLogout = onLogout;

        setLayout(new GridLayout(1, 2, 14, 14));
        setBackground(BrandTheme.PAPER_BG);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        add(buildAccountCard());
        add(buildSystemCard());
    }

    private JPanel buildAccountCard() {
        JPanel card = BrandTheme.createCard(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Account Settings");
        title.setFont(BrandTheme.FONT_SECTION);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(title, gbc);

        addRow(card, gbc, 1, "User ID:", userIdLbl);
        addRow(card, gbc, 2, "Role:", roleLbl);
        addRow(card, gbc, 3, "Full Name:", nameField);
        addRow(card, gbc, 4, "Contact:", contactField);
        addRow(card, gbc, 5, "Hub Location:", locationBox);

        JButton saveProfBtn = BrandTheme.button("Save Profile", Color.WHITE, BrandTheme.FOREST_DARK);
        saveProfBtn.addActionListener(e -> saveProfile());
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        card.add(saveProfBtn, gbc);

        addRow(card, gbc, 7, "Old Password:", oldPassField);
        addRow(card, gbc, 8, "New Password:", newPassField);

        JButton passBtn = BrandTheme.secondaryButton("Change Password");
        passBtn.addActionListener(e -> changePassword());
        gbc.gridx = 0; gbc.gridy = 9; gbc.gridwidth = 2;
        card.add(passBtn, gbc);

        JButton delBtn = BrandTheme.button("Save Data", Color.WHITE, BrandTheme.DANGER_RED);
        delBtn.addActionListener(e -> deleteAccount());
        gbc.gridy = 10;
        card.add(delBtn, gbc);

        return card;
    }

    private JPanel buildSystemCard() {
        JPanel card = BrandTheme.createCard(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPanel logoBanner = new JPanel();
        logoBanner.setBackground(Color.WHITE);
        logoBanner.add(BrandTheme.createLogoLabel(160, 75, true));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(logoBanner, gbc);

        JLabel title = new JLabel("System Settings", SwingConstants.CENTER);
        title.setFont(BrandTheme.FONT_SECTION);
        gbc.gridy = 1;
        card.add(title, gbc);

        addRow(card, gbc, 2, "Delivery Rate (P/km):", rateField);
        addRow(card, gbc, 3, "Per-Kg Fee (P/kg):", perKgField);
        addRow(card, gbc, 4, "Low Stock (kg):", lowStockField);
        addRow(card, gbc, 5, "Data Directory:", dataDirField);

        JButton saveBtn = BrandTheme.button("Save Data", Color.WHITE, BrandTheme.FOREST_DARK);
        saveBtn.addActionListener(e -> saveSettings());
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        card.add(saveBtn, gbc);

        return card;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    public void refresh() {
        User u = system.getAuthService().getCurrentUser();
        if (u == null) return;

        userIdLbl.setText(u.getUserID());
        roleLbl.setText(u.getRole());
        nameField.setText(u.getName());
        contactField.setText(u.getContactInfo());

        locationBox.removeAllItems();
        for (Location loc : system.getGraph().getLocations().values()) {
            String item = loc.getLocationID() + " - " + loc.getName();
            locationBox.addItem(item);
            if (loc.getLocationID().equals(u.getLocationID())) {
                locationBox.setSelectedItem(item);
            }
        }

        SystemSettings s = system.getSystemSettings();
        rateField.setText(String.valueOf(s.getDeliveryRate()));
        perKgField.setText(String.valueOf(s.getPerKgFee()));
        lowStockField.setText(String.valueOf(s.getLowStockKg()));
        dataDirField.setText(s.getDataDirectoryPath());
    }

    private void saveProfile() {
        User u = system.getAuthService().getCurrentUser();
        if (u == null) return;
        String sel = (String) locationBox.getSelectedItem();
        String locID = (sel != null && sel.contains(" - ")) ? sel.split(" - ")[0].trim() : u.getLocationID();
        if (system.getUserAccountService().updateProfile(u.getUserID(), nameField.getText().trim(), contactField.getText().trim(), locID)) {
            if (onUpdate != null) onUpdate.run();
            JOptionPane.showMessageDialog(this, "Profile saved.");
        }
    }

    private void changePassword() {
        User u = system.getAuthService().getCurrentUser();
        if (u == null) return;
        String oldP = new String(oldPassField.getPassword());
        String newP = new String(newPassField.getPassword());
        if (system.getUserAccountService().changePassword(u.getUserID(), oldP, newP)) {
            oldPassField.setText("");
            newPassField.setText("");
            JOptionPane.showMessageDialog(this, "Password updated.");
        } else {
            JOptionPane.showMessageDialog(this, "Old password is incorrect.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteAccount() {
        User u = system.getAuthService().getCurrentUser();
        if (u == null) return;
        int opt = JOptionPane.showConfirmDialog(this, "Delete account " + u.getUserID() + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION && system.getUserAccountService().deactivateOrDeleteAccount(u.getUserID())) {
            if (onLogout != null) onLogout.run();
        }
    }

    private void saveSettings() {
        try {
            SystemSettings s = system.getSystemSettings();
            s.setDeliveryRate(Double.parseDouble(rateField.getText().trim()));
            s.setPerKgFee(Double.parseDouble(perKgField.getText().trim()));
            s.setLowStockKg(Double.parseDouble(lowStockField.getText().trim()));
            String dir = dataDirField.getText().trim();
            if (!dir.isEmpty()) {
                s.setDataDirectoryPath(dir);
                system.getFileStorageService().setDataDirectoryPath(dir);
            }
            system.getFileStorageService().saveSettings(s);
            if (onUpdate != null) onUpdate.run();
            JOptionPane.showMessageDialog(this, "System settings saved.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid numeric values for rates and stock threshold.");
        }
    }
}