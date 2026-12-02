package GUIs;

import Models.Order;
import Models.Product;
import Models.SubOrder;
import Models.User;
import OtherSystems.AgriLinkSystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SellerCenterGUI extends JPanel {

    private final AgriLinkSystem system;
    private final Runnable onChange;

    private final DefaultTableModel listingsModel;
    private final JTable listingsTable;

    private final JTextField pubNameField = new JTextField(11);
    private final JTextField pubCategoryField = new JTextField("Vegetables", 9);
    private final JTextField pubPriceField = new JTextField(6);
    private final JTextField pubWeightField = new JTextField(6);
    private final JTextField pubHarvestField = new JTextField("2026-12-02", 8);
    private final JTextField pubBatchField = new JTextField("BCH-01", 6);
    private final JTextField adjustField = new JTextField(7);

    private final DefaultTableModel subModel;
    private final JTable subTable;
    private final JComboBox<String> statusBox = new JComboBox<>(
            new String[]{"CONFIRMED", "IN_TRANSIT", "DELIVERED", "CANCELLED"}
    );

    public SellerCenterGUI(AgriLinkSystem system, Runnable onChange) {
        this.system = system;
        this.onChange = onChange;

        setLayout(new BorderLayout(12, 12));
        setBackground(BrandTheme.PAPER_BG);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel topCard = BrandTheme.createCard(new BorderLayout(6, 6));
        JLabel topTitle = new JLabel("My Seller Listings");
        topTitle.setFont(BrandTheme.FONT_SECTION);

        listingsModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Category", "Origin", "Price (P/kg)", "Stock (kg)", "Harvest", "Batch"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        listingsTable = new JTable(listingsModel);
        BrandTheme.styleTable(listingsTable);

        JPanel pubRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        pubRow.setOpaque(false);
        pubRow.add(new JLabel("Name:")); pubRow.add(pubNameField);
        pubRow.add(new JLabel("Cat:")); pubRow.add(pubCategoryField);
        pubRow.add(new JLabel("P/kg:")); pubRow.add(pubPriceField);
        pubRow.add(new JLabel("Kg:")); pubRow.add(pubWeightField);
        pubRow.add(new JLabel("Harvest:")); pubRow.add(pubHarvestField);
        pubRow.add(new JLabel("Batch:")); pubRow.add(pubBatchField);

        JButton pubBtn = BrandTheme.button("Publish Product", Color.WHITE, BrandTheme.FOREST_DARK);
        pubBtn.addActionListener(e -> publishListing());
        pubRow.add(pubBtn);

        JPanel modRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        modRow.setOpaque(false);
        modRow.add(new JLabel("Price / +Kg:"));
        modRow.add(adjustField);

        JButton priceBtn = BrandTheme.secondaryButton("Update Price");
        JButton restockBtn = BrandTheme.secondaryButton("Restock (+Kg)");
        JButton delistBtn = BrandTheme.button("Save Data", Color.WHITE, Color.RED);

        priceBtn.addActionListener(e -> updatePrice());
        restockBtn.addActionListener(e -> restock());
        delistBtn.addActionListener(e -> delist());

        modRow.add(priceBtn);
        modRow.add(restockBtn);
        modRow.add(delistBtn);

        JPanel forms = new JPanel(new GridLayout(2, 1, 2, 2));
        forms.setOpaque(false);
        forms.add(pubRow);
        forms.add(modRow);

        topCard.add(topTitle, BorderLayout.NORTH);
        topCard.add(new JScrollPane(listingsTable), BorderLayout.CENTER);
        topCard.add(forms, BorderLayout.SOUTH);

        JPanel bottomCard = BrandTheme.createCard(new BorderLayout(6, 6));
        JLabel subTitle = new JLabel("Incoming Sub-Orders");
        subTitle.setFont(BrandTheme.FONT_SECTION);

        subModel = new DefaultTableModel(
                new String[]{"Order ID", "SubOrder ID", "Origin", "Destination", "Fee (P)", "Total (P)", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        subTable = new JTable(subModel);
        BrandTheme.styleTable(subTable);

        JPanel subBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        subBar.setOpaque(false);
        subBar.add(new JLabel("Status:"));
        subBar.add(statusBox);
        JButton statusBtn = BrandTheme.button("Update Status", Color.WHITE, BrandTheme.FOREST_DARK);
        statusBtn.addActionListener(e -> updateSubStatus());
        subBar.add(statusBtn);

        bottomCard.add(subTitle, BorderLayout.NORTH);
        bottomCard.add(new JScrollPane(subTable), BorderLayout.CENTER);
        bottomCard.add(subBar, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topCard, bottomCard);
        split.setResizeWeight(0.55);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);
    }

    public void refresh() {
        User u = system.getAuthService().getCurrentUser();
        listingsModel.setRowCount(0);
        subModel.setRowCount(0);
        if (u == null) return;

        for (Product p : system.getSellerCenter().getSellerListings(u.getUserID())) {
            listingsModel.addRow(new Object[]{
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

        for (Order order : system.getCheckoutAndOrder().getSellerOrderHistory(u.getUserID())) {
            for (SubOrder sub : order.getSubOrdersBySeller(u.getUserID())) {
                subModel.addRow(new Object[]{
                        order.getOrderID(),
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

    private void publishListing() {
        User u = system.getAuthService().getCurrentUser();
        if (u == null) return;
        try {
            String name = pubNameField.getText().trim();
            String cat = pubCategoryField.getText().trim();
            double price = Double.parseDouble(pubPriceField.getText().trim());
            double kg = Double.parseDouble(pubWeightField.getText().trim());
            if (name.isEmpty() || cat.isEmpty() || price < 0 || kg <= 0) throw new IllegalArgumentException();

            system.getSellerCenter().publishListing(
                    u.getUserID(), name, cat, price, kg,
                    pubHarvestField.getText().trim(), pubBatchField.getText().trim()
            );
            pubNameField.setText("");
            pubPriceField.setText("");
            pubWeightField.setText("");
            if (onChange != null) onChange.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Enter valid product name, category, price, and weight.");
        }
    }

    private void updatePrice() {
        User u = system.getAuthService().getCurrentUser();
        int row = listingsTable.getSelectedRow();
        if (u == null || row < 0) return;
        String pid = listingsModel.getValueAt(row, 0).toString();
        try {
            double val = Double.parseDouble(adjustField.getText().trim());
            if (system.getSellerCenter().editListingPrice(u.getUserID(), pid, val) && onChange != null) {
                adjustField.setText("");
                onChange.run();
            }
        } catch (NumberFormatException ignored) {}
    }

    private void restock() {
        User u = system.getAuthService().getCurrentUser();
        int row = listingsTable.getSelectedRow();
        if (u == null || row < 0) return;
        String pid = listingsModel.getValueAt(row, 0).toString();
        try {
            double val = Double.parseDouble(adjustField.getText().trim());
            if (system.getSellerCenter().restockListing(u.getUserID(), pid, val) && onChange != null) {
                adjustField.setText("");
                onChange.run();
            }
        } catch (NumberFormatException ignored) {}
    }

    private void delist() {
        User u = system.getAuthService().getCurrentUser();
        int row = listingsTable.getSelectedRow();
        if (u == null || row < 0) return;
        String pid = listingsModel.getValueAt(row, 0).toString();
        if (system.getSellerCenter().delistProduct(u.getUserID(), pid) && onChange != null) {
            onChange.run();
        }
    }

    private void updateSubStatus() {
        User u = system.getAuthService().getCurrentUser();
        int row = subTable.getSelectedRow();
        if (u == null || row < 0) return;
        String oid = subModel.getValueAt(row, 0).toString();
        String subId = subModel.getValueAt(row, 1).toString();
        String status = (String) statusBox.getSelectedItem();
        if (system.getSellerCenter().advanceSubOrderStatus(u.getUserID(), oid, subId, status) && onChange != null) {
            onChange.run();
        }
    }
}