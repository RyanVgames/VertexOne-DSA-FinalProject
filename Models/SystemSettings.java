package Models;

public class SystemSettings {
    private double DeliveryRate;
    private double perKgFee;
    private double lowStockdKg;
    private String dataDirectoryPath;

    public SystemSettings() {
        this.DeliveryRate = 1.0;
        this.perKgFee = 0.0;
        this.lowStockdKg = 10.0;
        this.dataDirectoryPath = "data";
    }

    public SystemSettings(double deliveryRate, double perKgFee, double lowStockKg, String dataDirectoryPath) {
        this.DeliveryRate = deliveryRate;
        this.perKgFee = perKgFee;
        this.lowStockdKg = lowStockKg;
        this.dataDirectoryPath = dataDirectoryPath;
    }

    public double getDeliveryRate() {
        return DeliveryRate;
    }

    public void setDeliveryRate(double deliveryRate) {
        this.DeliveryRate = deliveryRate;
    }

    public double getPerKgFee() {
        return perKgFee;
    }

    public void setPerKgFee(double perKgFee) {
        this.perKgFee = perKgFee;
    }

    public double getLowStockKg() {
        return lowStockdKg;
    }

    public void setLowStockKg(double lowStockKg) {
        this.lowStockdKg = lowStockKg;
    }

    public String getDataDirectoryPath() {
        return dataDirectoryPath;
    }

    public void setDataDirectoryPath(String dataDirectoryPath) {
        this.dataDirectoryPath = dataDirectoryPath;
    }

    public String toFileString() {
        return DeliveryRate + "|"
                + perKgFee + "|"
                + lowStockdKg + "|"
                + escape(dataDirectoryPath);
    }

    public static SystemSettings fromFileString(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] parts = line.split("\\|", -1);
        if (parts.length < 4) return null;
        try {
            return new SystemSettings(
                    Double.parseDouble(parts[0].trim()),
                    Double.parseDouble(parts[1].trim()),
                    Double.parseDouble(parts[2].trim()),
                    unescape(parts[3])
            );
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("|", "\\p");
    }

    private static String unescape(String s) {
        if (s == null) return "";
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(++i);
                out.append(next == 'p' ? '|' : next);
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}
