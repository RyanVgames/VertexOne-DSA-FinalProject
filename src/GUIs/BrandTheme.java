package GUIs;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;

public final class BrandTheme {

    public static final Color FOREST_DARK  = new Color(20, 61, 43);
    public static final Color FOREST_GREEN = new Color(26, 74, 53);
    public static final Color FOREST_LIGHT = new Color(43, 91, 68);
    public static final Color GOLD_ACCENT  = new Color(217, 155, 38);
    public static final Color PAPER_BG     = new Color(245, 248, 245);
    public static final Color CARD_BG      = Color.WHITE;
    public static final Color INK_DARK     = new Color(30, 49, 39);
    public static final Color INK_MUTED    = new Color(90, 105, 95);
    public static final Color BORDER_SOFT  = new Color(214, 224, 218);
    public static final Color ROW_ALT      = new Color(238, 245, 240);
    public static final Color DANGER_RED   = new Color(176, 42, 42);

    public static final Font FONT_TITLE    = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    public static final Font FONT_SECTION  = new Font(Font.SANS_SERIF, Font.BOLD, 14);
    public static final Font FONT_BODY     = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font FONT_BOLD     = new Font(Font.SANS_SERIF, Font.BOLD, 13);
    public static final Font FONT_SMALL    = new Font(Font.SANS_SERIF, Font.PLAIN, 11);
    public static final Font FONT_METRIC   = new Font(Font.SANS_SERIF, Font.BOLD, 22);

    private BrandTheme() {}

    public static ImageIcon loadLogoIcon(int maxWidth, int maxHeight) {
        ImageIcon rawIcon = null;

        URL res = BrandTheme.class.getResource("agrilink-logo.png");
        if (res == null) {
            res = BrandTheme.class.getResource("/GUIs/agrilink-logo.png");
        }
        if (res == null) {
            res = BrandTheme.class.getResource("/agrilink-logo.png");
        }

        if (res != null) {
            rawIcon = new ImageIcon(res);
        } else {
            String[] paths = {
                    "GUIs/agrilink-logo.png",
                    "src/GUIs/agrilink-logo.png",
                    "src/main/java/GUIs/agrilink-logo.png",
                    "agrilink-logo.png",
                    "src/agrilink-logo.png"
            };
            for (String p : paths) {
                File f = new File(p);
                if (f.exists() && f.isFile()) {
                    rawIcon = new ImageIcon(f.getAbsolutePath());
                    break;
                }
            }
        }

        if (rawIcon == null || rawIcon.getIconWidth() <= 0 || rawIcon.getIconHeight() <= 0) {
            System.err.println("BrandTheme: could not load agrilink-logo.png");
            return null;
        }

        int w = rawIcon.getIconWidth();
        int h = rawIcon.getIconHeight();
        double scale = Math.min((double) maxWidth / w, (double) maxHeight / h);
        int targetW = Math.max(1, (int) Math.round(w * scale));
        int targetH = Math.max(1, (int) Math.round(h * scale));

        Image scaled = rawIcon.getImage().getScaledInstance(targetW, targetH, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    public static JLabel createLogoLabel(int maxWidth, int maxHeight, boolean lightCard) {
        ImageIcon icon = loadLogoIcon(maxWidth, maxHeight);
        if (icon != null) {
            JLabel lbl = new JLabel(icon, SwingConstants.CENTER);
            lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            return lbl;
        }
        JLabel fallback = new JLabel("AGRILINK", SwingConstants.CENTER);
        fallback.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        fallback.setForeground(lightCard ? FOREST_GREEN : Color.WHITE);
        fallback.setAlignmentX(Component.CENTER_ALIGNMENT);
        return fallback;
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        );
    }

    public static JPanel createCard(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(CARD_BG);
        panel.setBorder(cardBorder());
        return panel;
    }

    public static JButton primaryButton(String text) {
        return button(text, FOREST_GREEN, Color.WHITE);
    }

    public static JButton secondaryButton(String text) {
        return button(text, new Color(230, 238, 233), INK_DARK);
    }

    public static JButton dangerButton(String text) {
        return button(text, DANGER_RED, Color.WHITE);
    }

    public static JButton button(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.putClientProperty("agrilink.brand", true);
        btn.putClientProperty("Nimbus.Overrides", createButtonOverrides(bg, fg));
        btn.putClientProperty("Nimbus.Overrides.InheritDefaults", Boolean.FALSE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT, 1),
                BorderFactory.createEmptyBorder(7, 13, 7, 13)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private static UIDefaults createButtonOverrides(Color bg, Color fg) {
        UIDefaults d = new UIDefaults();
        d.put("Button.background", bg);
        d.put("Button.foreground", fg);
        d.put("Button[Enabled].textForeground", fg);
        d.put("Button[MouseOver].textForeground", fg);
        d.put("Button[Pressed].textForeground", fg);
        d.put("Button[Focused].textForeground", fg);
        return d;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(209, 233, 219));
        table.setSelectionForeground(INK_DARK);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(232, 240, 235));
        header.setForeground(INK_DARK);
        header.setPreferredSize(new Dimension(header.getWidth(), 32));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
    }

