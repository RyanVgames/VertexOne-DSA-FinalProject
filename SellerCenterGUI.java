package agrilink.sellerintegration;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

public final class SellerCenterGUI extends JFrame {
    private final SellerCenter sellerCenter;
    private final DashboardService dashboardService;
    private final String sellerID;
    private final DefaultTableModel listingsModel = model("ID", "Product", "Category", "Origin", "Price/kg (PHP)", "Stock (kg)", "Harvest", "Batch");
    private final DefaultTableModel ordersModel = model("Suborder ID", "Order ID", "Created", "Origin", "Destination", "Status", "Subtotal (PHP)");
    private final DefaultTableModel salesModel = model("Product ID", "Product", "Sold (kg)", "Delivered sales (PHP)");
    private final JTable listings = table(listingsModel), orders = table(ordersModel), sales = table(salesModel);
    private final JLabel notice = new JLabel("Ready"), metrics = new JLabel(" ");
    private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{"All", "PENDING", "CONFIRMED", "IN_TRANSIT", "DELIVERED", "CANCELLED"});
    private final JTextField from = new JTextField(10), to = new JTextField(10);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    public SellerCenterGUI(SellerCenter sellerCenter, DashboardService dashboardService, String sellerID) {
        super("AgriLink - Seller Center");
        this.sellerCenter = Objects.requireNonNull(sellerCenter);
        this.dashboardService = Objects.requireNonNull(dashboardService);
        this.sellerID = Values.text(sellerID);
        sellerCenter.getSellerListings(sellerID);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1050, 620);
        setLocationByPlatform(true);
        JLabel heading = new JLabel("AGRILINK | SELLER CENTER | " + sellerID, SwingConstants.CENTER);
        heading.setOpaque(true);
        heading.setBackground(new Color(35, 110, 65));
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 19));
        heading.setBorder(BorderFactory.createEmptyBorder(14, 8, 14, 8));
        add(heading, BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("My Listings", listingPanel());
        tabs.addTab("Incoming Orders", orderPanel());
        tabs.addTab("Sales Summary", salesPanel());
        tabs.addChangeListener(e -> safe(this::refreshAll));
        add(tabs, BorderLayout.CENTER);
        notice.setBorder(BorderFactory.createEmptyBorder(6, 10, 8, 10));
        add(notice, BorderLayout.SOUTH);
        safe(this::refreshAll);
    }
    static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
    }
    static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);
        table.setAutoCreateRowSorter(true);
        return table;
    }
    private void safe(Runnable task) {
        try { task.run(); }
        catch (RuntimeException e) { notice.setText(e.getMessage()); }
    }
    private JButton button(String label, Runnable task) {
        JButton b = new JButton(label);
        b.addActionListener(e -> safe(task));
        return b;
    }
    private static JPanel panel(JTable table) {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }
    private JPanel listingPanel() {
        JPanel p = panel(listings), actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(button("Publish Listing", this::publish));
        actions.add(button("Edit Price", () -> {
            int id = selectedProduct();
            String price = JOptionPane.showInputDialog(this, "New price per kilogram (PHP):");
            if (price != null) { sellerCenter.editListingPrice(sellerID, id, new BigDecimal(price.trim())); refreshAll(); notice.setText("Price updated."); }
        }));
        actions.add(button("Restock", () -> {
            int id = selectedProduct();
            String weight = JOptionPane.showInputDialog(this, "Additional kilograms:");
            if (weight != null) { sellerCenter.restockListing(sellerID, id, new BigDecimal(weight.trim())); refreshAll(); notice.setText("Stock updated."); }
        }));
        actions.add(button("Delist", () -> {
            int id = selectedProduct();
            if (JOptionPane.showConfirmDialog(this, "Remove listing from the marketplace? Existing orders remain valid.", "Delist", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                sellerCenter.delistProduct(sellerID, id); refreshAll(); notice.setText("Listing removed.");
            }
        }));
        actions.add(button("Refresh", this::refreshAll));
        p.add(actions, BorderLayout.SOUTH);
        return p;
    }
    private int selectedProduct() { return ((Number) selected(listings, 0)).intValue(); }
    private long selectedSuborder() { return ((Number) selected(orders, 0)).longValue(); }
    static Object selected(JTable table, int column) {
        int row = table.getSelectedRow();
        if (row < 0) throw new IllegalArgumentException("Select a row first.");
        return table.getModel().getValueAt(table.convertRowIndexToModel(row), column);
    }
    private void publish() {
        String origin = sellerCenter.getUserMap().get(sellerID).locationID();
        JTextField[] fields = {new JTextField(), new JTextField(), new JTextField(), new JTextField(origin), new JTextField(), new JTextField(), new JTextField(LocalDate.now().toString()), new JTextField()};
        String[] names = {"Product ID (integer)", "Product name", "Category", "Origin location ID", "Price per kg (PHP)", "Available kg", "Harvest date (YYYY-MM-DD)", "Batch number"};
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
        for (int i = 0; i < fields.length; i++) { form.add(new JLabel(names[i])); form.add(fields[i]); }
        if (JOptionPane.showConfirmDialog(this, form, "Publish listing", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        sellerCenter.publishListing(sellerID, Integer.parseInt(fields[0].getText().trim()), fields[1].getText(), fields[2].getText(), fields[3].getText(), new BigDecimal(fields[4].getText().trim()), new BigDecimal(fields[5].getText().trim()), LocalDate.parse(fields[6].getText().trim()), fields[7].getText());
        refreshAll(); notice.setText("Listing published.");
    }
    private JPanel orderPanel() {
        JPanel p = panel(orders), actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(new JLabel("Status:")); actions.add(statusFilter);
        statusFilter.addActionListener(e -> safe(this::refreshOrders));
        actions.add(button("Refresh", this::refreshAll));
        actions.add(button("Confirm Next", () -> { SubOrder s = sellerCenter.confirmNextOrder(sellerID); refreshAll(); notice.setText("Confirmed suborder #" + s.subOrderID()); }));
        actions.add(button("Advance Selected", () -> { SubOrder s = sellerCenter.advanceSubOrderStatus(sellerID, selectedSuborder()); refreshAll(); notice.setText("Suborder #" + s.subOrderID() + ": " + s.status()); }));
        actions.add(button("Details", () -> showDetails(sellerCenter.findOrder(sellerID, selectedSuborder()))));
        actions.add(button("Find Suborder", () -> {
            String id = JOptionPane.showInputDialog(this, "Suborder ID:");
            if (id != null) showDetails(sellerCenter.findOrder(sellerID, Long.parseLong(id.trim())));
        }));
        p.add(actions, BorderLayout.SOUTH);
        return p;
    }
    private void showDetails(SubOrder s) {
        StringBuilder details = new StringBuilder("Order #" + s.orderID() + " / Suborder #" + s.subOrderID() + "\nStatus: " + s.status() + "\nOrigin: " + s.originLocationID() + "\nDestination: " + s.destinationLocationID() + "\n\n");
        for (OrderItem item : s.items()) details.append(item.productName()).append(" | ").append(item.weightKg()).append(" kg | PHP ").append(item.getLineTotal()).append('\n');
        details.append("Merchandise: PHP ").append(s.merchandiseTotal()).append("\nDelivery fee: PHP ").append(s.deliveryFee());
        JTextArea text = new JTextArea(details.toString(), 14, 48); text.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(text), "Suborder details", JOptionPane.INFORMATION_MESSAGE);
    }
    private JPanel salesPanel() {
        JPanel p = panel(sales), actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(metrics, BorderLayout.NORTH);
        actions.add(new JLabel("Order date from (YYYY-MM-DD):")); actions.add(from);
        actions.add(new JLabel("To:")); actions.add(to);
        actions.add(button("Apply / Refresh", this::refreshSales));
        actions.add(button("Clear Dates", () -> { from.setText(""); to.setText(""); refreshSales(); }));
        p.add(actions, BorderLayout.SOUTH);
        return p;
    }
    private void refreshAll() { refreshListings(); refreshOrders(); refreshSales(); }
    private void refreshListings() {
        List<Product> data = sellerCenter.getSellerListings(sellerID);
        listingsModel.setRowCount(0);
        for (Product p : data) listingsModel.addRow(new Object[]{p.productID(), p.productName(), p.category(), p.originLocationID(), p.pricePerKilo(), p.weightKg(), p.harvestDate(), p.batchNum()});
    }
    private void refreshOrders() {
        List<SubOrder> data = sellerCenter.getSellerOrders(sellerID);
        ordersModel.setRowCount(0);
        String filter = (String) statusFilter.getSelectedItem();
        for (SubOrder s : data) if ("All".equals(filter) || s.status().name().equals(filter)) ordersModel.addRow(new Object[]{s.subOrderID(), s.orderID(), DATE.format(s.createdAt()), s.originLocationID(), s.destinationLocationID(), s.status(), s.merchandiseTotal()});
        notice.setText("Pending suborders: " + sellerCenter.getIncomingSubOrders(sellerID).size());
    }
    private static LocalDate date(JTextField field) { return field.getText().isBlank() ? null : LocalDate.parse(field.getText().trim()); }
    private void refreshSales() {
        SellerTransactionSummary.Summary result = dashboardService.getSellerOverview(sellerID, date(from), date(to), ZoneId.systemDefault());
        salesModel.setRowCount(0);
        for (var product : result.products()) salesModel.addRow(new Object[]{product.productID(), product.productName(), product.quantity(), product.revenue()});
        metrics.setText("Delivered: " + result.deliveredOrders() + " | Pending: " + result.pendingOrders() + " | Active: " + result.activeOrders() + " | Cancelled: " + result.cancelledOrders() + " | Sold: " + result.quantitySold() + " kg | Delivered sales: PHP " + result.revenue());
    }
}
