package GUIs;

import Models.CartItem;
import Models.Location;
import Models.Order;
import Models.OrderItem;
import Models.Product;
import Models.SubOrder;
import Models.SystemSettings;
import Models.User;
import OtherSystems.AgriLinkSystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Map;

public class TempMainGUI extends JFrame {

    private final AgriLinkSystem system;
    private final User currentUser;

    // Header
    private final JLabel userBannerLabel = new JLabel();

    // Tab 1: Dashboard
    private final JTextArea dashboardArea = new JTextArea();

    // Tab 2: Marketplace (AVL Tree Categories & Listings)
    private final JComboBox<String> marketCategoryBox = new JComboBox<>();
    private final JTextField marketSearchField = new JTextField(12);
    private final JTextField minPriceField = new JTextField(6);
    private final JTextField maxPriceField = new JTextField(6);
    private final JTextField orderWeightField = new JTextField("5.0", 6);
    private DefaultTableModel marketTableModel;
    private JTable marketTable;

    // Tab 3: Shopping Cart & Checkout
    private DefaultTableModel cartTableModel;
    private JTable cartTable;
    private final JTextField cartNewWeightField = new JTextField(6);
    private final JLabel cartTotalLabel = new JLabel("Items Subtotal: P0.00");

    // Tab 4: Order History
    private DefaultTableModel orderTableModel;
    private JTable orderTable;
    private final JTextArea orderDetailArea = new JTextArea();

    // Tab 5: Seller Center
    private DefaultTableModel sellerListingModel;
    private JTable sellerListingTable;
    private final JTextField pubNameField = new JTextField(10);
    private final JTextField pubCategoryField = new JTextField("Vegetables", 9);
    private final JTextField pubPriceField = new JTextField(6);
    private final JTextField pubWeightField = new JTextField(6);
    private final JTextField pubHarvestField = new JTextField("2026-11-30", 8);
    private final JTextField pubBatchField = new JTextField("BCH-10", 6);
    private final JTextField editValueField = new JTextField(7);

    private DefaultTableModel sellerSubOrderModel;
    private JTable sellerSubOrderTable;
    private final JComboBox<String> nextStatusBox = new JComboBox<>(
            new String[]{"CONFIRMED", "IN_TRANSIT", "DELIVERED", "CANCELLED"}
    );

    // Tab 6: Account & System Settings
    private final JTextField accNameField = new JTextField(15);
    private final JTextField accContactField = new JTextField(15);
    private final JComboBox<String> accLocationBox = new JComboBox<>();
    private final JPasswordField oldPassField = new JPasswordField(12);
    private final JPasswordField newPassField = new JPasswordField(12);

    private final JTextField setDeliveryRateField = new JTextField(8);
    private final JTextField setPerKgFeeField = new JTextField(8);
    private final JTextField setLowStockField = new JTextField(8);

