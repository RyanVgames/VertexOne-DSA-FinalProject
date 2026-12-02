package Models;

public class Location {
    private String locationID;
    private String name;
    private String municipality;
    private String type;

    public Location() {
    }

    public Location(String locationID, String name, String municipality, String type) {
        this.locationID = locationID;
        this.name = name;
        this.municipality = municipality;
        this.type = type;
    }

    public String getLocationID() {
        return locationID;
    }

    public void setLocationID(String locationID) {
        this.locationID = locationID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMunicipality() {
        return municipality;
    }

    public void setMunicipality(String municipality) {
        this.municipality = municipality;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String toFileString() {
        return escape(locationID) + "|"
                + escape(name) + "|"
                + escape(municipality) + "|"
                + escape(type);
    }

    public static Location fromFileString(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] parts = line.split("\\|", -1);
        if (parts.length < 4) return null;
        return new Location(
                unescape(parts[0]),
                unescape(parts[1]),
                unescape(parts[2]),
                unescape(parts[3])
        );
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
