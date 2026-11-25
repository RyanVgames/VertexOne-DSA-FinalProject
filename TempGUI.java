package agrLink;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TempGUI extends JFrame {

    private static final String[] CATEGORIES = {
            "All Crops", "Vegetables", "Fruits", "Grains & Root Crops", "Industrial / Copra"
    };

    private final ProductCateg avl = new ProductCateg();
    private final DefaultTableModel tableModel;
    private final JTable productTable;
    private final JLabel summaryLabel = new JLabel();

    private String activeCategory = "All Crops";

    private final JComboBox<String> categoryFilterBox = new JComboBox<>(CATEGORIES);
    private final JTextField searchField = new JTextField(14);

    private final JTextField idField = new JTextField(8);
    private final JComboBox<String> formCategoryBox = new JComboBox<>(
            new String[]{"Vegetables", "Fruits", "Grains & Root Crops", "Industrial / Copra"}
    );
    private final JTextField nameField = new JTextField(12);
    private final JTextField farmerField = new JTextField(11);
    private final JTextField originField = new JTextField(9);
    private final JTextField priceField = new JTextField(7);
    private final JTextField stockField = new JTextField(7);

    public TempGUI() {
        super("AgriLink - Market Product Categories");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1020, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        tableModel = new DefaultTableModel(
                new String[]{"Code", "Product Name", "Category", "Seller / Farmer", "Origin", "Price (P/kg)", "Available (kg)"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        productTable = new JTable(tableModel);
        productTable.setRowHeight(24);
        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && productTable.getSelectedRow() >= 0) {
                loadSelectedRowIntoForm(productTable.getSelectedRow());
            }
        });

        add(buildTopBar(), BorderLayout.NORTH);
        add(new JScrollPane(productTable), BorderLayout.CENTER);
        add(buildBottomForm(), BorderLayout.SOUTH);

        seedMarketItems();
        refreshCatalog();
    }

    private JPanel buildTopBar() {
        JPanel topPanel = new JPanel(new BorderLayout(6, 6));
        topPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        filterRow.add(new JLabel("Category:"));

        categoryFilterBox.addActionListener(e -> {
            activeCategory = (String) categoryFilterBox.getSelectedItem();
            refreshCatalog();
        });
        filterRow.add(categoryFilterBox);

        filterRow.add(new JLabel("Search ID / Name:"));
        filterRow.add(searchField);

        JButton btnSearch = new JButton("Find");
        JButton btnReset = new JButton("Reset");

        btnSearch.addActionListener(e -> applySearch());
        btnReset.addActionListener(e -> {
            searchField.setText("");
            categoryFilterBox.setSelectedItem("All Crops");
            activeCategory = "All Crops";
            refreshCatalog();
        });

        filterRow.add(btnSearch);
        filterRow.add(btnReset);

        summaryLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        topPanel.add(filterRow, BorderLayout.WEST);
        topPanel.add(summaryLabel, BorderLayout.EAST);

        return topPanel;
    }

    private JPanel buildBottomForm() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(BorderFactory.createTitledBorder("Manage Market Listing"));

        JPanel formRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        formRow.add(new JLabel("Code:"));
        formRow.add(idField);

        formRow.add(new JLabel("Category:"));
        formRow.add(formCategoryBox);

        formRow.add(new JLabel("Product:"));
        formRow.add(nameField);

        formRow.add(new JLabel("Farmer:"));
        formRow.add(farmerField);

        formRow.add(new JLabel("Origin:"));
        formRow.add(originField);

        formRow.add(new JLabel("P/kg:"));
        formRow.add(priceField);

        formRow.add(new JLabel("Stock (kg):"));
        formRow.add(stockField);

        JButton btnSave = new JButton("Save Listing");
        JButton btnRemove = new JButton("Remove");
        JButton btnClear = new JButton("Clear");

        btnSave.addActionListener(e -> saveListing());
        btnRemove.addActionListener(e -> removeListing());
        btnClear.addActionListener(e -> clearForm());

        formRow.add(btnSave);
        formRow.add(btnRemove);
        formRow.add(btnClear);

        wrapper.add(formRow, BorderLayout.CENTER);
        return wrapper;
    }

    private void loadSelectedRowIntoForm(int row) {
        idField.setText(tableModel.getValueAt(row, 0).toString());
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        String cat = tableModel.getValueAt(row, 2).toString();
        formCategoryBox.setSelectedItem(cat);
        farmerField.setText(tableModel.getValueAt(row, 3).toString());
        originField.setText(tableModel.getValueAt(row, 4).toString());
        priceField.setText(tableModel.getValueAt(row, 5).toString());
        stockField.setText(tableModel.getValueAt(row, 6).toString());
    }

    private void saveListing() {
        String id = idField.getText().trim();
        String category = (String) formCategoryBox.getSelectedItem();
        String rawName = nameField.getText().trim();
        String farmer = farmerField.getText().trim();
        String origin = originField.getText().trim();

        if (id.isEmpty() || rawName.isEmpty() || farmer.isEmpty() || origin.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill in Code, Product, Farmer, and Origin.");
            return;
        }

        try {
            double price = Double.parseDouble(priceField.getText().trim());
            double stock = Double.parseDouble(stockField.getText().trim());
            if (price < 0 || stock < 0) {
                throw new NumberFormatException();
            }

            // Encode category in cropName with a simple tag so CropListing stays unchanged
            String encodedName = formatCategoryName(category, rawName);
            avl.insert(id, new CropListing(id, encodedName, farmer, origin, price, stock));
            refreshCatalog();
            JOptionPane.showMessageDialog(this, "Saved listing " + id + ".");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Price and Stock must be valid non-negative numbers.");
        }
    }

    private void removeListing() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a row or enter a Code to remove.");
            return;
        }

        if (avl.delete(id)) {
            clearForm();
            refreshCatalog();
        } else {
            JOptionPane.showMessageDialog(this, "No product found with code: " + id);
        }
    }

    private void applySearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            refreshCatalog();
            return;
        }

        List<CropListing> matches = new ArrayList<>();
        for (CropListing item : avl.getInOrder()) {
            String itemCat = extractCategory(item.cropName);
            String cleanName = stripCategoryTag(item.cropName);
            boolean categoryOk = "All Crops".equals(activeCategory) || activeCategory.equals(itemCat);
            boolean textOk = item.cropId.toLowerCase().contains(query)
                    || cleanName.toLowerCase().contains(query);
            if (categoryOk && textOk) {
                matches.add(item);
            }
        }
        renderRows(matches);
    }

    private void refreshCatalog() {
        List<CropListing> filtered = new ArrayList<>();
        for (CropListing item : avl.getInOrder()) {
            String itemCat = extractCategory(item.cropName);
            if ("All Crops".equals(activeCategory) || activeCategory.equals(itemCat)) {
                filtered.add(item);
            }
        }
        renderRows(filtered);
    }

    private void renderRows(List<CropListing> items) {
        tableModel.setRowCount(0);
        for (CropListing item : items) {
            tableModel.addRow(new Object[]{
                    item.cropId,
                    stripCategoryTag(item.cropName),
                    extractCategory(item.cropName),
                    item.farmerName,
                    item.originLocation,
                    String.format("%.2f", item.pricePerKg),
                    String.format("%.1f", item.availableKg)
            });
        }
        summaryLabel.setText(String.format(
                "Showing %d item(s)  |  AVL Total: %d (Height: %d)",
                items.size(), avl.size(), avl.treeHeight()
        ));
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        farmerField.setText("");
        originField.setText("");
        priceField.setText("");
        stockField.setText("");
        productTable.clearSelection();
    }

    private String formatCategoryName(String category, String productName) {
        return "[" + category + "] " + stripCategoryTag(productName);
    }

    private String extractCategory(String cropName) {
        if (cropName != null && cropName.startsWith("[") && cropName.contains("] ")) {
            int end = cropName.indexOf("] ");
            return cropName.substring(1, end);
        }
        return "Vegetables";
    }

    private String stripCategoryTag(String cropName) {
        if (cropName != null && cropName.startsWith("[") && cropName.contains("] ")) {
            return cropName.substring(cropName.indexOf("] ") + 2);
        }
        return cropName == null ? "" : cropName;
    }

    private void seedMarketItems() {
        avl.insert("P-101", new CropListing("P-101", formatCategoryName("Vegetables", "Red Onions"), "J. Cruz", "Boac", 110.0, 85.0));
        avl.insert("P-102", new CropListing("P-102", formatCategoryName("Fruits", "Calamansi"), "M. Santos", "Boac", 45.0, 140.0));
        avl.insert("P-103", new CropListing("P-103", formatCategoryName("Fruits", "Saba Banana"), "R. Reyes", "Mogpog", 28.5, 320.0));
        avl.insert("P-104", new CropListing("P-104", formatCategoryName("Grains & Root Crops", "Sweet Potato"), "E. Garcia", "Mogpog", 32.0, 210.0));
        avl.insert("P-105", new CropListing("P-105", formatCategoryName("Industrial / Copra", "Coconut Copra"), "A. Perez", "Sta. Cruz", 38.0, 500.0));
    }
}