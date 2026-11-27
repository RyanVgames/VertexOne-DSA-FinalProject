import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** Buyer-side Swing window. Pass the team's shared catalog, order store and buyer. */
public final class BuyerShoppingGUI extends JFrame {
    private final ProductManager products;
    private final OrderManager orders;
    private final User buyer;
    private final ShoppingCart cart;
    private final DefaultTableModel catalogModel = model("ID", "Product", "Category", "Unit", "Price (PHP)", "Stock", "Min. order");
    private final DefaultTableModel cartModel = model("ID", "Product", "Quantity", "Unit price (PHP)", "Subtotal (PHP)");
    private final DefaultTableModel orderModel = model("Order ID", "Date", "Items", "Total (PHP)", "Status", "Payment", "Tracking");
    private final JTable catalogTable = new JTable(catalogModel);
    private final JTable cartTable = new JTable(cartModel);
    private final JTable orderTable = new JTable(orderModel);
    private final JLabel total = new JLabel();
    private final JTabbedPane tabs = new JTabbedPane();
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    public BuyerShoppingGUI(ProductManager products, OrderManager orders, User buyer) {
        super("AgriLink - Buyer Shopping");
        this.products = products;
        this.orders = orders;
        this.buyer = buyer;
        this.cart = new ShoppingCart(products);
        if (buyer == null || buyer.role != Role.BUYER) throw new IllegalArgumentException("Buyer required.");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(960, 550);
        setLocationRelativeTo(null);
        JLabel heading = new JLabel("AGRILINK | BUYER MARKETPLACE", SwingConstants.CENTER);
        heading.setOpaque(true);
        heading.setBackground(new Color(35,110,65));
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        heading.setBorder(BorderFactory.createEmptyBorder(14,8,14,8));
        add(heading, BorderLayout.NORTH);
        tabs.addTab("Products", catalogPanel());
        tabs.addTab("Shopping Cart", cartPanel());
        tabs.addTab("My Orders", ordersPanel());
        tabs.addChangeListener(e -> refresh());
        add(tabs, BorderLayout.CENTER);
        refresh();
    }

    private static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns,0) {
            @Override public boolean isCellEditable(int row,int col) { return false; }
        };
    }
    private static String money(double amount) { return String.format(Locale.ROOT,"%.2f",amount); }
    private static JButton button(String label, Runnable action) {
        JButton b = new JButton(label); b.addActionListener(e -> action.run()); return b;
    }
    private static JPanel panel(JTable table, JPanel actions) {
        JPanel p = new JPanel(new BorderLayout(8,8));
        p.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(table),BorderLayout.CENTER);
        p.add(actions,BorderLayout.SOUTH);
        return p;
    }
    private static int selectedId(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) throw new IllegalArgumentException("Select a row first.");
        return (Integer) table.getModel().getValueAt(table.convertRowIndexToModel(row),0);
    }
    private void safe(Runnable action) {
        try { action.run(); }
        catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Please check",JOptionPane.WARNING_MESSAGE);
        }
    }
    private JPanel catalogPanel() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(button("Add to Cart", () -> safe(() -> {
            int id = selectedId(catalogTable);
            Product p = products.find(id);
            if (p == null) throw new IllegalArgumentException("Product unavailable.");
            String input = JOptionPane.showInputDialog(this,"Quantity (" + p.unit + "):",p.minimumOrder);
            if (input == null) return;
            cart.add(id,Integer.parseInt(input.trim())); refresh();
            JOptionPane.showMessageDialog(this,"Added to cart.");
        })));
        actions.add(button("Refresh",this::refresh));
        return panel(catalogTable,actions);
    }
    private JPanel cartPanel() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(button("Update Quantity",() -> safe(() -> {
            int id = selectedId(cartTable);
            String input = JOptionPane.showInputDialog(this,"New quantity:");
            if (input != null) { cart.setQuantity(id,Integer.parseInt(input.trim())); refresh(); }
        })));
        actions.add(button("Remove",() -> safe(() -> { cart.remove(selectedId(cartTable)); refresh(); })));
        actions.add(button("Checkout",() -> safe(this::checkout)));
        actions.add(total);
        return panel(cartTable,actions);
    }
    private JPanel ordersPanel() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(button("Refresh Status",this::refresh));
        actions.add(button("View Order Details",() -> safe(() -> {
            int id = selectedId(orderTable);
            for (Order order : orders.ordersFor(buyer.id)) if (order.id == id) {
                StringBuilder details = new StringBuilder("Order #" + id + "\nStatus: " + order.status + "\nAddress: " + order.deliveryAddress + "\n\n");
                for (OrderItem item : order.items) details.append(item.productName).append(" x ").append(item.quantity).append(" = PHP ").append(money(item.subtotal())).append('\n');
                details.append("\nTotal: PHP ").append(money(order.total()));
                JTextArea area = new JTextArea(details.toString(),12,40);
                area.setEditable(false); area.setLineWrap(true); area.setWrapStyleWord(true);
                JOptionPane.showMessageDialog(this,new JScrollPane(area),"Order Details",JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            throw new IllegalArgumentException("Order not found.");
        })));
        return panel(orderTable,actions);
    }
    private void checkout() {
        if (cart.isEmpty()) throw new IllegalArgumentException("Your cart is empty.");
        JTextField address = new JTextField(buyer.address == null ? "" : buyer.address,25);
        JComboBox<PaymentMethod> payment = new JComboBox<>(PaymentMethod.values());
        JPanel form = new JPanel(new GridLayout(0,1,5,5));
        form.add(new JLabel("Delivery address:")); form.add(address);
        form.add(new JLabel("Payment method (record only; no payment is collected):")); form.add(payment);
        form.add(new JLabel("Subtotal: PHP " + money(cart.subtotal()) + " | Delivery fee: PHP 0.00"));
        if (JOptionPane.showConfirmDialog(this,form,"Confirm Checkout",JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        Order order = orders.checkout(buyer,cart,address.getText(),(PaymentMethod)payment.getSelectedItem());
        refresh(); tabs.setSelectedIndex(2);
        JOptionPane.showMessageDialog(this,"Order #" + order.id + " placed successfully.");
    }
    private void refresh() {
        catalogModel.setRowCount(0);
        for (Product p : products.all()) catalogModel.addRow(new Object[]{p.id,p.name,p.category,p.unit,money(p.price),p.stock,p.minimumOrder});
        cartModel.setRowCount(0);
        for (OrderItem item : cart.items()) cartModel.addRow(new Object[]{item.productId,item.productName,item.quantity,money(item.unitPrice),money(item.subtotal())});
        total.setText("Total: PHP " + money(cart.subtotal()));
        orderModel.setRowCount(0);
        for (Order o : orders.ordersFor(buyer.id)) orderModel.addRow(new Object[]{o.id,DATE.format(Instant.ofEpochMilli(o.createdAt)),o.items.size(),money(o.total()),o.status,o.paymentStatus,o.trackingNumber == null ? "-" : o.trackingNumber});
    }
    // Standalone demo only; team integration should pass shared instances instead.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ProductManager products = new ProductManager();
            products.add(new Product(101,"Rice","Grains",50.0,1.0,100,"F001"));
            products.add(new Product(102,"Mango","Fruits",120.0,1.0,50,"F002"));
            User buyer = new User("B001","Demo Buyer",Role.BUYER,"");
            new BuyerShoppingGUI(products,new OrderManager(products),buyer).setVisible(true);
        });
    }
}
