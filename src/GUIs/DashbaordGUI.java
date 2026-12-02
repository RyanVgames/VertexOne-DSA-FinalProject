package GUIs;

import Models.Location;
import Models.Product;
import Models.User;
import OtherSystems.AgriLinkSystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

public class DashbaordGUI extends JPanel {

    private final AgriLinkSystem system;

    private final JLabel usersVal = new JLabel("0");
    private final JLabel productsVal = new JLabel("0");
    private final JLabel ordersVal = new JLabel("0");
    private final JLabel volumeVal = new JLabel("P0.00");

    private final JLabel buyerSpentVal = new JLabel("P0.00");
    private final JLabel buyerActiveVal = new JLabel("0");
    private final JLabel sellerRevVal = new JLabel("P0.00");
    private final JLabel sellerLowStockVal = new JLabel("0");

    private final DefaultTableModel stockModel;
    private final DefaultTableModel hubsModel;

    public DashbaordGUI(AgriLinkSystem system) {
        this.system = system;
        setLayout(new BorderLayout(12, 12));
        setBackground(BrandTheme.PAPER_BG);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel brandBanner = BrandTheme.createCard(new BorderLayout(12, 4));
        JLabel dashLogo = BrandTheme.createLogoLabel(130, 56, true);
        brandBanner.add(dashLogo, BorderLayout.WEST);

        JPanel bannerText = new JPanel(new GridLayout(2, 1));
        bannerText.setOpaque(false);
        JLabel dashHeading = new JLabel("AgriLink Operations Dashboard");
        dashHeading.setFont(BrandTheme.FONT_SECTION);
        dashHeading.setForeground(BrandTheme.INK_DARK);
        JLabel dashSub = new JLabel("Live inventory, order flow, and municipal supply-chain hubs");
        dashSub.setFont(BrandTheme.FONT_SMALL);
        dashSub.setForeground(BrandTheme.INK_MUTED);
        bannerText.add(dashHeading);
        bannerText.add(dashSub);
        brandBanner.add(bannerText, BorderLayout.CENTER);

        JPanel kpiGrid = new JPanel(new GridLayout(2, 4, 10, 10));
        kpiGrid.setOpaque(false);
        kpiGrid.add(BrandTheme.createMetricCard("TOTAL USERS", usersVal, "UserHashMap", BrandTheme.FOREST_GREEN));
        kpiGrid.add(BrandTheme.createMetricCard("PRODUCTS IN CATALOG", productsVal, "AVL Categories", BrandTheme.FOREST_GREEN));
        kpiGrid.add(BrandTheme.createMetricCard("TOTAL ORDERS", ordersVal, "Order Records", BrandTheme.GOLD_ACCENT));
        kpiGrid.add(BrandTheme.createMetricCard("GROSS VOLUME", volumeVal, "Active & Completed", BrandTheme.GOLD_ACCENT));

        kpiGrid.add(BrandTheme.createMetricCard("BUYER TOTAL SPENT", buyerSpentVal, "Current Account", BrandTheme.FOREST_LIGHT));
        kpiGrid.add(BrandTheme.createMetricCard("BUYER ACTIVE ORDERS", buyerActiveVal, "Pending / In-Progress", BrandTheme.FOREST_LIGHT));
        kpiGrid.add(BrandTheme.createMetricCard("SELLER REVENUE", sellerRevVal, "Sub-Orders Total", BrandTheme.FOREST_DARK));
        kpiGrid.add(BrandTheme.createMetricCard("LOW-STOCK ITEMS", sellerLowStockVal, "Below Threshold", BrandTheme.DANGER_RED));

        JPanel topSection = new JPanel(new BorderLayout(10, 10));
        topSection.setOpaque(false);
        topSection.add(brandBanner, BorderLayout.NORTH);
        topSection.add(kpiGrid, BorderLayout.CENTER);
        add(topSection, BorderLayout.NORTH);

        stockModel = new DefaultTableModel(
                new String[]{"ID", "Product", "Category", "Seller", "Stock (kg)", "Alert"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable stockTable = new JTable(stockModel);
        BrandTheme.styleTable(stockTable);

        JPanel stockCard = BrandTheme.createCard(new BorderLayout(6, 6));
        JLabel stockTitle = new JLabel("Inventory Stock & Low-Stock Threshold");
        stockTitle.setFont(BrandTheme.FONT_SECTION);
        stockCard.add(stockTitle, BorderLayout.NORTH);
        stockCard.add(new JScrollPane(stockTable), BorderLayout.CENTER);

        hubsModel = new DefaultTableModel(
                new String[]{"Location ID", "Hub Name", "Municipality", "Type"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable hubsTable = new JTable(hubsModel);
        BrandTheme.styleTable(hubsTable);

        JPanel hubsCard = BrandTheme.createCard(new BorderLayout(6, 6));
        JLabel hubsTitle = new JLabel("Graph Delivery Hubs");
        hubsTitle.setFont(BrandTheme.FONT_SECTION);
        hubsCard.add(hubsTitle, BorderLayout.NORTH);
        hubsCard.add(new JScrollPane(hubsTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, stockCard, hubsCard);
        split.setResizeWeight(0.6);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);
    }

    public void refresh() {
        User u = system.getAuthService().getCurrentUser();
        if (u == null) return;

        Map<String, Object> sys = system.getDashboardService().getSystemMetrics();
        usersVal.setText(String.valueOf(sys.get("totalUsers")));
        productsVal.setText(String.valueOf(sys.get("totalProducts")));
        ordersVal.setText(String.valueOf(sys.get("totalOrders")));
        volumeVal.setText(String.format("P%.2f", (Double) sys.get("grossOrderVolume")));

        Map<String, Object> buyer = system.getDashboardService().getBuyerOverview(u.getUserID());
        buyerSpentVal.setText(String.format("P%.2f", (Double) buyer.get("totalSpent")));
        buyerActiveVal.setText(String.valueOf(buyer.get("activeOrders")));

        Map<String, Object> seller = system.getDashboardService().getSellerOverview(u.getUserID());
        sellerRevVal.setText(String.format("P%.2f", (Double) seller.get("totalRevenue")));
        sellerLowStockVal.setText(String.valueOf(seller.get("lowStockListings")));

        double lowKg = system.getSystemSettings().getLowStockKg();
        stockModel.setRowCount(0);
        for (Product p : system.getInventoryService().getSortedListings("All")) {
            stockModel.addRow(new Object[]{
                    p.getProductID(),
                    p.getProductName(),
                    p.getCategoryName(),
                    p.getSellerID(),
                    String.format("%.1f", p.getWeightKg()),
                    p.getWeightKg() <= lowKg ? "LOW STOCK" : "OK"
            });
        }

        hubsModel.setRowCount(0);
        for (Location loc : system.getGraph().getLocations().values()) {
            hubsModel.addRow(new Object[]{
                    loc.getLocationID(),
                    loc.getName(),
                    loc.getMunicipality(),
                    loc.getType()
            });
        }
    }
}