package GUIs;

import Models.CartItem;
import Models.Order;
import Models.User;
import OtherSystems.AgriLinkSystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CartGUI extends JPanel {

    private final AgriLinkSystem system;
    private final Runnable onStateChange;

    private final DefaultTableModel cartModel;
    private final JTable cartTable;
    private final JTextField newWeightField = new JTextField(6);
    private final JTextArea summaryArea = new JTextArea();

    public CartGUI(AgriLinkSystem system, Runnable onStateChange) {
        this.system = system;
        this.onStateChange = onStateChange;

        setLayout(new BorderLayout(12, 12));
        setBackground(BrandTheme.PAPER_BG);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel leftCard = BrandTheme.createCard(new BorderLayout(8, 8));
        JLabel title = new JLabel("Shopping Cart Items");
        title.setFont(BrandTheme.FONT_SECTION);

        cartModel = new DefaultTableModel(
                new String[]{"Product ID", "Name", "Seller ID", "Origin Hub", "Price (P/kg)", "Weight (kg)", "Line Total (P)"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartModel);
        BrandTheme.styleTable(cartTable);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        actions.setOpaque(false);
        actions.add(new JLabel("New Weight (kg):"));
        actions.add(newWeightField);

        JButton updateBtn = BrandTheme.secondaryButton("Update Weight");
        JButton removeBtn = BrandTheme.button("Remove", Color.WHITE, BrandTheme.DANGER_RED);
        JButton clearBtn = BrandTheme.secondaryButton("Clear Cart");

        updateBtn.addActionListener(e -> updateWeight());
        removeBtn.addActionListener(e -> removeItem());
        clearBtn.addActionListener(e -> {
            User u = system.getAuthService().getCurrentUser();
            if (u != null) {
                system.getCartService().clearCart(u.getUserID());
                if (onStateChange != null) onStateChange.run();
            }
        });

        actions.add(updateBtn);
        actions.add(removeBtn);
        actions.add(clearBtn);

        leftCard.add(title, BorderLayout.NORTH);
        leftCard.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        leftCard.add(actions, BorderLayout.SOUTH);

        JPanel rightCard = BrandTheme.createCard(new BorderLayout(8, 8));
        rightCard.setPreferredSize(new Dimension(360, 0));
        JLabel sumTitle = new JLabel("Route & Checkout Summary");
        sumTitle.setFont(BrandTheme.FONT_SECTION);

        summaryArea.setEditable(false);
        summaryArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        summaryArea.setBackground(BrandTheme.ROW_ALT);

        JButton checkoutBtn = BrandTheme.button("Place Order", Color.WHITE, BrandTheme.FOREST_DARK);
        checkoutBtn.addActionListener(e -> checkout());

        rightCard.add(sumTitle, BorderLayout.NORTH);
        rightCard.add(new JScrollPane(summaryArea), BorderLayout.CENTER);
        rightCard.add(checkoutBtn, BorderLayout.SOUTH);

        add(leftCard, BorderLayout.CENTER);
        add(rightCard, BorderLayout.EAST);
    }

    public void refresh() {
        User u = system.getAuthService().getCurrentUser();
        cartModel.setRowCount(0);
        if (u == null) return;

        List<CartItem> items = system.getCartService().getCartSummary(u.getUserID());
        for (CartItem item : items) {
            cartModel.addRow(new Object[]{
                    item.getProductID(),
                    item.getProductName(),
                    item.getSellerID(),
                    item.getOriginLocationID(),
                    String.format("%.2f", item.getPricePerKilo()),
                    String.format("%.1f", item.getWeightKg()),
                    String.format("%.2f", item.getLineTotal())
            });
        }
        updateSummary(u, items);
    }

    private void updateSummary(User buyer, List<CartItem> items) {
        if (items.isEmpty()) {
            summaryArea.setText("Cart is empty.\nAdd products from Product Catalog.");
            return;
        }

        Map<String, List<CartItem>> grouped = new LinkedHashMap<>();
        for (CartItem ci : items) {
            grouped.computeIfAbsent(ci.getSellerID(), k -> new ArrayList<>()).add(ci);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Destination: ").append(buyer.getLocationID()).append("\n");
        sb.append("Sub-Orders : ").append(grouped.size()).append("\n\n");

        double goodsSum = 0.0;
        double feeSum = 0.0;

        for (Map.Entry<String, List<CartItem>> entry : grouped.entrySet()) {
            List<CartItem> group = entry.getValue();
            String origin = group.get(0).getOriginLocationID();
            double weight = 0.0;
            double subtotal = 0.0;
            for (CartItem ci : group) {
                weight += ci.getWeightKg();
                subtotal += ci.getLineTotal();
            }
            List<String> path = system.getGraph().getShortestPath(origin, buyer.getLocationID());
            double fee = Math.max(0.0, system.getGraph().calculateDeliveryFee(
                    origin, buyer.getLocationID(), weight, system.getSystemSettings()
            ));

            goodsSum += subtotal;
            feeSum += fee;

            sb.append("Seller: ").append(entry.getKey()).append("\n");
            sb.append("  Path: ").append(path.isEmpty() ? "Direct" : String.join(" -> ", path)).append("\n");
            sb.append(String.format("  Goods: P%.2f | Fee: P%.2f\n\n", subtotal, fee));
        }

        sb.append("--------------------------\n");
        sb.append(String.format("Goods Total   : P%.2f\n", goodsSum));
        sb.append(String.format("Delivery Total: P%.2f\n", feeSum));
        sb.append(String.format("Grand Total   : P%.2f\n", goodsSum + feeSum));
        summaryArea.setText(sb.toString());
    }

    private void updateWeight() {
        User u = system.getAuthService().getCurrentUser();
        int row = cartTable.getSelectedRow();
        if (u == null || row < 0) return;

        String pid = cartModel.getValueAt(row, 0).toString();
        try {
            double kg = Double.parseDouble(newWeightField.getText().trim());
            if (!system.getCartService().updateItemWeight(u.getUserID(), pid, kg)) {
                JOptionPane.showMessageDialog(this, "Could not update weight.");
                return;
            }
            if (onStateChange != null) onStateChange.run();
        } catch (NumberFormatException ignored) {}
    }

    private void removeItem() {
        User u = system.getAuthService().getCurrentUser();
        int row = cartTable.getSelectedRow();
        if (u == null || row < 0) return;

        String pid = cartModel.getValueAt(row, 0).toString();
        system.getCartService().removeItem(u.getUserID(), pid);
        if (onStateChange != null) onStateChange.run();
    }

    private void checkout() {
        User u = system.getAuthService().getCurrentUser();
        if (u == null) return;

        Order order = system.getCheckoutAndOrder().checkout(u.getUserID());
        if (order == null) {
            JOptionPane.showMessageDialog(this, "Checkout failed. Check cart and stock.");
            return;
        }
        if (onStateChange != null) onStateChange.run();
        JOptionPane.showMessageDialog(this,
                String.format("Order %s placed!\nGrand Total: P%.2f", order.getOrderID(), order.getGrandTotal()));
    }
}