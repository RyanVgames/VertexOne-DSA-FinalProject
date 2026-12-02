package GUIs;

import Models.User;
import OtherSystems.AgriLinkSystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainGUI extends JFrame {

    private final AgriLinkSystem system;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel deck = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private final JLabel headerTitleLabel = new JLabel("Dashboard");
    private final JLabel sessionLabel = new JLabel();
    private JButton cartNavBtn;

    private final DashbaordGUI dashbaordGUI;
    private final ProductCatalogGUI productCatalogGUI;
    private final CartGUI cartGUI;
    private final OrderHistoryGUI orderHistoryGUI;
    private final SellerCenterGUI sellerCenterGUI;
    private final SettingGUI settingGUI;

    public MainGUI(AgriLinkSystem system) {
        super("AgriLink - Supply Chain & Marketplace");
        BrandTheme.applyAppIcon(this);
        this.system = system;

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                system.shutdownAndSave();
                dispose();
                System.exit(0);
            }
        });

        setSize(1240, 740);
        setMinimumSize(new Dimension(1020, 640));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        dashbaordGUI = new DashbaordGUI(system);
        productCatalogGUI = new ProductCatalogGUI(system, this::refreshAll);
        cartGUI = new CartGUI(system, this::refreshAll);
        orderHistoryGUI = new OrderHistoryGUI(system, this::refreshAll);
        sellerCenterGUI = new SellerCenterGUI(system, this::refreshAll);
        settingGUI = new SettingGUI(system, this::refreshAll, this::handleLogout);

        deck.add(dashbaordGUI, "DASHBOARD");
        deck.add(productCatalogGUI, "CATALOG");
        deck.add(cartGUI, "CART");
        deck.add(orderHistoryGUI, "ORDERS");
        deck.add(sellerCenterGUI, "SELLER");
        deck.add(settingGUI, "SETTINGS");

        add(buildSidebar(), BorderLayout.WEST);

        JPanel mainRight = new JPanel(new BorderLayout());
        mainRight.setBackground(BrandTheme.PAPER_BG);
        mainRight.add(buildTopBar(), BorderLayout.NORTH);
        mainRight.add(deck, BorderLayout.CENTER);
        add(mainRight, BorderLayout.CENTER);

        showSection("DASHBOARD", "Dashboard");
    }

    private JPanel buildSidebar() {
        JPanel sideLogo = BrandTheme.createCircularLogoBadge(
                110, Color.WHITE, BrandTheme.GOLD_ACCENT, 2
        );
        JPanel sidebar = new JPanel(new BorderLayout(8, 12));
        sidebar.setPreferredSize(new Dimension(230, getHeight()));
        sidebar.setBackground(BrandTheme.FOREST_DARK);
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

        JPanel brandTop = new JPanel();
        brandTop.setOpaque(false);
        brandTop.setLayout(new BoxLayout(brandTop, BoxLayout.Y_AXIS));

        JPanel logoHolder = new JPanel();
        logoHolder.setBackground(Color.WHITE);
        logoHolder.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        logoHolder.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoHolder.add(BrandTheme.createLogoLabel(175, 85, true));

        JLabel brandName = new JLabel("Agricultural Market", SwingConstants.CENTER);
        brandName.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        brandName.setForeground(Color.WHITE);
        brandName.setAlignmentX(Component.CENTER_ALIGNMENT);

        brandTop.add(sideLogo);
        brandTop.add(brandName);
        brandTop.add(Box.createVerticalStrut(14));


        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));

        addNav(menu, "DASHBOARD", "Dashboard", "Dashboard");
        addNav(menu, "CATALOG", "Product Catalog", "Product Catalog");
        cartNavBtn = addNav(menu, "CART", "Shopping Cart (0)", "Shopping Cart & Checkout");
        addNav(menu, "ORDERS", "Order History", "Order History");
        addNav(menu, "SELLER", "Seller Center", "Seller Center");
        addNav(menu, "SETTINGS", "Settings & Account", "Settings & Account");

        JPanel centerStack = new JPanel(new BorderLayout());
        centerStack.setOpaque(false);
        centerStack.add(brandTop, BorderLayout.NORTH);
        centerStack.add(menu, BorderLayout.CENTER);

        JPanel bottomStack = new JPanel(new GridLayout(2, 1, 0, 6));
        bottomStack.setOpaque(false);

        JButton saveBtn = BrandTheme.button("Save Data", Color.WHITE, BrandTheme.FOREST_DARK);
        saveBtn.addActionListener(e -> {
            system.shutdownAndSave();
            JOptionPane.showMessageDialog(this, "All data saved to disk.");
        });

        JButton logoutBtn = BrandTheme.button("Log Out", Color.WHITE, BrandTheme.FOREST_DARK);
        logoutBtn.addActionListener(e -> handleLogout());

        bottomStack.add(saveBtn);
        bottomStack.add(logoutBtn);

        sidebar.add(centerStack, BorderLayout.NORTH);
        sidebar.add(bottomStack, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton addNav(JPanel parent, String key, String text, String title) {
        Color bg = Color.WHITE;
        Color fg = BrandTheme.FOREST_DARK;

        JButton btn = new JButton(text);
        btn.setFont(BrandTheme.FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.putClientProperty("agrilink.brand", true);
        btn.putClientProperty("Nimbus.Overrides", createNavOverrides(bg, fg));
        btn.putClientProperty("Nimbus.Overrides.InheritDefaults", Boolean.FALSE);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BrandTheme.BORDER_SOFT, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> showSection(key, title));

        navButtons.put(key, btn);
        parent.add(btn);
        parent.add(Box.createVerticalStrut(5));
        return btn;
    }

    private UIDefaults createNavOverrides(Color bg, Color fg) {
        UIDefaults d = new UIDefaults();
        d.put("Button.background", bg);
        d.put("Button.foreground", fg);
        d.put("Button[Enabled].textForeground", fg);
        d.put("Button[MouseOver].textForeground", fg);
        d.put("Button[Pressed].textForeground", fg);
        d.put("Button[Focused].textForeground", fg);
        return d;
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout(10, 6));
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BrandTheme.BORDER_SOFT),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));

        headerTitleLabel.setFont(BrandTheme.FONT_TITLE);
        headerTitleLabel.setForeground(BrandTheme.INK_DARK);

        sessionLabel.setFont(BrandTheme.FONT_BOLD);
        sessionLabel.setForeground(BrandTheme.FOREST_GREEN);

        top.add(headerTitleLabel, BorderLayout.WEST);
        top.add(sessionLabel, BorderLayout.EAST);
        return top;
    }

    public void showSection(String key, String title) {
        headerTitleLabel.setText(title);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(key);
            Color tabBg = active ? BrandTheme.GOLD_ACCENT : Color.WHITE;
            Color tabFg = BrandTheme.FOREST_DARK;
            entry.getValue().setBackground(tabBg);
            entry.getValue().setForeground(tabFg);
            entry.getValue().putClientProperty("Nimbus.Overrides", createNavOverrides(tabBg, tabFg));
        }
        refreshAll();
        cardLayout.show(deck, key);
    }

    public void refreshAll() {
        User u = system.getAuthService().getCurrentUser();
        if (u != null) {
            sessionLabel.setText(String.format("%s [%s]  |  %s  |  %s",
                    u.getName(), u.getUserID(), u.getRole(), u.getLocationID()));
        }
        int cartCount = (u == null) ? 0 : system.getCartService().getCartSummary(u.getUserID()).size();
        if (cartNavBtn != null) {
            cartNavBtn.setText("Shopping Cart (" + cartCount + ")");
        }

        dashbaordGUI.refresh();
        productCatalogGUI.refresh();
        cartGUI.refresh();
        orderHistoryGUI.refresh();
        sellerCenterGUI.refresh();
        settingGUI.refresh();
    }

    private void handleLogout() {
        system.shutdownAndSave();
        system.getAuthService().logout();
        dispose();
        new LoginGUI(system).setVisible(true);
    }
}