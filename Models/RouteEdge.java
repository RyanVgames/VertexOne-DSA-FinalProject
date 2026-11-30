package Models;

public class RouteEdge {
    private String fromLocationID;
    private String toLocationID;
    private double distanceKm;
    private double baseCost;
    private double weight;

    public RouteEdge() {
    }

    public RouteEdge(String fromLocationID, String toLocationID,
                     double distanceKm, double baseCost, double weight) {
        this.fromLocationID = fromLocationID;
        this.toLocationID = toLocationID;
        this.distanceKm = distanceKm;
        this.baseCost = baseCost;
        this.weight = weight;
    }

    public String getFromLocationID() {
        return fromLocationID;
    }

    public void setFromLocationID(String fromLocationID) {
        this.fromLocationID = fromLocationID;
    }

    public String getToLocationID() {
        return toLocationID;
    }

    public void setToLocationID(String toLocationID) {
        this.toLocationID = toLocationID;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public double getBaseCost() {
        return baseCost;
    }

    public void setBaseCost(double baseCost) {
        this.baseCost = baseCost;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public String toFileString() {
        return escape(fromLocationID) + "|"
                + escape(toLocationID) + "|"
                + distanceKm + "|"
                + baseCost + "|"
                + weight;
    }

    public static RouteEdge fromFileString(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] parts = line.split("\\|", -1);
        if (parts.length < 5) return null;
        try {
            return new RouteEdge(
                    unescape(parts[0]),
                    unescape(parts[1]),
                    Double.parseDouble(parts[2].trim()),
                    Double.parseDouble(parts[3].trim()),
                    Double.parseDouble(parts[4].trim())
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