    public static JPanel createMetricCard(String title, JLabel valueLabel, String note, Color topAccent) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 1, 1, 1, topAccent),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_SMALL);
        titleLbl.setForeground(INK_MUTED);

        valueLabel.setFont(FONT_METRIC);
        valueLabel.setForeground(INK_DARK);

        JLabel noteLbl = new JLabel(note);
        noteLbl.setFont(FONT_SMALL);
        noteLbl.setForeground(INK_MUTED);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(noteLbl, BorderLayout.SOUTH);
        return card;
    }


    public static List<Image> loadAppIcons() {
        List<Image> icons = new ArrayList<>();
        Image raw = null;
        URL res = BrandTheme.class.getResource("/agrilink-logo.png");
        if (res != null) {
            raw = new ImageIcon(res).getImage();
        } else {
            String[] candidates = {"agrilink-logo.png", "src/agrilink-logo.png", "build/agrilink-logo.png"};
            for (String path : candidates) {
                File f = new File(path);
                if (f.exists()) {
                    raw = new ImageIcon(f.getAbsolutePath()).getImage();
                    break;
                }
            }
        }
        if (raw == null) return icons;

        for (int size : new int[]{16, 32, 64, 128}) {
            icons.add(raw.getScaledInstance(size, size, Image.SCALE_SMOOTH));
        }
        return icons;
    }

    public static void applyAppIcon(Window window) {
        if (window == null) return;
        List<Image> icons = loadAppIcons();
        if (!icons.isEmpty()) {
            window.setIconImages(icons);
        }
    }

    public static JPanel createCircularLogoBadge(int diameter, Color fillColor, Color borderColor, int borderThickness) {
        JPanel circlePanel = new JPanel() {
            private final ImageIcon icon = loadLogoIcon(diameter - borderThickness * 2 - 12, diameter - borderThickness * 2 - 12);

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                    int w = getWidth();
                    int h = getHeight();
                    int size = Math.min(w, h);
                    int x = (w - size) / 2;
                    int y = (h - size) / 2;

                    // Clip all drawing to a circle
                    Shape circle = new Ellipse2D.Float(x, y, size, size);
                    g2.setClip(circle);

                    // Circle background fill
                    g2.setColor(fillColor != null ? fillColor : Color.WHITE);
                    g2.fill(circle);

                    // Draw logo centered inside the circle
                    if (icon != null && icon.getIconWidth() > 0 && icon.getIconHeight() > 0) {
                        int imgW = icon.getIconWidth();
                        int imgH = icon.getIconHeight();
                        int imgX = x + (size - imgW) / 2;
                        int imgY = y + (size - imgH) / 2;
                        g2.drawImage(icon.getImage(), imgX, imgY, imgW, imgH, this);
                    } else {
                        g2.setColor(FOREST_GREEN);
                        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(12, size / 6)));
                        FontMetrics fm = g2.getFontMetrics();
                        String txt = "AGRILINK";
                        g2.drawString(txt, x + (size - fm.stringWidth(txt)) / 2, y + (size + fm.getAscent() - fm.getDescent()) / 2);
                    }

                    // Draw circular border ring
                    if (borderColor != null && borderThickness > 0) {
                        g2.setClip(null);
                        g2.setColor(borderColor);
                        g2.setStroke(new BasicStroke(borderThickness));
                        float half = borderThickness / 2f;
                        g2.draw(new Ellipse2D.Float(x + half, y + half, size - borderThickness, size - borderThickness));
                    }
                } finally {
                    g2.dispose();
                }
            }
        };

        Dimension dim = new Dimension(diameter, diameter);
        circlePanel.setOpaque(false);
        circlePanel.setPreferredSize(dim);
        circlePanel.setMinimumSize(dim);
        circlePanel.setMaximumSize(dim);
        circlePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        return circlePanel;
    }


}
