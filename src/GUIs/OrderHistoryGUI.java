package GUIs;

import Models.Order;
import Models.OrderItem;
import Models.SubOrder;
import Models.User;
import OtherSystems.AgriLinkSystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class OrderHistoryGUI extends JPanel {

    private final AgriLinkSystem system;
    private final Runnable onOrderChange;

    private final DefaultTableModel ordersModel;
    private final JTable ordersTable;
    private final JTextArea detailArea = new JTextArea();

    public OrderHistoryGUI(AgriLinkSystem system, Runnable onOrderChange) {
        this.system = system;
        this.onOrderChange = onOrderChange;

        setLayout(new BorderLayout(12, 12));
        setBackground(BrandTheme.PAPER_BG);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel topCard = BrandTheme.createCard(new BorderLayout(8, 8));
        JLabel title = new JLabel("Order History");
        title.setFont(BrandTheme.FONT_SECTION);

        ordersModel = new DefaultTableModel(
                new String[]{"Order ID", "Buyer ID", "Created At", "Sub-Orders", "Grand Total (P)", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        ordersTable = new JTable(ordersModel);
        BrandTheme.styleTable(ordersTable);
        ordersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && ordersTable.getSelectedRow() >= 0) {
                showDetails(ordersModel.getValueAt(ordersTable.getSelectedRow(), 0).toString());
            }
        });

        JPanel bottomBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        bottomBtn.setOpaque(false);
        JButton cancelBtn = BrandTheme.button("Cancel Order", Color.WHITE, BrandTheme.DANGER_RED);
        cancelBtn.addActionListener(e -> cancelOrder());
        bottomBtn.add(cancelBtn);

        topCard.add(title, BorderLayout.NORTH);
        topCard.add(new JScrollPane(ordersTable), BorderLayout.CENTER);
        topCard.add(bottomBtn, BorderLayout.SOUTH);

        JPanel bottomCard = BrandTheme.createCard(new BorderLayout(8, 8));
        JLabel detTitle = new JLabel("Order & Sub-Order Details");
        detTitle.setFont(BrandTheme.FONT_SECTION);

        detailArea.setEditable(false);
        detailArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        detailArea.setBackground(BrandTheme.ROW_ALT);

        bottomCard.add(detTitle, BorderLayout.NORTH);
        bottomCard.add(new JScrollPane(detailArea), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topCard, bottomCard);
        split.setResizeWeight(0.5);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);
    }

    public void refresh() {
        User u = system.getAuthService().getCurrentUser();
        ordersModel.setRowCount(0);
        detailArea.setText("Select an order row to inspect sub-orders and delivery paths.");
        if (u == null) return;

        List<Order> list = "Admin".equalsIgnoreCase(u.getRole())
                ? List.copyOf(system.getCheckoutAndOrder().getOrderMap().values())
                : system.getCheckoutAndOrder().getBuyerOrderHistory(u.getUserID());

        for (Order o : list) {
            ordersModel.addRow(new Object[]{
                    o.getOrderID(),
                    o.getBuyerID(),
                    o.getCreatedAt(),
                    o.getSubOrders().size(),
                    String.format("%.2f", o.getGrandTotal()),
                    o.getStatus()
            });
        }
    }

    private void showDetails(String orderID) {
        Order o = system.getCheckoutAndOrder().getOrderDetails(orderID);
        if (o == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append("Order: ").append(o.getOrderID())
                .append(" | Buyer: ").append(o.getBuyerID())
                .append(" | Status: ").append(o.getStatus())
                .append(" | Grand Total: P").append(String.format("%.2f", o.getGrandTotal())).append("\n\n");

        for (SubOrder sub : o.getSubOrders()) {
            sb.append("SubOrder ").append(sub.getSubOrderID())
                    .append(" (Seller: ").append(sub.getSellerID()).append(")")
                    .append(" | Status: ").append(sub.getStatus())
                    .append(" | Delivery: P").append(String.format("%.2f", sub.getDeliveryFee()))
                    .append(" | Total: P").append(String.format("%.2f", sub.calculateTotal())).append("\n");
            sb.append("  Route: ").append(String.join(" -> ", sub.getRoutePath())).append("\n");
            for (OrderItem item : sub.getItems()) {
                sb.append(String.format("    - %s (%s): %.1f kg @ P%.2f = P%.2f\n",
                        item.getProductName(), item.getProductID(),
                        item.getWeightKg(), item.getPricePerKilo(), item.getLineTotal()));
            }
        }
        detailArea.setText(sb.toString());
    }

    private void cancelOrder() {
        int row = ordersTable.getSelectedRow();
        if (row < 0) return;
        String oid = ordersModel.getValueAt(row, 0).toString();
        if (system.getCheckoutAndOrder().cancelOrder(oid)) {
            if (onOrderChange != null) onOrderChange.run();
            JOptionPane.showMessageDialog(this, "Order " + oid + " cancelled and stock restored.");
        } else {
            JOptionPane.showMessageDialog(this, "Order cannot be cancelled.");
        }
    }
}