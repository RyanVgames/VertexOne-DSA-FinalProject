
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TempGUI extends JFrame {

    private static final String[] CATEGORIES = {
            "All Crops", "Vegetables", "Fruits", "Grains & Root Crops", "Industrial / Copra"
    };

    private final CatalogSecurity security = new CatalogSecurity(java.util.prefs.Preferences.userRoot().node("agrilink/catalog-security"));
    private final JLabel securityStatus = new JLabel("Locked - browsing only");
    private final JButton loginButton = new JButton("Admin login");
    private ProductCateg avl = new ProductCateg();
    private final MarketBridge bridge;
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

    public TempGUI(ProductManager products) {
        super("AgriLink - Market Product Categories");
        bridge = new MarketBridge(products);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1120, 700);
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

        new javax.swing.Timer(1000,e->updateSecurity()).start();
        add(buildTopBar(), BorderLayout.NORTH);
        add(new JScrollPane(productTable), BorderLayout.CENTER);
        add(buildBottomForm(), BorderLayout.SOUTH);

        seedMarketItems();
        addWindowListener(new java.awt.event.WindowAdapter(){public void windowActivated(java.awt.event.WindowEvent e){refreshCatalog();}});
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
        JPanel securityRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        loginButton.addActionListener(e -> toggleAdmin());
        securityRow.add(loginButton); securityRow.add(securityStatus); topPanel.add(securityRow, BorderLayout.SOUTH);

        return topPanel;
    }

    private JPanel buildBottomForm() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(BorderFactory.createTitledBorder("Manage Market Listing"));

        JPanel formRow = new JPanel(new GridLayout(0, 4, 8, 6));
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
        if (!requireLogin()) return;
        String id = idField.getText().trim();
        String category = (String) formCategoryBox.getSelectedItem();
        String rawName = nameField.getText().trim();
        String farmer = farmerField.getText().trim();
        String origin = originField.getText().trim();

        if (id.isEmpty() || rawName.isEmpty() || farmer.isEmpty() || origin.isEmpty()) {
            JOptionPane.showMessageDialog(productTable, "Fill in Code, Product, Farmer, and Origin.");
            return;
        }

        try {
            double price = Double.parseDouble(priceField.getText().trim());
            double stock = Double.parseDouble(stockField.getText().trim());
            if (!Double.isFinite(price) || !Double.isFinite(stock) || price < 0 || stock < 0) {
                throw new NumberFormatException();
            }

            // Encode category in cropName with a simple tag so CropListing stays unchanged
            String encodedName = formatCategoryName(category, rawName);
            bridge.save(new CropListing(id, encodedName, farmer, origin, price, stock));
            refreshCatalog();
            JOptionPane.showMessageDialog(productTable, "Saved listing " + id + ".");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(productTable, "Price and Stock must be valid non-negative numbers.");
        }
    }

    private void removeListing() {
        if (!requireLogin()) return;
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(productTable, "Select a row or enter a Code to remove.");
            return;
        }

        if (bridge.delete(id)) {
            clearForm();
            refreshCatalog();
        } else {
            JOptionPane.showMessageDialog(productTable, "No product found with code: " + id);
        }
    }

    private void applySearch() {
        avl=bridge.snapshot();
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

    public void refreshCatalog() {
        avl=bridge.snapshot();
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

    private boolean requireLogin(){
        if(security.signedIn()){security.touch();return true;}
        JOptionPane.showMessageDialog(productTable,"Admin login is required to modify crop listings."); return false;
    }
    boolean isAdminSignedIn(){return security.signedIn();}
    boolean isAdminConfigured(){return security.configured();}
    void toggleAdmin(){if(security.signedIn()){security.logout();clearForm();}else authenticate();updateSecurity();}
    private void updateSecurity(){loginButton.setText(security.signedIn()?"Log out":"Admin login");securityStatus.setText(security.signedIn()?"Signed in as "+security.username():"Locked - browsing only");}
    String adminUsername(){return security.username();}
    void changeCredentials(Component parent){
        if(!security.signedIn()){JOptionPane.showMessageDialog(parent,"Sign in first.");return;}
        JTextField name=new JTextField(security.username()); JPasswordField current=new JPasswordField(), next=new JPasswordField(), confirm=new JPasswordField();
        JPanel form=new JPanel(new GridLayout(0,1,4,4));
        form.add(new JLabel("New username"));form.add(name);form.add(new JLabel("Current password"));form.add(current);form.add(new JLabel("New password (12+ characters; blank to keep)"));form.add(next);form.add(new JLabel("Confirm new password"));form.add(confirm);
        if(JOptionPane.showConfirmDialog(parent,form,"Change credentials",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        char[] a=current.getPassword(),b=next.getPassword(),c=confirm.getPassword();
        try{if(!java.util.Arrays.equals(b,c))throw new IllegalArgumentException("Passwords do not match.");security.change(name.getText().trim(),a,b);JOptionPane.showMessageDialog(parent,"Credentials updated. Please sign in again.");}catch(RuntimeException ex){JOptionPane.showMessageDialog(parent,ex.getMessage());}finally{java.util.Arrays.fill(a,'\0');java.util.Arrays.fill(b,'\0');java.util.Arrays.fill(c,'\0');updateSecurity();}
    }
    private void authenticate(){
        boolean setup=!security.configured();
        JTextField username=new JTextField(security.username(),18); username.setEditable(!setup);
        JPasswordField password=new JPasswordField(18), confirm=new JPasswordField(18);
        JPanel form=new JPanel(new GridLayout(0,1,5,5));
        form.add(new JLabel(setup?"First use: create your administrator password (12+ characters).":"Sign in to manage crop listings."));
        form.add(new JLabel("Username"));form.add(username);form.add(new JLabel("Password"));form.add(password);
        if(setup){form.add(new JLabel("Confirm password"));form.add(confirm);}
        if(JOptionPane.showConfirmDialog(productTable,form,setup?"Administrator setup":"Administrator login",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        char[] secret=password.getPassword(), repeat=confirm.getPassword();
        try{if(setup){if(!java.util.Arrays.equals(secret,repeat))throw new IllegalArgumentException("Passwords do not match.");security.setup(secret);}
            if(!security.login(username.getText().trim(),secret))JOptionPane.showMessageDialog(productTable,security.blocked()?"Too many attempts. Try again in one minute.":"Invalid username or password.");
        }catch(IllegalArgumentException|IllegalStateException ex){JOptionPane.showMessageDialog(productTable,ex.getMessage());}
        finally{java.util.Arrays.fill(secret,'\0');java.util.Arrays.fill(repeat,'\0');password.setText("");confirm.setText("");}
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
        bridge.save(new CropListing("P-101", formatCategoryName("Vegetables", "Red Onions"), "J. Cruz", "Boac", 110.0, 85.0));
        bridge.save(new CropListing("P-102", formatCategoryName("Fruits", "Calamansi"), "M. Santos", "Boac", 45.0, 140.0));
        bridge.save(new CropListing("P-103", formatCategoryName("Fruits", "Saba Banana"), "R. Reyes", "Mogpog", 28.5, 320.0));
        bridge.save(new CropListing("P-104", formatCategoryName("Grains & Root Crops", "Sweet Potato"), "E. Garcia", "Mogpog", 32.0, 210.0));
        bridge.save(new CropListing("P-105", formatCategoryName("Industrial / Copra", "Coconut Copra"), "A. Perez", "Sta. Cruz", 38.0, 500.0));
    }
}