    public TempMainGUI(AgriLinkSystem system) {
        super("AgriLink - Temporary Workspace");
        this.system = system;
        this.currentUser = system.getAuthService().getCurrentUser();

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                system.shutdownAndSave();
                dispose();
                System.exit(0);
            }
        });

        setSize(1140, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        add(buildTopHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", buildDashboardTab());
        tabs.addTab("Marketplace (AVL)", buildMarketplaceTab());
        tabs.addTab("Cart & Checkout", buildCartTab());
        tabs.addTab("Order History", buildOrderHistoryTab());
        tabs.addTab("Seller Center", buildSellerCenterTab());
        tabs.addTab("Account & Settings", buildAccountAndSettingsTab());

        tabs.addChangeListener(e -> refreshAllViews());
        add(tabs, BorderLayout.CENTER);

        refreshAllViews();
    }

    private JPanel buildTopHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 6));
        header.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));

        userBannerLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        header.add(userBannerLabel, BorderLayout.WEST);

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton refreshBtn = new JButton("Refresh All");
        JButton saveBtn = new JButton("Save Data");
        JButton logoutBtn = new JButton("Log Out");

        refreshBtn.addActionListener(e -> refreshAllViews());
        saveBtn.addActionListener(e -> {
            system.shutdownAndSave();
            JOptionPane.showMessageDialog(this, "All files saved to disk.");
        });
        logoutBtn.addActionListener(e -> {
            system.shutdownAndSave();
            system.getAuthService().logout();
            dispose();
            new TempLoginGUI(system).setVisible(true);
        });

        rightBtns.add(refreshBtn);
        rightBtns.add(saveBtn);
        rightBtns.add(logoutBtn);
        header.add(rightBtns, BorderLayout.EAST);

        return header;
    }

    // ==================== TAB 1: DASHBOARD ====================
    private JPanel buildDashboardTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        dashboardArea.setEditable(false);
        dashboardArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        panel.add(new JScrollPane(dashboardArea), BorderLayout.CENTER);
        return panel;
    }

    // ==================== TAB 2: MARKETPLACE (AVL TREE) ====================
    private JPanel buildMarketplaceTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        filterBar.add(new JLabel("Category:"));
        marketCategoryBox.addActionListener(e -> refreshMarketTable());
        filterBar.add(marketCategoryBox);

        filterBar.add(new JLabel("Keyword:"));
        filterBar.add(marketSearchField);
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> {
            List<Product> matches = system.getCategoryRegistry().searchAcrossCategories(marketSearchField.getText());
            populateMarketTable(matches);
        });
        filterBar.add(searchBtn);

        filterBar.add(new JLabel("Price Min:"));
        filterBar.add(minPriceField);
        filterBar.add(new JLabel("Max:"));
        filterBar.add(maxPriceField);
        JButton rangeBtn = new JButton("Filter Price");
        rangeBtn.addActionListener(e -> filterMarketByPrice());
        filterBar.add(rangeBtn);

        JButton resetBtn = new JButton("Reset");
        resetBtn.addActionListener(e -> {
            marketSearchField.setText("");
            minPriceField.setText("");
            maxPriceField.setText("");
            if (marketCategoryBox.getItemCount() > 0) marketCategoryBox.setSelectedIndex(0);
            refreshMarketTable();
        });
        filterBar.add(resetBtn);

        marketTableModel = new DefaultTableModel(
                new String[]{"Product ID", "Name", "Category", "Seller ID", "Origin", "Price (P/kg)", "Stock (kg)", "Harvest", "Batch"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        marketTable = new JTable(marketTableModel);
        marketTable.setRowHeight(23);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bottomBar.setBorder(BorderFactory.createTitledBorder("Add Selected Product to Cart"));
        bottomBar.add(new JLabel("Weight (kg):"));
        bottomBar.add(orderWeightField);
        JButton addCartBtn = new JButton("Add to Shopping Cart");
        addCartBtn.addActionListener(e -> handleAddToCart());
        bottomBar.add(addCartBtn);

        panel.add(filterBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(marketTable), BorderLayout.CENTER);
        panel.add(bottomBar, BorderLayout.SOUTH);
        return panel;
    }

    private void filterMarketByPrice() {
        try {
            double min = minPriceField.getText().trim().isEmpty() ? 0.0 : Double.parseDouble(minPriceField.getText().trim());
            double max = maxPriceField.getText().trim().isEmpty() ? Double.MAX_VALUE : Double.parseDouble(maxPriceField.getText().trim());
            String selectedCat = (String) marketCategoryBox.getSelectedItem();
            List<Product> filtered = system.getInventoryService().filterByRange(selectedCat, min, max);
            populateMarketTable(filtered);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid numeric prices.");
        }
    }

    private void handleAddToCart() {
        int row = marketTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a product row first.");
            return;
        }
        String productID = marketTableModel.getValueAt(row, 0).toString();
        try {
            double weight = Double.parseDouble(orderWeightField.getText().trim());
            boolean added = system.getCartService().addItem(currentUser.getUserID(), productID, weight);
            if (!added) {
                JOptionPane.showMessageDialog(this, "Insufficient stock or invalid weight.");
                return;
            }
            refreshCartTable();
            JOptionPane.showMessageDialog(this, "Added " + weight + " kg of " + productID + " to cart.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid weight in kg.");
        }
    }

    // ==================== TAB 3: CART & CHECKOUT ====================
    private JPanel buildCartTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        cartTableModel = new DefaultTableModel(
                new String[]{"Product ID", "Product Name", "Seller ID", "Origin", "Price (P/kg)", "Weight (kg)", "Line Total (P)"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartTableModel);
        cartTable.setRowHeight(23);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        controls.add(new JLabel("New Weight (kg):"));
        controls.add(cartNewWeightField);

        JButton updateWeightBtn = new JButton("Update Weight");
        JButton removeItemBtn = new JButton("Remove Item");
        JButton clearCartBtn = new JButton("Clear Cart");
        JButton checkoutBtn = new JButton("Checkout & Place Order");

        updateWeightBtn.addActionListener(e -> {
            int row = cartTable.getSelectedRow();
            if (row < 0) return;
            String pid = cartTableModel.getValueAt(row, 0).toString();
            try {
                double w = Double.parseDouble(cartNewWeightField.getText().trim());
                if (!system.getCartService().updateItemWeight(currentUser.getUserID(), pid, w)) {
                    JOptionPane.showMessageDialog(this, "Unable to update weight (check available stock).");
                }
                refreshCartTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid number.");
            }
        });

        removeItemBtn.addActionListener(e -> {
            int row = cartTable.getSelectedRow();
            if (row < 0) return;
            String pid = cartTableModel.getValueAt(row, 0).toString();
            system.getCartService().removeItem(currentUser.getUserID(), pid);
            refreshCartTable();
        });

        clearCartBtn.addActionListener(e -> {
            system.getCartService().clearCart(currentUser.getUserID());
            refreshCartTable();
        });

        checkoutBtn.addActionListener(e -> {
            Order placed = system.getCheckoutAndOrder().checkout(currentUser.getUserID());
            if (placed == null) {
                JOptionPane.showMessageDialog(this, "Checkout failed. Ensure cart is not empty and stock is available.");
                return;
            }
            refreshAllViews();
            JOptionPane.showMessageDialog(this,
                    String.format("Order %s placed!\nSub-orders: %d\nGrand Total (with delivery): P%.2f",
                            placed.getOrderID(), placed.getSubOrders().size(), placed.getGrandTotal()));
        });

        controls.add(updateWeightBtn);
        controls.add(removeItemBtn);
        controls.add(clearCartBtn);
        controls.add(checkoutBtn);
        controls.add(cartTotalLabel);

        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        panel.add(controls, BorderLayout.SOUTH);
        return panel;
    }

    // ==================== TAB 4: ORDER HISTORY ====================
    private JPanel buildOrderHistoryTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        orderTableModel = new DefaultTableModel(
                new String[]{"Order ID", "Buyer ID", "Created At", "Sub-Orders", "Grand Total (P)", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        orderTable = new JTable(orderTableModel);
        orderTable.setRowHeight(23);
        orderTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && orderTable.getSelectedRow() >= 0) {
                String oid = orderTableModel.getValueAt(orderTable.getSelectedRow(), 0).toString();
                showOrderDetails(oid);
            }
        });

        orderDetailArea.setEditable(false);
        orderDetailArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JSplitPane split = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(orderTable),
                new JScrollPane(orderDetailArea)
        );
        split.setResizeWeight(0.55);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton cancelBtn = new JButton("Cancel Selected Order");
        cancelBtn.addActionListener(e -> {
            int row = orderTable.getSelectedRow();
            if (row < 0) return;
            String oid = orderTableModel.getValueAt(row, 0).toString();
            if (system.getCheckoutAndOrder().cancelOrder(oid)) {
                refreshAllViews();
                JOptionPane.showMessageDialog(this, "Order " + oid + " cancelled and stock restored.");
            } else {
                JOptionPane.showMessageDialog(this, "Cannot cancel this order.");
            }
        });
        bottomBar.add(cancelBtn);

        panel.add(split, BorderLayout.CENTER);
        panel.add(bottomBar, BorderLayout.SOUTH);
        return panel;
    }

    private void showOrderDetails(String orderID) {
        Order o = system.getCheckoutAndOrder().getOrderDetails(orderID);
        if (o == null) return;
        StringBuilder sb = new StringBuilder();
        sb.append("Order ID: ").append(o.getOrderID())
                .append(" | Buyer: ").append(o.getBuyerID())
                .append(" | Status: ").append(o.getStatus())
                .append(" | Grand Total: P").append(String.format("%.2f", o.getGrandTotal())).append("\n\n");

        for (SubOrder sub : o.getSubOrders()) {
            sb.append("  SubOrder: ").append(sub.getSubOrderID())
                    .append(" | Seller: ").append(sub.getSellerID())
                    .append(" | Status: ").append(sub.getStatus())
                    .append(" | Delivery Fee: P").append(String.format("%.2f", sub.getDeliveryFee()))
                    .append(" | SubTotal: P").append(String.format("%.2f", sub.calculateTotal())).append("\n");
            sb.append("    Route Path: ").append(String.join(" -> ", sub.getRoutePath())).append("\n");
            for (OrderItem item : sub.getItems()) {
                sb.append("      - ").append(item.getProductName())
                        .append(" (").append(item.getProductID()).append("): ")
                        .append(item.getWeightKg()).append(" kg @ P")
                        .append(String.format("%.2f", item.getPricePerKilo()))
                        .append(" = P").append(String.format("%.2f", item.getLineTotal())).append("\n");
            }
        }
        orderDetailArea.setText(sb.toString());
    }

    // ==================== TAB 5: SELLER CENTER ====================
    private JPanel buildSellerCenterTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Top: Seller's own listings
        sellerListingModel = new DefaultTableModel(
                new String[]{"Product ID", "Name", "Category", "Origin", "Price (P/kg)", "Stock (kg)", "Harvest", "Batch"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        sellerListingTable = new JTable(sellerListingModel);
        sellerListingTable.setRowHeight(22);

        JPanel publishBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));
        publishBar.setBorder(BorderFactory.createTitledBorder("Publish New Listing / Manage Selected"));
        publishBar.add(new JLabel("Name:")); publishBar.add(pubNameField);
        publishBar.add(new JLabel("Cat:")); publishBar.add(pubCategoryField);
        publishBar.add(new JLabel("P/kg:")); publishBar.add(pubPriceField);
        publishBar.add(new JLabel("Kg:")); publishBar.add(pubWeightField);
        publishBar.add(new JLabel("Harvest:")); publishBar.add(pubHarvestField);
        publishBar.add(new JLabel("Batch:")); publishBar.add(pubBatchField);

        JButton publishBtn = new JButton("Publish");
        publishBtn.addActionListener(e -> handlePublishListing());
        publishBar.add(publishBtn);

        JPanel manageBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
        manageBar.add(new JLabel("New Price / Restock Kg:"));
        manageBar.add(editValueField);

        JButton editPriceBtn = new JButton("Update Price");
        JButton restockBtn = new JButton("Add Stock (kg)");
        JButton delistBtn = new JButton("Delist Selected");

        editPriceBtn.addActionListener(e -> {
            int row = sellerListingTable.getSelectedRow();
            if (row < 0) return;
            String pid = sellerListingModel.getValueAt(row, 0).toString();
            try {
                double val = Double.parseDouble(editValueField.getText().trim());
                if (system.getSellerCenter().editListingPrice(currentUser.getUserID(), pid, val)) {
                    refreshAllViews();
                }
            } catch (NumberFormatException ignored) {}
        });

        restockBtn.addActionListener(e -> {
            int row = sellerListingTable.getSelectedRow();
            if (row < 0) return;
            String pid = sellerListingModel.getValueAt(row, 0).toString();
            try {
                double val = Double.parseDouble(editValueField.getText().trim());
                if (system.getSellerCenter().restockListing(currentUser.getUserID(), pid, val)) {
                    refreshAllViews();
                }
            } catch (NumberFormatException ignored) {}
        });

        delistBtn.addActionListener(e -> {
            int row = sellerListingTable.getSelectedRow();
            if (row < 0) return;
            String pid = sellerListingModel.getValueAt(row, 0).toString();
            if (system.getSellerCenter().delistProduct(currentUser.getUserID(), pid)) {
                refreshAllViews();
            }
        });

        manageBar.add(editPriceBtn);
        manageBar.add(restockBtn);
        manageBar.add(delistBtn);

        JPanel topSection = new JPanel(new BorderLayout());
        topSection.add(new JScrollPane(sellerListingTable), BorderLayout.CENTER);
        JPanel topForms = new JPanel(new GridLayout(2, 1));
        topForms.add(publishBar);
        topForms.add(manageBar);
        topSection.add(topForms, BorderLayout.SOUTH);

        // Bottom: Incoming sub-orders for this seller
        sellerSubOrderModel = new DefaultTableModel(
                new String[]{"Parent Order", "SubOrder ID", "Origin", "Destination", "Delivery Fee", "SubTotal", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        sellerSubOrderTable = new JTable(sellerSubOrderModel);
        sellerSubOrderTable.setRowHeight(22);

        JPanel fulfillmentBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        fulfillmentBar.setBorder(BorderFactory.createTitledBorder("Incoming Sub-Order Fulfillment"));
        fulfillmentBar.add(new JLabel("Set Status:"));
        fulfillmentBar.add(nextStatusBox);
        JButton updateStatusBtn = new JButton("Update Sub-Order Status");
        updateStatusBtn.addActionListener(e -> {
            int row = sellerSubOrderTable.getSelectedRow();
            if (row < 0) return;
            String oid = sellerSubOrderModel.getValueAt(row, 0).toString();
            String subId = sellerSubOrderModel.getValueAt(row, 1).toString();
            String status = (String) nextStatusBox.getSelectedItem();
            if (system.getSellerCenter().advanceSubOrderStatus(currentUser.getUserID(), oid, subId, status)) {
                refreshAllViews();
            }
        });
        fulfillmentBar.add(updateStatusBtn);

        JPanel bottomSection = new JPanel(new BorderLayout());
        bottomSection.add(new JScrollPane(sellerSubOrderTable), BorderLayout.CENTER);
        bottomSection.add(fulfillmentBar, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topSection, bottomSection);
        split.setResizeWeight(0.55);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private void handlePublishListing() {
        try {
            String name = pubNameField.getText().trim();
            String cat = pubCategoryField.getText().trim();
            double price = Double.parseDouble(pubPriceField.getText().trim());
            double weight = Double.parseDouble(pubWeightField.getText().trim());
            String harvest = pubHarvestField.getText().trim();
            String batch = pubBatchField.getText().trim();

            if (name.isEmpty() || cat.isEmpty() || price < 0 || weight <= 0) {
                JOptionPane.showMessageDialog(this, "Enter valid product details.");
                return;
            }
            system.getSellerCenter().publishListing(
                    currentUser.getUserID(), name, cat, price, weight, harvest, batch
            );
            pubNameField.setText("");
            pubPriceField.setText("");
            pubWeightField.setText("");
            refreshAllViews();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Price and Weight must be valid numbers.");
        }
    }

    // ==================== TAB 6: ACCOUNT & SYSTEM SETTINGS ====================
    private JPanel buildAccountAndSettingsTab() {
        JPanel container = new JPanel(new GridLayout(1, 2, 12, 12));
        container.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Left: User Account Management
        JPanel accountPanel = new JPanel(new GridBagLayout());
        accountPanel.setBorder(BorderFactory.createTitledBorder("User Account Management"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        accLocationBox.removeAllItems();
        for (Location loc : system.getGraph().getLocations().values()) {
            accLocationBox.addItem(loc.getLocationID() + " - " + loc.getName());
        }

        addAccRow(accountPanel, gbc, 0, "Name:", accNameField);
        addAccRow(accountPanel, gbc, 1, "Contact Info:", accContactField);
        addAccRow(accountPanel, gbc, 2, "Location:", accLocationBox);

        JButton saveProfileBtn = new JButton("Save Profile");
        saveProfileBtn.addActionListener(e -> {
            String locSel = (String) accLocationBox.getSelectedItem();
            String locID = (locSel != null && locSel.contains(" - ")) ? locSel.split(" - ")[0].trim() : currentUser.getLocationID();
            if (system.getUserAccountService().updateProfile(
                    currentUser.getUserID(), accNameField.getText().trim(), accContactField.getText().trim(), locID)) {
                refreshAllViews();
                JOptionPane.showMessageDialog(this, "Profile updated.");
            }
        });
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        accountPanel.add(saveProfileBtn, gbc);

        addAccRow(accountPanel, gbc, 4, "Old Password:", oldPassField);
        addAccRow(accountPanel, gbc, 5, "New Password:", newPassField);

        JButton changePassBtn = new JButton("Change Password");
        changePassBtn.addActionListener(e -> {
            String oldP = new String(oldPassField.getPassword());
            String newP = new String(newPassField.getPassword());
            if (system.getUserAccountService().changePassword(currentUser.getUserID(), oldP, newP)) {
                oldPassField.setText("");
                newPassField.setText("");
                JOptionPane.showMessageDialog(this, "Password changed successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Old password did not match.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        accountPanel.add(changePassBtn, gbc);

        // Right: System Settings
        JPanel settingsPanel = new JPanel(new GridBagLayout());
        settingsPanel.setBorder(BorderFactory.createTitledBorder("System Settings"));
        GridBagConstraints sgbc = new GridBagConstraints();
        sgbc.insets = new Insets(6, 6, 6, 6);
        sgbc.fill = GridBagConstraints.HORIZONTAL;

        addAccRow(settingsPanel, sgbc, 0, "Delivery Rate (P/km):", setDeliveryRateField);
        addAccRow(settingsPanel, sgbc, 1, "Per-Kg Fee (P/kg):", setPerKgFeeField);
        addAccRow(settingsPanel, sgbc, 2, "Low Stock Alert (kg):", setLowStockField);

        JButton saveSettingsBtn = new JButton("Save System Settings");
        saveSettingsBtn.addActionListener(e -> {
            try {
                SystemSettings settings = system.getSystemSettings();
                settings.setDeliveryRate(Double.parseDouble(setDeliveryRateField.getText().trim()));
                settings.setPerKgFee(Double.parseDouble(setPerKgFeeField.getText().trim()));
                settings.setLowStockKg(Double.parseDouble(setLowStockField.getText().trim()));
                system.getFileStorageService().saveSettings(settings);
                refreshAllViews();
                JOptionPane.showMessageDialog(this, "System settings saved.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter valid numeric settings.");
            }
        });
        sgbc.gridx = 0; sgbc.gridy = 3; sgbc.gridwidth = 2;
        settingsPanel.add(saveSettingsBtn, sgbc);

        container.add(accountPanel);
        container.add(settingsPanel);
        return container;
    }

    private void addAccRow(JPanel p, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        p.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        p.add(field, gbc);
    }

    // ==================== REFRESH ALL VIEWS ====================
    private void refreshAllViews() {
        if (currentUser == null) return;
        userBannerLabel.setText(String.format(
                "Logged in: %s [%s]  |  Role: %s  |  Location: %s",
                currentUser.getName(), currentUser.getUserID(), currentUser.getRole(), currentUser.getLocationID()
        ));

        refreshDashboard();
        refreshCategoryCombo();
        refreshMarketTable();
        refreshCartTable();
        refreshOrderHistory();
        refreshSellerCenter();
        refreshAccountAndSettingsFields();
    }

    private void refreshDashboard() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== AGRILINK SYSTEM OVERVIEW ===\n");
        for (Map.Entry<String, Object> e : system.getDashboardService().getSystemMetrics().entrySet()) {
            sb.append(String.format("  %-22s : %s\n", e.getKey(), e.getValue()));
        }

        sb.append("\n=== YOUR BUYER OVERVIEW ===\n");
        for (Map.Entry<String, Object> e : system.getDashboardService().getBuyerOverview(currentUser.getUserID()).entrySet()) {
            sb.append(String.format("  %-22s : %s\n", e.getKey(), e.getValue()));
        }

        sb.append("\n=== YOUR SELLER OVERVIEW ===\n");
        for (Map.Entry<String, Object> e : system.getDashboardService().getSellerOverview(currentUser.getUserID()).entrySet()) {
            sb.append(String.format("  %-22s : %s\n", e.getKey(), e.getValue()));
        }
        dashboardArea.setText(sb.toString());
    }

    private void refreshCategoryCombo() {
        Object prev = marketCategoryBox.getSelectedItem();
        marketCategoryBox.removeAllItems();
        marketCategoryBox.addItem("All");
        for (String cat : system.getCategoryRegistry().listCategories()) {
            marketCategoryBox.addItem(cat);
        }
        if (prev != null) marketCategoryBox.setSelectedItem(prev);
    }

    private void refreshMarketTable() {
        String selectedCat = (String) marketCategoryBox.getSelectedItem();
        populateMarketTable(system.getInventoryService().getSortedListings(selectedCat));
    }

    private void populateMarketTable(List<Product> products) {
        marketTableModel.setRowCount(0);
        for (Product p : products) {
            marketTableModel.addRow(new Object[]{
                    p.getProductID(),
                    p.getProductName(),
                    p.getCategoryName(),
                    p.getSellerID(),
                    p.getOriginLocID(),
                    String.format("%.2f", p.getPricePerKilo()),
                    String.format("%.1f", p.getWeightKg()),
                    p.getHarvestDate(),
                    p.getBatchNum()
            });
        }
    }

    private void refreshCartTable() {
        cartTableModel.setRowCount(0);
        double subtotal = 0.0;
        for (CartItem item : system.getCartService().getCartSummary(currentUser.getUserID())) {
            double line = item.getLineTotal();
            subtotal += line;
            cartTableModel.addRow(new Object[]{
                    item.getProductID(),
                    item.getProductName(),
                    item.getSellerID(),
                    item.getOriginLocationID(),
                    String.format("%.2f", item.getPricePerKilo()),
                    String.format("%.1f", item.getWeightKg()),
                    String.format("%.2f", line)
            });
        }
        cartTotalLabel.setText(String.format("Items Subtotal (excl. delivery): P%.2f", subtotal));
    }

    private void refreshOrderHistory() {
        orderTableModel.setRowCount(0);
        List<Order> orders = "Admin".equalsIgnoreCase(currentUser.getRole())
                ? List.copyOf(system.getCheckoutAndOrder().getOrderMap().values())
                : system.getCheckoutAndOrder().getBuyerOrderHistory(currentUser.getUserID());

        for (Order o : orders) {
            orderTableModel.addRow(new Object[]{
                    o.getOrderID(),
                    o.getBuyerID(),
                    o.getCreatedAt(),
                    o.getSubOrders().size(),
                    String.format("%.2f", o.getGrandTotal()),
                    o.getStatus()
            });
        }
    }

    private void refreshSellerCenter() {
        sellerListingModel.setRowCount(0);
        for (Product p : system.getSellerCenter().getSellerListings(currentUser.getUserID())) {
            sellerListingModel.addRow(new Object[]{
                    p.getProductID(),
                    p.getProductName(),
                    p.getCategoryName(),
                    p.getOriginLocID(),
                    String.format("%.2f", p.getPricePerKilo()),
                    String.format("%.1f", p.getWeightKg()),
                    p.getHarvestDate(),
                    p.getBatchNum()
            });
        }

        sellerSubOrderModel.setRowCount(0);
        for (Order parent : system.getCheckoutAndOrder().getSellerOrderHistory(currentUser.getUserID())) {
            for (SubOrder sub : parent.getSubOrdersBySeller(currentUser.getUserID())) {
                sellerSubOrderModel.addRow(new Object[]{
                        parent.getOrderID(),
                        sub.getSubOrderID(),
                        sub.getOriginLocationID(),
                        sub.getDestinationLocationID(),
                        String.format("%.2f", sub.getDeliveryFee()),
                        String.format("%.2f", sub.calculateTotal()),
                        sub.getStatus()
                });
            }
        }
    }

    private void refreshAccountAndSettingsFields() {
        accNameField.setText(currentUser.getName());
        accContactField.setText(currentUser.getContactInfo());
        for (int i = 0; i < accLocationBox.getItemCount(); i++) {
            if (accLocationBox.getItemAt(i).startsWith(currentUser.getLocationID() + " - ")) {
                accLocationBox.setSelectedIndex(i);
                break;
            }
        }

        SystemSettings s = system.getSystemSettings();
        setDeliveryRateField.setText(String.valueOf(s.getDeliveryRate()));
        setPerKgFeeField.setText(String.valueOf(s.getPerKgFee()));
        setLowStockField.setText(String.valueOf(s.getLowStockKg()));
    }
}