package GUIs;

import Models.Product;
import Models.User;
import OtherSystems.AgriLinkSystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductCatalogGUI extends JPanel {

    private final AgriLinkSystem system;
    private final Runnable onCartChange;

    private final JComboBox<String> categoryBox = new JComboBox<>();
    private final JTextField searchField = new JTextField(14);
    private final JTextField minPriceField = new JTextField(6);
    private final JTextField maxPriceField = new JTextField(6);
    private final JTextField weightField = new JTextField("5.0", 6);

    private final DefaultTableModel catalogModel;
    private final JTable catalogTable;
    private final JLabel countLabel = new JLabel("0 products");

    public ProductCatalogGUI(AgriLinkSystem system, Runnable onCartChange) {
        this.system = system;
        this.onCartChange = onCartChange;

        setLayout(new BorderLayout(10, 10));
        setBackground(BrandTheme.PAPER_BG);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel card = BrandTheme.createCard(new BorderLayout(8, 8));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        topBar.setOpaque(false);

        topBar.add(new JLabel("Category:"));
        categoryBox.addActionListener(e -> loadCatalog());
        topBar.add(categoryBox);

        topBar.add(new JLabel("Search:"));
        topBar.add(searchField);
        JButton searchBtn = BrandTheme.button("Search", Color.WHITE, BrandTheme.FOREST_DARK);
        searchBtn.addActionListener(e -> {
            List<Product> results = system.getCategoryRegistry().searchAcrossCategories(searchField.getText());
            showProducts(results);
        });
        topBar.add(searchBtn);

        topBar.add(new JLabel("Min P:"));
        topBar.add(minPriceField);
        topBar.add(new JLabel("Max P:"));
        topBar.add(maxPriceField);

        JButton filterPriceBtn = BrandTheme.secondaryButton("Filter Price");
        filterPriceBtn.addActionListener(e -> applyPriceFilter());
        topBar.add(filterPriceBtn);

        JButton showAllBtn = BrandTheme.secondaryButton("Show All");
        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            minPriceField.setText("");
            maxPriceField.setText("");
            if (categoryBox.getItemCount() > 0) categoryBox.setSelectedIndex(0);
            loadCatalog();
        });
        topBar.add(showAllBtn);

        catalogModel = new DefaultTableModel(
                new String[]{"Product ID", "Product Name", "Category", "Seller ID", "Origin Hub", "Price (P/kg)", "Available (kg)", "Harvest", "Batch"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        catalogTable = new JTable(catalogModel);
        BrandTheme.styleTable(catalogTable);

        JPanel bottomBar = new JPanel(new BorderLayout(8, 4));
        bottomBar.setOpaque(false);

        countLabel.setFont(BrandTheme.FONT_BOLD);
        bottomBar.add(countLabel, BorderLayout.WEST);

        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        addPanel.setOpaque(false);
        addPanel.add(new JLabel("Order Weight (kg):"));
        addPanel.add(weightField);

        JButton addCartBtn = BrandTheme.button("Add to Cart", Color.WHITE, BrandTheme.FOREST_DARK);
        addCartBtn.addActionListener(e -> handleAddToCart());
        addPanel.add(addCartBtn);

        bottomBar.add(addPanel, BorderLayout.EAST);

        card.add(topBar, BorderLayout.NORTH);
        card.add(new JScrollPane(catalogTable), BorderLayout.CENTER);
        card.add(bottomBar, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }

    public void refresh() {
        Object prev = categoryBox.getSelectedItem();
        categoryBox.removeAllItems();
        categoryBox.addItem("All");
        for (String cat : system.getCategoryRegistry().listCategories()) {
            categoryBox.addItem(cat);
        }
        if (prev != null) {
            categoryBox.setSelectedItem(prev);
        }
        loadCatalog();
    }

    private void loadCatalog() {
        String selected = (String) categoryBox.getSelectedItem();
        showProducts(system.getInventoryService().getSortedListings(selected));
    }

    private void applyPriceFilter() {
        try {
            double min = minPriceField.getText().trim().isEmpty() ? 0.0 : Double.parseDouble(minPriceField.getText().trim());
            double max = maxPriceField.getText().trim().isEmpty() ? Double.MAX_VALUE : Double.parseDouble(maxPriceField.getText().trim());
            String selected = (String) categoryBox.getSelectedItem();
            showProducts(system.getInventoryService().filterByRange(selected, min, max));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid numeric min/max prices.");
        }
    }

    private void showProducts(List<Product> list) {
        catalogModel.setRowCount(0);
        for (Product p : list) {
            catalogModel.addRow(new Object[]{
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
        countLabel.setText("Showing " + list.size() + " product(s)");
    }

    private void handleAddToCart() {
        User u = system.getAuthService().getCurrentUser();
        int row = catalogTable.getSelectedRow();
        if (u == null || row < 0) {
            JOptionPane.showMessageDialog(this, "Select a product first.");
            return;
        }
        String pid = catalogModel.getValueAt(row, 0).toString();
        try {
            double kg = Double.parseDouble(weightField.getText().trim());
            if (!system.getCartService().addItem(u.getUserID(), pid, kg)) {
                JOptionPane.showMessageDialog(this, "Insufficient stock or invalid weight.");
                return;
            }
            if (onCartChange != null) onCartChange.run();
            JOptionPane.showMessageDialog(this, "Added " + kg + " kg (" + pid + ") to cart.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid weight in kg.");
        }
    }
}